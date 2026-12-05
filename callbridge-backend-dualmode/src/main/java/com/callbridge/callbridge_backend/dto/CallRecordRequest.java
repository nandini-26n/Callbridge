package com.callbridge.callbridge_backend.dto;

public class CallRecordRequest {
    private Long employeeId;
    private Long callerId;
    private Long receiverId;
    private Long recordingId;
    private String employeeNo;
    private String employeeName;
    private String employeePhoneNumber;
    private String callerCode;
    private String callerName;
    private String receiverCode;
    private String receiverName;
    private String receiverPhoneNumber;
    private String recordingCode;
    private String recordingLabel;
    private String recordingDuration;
    private String issue;
    private String status;

    public Long getEmployeeId() { return employeeId; }
    public Long getCallerId() { return callerId; }
    public Long getReceiverId() { return receiverId; }
    public Long getRecordingId() { return recordingId; }
    public String getEmployeeNo() { return employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public String getEmployeePhoneNumber() { return employeePhoneNumber; }
    public String getCallerCode() { return callerCode; }
    public String getCallerName() { return callerName; }
    public String getReceiverCode() { return receiverCode; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhoneNumber() { return receiverPhoneNumber; }
    public String getRecordingCode() { return recordingCode; }
    public String getRecordingLabel() { return recordingLabel; }
    public String getRecordingDuration() { return recordingDuration; }
    public String getIssue() { return issue; }
    public String getStatus() { return status; }

    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setCallerId(Long callerId) { this.callerId = callerId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public void setRecordingId(Long recordingId) { this.recordingId = recordingId; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public void setEmployeePhoneNumber(String employeePhoneNumber) { this.employeePhoneNumber = employeePhoneNumber; }
    public void setCallerCode(String callerCode) { this.callerCode = callerCode; }
    public void setCallerName(String callerName) { this.callerName = callerName; }
    public void setReceiverCode(String receiverCode) { this.receiverCode = receiverCode; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public void setReceiverPhoneNumber(String receiverPhoneNumber) { this.receiverPhoneNumber = receiverPhoneNumber; }
    public void setRecordingCode(String recordingCode) { this.recordingCode = recordingCode; }
    public void setRecordingLabel(String recordingLabel) { this.recordingLabel = recordingLabel; }
    public void setRecordingDuration(String recordingDuration) { this.recordingDuration = recordingDuration; }
    public void setIssue(String issue) { this.issue = issue; }
    public void setStatus(String status) { this.status = status; }
}
