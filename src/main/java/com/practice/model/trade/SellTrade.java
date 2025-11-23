package com.practice.model.trade;

import com.practice.model.Stock;
import com.practice.model.order.Order;
import com.practice.model.trader.TraderStock;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public final class SellTrade extends Trade implements SellOperations {

    private final ReentrantLock lock = new ReentrantLock();

    private SellTrade(TraderStock stock) {
        super(stock);
    }

    public static SellTrade orderToTrade(Order order, Stock stock) {
        TraderStock traderStock = new TraderStock(stock, order.getQuantity());
        return new SellTrade(traderStock);
    }

    @Override
    public Object getLock() {
        return lock;
    }

    @Override
    public boolean orderValidation(BigInteger volume) {
        return getStock().getVolume().compareTo(volume) >= 0;
    }

    @Override
    public boolean updatePrice(BigDecimal lastTradedPrice, BigInteger volume) throws InterruptedException {
        if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
            try {
                TraderStock stock = getStock();
                BigDecimal currentAvgPrice = stock.getAvgPrice();
                BigInteger currentTotalVolume = stock.getVolume();
                BigInteger newTotalVolume = currentTotalVolume.subtract(volume);

                if (newTotalVolume.compareTo(BigInteger.ZERO) < 0) {
                    return false;
                }
                if (newTotalVolume.compareTo(BigInteger.ZERO) == 0) {
                    stock.setAvgPrice(new BigDecimal("0"));
                    return true;
                }

                BigDecimal oldTotalValue = currentAvgPrice.multiply(new BigDecimal(currentTotalVolume));
                BigDecimal newTransactionValue = lastTradedPrice.multiply(new BigDecimal(volume));
                BigDecimal newTotalValue = oldTotalValue.subtract(newTransactionValue);

                BigDecimal newTotalVolumeDecimal = new BigDecimal(newTotalVolume);

                int desiredScale = 1000;

                stock.setAvgPrice(newTotalValue.divide(newTotalVolumeDecimal, desiredScale, RoundingMode.HALF_UP));
                return true;
            } finally {
                lock.unlock();
            }
        } else return false;
    }

    @Override
    public void updateVolume(BigInteger volume) {
        TraderStock stock = getStock();
        BigInteger newVolume = stock.getVolume().subtract(volume);
        stock.setVolume(newVolume);
    }
}
