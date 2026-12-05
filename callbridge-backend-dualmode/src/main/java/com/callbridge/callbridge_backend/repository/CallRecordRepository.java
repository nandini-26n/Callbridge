package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.dto.CallRecordDTO;
import com.callbridge.callbridge_backend.entity.CallRecord;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CallRecordRepository extends JpaRepository<CallRecord, Long> {
    long countByRecording_Id(Long recordingId);

    Optional<CallRecord> findByProviderCallSid(String providerCallSid);

    Optional<CallRecord> findFirstByStatusOrderByIdAsc(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT cr
        FROM CallRecord cr
        WHERE cr.status = :status
          AND cr.employee.id = :employeeId
          AND (cr.claimedDeviceToken IS NULL OR cr.claimedDeviceToken = :deviceToken)
        ORDER BY cr.id
    """)
    List<CallRecord> findClaimableCallsForEmployee(
            @Param("status") String status,
            @Param("employeeId") Long employeeId,
            @Param("deviceToken") String deviceToken,
            Pageable pageable
    );

    boolean existsByEmployee_IdAndStatusInAndIdNot(Long employeeId, Collection<String> statuses, Long id);

    boolean existsByReceiver_IdAndStatusInAndIdNot(Long receiverId, Collection<String> statuses, Long id);

    @Query("""
        SELECT new com.callbridge.callbridge_backend.dto.CallRecordDTO(
            cr.id,
            e.id,
            e.employeeName,
            e.employeeNo,
            e.phoneNumber,
            c.id,
            c.callerId,
            c.callerName,
            r.id,
            r.receiverId,
            r.receiverName,
            r.phoneNumber,
            cr.issue,
            rec.id,
            rec.recordingId,
            rec.label,
            cr.status
        )
        FROM CallRecord cr
        JOIN cr.employee e
        JOIN cr.caller c
        JOIN cr.receiver r
        JOIN cr.recording rec
        ORDER BY cr.id
    """)
    List<CallRecordDTO> findAllForFrontend();

    @Query("""
        SELECT new com.callbridge.callbridge_backend.dto.CallRecordDTO(
            cr.id,
            e.id,
            e.employeeName,
            e.employeeNo,
            e.phoneNumber,
            c.id,
            c.callerId,
            c.callerName,
            r.id,
            r.receiverId,
            r.receiverName,
            r.phoneNumber,
            cr.issue,
            rec.id,
            rec.recordingId,
            rec.label,
            cr.status
        )
        FROM CallRecord cr
        JOIN cr.employee e
        JOIN cr.caller c
        JOIN cr.receiver r
        JOIN cr.recording rec
        WHERE (:status = '' OR LOWER(cr.status) = :status)
          AND (
            LOWER(e.employeeName) LIKE CONCAT('%', :search, '%')
            OR LOWER(e.employeeNo) LIKE CONCAT('%', :search, '%')
            OR LOWER(c.callerId) LIKE CONCAT('%', :search, '%')
            OR LOWER(COALESCE(c.callerName, '')) LIKE CONCAT('%', :search, '%')
            OR LOWER(r.receiverId) LIKE CONCAT('%', :search, '%')
            OR LOWER(COALESCE(r.receiverName, '')) LIKE CONCAT('%', :search, '%')
            OR LOWER(cr.issue) LIKE CONCAT('%', :search, '%')
            OR LOWER(rec.recordingId) LIKE CONCAT('%', :search, '%')
            OR LOWER(rec.label) LIKE CONCAT('%', :search, '%')
          )
        ORDER BY cr.id
    """)
    List<CallRecordDTO> findForFrontend(
            @Param("search") String search,
            @Param("status") String status
    );

    @Query("""
        SELECT new com.callbridge.callbridge_backend.dto.CallRecordDTO(
            cr.id,
            e.id,
            e.employeeName,
            e.employeeNo,
            e.phoneNumber,
            c.id,
            c.callerId,
            c.callerName,
            r.id,
            r.receiverId,
            r.receiverName,
            r.phoneNumber,
            cr.issue,
            rec.id,
            rec.recordingId,
            rec.label,
            cr.status
        )
        FROM CallRecord cr
        JOIN cr.employee e
        JOIN cr.caller c
        JOIN cr.receiver r
        JOIN cr.recording rec
        WHERE cr.id = :id
    """)
    Optional<CallRecordDTO> findDtoById(Long id);
}
