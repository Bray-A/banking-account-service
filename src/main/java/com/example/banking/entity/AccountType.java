package com.example.banking.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum AccountType {
    S("Savings"),
    C("Checking");

    private final String description;

    AccountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static AccountType fromCode(String code) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid account type. Allowed values: S, C"));
    }
}
