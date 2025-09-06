package com.css.challenge.storage;

import com.css.challenge.client.Order;
import com.css.challenge.client.StorageType;
import com.css.challenge.client.Temperature;
import org.apache.commons.collections4.queue.UnmodifiableQueue;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

public class Storage {

    private final StorageType type;
    private final int capacity;
    private final Map<String, OrderRecord> records = new HashMap<>();
    private final Queue<OrderRecord> recordLifetimeIndex = new PriorityQueue<>(Comparator.comparing(OrderRecord::getExpiresAt));

    public Storage(StorageType type, int capacity) {
        this.type = type;
        this.capacity = capacity;
    }

    public StorageType getType() {
        return type;
    }

    public Temperature getTemperature() {
        return type.getTemperature();
    }

    public int getCapacity() {
        return capacity;
    }

    public Map<String, OrderRecord> getRecords() {
        return Collections.unmodifiableMap(records);
    }

    public void add(Order order, int lifetime, Instant time) {
        if (isFull()) {
            throw new IllegalStateException("Storage is full");
        }
        OrderRecord record = new OrderRecord(order, lifetime, time, getTemperature());
        records.put(order.getId(), record);
        recordLifetimeIndex.add(record);
    }

    public void remove(OrderRecord record) {
        records.remove(record.getOrder().getId());
        recordLifetimeIndex.removeIf(r -> r.getOrder().getId().equals(record.getOrder().getId()));
    }

    public int count() {
        return records.size();
    }

    @Deprecated
    public boolean hasSpace() {
        return count() < getCapacity();
    }

    public boolean isFull() {
        return count() >= getCapacity();
    }

    public Queue<OrderRecord> getRecordLifetimeIndex() {
        return UnmodifiableQueue.unmodifiableQueue(recordLifetimeIndex);
    }

    @Override
    public String toString() {
        return "{" +
                "type=" + type +
                ", capacity=" + capacity +
                ", records=" + records.values().stream().map(r -> r.getOrder().getId()).toList() +
                '}';
    }

    public OrderRecord getOrderRecord(Order order) {
        return records.get(order.getId());
    }
}
