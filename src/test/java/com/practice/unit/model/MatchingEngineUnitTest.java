package com.practice.unit.model;

import com.practice.model.MatchingEngine;
import com.practice.model.Stock;
import com.practice.model.order.*;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class MatchingEngineUnitTest {

    @Test
    public void matchingEngineWorkflowTest() throws InterruptedException {
        OrderBook orderBook = new OrderBook();

        BuyOrder buyOrder1 = new BuyOrder("trader001", "AAPL", new BigDecimal("18.0"), new BigInteger("50"));
        BuyOrder buyOrder2 = new BuyOrder("trader002", "AAPL", new BigDecimal("18.5"), new BigInteger("30"));
        orderBook.addOrder(buyOrder1);
        orderBook.addOrder(buyOrder2);
        SellOrder sellOrder1 = new SellOrder("trader003", "AAPL", new BigDecimal("18.0"), new BigInteger("50"));
        SellOrder sellOrder2 = new SellOrder("trader004", "AAPL", new BigDecimal("17.9"), new BigInteger("30"));
        orderBook.addOrder(sellOrder1);
        orderBook.addOrder(sellOrder2);

        Map<String, Order> settledOrders = new HashMap<>();
        Stock stock = new Stock("AAPL", "Apple", new BigDecimal("17.9"));
        MatchingEngine.matchTrades(orderBook, settledOrders, stock);
        assertTrue("All buy orders should be settled.", orderBook.getBuys().isEmpty());
        assertTrue("All sell orders should be settled.", orderBook.getSells().isEmpty());
        assertEquals("All orders should be in the settled orders map.", 4, settledOrders.size());
    }

    @Test
    public void matchingEngineCompleteBuySideSettlementTest() throws InterruptedException {
        OrderBook orderBook = new OrderBook();

        BuyOrder buyOrder1 = new BuyOrder("trader001", "AAPL", new BigDecimal("18.6"), new BigInteger("50"));
        BuyOrder buyOrder2 = new BuyOrder("trader002", "AAPL", new BigDecimal("18.5"), new BigInteger("30"));
        orderBook.addOrder(buyOrder1);
        orderBook.addOrder(buyOrder2);
        SellOrder sellOrder1 = new SellOrder("trader003", "AAPL", new BigDecimal("18.0"), new BigInteger("50"));
        SellOrder sellOrder2 = new SellOrder("trader004", "AAPL", new BigDecimal("18.5"), new BigInteger("30"));
        SellOrder sellOrder3 = new SellOrder("trader005", "AAPL", new BigDecimal("18.0"), new BigInteger("10"));
        SellOrder sellOrder4 = new SellOrder("trader006", "AAPL", new BigDecimal("17.9"), new BigInteger("10"));
        orderBook.addOrder(sellOrder1);
        orderBook.addOrder(sellOrder2);
        orderBook.addOrder(sellOrder3);
        orderBook.addOrder(sellOrder4);

        Map<String, Order> settledOrders = new HashMap<>();
        Stock stock = new Stock("AAPL", "Apple", new BigDecimal("17.9"));
        MatchingEngine.matchTrades(orderBook, settledOrders, stock);
        assertTrue("All buy orders should be settled.", orderBook.getBuys().isEmpty());
        assertFalse("All sell orders should not be settled.", orderBook.getSells().isEmpty());
        assertEquals("All orders should be in the settled orders map.", 5, settledOrders.size());
        assertEquals(new BigDecimal("18.5"),stock.getLastTradedPrice());
    }

    @Test
    public void matchingEnginePartialSettlementTest() throws InterruptedException {
        OrderBook orderBook = new OrderBook();

        BuyOrder buyOrder1 = new BuyOrder("trader001", "AAPL", new BigDecimal("18.0"), new BigInteger("50"));
        BuyOrder buyOrder2 = new BuyOrder("trader002", "AAPL", new BigDecimal("18.5"), new BigInteger("30"));
        orderBook.addOrder(buyOrder1);
        orderBook.addOrder(buyOrder2);
        SellOrder sellOrder1 = new SellOrder("trader003", "AAPL", new BigDecimal("18.0"), new BigInteger("50"));
        SellOrder sellOrder2 = new SellOrder("trader004", "AAPL", new BigDecimal("18.5"), new BigInteger("30"));
        SellOrder sellOrder3 = new SellOrder("trader005", "AAPL", new BigDecimal("18.0"), new BigInteger("10"));
        SellOrder sellOrder4 = new SellOrder("trader006", "AAPL", new BigDecimal("17.9"), new BigInteger("10"));
        orderBook.addOrder(sellOrder1);
        orderBook.addOrder(sellOrder2);
        orderBook.addOrder(sellOrder3);
        orderBook.addOrder(sellOrder4);

        Map<String, Order> settledOrders = new HashMap<>();
        Stock stock = new Stock("AAPL", "Apple", new BigDecimal("17.9"));
        MatchingEngine.matchTrades(orderBook, settledOrders, stock);
        assertFalse("All buy orders should not be settled.", orderBook.getBuys().isEmpty());
        assertFalse("All sell orders should not be settled.", orderBook.getSells().isEmpty());
        assertEquals("All orders should be in the settled orders map.", 4, settledOrders.size());
        assertEquals(new BigDecimal("18.0"),stock.getLastTradedPrice());
    }
}
