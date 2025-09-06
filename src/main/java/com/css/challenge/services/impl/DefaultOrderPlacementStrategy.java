package com.css.challenge.services.impl;

import com.css.challenge.client.Action;
import com.css.challenge.client.ActionType;
import com.css.challenge.client.Order;
import com.css.challenge.client.StorageType;
import com.css.challenge.client.Temperature;
import com.css.challenge.fulfillment.OrderFulfillmentContext;
import com.css.challenge.services.OrderPlacementStrategy;
import com.css.challenge.storage.OrderRecord;
import com.css.challenge.storage.Storage;
import com.css.challenge.utils.ExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores order in the storage based on the next logic:
 * 1. Tries to store a cooked order at its ideal temperature.
 * 2. If the ideal option is full, tries to store the order on the shelf.
 * 3. If the shelf is also full, tries to move an existing, cold or hot order on the shelf to either the cooler or heater,
 * respectively, if there is room.
 * 4. If no such move is possible, an order stored on the shelf, with the lowest time to live, must be selected and
 * discarded first to make room for the new order
 */
public class DefaultOrderPlacementStrategy implements OrderPlacementStrategy {

    private static final Logger log = LoggerFactory.getLogger(DefaultOrderPlacementStrategy.class);

    @Override
    public List<Action> findSolution(OrderFulfillmentContext context, Order order) {
        List<Action> result = new ArrayList<>();
        if (tryStoreAtIdealTemperature(context, order, result)
                || tryStore(context.getShelf(), order, result)
                || tryStoreOnShelfWithCleanup(context, order, result)) {
            return result;
        }
        freeUpShelf(context, result);
        store(context.getShelf(), order, result);
        return result;
    }

    private boolean tryStoreAtIdealTemperature(OrderFulfillmentContext context, Order order, List<Action> result) {
        Storage storage = getStorageByTemperature(context, order.getTemp());
        return tryStore(storage, order, result);
    }

    private Storage getStorageByTemperature(OrderFulfillmentContext context, Temperature temp) {
        return context.getStorages()
                .stream()
                .filter(s -> s.getTemperature().equals(temp))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Storage with temperature " + temp + " not found"));
    }

    private boolean tryStore(Storage storage, Order order, List<Action> result) {
        if (storage.isFull()) {
            return false;
        }
        return store(storage, order, result);
    }

    private static boolean store(Storage storage, Order order, List<Action> result) {
        Instant now = ExecutionContext.threadLocal.get().getNow();
        storage.add(order, order.getFreshness(), now);
        log.info("Order placed {} in storage {}", order, storage);
        return result.add(new Action(now, order.getId(), ActionType.PLACE, storage.getType()));
    }

    private boolean tryStoreOnShelfWithCleanup(OrderFulfillmentContext context, Order order, List<Action> result) {
        if (context.getCooler().isFull() && context.getHeater().isFull()) {
            return false;
        }
        if (cleanupShelf(context, order, result)) {
            Instant now = ExecutionContext.threadLocal.get().getNow();
            context.getShelf().add(order, order.getFreshness(), now);
            return result.add(new Action(now, order.getId(), ActionType.PLACE, StorageType.SHELF));
        }
        return false;
    }

    private boolean cleanupShelf(OrderFulfillmentContext context, Order order, List<Action> result) {
        for (OrderRecord record : context.getShelf().getRecords().values()) {
            if (Temperature.ROOM.equals(order.getTemp())) {
                continue;
            }
            Storage storage = getStorageByTemperature(context, order.getTemp());
            if (storage.isFull()) {
                continue;
            }
            Instant now = ExecutionContext.threadLocal.get().getNow();
            storage.remove(record);
            int newFreshness = record.getFreshness(now, storage.getTemperature());
            if (newFreshness <= 0) {
                log.info("Order discarded: {}", record.getOrder());
                result.add(new Action(now, record.getOrder().getId(), ActionType.DISCARD, StorageType.SHELF));
                return true;
            }
            storage.add(record.getOrder(), newFreshness, now);
            log.info("Moved order {} to storage {}", record.getOrder(), storage);
            result.add(new Action(now, record.getOrder().getId(), ActionType.MOVE, storage.getType()));
            return true;
        }
        return false;
    }

    private void freeUpShelf(OrderFulfillmentContext context, List<Action> result) {
        OrderRecord record = context.getShelf().getRecordLifetimeIndex().peek();
        if (record == null) {
            throw new IllegalStateException("Attempt to free up empty shelf");
        }
        context.getShelf().remove(record);
        log.info("Discarded order {}", record.getOrder());
        result.add(new Action(ExecutionContext.threadLocal.get().getNow(), record.getOrder().getId(), ActionType.DISCARD, StorageType.SHELF));
    }
}
