package com.callbridge.callbridge_backend.dto;

public class CallRecordDTO {
    private Long id;
    private Long employeeDbId;
    private String employeeName;
    private String employeeNo;
    private String employeePhoneNumber;
    private Long callerDbId;
    private String callerId;
    private String callerName;
    private Long receiverDbId;
    private String receiverId;
    private String receiverName;
    private String receiverPhoneNumber;
    private String issue;
    private Long recordingDbId;
    private String recordingId;
    private String recordingLabel;
    private String status;

    public CallRecordDTO(Long id, Long employeeDbId, String employeeName, String employeeNo,
                         String employeePhoneNumber, Long callerDbId, String callerId,
                         String callerName, Long receiverDbId, String receiverId, String receiverName,
                         String receiverPhoneNumber, String issue, Long recordingDbId, String recordingId,
                         String recordingLabel, String status) {
        this.id = id;
        this.employeeDbId = employeeDbId;
        this.employeeName = employeeName;
        this.employeeNo = employeeNo;
        this.employeePhoneNumber = employeePhoneNumber;
        this.callerDbId = callerDbId;
        this.callerId = callerId;
        this.callerName = callerName;
        this.receiverDbId = receiverDbId;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.receiverPhoneNumber = receiverPhoneNumber;
        this.issue = issue;
        this.recordingDbId = recordingDbId;
        this.recordingId = recordingId;
        this.recordingLabel = recordingLabel;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getEmployeeDbId() { return employeeDbId; }
    public String getEmployeeName() { return employeeName; }
    public String getEmployeeNo() { return employeeNo; }
    public String getEmployeePhoneNumber() { return employeePhoneNumber; }
    public Long getCallerDbId() { return callerDbId; }
    public String getCallerId() { return callerId; }
    public String getCallerName() { return callerName; }
    public Long getReceiverDbId() { return receiverDbId; }
    public String getReceiverId() { return receiverId; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhoneNumber() { return receiverPhoneNumber; }
    public String getIssue() { return issue; }
    public Long getRecordingDbId() { return recordingDbId; }
    public String getRecordingId() { return recordingId; }
    public String getRecordingLabel() { return recordingLabel; }
    public String getStatus() { return status; }
}
