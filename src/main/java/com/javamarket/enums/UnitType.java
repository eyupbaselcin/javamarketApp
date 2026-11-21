package com.javamarket.enums;

/**
 * Ürün birim türü (kg, adet, paket, litre vb.).
 */
public enum UnitType {
    KG("kg"),
    ADET("adet"),
    PAKET("paket"),
    LITRE("L");

    private final String symbol;

    UnitType(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}
