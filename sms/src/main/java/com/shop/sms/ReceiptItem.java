package com.shop.sms;

import java.io.Serializable;

public class ReceiptItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final Goods goods;
    private final int quantity;
    private final double pricePerUnit;
    
    public ReceiptItem(Goods goods, int quantity, double pricePerUnit) {
        if (goods == null) {
            throw new IllegalArgumentException("Goods cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (pricePerUnit < 0) {
            throw new IllegalArgumentException("Price per unit cannot be negative");
        }
        
        this.goods = goods;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
    }
    
    public Goods getGoods() {
        return goods;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public double getPricePerUnit() {
        return pricePerUnit;
    }
    
    public double getTotalPrice() {
        return quantity * pricePerUnit;
    }
    
    @Override
    public String toString() {
        return String.format("%s x%d @ %.2f = %.2f", goods.getName(), quantity, pricePerUnit, getTotalPrice());
    }
}