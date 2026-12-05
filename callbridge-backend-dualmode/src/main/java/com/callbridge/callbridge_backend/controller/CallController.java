package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.dto.CallRecordDTO;
import com.callbridge.callbridge_backend.dto.InitiateCallRequest;
import com.callbridge.callbridge_backend.entity.CallHistory;
import com.callbridge.callbridge_backend.entity.CallRecord;
import com.callbridge.callbridge_backend.repository.CallHistoryRepository;
import com.callbridge.callbridge_backend.repository.CallRecordRepository;
import com.callbridge.callbridge_backend.service.CallStatusBroadcaster;
import com.callbridge.callbridge_backend.service.TwilioVoiceService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/calls")
public class CallController {
    private static final List<String> BUSY_STATUSES = List.of("dialing", "active");

    private final CallRecordRepository callRecordRepository;
    private final CallHistoryRepository callHistoryRepository;
    private final CallStatusBroadcaster callStatusBroadcaster;
    private final TwilioVoiceService twilioVoiceService;

    public CallController(
            CallRecordRepository callRecordRepository,
            CallHistoryRepository callHistoryRepository,
            CallStatusBroadcaster callStatusBroadcaster,
            TwilioVoiceService twilioVoiceService
    ) {
        this.callRecordRepository = callRecordRepository;
        this.callHistoryRepository = callHistoryRepository;
        this.callStatusBroadcaster = callStatusBroadcaster;
        this.twilioVoiceService = twilioVoiceService;
    }

    @PostMapping("/initiate")
    public CallRecordDTO initiateCall(@RequestBody InitiateCallRequest request) {
        if (request.getCallRecordId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Call record ID is required");
        }

        CallRecord callRecord = callRecordRepository.findById(request.getCallRecordId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Call record not found"));

        if (callRecord.getEmployee() != null
                && callRecordRepository.existsByEmployee_IdAndStatusInAndIdNot(
                        callRecord.getEmployee().getId(), BUSY_STATUSES, callRecord.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This employee already has a dialing or active call");
        }

        if (callRecord.getReceiver() != null
                && callRecordRepository.existsByReceiver_IdAndStatusInAndIdNot(
                        callRecord.getReceiver().getId(), BUSY_STATUSES, callRecord.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This receiver already has a dialing or active call");
        }

        String callMode = normalizeCallMode(request.getCallMode());
        if ("play_audio".equals(callMode)
                && (callRecord.getRecording() == null || isBlank(callRecord.getRecording().getFileUrl()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Play Audio requires an uploaded recording file");
        }

        String oldStatus = callRecord.getStatus();
        callRecord.setStatus("dialing");
        callRecord.setCallMode(callMode);
        callRecord.setClaimedDeviceToken(null);
        callRecord.setProviderCallSid(null);

        if (twilioVoiceService.isConfigured()) {
            placeProviderCall(callRecord, oldStatus, callMode);
        } else {
            callRecordRepository.save(callRecord);
            saveHistory(callRecord, oldStatus, "dialing", "Call queued for Android dialing (" + callMode + ")");
        }

        CallRecordDTO dto = callRecordRepository.findDtoById(callRecord.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Updated call record not found"));
        callStatusBroadcaster.publish(callRecord.getId(), "dialing", "call-initiated");
        return dto;
    }

    private void placeProviderCall(CallRecord callRecord, String oldStatus, String callMode) {
        String providerCallSid;
        try {
            providerCallSid = twilioVoiceService.placeCall(callRecord);
        } catch (TwilioVoiceService.TwilioVoiceException ex) {
            callRecord.setStatus("failed");
            callRecordRepository.save(callRecord);
            saveHistory(callRecord, oldStatus, "failed", ex.getMessage());
            callStatusBroadcaster.publish(callRecord.getId(), "failed", "call-failed");
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, ex.getMessage());
        }

        callRecord.setProviderCallSid(providerCallSid);
        callRecordRepository.save(callRecord);
        saveHistory(callRecord, oldStatus, "dialing", "Call placed through provider (" + callMode + ")");
    }

    private void saveHistory(CallRecord callRecord, String oldStatus, String newStatus, String note) {
        CallHistory history = new CallHistory();
        history.setCallRecord(callRecord);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(note);
        callHistoryRepository.save(history);
    }

    private String normalizeCallMode(String callMode) {
        if (isBlank(callMode)) {
            return "speak";
        }

        String normalized = callMode.trim().toLowerCase();
        if (!normalized.equals("speak") && !normalized.equals("play_audio")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Call mode must be speak or play_audio");
        }

        return normalized;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
