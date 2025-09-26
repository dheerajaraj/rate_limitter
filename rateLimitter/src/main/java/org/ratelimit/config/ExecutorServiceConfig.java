package org.ratelimit.config;


import java.util.concurrent.*;

public class ExecutorServiceConfig {
    private static final int CORE_POOL_SIZE = 1000;
    private static final int MAXIMUM_POOL_SIZE = 1500;
    private static final int KEEP_ALIVE_TIME = 1000;
    private static final int QUEUE_CAPACITY = 1000;
    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(CORE_POOL_SIZE, MAXIMUM_POOL_SIZE, KEEP_ALIVE_TIME, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(QUEUE_CAPACITY));
    static {
        executor.allowCoreThreadTimeOut(true);
    }


    public static ExecutorService getExecutor() {
        return executor;
    }
}
