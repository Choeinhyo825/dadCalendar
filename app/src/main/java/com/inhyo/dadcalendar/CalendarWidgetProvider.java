package com.inhyo.dadcalendar;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

public class CalendarWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        ScheduleStore store = new ScheduleStore(context);
        ScheduleResolver resolver = new ScheduleResolver(store);

        int today = DateUtils.todayEpochDay();
        int year = DateUtils.yearFromEpochDay(today);
        int month = DateUtils.monthFromEpochDay(today);

        for (int widgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_calendar);
            CalendarRenderer.renderWidgetMonth(context, views, year, month, resolver);

            android.content.Intent launchIntent = new android.content.Intent(context, MainActivity.class);
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                    context,
                    0,
                    launchIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

            appWidgetManager.updateAppWidget(widgetId, views);
        }
    }
}
