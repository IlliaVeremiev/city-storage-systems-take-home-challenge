package com.css.challenge.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum StorageType {
    @JsonProperty("heater")
    HEATER(Temperature.HOT),
    @JsonProperty("cooler")
    COOLER(Temperature.COLD),
    @JsonProperty("shelf")
    SHELF(Temperature.ROOM);

    private final Temperature temperature;

    StorageType(Temperature temperature) {
        this.temperature = temperature;
    }

    public Temperature getTemperature() {
        return temperature;
    }
}
