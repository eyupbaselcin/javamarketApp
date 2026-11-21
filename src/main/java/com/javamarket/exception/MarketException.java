package com.javamarket.exception;

/**
 * Market uygulaması temel hata sınıfı.
 */
public class MarketException extends RuntimeException {
    public MarketException(String message) {
        super(message);
    }

    public MarketException(String message, Throwable cause) {
        super(message, cause);
    }
}
