package com.sky.account;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MainLayoutInsetsTest {

    @Test
    public void bottomContentMarginUsesMeasuredBottomNavHeight() {
        assertEquals(88, MainLayoutInsets.bottomContentMargin(88));
    }

    @Test
    public void fabBottomMarginStaysInsideContentAboveBottomNav() {
        assertEquals(16, MainLayoutInsets.fabBottomMargin(16));
    }
}
