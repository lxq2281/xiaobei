package com.sky.account.util;

import java.util.Locale;

/**
 * 金额格式化工具类
 */
public final class CurrencyFormatter {

    private CurrencyFormatter() {
    }

    /** 将分转换为 ¥xx.xx 格式 */
    public static String formatYuan(long fen) {
        return String.format(Locale.CHINA, "¥%.2f", fen / 100.0);
    }
}
