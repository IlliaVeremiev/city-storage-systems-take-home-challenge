package com.css.challenge.services.impl;

import com.css.challenge.client.Action;
import com.css.challenge.client.ActionType;
import com.css.challenge.client.Order;
import com.css.challenge.fulfillment.OrderFulfillmentContext;
import com.css.challenge.services.OrderPlacementStrategy;
import com.css.challenge.services.OrderService;
import com.css.challenge.storage.OrderRecord;
import com.css.challenge.storage.Storage;
import com.css.challenge.utils.ExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderPlacementStrategy orderPlacementStrategy;

    public OrderServiceImpl(OrderPlacementStrategy orderPlacementStrategy) {
        this.orderPlacementStrategy = orderPlacementStrategy;
    }

    public void storeOrder(OrderFulfillmentContext context, Order order) {
        List<Action> actions = orderPlacementStrategy.findSolution(context, order);
        context.getActions().addAll(actions);
    }

    @Override
    public void pickupOrder(OrderFulfillmentContext context, Order order) {
        for (Storage storage : context.getStorages()) {
            OrderRecord record = storage.getOrderRecord(order);
            if (record == null) {
                continue;
            }
            Instant now = ExecutionContext.threadLocal.get().getNow();
            storage.remove(record);
            int newFreshness = record.getFreshness(now, storage.getTemperature());
            if (newFreshness <= 0) {
                log.info("Order discarded: {}", record.getOrder());
                context.getActions().add(new Action(now, order.getId(), ActionType.DISCARD, storage.getType()));
                return;
            }
            log.info("Order picked up {} from storage {}", record.getOrder(), storage);
            context.getActions().add(new Action(now, order.getId(), ActionType.PICKUP, storage.getType()));
            return;
        }
    }
}
