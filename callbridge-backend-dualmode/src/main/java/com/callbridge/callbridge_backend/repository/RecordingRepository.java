package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.Recording;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecordingRepository extends JpaRepository<Recording, Long> {
}
