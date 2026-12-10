package com.codeaque.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * 0.10.91 age lock reset: the 18+ PIN is created on the device itself. If it is forgotten, USB (adb) can clear it so
 * a new one can be created. The manifest limits senders to holders of android.permission.DUMP (adb shell / root).
 *   adb shell am broadcast -a com.codeaque.launcher.RESET_PIN -n com.codeaque.launcher/.FZonePinReceiver
 */
public class FZonePinReceiver extends BroadcastReceiver {
    public static final String ACTION = "com.codeaque.launcher.RESET_PIN";
    public static final String PREF_HASH = "fzoneAgePin";

    @Override public void onReceive(Context c, Intent i) {
        if (i == null || !ACTION.equals(i.getAction())) return;
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            int uid = getSentFromUid();
            if (uid != 2000 && uid != 0) { setResultCode(2); setResultData("Only adb (shell) can reset the PIN."); return; }
        }
        SharedPreferences p = c.getSharedPreferences("codeaque", Context.MODE_PRIVATE);
        p.edit().remove(PREF_HASH).putInt("fzoneAgeWrong", 0).remove("fzoneAgeWaitUntil").commit();
        setResultCode(0);
        setResultData("F-Zone PIN cleared. The next 18+ tap asks for a new one.");
    }
}
