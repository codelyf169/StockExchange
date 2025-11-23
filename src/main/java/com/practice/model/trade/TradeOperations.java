package com.practice.model.trade;

import com.practice.model.Stock;
import com.practice.model.order.Order;

import java.math.BigDecimal;
import java.math.BigInteger;

public interface TradeOperations {

    Object getLock();

    boolean orderValidation(BigInteger volume);

    boolean updatePrice(BigDecimal lastTradedPrice, BigInteger volume) throws InterruptedException;

    void updateVolume(BigInteger volume);

    default void updateStockPriceAndVolume(BigDecimal lastTradedPrice, BigInteger volume)
            throws InterruptedException {
        synchronized (getLock()) {
            if (orderValidation(volume)) {
                if (updatePrice(lastTradedPrice, volume)) {
                    updateVolume(volume);
                }
            } else throw new IllegalArgumentException("Order is invalid!");
        }
    }
}
