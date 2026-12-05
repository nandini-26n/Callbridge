package com.callbridge.callbridge_backend.dto;

public class AndroidNextCallDTO {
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

    public AndroidNextCallDTO(
            Long callRecordId,
            String employeeName,
            String receiverId,
            String receiverName,
            String receiverPhoneNumber,
            String issue,
            String status,
            String callMode,
            String recordingLabel,
            String recordingFileUrl
    ) {
        this.callRecordId = callRecordId;
        this.employeeName = employeeName;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.receiverPhoneNumber = receiverPhoneNumber;
        this.issue = issue;
        this.status = status;
        this.callMode = callMode;
        this.recordingLabel = recordingLabel;
        this.recordingFileUrl = recordingFileUrl;
    }

    public Long getCallRecordId() { return callRecordId; }
    public String getEmployeeName() { return employeeName; }
    public String getReceiverId() { return receiverId; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhoneNumber() { return receiverPhoneNumber; }
    public String getIssue() { return issue; }
    public String getStatus() { return status; }
    public String getCallMode() { return callMode; }
    public String getRecordingLabel() { return recordingLabel; }
    public String getRecordingFileUrl() { return recordingFileUrl; }
}
