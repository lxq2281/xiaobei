package com.sky.account.data;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BudgetProgressStateTest {

    @Test
    public void hidesWhenBudgetIsNotSet() {
        BudgetProgressState state = BudgetProgressState.from(-1, 1200);

        assertFalse(state.visible);
        assertEquals(0, state.progress);
        assertEquals(BudgetProgressState.Status.NONE, state.status);
    }

    @Test
    public void reportsRemainingBudgetBelowWarningThreshold() {
        BudgetProgressState state = BudgetProgressState.from(10000, 4200);

        assertTrue(state.visible);
        assertEquals(42, state.progress);
        assertEquals(5800, state.remainingFen);
        assertEquals(0, state.overFen);
        assertEquals(BudgetProgressState.Status.NORMAL, state.status);
    }

    @Test
    public void reportsWarningAtEightyPercent() {
        BudgetProgressState state = BudgetProgressState.from(10000, 8000);

        assertTrue(state.visible);
        assertEquals(80, state.progress);
        assertEquals(BudgetProgressState.Status.WARNING, state.status);
    }

    @Test
    public void capsProgressAndReportsOverBudget() {
        BudgetProgressState state = BudgetProgressState.from(10000, 12600);

        assertTrue(state.visible);
        assertEquals(100, state.progress);
        assertEquals(0, state.remainingFen);
        assertEquals(2600, state.overFen);
        assertEquals(BudgetProgressState.Status.OVER, state.status);
    }
}
