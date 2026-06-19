package com.sky.account.data;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class LegendProgressScaleTest {

    @Test
    public void categoryProgressUsesShareOfTotalAmount() {
        assertEquals(0.664f, LegendProgressScale.fromTotals(2570, 3870), 0.0001f);
    }

    @Test
    public void categoryProgressCanFillTrackWhenItIsAllSpending() {
        assertEquals(1f, LegendProgressScale.fromTotals(1200, 1200), 0.0001f);
    }

    @Test
    public void scalesEachLegendRowAgainstGrandTotalNotTopCategory() {
        List<Long> totals = Arrays.asList(2570L, 1200L, 100L);

        List<Float> result = LegendProgressScale.fromCategoryTotals(totals, 3870);

        assertEquals(0.664f, result.get(0), 0.0001f);
        assertEquals(0.3101f, result.get(1), 0.0001f);
        assertEquals(0.0258f, result.get(2), 0.0001f);
    }

    @Test
    public void progressScaleHandlesInvalidTotals() {
        assertEquals(0f, LegendProgressScale.fromTotals(600, 0), 0.0001f);
        assertEquals(0f, LegendProgressScale.fromTotals(-1, 1200), 0.0001f);
    }
}
