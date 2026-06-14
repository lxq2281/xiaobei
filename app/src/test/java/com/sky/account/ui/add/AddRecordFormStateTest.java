package com.sky.account.ui.add;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AddRecordFormStateTest {

    @Test
    public void loadingExistingIncomeRecordKeepsOriginalCategory() {
        AddRecordFormState state = new AddRecordFormState();

        state.loadExistingRecord(1, 3);

        assertEquals(1, state.getCurrentType());
        assertEquals(3, state.getSelectedCategoryId());
    }

    @Test
    public void userTypeChangeResetsCategoryToDefault() {
        AddRecordFormState state = new AddRecordFormState();
        state.loadExistingRecord(0, 8);

        state.onUserTypeSelected(1);

        assertEquals(1, state.getCurrentType());
        assertEquals(0, state.getSelectedCategoryId());
    }
}
