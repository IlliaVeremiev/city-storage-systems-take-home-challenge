package com.css.challenge.storage;

import com.css.challenge.client.Order;
import com.css.challenge.client.Temperature;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class OrderRecord {

    private final Order order;
    /**
     * Order freshness at placedAt point in time. To get actual freshness use getFreshness method
     */
    private final int freshness;
    private final Instant placedAt;
    private final Instant expiresAt;

    public OrderRecord(Order order, int lifetime, Instant placedAt, Temperature temperature) {
        this.order = order;
        this.freshness = lifetime;
        this.placedAt = placedAt;

        int estimatedFreshnessLeft = freshness;
        if (!temperature.equals(order.getTemp())) {
            estimatedFreshnessLeft /= 2;
        }
        this.expiresAt = placedAt.plus(estimatedFreshnessLeft, ChronoUnit.SECONDS);
    }

    public int getFreshness(Instant time, Temperature temperature) {
        int lostFreshness = (int) ChronoUnit.SECONDS.between(time, placedAt);
        if (!temperature.equals(order.getTemp())) {
            lostFreshness *= 2;
        }
        return freshness - lostFreshness;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Order getOrder() {
        return order;
    }
}
