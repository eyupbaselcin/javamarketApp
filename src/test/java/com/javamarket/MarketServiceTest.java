package com.javamarket;

import com.javamarket.enums.PaymentMethod;
import com.javamarket.enums.ProductCategory;
import com.javamarket.enums.UnitType;
import com.javamarket.exception.InsufficientStockException;
import com.javamarket.exception.ProductNotFoundException;
import com.javamarket.model.Cart;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;
import com.javamarket.repository.InMemoryProductRepository;
import com.javamarket.repository.ProductRepository;
import com.javamarket.service.MarketService;
import com.javamarket.service.MarketServiceImpl;

/**
 * X-Market iş kurallarını doğrulayan bağımsız birim test sınıfı.
 */
public class MarketServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  RUNNING X-MARKET APPLICATION UNIT TESTS         ");
        System.out.println("==================================================");

        testCartAddAndCalculations();
        testStockDeductionOnCheckout();
        testInsufficientStockException();
        testProductNotFoundException();
        testDiscountCalculation();
        testCartItemRemoval();

        System.out.println("==================================================");
        System.out.println("TEST RESULTS: " + passed + " PASSED, " + failed + " FAILED.");
        System.out.println("==================================================");

        if (failed > 0) System.exit(1);
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        if (expected == null && actual == null || (expected != null && expected.equals(actual))) {
            System.out.println(" [PASS] " + testName);
            passed++;
        } else {
            System.err.println(" [FAIL] " + testName + " - Expected: " + expected + ", Actual: " + actual);
            failed++;
        }
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println(" [PASS] " + testName);
            passed++;
        } else {
            System.err.println(" [FAIL] " + testName + " - Expected true, got false.");
            failed++;
        }
    }

    private static void testCartAddAndCalculations() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        // Domates (34.50 TL) x 2 = 69.00 TL
        service.addToCart(1, 2);
        Cart cart = service.getCart();
        assertEquals(2, cart.getItemCount(), "Cart should have 2 items");
        assertEquals(69.00, cart.getSubtotal(), "Subtotal should be 69.00 TL");

        // KDV (%10) = 6.90 TL, Genel Toplam = 75.90 TL
        assertEquals(6.90, cart.getTaxAmount(), "Tax should be 10%");
        assertEquals(75.90, cart.getTotalAmount(), "Total amount with tax");
    }

    private static void testStockDeductionOnCheckout() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        Product p = repo.findByCode(1).get();
        int initialStock = p.getStock();

        service.addToCart(1, 5);
        double total = service.getCart().getTotalAmount();
        Receipt receipt = service.checkout(PaymentMethod.NAKIT, total);

        assertEquals(initialStock - 5, p.getStock(), "Stock should decrease by 5 after checkout");
        assertEquals(0, service.getCart().getItemCount(), "Cart should be cleared after checkout");
        assertTrue(receipt.getReceiptId().startsWith("RCP-"), "Receipt ID should be generated");
    }

    private static void testInsufficientStockException() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        Product p = repo.findByCode(2).get(); // Patates (80 stok)
        try {
            service.addToCart(2, 999);
            assertTrue(false, "Should fail when requested stock > available stock");
        } catch (InsufficientStockException e) {
            assertTrue(true, "Properly throws InsufficientStockException");
        }
    }

    private static void testProductNotFoundException() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        try {
            service.addToCart(9999, 1);
            assertTrue(false, "Should throw ProductNotFoundException for invalid code");
        } catch (ProductNotFoundException e) {
            assertTrue(true, "Properly throws ProductNotFoundException");
        }
    }

    private static void testDiscountCalculation() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        // Ekmek (10.00 TL) x 10 = 100.00 TL
        service.addToCart(19, 10);
        service.applyDiscountRate(0.10); // %10 indirim = 10.00 TL

        Cart cart = service.getCart();
        assertEquals(10.00, cart.getDiscountAmount(), "Discount amount should be 10.00 TL");
        // İndirimli matrah: 90 TL + %10 KDV (9 TL) = 99.00 TL
        assertEquals(9.00, cart.getTaxAmount(), "Tax on discounted subtotal");
        assertEquals(99.00, cart.getTotalAmount(), "Total after discount and tax");
    }

    private static void testCartItemRemoval() {
        ProductRepository repo = new InMemoryProductRepository();
        MarketService service = new MarketServiceImpl(repo);

        service.addToCart(1, 3);
        service.decreaseQuantityInCart(1, 1);
        assertEquals(2, service.getCart().getItemCount(), "Quantity should decrease from 3 to 2");

        service.removeFromCart(1);
        assertEquals(0, service.getCart().getItemCount(), "Cart should be empty after item removal");
    }
}
