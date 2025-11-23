package com.practice.model;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Stock {
    private final String name;
    private final String ticker;
    private BigDecimal lastTradedPrice;

    private final ReentrantLock priceLock = new ReentrantLock();

    public Stock(String name, String ticker, BigDecimal lastTradedPrice) {
        this.name = name;
        this.ticker = ticker;
        this.lastTradedPrice = lastTradedPrice;
    }

    public Stock(Stock stock) {
        this.name = stock.name;
        this.ticker = stock.ticker;
        this.lastTradedPrice = stock.lastTradedPrice;
    }

    public void updateLastTradedPrice(BigDecimal newPrice) throws InterruptedException {
        if (priceLock.tryLock(100, TimeUnit.MILLISECONDS)) {
            try {
                lastTradedPrice = newPrice;
            } finally {
                priceLock.unlock();
            }
        }
    }

    public synchronized BigDecimal getLastTradedPrice() {
        return lastTradedPrice;
    }

    public String getTicker() {
        return ticker;
    }
}
