package com.example.contact;

public class Employee {
    private String name, email, phone, branch, empId;

    public Employee() {} // Firebase requires empty constructor

    public Employee(String name, String email, String phone, String branch, String empId) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.branch = branch;
        this.empId = empId;
    }

    // Getters
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getBranch() { return branch; }
    public String getEmpId() { return empId; }

    // Setters (optional if needed)


}
