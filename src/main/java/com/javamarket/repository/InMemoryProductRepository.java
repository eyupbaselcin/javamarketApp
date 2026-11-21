package com.javamarket.repository;

import com.javamarket.enums.ProductCategory;
import com.javamarket.enums.UnitType;
import com.javamarket.model.Product;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bellek içi (In-Memory) ürün deposu.
 * Orijinal Xmarket ürünleri (domates, patates, vb.) ve zengin market reyonları ile başlatılır.
 */
public class InMemoryProductRepository implements ProductRepository {
    private final Map<Integer, Product> productMap = new ConcurrentHashMap<>();

    public InMemoryProductRepository() {
        resetToDefaultCatalog();
    }

    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>(productMap.values());
        Collections.sort(list);
        return Collections.unmodifiableList(list);
    }

    @Override
    public Optional<Product> findByCode(int code) {
        return Optional.ofNullable(productMap.get(code));
    }

    @Override
    public Optional<Product> findByName(String name) {
        if (name == null) return Optional.empty();
        return productMap.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    @Override
    public List<Product> findByCategory(ProductCategory category) {
        if (category == null) return findAll();
        return productMap.values().stream()
                .filter(p -> p.getCategory() == category)
                .sorted()
                .toList();
    }

    @Override
    public List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return findAll();
        String lower = keyword.trim().toLowerCase();
        return productMap.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower) || String.valueOf(p.getCode()).equals(lower))
                .sorted()
                .toList();
    }

    @Override
    public boolean add(Product product) {
        if (product == null) return false;
        productMap.put(product.getCode(), product);
        return true;
    }

    @Override
    public boolean removeByCode(int code) {
        return productMap.remove(code) != null;
    }

    @Override
    public int count() {
        return productMap.size();
    }

    @Override
    public void resetToDefaultCatalog() {
        productMap.clear();

        // 1-10: Orijinal Xmarket Manav Ürünleri
        add(new Product(1, "Domates", 34.50, ProductCategory.MANAV, UnitType.KG, 50));
        add(new Product(2, "Patates", 19.90, ProductCategory.MANAV, UnitType.KG, 80));
        add(new Product(3, "Biber (Çarliston)", 42.00, ProductCategory.MANAV, UnitType.KG, 35));
        add(new Product(4, "Kuru Soğan", 16.50, ProductCategory.MANAV, UnitType.KG, 75));
        add(new Product(5, "Salatalık", 28.00, ProductCategory.MANAV, UnitType.KG, 40));
        add(new Product(6, "İthal Muz", 69.90, ProductCategory.MANAV, UnitType.KG, 30));
        add(new Product(7, "Amasya Elması", 32.50, ProductCategory.MANAV, UnitType.KG, 45));
        add(new Product(8, "Deveci Armut", 38.00, ProductCategory.MANAV, UnitType.KG, 25));
        add(new Product(9, "Taze Çilek", 85.00, ProductCategory.MANAV, UnitType.PAKET, 20));
        add(new Product(10, "Adana Karpuz", 18.00, ProductCategory.MANAV, UnitType.KG, 60));

        // 11-14: Temel Gıda & Bakliyat
        add(new Product(11, "Osmancık Pirinç (1kg)", 54.00, ProductCategory.TEMEL_GIDA, UnitType.PAKET, 40));
        add(new Product(12, "Kırmızı Mercimek (1kg)", 46.50, ProductCategory.TEMEL_GIDA, UnitType.PAKET, 35));
        add(new Product(13, "Burgu Makarna (500g)", 17.50, ProductCategory.TEMEL_GIDA, UnitType.PAKET, 100));
        add(new Product(14, "Ayçiçek Yağı (5L)", 285.00, ProductCategory.TEMEL_GIDA, UnitType.ADET, 25));

        // 15-18: Süt & Kahvaltılık
        add(new Product(15, "Tam Yağlı Süt (1L)", 32.00, ProductCategory.SUT_KAHVALTILIK, UnitType.LITRE, 60));
        add(new Product(16, "Klasik Beyaz Peynir (500g)", 145.00, ProductCategory.SUT_KAHVALTILIK, UnitType.PAKET, 30));
        add(new Product(17, "Köy Yumurtası (15'li)", 68.00, ProductCategory.SUT_KAHVALTILIK, UnitType.PAKET, 40));
        add(new Product(18, "Taze Kaşar Peyniri (400g)", 125.00, ProductCategory.SUT_KAHVALTILIK, UnitType.PAKET, 25));

        // 19-21: Fırın & Unlu Mamuller
        add(new Product(19, "Taş Fırın Ekmeği (200g)", 10.00, ProductCategory.FIRIN_PASTANE, UnitType.ADET, 120));
        add(new Product(20, "Köy Somun Ekmeği", 25.00, ProductCategory.FIRIN_PASTANE, UnitType.ADET, 30));
        add(new Product(21, "Susamlı Simit", 15.00, ProductCategory.FIRIN_PASTANE, UnitType.ADET, 50));

        // 22-24: İçecek & Atıştırmalık
        add(new Product(22, "Doğal Kaynak Suyu (5L)", 22.00, ProductCategory.ICECEK, UnitType.ADET, 70));
        add(new Product(23, "Rize Çay (1000g)", 165.00, ProductCategory.ICECEK, UnitType.PAKET, 35));
        add(new Product(24, "Antep Fıstıklı Çikolata", 45.00, ProductCategory.ATIŞTIRMALIK, UnitType.ADET, 80));
    }
}
