package com.sky.account.data;

import com.sky.account.R;

public final class CategoryIconResolver {

    private CategoryIconResolver() {
    }

    public static int resolve(int type, int categoryId, String categoryName, int storedIcon) {
        CategoryCatalog.Category byId = CategoryCatalog.findById(type, categoryId);
        if (byId != null) {
            return byId.iconRes;
        }

        CategoryCatalog.Category byName = CategoryCatalog.findByName(type, categoryName);
        if (byName != null) {
            return byName.iconRes;
        }

        return storedIcon != 0 ? storedIcon : R.drawable.ic_more_horiz;
    }
}
