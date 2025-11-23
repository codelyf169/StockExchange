package com.practice.model.trade;

import com.practice.model.Stock;
import com.practice.model.order.Order;
import com.practice.model.trader.TraderStock;

import java.math.BigDecimal;
import java.math.BigInteger;

public abstract sealed class Trade permits BuyTrade, SellTrade {
    private final TraderStock stock;

    protected Trade(TraderStock stock) {
        this.stock = stock;
    }

    public TraderStock getStock() {
        return stock;
    }
}


