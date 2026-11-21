package com.javamarket.event;

import com.javamarket.model.Cart;
import com.javamarket.model.Receipt;

/**
 * Sepet ve Market olaylarını dinleyen Observer arayüzü.
 */
public interface CartEventListener {
    default void onCartUpdated(Cart cart) {}
    default void onCheckoutSuccess(Receipt receipt) {}
    default void onProductStockChanged() {}
    default void onError(String errorMessage) {}
}
