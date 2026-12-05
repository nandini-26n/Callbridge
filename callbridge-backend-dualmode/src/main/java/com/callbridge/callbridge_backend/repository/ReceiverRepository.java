package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.Receiver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiverRepository extends JpaRepository<Receiver, Long> {
}
