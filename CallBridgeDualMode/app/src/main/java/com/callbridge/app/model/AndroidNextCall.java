package com.callbridge.app.model;

public class AndroidNextCall {
    private Long callRecordId;
    private String employeeName;
    private String receiverId;
    private String receiverName;
    private String receiverPhoneNumber;
    private String issue;
    private String status;
    private String callMode;
    private String recordingLabel;
    private String recordingFileUrl;

    public Long getCallRecordId() {
        return callRecordId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverPhoneNumber() {
        return receiverPhoneNumber;
    }

    public String getIssue() {
        return issue;
    }

    public String getStatus() {
        return status;
    }

    public String getCallMode() {
        return callMode;
    }

    public String getRecordingLabel() {
        return recordingLabel;
    }

    public String getRecordingFileUrl() {
        return recordingFileUrl;
    }
}
