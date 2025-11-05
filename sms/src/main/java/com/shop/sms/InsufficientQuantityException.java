package com.shop.sms;

public class InsufficientQuantityException extends Exception {
    private final int requiredQuantity;
    private final int availableQuantity;
    
    public InsufficientQuantityException(int requiredQuantity, int availableQuantity) {
        super(String.format("Insufficient quantity. Required: %d, Available: %d", 
                requiredQuantity, availableQuantity));
        this.requiredQuantity = requiredQuantity;
        this.availableQuantity = availableQuantity;
    }
    
    public int getRequiredQuantity() {
        return requiredQuantity;
    }
    
    public int getAvailableQuantity() {
        return availableQuantity;
    }
    
    public int getNeededQuantity() {
        return requiredQuantity - availableQuantity;
    }
}
