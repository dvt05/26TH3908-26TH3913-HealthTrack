package com.example.soskhancap.model;

public class ContactItem {
    private final int id;
    private final String name;
    private final String phone;
    private final boolean primary;

    public ContactItem(int id, String name, String phone, boolean primary) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.primary = primary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isPrimary() {
        return primary;
    }
}
