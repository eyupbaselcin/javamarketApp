package com.javamarket.enums;

/**
 * Ödeme yöntemleri.
 */
public enum PaymentMethod {
    NAKIT("Nakit Ödeme", "💵"),
    KREDI_KARTI("Kredi / Banka Kartı", "💳"),
    TEMASSIZ("Temassız / Mobil Ödeme", "📱");

    private final String displayName;
    private final String icon;

    PaymentMethod(String displayName, String icon) {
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
