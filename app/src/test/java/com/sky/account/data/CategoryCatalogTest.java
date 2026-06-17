package com.sky.account.data;

import com.sky.account.R;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CategoryCatalogTest {

    @Test
    public void expenseCategoriesContainTokenPurchaseWithCommandQuotaIcon() {
        CategoryCatalog.Category category = CategoryCatalog.findById(0, 16);

        assertNotNull(category);
        assertEquals("Token购买", category.name);
        assertEquals(R.drawable.ic_token_quota, category.iconRes);
        assertEquals(0, category.type);
    }

    @Test
    public void incomeCategoriesContainReimbursement() {
        CategoryCatalog.Category category = CategoryCatalog.findById(1, 5);

        assertNotNull(category);
        assertEquals("报销", category.name);
        assertEquals(R.drawable.ic_reimbursement, category.iconRes);
        assertEquals(1, category.type);
    }

    @Test
    public void legacyExpenseIdsStayStable() {
        assertEquals("餐饮", CategoryCatalog.findById(0, 0).name);
        assertEquals("交通", CategoryCatalog.findById(0, 1).name);
        assertEquals("购物", CategoryCatalog.findById(0, 2).name);
        assertEquals("日用品", CategoryCatalog.findById(0, 4).name);
        assertEquals("娱乐", CategoryCatalog.findById(0, 5).name);
        assertEquals("居住", CategoryCatalog.findById(0, 6).name);
        assertEquals("通讯", CategoryCatalog.findById(0, 7).name);
        assertEquals("医疗", CategoryCatalog.findById(0, 8).name);
        assertEquals("教育", CategoryCatalog.findById(0, 9).name);
        assertEquals("人情", CategoryCatalog.findById(0, 10).name);
    }

    @Test
    public void getCategoriesReturnsCopy() {
        List<CategoryCatalog.Category> categories = CategoryCatalog.getCategories(0);
        int originalSize = categories.size();

        categories.clear();

        assertEquals(originalSize, CategoryCatalog.getCategories(0).size());
    }
}
