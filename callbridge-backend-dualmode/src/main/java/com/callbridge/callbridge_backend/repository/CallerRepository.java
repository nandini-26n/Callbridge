package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.Caller;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CallerRepository extends JpaRepository<Caller, Long> {
}
