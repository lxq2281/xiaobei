package com.sky.account;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MainLayoutInsetsTest {

    @Test
    public void bottomContentMarginUsesMeasuredBottomNavHeight() {
        assertEquals(88, MainLayoutInsets.bottomContentMargin(88));
    }

    @Test
    public void bottomContentMarginClampsNegativeToZero() {
        assertEquals(0, MainLayoutInsets.bottomContentMargin(-10));
    }

    @Test
    public void bottomContentMarginThreeArgVisibleUsesNavHeight() {
        assertEquals(88, MainLayoutInsets.bottomContentMargin(true, 88, 20));
    }

    @Test
    public void bottomContentMarginThreeArgHiddenUsesSystemBar() {
        assertEquals(20, MainLayoutInsets.bottomContentMargin(false, 88, 20));
    }

    @Test
    public void bottomContentMarginThreeArgHiddenClampsNegativeSystemBar() {
        assertEquals(0, MainLayoutInsets.bottomContentMargin(false, 88, -5));
    }

    @Test
    public void fabBottomMarginStaysInsideContentAboveBottomNav() {
        assertEquals(16, MainLayoutInsets.fabBottomMargin(16));
    }

    @Test
    public void fabBottomMarginClampsNegativeToZero() {
        assertEquals(0, MainLayoutInsets.fabBottomMargin(-5));
    }
}
