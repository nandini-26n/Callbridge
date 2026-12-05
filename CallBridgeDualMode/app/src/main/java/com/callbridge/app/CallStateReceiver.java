package com.callbridge.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;

public class CallStateReceiver extends BroadcastReceiver {
    private static final long PLAYBACK_DELAY_MS = 12000;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable pendingPlayback;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) return;

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        SharedPreferences prefs = context.getSharedPreferences(CallBridgePrefs.NAME, Context.MODE_PRIVATE);
        long callId = prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1);
        if (callId <= 0 || prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_FINALIZED, false)) return;

        if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(state)) {
            prefs.edit().putBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, true).apply();
            StatusReporter.send(context, callId, "active", "Call connected on Android phone");
            if ("play_audio".equals(prefs.getString(CallBridgePrefs.ACTIVE_CALL_MODE, "speak"))) {
                scheduleAudioPlayback(context.getApplicationContext(), prefs, callId);
            }
            return;
        }

        if (TelephonyManager.EXTRA_STATE_IDLE.equals(state)) {
            long startedAt = prefs.getLong(CallBridgePrefs.ACTIVE_CALL_STARTED_AT, 0);
            if (System.currentTimeMillis() - startedAt < 3000) return;

            boolean connected = prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, false);
            String status = connected ? "solved" : "hold";
            String note = connected ? "Call ended after successful connection" : "Call ended without connection";
            cancelAudioPlayback();
            AudioPlaybackHelper.stop(context);
            StatusReporter.send(context, callId, status, note);
            appendHistory(prefs, status);
            clearActiveCall(prefs);
        }
    }

    private void scheduleAudioPlayback(Context context, SharedPreferences prefs, long callId) {
        cancelAudioPlayback();
        pendingPlayback = () -> {
            long activeCallId = prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1);
            boolean finalized = prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_FINALIZED, false);
            boolean connected = prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, false);
            if (activeCallId == callId && connected && !finalized) {
                AudioPlaybackHelper.play(context, prefs.getString(CallBridgePrefs.ACTIVE_RECORDING_FILE_URL, ""));
            }
        };
        handler.postDelayed(pendingPlayback, PLAYBACK_DELAY_MS);
    }

    private void cancelAudioPlayback() {
        if (pendingPlayback != null) {
            handler.removeCallbacks(pendingPlayback);
            pendingPlayback = null;
        }
    }

    private void appendHistory(SharedPreferences prefs, String status) {
        String name = prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_NAME, "Receiver");
        String phone = prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_PHONE, "");
        String oldHistory = prefs.getString(CallBridgePrefs.HISTORY, "");
        String row = name + "|" + phone + "|" + status + "|" + System.currentTimeMillis();
        prefs.edit().putString(CallBridgePrefs.HISTORY, row + "\n" + oldHistory).apply();
    }

    private void clearActiveCall(SharedPreferences prefs) {
        prefs.edit()
                .remove(CallBridgePrefs.ACTIVE_CALL_ID)
                .remove(CallBridgePrefs.ACTIVE_RECEIVER_NAME)
                .remove(CallBridgePrefs.ACTIVE_RECEIVER_PHONE)
                .remove(CallBridgePrefs.ACTIVE_EMPLOYEE_NAME)
                .remove(CallBridgePrefs.ACTIVE_RECEIVER_ID)
                .remove(CallBridgePrefs.ACTIVE_CALL_MODE)
                .remove(CallBridgePrefs.ACTIVE_RECORDING_LABEL)
                .remove(CallBridgePrefs.ACTIVE_RECORDING_FILE_URL)
                .remove(CallBridgePrefs.ACTIVE_CALL_STARTED_AT)
                .remove(CallBridgePrefs.ACTIVE_CALL_CONNECTED)
                .remove(CallBridgePrefs.ACTIVE_CALL_FINALIZED)
                .apply();
    }
}
