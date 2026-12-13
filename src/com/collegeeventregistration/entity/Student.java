package com.collegeeventregistration.entity;

import static java.lang.System.out;


/* Registered student/user with  department.*/
public class Student extends User {
    private final String department;

    public Student(int id, String name, String department) {
        super(id, name);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public void showProfile() {
        out.println("Student ID: " + getId()
                + " | Name: " + getName()
                + " | Department: " + department);
    }
}
