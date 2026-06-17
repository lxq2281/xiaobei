package com.sky.account.data;

import com.sky.account.R;
import com.sky.account.data.dao.RecordDao;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class CategorySummaryNormalizerTest {

    @Test
    public void sameCategoryWithDifferentStoredIconsMergesIntoOneSummary() {
        RecordDao.CategorySummary legacyDining = summary(0, 0, "餐饮", R.drawable.ic_phone, 1220);
        RecordDao.CategorySummary newDining = summary(0, 0, "餐饮", R.drawable.ic_dining, 1350);

        List<RecordDao.CategorySummary> result = CategorySummaryNormalizer.merge(
                Arrays.asList(legacyDining, newDining));

        assertEquals(1, result.size());
        assertEquals(0, result.get(0).type);
        assertEquals(0, result.get(0).categoryId);
        assertEquals("餐饮", result.get(0).categoryName);
        assertEquals(R.drawable.ic_dining, result.get(0).categoryIcon);
        assertEquals(2570, result.get(0).total);
    }

    @Test
    public void legacyRenamedCategoryUsesCatalogNameAndIcon() {
        RecordDao.CategorySummary legacySocial = summary(0, 10, "礼金", R.drawable.ic_more_horiz, 5000);

        List<RecordDao.CategorySummary> result = CategorySummaryNormalizer.merge(
                Arrays.asList(legacySocial));

        assertEquals(1, result.size());
        assertEquals("人情", result.get(0).categoryName);
        assertEquals(R.drawable.ic_card_giftcard, result.get(0).categoryIcon);
        assertEquals(5000, result.get(0).total);
    }

    @Test
    public void mergedSummariesAreSortedByTotalDescending() {
        RecordDao.CategorySummary dining = summary(0, 0, "餐饮", R.drawable.ic_phone, 100);
        RecordDao.CategorySummary shopping = summary(0, 2, "购物", R.drawable.ic_more_horiz, 300);
        RecordDao.CategorySummary moreDining = summary(0, 0, "餐饮", R.drawable.ic_dining, 250);

        List<RecordDao.CategorySummary> result = CategorySummaryNormalizer.merge(
                Arrays.asList(dining, shopping, moreDining));

        assertEquals("餐饮", result.get(0).categoryName);
        assertEquals(350, result.get(0).total);
        assertEquals("购物", result.get(1).categoryName);
        assertEquals(300, result.get(1).total);
    }

    private RecordDao.CategorySummary summary(int type, int categoryId, String name, int icon, long total) {
        RecordDao.CategorySummary summary = new RecordDao.CategorySummary();
        summary.type = type;
        summary.categoryId = categoryId;
        summary.categoryName = name;
        summary.categoryIcon = icon;
        summary.total = total;
        return summary;
    }
}
