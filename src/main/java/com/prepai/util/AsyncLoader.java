package com.prepai.util;

import javafx.concurrent.Task;
import javafx.scene.Node;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AsyncLoader {

    private static final Logger LOGGER = Logger.getLogger(AsyncLoader.class.getName());

    private final AppExecutor executor;
    private final Node loadingPane;
    private final Node errorPane;
    private final Node contentPane;
    private final BooleanSupplier activeSupplier;
    private final AtomicLong requestCounter = new AtomicLong(0);

    public AsyncLoader(AppExecutor executor, Node loadingPane, Node errorPane, Node contentPane, BooleanSupplier activeSupplier) {
        this.executor = executor;
        this.loadingPane = loadingPane;
        this.errorPane = errorPane;
        this.contentPane = contentPane;
        this.activeSupplier = activeSupplier;
    }

    public <T> void load(Callable<T> callable, Consumer<T> onSuccess) {
        long requestId = requestCounter.incrementAndGet();

        showLoading();

        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return callable.call();
            }
        };

        task.setOnSucceeded(e -> {
            if (requestId != requestCounter.get() || !isActive()) {
                return;
            }
            showContent();
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(e -> {
            if (requestId != requestCounter.get() || !isActive()) {
                return;
            }
            LOGGER.log(Level.SEVERE, "Failed async data load", task.getException());
            showError();
        });

        executor.execute(task);
    }

    public <T> void loadSync(Callable<T> callable, Consumer<T> onSuccess) {
        requestCounter.incrementAndGet();
        try {
            T data = callable.call();
            showContent();
            onSuccess.accept(data);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed sync data load", e);
            showError();
        }
    }

    private boolean isActive() {
        return activeSupplier == null || activeSupplier.getAsBoolean();
    }

    private void showLoading() {
        setNodeVisible(loadingPane, true);
        setNodeVisible(errorPane, false);
        setNodeVisible(contentPane, false);
    }

    private void showContent() {
        setNodeVisible(loadingPane, false);
        setNodeVisible(errorPane, false);
        setNodeVisible(contentPane, true);
    }

    private void showError() {
        setNodeVisible(loadingPane, false);
        setNodeVisible(errorPane, true);
        setNodeVisible(contentPane, false);
    }

    private void setNodeVisible(Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }
}

