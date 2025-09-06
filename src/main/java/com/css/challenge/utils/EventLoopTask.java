package com.css.challenge.utils;

import java.time.Instant;

public class EventLoopTask {

    private final Instant time;
    private final Runnable method;

    public EventLoopTask(Instant time, Runnable method) {
        this.time = time;
        this.method = method;
    }

    public Instant getTime() {
        return time;
    }

    public Runnable getMethod() {
        return method;
    }
}
