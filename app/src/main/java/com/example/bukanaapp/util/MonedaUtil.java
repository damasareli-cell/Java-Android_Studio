package com.example.bukanaapp.util;

import java.util.Locale;

public class MonedaUtil {
    public static String formatearLempiras(double cantidad) {
        return String.format(Locale.getDefault(), "L. %.2f", cantidad);
    }
}
