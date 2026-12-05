package com.callbridge.callbridge_backend.dto;

public class CallStatusMessage {
    private Long callId;
    private String status;
    private String action;

    public CallStatusMessage(Long callId, String status, String action) {
        this.callId = callId;
        this.status = status;
        this.action = action;
    }

    public Long getCallId() {
        return callId;
    }

    public void setCallId(Long callId) {
        this.callId = callId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
