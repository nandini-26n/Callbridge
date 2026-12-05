package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.AndroidDevice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AndroidDeviceRepository extends JpaRepository<AndroidDevice, Long> {
    Optional<AndroidDevice> findByFcmToken(String fcmToken);
}
