package com.callbridge.callbridge_backend.repository;

import com.callbridge.callbridge_backend.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
