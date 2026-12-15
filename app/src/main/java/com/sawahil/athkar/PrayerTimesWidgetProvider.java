package com.sawahil.athkar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.data.DateComponents;
import com.batoulapps.adhan.Madhab;
import com.batoulapps.adhan.PrayerTimes;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class PrayerTimesWidgetProvider extends AppWidgetProvider {
    private static final String TICK = "com.sawahil.athkar.PRAYER_TICK";
    private static final double LAT = 13.1287;
    private static final double LON = 45.3807;
    private static final TimeZone YEMEN_TZ = TimeZone.getTimeZone("Asia/Aden");
    private static final String[] NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};

    @Override public void onUpdate(Context c, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(c, manager, id);
        scheduleMinuteUpdates(c);
    }

    @Override public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        String action = intent == null ? null : intent.getAction();
        if (TICK.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(c);
            int[] ids = manager.getAppWidgetIds(new ComponentName(c, PrayerTimesWidgetProvider.class));
            for (int id : ids) updateOne(c, manager, id);
            if (ids.length > 0) scheduleMinuteUpdates(c);
        }
    }

    private static void scheduleMinuteUpdates(Context c) {
        Intent i = new Intent(c, PrayerTimesWidgetProvider.class).setAction(TICK);
        PendingIntent pi = PendingIntent.getBroadcast(c, 501, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 60000, 60000, pi);
    }

    private static PrayerTimes forDate(Calendar day) {
        Coordinates coordinates = new Coordinates(LAT, LON);
        DateComponents date = new DateComponents(day.get(Calendar.YEAR),
                day.get(Calendar.MONTH) + 1, day.get(Calendar.DAY_OF_MONTH));
        com.batoulapps.adhan.CalculationParameters params =
                CalculationMethod.MUSLIM_WORLD_LEAGUE.getParameters();
        params.madhab = Madhab.SHAFI;
        return new PrayerTimes(coordinates, date, params);
    }

    private static Date[] times(PrayerTimes p) {
        return new Date[]{p.fajr, p.dhuhr, p.asr, p.maghrib, p.isha};
    }

    private static String formatTime(Date d) {
        SimpleDateFormat f = new SimpleDateFormat("hh:mm", new Locale("ar"));
        f.setTimeZone(YEMEN_TZ);
        return f.format(d);
    }

    private static String digits(String value) {
        return value.replace('0','٠').replace('1','١').replace('2','٢')
                .replace('3','٣').replace('4','٤').replace('5','٥')
                .replace('6','٦').replace('7','٧').replace('8','٨').replace('9','٩');
    }

    private static void updateOne(Context c, AppWidgetManager manager, int id) {
        Calendar now = Calendar.getInstance(YEMEN_TZ, new Locale("ar"));
        Date current = now.getTime();
        Date[] today = times(forDate((Calendar) now.clone()));
        Date[] tomorrow = null;
        Calendar nextDay = (Calendar) now.clone();
        nextDay.add(Calendar.DAY_OF_YEAR, 1);
        int next = -1;
        Date nextDate = null;
        Date previousDate = null;
        for (int n = 0; n < today.length; n++) {
            if (today[n].after(current)) {
                next = n;
                nextDate = today[n];
                previousDate = n == 0 ? times(forDate(yesterday(now)))[4] : today[n - 1];
                break;
            }
        }
        if (next == -1) {
            tomorrow = times(forDate(nextDay));
            next = 0;
            nextDate = tomorrow[0];
            previousDate = today[4];
        }
        long remaining = Math.max(0, nextDate.getTime() - current.getTime());
        long totalMinutes = remaining / 60000;
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        long span = Math.max(1, nextDate.getTime() - previousDate.getTime());
        int progress = (int) Math.max(0, Math.min(1000,
                1000.0 * (current.getTime() - previousDate.getTime()) / span));

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.prayer_times_widget);
        SimpleDateFormat clock = new SimpleDateFormat("hh:mm", new Locale("ar"));
        clock.setTimeZone(YEMEN_TZ);
        v.setTextViewText(R.id.prayer_clock, digits(clock.format(current)));
        v.setTextViewText(R.id.next_prayer_name, NAMES[next]);
        v.setTextViewText(R.id.countdown, "متبقي " + digits(String.format(Locale.US, "%02d:%02d", hours, minutes)));
        v.setProgressBar(R.id.prayer_progress, 1000, progress, false);
        Date[] display = next == 0 && tomorrow != null ? tomorrow : today;
        int[] ids = {R.id.fajr_time, R.id.dhuhr_time, R.id.asr_time, R.id.maghrib_time, R.id.isha_time};
        for (int n = 0; n < 5; n++) v.setTextViewText(ids[n], digits(formatTime(display[n])));
        manager.updateAppWidget(id, v);
    }

    private static Calendar yesterday(Calendar today) {
        Calendar c = (Calendar) today.clone();
        c.add(Calendar.DAY_OF_YEAR, -1);
        return c;
    }
}
