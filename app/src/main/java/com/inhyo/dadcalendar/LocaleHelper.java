package com.inhyo.dadcalendar;

import android.content.Context;
import android.content.res.Configuration;

import java.util.Locale;

public final class LocaleHelper {

    private static final Locale APP_LOCALE = Locale.KOREAN;

    private LocaleHelper() {
    }

    public static Context wrap(Context context) {
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(APP_LOCALE);
        return context.createConfigurationContext(configuration);
    }
}
