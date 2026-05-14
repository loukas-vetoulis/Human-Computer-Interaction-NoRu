package com.human_computer_interaction.noru.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DatabaseExecutor {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private DatabaseExecutor() {
    }

    public static void run(Runnable task) {
        EXECUTOR.execute(task);
    }

    public static void runOnMainThread(Runnable task) {
        MAIN_HANDLER.post(task);
    }
}
