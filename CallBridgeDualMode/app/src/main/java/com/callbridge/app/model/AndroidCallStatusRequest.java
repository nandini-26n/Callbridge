package com.callbridge.app.model;

public class AndroidCallStatusRequest {
    private Long callRecordId;
    private String status;
    private String note;
    private String deviceToken;

    public AndroidCallStatusRequest(Long callRecordId, String status, String note, String deviceToken) {
        this.callRecordId = callRecordId;
        this.status = status;
        this.note = note;
        this.deviceToken = deviceToken;
    }
}
