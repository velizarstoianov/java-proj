package com.shop.sms;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class App {
    public static void main(String[] args) {
        try {
            // Create shop
            Shop myShop = new Shop("SuperMart", 7, 25.0);
            myShop.setOverchargePercentage(Goods.Category.FOOD, 35.0);
            myShop.setOverchargePercentage(Goods.Category.NON_FOOD, 45.0);
            
            // Add cashiers
            Cashier alice = new Cashier("C001", "Alice Smith", 3000.0);
            Cashier bob = new Cashier("C002", "Bob Johnson", 2800.0);
            myShop.addCashier(alice);
            myShop.addCashier(bob);
            
            // Create goods
            Goods bread = new Goods("F001", "Bread", 1.50, Goods.Category.FOOD, LocalDate.now().plusDays(5));
            Goods milk = new Goods("F002", "Milk", 2.00, Goods.Category.FOOD, LocalDate.now().plusDays(3));
            Goods shampoo = new Goods("N001", "Shampoo", 4.00, Goods.Category.NON_FOOD, LocalDate.now().plusDays(365));
            Goods nearExpiry = new Goods("F003", "Yogurt", 1.00, Goods.Category.FOOD, LocalDate.now().plusDays(2));
            
            // Deliver goods to shop
            myShop.deliverGoods(bread, 100);
            myShop.deliverGoods(milk, 50);
            myShop.deliverGoods(shampoo, 30);
            myShop.deliverGoods(nearExpiry, 20);
            
            // Customer 1 purchase
            Map<Goods, Integer> customer1Order = new HashMap<>();
            customer1Order.put(bread, 2);
            customer1Order.put(milk, 1);
            customer1Order.put(shampoo, 1);
            
            System.out.println("Processing Customer 1 order...");
            Receipt receipt1 = myShop.sellGoods(alice, customer1Order, 20.0);
            System.out.println("Receipt created: #" + receipt1.getId());
            System.out.println("Total: $" + String.format("%.2f", receipt1.getTotalValue()));
            
            // Customer 2 purchase (near expiry item with discount)
            Map<Goods, Integer> customer2Order = new HashMap<>();
            customer2Order.put(nearExpiry, 5);
            
            System.out.println("\nProcessing Customer 2 order (near expiry items)...");
            Receipt receipt2 = myShop.sellGoods(bob, customer2Order, 10.0);
            System.out.println("Receipt created: #" + receipt2.getId());
            System.out.println("Total: $" + String.format("%.2f", receipt2.getTotalValue()));
            
            // Try to sell more than available (should throw exception)
            try {
                Map<Goods, Integer> largeOrder = new HashMap<>();
                largeOrder.put(bread, 200);
                myShop.sellGoods(alice, largeOrder, 500.0);
            } catch (InsufficientQuantityException e) {
                System.out.println("\nCaught exception: " + e.getMessage());
                System.out.println("Need " + e.getNeededQuantity() + " more units");
            }
            
            // Print shop financial summary
            System.out.println("\n=== Shop Financial Summary ===");
            System.out.println("Total Delivery Costs: $" + String.format("%.2f", myShop.getTotalDeliveryCosts()));
            System.out.println("Total Salary Costs: $" + String.format("%.2f", myShop.calculateTotalSalaryCosts()));
            System.out.println("Total Costs: $" + String.format("%.2f", myShop.calculateTotalCosts()));
            System.out.println("Total Income: $" + String.format("%.2f", myShop.getTotalIncome()));
            System.out.println("Profit: $" + String.format("%.2f", myShop.calculateProfit()));
            
            // Print receipt statistics
            System.out.println("\n=== Receipt Statistics ===");
            System.out.println("Total Receipts Created: " + Receipt.getTotalReceiptCount());
            System.out.println("Total Value of All Sales: $" + String.format("%.2f", Receipt.getTotalValueOfAllReceipts()));
            
            // Read a receipt file
            String receiptContent = Receipt.readReceiptFile("receipt_" + receipt1.getId() + ".txt");
            System.out.println("\n=== Receipt File Content ===");
            System.out.println(receiptContent);
            
        } catch (IOException e) {
            System.err.println("Error with file operations: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}