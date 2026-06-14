package com.sky.account.util;

import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * 提供带异常保护的线程池
 */
public final class AppExecutors {

    private static final String TAG = "AppExecutors";

    private AppExecutors() {
    }

    /** 创建单线程 Executor，未捕获异常会打印日志而非静默吞掉 */
    public static ExecutorService newSingleThreadExecutor() {
        return Executors.newSingleThreadExecutor(new LoggingThreadFactory());
    }

    private static class LoggingThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setUncaughtExceptionHandler((thread, e) ->
                    Log.e(TAG, "Uncaught exception in " + thread.getName(), e));
            return t;
        }
    }
}
