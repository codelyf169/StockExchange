package com.practice.model.order;

import com.practice.model.trade.TradeSide;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

public abstract sealed class Order permits BuyOrder, SellOrder {

    private final String orderId;

    private final String traderId;

    private final String ticker;

    private final TradeSide side;

    private final BigDecimal price;

    private final BigInteger quantity;

    private BigInteger pendingQuantity;

    private final ZonedDateTime timestamp;

    private synchronized String generateOrderId(String timestamp) {
        return "O" + timestamp.hashCode() + UUID.randomUUID();
    }

    public Order(
            String traderId,
            String ticker,
            TradeSide side,
            BigDecimal price,
            BigInteger quantity
    ) {
        this.traderId = traderId;
        this.ticker = ticker;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.pendingQuantity = quantity;
        this.timestamp = ZonedDateTime.now(ZoneId.of("UTC"));
        this.orderId = generateOrderId(this.timestamp.toString());
    }

    public String getTraderId() {
        return traderId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public ZonedDateTime getTimestamp() {
        return timestamp;
    }

    public BigInteger getQuantity() {
        return quantity;
    }

    public BigInteger getPendingQuantity() {
        return pendingQuantity;
    }

    public void setPendingQuantity(BigInteger pendingQuantity) {
        this.pendingQuantity = pendingQuantity;
    }

    public String getOrderId() {
        return orderId;
    }

    public TradeSide getSide() {
        return side;
    }

    public String getTicker() {
        return ticker;
    }
}
