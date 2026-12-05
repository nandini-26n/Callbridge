package com.callbridge.callbridge_backend.dto;

public class AndroidDeviceUpdateRequest {
    private Long employeeId;
    private String deviceName;
    private Boolean active;

    public Long getEmployeeId() { return employeeId; }
    public String getDeviceName() { return deviceName; }
    public Boolean getActive() { return active; }

    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public void setActive(Boolean active) { this.active = active; }
}
