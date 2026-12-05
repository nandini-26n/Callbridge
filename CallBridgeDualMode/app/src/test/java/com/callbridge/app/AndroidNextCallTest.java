package com.callbridge.app;

import com.callbridge.app.model.AndroidNextCall;
import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Verifies that the JSON contract returned by {@code GET /api/android/next-call}
 * deserializes into the model the device uses to place a call.
 */
public class AndroidNextCallTest {

    @Test
    public void deserializesNextCallPayload() {
        String json = "{"
                + "\"callRecordId\":42,"
                + "\"employeeName\":\"Anika Sharma\","
                + "\"receiverId\":\"RC-3301\","
                + "\"receiverName\":\"Rajan Mehta\","
                + "\"receiverPhoneNumber\":\"+919900000001\","
                + "\"issue\":\"Billing dispute\","
                + "\"status\":\"dialing\","
                + "\"callMode\":\"play_audio\","
                + "\"recordingLabel\":\"Billing notice\","
                + "\"recordingFileUrl\":\"http://localhost:8080/api/recordings/files/abc.mp3\""
                + "}";

        AndroidNextCall call = new Gson().fromJson(json, AndroidNextCall.class);

        assertEquals(Long.valueOf(42L), call.getCallRecordId());
        assertEquals("Anika Sharma", call.getEmployeeName());
        assertEquals("+919900000001", call.getReceiverPhoneNumber());
        assertEquals("play_audio", call.getCallMode());
        assertEquals("Billing notice", call.getRecordingLabel());
    }

    @Test
    public void toleratesMissingOptionalFields() {
        AndroidNextCall call = new Gson().fromJson("{\"callRecordId\":1}", AndroidNextCall.class);

        assertEquals(Long.valueOf(1L), call.getCallRecordId());
        assertNull(call.getRecordingFileUrl());
    }
}
