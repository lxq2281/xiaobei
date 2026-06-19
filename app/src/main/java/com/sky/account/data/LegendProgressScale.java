package com.sky.account.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LegendProgressScale {

    private LegendProgressScale() {
    }

    public static float fromTotals(long currentTotal, long maxTotal) {
        if (currentTotal <= 0 || maxTotal <= 0) {
            return 0f;
        }
        return Math.min(1f, (float) currentTotal / maxTotal);
    }

    public static List<Float> fromCategoryTotals(List<Long> categoryTotals, long grandTotal) {
        if (categoryTotals == null || categoryTotals.isEmpty()) {
            return Collections.emptyList();
        }

        List<Float> result = new ArrayList<>(categoryTotals.size());
        for (Long total : categoryTotals) {
            result.add(fromTotals(total == null ? 0 : total, grandTotal));
        }
        return result;
    }
}
