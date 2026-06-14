package com.sky.account;

final class MainLayoutInsets {

    private MainLayoutInsets() {
    }

    static int bottomContentMargin(int bottomNavHeight) {
        return Math.max(0, bottomNavHeight);
    }

    static int bottomContentMargin(boolean bottomNavVisible, int bottomNavHeight, int systemBarBottom) {
        if (bottomNavVisible) {
            return bottomContentMargin(bottomNavHeight);
        }
        return Math.max(0, systemBarBottom);
    }

    static int fabBottomMargin(int baseMargin) {
        return Math.max(0, baseMargin);
    }
}
