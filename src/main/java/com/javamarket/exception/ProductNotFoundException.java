package com.javamarket.exception;

/**
 * Ürün bulunamadığında fırlatılır.
 */
public class ProductNotFoundException extends MarketException {
    public ProductNotFoundException(int code) {
        super(code + " kodlu ürün markette bulunamadı!");
    }

    public ProductNotFoundException(String name) {
        super("'" + name + "' isimli ürün bulunamadı!");
    }
}
