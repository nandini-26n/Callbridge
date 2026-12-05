package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.entity.CallHistory;
import com.callbridge.callbridge_backend.entity.CallRecord;
import com.callbridge.callbridge_backend.repository.CallHistoryRepository;
import com.callbridge.callbridge_backend.repository.CallRecordRepository;
import com.callbridge.callbridge_backend.service.CallStatusBroadcaster;
import com.callbridge.callbridge_backend.service.TwilioVoiceService;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Receives Twilio's status callbacks. Twilio signs each request with the
 * account auth token, so unsigned or mismatched requests are rejected.
 */
@RestController
@RequestMapping("/api/twilio")
public class TwilioStatusController {
    private final TwilioVoiceService twilioVoiceService;
    private final CallRecordRepository callRecordRepository;
    private final CallHistoryRepository callHistoryRepository;
    private final CallStatusBroadcaster callStatusBroadcaster;

    public TwilioStatusController(
            TwilioVoiceService twilioVoiceService,
            CallRecordRepository callRecordRepository,
            CallHistoryRepository callHistoryRepository,
            CallStatusBroadcaster callStatusBroadcaster
    ) {
        this.twilioVoiceService = twilioVoiceService;
        this.callRecordRepository = callRecordRepository;
        this.callHistoryRepository = callHistoryRepository;
        this.callStatusBroadcaster = callStatusBroadcaster;
    }

    @PostMapping("/status")
    public ResponseEntity<Void> status(
            @RequestParam Map<String, String> params,
            @RequestHeader(value = "X-Twilio-Signature", required = false) String signature
    ) {
        if (!twilioVoiceService.verifySignature(signature, params)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String sid = params.get("CallSid");
        String providerStatus = params.get("CallStatus");
        if (sid == null || sid.isBlank() || providerStatus == null) {
            return ResponseEntity.ok().build();
        }

        Optional<CallRecord> found = callRecordRepository.findByProviderCallSid(sid.trim());
        if (found.isEmpty()) {
            return ResponseEntity.ok().build();
        }

        CallRecord record = found.get();
        String newStatus = mapProviderStatus(providerStatus);
        if (newStatus == null || newStatus.equals(record.getStatus())) {
            return ResponseEntity.ok().build();
        }

        String oldStatus = record.getStatus();
        record.setStatus(newStatus);
        callRecordRepository.save(record);
        saveHistory(record, oldStatus, newStatus, "Twilio status: " + providerStatus);
        callStatusBroadcaster.publish(record.getId(), newStatus, "provider-status");
        return ResponseEntity.ok().build();
    }

    private String mapProviderStatus(String providerStatus) {
        return switch (providerStatus.trim().toLowerCase()) {
            case "queued", "initiated", "ringing" -> "dialing";
            case "in-progress" -> "active";
            case "completed" -> "solved";
            case "busy", "no-answer", "canceled" -> "hold";
            case "failed" -> "failed";
            default -> null;
        };
    }

    private void saveHistory(CallRecord record, String oldStatus, String newStatus, String note) {
        CallHistory history = new CallHistory();
        history.setCallRecord(record);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(note);
        callHistoryRepository.save(history);
    }
}
