package com.css.challenge.fulfillment;

import com.css.challenge.client.Order;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.function.BiConsumer;

/**
 * Consumes orders withing min and max time range
 */
public class OrderConsumer {

    private final Duration min;
    private final Duration max;

    public OrderConsumer(Duration min, Duration max) {
        assert min.isPositive();
        assert max.isPositive();
        assert min.compareTo(max) <= 0;

        this.min = min;
        this.max = max;
    }

    public void schedule(Order order, Instant time, BiConsumer<Order, Instant> consumer) {
        long delay = min.toMillis() + (long) (Math.random() * (max.toMillis() - min.toMillis()));
        Instant targetTime = time.plus(delay, ChronoUnit.MILLIS);
        consumer.accept(order, targetTime);
    }
}
