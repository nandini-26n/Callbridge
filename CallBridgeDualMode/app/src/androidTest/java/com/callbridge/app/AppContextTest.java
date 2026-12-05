package com.callbridge.app;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(AndroidJUnit4.class)
public class AppContextTest {

    @Test
    public void applicationIdMatchesInstallTarget() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.callbridgeaudio.app", appContext.getPackageName());
    }

    @Test
    public void deviceTokenIsNeverEmpty() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertFalse(StatusReporter.getDeviceToken(appContext).trim().isEmpty());
    }
}
