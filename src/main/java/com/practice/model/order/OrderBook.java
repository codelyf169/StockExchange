package com.practice.model.order;

import com.practice.model.order.Order;

import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.PriorityBlockingQueue;

public class OrderBook {
    Set<Order> orderRegistered = new CopyOnWriteArraySet<>();
    Queue<BuyOrder> buys = new PriorityBlockingQueue<>(100, Comparator.comparing(Order::getPrice,
                                                                                 Comparator.reverseOrder()).thenComparing(Order::getTimestamp));
    Queue<SellOrder> sells = new PriorityBlockingQueue<>(100, Comparator.comparing(Order::getPrice).thenComparing(Order::getTimestamp));

    public synchronized boolean addOrder(Order order) {
        if (orderRegistered.contains(order)) return true;
        else return switch (order) {
            case BuyOrder b -> {
                orderRegistered.add(b);
                yield buys.add(b);
            }
            case SellOrder s -> {
                orderRegistered.add(s);
                yield sells.add(s);
            }
        };
    }

    public synchronized Queue<BuyOrder> getBuys() {
        return buys;
    }

    public synchronized Queue<SellOrder> getSells() {
        return sells;
    }
}
