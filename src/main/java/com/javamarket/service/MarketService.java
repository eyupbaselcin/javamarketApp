package com.javamarket.service;

import com.javamarket.enums.PaymentMethod;
import com.javamarket.enums.ProductCategory;
import com.javamarket.event.CartEventListener;
import com.javamarket.model.Cart;
import com.javamarket.model.CartItem;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;

import java.util.List;
import java.util.Optional;

/**
 * Market iş kurallarını yöneten servis arayüzü.
 */
public interface MarketService {
    Cart getCart();
    List<Product> getAllProducts();
    Optional<Product> getProductByCode(int code);
    List<Product> getProductsByCategory(ProductCategory category);
    List<Product> searchProducts(String query);

    void addToCart(int productCode, int quantity);
    void removeFromCart(int productCode);
    void decreaseQuantityInCart(int productCode, int amount);
    void clearCart();
    void applyDiscountRate(double rate);

    Receipt checkout(PaymentMethod paymentMethod, double paidAmount);

    boolean addProductToCatalog(Product product);
    boolean removeProductFromCatalog(int productCode);
    void updateStock(int productCode, int newStock);

    void addEventListener(CartEventListener listener);
    void removeEventListener(CartEventListener listener);
}
