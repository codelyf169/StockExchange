package com.practice.model.trader;

import com.practice.model.Stock;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicReference;

public class TraderStock extends Stock {
    private final AtomicReference<BigDecimal> avgPrice = new AtomicReference<>();

    private final AtomicReference<BigInteger> volume = new AtomicReference<>();

    public TraderStock(Stock stock, BigInteger volume) {
        super(stock);
        this.avgPrice.set(stock.getLastTradedPrice());
        this.volume.set(volume);
    }

    public BigDecimal getAvgPrice() {
        return avgPrice.get();
    }

    public BigInteger getVolume() {
        return volume.get();
    }

    public void setAvgPrice(BigDecimal avgPrice){
        this.avgPrice.set(avgPrice);
    }

    public void setVolume(BigInteger volume){
        this.volume.set(volume);
    }
}
