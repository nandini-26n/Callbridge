package com.callbridge.callbridge_backend.dto;

public class AndroidCallStatusRequest {
    private Long callRecordId;
    private String status;
    private String note;
    private String deviceToken;

    public Long getCallRecordId() { return callRecordId; }
    public String getStatus() { return status; }
    public String getNote() { return note; }
    public String getDeviceToken() { return deviceToken; }

    public void setCallRecordId(Long callRecordId) { this.callRecordId = callRecordId; }
    public void setStatus(String status) { this.status = status; }
    public void setNote(String note) { this.note = note; }
    public void setDeviceToken(String deviceToken) { this.deviceToken = deviceToken; }
}
