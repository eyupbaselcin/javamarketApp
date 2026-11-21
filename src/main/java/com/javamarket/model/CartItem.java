package com.javamarket.model;

/**
 * Alışveriş sepetindeki bir satır kalemini temsil eder.
 */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Ürün boş olamaz.");
        if (quantity <= 0) throw new IllegalArgumentException("Miktar en az 1 olmalıdır.");
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Miktar en az 1 olmalıdır.");
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public double getSubtotal() {
        return product.getUnitPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-16s x%2d  (%.2f ₺) = %7.2f ₺",
                product.getName(), quantity, product.getUnitPrice(), getSubtotal());
    }
}
