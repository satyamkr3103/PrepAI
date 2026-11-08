package com.prepai.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AppExecutor {

    private static final Logger LOGGER = Logger.getLogger(AppExecutor.class.getName());

    private final ExecutorService executorService;

    public AppExecutor() {
        this.executorService = Executors.newCachedThreadPool(new ThreadFactory() {
            private final AtomicInteger threadCount = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r, "prepai-worker-" + threadCount.getAndIncrement());
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }

    public void execute(Runnable task) {
        executorService.execute(task);
    }

    public <T> Future<T> submit(Callable<T> task) {
        return executorService.submit(task);
    }

    public boolean isShutdown() {
        return executorService.isShutdown();
    }

    public synchronized void shutdown() {
        if (executorService.isShutdown()) {
            return;
        }
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(3, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "AppExecutor shutdown interrupted", e);
        }
    }
}

