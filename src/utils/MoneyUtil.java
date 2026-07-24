package utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class MoneyUtil {
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(Locale.US);

    private MoneyUtil() {
    }

    public static String format(double amount) {
        return CURRENCY.format(amount);
    }

    public static double roundCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
