package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.CallHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CallHistoryRepository extends JpaRepository<CallHistory, Long> {
    List<CallHistory> findByCallRecord_IdOrderByChangedAtDesc(Long callRecordId);

    @Query("""
        SELECT new com.callbridge.callbridge_backend.dto.CallHistoryDTO(
            h.id,
            cr.id,
            h.oldStatus,
            h.newStatus,
            h.note,
            h.changedAt
        )
        FROM CallHistory h
        JOIN h.callRecord cr
        WHERE cr.id = :callRecordId
        ORDER BY h.changedAt DESC
    """)
    List<com.callbridge.callbridge_backend.dto.CallHistoryDTO> findDtoByCallRecordId(Long callRecordId);

    @Modifying
    @Query("DELETE FROM CallHistory h WHERE h.callRecord.id = :callRecordId")
    void deleteByCallRecordId(Long callRecordId);
}
