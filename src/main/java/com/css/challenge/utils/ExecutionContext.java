package com.css.challenge.utils;

import java.time.Instant;

/**
 * ThreadLocal event loop context
 */
public class ExecutionContext {

    public static final ThreadLocal<ExecutionContext> threadLocal = new ThreadLocal<>();

    /**
     * Because we can not guarantee exact order placement delay, store time marker when it supposed to be executed
     */
    private final Instant now;

    public ExecutionContext(Instant now) {
        this.now = now;
    }

    public Instant getNow() {
        return now;
    }
}
