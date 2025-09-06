package com.css.challenge.fulfillment;

import com.css.challenge.client.Action;
import com.css.challenge.client.StorageType;
import com.css.challenge.storage.Storage;

import java.util.ArrayList;
import java.util.List;

public class OrderFulfillmentContext {
    private final Storage heater = new Storage(StorageType.HEATER, 6);
    private final Storage cooler = new Storage(StorageType.COOLER, 6);
    private final Storage shelf = new Storage(StorageType.SHELF, 12);
    private final List<Storage> storages = List.of(heater, cooler, shelf);

    private final List<Action> actions = new ArrayList<>();

    public Storage getHeater() {
        return heater;
    }

    public Storage getCooler() {
        return cooler;
    }

    public Storage getShelf() {
        return shelf;
    }

    public List<Storage> getStorages() {
        return storages;
    }

    public List<Action> getActions() {
        return actions;
    }
}
