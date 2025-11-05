package com.shop.sms;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class AppTest {
    private Shop shop;
    private Cashier cashier;
    private Goods foodItem;
    private Goods nonFoodItem;
    private Goods expiredItem;
    
    @BeforeEach
    public void setUp() {
        shop = new Shop("Test Shop", 7, 20.0);
        shop.setOverchargePercentage(Goods.Category.FOOD, 30.0);
        shop.setOverchargePercentage(Goods.Category.NON_FOOD, 50.0);
        
        cashier = new Cashier("C001", "John Doe", 2500.0);
        shop.addCashier(cashier);
        
        foodItem = new Goods("F001", "Apple", 1.0, Goods.Category.FOOD, LocalDate.now().plusDays(10));
        nonFoodItem = new Goods("N001", "Notebook", 2.0, Goods.Category.NON_FOOD, LocalDate.now().plusDays(30));
        expiredItem = new Goods("E001", "Old Milk", 1.5, Goods.Category.FOOD, LocalDate.now().minusDays(1));
    }
    
    @Test
    public void testGoodsCreation() {
        assertEquals("F001", foodItem.getId());
        assertEquals("Apple", foodItem.getName());
        assertEquals(1.0, foodItem.getDeliveryPrice());
        assertEquals(Goods.Category.FOOD, foodItem.getCategory());
        assertFalse(foodItem.isExpired());
    }
    
    @Test
    public void testInvalidGoodsCreation() {
        assertThrows(IllegalArgumentException.class, () -> 
            new Goods(null, "Test", 1.0, Goods.Category.FOOD, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> 
            new Goods("G001", "", 1.0, Goods.Category.FOOD, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> 
            new Goods("G001", "Test", -1.0, Goods.Category.FOOD, LocalDate.now()));
    }
    
    @Test
    public void testCashierCreation() {
        assertEquals("C001", cashier.getId());
        assertEquals("John Doe", cashier.getName());
        assertEquals(2500.0, cashier.getMonthlySalary());
    }
    
    @Test
    public void testShopDelivery() {
        shop.deliverGoods(foodItem, 50);
        assertEquals(50, shop.getInventoryQuantity(foodItem));
        assertEquals(50.0, shop.getTotalDeliveryCosts());
    }
    
    @Test
    public void testSellingPriceCalculation() {
        // Food item with 30% overcharge
        double foodPrice = shop.calculateSellingPrice(foodItem);
        assertEquals(1.3, foodPrice, 0.01);
        
        // Non-food item with 50% overcharge
        double nonFoodPrice = shop.calculateSellingPrice(nonFoodItem);
        assertEquals(3.0, nonFoodPrice, 0.01);
        
        // Item close to expiry
        Goods nearExpiryItem = new Goods("NE001", "Near Expiry", 10.0, 
            Goods.Category.FOOD, LocalDate.now().plusDays(5));
        double nearExpiryPrice = shop.calculateSellingPrice(nearExpiryItem);
        assertEquals(10.4, nearExpiryPrice, 0.01); // 10 * 1.3 * 0.8
    }
    
    @Test
    public void testExpiredGoodsCannotBeSold() {
        assertThrows(IllegalArgumentException.class, () -> 
            shop.calculateSellingPrice(expiredItem));
    }
    
    @Test
    public void testSuccessfulSale() throws InsufficientQuantityException, IOException {
        shop.deliverGoods(foodItem, 10);
        shop.deliverGoods(nonFoodItem, 5);
        
        Map<Goods, Integer> order = new HashMap<>();
        order.put(foodItem, 3);
        order.put(nonFoodItem, 2);
        
        Receipt receipt = shop.sellGoods(cashier, order, 100.0);
        
        assertNotNull(receipt);
        assertEquals(cashier, receipt.getCashier());
        assertEquals(2, receipt.getItems().size());
        assertEquals(9.9, receipt.getTotalValue(), 0.01); // 3*1.3 + 2*3.0
        
        // Check inventory updated
        assertEquals(7, shop.getInventoryQuantity(foodItem));
        assertEquals(3, shop.getInventoryQuantity(nonFoodItem));
        
        // Check files created
        assertTrue(new File("receipt_" + receipt.getId() + ".txt").exists());
        assertTrue(new File("receipt_" + receipt.getId() + ".ser").exists());
        
        // Clean up
        new File("receipt_" + receipt.getId() + ".txt").delete();
        new File("receipt_" + receipt.getId() + ".ser").delete();
    }
    
    @Test
    public void testInsufficientQuantityException() {
        shop.deliverGoods(foodItem, 5);
        
        Map<Goods, Integer> order = new HashMap<>();
        order.put(foodItem, 10);
        
        InsufficientQuantityException exception = assertThrows(
            InsufficientQuantityException.class, 
            () -> shop.sellGoods(cashier, order, 100.0)
        );
        
        assertEquals(10, exception.getRequiredQuantity());
        assertEquals(5, exception.getAvailableQuantity());
        assertEquals(5, exception.getNeededQuantity());
    }
    
    @Test
    public void testInsufficientFunds() {
        shop.deliverGoods(foodItem, 10);
        
        Map<Goods, Integer> order = new HashMap<>();
        order.put(foodItem, 5);
        
        assertThrows(IllegalArgumentException.class, () -> 
            shop.sellGoods(cashier, order, 1.0)); // Customer only has 1.0 but needs 6.5
    }
    
    @Test
    public void testShopFinancials() throws InsufficientQuantityException, IOException {
        shop.deliverGoods(foodItem, 100);
        shop.deliverGoods(nonFoodItem, 50);
        
        Map<Goods, Integer> order = new HashMap<>();
        order.put(foodItem, 10);
        order.put(nonFoodItem, 5);
        
        Receipt receipt = shop.sellGoods(cashier, order, 100.0);
        
        assertEquals(200.0, shop.getTotalDeliveryCosts()); // 100*1 + 50*2
        assertEquals(28.0, shop.getTotalIncome(), 0.01); // 10*1.3 + 5*3.0
        assertEquals(2500.0, shop.calculateTotalSalaryCosts());
        assertEquals(2700.0, shop.calculateTotalCosts());
        assertEquals(-2672.0, shop.calculateProfit(), 0.01);
        
        // Clean up
        new File("receipt_" + receipt.getId() + ".txt").delete();
        new File("receipt_" + receipt.getId() + ".ser").delete();
    }
    
    @Test
    public void testReceiptSerialization() throws IOException, ClassNotFoundException, InsufficientQuantityException {
        shop.deliverGoods(foodItem, 10);
        
        Map<Goods, Integer> order = new HashMap<>();
        order.put(foodItem, 2);
        
        Receipt originalReceipt = shop.sellGoods(cashier, order, 10.0);
        
        // Test deserialization
        String filename = "receipt_" + originalReceipt.getId() + ".ser";
        Receipt deserializedReceipt = Receipt.deserialize(filename);
        
        assertEquals(originalReceipt.getId(), deserializedReceipt.getId());
        assertEquals(originalReceipt.getTotalValue(), deserializedReceipt.getTotalValue());
        assertEquals(originalReceipt.getItems().size(), deserializedReceipt.getItems().size());
        
        // Test reading text file
        String textContent = Receipt.readReceiptFile("receipt_" + originalReceipt.getId() + ".txt");
        assertTrue(textContent.contains("RECEIPT #" + originalReceipt.getId()));
        assertTrue(textContent.contains(cashier.getName()));
        
        // Clean up
        new File("receipt_" + originalReceipt.getId() + ".txt").delete();
        new File("receipt_" + originalReceipt.getId() + ".ser").delete();
    }
    
    @Test
    public void testStaticReceiptCounters() throws InsufficientQuantityException, IOException {
        int initialCount = Receipt.getTotalReceiptCount();
        double initialValue = Receipt.getTotalValueOfAllReceipts();
        
        shop.deliverGoods(foodItem, 20);
        
        Map<Goods, Integer> order1 = new HashMap<>();
        order1.put(foodItem, 5);
        Receipt receipt1 = shop.sellGoods(cashier, order1, 10.0);
        
        Map<Goods, Integer> order2 = new HashMap<>();
        order2.put(foodItem, 3);
        Receipt receipt2 = shop.sellGoods(cashier, order2, 10.0);
        
        assertEquals(initialCount + 2, Receipt.getTotalReceiptCount());
        assertEquals(initialValue + 10.4, Receipt.getTotalValueOfAllReceipts(), 0.01);
        
        // Clean up
        new File("receipt_" + receipt1.getId() + ".txt").delete();
        new File("receipt_" + receipt1.getId() + ".ser").delete();
        new File("receipt_" + receipt2.getId() + ".txt").delete();
        new File("receipt_" + receipt2.getId() + ".ser").delete();
    }
}