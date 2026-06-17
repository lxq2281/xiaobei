package com.sky.account.ui.home;

import com.sky.account.R;
import com.sky.account.data.CategoryCatalog;

final class HomeQuickCategory {

    final int cardId;
    final CategoryCatalog.Category category;

    private HomeQuickCategory(int cardId, CategoryCatalog.Category category) {
        this.cardId = cardId;
        this.category = category;
    }

    static HomeQuickCategory findByCardId(int cardId) {
        if (cardId == R.id.card_dining) {
            return fromCategoryId(cardId, 0);
        }
        if (cardId == R.id.card_transport) {
            return fromCategoryId(cardId, 1);
        }
        if (cardId == R.id.card_shopping) {
            return fromCategoryId(cardId, 2);
        }
        if (cardId == R.id.card_daily) {
            return fromCategoryId(cardId, 4);
        }
        return null;
    }

    private static HomeQuickCategory fromCategoryId(int cardId, int categoryId) {
        CategoryCatalog.Category category = CategoryCatalog.findById(0, categoryId);
        return category != null ? new HomeQuickCategory(cardId, category) : null;
    }
}
