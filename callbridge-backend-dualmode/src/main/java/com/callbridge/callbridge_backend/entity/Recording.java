package com.callbridge.callbridge_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recordings")
public class Recording {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recording_id")
    private String recordingId;

    private String label;
    private String duration;

    @Column(name = "file_url")
    private String fileUrl;

    public Long getId() { return id; }
    public String getRecordingId() { return recordingId; }
    public String getLabel() { return label; }
    public String getDuration() { return duration; }
    public String getFileUrl() { return fileUrl; }

    public void setRecordingId(String recordingId) { this.recordingId = recordingId; }
    public void setLabel(String label) { this.label = label; }
    public void setDuration(String duration) { this.duration = duration; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
}
