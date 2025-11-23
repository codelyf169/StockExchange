package com.practice.controller;

import com.practice.model.order.Order;
import com.practice.model.trade.TradeSide;
import com.practice.model.trader.Trader;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

public class TradeValidation {
    public static void validateStructure(Order order, Set<String> tickers) {
        if (order.getQuantity().compareTo(BigInteger.ZERO) <= 0)
            throw new IllegalArgumentException("Qty must be positive");
        if (order.getPrice().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be positive");
        if (!tickers.contains(order.getTicker())) throw new IllegalArgumentException("Invalid Ticker");

        BigDecimal tickSize = new BigDecimal("0.01");
        if (order.getPrice().remainder(tickSize).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Invalid Price Increment");
        }
    }

    public static void validateRisk(Trader trader, Order order, BigDecimal lastTradedPrice) {
        BigDecimal totalOrderValue = order.getPrice().multiply(new BigDecimal(order.getQuantity()));
        if (order.getSide() == TradeSide.BUY && trader.getCashBalance().compareTo(totalOrderValue) < 0) {
            throw new IllegalStateException("Insufficient Funds");
        }
        BigDecimal limitHigh = lastTradedPrice.multiply(new BigDecimal("1.10")); // +10%
        BigDecimal limitLow = lastTradedPrice.multiply(new BigDecimal("0.90"));  // -10%

        if (order.getPrice().compareTo(limitHigh) > 0 || order.getPrice().compareTo(limitLow) < 0) {
            throw new IllegalStateException("Price outside operational bounds (Fat Finger Protection)");
        }
    }
}
