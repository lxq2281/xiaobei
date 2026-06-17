package com.sky.account.data;

public final class BudgetProgressState {
    public enum Status {
        NONE,
        NORMAL,
        WARNING,
        OVER
    }

    public final boolean visible;
    public final int progress;
    public final long remainingFen;
    public final long overFen;
    public final Status status;

    private BudgetProgressState(boolean visible, int progress, long remainingFen, long overFen, Status status) {
        this.visible = visible;
        this.progress = progress;
        this.remainingFen = remainingFen;
        this.overFen = overFen;
        this.status = status;
    }

    public static BudgetProgressState from(long budgetFen, long expenseFen) {
        if (budgetFen <= 0) {
            return new BudgetProgressState(false, 0, 0, 0, Status.NONE);
        }

        long safeExpenseFen = Math.max(0, expenseFen);
        int progress = (int) Math.min(100, Math.round((double) safeExpenseFen / budgetFen * 100));
        long remainingFen = Math.max(0, budgetFen - safeExpenseFen);
        long overFen = Math.max(0, safeExpenseFen - budgetFen);

        Status status;
        if (safeExpenseFen >= budgetFen) {
            status = Status.OVER;
        } else if (progress >= 80) {
            status = Status.WARNING;
        } else {
            status = Status.NORMAL;
        }

        return new BudgetProgressState(true, progress, remainingFen, overFen, status);
    }
}
