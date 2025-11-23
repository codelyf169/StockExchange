package com.practice.model.order;

import com.practice.model.trade.TradeSide;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class SellOrder extends Order {
    public SellOrder(String traderId, String ticker, BigDecimal price, BigInteger quantity) {
        super(traderId, ticker, TradeSide.SELL, price, quantity);
    }
}
