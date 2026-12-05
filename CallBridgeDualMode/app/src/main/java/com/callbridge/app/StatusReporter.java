package com.callbridge.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

import com.callbridge.app.api.ApiClient;
import com.callbridge.app.model.AndroidCallStatusRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class StatusReporter {
    private StatusReporter() {}

    public static void send(Context context, Long callId, String status, String note) {
        if (callId == null || callId <= 0) return;

        SharedPreferences prefs = context.getSharedPreferences(CallBridgePrefs.NAME, Context.MODE_PRIVATE);
        String backendUrl = prefs.getString(CallBridgePrefs.BACKEND_URL, "");
        if (backendUrl == null || backendUrl.trim().isEmpty()) return;

        try {
            ApiClient.configure(backendUrl);
            ApiClient.getApi().updateCallStatus(new AndroidCallStatusRequest(
                            callId,
                            status,
                            note,
                            getDeviceToken(context)
                    ))
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {}

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {}
                    });
        } catch (RuntimeException ignored) {
        }
    }

    public static String getDeviceToken(Context context) {
        String token = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return token == null || token.trim().isEmpty() ? "android-phone" : token;
    }
}
