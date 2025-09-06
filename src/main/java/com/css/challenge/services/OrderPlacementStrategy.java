package com.css.challenge.services;

import com.css.challenge.client.Action;
import com.css.challenge.client.Order;
import com.css.challenge.fulfillment.OrderFulfillmentContext;

import java.util.List;

public interface OrderPlacementStrategy {

    /**
     * Places order to the storage and returns list of actions performed to achieve it
     */
    List<Action> findSolution(OrderFulfillmentContext context, Order order);
}
