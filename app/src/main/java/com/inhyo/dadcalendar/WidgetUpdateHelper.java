package com.inhyo.dadcalendar;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
public final class WidgetUpdateHelper {

    private WidgetUpdateHelper() {
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, CalendarWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(component);
        if (widgetIds.length == 0) {
            return;
        }
        new CalendarWidgetProvider().onUpdate(context, manager, widgetIds);
    }
}
