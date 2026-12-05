package com.callbridge.callbridge_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "callers")
public class Caller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "caller_id")
    private String callerId;

    @Column(name = "caller_name")
    private String callerName;

    public Long getId() { return id; }
    public String getCallerId() { return callerId; }
    public String getCallerName() { return callerName; }

    public void setCallerId(String callerId) { this.callerId = callerId; }
    public void setCallerName(String callerName) { this.callerName = callerName; }
}
