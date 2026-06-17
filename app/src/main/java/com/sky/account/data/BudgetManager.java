package com.sky.account.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.Locale;

public final class BudgetManager {
    private static final String PREFS_NAME = "budgets";

    private BudgetManager() {
    }

    public static String createBudgetKey(Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        return String.format(Locale.US, "budget_%d_%02d", year, month);
    }

    public static long getBudget(Context context, Calendar calendar) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, 0);
        return prefs.getLong(createBudgetKey(calendar), -1);
    }

    public static void saveBudget(Context context, Calendar calendar, long amountFen) {
        context.getSharedPreferences(PREFS_NAME, 0)
                .edit()
                .putLong(createBudgetKey(calendar), amountFen)
                .apply();
    }

    public static void clearBudget(Context context, Calendar calendar) {
        context.getSharedPreferences(PREFS_NAME, 0)
                .edit()
                .remove(createBudgetKey(calendar))
                .apply();
    }
}
