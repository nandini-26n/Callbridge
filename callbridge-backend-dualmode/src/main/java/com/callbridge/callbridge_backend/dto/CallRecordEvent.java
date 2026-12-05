package com.callbridge.callbridge_backend.dto;

public class CallRecordEvent {
    private String type;
    private Long id;
    private CallRecordDTO record;

    public CallRecordEvent(String type, Long id, CallRecordDTO record) {
        this.type = type;
        this.id = id;
        this.record = record;
    }

    public String getType() { return type; }
    public Long getId() { return id; }
    public CallRecordDTO getRecord() { return record; }
}
