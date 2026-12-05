package com.callbridge.callbridge_backend.dto;

public class AndroidDeviceRequest {
    private Long employeeId;
    private String deviceName;
    private String fcmToken;

    public Long getEmployeeId() { return employeeId; }
    public String getDeviceName() { return deviceName; }
    public String getFcmToken() { return fcmToken; }

    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
