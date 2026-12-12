package com.shadex.simguard;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
  LinearLayout box;
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    box = new LinearLayout(this); box.setOrientation(1); box.setPadding(48, 96, 48, 48);
    TextView t = new TextView(this); t.setText("SIM Guard"); t.setTextSize(32); box.addView(t);
    add("1. Allow display over other apps", () -> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
    add("2. Disable battery optimisation", () -> startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName()))));
    add("3. Enable auto flight-mode (Accessibility)", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    add("Choose background image", () -> pick("image/*", 1));
    add("Choose alarm ringtone", () -> pick("audio/*", 2));
    add("Black background", () -> getSharedPreferences("p", 0).edit().remove("bg").apply());
    add("START guard", () -> {
      if (!Settings.canDrawOverlays(this)) { Toast.makeText(this, "Do step 1 first", 1).show(); return; }
      startForegroundService(new Intent(this, GuardService.class));
      startActivity(new Intent(this, ClockActivity.class));
    });
    add("STOP guard", () -> stopService(new Intent(this, GuardService.class)));
    ScrollView s = new ScrollView(this); s.addView(box); setContentView(s);
  }
  void add(String s, Runnable r) { Button x = new Button(this); x.setText(s); x.setOnClickListener(v -> r.run()); box.addView(x); }
  void pick(String type, int code) {
    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type), code);
  }
  protected void onActivityResult(int code, int res, Intent d) {
    if (res != RESULT_OK || d == null) return;
    getContentResolver().takePersistableUriPermission(d.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
    getSharedPreferences("p", 0).edit().putString(code == 1 ? "bg" : "tone", d.getData().toString()).apply();
  }
}
