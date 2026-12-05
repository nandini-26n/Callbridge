package com.callbridge.callbridge_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "call_records")
public class CallRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "caller_id")
    private Caller caller;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private Receiver receiver;

    @ManyToOne
    @JoinColumn(name = "recording_id")
    private Recording recording;

    private String issue;
    private String status;
    @Column(name = "call_mode")
    private String callMode;
    @Column(name = "claimed_device_token")
    private String claimedDeviceToken;
    @Column(name = "provider_call_sid")
    private String providerCallSid;

    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public Caller getCaller() { return caller; }
    public Receiver getReceiver() { return receiver; }
    public Recording getRecording() { return recording; }
    public String getIssue() { return issue; }
    public String getStatus() { return status; }
    public String getCallMode() { return callMode; }
    public String getClaimedDeviceToken() { return claimedDeviceToken; }
    public String getProviderCallSid() { return providerCallSid; }

    public void setEmployee(Employee employee) { this.employee = employee; }
    public void setCaller(Caller caller) { this.caller = caller; }
    public void setReceiver(Receiver receiver) { this.receiver = receiver; }
    public void setRecording(Recording recording) { this.recording = recording; }
    public void setIssue(String issue) { this.issue = issue; }
    public void setStatus(String status) { this.status = status; }
    public void setCallMode(String callMode) { this.callMode = callMode; }
    public void setClaimedDeviceToken(String claimedDeviceToken) { this.claimedDeviceToken = claimedDeviceToken; }
    public void setProviderCallSid(String providerCallSid) { this.providerCallSid = providerCallSid; }
}
