package com.inhyo.dadcalendar;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

public final class CalendarShareHelper {

    private CalendarShareHelper() {
    }

    public static void shareMonthCalendar(
            Activity activity,
            View calendarCard,
            View legendView,
            int year,
            int month
    ) {
        if (calendarCard.getWidth() <= 0 || calendarCard.getHeight() <= 0) {
            Toast.makeText(activity, R.string.share_not_ready, Toast.LENGTH_SHORT).show();
            calendarCard.post(() -> shareMonthCalendar(activity, calendarCard, legendView, year, month));
            return;
        }
        if (legendView.getWidth() <= 0 || legendView.getHeight() <= 0) {
            Toast.makeText(activity, R.string.share_not_ready, Toast.LENGTH_SHORT).show();
            legendView.post(() -> shareMonthCalendar(activity, calendarCard, legendView, year, month));
            return;
        }

        int gapPx = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                12f,
                activity.getResources().getDisplayMetrics()
        ));
        int width = Math.max(calendarCard.getWidth(), legendView.getWidth());
        int height = calendarCard.getHeight() + gapPx + legendView.getHeight();

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(ContextCompat.getColor(activity, R.color.screen_background));
        calendarCard.draw(canvas);
        canvas.save();
        canvas.translate(0f, calendarCard.getHeight() + gapPx);
        legendView.draw(canvas);
        canvas.restore();

        String fileName = String.format(Locale.US, "dad_calendar_%04d_%02d.png", year, month);
        File sharedDir = new File(activity.getCacheDir(), "shared");
        if (!sharedDir.exists() && !sharedDir.mkdirs()) {
            bitmap.recycle();
            Toast.makeText(activity, R.string.share_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        File imageFile = new File(sharedDir, fileName);
        try (FileOutputStream outputStream = new FileOutputStream(imageFile)) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                throw new IOException("Bitmap compress failed");
            }
        } catch (IOException e) {
            bitmap.recycle();
            Toast.makeText(activity, R.string.share_failed, Toast.LENGTH_SHORT).show();
            return;
        } finally {
            bitmap.recycle();
        }

        Uri contentUri = FileProvider.getUriForFile(
                activity,
                activity.getPackageName() + ".fileprovider",
                imageFile
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/png");
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        shareIntent.putExtra(
                Intent.EXTRA_TITLE,
                DateUtils.formatMonthTitle(year, month)
        );

        activity.startActivity(
                Intent.createChooser(shareIntent, activity.getString(R.string.share_calendar_chooser))
        );
    }
}
