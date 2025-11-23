package com.practice.controller;

import com.practice.model.MatchingEngine;
import com.practice.model.order.BuyOrder;
import com.practice.model.order.Order;
import com.practice.model.order.OrderBook;
import com.practice.model.Stock;
import com.practice.model.order.SellOrder;
import com.practice.model.trade.TradeSide;
import com.practice.model.trader.Trader;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.*;


public final class ExchangeController {
    private static final Map<String, Stock> stocks = new ConcurrentHashMap<>();
    private static final Map<String, OrderBook> books = new ConcurrentHashMap<>();
    private static final Map<String, Order> settledOrders = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<Order>> pendingOrders = new ConcurrentHashMap<>();

    private static final ExchangeController INSTANCE = new ExchangeController();

    private static final ExecutorService matchingService = Executors.newFixedThreadPool(5);
    private static final ExecutorService completionNotifyService = Executors.newFixedThreadPool(5);

    private ExchangeController() {}

    public static ExchangeController getInstance() {
        return INSTANCE;
    }

    public void startTradeExecutor() {
        books.forEach((ticker, book) -> {
            matchingService.submit(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        MatchingEngine.matchTrades(book, settledOrders, stocks.get(ticker));
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        });
    }

    private synchronized boolean orderCompleted(String orderId) {
        return settledOrders.containsKey(orderId);
    }

    public void startTradeCompletionNotifier() {
        while (!pendingOrders.isEmpty()) {
            pendingOrders.forEach((orderId, futureTrade) -> {
                completionNotifyService.submit(() -> {
                    if (orderCompleted(orderId)) {
                        Order settledOrder = settledOrders.get(orderId);
                        futureTrade.complete(settledOrder);
                        pendingOrders.remove(orderId);
                    }
                });
            });
        }
    }

    public void cleanUp() {
        matchingService.close();
        completionNotifyService.close();
    }

    public void addToStockUniverse(Stock stock) {
        stocks.put(stock.getTicker(), stock);
    }

    public void addStocksToStockUniverse(List<Stock> stockList) {
        stockList.parallelStream().forEach(stock -> stocks.put(stock.getTicker(), stock));
    }

    public Stock lookupStock(String ticker) {
        return stocks.get(ticker);
    }

    public String addOrder(String traderId, String ticker, String side, BigDecimal price, BigInteger volume) {
        TradeSide tradeSide = TradeSide.valueOf(side);
        Order order = switch (tradeSide) {
            case BUY -> new BuyOrder(traderId, ticker, price, volume);
            case SELL -> new SellOrder(traderId, ticker, price, volume);
        };
        TradeValidation.validateStructure(order, stocks.keySet());
        books.computeIfAbsent(ticker, (tick) -> new OrderBook());
        if (books.get(ticker).addOrder(order)) return order.getOrderId();
        else return null;
    }

    public CompletableFuture<Order> registerForTradeExecution(String orderId) {
        CompletableFuture<Order> futureTrade = new CompletableFuture<>();
        pendingOrders.put(orderId, futureTrade);
        return futureTrade;
    }
}
