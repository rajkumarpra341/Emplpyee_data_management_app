package com.example.contact;

public class User {
    public String name;
    public String phone;
    public String pass;

    public User() {
        // Required for Firebase
    }

    public User(String name, String phone, String pass) {
        this.name = name;
        this.phone = phone;
        this.pass = pass;
    }
}
