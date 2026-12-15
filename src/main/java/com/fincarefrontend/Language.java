package com.fincarefrontend;

import java.util.Locale;
import java.util.ResourceBundle;

public final class Language {
    private static boolean slovak = Locale.getDefault().getLanguage().equals("sk");

    public static ResourceBundle bundle() {
        return ResourceBundle.getBundle("com.fincarefrontend.Messages", slovak ? Locale.forLanguageTag("sk") : Locale.ROOT,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    public static void toggle() {
        slovak = !slovak;
    }

    public static String text(String english) {
        if (!slovak)
            return english;

        var bundle = bundle();
        String key = english.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", ".").replaceAll("^\\.|\\.$", "");

        return bundle.containsKey(key) ? bundle.getString(key) : english;
    }
}
