package com.shadex.simguard;
import android.app.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;

public class ClockActivity extends Activity {
  final Handler h = new Handler(Looper.getMainLooper());
  TextView st; Button stop; LinearLayout mid; long last;
  final Runnable tick = new Runnable() {
    public void run() {
      st.setText(GuardService.status + "\nBattery " + getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + "%");
      st.setTextColor(GuardService.alarm ? Color.RED : 0xFF66FFCC);
      stop.setVisibility(GuardService.alarm ? View.VISIBLE : View.GONE);
      long m = System.currentTimeMillis() / 60000;
      mid.setTranslationX((m % 5 - 2) * 8); mid.setTranslationY((m % 7 - 3) * 10);
      h.postDelayed(this, 1000);
    }
  };
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    setShowWhenLocked(true); setTurnScreenOn(true);
    Window w = getWindow();
    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
    WindowManager.LayoutParams lp = w.getAttributes(); lp.screenBrightness = 0.08f; w.setAttributes(lp);
    FrameLayout root = new FrameLayout(this); root.setBackgroundColor(Color.BLACK);
    String bg = getSharedPreferences("p", 0).getString("bg", null);
    if (bg != null) {
      ImageView i = new ImageView(this); i.setScaleType(ImageView.ScaleType.CENTER_CROP);
      i.setImageURI(Uri.parse(bg)); i.setAlpha(0.45f); root.addView(i);
    }
    mid = new LinearLayout(this); mid.setOrientation(1); mid.setGravity(Gravity.CENTER);
    TextClock c = new TextClock(this); c.setFormat12Hour("h:mm"); c.setFormat24Hour("HH:mm");
    c.setTextSize(84); c.setTextColor(Color.WHITE); c.setGravity(Gravity.CENTER);
    c.setTypeface(android.graphics.Typeface.create("sans-serif-thin", 0));
    TextClock d = new TextClock(this); d.setFormat12Hour("EEE, d MMM"); d.setFormat24Hour("EEE, d MMM");
    d.setTextSize(18); d.setTextColor(Color.LTGRAY); d.setGravity(Gravity.CENTER);
    st = new TextView(this); st.setTextSize(16); st.setGravity(Gravity.CENTER); st.setPadding(24, 48, 24, 48);
    stop = new Button(this); stop.setText("STOP ALARM");
    stop.setOnClickListener(v -> { if (GuardService.me != null) GuardService.me.stopAlarm(); });
    mid.addView(c); mid.addView(d); mid.addView(st); mid.addView(stop, new LinearLayout.LayoutParams(-2, -2));
    root.addView(mid, new FrameLayout.LayoutParams(-1, -1));
    root.setOnClickListener(v -> {
      long n = SystemClock.elapsedRealtime(); if (n - last < 400) finish(); last = n;
    });
    setContentView(root);
    trim();
  }
  void trim() {
    ActivityManager am = getSystemService(ActivityManager.class);
    for (ApplicationInfo a : getPackageManager().getInstalledApplications(0))
      if ((a.flags & ApplicationInfo.FLAG_SYSTEM) == 0 && !a.packageName.equals(getPackageName()))
        am.killBackgroundProcesses(a.packageName);
  }
  protected void onResume() { super.onResume(); h.post(tick); }
  protected void onPause() { super.onPause(); h.removeCallbacks(tick); }
}
