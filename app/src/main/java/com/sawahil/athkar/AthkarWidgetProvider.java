package com.sawahil.athkar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class AthkarWidgetProvider extends AppWidgetProvider {
    static final String PREF = "athkar_widget";
    static final String NEXT = "com.sawahil.athkar.NEXT";
    static final String COUNT = "com.sawahil.athkar.COUNT";
    static final String RESET = "com.sawahil.athkar.RESET";
    static final String[] ATHKAR = {
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّد",
        "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ"
    };
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
    }
    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (i == null || i.getAction() == null) return;
        android.content.SharedPreferences p = c.getSharedPreferences(PREF, 0);
        if (NEXT.equals(i.getAction())) p.edit().putInt("index", (p.getInt("index", 0) + 1) % ATHKAR.length).apply();
        if (COUNT.equals(i.getAction())) p.edit().putInt("count", p.getInt("count", 0) + 1).apply();
        if (RESET.equals(i.getAction())) p.edit().putInt("count", 0).apply();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new android.content.ComponentName(c, AthkarWidgetProvider.class))) update(c, m, id);
    }
    static void update(Context c, AppWidgetManager m, int id) {
        android.content.SharedPreferences p = c.getSharedPreferences(PREF, 0);
        int index = p.getInt("index", 0);
        int count = p.getInt("count", 0);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.athkar_widget);
        v.setTextViewText(R.id.dhikr_text, ATHKAR[index]);
        v.setTextViewText(R.id.counter_text, "التسبيح: " + count);
        v.setOnClickPendingIntent(R.id.next_button, pending(c, NEXT, 10));
        v.setOnClickPendingIntent(R.id.count_button, pending(c, COUNT, 11));
        v.setOnClickPendingIntent(R.id.reset_button, pending(c, RESET, 12));
        m.updateAppWidget(id, v);
    }
    static PendingIntent pending(Context c, String action, int code) {
        Intent i = new Intent(c, AthkarWidgetProvider.class).setAction(action);
        return PendingIntent.getBroadcast(c, code, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}