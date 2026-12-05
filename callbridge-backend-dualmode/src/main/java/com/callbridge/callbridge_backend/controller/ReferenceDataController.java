package com.callbridge.callbridge_backend.controller;

import com.callbridge.callbridge_backend.entity.Caller;
import com.callbridge.callbridge_backend.entity.Employee;
import com.callbridge.callbridge_backend.entity.Receiver;
import com.callbridge.callbridge_backend.repository.CallerRepository;
import com.callbridge.callbridge_backend.repository.EmployeeRepository;
import com.callbridge.callbridge_backend.repository.ReceiverRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReferenceDataController {
    private final EmployeeRepository employeeRepository;
    private final CallerRepository callerRepository;
    private final ReceiverRepository receiverRepository;

    public ReferenceDataController(
            EmployeeRepository employeeRepository,
            CallerRepository callerRepository,
            ReceiverRepository receiverRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.callerRepository = callerRepository;
        this.receiverRepository = receiverRepository;
    }

    @GetMapping("/employees")
    public List<Employee> getEmployees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/callers")
    public List<Caller> getCallers() {
        return callerRepository.findAll();
    }

    @GetMapping("/receivers")
    public List<Receiver> getReceivers() {
        return receiverRepository.findAll();
    }
}
