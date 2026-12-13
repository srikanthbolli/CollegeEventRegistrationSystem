package com.collegeeventregistration.entity;

import static java.lang.System.out;


public class Admin extends User {
    public Admin() {
        super(0, "Administrator");
    }

    @Override
    public void showProfile() {
        out.println("Admin ID: " + getId() + " | Name: " + getName());
    }
}
