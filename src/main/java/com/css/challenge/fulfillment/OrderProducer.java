package com.css.challenge.fulfillment;

import com.css.challenge.client.Order;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Produces orders with defined rate
 */
public class OrderProducer {

    private final Duration rate;

    public OrderProducer(Duration rate) {
        assert rate.isPositive();

        this.rate = rate;
    }

    public void submit(List<Order> orders, BiConsumer<Order, Instant> consumer) {
        Instant start = Instant.now();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            Instant targetTime = start.plus(i * rate.toMillis(), ChronoUnit.MILLIS);
            consumer.accept(order, targetTime);
        }
    }
}
