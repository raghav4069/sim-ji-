package com.shadex.simguard;
import android.accessibilityservice.AccessibilityService;
import android.os.*;
import android.view.accessibility.*;

public class ToggleService extends AccessibilityService {
  static ToggleService me;
  final Handler h = new Handler(Looper.getMainLooper());
  protected void onServiceConnected() { me = this; }
  public boolean onUnbind(android.content.Intent i) { me = null; return false; }
  public void onAccessibilityEvent(AccessibilityEvent e) {}
  public void onInterrupt() {}
  void cycle() {
    performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS);
    h.postDelayed(() -> tap(getRootInActiveWindow()), 2000);
    h.postDelayed(() -> tap(getRootInActiveWindow()), 10000);
    h.postDelayed(() -> performGlobalAction(GLOBAL_ACTION_BACK), 12000);
  }
  boolean tap(AccessibilityNodeInfo n) {
    if (n == null) return false;
    String s = (n.getText() + " " + n.getContentDescription()).toLowerCase();
    if (s.contains("flight mode") || s.contains("airplane") || s.contains("aeroplane")) {
      for (AccessibilityNodeInfo p = n; p != null; p = p.getParent())
        if (p.isClickable()) return p.performAction(AccessibilityNodeInfo.ACTION_CLICK);
    }
    for (int i = 0; i < n.getChildCount(); i++) if (tap(n.getChild(i))) return true;
    return false;
  }
}
