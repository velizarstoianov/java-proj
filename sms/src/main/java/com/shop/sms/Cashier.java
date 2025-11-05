package com.shop.sms;

import java.io.Serializable;

public class Cashier implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String id;
    private final String name;
    private final double monthlySalary;
    
    public Cashier(String id, String name, double monthlySalary) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Cashier ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Cashier name cannot be null or empty");
        }
        if (monthlySalary < 0) {
            throw new IllegalArgumentException("Monthly salary cannot be negative");
        }
        
        this.id = id;
        this.name = name;
        this.monthlySalary = monthlySalary;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public double getMonthlySalary() {
        return monthlySalary;
    }
    
    @Override
    public String toString() {
        return String.format("Cashier{id='%s', name='%s', monthlySalary=%.2f}", id, name, monthlySalary);
    }
}
