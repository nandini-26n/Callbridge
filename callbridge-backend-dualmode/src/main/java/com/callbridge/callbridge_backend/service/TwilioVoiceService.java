package com.callbridge.callbridge_backend.service;

import com.callbridge.callbridge_backend.entity.CallRecord;
import com.callbridge.callbridge_backend.entity.Recording;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Optional outbound calling through Twilio Programmable Voice.
 *
 * <p>Twilio's trial credit is free; it is not required for the Android SIM
 * path. When {@code TWILIO_ACCOUNT_SID}, {@code TWILIO_AUTH_TOKEN} and
 * {@code TWILIO_FROM_NUMBER} are present, queued calls are placed by Twilio
 * instead of being claimed by an Android device. {@code speak} mode uses
 * text-to-speech and {@code play_audio} mode plays the uploaded recording.
 *
 * <p>{@code PUBLIC_BASE_URL} must be a URL Twilio can reach. It is required
 * for audio playback and for status callbacks, and it is the URL used to
 * validate Twilio's request signature.
 */
@Service
public class TwilioVoiceService {
    private static final String API_BASE = "https://api.twilio.com/2010-04-01/Accounts/";
    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final Pattern SID = Pattern.compile("\"sid\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ERROR_CODE = Pattern.compile("\"code\"\\s*:\\s*(\\d+)");
    private static final Pattern ERROR_MESSAGE = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"");

    private final HttpClient httpClient;
    private final String accountSid;
    private final String authToken;
    private final String fromNumber;
    private final String publicBaseUrl;

    public TwilioVoiceService(
            @Value("${app.twilio.account-sid:}") String accountSid,
            @Value("${app.twilio.auth-token:}") String authToken,
            @Value("${app.twilio.from-number:}") String fromNumber,
            @Value("${app.public-base-url:}") String publicBaseUrl
    ) {
        this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        this.accountSid = accountSid == null ? "" : accountSid.trim();
        this.authToken = authToken == null ? "" : authToken.trim();
        this.fromNumber = fromNumber == null ? "" : fromNumber.trim();
        this.publicBaseUrl = trimTrailingSlash(publicBaseUrl);
    }

    public boolean isConfigured() {
        return !accountSid.isEmpty() && !authToken.isEmpty() && !fromNumber.isEmpty();
    }

    /**
     * Places the outbound call and returns the provider call SID.
     *
     * @throws TwilioVoiceException when Twilio rejects the request
     */
    public String placeCall(CallRecord callRecord) {
        if (!isConfigured()) {
            throw new TwilioVoiceException("Twilio credentials are not configured");
        }
        if (callRecord.getReceiver() == null || isBlank(callRecord.getReceiver().getPhoneNumber())) {
            throw new TwilioVoiceException("The receiver has no phone number to dial");
        }

        String to = callRecord.getReceiver().getPhoneNumber().trim();
        String twiml = buildTwiml(callRecord);

        StringBuilder form = new StringBuilder();
        append(form, "To", to);
        append(form, "From", fromNumber);
        append(form, "Twiml", twiml);

        String callbackUrl = statusCallbackUrl();
        if (!callbackUrl.isEmpty()) {
            append(form, "StatusCallback", callbackUrl);
            append(form, "StatusCallbackMethod", "POST");
            append(form, "StatusCallbackEvent", "initiated");
            append(form, "StatusCallbackEvent", "ringing");
            append(form, "StatusCallbackEvent", "answered");
            append(form, "StatusCallbackEvent", "completed");
        }

        String credentials = Base64.getEncoder()
                .encodeToString((accountSid + ":" + authToken).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(URI.create(API_BASE + accountSid + "/Calls.json"))
                .timeout(TIMEOUT)
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form.toString()))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );
            String body = response.body() == null ? "" : response.body();
            if (response.statusCode() >= 300 || ERROR_CODE.matcher(body).find()) {
                Matcher message = ERROR_MESSAGE.matcher(body);
                throw new TwilioVoiceException(message.find()
                        ? message.group(1)
                        : "Twilio rejected the call with HTTP " + response.statusCode());
            }
            Matcher sid = SID.matcher(body);
            if (!sid.find()) {
                throw new TwilioVoiceException("Twilio did not return a call SID");
            }
            return sid.group(1);
        } catch (IOException ex) {
            throw new TwilioVoiceException("Could not reach Twilio: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new TwilioVoiceException("Twilio call was interrupted");
        }
    }

    /**
     * Validates the {@code X-Twilio-Signature} header for a status callback.
     * Requests are rejected when Twilio is not configured or when no public
     * base URL is available to reconstruct the signed URL.
     */
    public boolean verifySignature(String signature, Map<String, String> params) {
        String callbackUrl = statusCallbackUrl();
        if (isBlank(signature) || callbackUrl.isEmpty() || !isConfigured()) {
            return false;
        }

        StringBuilder data = new StringBuilder(callbackUrl);
        params.keySet().stream().sorted().forEach(key -> data.append(key).append(params.getOrDefault(key, "")));

        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(authToken.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] expected = mac.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));
            return java.security.MessageDigest.isEqual(
                    Base64.getEncoder().encode(expected),
                    signature.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ex) {
            return false;
        }
    }

    private String buildTwiml(CallRecord callRecord) {
        String mode = callRecord.getCallMode() == null ? "speak" : callRecord.getCallMode();
        if ("play_audio".equals(mode)) {
            String audioUrl = audioUrl(callRecord.getRecording());
            return "<Response><Play>" + escapeXml(audioUrl) + "</Play></Response>";
        }

        String message = isBlank(callRecord.getIssue())
                ? "This is an automated CallBridge reminder."
                : callRecord.getIssue().trim();
        return "<Response><Say voice=\"alice\">" + escapeXml(message) + "</Say></Response>";
    }

    private String audioUrl(Recording recording) {
        if (recording == null || isBlank(recording.getFileUrl())) {
            throw new TwilioVoiceException("Play Audio requires an uploaded recording file");
        }
        String fileUrl = recording.getFileUrl().trim();
        if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
            return fileUrl;
        }
        if (publicBaseUrl.isEmpty()) {
            throw new TwilioVoiceException(
                    "PUBLIC_BASE_URL is required so Twilio can download the recording"
            );
        }
        return publicBaseUrl + fileUrl;
    }

    private String statusCallbackUrl() {
        return publicBaseUrl.isEmpty() ? "" : publicBaseUrl + "/api/twilio/status";
    }

    private static void append(StringBuilder form, String key, String value) {
        if (form.length() > 0) {
            form.append('&');
        }
        form.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                .append('=')
                .append(URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8));
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class TwilioVoiceException extends RuntimeException {
        public TwilioVoiceException(String message) {
            super(message);
        }
    }
}
