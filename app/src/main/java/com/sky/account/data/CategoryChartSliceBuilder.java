package com.sky.account.data;

import androidx.annotation.NonNull;

import com.sky.account.data.dao.RecordDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CategoryChartSliceBuilder {

    private CategoryChartSliceBuilder() {
    }

    @NonNull
    public static List<ChartSlice> build(List<RecordDao.CategorySummary> categories, int maxVisibleCount, String otherLabel) {
        if (categories == null || categories.isEmpty()) {
            return Collections.emptyList();
        }

        int safeMaxVisibleCount = Math.max(1, maxVisibleCount);
        List<ChartSlice> slices = new ArrayList<>();
        long otherTotal = 0;
        int otherType = categories.get(0).type;

        for (RecordDao.CategorySummary category : categories) {
            if (category == null) {
                continue;
            }

            if (slices.size() < safeMaxVisibleCount) {
                slices.add(new ChartSlice(
                        category.type,
                        category.categoryId,
                        category.categoryName,
                        category.categoryIcon,
                        category.total,
                        false
                ));
            } else {
                otherType = category.type;
                otherTotal += category.total;
            }
        }

        if (otherTotal > 0) {
            slices.add(new ChartSlice(
                    otherType,
                    -1,
                    otherLabel,
                    0,
                    otherTotal,
                    true
            ));
        }

        return slices;
    }

    public static final class ChartSlice {
        public final int type;
        public final int categoryId;
        public final String name;
        public final int iconRes;
        public final long total;
        public final boolean isOther;

        public ChartSlice(int type, int categoryId, String name, int iconRes, long total, boolean isOther) {
            this.type = type;
            this.categoryId = categoryId;
            this.name = name;
            this.iconRes = iconRes;
            this.total = total;
            this.isOther = isOther;
        }
    }
}
