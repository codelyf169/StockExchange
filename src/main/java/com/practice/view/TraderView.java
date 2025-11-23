package com.practice.view;

import com.practice.controller.ExchangeController;
import com.practice.model.order.Order;
import com.practice.model.trade.Trade;
import com.practice.model.trade.TradeSide;
import com.practice.model.trader.Trader;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class TraderView {
    private final Trader trader;
    private static final ExchangeController exchange = ExchangeController.getInstance();

    TraderView(Trader trader) {
        this.trader = trader;
    }

    private String createOrder(String ticker, String side, BigDecimal price, BigInteger volume) {
        return exchange.addOrder(trader.getTradeId(), ticker, side, price, volume);
    }

    private CompletableFuture<Order> executeTrade(String ticker, String side, BigDecimal price, BigInteger volume) {
        String orderId = createOrder(ticker, side, price, volume);
        if (orderId != null) {
            return exchange.registerForTradeExecution(orderId);
        } else return CompletableFuture.failedFuture(new IllegalStateException("Order could not be created!"));
    }

    public void buyStock(String ticker, BigDecimal price, BigInteger volume) {
        CompletableFuture<Order> settledOrder = executeTrade(ticker, TradeSide.BUY.name(), price, volume);
        settledOrder.thenAccept(order -> {
            try {
                trader.updatePortfolio(order, exchange.lookupStock(ticker));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void sellStock(String ticker, BigDecimal price, BigInteger volume) {
        CompletableFuture<Order> settledOrder = executeTrade(ticker, TradeSide.SELL.name(), price, volume);
        settledOrder.thenAccept(order -> {
            try {
                trader.updatePortfolio(order, exchange.lookupStock(ticker));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public Map<String, Trade> getExecutedTrades() {
        return trader.getExecutedTrades();
    }
}
