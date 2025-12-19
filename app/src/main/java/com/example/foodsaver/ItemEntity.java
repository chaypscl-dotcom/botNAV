package com.example.foodsaver;

public class ItemEntity {

    private String name;
    private String expiryDate;

    public ItemEntity(String name, String expiryDate) {
        this.name = name;
        this.expiryDate = expiryDate;
    }

    public String getName() {
        return name;
    }

    public String getExpiryDate() {
        return expiryDate;
    }
}
