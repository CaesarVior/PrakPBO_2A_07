package com.artisantz.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyFormatter {
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private CurrencyFormatter() {
    }

    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) {
            return "Rp 0";
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(ID_LOCALE);
        return "Rp " + nf.format(amount.setScale(0, RoundingMode.HALF_UP));
    }
}
