package com.example.foodsaver;

public class InventoryItem {
    private int id;
    private String name, type, expiry, image;

    public InventoryItem(int id, String name, String type, String expiry, String image) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.expiry = expiry;
        this.image = image;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getExpiry() { return expiry; }
    public String getImage() { return image; }
}
