package com.example.inventorydashboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String category;
    private String unit;
    private double price;
    private int stockCount;
    private int threshold;
    private boolean isInStock;

    public Product(String name, String category, String unit, double price, int stockCount, int threshold) {
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.price = price;
        this.stockCount = stockCount;
        this.threshold = threshold;
        this.isInStock = stockCount > 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStockCount() { return stockCount; }
    public void setStockCount(int stockCount) { this.stockCount = stockCount; }
    public int getThreshold() { return threshold; }
    public void setThreshold(int threshold) { this.threshold = threshold; }
    public boolean isInStock() { return isInStock; }
    public void setInStock(boolean inStock) { this.isInStock = inStock; }

    // Convenience methods
    public boolean isLowStock() { return stockCount <= threshold; }
    public String getStockLabel() { return stockCount + " " + unit + " left"; }
}