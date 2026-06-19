package com.sky.account.data;

import com.sky.account.data.dao.RecordDao;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class CategoryChartSliceBuilderTest {

    @Test
    public void topFiveExpenseCategoriesCollapseRemainderIntoOthers() {
        List<RecordDao.CategorySummary> source = Arrays.asList(
                summary(0, 0, "餐饮", 0, 1200),
                summary(0, 1, "交通", 0, 680),
                summary(0, 2, "日用", 0, 510),
                summary(0, 3, "娱乐", 0, 390),
                summary(0, 4, "购物", 0, 260),
                summary(0, 5, "医疗", 0, 150),
                summary(0, 6, "学习", 0, 70)
        );

        List<CategoryChartSliceBuilder.ChartSlice> result =
                CategoryChartSliceBuilder.build(source, 5, "其他");

        assertEquals(6, result.size());
        assertEquals("餐饮", result.get(0).name);
        assertEquals(1200, result.get(0).total);
        assertEquals("购物", result.get(4).name);
        assertEquals(260, result.get(4).total);
        assertEquals("其他", result.get(5).name);
        assertEquals(220, result.get(5).total);
        assertEquals(-1, result.get(5).categoryId);
    }

    @Test
    public void fiveOrFewerCategoriesStayUnchanged() {
        List<RecordDao.CategorySummary> source = Arrays.asList(
                summary(1, 0, "工资", 0, 8000),
                summary(1, 1, "兼职", 0, 3000),
                summary(1, 2, "理财", 0, 1200)
        );

        List<CategoryChartSliceBuilder.ChartSlice> result =
                CategoryChartSliceBuilder.build(source, 5, "其他");

        assertEquals(3, result.size());
        assertEquals("工资", result.get(0).name);
        assertEquals(8000, result.get(0).total);
        assertEquals("理财", result.get(2).name);
        assertEquals(1200, result.get(2).total);
    }

    @Test
    public void nullAndEmptyInputReturnEmptySlices() {
        assertEquals(0, CategoryChartSliceBuilder.build(null, 5, "其他").size());
        assertEquals(0, CategoryChartSliceBuilder.build(Arrays.asList(), 5, "其他").size());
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
