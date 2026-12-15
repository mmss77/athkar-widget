package com.sawahil.athkar;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.Button;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(19, 45, 39));
        TextView title = new TextView(this);
        title.setText("ويدجت الأذكار");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView note = new TextView(this);
        note.setText("أضف الويدجت إلى الشاشة الرئيسية:\nاضغط مطولاً على مساحة فارغة في الشاشة، ثم اختر (الأدوات) وابحث عن (ويدجت الأذكار).");
        note.setTextColor(Color.WHITE);
        note.setTextSize(18);
        note.setGravity(Gravity.CENTER);
        note.setPadding(8, 30, 8, 30);
        root.addView(note);
        Button close = new Button(this);
        close.setText("حسناً");
        close.setOnClickListener(v -> finish());
        root.addView(close);
        setContentView(root);
    }
}