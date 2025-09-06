package com.css.challenge.services;

import com.css.challenge.client.Order;
import com.css.challenge.fulfillment.OrderFulfillmentContext;

public interface OrderService {

    /**
     * Stores order in the storage based on configured {@link OrderPlacementStrategy}
     */
    void storeOrder(OrderFulfillmentContext context, Order order);

    /**
     * Removes order from storage
     */
    void pickupOrder(OrderFulfillmentContext context, Order order);
}
