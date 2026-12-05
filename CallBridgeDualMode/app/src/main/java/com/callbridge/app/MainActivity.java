package com.callbridge.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.callbridge.app.api.ApiClient;
import com.callbridge.app.model.AndroidDeviceRequest;
import com.callbridge.app.model.AndroidNextCall;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends Activity {
    private static final int PERMISSION_REQUEST = 1001;
    private static final int BG = Color.rgb(34, 35, 32);
    private static final int TOP = Color.rgb(25, 25, 45);
    private static final int CARD = Color.rgb(48, 48, 45);
    private static final int BORDER = Color.rgb(82, 82, 76);
    private static final int TEXT = Color.rgb(245, 245, 240);
    private static final int MUTED = Color.rgb(190, 188, 178);
    private static final int BLUE = Color.rgb(75, 145, 255);
    private static final int GREEN = Color.rgb(34, 197, 94);
    private static final int RED = Color.rgb(248, 66, 66);
    private static final int YELLOW = Color.rgb(224, 173, 42);

    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String tab = "calls";
    private EditText backendUrlInput;
    private EditText deviceNameInput;
    private EditText employeeIdInput;

    private final Runnable pollingRunnable = new Runnable() {
        @Override
        public void run() {
            if ("calls".equals(tab)) checkForNextCall();
            handler.postDelayed(this, 5000);
        }
    };

    private final Runnable noAnswerTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            long callId = prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1);
            boolean connected = prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, false);
            if (callId > 0 && !connected && !prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_FINALIZED, false)) {
                StatusReporter.send(MainActivity.this, callId, "hold", "No answer within timeout");
                appendHistory("hold");
                AudioPlaybackHelper.stop(MainActivity.this);
                clearActiveCall();
                renderCalls("HOLD", "No answer detected", "Dashboard moved this call to hold.");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(CallBridgePrefs.NAME, MODE_PRIVATE);
        requestPhonePermissions();
        renderCalls("WAITING", "Ready for next call", "Polling backend every few seconds.");
        handler.post(pollingRunnable);
    }

    private void renderCalls(String badge, String title, String subtitle) {
        tab = "calls";
        LinearLayout body = base("Calls", true);
        body.addView(header(badge));

        long activeId = prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1);
        if (activeId > 0) {
            String name = prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_NAME, "Receiver");
            String phone = prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_PHONE, "");
            String initials = initials(name);
            TextView avatar = label(initials, 24, BLUE, false);
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(round(Color.rgb(43, 61, 86), 70, 0));
            LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(76), dp(76));
            avatarParams.gravity = Gravity.CENTER_HORIZONTAL;
            avatarParams.setMargins(0, dp(18), 0, dp(10));
            body.addView(avatar, avatarParams);

            TextView nameText = label(name, 18, TEXT, true);
            nameText.setGravity(Gravity.CENTER);
            body.addView(nameText);
            TextView phoneText = label(phone, 13, MUTED, true);
            phoneText.setGravity(Gravity.CENTER);
            body.addView(phoneText);
            TextView state = pill(prefs.getBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, false) ? "Active" : "Dialing", BLUE);
            LinearLayout.LayoutParams stateParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            stateParams.gravity = Gravity.CENTER_HORIZONTAL;
            stateParams.setMargins(0, dp(12), 0, dp(18));
            body.addView(state, stateParams);
            String mode = prefs.getString(CallBridgePrefs.ACTIVE_CALL_MODE, "speak");
            String modeLabel = "play_audio".equals(mode) ? "Play Audio" : "Speak";
            TextView modeText = label(modeLabel, 12, "play_audio".equals(mode) ? GREEN : MUTED, true);
            modeText.setGravity(Gravity.CENTER);
            body.addView(modeText);

            Button end = circleButton("End / Hold", RED);
            end.setOnClickListener(v -> {
                StatusReporter.send(this, activeId, "hold", "Manually moved to hold from phone");
                appendHistory("hold");
                AudioPlaybackHelper.stop(this);
                clearActiveCall();
                renderCalls("HOLD", "Call moved to hold", "Ready for the next queued call.");
            });
            body.addView(end);
            body.addView(detailsCard());
        } else {
            body.addView(infoCard(title, subtitle, "No active call queue."));
            TextView pulse = label("• • •  Polling backend...", 13, BLUE, true);
            pulse.setGravity(Gravity.CENTER);
            body.addView(pulse);
        }

        body.addView(bottomNav());
        setContentView(wrap(body));
    }

    private void renderHistory() {
        tab = "history";
        LinearLayout body = base("History", false);
        body.addView(header("ONLINE"));
        body.addView(label("Recent calls from this device", 13, MUTED, true));
        LinearLayout list = card();
        String history = prefs.getString(CallBridgePrefs.HISTORY, "");
        if (history.trim().isEmpty()) {
            list.addView(label("No recent call history yet.", 14, MUTED, false));
        } else {
            String[] rows = history.split("\\n");
            int count = Math.min(rows.length, 8);
            for (int i = 0; i < count; i++) {
                String[] parts = rows[i].split("\\|");
                if (parts.length < 3) continue;
                list.addView(historyRow(parts[0], parts[1], parts[2]));
            }
        }
        body.addView(list);
        body.addView(bottomNav());
        setContentView(wrap(body));
    }

    private void renderSettings(String badge, String message) {
        tab = "settings";
        LinearLayout body = base("Settings", false);
        body.addView(header(badge));

        body.addView(label("BACKEND URL", 12, MUTED, true));
        backendUrlInput = input("http://192.168.0.110:8080/api/");
        backendUrlInput.setText(prefs.getString(CallBridgePrefs.BACKEND_URL, ""));
        body.addView(backendUrlInput);

        body.addView(label("DEVICE NAME", 12, MUTED, true));
        deviceNameInput = input("Phone-A");
        deviceNameInput.setText(prefs.getString(CallBridgePrefs.DEVICE_NAME, "Phone-A"));
        body.addView(deviceNameInput);

        body.addView(label("EMPLOYEE ID (REQUIRED FOR CALLS)", 12, MUTED, true));
        employeeIdInput = input("Numeric employee id");
        employeeIdInput.setText(prefs.getString(CallBridgePrefs.EMPLOYEE_ID, ""));
        body.addView(employeeIdInput);

        Button save = button("Save settings", CARD, TEXT);
        save.setOnClickListener(v -> saveSettings());
        body.addView(save);
        Button register = button("Register phone", CARD, TEXT);
        register.setOnClickListener(v -> registerPhone());
        body.addView(register);

        body.addView(infoCard("Connection status", message, prefs.getString(CallBridgePrefs.BACKEND_URL, "No backend URL saved.")));
        TextView version = label("CallBridgeAudio v1.0 - Android", 12, MUTED, true);
        version.setGravity(Gravity.CENTER);
        body.addView(version);
        body.addView(bottomNav());
        setContentView(wrap(body));
    }

    private LinearLayout base(String screenTitle, boolean compact) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(12), dp(14), dp(10));
        body.setBackgroundColor(BG);
        TextView screen = label(screenTitle.toUpperCase(), 14, MUTED, true);
        screen.setGravity(Gravity.CENTER);
        body.addView(screen);
        return body;
    }

    private LinearLayout header(String badge) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackgroundColor(TOP);
        TextView brand = label("Call", 18, TEXT, true);
        TextView bridge = label("Bridge", 18, BLUE, true);
        TextView online = pill(badge, badge.equals("OFFLINE") ? Color.rgb(100, 100, 104) : GREEN);
        row.addView(brand);
        row.addView(bridge);
        LinearLayout.LayoutParams spacer = new LinearLayout.LayoutParams(0, 1, 1);
        TextView empty = new TextView(this);
        row.addView(empty, spacer);
        row.addView(online);
        return row;
    }

    private void checkForNextCall() {
        if (prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1) > 0) return;
        String url = prefs.getString(CallBridgePrefs.BACKEND_URL, "");
        if (url.isEmpty()) {
            renderSettings("OFFLINE", "Save backend URL first.");
            return;
        }
        try {
            ApiClient.configure(url);
            ApiClient.getApi().getNextCall(StatusReporter.getDeviceToken(this)).enqueue(new Callback<AndroidNextCall>() {
                @Override
                public void onResponse(Call<AndroidNextCall> call, Response<AndroidNextCall> response) {
                    if (response.code() == 204) return;
                    if (!response.isSuccessful() || response.body() == null) {
                        renderCalls("ERROR", "Backend error", "Could not read next call.");
                        return;
                    }
                    startQueuedCall(response.body());
                }

                @Override
                public void onFailure(Call<AndroidNextCall> call, Throwable t) {
                    renderCalls("OFFLINE", "Cannot reach backend", "Check URL, Wi-Fi, backend, or firewall.");
                }
            });
        } catch (RuntimeException e) {
            renderSettings("OFFLINE", "Backend URL is invalid.");
        }
    }

    private void startQueuedCall(AndroidNextCall nextCall) {
        String name = nextCall.getReceiverName() == null || nextCall.getReceiverName().trim().isEmpty()
                ? nextCall.getReceiverId()
                : nextCall.getReceiverName();
        prefs.edit()
                .putLong(CallBridgePrefs.ACTIVE_CALL_ID, nextCall.getCallRecordId())
                .putString(CallBridgePrefs.ACTIVE_RECEIVER_NAME, name)
                .putString(CallBridgePrefs.ACTIVE_RECEIVER_PHONE, nextCall.getReceiverPhoneNumber())
                .putString(CallBridgePrefs.ACTIVE_EMPLOYEE_NAME, nextCall.getEmployeeName())
                .putString(CallBridgePrefs.ACTIVE_RECEIVER_ID, nextCall.getReceiverId())
                .putString(CallBridgePrefs.ACTIVE_CALL_MODE, normalizeCallMode(nextCall.getCallMode()))
                .putString(CallBridgePrefs.ACTIVE_RECORDING_LABEL, safe(nextCall.getRecordingLabel()))
                .putString(CallBridgePrefs.ACTIVE_RECORDING_FILE_URL, safe(nextCall.getRecordingFileUrl()))
                .putLong(CallBridgePrefs.ACTIVE_CALL_STARTED_AT, System.currentTimeMillis())
                .putBoolean(CallBridgePrefs.ACTIVE_CALL_CONNECTED, false)
                .putBoolean(CallBridgePrefs.ACTIVE_CALL_FINALIZED, false)
                .apply();
        renderCalls("DIALING", "Calling " + name, "Connecting via SIM.");
        placeCall(nextCall.getReceiverPhoneNumber());
    }

    private void placeCall(String phoneNumber) {
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestPhonePermissions();
            renderCalls("PERMISSION", "Phone permission required", "Allow phone permission and try again.");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
            handler.removeCallbacks(noAnswerTimeoutRunnable);
            handler.postDelayed(noAnswerTimeoutRunnable, 60000);
        } catch (RuntimeException e) {
            StatusReporter.send(this, prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1), "hold", "Phone could not place call");
            appendHistory("hold");
            clearActiveCall();
            renderCalls("HOLD", "Could not place call", "Phone dialer rejected the request.");
        }
    }

    private void saveSettings() {
        String url = normalizeBackendUrl(backendUrlInput.getText().toString());
        if (url == null) {
            renderSettings("OFFLINE", "Use URL like http://192.168.0.110:8080/api/");
            return;
        }
        prefs.edit()
                .putString(CallBridgePrefs.BACKEND_URL, url)
                .putString(CallBridgePrefs.DEVICE_NAME, deviceNameInput.getText().toString().trim())
                .putString(CallBridgePrefs.EMPLOYEE_ID, employeeIdInput.getText().toString().trim())
                .apply();
        renderSettings("ONLINE", "Settings saved.");
    }

    private void registerPhone() {
        saveSettings();
        Long employeeId = null;
        try {
            String raw = prefs.getString(CallBridgePrefs.EMPLOYEE_ID, "");
            if (raw != null && raw.matches("\\d+")) employeeId = Long.parseLong(raw);
        } catch (NumberFormatException ignored) {}
        try {
            ApiClient.configure(prefs.getString(CallBridgePrefs.BACKEND_URL, ""));
            ApiClient.getApi().registerDevice(new AndroidDeviceRequest(
                    prefs.getString(CallBridgePrefs.DEVICE_NAME, "Phone-A"),
                    employeeId,
                    StatusReporter.getDeviceToken(this)
            )).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    renderSettings(response.isSuccessful() ? "ONLINE" : "OFFLINE",
                            response.isSuccessful() ? "Phone registered." : "Registration failed: HTTP " + response.code());
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    renderSettings("OFFLINE", "Cannot reach backend. Check URL or Wi-Fi.");
                }
            });
        } catch (RuntimeException e) {
            renderSettings("OFFLINE", "Cannot register. Check backend URL.");
        }
    }

    private void requestPhonePermissions() {
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE}, PERMISSION_REQUEST);
        }
    }

    private void appendHistory(String status) {
        String old = prefs.getString(CallBridgePrefs.HISTORY, "");
        String row = prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_NAME, "Receiver") + "|"
                + prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_PHONE, "") + "|"
                + status + "|" + System.currentTimeMillis();
        prefs.edit().putString(CallBridgePrefs.HISTORY, row + "\n" + old).apply();
    }

    private void clearActiveCall() {
        handler.removeCallbacks(noAnswerTimeoutRunnable);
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

    private LinearLayout detailsCard() {
        LinearLayout c = card();
        c.addView(label("CALL DETAILS", 12, MUTED, true));
        c.addView(label("Employee     " + prefs.getString(CallBridgePrefs.ACTIVE_EMPLOYEE_NAME, "--"), 12, TEXT, true));
        c.addView(label("Receiver     " + prefs.getString(CallBridgePrefs.ACTIVE_RECEIVER_ID, "--"), 12, TEXT, true));
        c.addView(label("Record       #" + prefs.getLong(CallBridgePrefs.ACTIVE_CALL_ID, -1), 12, TEXT, true));
        c.addView(label("Mode         " + ("play_audio".equals(prefs.getString(CallBridgePrefs.ACTIVE_CALL_MODE, "speak")) ? "Play Audio" : "Speak"), 12, TEXT, true));
        if ("play_audio".equals(prefs.getString(CallBridgePrefs.ACTIVE_CALL_MODE, "speak"))) {
            c.addView(label("Audio        " + prefs.getString(CallBridgePrefs.ACTIVE_RECORDING_LABEL, "--"), 12, TEXT, true));
        }
        return c;
    }

    private LinearLayout historyRow(String name, String phone, String status) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));
        TextView initials = label(initials(name), 13, status.equals("solved") ? GREEN : status.equals("failed") ? RED : YELLOW, true);
        initials.setGravity(Gravity.CENTER);
        initials.setBackground(round(Color.rgb(64, 63, 55), 30, 0));
        row.addView(initials, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView text = label(name + "\n" + phone, 13, TEXT, true);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        textParams.setMargins(dp(12), 0, 0, 0);
        row.addView(text, textParams);
        row.addView(pill(status.equals("solved") ? "Solved" : status.equals("failed") ? "Failed" : "Hold",
                status.equals("solved") ? GREEN : status.equals("failed") ? RED : YELLOW));
        return row;
    }

    private LinearLayout bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(12), 0, 0);
        nav.addView(navButton("Calls", "calls"));
        nav.addView(navButton("History", "history"));
        nav.addView(navButton("Settings", "settings"));
        return nav;
    }

    private TextView navButton(String text, String target) {
        TextView v = label(text, 12, tab.equals(target) ? BLUE : MUTED, true);
        v.setGravity(Gravity.CENTER);
        v.setOnClickListener(view -> {
            if ("calls".equals(target)) renderCalls("WAITING", "Ready for next call", "Polling backend every few seconds.");
            if ("history".equals(target)) renderHistory();
            if ("settings".equals(target)) renderSettings("ONLINE", "Edit connection details.");
        });
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1));
        return v;
    }

    private LinearLayout infoCard(String title, String subtitle, String details) {
        LinearLayout c = card();
        c.addView(label(title, 16, TEXT, true));
        c.addView(label(subtitle, 13, MUTED, true));
        TextView d = label(details, 13, TEXT, true);
        d.setPadding(0, dp(10), 0, 0);
        c.addView(d);
        return c;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(14), dp(14), dp(14), dp(14));
        c.setBackground(round(CARD, 14, BORDER));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(14), 0, dp(10));
        c.setLayoutParams(p);
        return c;
    }

    private TextView pill(String text, int color) {
        TextView v = label("• " + text, 12, color == YELLOW ? YELLOW : Color.WHITE, true);
        v.setPadding(dp(10), dp(5), dp(10), dp(5));
        v.setBackground(round(adjust(color), 18, 0));
        return v;
    }

    private Button circleButton(String text, int color) {
        Button b = button(text, color, Color.WHITE);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(126), dp(58));
        p.gravity = Gravity.CENTER_HORIZONTAL;
        p.setMargins(0, dp(12), 0, dp(10));
        b.setLayoutParams(p);
        return b;
    }

    private Button button(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setBackground(round(bg, 10, BORDER));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        p.setMargins(0, dp(12), 0, 0);
        b.setLayoutParams(p);
        return b;
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(MUTED);
        e.setTextColor(TEXT);
        e.setTextSize(18);
        e.setTypeface(Typeface.MONOSPACE);
        e.setSingleLine(true);
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setBackground(round(CARD, 8, BORDER));
        e.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));
        return e;
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private ScrollView wrap(LinearLayout body) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(body);
        return scroll;
    }

    private GradientDrawable round(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(1, stroke);
        return d;
    }

    private int adjust(int color) {
        if (color == GREEN) return Color.rgb(31, 86, 55);
        if (color == RED) return Color.rgb(90, 45, 45);
        if (color == YELLOW) return Color.rgb(82, 65, 30);
        return Color.rgb(40, 74, 126);
    }

    private String initials(String name) {
        if (name == null || name.trim().isEmpty()) return "--";
        String[] parts = name.trim().split("\\s+");
        String value = parts[0].substring(0, 1);
        if (parts.length > 1) value += parts[1].substring(0, 1);
        return value.toUpperCase();
    }

    private String normalizeBackendUrl(String url) {
        String normalized = url == null ? "" : url.trim();
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) return null;
        if (!normalized.endsWith("/")) normalized += "/";
        if (!normalized.endsWith("/api/")) normalized += "api/";
        return normalized;
    }

    private String normalizeCallMode(String callMode) {
        if (callMode == null) return "speak";
        return "play_audio".equals(callMode.trim().toLowerCase()) ? "play_audio" : "speak";
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if ("calls".equals(tab)) renderCalls("WAITING", "Ready for next call", "Polling backend every few seconds.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(pollingRunnable);
        handler.removeCallbacks(noAnswerTimeoutRunnable);
    }
}
