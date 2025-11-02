package ru.mephi.malskiy.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class UtilFinance {
    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    public static BigDecimal normalizeAmount (BigDecimal amount) {
        return amount.setScale(SCALE, ROUNDING_MODE);
    }

    public static String checkCategory (String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Имя категории не задано");
        }

        return category;
    }

    public static BigDecimal checkAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма не может бить 0 или отрицательной");
        }

        return amount;
    }
}
