package com.javamarket.controller;

import com.javamarket.enums.PaymentMethod;
import com.javamarket.enums.ProductCategory;
import com.javamarket.event.CartEventListener;
import com.javamarket.exception.MarketException;
import com.javamarket.model.Cart;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;
import com.javamarket.service.MarketService;

import java.util.List;
import java.util.Optional;

/**
 * Market Uygulama Kontrolörü (MVC Pattern).
 */
public class MarketController {
    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    public Cart getCart() {
        return marketService.getCart();
    }

    public List<Product> getAllProducts() {
        return marketService.getAllProducts();
    }

    public List<Product> getProductsByCategory(ProductCategory category) {
        return marketService.getProductsByCategory(category);
    }

    public List<Product> searchProducts(String query) {
        return marketService.searchProducts(query);
    }

    public Optional<Product> getProductByCode(int code) {
        return marketService.getProductByCode(code);
    }

    public boolean addToCart(int productCode, int quantity) {
        try {
            marketService.addToCart(productCode, quantity);
            return true;
        } catch (MarketException e) {
            return false;
        }
    }

    public void removeFromCart(int productCode) {
        marketService.removeFromCart(productCode);
    }

    public void decreaseQuantityInCart(int productCode, int amount) {
        marketService.decreaseQuantityInCart(productCode, amount);
    }

    public void clearCart() {
        marketService.clearCart();
    }

    public void applyDiscount(double rate) {
        marketService.applyDiscountRate(rate);
    }

    public Receipt checkout(PaymentMethod paymentMethod, double paidAmount) {
        return marketService.checkout(paymentMethod, paidAmount);
    }

    public boolean addProductToCatalog(Product product) {
        return marketService.addProductToCatalog(product);
    }

    public boolean removeProductFromCatalog(int productCode) {
        return marketService.removeProductFromCatalog(productCode);
    }

    public void updateStock(int productCode, int newStock) {
        marketService.updateStock(productCode, newStock);
    }

    public void addEventListener(CartEventListener listener) {
        marketService.addEventListener(listener);
    }

    public void removeEventListener(CartEventListener listener) {
        marketService.removeEventListener(listener);
    }
}
