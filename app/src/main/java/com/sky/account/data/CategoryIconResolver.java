package com.sky.account.data;

import com.sky.account.R;

public final class CategoryIconResolver {

    private CategoryIconResolver() {
    }

    public static int resolve(int type, int categoryId, String categoryName, int storedIcon) {
        if (type == 0) {
            switch (categoryId) {
                case 0:
                    return R.drawable.food;
                case 1:
                    return R.drawable.traffic;
                case 2:
                    return R.drawable.shopping;
                case 4:
                    return R.drawable.daily_necessities;
                case 5:
                    return R.drawable.joy;
                case 6:
                    return R.drawable.rent;
                case 7:
                    return R.drawable.phone_bill;
                case 8:
                    return R.drawable.medical_fee;
                case 9:
                    return R.drawable.education;
                case 10:
                    return R.drawable.social_obligations;
                default:
                    return fallbackByName(categoryName, storedIcon);
            }
        }

        switch (categoryId) {
            case 0:
                return R.drawable.ic_account_balance_wallet;
            case 1:
                return R.drawable.ic_card_giftcard;
            case 2:
                return R.drawable.ic_work;
            case 3:
                return R.drawable.ic_trending_up;
            case 4:
                return R.drawable.ic_more_horiz;
            default:
                return fallbackByName(categoryName, storedIcon);
        }
    }

    private static int fallbackByName(String categoryName, int storedIcon) {
        if ("餐饮".equals(categoryName)) return R.drawable.food;
        if ("交通".equals(categoryName)) return R.drawable.traffic;
        if ("购物".equals(categoryName)) return R.drawable.shopping;
        if ("日用品".equals(categoryName)) return R.drawable.daily_necessities;
        if ("娱乐".equals(categoryName)) return R.drawable.joy;
        if ("居住".equals(categoryName)) return R.drawable.rent;
        if ("通讯".equals(categoryName)) return R.drawable.phone_bill;
        if ("医疗".equals(categoryName)) return R.drawable.medical_fee;
        if ("教育".equals(categoryName)) return R.drawable.education;
        if ("礼金".equals(categoryName)) return R.drawable.social_obligations;
        if ("工资".equals(categoryName)) return R.drawable.ic_account_balance_wallet;
        if ("奖金".equals(categoryName)) return R.drawable.ic_card_giftcard;
        if ("兼职".equals(categoryName)) return R.drawable.ic_work;
        if ("理财".equals(categoryName)) return R.drawable.ic_trending_up;
        if ("其他收入".equals(categoryName)) return R.drawable.ic_more_horiz;
        return storedIcon != 0 ? storedIcon : R.drawable.ic_more_horiz;
    }
}
