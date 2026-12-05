package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.dto.CallHistoryDTO;
import com.callbridge.callbridge_backend.dto.CallRecordDTO;
import com.callbridge.callbridge_backend.dto.CallRecordRequest;
import com.callbridge.callbridge_backend.dto.StatusUpdateRequest;
import com.callbridge.callbridge_backend.entity.Caller;
import com.callbridge.callbridge_backend.entity.CallHistory;
import com.callbridge.callbridge_backend.entity.CallRecord;
import com.callbridge.callbridge_backend.entity.Employee;
import com.callbridge.callbridge_backend.entity.Receiver;
import com.callbridge.callbridge_backend.entity.Recording;
import com.callbridge.callbridge_backend.repository.CallerRepository;
import com.callbridge.callbridge_backend.repository.CallHistoryRepository;
import com.callbridge.callbridge_backend.repository.CallRecordRepository;
import com.callbridge.callbridge_backend.repository.EmployeeRepository;
import com.callbridge.callbridge_backend.repository.ReceiverRepository;
import com.callbridge.callbridge_backend.repository.RecordingRepository;
import com.callbridge.callbridge_backend.service.CallStatusBroadcaster;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/call-records")
public class CallRecordController {
    private final CallRecordRepository callRecordRepository;
    private final CallHistoryRepository callHistoryRepository;
    private final EmployeeRepository employeeRepository;
    private final CallerRepository callerRepository;
    private final ReceiverRepository receiverRepository;
    private final RecordingRepository recordingRepository;
    private final CallStatusBroadcaster callStatusBroadcaster;

    public CallRecordController(
            CallRecordRepository callRecordRepository,
            CallHistoryRepository callHistoryRepository,
            EmployeeRepository employeeRepository,
            CallerRepository callerRepository,
            ReceiverRepository receiverRepository,
            RecordingRepository recordingRepository,
            CallStatusBroadcaster callStatusBroadcaster
    ) {
        this.callRecordRepository = callRecordRepository;
        this.callHistoryRepository = callHistoryRepository;
        this.employeeRepository = employeeRepository;
        this.callerRepository = callerRepository;
        this.receiverRepository = receiverRepository;
        this.recordingRepository = recordingRepository;
        this.callStatusBroadcaster = callStatusBroadcaster;
    }

    @GetMapping
    public List<CallRecordDTO> getCallRecords(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status
    ) {
        String normalizedSearch = isBlank(search) ? null : search.trim().toLowerCase();
        String normalizedStatus = normalizeOptionalStatus(status);
        return callRecordRepository.findForFrontend(normalizedSearch, normalizedStatus);
    }

    @GetMapping("/{id}/history")
    public List<CallHistoryDTO> getCallHistory(@PathVariable Long id) {
        if (!callRecordRepository.existsById(id)) {
            throw notFound("Call record not found");
        }

        return callHistoryRepository.findDtoByCallRecordId(id);
    }

    @PostMapping
    public CallRecordDTO createCallRecord(@RequestBody CallRecordRequest request) {
        CallRecord callRecord = new CallRecord();
        callRecord.setEmployee(resolveEmployee(request));
        callRecord.setCaller(resolveCaller(request));
        callRecord.setReceiver(resolveReceiver(request));
        callRecord.setRecording(resolveRecording(request));
        callRecord.setIssue(request.getIssue());
        callRecord.setStatus(isBlank(request.getStatus()) ? "pending" : normalizeStatus(request.getStatus()));

        CallRecord saved = callRecordRepository.save(callRecord);
        saveHistory(saved, null, saved.getStatus(), "Record created");
        CallRecordDTO dto = callRecordRepository.findDtoById(saved.getId())
                .orElseThrow(() -> notFound("Created call record not found"));
        callStatusBroadcaster.publish(saved.getId(), saved.getStatus(), "created");
        return dto;
    }

    @PutMapping("/{id}")
    public CallRecordDTO updateCallRecord(@PathVariable Long id, @RequestBody CallRecordRequest request) {
        CallRecord callRecord = callRecordRepository.findById(id)
                .orElseThrow(() -> notFound("Call record not found"));

        String oldStatus = callRecord.getStatus();
        callRecord.setEmployee(resolveEmployee(request));
        callRecord.setCaller(resolveCaller(request));
        callRecord.setReceiver(resolveReceiver(request));
        callRecord.setRecording(resolveRecording(request));
        callRecord.setIssue(request.getIssue());
        callRecord.setStatus(isBlank(request.getStatus()) ? "pending" : normalizeStatus(request.getStatus()));
        if (!"dialing".equals(callRecord.getStatus())) {
            callRecord.setClaimedDeviceToken(null);
        }

        CallRecord saved = callRecordRepository.save(callRecord);
        saveHistory(saved, oldStatus, saved.getStatus(), "Record details updated");
        CallRecordDTO dto = callRecordRepository.findDtoById(saved.getId())
                .orElseThrow(() -> notFound("Updated call record not found"));
        callStatusBroadcaster.publish(saved.getId(), saved.getStatus(), "updated");
        return dto;
    }

    @PutMapping("/{id}/status")
    public CallRecordDTO updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        String status = normalizeStatus(request.getStatus());
        CallRecord callRecord = callRecordRepository.findById(id)
                .orElseThrow(() -> notFound("Call record not found"));

        String oldStatus = callRecord.getStatus();
        callRecord.setStatus(status);
        callRecordRepository.save(callRecord);
        saveHistory(callRecord, oldStatus, status, isBlank(request.getNote()) ? "Status updated" : request.getNote().trim());

        CallRecordDTO dto = callRecordRepository.findDtoById(id)
                .orElseThrow(() -> notFound("Updated call record not found"));
        callStatusBroadcaster.publish(id, status, "status-updated");
        return dto;
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteCallRecord(@PathVariable Long id) {
        if (!callRecordRepository.existsById(id)) {
            throw notFound("Call record not found");
        }

        callHistoryRepository.deleteByCallRecordId(id);
        callRecordRepository.deleteById(id);
        callStatusBroadcaster.publish(id, null, "deleted");
        return ResponseEntity.noContent().build();
    }

    private Employee resolveEmployee(CallRecordRequest request) {
        if (request.getEmployeeId() != null) {
            return employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> notFound("Employee not found"));
        }
        if (isBlank(request.getEmployeeNo()) || isBlank(request.getEmployeeName())) {
            throw badRequest("Employee number and name are required");
        }
        Employee employee = new Employee();
        employee.setEmployeeNo(request.getEmployeeNo().trim());
        employee.setEmployeeName(request.getEmployeeName().trim());
        employee.setPhoneNumber(isBlank(request.getEmployeePhoneNumber()) ? null : request.getEmployeePhoneNumber().trim());
        return employeeRepository.save(employee);
    }

    private Caller resolveCaller(CallRecordRequest request) {
        if (request.getCallerId() != null) {
            return callerRepository.findById(request.getCallerId())
                    .orElseThrow(() -> notFound("Caller not found"));
        }
        if (isBlank(request.getCallerCode())) {
            throw badRequest("Caller ID is required");
        }
        Caller caller = new Caller();
        caller.setCallerId(request.getCallerCode().trim());
        caller.setCallerName(isBlank(request.getCallerName()) ? null : request.getCallerName().trim());
        return callerRepository.save(caller);
    }

    private Receiver resolveReceiver(CallRecordRequest request) {
        if (request.getReceiverId() != null) {
            return receiverRepository.findById(request.getReceiverId())
                    .orElseThrow(() -> notFound("Receiver not found"));
        }
        if (isBlank(request.getReceiverCode())) {
            throw badRequest("Receiver ID is required");
        }
        Receiver receiver = new Receiver();
        receiver.setReceiverId(request.getReceiverCode().trim());
        receiver.setReceiverName(isBlank(request.getReceiverName()) ? null : request.getReceiverName().trim());
        receiver.setPhoneNumber(isBlank(request.getReceiverPhoneNumber()) ? null : request.getReceiverPhoneNumber().trim());
        return receiverRepository.save(receiver);
    }

    private Recording resolveRecording(CallRecordRequest request) {
        if (request.getRecordingId() != null) {
            return recordingRepository.findById(request.getRecordingId())
                    .orElseThrow(() -> notFound("Recording not found"));
        }
        if (isBlank(request.getRecordingCode()) || isBlank(request.getRecordingLabel())) {
            throw badRequest("Recording ID and label are required");
        }
        Recording recording = new Recording();
        recording.setRecordingId(request.getRecordingCode().trim());
        recording.setLabel(request.getRecordingLabel().trim());
        recording.setDuration(isBlank(request.getRecordingDuration()) ? null : request.getRecordingDuration().trim());
        return recordingRepository.save(recording);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeStatus(String status) {
        if (isBlank(status)) {
            throw badRequest("Status is required");
        }

        String normalized = status.trim().toLowerCase();
        if (!normalized.equals("pending")
                && !normalized.equals("dialing")
                && !normalized.equals("active")
                && !normalized.equals("hold")
                && !normalized.equals("solved")
                && !normalized.equals("resolved")
                && !normalized.equals("failed")) {
            throw badRequest("Status must be pending, dialing, active, hold, solved, resolved, or failed");
        }

        return normalized;
    }

    private String normalizeOptionalStatus(String status) {
        if (isBlank(status) || status.trim().equalsIgnoreCase("all")) {
            return null;
        }

        return normalizeStatus(status);
    }

    private void saveHistory(CallRecord callRecord, String oldStatus, String newStatus, String note) {
        CallHistory history = new CallHistory();
        history.setCallRecord(callRecord);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(note);
        callHistoryRepository.save(history);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
