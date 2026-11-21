package com.javamarket.exception;

/**
 * İstenen adet mevcut stoktan fazla olduğunda fırlatılır.
 */
public class InsufficientStockException extends MarketException {
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format("Yetersiz stok! '%s' ürününden %d adet talep edildi ancak sadece %d adet mevcut.",
                productName, requested, available));
    }
}
