package com.practice.model.trader;

import com.practice.controller.TradeValidation;
import com.practice.model.Stock;
import com.practice.model.order.Order;
import com.practice.model.trade.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Trader {

    private final String tradeId;
    private final String traderName;
    private BigDecimal cashBalance = new BigDecimal("0.0");
    private final Map<String, TraderStock> portfolio = new ConcurrentHashMap<>();

    private final Map<String, Trade> executedTrades = new ConcurrentHashMap<>();

    private final Object lock = new Object();

    public Trader(String tradeId, String traderName) {
        this.tradeId = tradeId;
        this.traderName = traderName;
    }

    public String getTradeId() {
        return tradeId;
    }

    public synchronized BigDecimal getCashBalance() {
        return cashBalance;
    }

    public synchronized void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance;
    }

    public String getTraderName() {
        return traderName;
    }

    public Map<String, Trade> getExecutedTrades() {
        return executedTrades;
    }

    public void updatePortfolio(Order order, Stock stock) throws InterruptedException {
        synchronized (lock) {
            TradeValidation.validateRisk(this, order, stock.getLastTradedPrice());
            switch (order.getSide()) {
                case BUY -> handleBuyOrder(order, stock);
                case SELL -> handleSellOrder(order, stock);
            }
        }
    }

    private void handleBuyOrder(Order order, Stock stock) throws InterruptedException {
        BuyTrade trade = BuyTrade.orderToTrade(order, stock);
        TraderStock traderStock = trade.getStock();
        if (portfolio.containsKey(stock.getTicker())) {
            trade.updateStockPriceAndVolume(traderStock.getLastTradedPrice(), order.getQuantity());
        } else {
            portfolio.put(stock.getTicker(), traderStock);
        }
        BigDecimal totalOrderValue = traderStock.getLastTradedPrice().multiply(new BigDecimal(order.getQuantity()));
        setCashBalance(cashBalance.subtract(totalOrderValue));
        executedTrades.put(order.getOrderId(), trade);
    }

    private void handleSellOrder(Order order, Stock stock) throws InterruptedException {
        SellTrade trade = SellTrade.orderToTrade(order, stock);
        if (portfolio.containsKey(stock.getTicker())) {
            TraderStock traderStock = portfolio.get(stock.getTicker());
            trade.updateStockPriceAndVolume(traderStock.getLastTradedPrice(), order.getQuantity());
        } else {
            throw new IllegalArgumentException("Short Selling is not allowed!");
        }
        BigDecimal totalOrderValue = stock.getLastTradedPrice().multiply(new BigDecimal(order.getQuantity()));
        setCashBalance(cashBalance.add(totalOrderValue));
        executedTrades.put(order.getOrderId(), trade);
    }
}
