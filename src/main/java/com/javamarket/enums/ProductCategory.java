package com.javamarket.enums;

/**
 * Market ürünlerinin kategorileri.
 */
public enum ProductCategory {
    MANAV("Manav & Sebze-Meyve", "🍎"),
    TEMEL_GIDA("Temel Gıda", "🌾"),
    SUT_KAHVALTILIK("Süt & Kahvaltılık", "🧀"),
    FIRIN_PASTANE("Fırın & Unlu Mamuller", "🍞"),
    ICECEK("İçecekler", "🥤"),
    TEMIZLIK("Temizlik & Hijyen", "🧼"),
    ATIŞTIRMALIK("Atıştırmalık & Tatlı", "🍫");

    private final String displayName;
    private final String icon;

    ProductCategory(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
