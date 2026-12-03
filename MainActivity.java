package com.arshu.dragonoverlay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF170707);
        getWindow().setNavigationBarColor(0xFF170707);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(0xFF170707);

        TextView title = new TextView(this);
        title.setText("🐉  DRAGON FIRE OVERLAY");
        title.setTextColor(0xFFFF6A24);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView desc = new TextView(this);
        desc.setText("A moving fire ring around the screen with a draggable Dragon button. The overlay is visual only and lets taps pass through to your game.");
        desc.setTextColor(0xFFFFFFFF);
        desc.setTextSize(15);
        desc.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = dp(18); dp.bottomMargin = dp(28);
        root.addView(desc, dp);

        Button start = new Button(this); start.setText("Allow overlay & START");
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        Button stop = new Button(this); stop.setText("STOP overlay");
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = dp(12);
        root.addView(stop, sp);

        TextView hint = new TextView(this);
        hint.setText("Tip: Drag the Dragon button to move it. Tap it to hide/show the fire border. Use STOP here or the notification to close everything.");
        hint.setTextColor(0xFFFFD7C2); hint.setTextSize(13); hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2); hp.topMargin = dp(24);
        root.addView(hint, hp);
        setContentView(root);

        start.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivity(i);
                return;
            }
            Intent i = new Intent(this, FireOverlayService.class);
            i.setAction(FireOverlayService.ACTION_START);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        });
        stop.setOnClickListener(v -> stopService(new Intent(this, FireOverlayService.class)));
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
