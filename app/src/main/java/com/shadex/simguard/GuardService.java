package com.shadex.simguard;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.telephony.*;

public class GuardService extends Service {
  static volatile String status = "Checking SIM…";
  static volatile boolean alarm, running;
  static GuardService me;
  final Handler h = new Handler(Looper.getMainLooper());
  TelephonyManager tm; MediaPlayer mp;
  int need, bad, tries, net; boolean muted;
  final BroadcastReceiver off = new BroadcastReceiver() {
    public void onReceive(Context c, Intent i) { h.postDelayed(() -> show(), 700); }
  };
  final PhoneStateListener psl = new PhoneStateListener() {
    public void onServiceStateChanged(ServiceState s) { net = s.getState(); }
  };
  final Runnable check = new Runnable() {
    public void run() {
      int wait = 10000, ready = ready();
      boolean air = Settings.Global.getInt(getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) == 1;
      if (air) status = "Flight mode is ON";
      else if (ready >= need && net != ServiceState.STATE_OUT_OF_SERVICE) {
        bad = tries = 0; muted = false; silence(); status = "● SIM OK  " + tm.getNetworkOperatorName();
      } else if (++bad >= 2) {
        status = ready < need ? "SIM NOT DETECTED – SIM may be loose" : "NO SIGNAL";
        if (tries < 2 && ToggleService.me != null) {
          tries++; status += "\nTrying flight mode " + tries + "/2"; show(); ToggleService.me.cycle(); wait = 40000;
        } else if (!muted && !alarm) { ring(); show(); }
      }
      h.postDelayed(this, wait);
    }
  };
  int ready() {
    int n = 0;
    for (int i = 0; i < tm.getPhoneCount(); i++) if (tm.getSimState(i) == TelephonyManager.SIM_STATE_READY) n++;
    return n;
  }
  void show() { startActivity(new Intent(this, ClockActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
  void ring() {
    alarm = true;
    String s = getSharedPreferences("p", 0).getString("tone", null);
    Uri u = s != null ? Uri.parse(s) : RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
    try {
      mp = new MediaPlayer();
      mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
      mp.setDataSource(this, u); mp.setLooping(true); mp.prepare(); mp.start();
    } catch (Exception e) { status += "\n(ringtone failed, pick another)"; }
  }
  void silence() { alarm = false; if (mp != null) { mp.release(); mp = null; } }
  void stopAlarm() { muted = true; silence(); }
  public void onCreate() {
    me = this; running = true;
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("g", "Guard", NotificationManager.IMPORTANCE_LOW));
    startForeground(1, new Notification.Builder(this, "g").setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle("SIM Guard running").build());
    tm = getSystemService(TelephonyManager.class);
    need = Math.max(1, ready());
    tm.listen(psl, PhoneStateListener.LISTEN_SERVICE_STATE);
    registerReceiver(off, new IntentFilter(Intent.ACTION_SCREEN_OFF));
    h.post(check);
  }
  public void onDestroy() {
    running = false; me = null; h.removeCallbacksAndMessages(null); silence();
    tm.listen(psl, PhoneStateListener.LISTEN_NONE); unregisterReceiver(off);
  }
  public IBinder onBind(Intent i) { return null; }
}
