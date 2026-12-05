package com.callbridge.app.model;

public class AndroidDeviceRequest {
    private String deviceName;
    private Long employeeId;
    private String fcmToken;

    public AndroidDeviceRequest(String deviceName, Long employeeId, String fcmToken) {
        this.deviceName = deviceName;
        this.employeeId = employeeId;
        this.fcmToken = fcmToken;
    }
}
