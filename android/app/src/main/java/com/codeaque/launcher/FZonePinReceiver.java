package com.codeaque.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * 0.10.90 age lock: set the 4-digit F-Zone PIN over USB (adb). The manifest limits senders to holders of
 * android.permission.DUMP (adb shell / root). Only a salted PBKDF2 hash is stored, in app-private prefs.
 *   adb shell am broadcast -a com.codeaque.launcher.SET_PIN --es pin 1234
 */
public class FZonePinReceiver extends BroadcastReceiver {
    public static final String ACTION = "com.codeaque.launcher.SET_PIN";
    public static final String PREF_HASH = "fzoneAgePin";

    @Override public void onReceive(Context c, Intent i) {
        if (i == null || !ACTION.equals(i.getAction())) return;
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            int uid = getSentFromUid();
            if (uid != 2000 && uid != 0) { setResultCode(2); setResultData("Only adb (shell) can set the PIN."); return; }
        }
        String pin = i.getStringExtra("pin");
        if (pin == null || !pin.matches("[0-9]{4}")) { setResultCode(1); setResultData("PIN must be exactly 4 digits."); return; }
        SharedPreferences p = c.getSharedPreferences("codeaque", Context.MODE_PRIVATE);
        p.edit().putString(PREF_HASH, LockPin.newHash(pin)).putInt("fzoneAgeWrong", 0).remove("fzoneAgeWaitUntil").commit();
        setResultCode(0);
        setResultData("F-Zone PIN set.");
    }
}
