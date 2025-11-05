package com.shop.sms;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Goods implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String id;
    private final String name;
    private final double deliveryPrice;
    private final Category category;
    private final LocalDate expiryDate;
    
    public enum Category {
        FOOD, NON_FOOD
    }
    
    public Goods(String id, String name, double deliveryPrice, Category category, LocalDate expiryDate) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Goods ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Goods name cannot be null or empty");
        }
        if (deliveryPrice < 0) {
            throw new IllegalArgumentException("Delivery price cannot be negative");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date cannot be null");
        }
        
        this.id = id;
        this.name = name;
        this.deliveryPrice = deliveryPrice;
        this.category = category;
        this.expiryDate = expiryDate;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public double getDeliveryPrice() {
        return deliveryPrice;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }
    
    public long getDaysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }
    
    @Override
    public String toString() {
        return String.format("Goods{id='%s', name='%s', deliveryPrice=%.2f, category=%s, expiryDate=%s}",
                id, name, deliveryPrice, category, expiryDate);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Goods goods = (Goods) o;
        return id.equals(goods.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}

