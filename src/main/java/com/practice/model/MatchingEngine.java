package com.practice.model;

import com.practice.model.order.*;

import java.math.BigInteger;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;

public class MatchingEngine {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void matchTrades(OrderBook orderBook, Map<String, Order> settledOrders, Stock stock)
    throws InterruptedException {
        if (orderBook == null || settledOrders == null || stock == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        Queue<BuyOrder> buyOrders = orderBook.getBuys();
        Queue<SellOrder> sellOrders = orderBook.getSells();

        while (!buyOrders.isEmpty() && !sellOrders.isEmpty()) {
            BuyOrder buyOrder = buyOrders.peek();
            SellOrder sellOrder = sellOrders.peek();

            if (buyOrder == null || sellOrder == null) {
                break;
            }

            if (buyOrder.getPrice().compareTo(sellOrder.getPrice()) >= 0) {
                processTrade(buyOrders, sellOrders, settledOrders, stock, buyOrder, sellOrder);
            } else {
                break;
            }
        }
    }

    private static void processTrade(
            Queue<BuyOrder> buyOrders, Queue<SellOrder> sellOrders,
            Map<String, Order> settledOrders, Stock stock,
            BuyOrder buyOrder, SellOrder sellOrder
    ) throws InterruptedException {
        lock.lock();
        try {
            BigInteger settlementQty = buyOrder.getPendingQuantity().min(sellOrder.getPendingQuantity());
            buyOrder.setPendingQuantity(buyOrder.getPendingQuantity().subtract(settlementQty));
            sellOrder.setPendingQuantity(sellOrder.getPendingQuantity().subtract(settlementQty));

            if (buyOrder.getPendingQuantity().compareTo(BigInteger.ZERO) == 0) {
                Optional.ofNullable(buyOrders.poll())
                        .ifPresent(order -> settledOrders.put(order.getOrderId(), order));
            }
            if (sellOrder.getPendingQuantity().compareTo(BigInteger.ZERO) == 0) {
                Optional.ofNullable(sellOrders.poll())
                        .ifPresent(order -> settledOrders.put(order.getOrderId(), order));
            }

            stock.updateLastTradedPrice(sellOrder.getPrice());
        } finally {
            lock.unlock();
        }
    }
}
