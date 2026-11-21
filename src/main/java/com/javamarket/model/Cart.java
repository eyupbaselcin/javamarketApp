package com.javamarket.model;

import java.util.*;

/**
 * Alışveriş sepeti modeli.
 * Ürün ekleme, çıkarma, KDV hesaplama ve toplam tutar yönetimini sağlar.
 */
public class Cart {
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();
    private double discountRate = 0.0; // Örn: %10 indirim = 0.10
    public static final double KDV_ORANI = 0.10; // %10 KDV

    public void addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) return;
        int code = product.getCode();
        if (items.containsKey(code)) {
            items.get(code).addQuantity(quantity);
        } else {
            items.put(code, new CartItem(product, quantity));
        }
    }

    public boolean removeItem(int productCode) {
        return items.remove(productCode) != null;
    }

    public boolean decreaseQuantity(int productCode, int amount) {
        if (!items.containsKey(productCode)) return false;
        CartItem item = items.get(productCode);
        if (item.getQuantity() <= amount) {
            items.remove(productCode);
        } else {
            item.setQuantity(item.getQuantity() - amount);
        }
        return true;
    }

    public void clear() {
        items.clear();
        discountRate = 0.0;
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getItemCount() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public int getUniqueProductCount() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public double getSubtotal() {
        return items.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(double discountRate) {
        this.discountRate = Math.clamp(discountRate, 0.0, 1.0);
    }

    public double getDiscountAmount() {
        return getSubtotal() * discountRate;
    }

    public double getTaxAmount() {
        return (getSubtotal() - getDiscountAmount()) * KDV_ORANI;
    }

    public double getTotalAmount() {
        return (getSubtotal() - getDiscountAmount()) + getTaxAmount();
    }
}
