package com.javamarket.model;

import com.javamarket.enums.ProductCategory;
import com.javamarket.enums.UnitType;
import java.util.Objects;

/**
 * Market ürün modelini temsil eder.
 */
public class Product implements Comparable<Product> {
    private final int code;
    private final String name;
    private final double unitPrice;
    private final ProductCategory category;
    private final UnitType unitType;
    private int stock;

    public Product(int code, String name, double unitPrice, ProductCategory category, UnitType unitType, int stock) {
        if (code <= 0) throw new IllegalArgumentException("Ürün kodu pozitif olmalıdır: " + code);
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Ürün adı boş olamaz.");
        if (unitPrice < 0) throw new IllegalArgumentException("Fiyat negatif olamaz: " + unitPrice);

        this.code = code;
        this.name = name.trim();
        this.unitPrice = unitPrice;
        this.category = (category != null) ? category : ProductCategory.TEMEL_GIDA;
        this.unitType = (unitType != null) ? unitType : UnitType.ADET;
        this.stock = Math.max(0, stock);
    }

    public Product(int code, String name, double unitPrice, ProductCategory category, int stock) {
        this(code, name, unitPrice, category, UnitType.ADET, stock);
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public UnitType getUnitType() {
        return unitType;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = Math.max(0, stock);
    }

    public boolean hasStock(int requested) {
        return this.stock >= requested;
    }

    public void deductStock(int amount) {
        if (amount > this.stock) {
            throw new IllegalArgumentException("Düşülecek miktar stoktan fazla olamaz.");
        }
        this.stock -= amount;
    }

    public void addStock(int amount) {
        this.stock += Math.max(0, amount);
    }

    @Override
    public int compareTo(Product other) {
        return Integer.compare(this.code, other.code);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return code == product.code;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.format("[#%02d] %-15s %.2f ₺ / %s (Stok: %d)",
                code, name, unitPrice, unitType.getSymbol(), stock);
    }
}
