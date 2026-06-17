package com.sky.account.ui.home;

import com.sky.account.R;
import com.sky.account.data.CategoryCatalog;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class HomeQuickCategoryTest {

    @Test
    public void quickCategoriesUseCatalogIcons() {
        assertQuickCategory(R.id.card_dining, 0);
        assertQuickCategory(R.id.card_transport, 1);
        assertQuickCategory(R.id.card_shopping, 2);
        assertQuickCategory(R.id.card_daily, 4);
    }

    private void assertQuickCategory(int cardId, int categoryId) {
        HomeQuickCategory quickCategory = HomeQuickCategory.findByCardId(cardId);
        CategoryCatalog.Category catalogCategory = CategoryCatalog.findById(0, categoryId);

        assertNotNull(quickCategory);
        assertNotNull(catalogCategory);
        assertEquals(catalogCategory.id, quickCategory.category.id);
        assertEquals(catalogCategory.name, quickCategory.category.name);
        assertEquals(catalogCategory.iconRes, quickCategory.category.iconRes);
    }
}
