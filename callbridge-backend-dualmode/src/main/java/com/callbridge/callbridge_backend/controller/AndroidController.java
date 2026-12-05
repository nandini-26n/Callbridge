package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.dto.AndroidCallStatusRequest;
import com.callbridge.callbridge_backend.dto.AndroidDeviceDTO;
import com.callbridge.callbridge_backend.dto.AndroidDeviceRequest;
import com.callbridge.callbridge_backend.dto.AndroidDeviceUpdateRequest;
import com.callbridge.callbridge_backend.dto.AndroidNextCallDTO;
import com.callbridge.callbridge_backend.dto.CallRecordDTO;
import com.callbridge.callbridge_backend.entity.AndroidDevice;
import com.callbridge.callbridge_backend.entity.CallHistory;
import com.callbridge.callbridge_backend.entity.CallRecord;
import com.callbridge.callbridge_backend.entity.Employee;
import com.callbridge.callbridge_backend.entity.Recording;
import com.callbridge.callbridge_backend.repository.AndroidDeviceRepository;
import com.callbridge.callbridge_backend.repository.CallHistoryRepository;
import com.callbridge.callbridge_backend.repository.CallRecordRepository;
import com.callbridge.callbridge_backend.repository.EmployeeRepository;
import com.callbridge.callbridge_backend.service.CallStatusBroadcaster;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/android")
public class AndroidController {
    private final AndroidDeviceRepository androidDeviceRepository;
    private final EmployeeRepository employeeRepository;
    private final CallRecordRepository callRecordRepository;
    private final CallHistoryRepository callHistoryRepository;
    private final CallStatusBroadcaster callStatusBroadcaster;

    public AndroidController(
            AndroidDeviceRepository androidDeviceRepository,
            EmployeeRepository employeeRepository,
            CallRecordRepository callRecordRepository,
            CallHistoryRepository callHistoryRepository,
            CallStatusBroadcaster callStatusBroadcaster
    ) {
        this.androidDeviceRepository = androidDeviceRepository;
        this.employeeRepository = employeeRepository;
        this.callRecordRepository = callRecordRepository;
        this.callHistoryRepository = callHistoryRepository;
        this.callStatusBroadcaster = callStatusBroadcaster;
    }

    @PostMapping("/register-device")
    public AndroidDeviceDTO registerDevice(@RequestBody AndroidDeviceRequest request) {
        if (isBlank(request.getFcmToken())) {
            throw badRequest("FCM token is required");
        }

        Employee employee = null;
        if (request.getEmployeeId() != null) {
            employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> notFound("Employee not found"));
        }

        AndroidDevice device = androidDeviceRepository.findByFcmToken(request.getFcmToken().trim())
                .orElseGet(AndroidDevice::new);
        device.setEmployee(employee);
        device.setDeviceName(isBlank(request.getDeviceName()) ? "Android phone" : request.getDeviceName().trim());
        device.setFcmToken(request.getFcmToken().trim());
        device.setActive(true);

        AndroidDevice saved = androidDeviceRepository.save(device);
        return toDto(saved);
    }

    @GetMapping("/devices")
    public List<AndroidDeviceDTO> getDevices() {
        return androidDeviceRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(AndroidDevice::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toDto)
                .toList();
    }

    @PutMapping("/devices/{id}")
    public AndroidDeviceDTO updateDevice(
            @PathVariable Long id,
            @RequestBody AndroidDeviceUpdateRequest request
    ) {
        AndroidDevice device = androidDeviceRepository.findById(id)
                .orElseThrow(() -> notFound("Android device not found"));

        Employee employee = null;
        if (request.getEmployeeId() != null) {
            employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> notFound("Employee not found"));
        }

        device.setEmployee(employee);
        if (!isBlank(request.getDeviceName())) {
            device.setDeviceName(request.getDeviceName().trim());
        }
        if (request.getActive() != null) {
            device.setActive(request.getActive());
        }

        return toDto(androidDeviceRepository.save(device));
    }

    @Transactional
    @GetMapping("/next-call")
    public ResponseEntity<AndroidNextCallDTO> getNextCall(@RequestParam(required = false) String deviceToken) {
        if (isBlank(deviceToken)) {
            return ResponseEntity.noContent().build();
        }

        String token = deviceToken.trim();
        AndroidDevice device = androidDeviceRepository.findByFcmToken(token)
                .filter(AndroidDevice::isActive)
                .orElse(null);

        if (device == null || device.getEmployee() == null) {
            return ResponseEntity.noContent().build();
        }

        return callRecordRepository.findClaimableCallsForEmployee(
                        "dialing",
                        device.getEmployee().getId(),
                        token,
                        PageRequest.of(0, 1)
                )
                .stream()
                .findFirst()
                .map(callRecord -> {
                    if (isBlank(callRecord.getClaimedDeviceToken())) {
                        callRecord.setClaimedDeviceToken(token);
                        callRecordRepository.save(callRecord);
                    }
                    return ResponseEntity.ok(new AndroidNextCallDTO(
                        callRecord.getId(),
                        callRecord.getEmployee() == null ? null : callRecord.getEmployee().getEmployeeName(),
                        callRecord.getReceiver() == null ? null : callRecord.getReceiver().getReceiverId(),
                        callRecord.getReceiver() == null ? null : callRecord.getReceiver().getReceiverName(),
                        callRecord.getReceiver() == null ? null : callRecord.getReceiver().getPhoneNumber(),
                        callRecord.getIssue(),
                        callRecord.getStatus(),
                        normalizeCallMode(callRecord.getCallMode()),
                        recordingLabel(callRecord.getRecording()),
                        recordingFileUrl(callRecord.getRecording())
                    ));
                })
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Transactional
    @PostMapping("/call-status")
    public CallRecordDTO updateCallStatus(@RequestBody AndroidCallStatusRequest request) {
        if (request.getCallRecordId() == null) {
            throw badRequest("Call record ID is required");
        }

        String status = normalizeStatus(request.getStatus());
        CallRecord callRecord = callRecordRepository.findById(request.getCallRecordId())
                .orElseThrow(() -> notFound("Call record not found"));

        if (!isBlank(callRecord.getClaimedDeviceToken())) {
            if (isBlank(request.getDeviceToken())) {
                throw badRequest("Device token is required for claimed calls");
            }
            if (!callRecord.getClaimedDeviceToken().equals(request.getDeviceToken().trim())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Call is claimed by another device");
            }
        }

        String oldStatus = callRecord.getStatus();
        callRecord.setStatus(status);
        callRecordRepository.save(callRecord);
        saveHistory(callRecord, oldStatus, status, isBlank(request.getNote()) ? "Android status update" : request.getNote().trim());

        CallRecordDTO dto = callRecordRepository.findDtoById(callRecord.getId())
                .orElseThrow(() -> notFound("Updated call record not found"));
        callStatusBroadcaster.publish(callRecord.getId(), status, "android-status");
        return dto;
    }

    private AndroidDeviceDTO toDto(AndroidDevice device) {
        Employee employee = device.getEmployee();
        return new AndroidDeviceDTO(
                device.getId(),
                employee == null ? null : employee.getId(),
                employee == null ? null : employee.getEmployeeName(),
                employee == null ? null : employee.getEmployeeNo(),
                device.getDeviceName(),
                tokenSuffix(device.getFcmToken()),
                device.isActive(),
                device.getUpdatedAt() == null ? null : device.getUpdatedAt().toString()
        );
    }

    private String tokenSuffix(String token) {
        if (isBlank(token)) {
            return "";
        }
        String trimmed = token.trim();
        int start = Math.max(0, trimmed.length() - 6);
        return trimmed.substring(start);
    }

    private void saveHistory(CallRecord callRecord, String oldStatus, String newStatus, String note) {
        CallHistory history = new CallHistory();
        history.setCallRecord(callRecord);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(note);
        callHistoryRepository.save(history);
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

    private String normalizeCallMode(String callMode) {
        if (isBlank(callMode)) {
            return "speak";
        }
        String normalized = callMode.trim().toLowerCase();
        return normalized.equals("play_audio") ? "play_audio" : "speak";
    }

    private String recordingLabel(Recording recording) {
        return recording == null ? null : recording.getLabel();
    }

    private String recordingFileUrl(Recording recording) {
        if (recording == null || isBlank(recording.getFileUrl())) {
            return null;
        }

        String fileUrl = recording.getFileUrl().trim();
        if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
            return fileUrl;
        }

        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(fileUrl)
                .toUriString();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
