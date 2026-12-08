package com.studentmanagement.model;

/** Shared person details inherited by Student. */
public abstract class Person {
    private String name;
    private int age;
    private String email;
    private String phoneNumber;

    protected Person(String name, int age, String email, String phoneNumber) {
        setName(name);
        setAge(age);
        setEmail(email);
        setPhoneNumber(phoneNumber);
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public int getAge() { return age; }
    public void setAge(int age) {
        if (age < 1 || age > 120) throw new IllegalArgumentException("Age must be between 1 and 120.");
        this.age = age;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
            throw new IllegalArgumentException("Enter a valid email address.");
        this.email = email.trim();
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("[0-9+() -]{7,20}"))
            throw new IllegalArgumentException("Enter a valid phone number (7-20 characters).");
        this.phoneNumber = phoneNumber.trim();
    }

    public abstract String getDisplayName();
}
