package com.callbridge.callbridge_backend.dto;

import java.time.LocalDateTime;

public class CallHistoryDTO {
    private Long id;
    private Long callRecordId;
    private String oldStatus;
    private String newStatus;
    private String note;
    private LocalDateTime changedAt;

    public CallHistoryDTO(Long id, Long callRecordId, String oldStatus, String newStatus, String note, LocalDateTime changedAt) {
        this.id = id;
        this.callRecordId = callRecordId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.changedAt = changedAt;
    }

    public Long getId() { return id; }
    public Long getCallRecordId() { return callRecordId; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getNote() { return note; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
