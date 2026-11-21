package com.javamarket.model;

import com.javamarket.enums.PaymentMethod;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Satış faturası / Alışveriş fişi modeli.
 */
public class Receipt {
    private final String receiptId;
    private final LocalDateTime timestamp;
    private final List<CartItem> items;
    private final double subtotal;
    private final double discount;
    private final double tax;
    private final double total;
    private final PaymentMethod paymentMethod;
    private final double paidAmount;
    private final double change;

    public Receipt(String receiptId, List<CartItem> items, double subtotal, double discount,
                   double tax, double total, PaymentMethod paymentMethod, double paidAmount) {
        this.receiptId = receiptId;
        this.timestamp = LocalDateTime.now();
        this.items = List.copyOf(items);
        this.subtotal = subtotal;
        this.discount = discount;
        this.tax = tax;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.paidAmount = paidAmount;
        this.change = Math.max(0, paidAmount - total);
    }

    public String getReceiptId() {
        return receiptId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTax() {
        return tax;
    }

    public double getTotal() {
        return total;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public double getChange() {
        return change;
    }

    public String formatReceiptText() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        sb.append("=========================================\n");
        sb.append("           🏪 X-MARKET SUPERSTORE         \n");
        sb.append("       MERKEZ ŞUBE - TEL: 0850 123 45 67  \n");
        sb.append("=========================================\n");
        sb.append("Fiş No   : ").append(receiptId).append("\n");
        sb.append("Tarih    : ").append(timestamp.format(dtf)).append("\n");
        sb.append("Ödeme    : ").append(paymentMethod.getDisplayName()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-18s %4s %8s %8s\n", "ÜRÜN ADI", "ADET", "FİYAT", "TUTAR"));
        sb.append("-----------------------------------------\n");

        for (CartItem item : items) {
            sb.append(String.format("%-18s %4d %7.2f₺ %7.2f₺\n",
                    truncate(item.getProduct().getName(), 18),
                    item.getQuantity(),
                    item.getProduct().getUnitPrice(),
                    item.getSubtotal()));
        }

        sb.append("-----------------------------------------\n");
        sb.append(String.format("Ara Toplam          : %12.2f ₺\n", subtotal));
        if (discount > 0) {
            sb.append(String.format("İndirim Tutarı      : -%11.2f ₺\n", discount));
        }
        sb.append(String.format("KDV Tutarı (%%10)    : %12.2f ₺\n", tax));
        sb.append("=========================================\n");
        sb.append(String.format("GENEL TOPLAM        : %12.2f ₺\n", total));
        sb.append("=========================================\n");
        sb.append(String.format("Alınan Tutar        : %12.2f ₺\n", paidAmount));
        sb.append(String.format("Para Üstü           : %12.2f ₺\n", change));
        sb.append("-----------------------------------------\n");
        sb.append("    BİZİ TERCİH ETTİĞİNİZ İÇİN TEŞEKKÜRLER! \n");
        sb.append("         YİNE BEKLERİZ • İYİ GÜNLER         \n");
        sb.append("=========================================\n");
        return sb.toString();
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
