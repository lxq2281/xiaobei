package com.sky.account.data;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;

public class BudgetManagerTest {

    @Test
    public void budgetKeyMatchesExistingMonthlyPreferenceFormat() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, 2026);
        calendar.set(Calendar.MONTH, Calendar.JUNE);

        assertEquals("budget_2026_06", BudgetManager.createBudgetKey(calendar));
    }
}
