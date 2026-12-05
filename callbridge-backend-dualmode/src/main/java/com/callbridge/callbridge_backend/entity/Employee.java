package com.callbridge.callbridge_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_no")
    private String employeeNo;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "phone_number")
    private String phoneNumber;

    public Long getId() { return id; }
    public String getEmployeeNo() { return employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}

