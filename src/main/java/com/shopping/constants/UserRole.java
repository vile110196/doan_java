package com.shopping.constants;

public enum UserRole {
    ADMIN("ADMIN"),
    CUSTOMER("CUSTOMER"),
    STOCKER("STOCKER");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return this.value;
    }
}
