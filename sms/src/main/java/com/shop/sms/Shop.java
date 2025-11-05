package com.shop.sms;
import java.io.IOException;
import java.util.*;

public class Shop {
    private final String name;
    private final Map<Goods, Integer> inventory;
    private final List<Cashier> cashiers;
    private final Map<Goods.Category, Double> overchargePercentages;
    private final int daysToExpiryThreshold;
    private final double expiryDiscountPercentage;
    private double totalDeliveryCosts;
    private double totalIncome;
    
    public Shop(String name, int daysToExpiryThreshold, double expiryDiscountPercentage) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Shop name cannot be null or empty");
        }
        if (daysToExpiryThreshold < 0) {
            throw new IllegalArgumentException("Days to expiry threshold cannot be negative");
        }
        if (expiryDiscountPercentage < 0 || expiryDiscountPercentage > 100) {
            throw new IllegalArgumentException("Expiry discount percentage must be between 0 and 100");
        }
        
        this.name = name;
        this.inventory = new HashMap<>();
        this.cashiers = new ArrayList<>();
        this.overchargePercentages = new HashMap<>();
        this.daysToExpiryThreshold = daysToExpiryThreshold;
        this.expiryDiscountPercentage = expiryDiscountPercentage;
        this.totalDeliveryCosts = 0;
        this.totalIncome = 0;
    }
    
    public void setOverchargePercentage(Goods.Category category, double percentage) {
        if (percentage < 0) {
            throw new IllegalArgumentException("Overcharge percentage cannot be negative");
        }
        overchargePercentages.put(category, percentage);
    }
    
    public void deliverGoods(Goods goods, int quantity) {
        if (goods == null) {
            throw new IllegalArgumentException("Goods cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        inventory.merge(goods, quantity, Integer::sum);
        totalDeliveryCosts += goods.getDeliveryPrice() * quantity;
    }
    
    public void addCashier(Cashier cashier) {
        if (cashier == null) {
            throw new IllegalArgumentException("Cashier cannot be null");
        }
        cashiers.add(cashier);
    }
    
    public double calculateSellingPrice(Goods goods) {
        if (goods.isExpired()) {
            throw new IllegalArgumentException("Cannot sell expired goods");
        }
        
        double overchargePercentage = overchargePercentages.getOrDefault(goods.getCategory(), 0.0);
        double basePrice = goods.getDeliveryPrice() * (1 + overchargePercentage / 100);
        
        if (goods.getDaysUntilExpiry() <= daysToExpiryThreshold) {
            basePrice *= (1 - expiryDiscountPercentage / 100);
        }
        
        return basePrice;
    }
    
    public Receipt sellGoods(Cashier cashier, Map<Goods, Integer> goodsToSell, double customerMoney) 
            throws InsufficientQuantityException, IOException {
        if (!cashiers.contains(cashier)) {
            throw new IllegalArgumentException("Cashier does not work at this shop");
        }
        
        List<ReceiptItem> receiptItems = new ArrayList<>();
        double totalCost = 0;
        
        // Check availability and calculate total cost
        for (Map.Entry<Goods, Integer> entry : goodsToSell.entrySet()) {
            Goods goods = entry.getKey();
            int requestedQuantity = entry.getValue();
            
            if (goods.isExpired()) {
                throw new IllegalArgumentException("Cannot sell expired goods: " + goods.getName());
            }
            
            int availableQuantity = inventory.getOrDefault(goods, 0);
            if (availableQuantity < requestedQuantity) {
                throw new InsufficientQuantityException(requestedQuantity, availableQuantity);
            }
            
            double sellingPrice = calculateSellingPrice(goods);
            receiptItems.add(new ReceiptItem(goods, requestedQuantity, sellingPrice));
            totalCost += sellingPrice * requestedQuantity;
        }
        
        // Check if customer has enough money
        if (customerMoney < totalCost) {
            throw new IllegalArgumentException(
                String.format("Insufficient funds. Required: %.2f, Available: %.2f", totalCost, customerMoney));
        }
        
        // Process the sale
        for (Map.Entry<Goods, Integer> entry : goodsToSell.entrySet()) {
            Goods goods = entry.getKey();
            int quantity = entry.getValue();
            inventory.put(goods, inventory.get(goods) - quantity);
        }
        
        Receipt receipt = new Receipt(cashier, receiptItems);
        totalIncome += totalCost;
        
        // Save and serialize receipt
        receipt.saveToFile();
        receipt.serialize();
        
        return receipt;
    }
    
    public double calculateTotalSalaryCosts() {
        return cashiers.stream().mapToDouble(Cashier::getMonthlySalary).sum();
    }
    
    public double calculateTotalCosts() {
        return totalDeliveryCosts + calculateTotalSalaryCosts();
    }
    
    public double calculateProfit() {
        return totalIncome - calculateTotalCosts();
    }
    
    public int getInventoryQuantity(Goods goods) {
        return inventory.getOrDefault(goods, 0);
    }
    
    public String getName() {
        return name;
    }
    
    public double getTotalIncome() {
        return totalIncome;
    }
    
    public double getTotalDeliveryCosts() {
        return totalDeliveryCosts;
    }
    
    @Override
    public String toString() {
        return String.format("Shop '%s': Income=%.2f, Costs=%.2f, Profit=%.2f", 
                name, totalIncome, calculateTotalCosts(), calculateProfit());
    }
}