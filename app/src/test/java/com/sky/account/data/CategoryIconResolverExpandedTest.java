package com.sky.account.data;

import com.sky.account.R;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CategoryIconResolverExpandedTest {

    @Test
    public void tokenPurchaseByIdUsesCommandQuotaIcon() {
        assertEquals(R.drawable.ic_token_quota,
                CategoryIconResolver.resolve(0, 16, "Token购买", R.drawable.ic_more_horiz));
    }

    @Test
    public void reimbursementByNameUsesCatalogIcon() {
        assertEquals(R.drawable.ic_reimbursement,
                CategoryIconResolver.resolve(1, 999, "报销", 0));
    }
}
