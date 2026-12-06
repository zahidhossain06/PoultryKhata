package com.poultrykhata.app.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Database work runs here, off the main thread. One thread keeps writes in order. */
public final class AppExecutors {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private AppExecutors() {}

    public static void io(Runnable task) {
        IO.execute(task);
    }
}
