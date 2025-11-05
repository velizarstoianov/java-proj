package com.shop.sms;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static int totalReceiptCount = 0;
    private static double totalValueOfAllReceipts = 0.0;
    
    private final int id;
    private final Cashier cashier;
    private final LocalDateTime dateTime;
    private final List<ReceiptItem> items;
    private final double totalValue;
    
    public Receipt(Cashier cashier, List<ReceiptItem> items) {
        if (cashier == null) {
            throw new IllegalArgumentException("Cashier cannot be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Receipt must contain at least one item");
        }
        
        this.id = ID_GENERATOR.getAndIncrement();
        this.cashier = cashier;
        this.dateTime = LocalDateTime.now();
        this.items = new ArrayList<>(items);
        this.totalValue = items.stream().mapToDouble(ReceiptItem::getTotalPrice).sum();
        
        totalReceiptCount++;
        totalValueOfAllReceipts += this.totalValue;
    }
    
    public void saveToFile() throws IOException {
        String filename = "receipt_" + id + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=== RECEIPT #" + id + " ===");
            writer.println("Cashier: " + cashier.getName() + " (ID: " + cashier.getId() + ")");
            writer.println("Date/Time: " + dateTime.format(FORMATTER));
            writer.println("\nItems:");
            writer.println("-".repeat(50));
            
            for (ReceiptItem item : items) {
                writer.printf("%-25s %3d x %8.2f = %8.2f%n", 
                    item.getGoods().getName(), 
                    item.getQuantity(), 
                    item.getPricePerUnit(), 
                    item.getTotalPrice());
            }
            
            writer.println("-".repeat(50));
            writer.printf("TOTAL: %.2f%n", totalValue);
            writer.println("=".repeat(50));
        }
    }
    
    public void serialize() throws IOException {
        String filename = "receipt_" + id + ".ser";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        }
    }
    
    public static Receipt deserialize(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Receipt) ois.readObject();
        }
    }
    
    public static String readReceiptFile(String filename) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    public int getId() {
        return id;
    }
    
    public Cashier getCashier() {
        return cashier;
    }
    
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    
    public List<ReceiptItem> getItems() {
        return new ArrayList<>(items);
    }
    
    public double getTotalValue() {
        return totalValue;
    }
    
    public static int getTotalReceiptCount() {
        return totalReceiptCount;
    }
    
    public static double getTotalValueOfAllReceipts() {
        return totalValueOfAllReceipts;
    }
}