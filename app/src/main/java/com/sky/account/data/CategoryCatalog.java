package com.sky.account.data;

import com.sky.account.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CategoryCatalog {

    public static final class Category {
        public final int id;
        public final String name;
        public final int iconRes;
        public final int type; // 0=expense, 1=income

        public Category(int id, String name, int iconRes, int type) {
            this.id = id;
            this.name = name;
            this.iconRes = iconRes;
            this.type = type;
        }
    }

    private static final List<Category> EXPENSE_CATEGORIES = Arrays.asList(
            new Category(0, "餐饮", R.drawable.ic_dining, 0),
            new Category(1, "交通", R.drawable.ic_directions_car, 0),
            new Category(2, "购物", R.drawable.ic_shopping_bag, 0),
            new Category(4, "日用品", R.drawable.ic_receipt, 0),
            new Category(5, "娱乐", R.drawable.ic_movie, 0),
            new Category(6, "居住", R.drawable.ic_house, 0),
            new Category(7, "通讯", R.drawable.ic_phone, 0),
            new Category(8, "医疗", R.drawable.ic_local_hospital, 0),
            new Category(9, "教育", R.drawable.ic_school, 0),
            new Category(10, "人情", R.drawable.ic_card_giftcard, 0),
            new Category(11, "服饰", R.drawable.ic_clothing, 0),
            new Category(12, "出行", R.drawable.ic_luggage, 0),
            new Category(13, "水电燃气", R.drawable.ic_utilities, 0),
            new Category(14, "物业房租", R.drawable.ic_apartment, 0),
            new Category(15, "家政维修", R.drawable.ic_work, 0),
            new Category(16, "Token购买", R.drawable.ic_token_quota, 0),
            new Category(17, "软件工具", R.drawable.ic_desktop, 0),
            new Category(18, "云服务", R.drawable.ic_cloud_service, 0),
            new Category(19, "会员订阅", R.drawable.ic_subscription, 0)
    );

    private static final List<Category> INCOME_CATEGORIES = Arrays.asList(
            new Category(0, "工资", R.drawable.ic_account_balance_wallet, 1),
            new Category(1, "奖金", R.drawable.ic_card_giftcard, 1),
            new Category(2, "兼职", R.drawable.ic_work, 1),
            new Category(3, "理财", R.drawable.ic_trending_up, 1),
            new Category(4, "其他收入", R.drawable.ic_more_horiz, 1),
            new Category(5, "报销", R.drawable.ic_reimbursement, 1)
    );

    private CategoryCatalog() {
    }

    public static List<Category> getCategories(int type) {
        return new ArrayList<>(type == 1 ? INCOME_CATEGORIES : EXPENSE_CATEGORIES);
    }

    public static Category findById(int type, int id) {
        List<Category> categories = type == 1 ? INCOME_CATEGORIES : EXPENSE_CATEGORIES;
        for (Category category : categories) {
            if (category.id == id) {
                return category;
            }
        }
        return null;
    }

    public static Category findByName(int type, String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        List<Category> categories = type == 1 ? INCOME_CATEGORIES : EXPENSE_CATEGORIES;
        for (Category category : categories) {
            if (category.name.equals(name)) {
                return category;
            }
        }
        return null;
    }
}
