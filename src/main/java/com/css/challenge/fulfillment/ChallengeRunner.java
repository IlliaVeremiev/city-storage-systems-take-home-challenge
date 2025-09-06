package com.css.challenge.fulfillment;

import com.css.challenge.client.Action;
import com.css.challenge.client.Order;
import com.css.challenge.client.Problem;
import com.css.challenge.services.OrderPlacementStrategy;
import com.css.challenge.services.OrderService;
import com.css.challenge.services.impl.DefaultOrderPlacementStrategy;
import com.css.challenge.services.impl.OrderServiceImpl;
import com.css.challenge.utils.EventLoopTask;
import com.css.challenge.utils.ExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ChallengeRunner {

    private static final Logger log = LoggerFactory.getLogger(ChallengeRunner.class);
    private static final int TERMINATION_TIMEOUT = 10000;

    private final ExecutorService eventLoopExecutorService = Executors.newSingleThreadExecutor();
    private final Queue<EventLoopTask> tasks = new PriorityBlockingQueue<>(20, Comparator.comparing(EventLoopTask::getTime));

    private final OrderProducer orderProducer;
    private final OrderConsumer orderConsumer;

    private final OrderService orderService;

    public ChallengeRunner(Duration rate, Duration min, Duration max) {
        orderProducer = new OrderProducer(rate);
        orderConsumer = new OrderConsumer(min, max);

        OrderPlacementStrategy orderPlacementStrategy = new DefaultOrderPlacementStrategy();
        orderService = new OrderServiceImpl(orderPlacementStrategy);
    }

    public List<Action> processChallenge(Problem problem) {
        OrderFulfillmentContext context = new OrderFulfillmentContext();

        orderProducer.submit(problem.getOrders(), (o, t) -> onOrderPlaced(context, o, t));

        Queue<Future<?>> futures = new ConcurrentLinkedQueue<>();

        while (!tasks.isEmpty()) {
            Future<?> future = eventLoopExecutorService.submit(tasks.poll().getMethod());
            futures.add(future);
        }

        try {
            while (!futures.isEmpty()) {
                Future<?> future = futures.poll();
                future.get();
            }
        } catch (InterruptedException | ExecutionException e) {
            log.error("Challenge processing was interrupted");
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        return context.getActions();
    }

    private void onOrderPlaced(OrderFulfillmentContext context, Order order, Instant time) {
        tasks.add(new EventLoopTask(time, () -> {
            try {
                ExecutionContext.threadLocal.set(new ExecutionContext(time));
                orderService.storeOrder(context, order);
            } finally {
                ExecutionContext.threadLocal.remove();
            }
        }));
        orderConsumer.schedule(order, time, (o, t) -> onOrderPickedUp(context, o, t));
    }

    private void onOrderPickedUp(OrderFulfillmentContext context, Order order, Instant time) {
        tasks.add(new EventLoopTask(time, () -> {
            try {
                ExecutionContext.threadLocal.set(new ExecutionContext(time));
                orderService.pickupOrder(context, order);
            } finally {
                ExecutionContext.threadLocal.remove();
            }
        }));
    }

    public void shutdown() throws InterruptedException {
        eventLoopExecutorService.shutdown();
        if (!eventLoopExecutorService.awaitTermination(TERMINATION_TIMEOUT, TimeUnit.MILLISECONDS)) {
            log.error("EventLoop executor did not terminate gracefully in {} milliseconds", TERMINATION_TIMEOUT);
            eventLoopExecutorService.shutdownNow();
            log.error("Forced shutdown");
        }
    }
}
