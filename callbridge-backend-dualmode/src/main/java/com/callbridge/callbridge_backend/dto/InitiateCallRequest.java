package com.callbridge.callbridge_backend.dto;

public class InitiateCallRequest {
    private Long callRecordId;
    private String callMode;

    public Long getCallRecordId() { return callRecordId; }
    public String getCallMode() { return callMode; }
    public void setCallRecordId(Long callRecordId) { this.callRecordId = callRecordId; }
    public void setCallMode(String callMode) { this.callMode = callMode; }
}
