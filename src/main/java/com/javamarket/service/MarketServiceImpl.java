package com.javamarket.service;

import com.javamarket.enums.PaymentMethod;
import com.javamarket.enums.ProductCategory;
import com.javamarket.event.CartEventListener;
import com.javamarket.exception.InsufficientStockException;
import com.javamarket.exception.MarketException;
import com.javamarket.exception.ProductNotFoundException;
import com.javamarket.model.Cart;
import com.javamarket.model.CartItem;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;
import com.javamarket.repository.ProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Market servis uygulayıcısı (Service Layer).
 * Stok denetimleri, sepet yönetimi, satış fişi üretimi ve event dispatching sağlar.
 */
public class MarketServiceImpl implements MarketService {
    private final ProductRepository productRepository;
    private final Cart cart = new Cart();
    private final List<CartEventListener> listeners = new CopyOnWriteArrayList<>();

    public MarketServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Cart getCart() {
        return cart;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Optional<Product> getProductByCode(int code) {
        return productRepository.findByCode(code);
    }

    @Override
    public List<Product> getProductsByCategory(ProductCategory category) {
        return productRepository.findByCategory(category);
    }

    @Override
    public List<Product> searchProducts(String query) {
        return productRepository.searchByName(query);
    }

    @Override
    public synchronized void addToCart(int productCode, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Eklenecek miktar en az 1 olmalıdır.");
        }
        Optional<Product> opt = productRepository.findByCode(productCode);
        if (opt.isEmpty()) {
            notifyError(productCode + " kodlu ürün markette bulunamadı!");
            throw new ProductNotFoundException(productCode);
        }
        Product product = opt.get();

        // Sepetteki mevcut miktarı da hesaba katarak stok kontrolü yap
        int currentInCart = cart.getItems().stream()
                .filter(i -> i.getProduct().getCode() == productCode)
                .mapToInt(CartItem::getQuantity)
                .sum();

        if (currentInCart + quantity > product.getStock()) {
            InsufficientStockException ex = new InsufficientStockException(product.getName(), currentInCart + quantity, product.getStock());
            notifyError(ex.getMessage());
            throw ex;
        }

        cart.addItem(product, quantity);
        notifyCartUpdated();
    }

    @Override
    public synchronized void removeFromCart(int productCode) {
        boolean removed = cart.removeItem(productCode);
        if (removed) {
            notifyCartUpdated();
        }
    }

    @Override
    public synchronized void decreaseQuantityInCart(int productCode, int amount) {
        boolean decreased = cart.decreaseQuantity(productCode, amount);
        if (decreased) {
            notifyCartUpdated();
        }
    }

    @Override
    public synchronized void clearCart() {
        cart.clear();
        notifyCartUpdated();
    }

    @Override
    public synchronized void applyDiscountRate(double rate) {
        cart.setDiscountRate(rate);
        notifyCartUpdated();
    }

    @Override
    public synchronized Receipt checkout(PaymentMethod paymentMethod, double paidAmount) {
        if (cart.isEmpty()) {
            throw new MarketException("Sepetiniz boş! Ödeme yapmadan önce ürün ekleyiniz.");
        }
        double total = cart.getTotalAmount();
        if (paidAmount < total) {
            throw new MarketException(String.format("Yetersiz ödeme! Toplam: %.2f ₺, Verilen: %.2f ₺ (Eksik: %.2f ₺)",
                    total, paidAmount, (total - paidAmount)));
        }

        // 1. Stokları düş
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            p.deductStock(item.getQuantity());
        }

        // 2. Satış Fişi Oluştur
        String receiptId = "RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Receipt receipt = new Receipt(
                receiptId,
                cart.getItems(),
                cart.getSubtotal(),
                cart.getDiscountAmount(),
                cart.getTaxAmount(),
                cart.getTotalAmount(),
                paymentMethod != null ? paymentMethod : PaymentMethod.NAKIT,
                paidAmount
        );

        // 3. Sepeti temizle ve olayları bildir
        cart.clear();
        notifyCartUpdated();
        notifyProductStockChanged();
        notifyCheckoutSuccess(receipt);

        return receipt;
    }

    @Override
    public synchronized boolean addProductToCatalog(Product product) {
        boolean added = productRepository.add(product);
        if (added) {
            notifyProductStockChanged();
        }
        return added;
    }

    @Override
    public synchronized boolean removeProductFromCatalog(int productCode) {
        boolean removed = productRepository.removeByCode(productCode);
        if (removed) {
            cart.removeItem(productCode);
            notifyCartUpdated();
            notifyProductStockChanged();
        }
        return removed;
    }

    @Override
    public synchronized void updateStock(int productCode, int newStock) {
        Optional<Product> opt = productRepository.findByCode(productCode);
        if (opt.isPresent()) {
            opt.get().setStock(newStock);
            notifyProductStockChanged();
        }
    }

    @Override
    public void addEventListener(CartEventListener listener) {
        if (listener != null) listeners.add(listener);
    }

    @Override
    public void removeEventListener(CartEventListener listener) {
        listeners.remove(listener);
    }

    private void notifyCartUpdated() {
        for (CartEventListener l : listeners) {
            try { l.onCartUpdated(cart); } catch (Exception ignored) {}
        }
    }

    private void notifyCheckoutSuccess(Receipt receipt) {
        for (CartEventListener l : listeners) {
            try { l.onCheckoutSuccess(receipt); } catch (Exception ignored) {}
        }
    }

    private void notifyProductStockChanged() {
        for (CartEventListener l : listeners) {
            try { l.onProductStockChanged(); } catch (Exception ignored) {}
        }
    }

    private void notifyError(String msg) {
        for (CartEventListener l : listeners) {
            try { l.onError(msg); } catch (Exception ignored) {}
        }
    }
}
