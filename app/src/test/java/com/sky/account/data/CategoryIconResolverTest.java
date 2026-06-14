package com.sky.account.data;

import com.sky.account.R;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CategoryIconResolverTest {

    @Test
    public void expenseDiningIgnoresStaleStoredIcon() {
        assertEquals(R.drawable.food,
                CategoryIconResolver.resolve(0, 0, "餐饮", R.drawable.phone_bill));
    }

    @Test
    public void expenseDiningIgnoresMissingStoredIcon() {
        assertEquals(R.drawable.food,
                CategoryIconResolver.resolve(0, 0, "餐饮", 0));
    }

    @Test
    public void expenseTransportById() {
        assertEquals(R.drawable.traffic,
                CategoryIconResolver.resolve(0, 1, "交通", 0));
    }

    @Test
    public void incomeSalaryById() {
        assertEquals(R.drawable.ic_account_balance_wallet,
                CategoryIconResolver.resolve(1, 0, "工资", 0));
    }

    @Test
    public void incomeInvestById() {
        assertEquals(R.drawable.ic_trending_up,
                CategoryIconResolver.resolve(1, 3, "理财", 0));
    }

    @Test
    public void unknownCategoryIdFallsBackByName() {
        assertEquals(R.drawable.food,
                CategoryIconResolver.resolve(0, 999, "餐饮", 0));
    }

    @Test
    public void unknownCategoryNameUsesStoredIcon() {
        assertEquals(R.drawable.phone_bill,
                CategoryIconResolver.resolve(0, 999, "未知分类", R.drawable.phone_bill));
    }

    @Test
    public void unknownCategoryNameAndZeroStoredIconUsesDefault() {
        assertEquals(R.drawable.ic_more_horiz,
                CategoryIconResolver.resolve(0, 999, "未知分类", 0));
    }
}
