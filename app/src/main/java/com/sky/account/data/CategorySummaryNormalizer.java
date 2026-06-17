package com.sky.account.data;

import com.sky.account.data.dao.RecordDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CategorySummaryNormalizer {

    private CategorySummaryNormalizer() {
    }

    public static List<RecordDao.CategorySummary> merge(List<RecordDao.CategorySummary> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, RecordDao.CategorySummary> merged = new HashMap<>();
        for (RecordDao.CategorySummary source : summaries) {
            if (source == null) {
                continue;
            }

            RecordDao.CategorySummary normalized = normalize(source);
            String key = normalized.type + ":" + normalized.categoryId + ":" + normalized.categoryName;
            RecordDao.CategorySummary existing = merged.get(key);
            if (existing == null) {
                merged.put(key, normalized);
            } else {
                existing.total += normalized.total;
            }
        }

        List<RecordDao.CategorySummary> result = new ArrayList<>(merged.values());
        Collections.sort(result, (left, right) -> Long.compare(right.total, left.total));
        return result;
    }

    private static RecordDao.CategorySummary normalize(RecordDao.CategorySummary source) {
        RecordDao.CategorySummary target = new RecordDao.CategorySummary();
        target.type = source.type;
        target.categoryId = source.categoryId;
        target.total = source.total;

        CategoryCatalog.Category category = CategoryCatalog.findById(source.type, source.categoryId);
        if (category == null) {
            category = CategoryCatalog.findByName(source.type, source.categoryName);
        }

        if (category != null) {
            target.categoryId = category.id;
            target.categoryName = category.name;
            target.categoryIcon = category.iconRes;
        } else {
            target.categoryName = source.categoryName;
            target.categoryIcon = CategoryIconResolver.resolve(
                    source.type,
                    source.categoryId,
                    source.categoryName,
                    source.categoryIcon
            );
        }
        return target;
    }
}
