package com.callbridge.callbridge_backend.dto;

public class AndroidDeviceDTO {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String employeeNo;
    private String deviceName;
    private String deviceTokenSuffix;
    private boolean active;
    private String updatedAt;

    public AndroidDeviceDTO(
            Long id,
            Long employeeId,
            String employeeName,
            String employeeNo,
            String deviceName,
            String deviceTokenSuffix,
            boolean active,
            String updatedAt
    ) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeNo = employeeNo;
        this.deviceName = deviceName;
        this.deviceTokenSuffix = deviceTokenSuffix;
        this.active = active;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getEmployeeNo() { return employeeNo; }
    public String getDeviceName() { return deviceName; }
    public String getDeviceTokenSuffix() { return deviceTokenSuffix; }
    public boolean isActive() { return active; }
    public String getUpdatedAt() { return updatedAt; }
}
