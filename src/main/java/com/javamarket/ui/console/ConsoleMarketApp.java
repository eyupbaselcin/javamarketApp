package com.javamarket.ui.console;

import com.javamarket.controller.MarketController;
import com.javamarket.enums.PaymentMethod;
import com.javamarket.model.Cart;
import com.javamarket.model.CartItem;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;

import java.util.List;
import java.util.Scanner;

/**
 * Konsol (CLI) tabanlı kullanıcı arayüzü.
 */
public class ConsoleMarketApp {
    private final MarketController controller;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMarketApp(MarketController controller) {
        this.controller = controller;
    }

    public void start() {
        boolean running = true;
        printWelcomeBanner();

        while (running) {
            printMenu();
            System.out.print("➤ Seçiminiz (0-7): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "0" -> {
                    System.out.println("\n[+] Bizi tercih ettiğiniz için teşekkür ederiz. İyi günler!");
                    running = false;
                }
                case "1" -> handleListProducts();
                case "2" -> handleAddToCart();
                case "3" -> handleViewCart();
                case "4" -> handleRemoveFromCart();
                case "5" -> handleApplyDiscount();
                case "6" -> handleCheckout();
                case "7" -> handleClearCart();
                default -> System.out.println("[-] Geçersiz seçim! Lütfen menüdeki numaralardan birini giriniz.");
            }
        }
    }

    private void printWelcomeBanner() {
        System.out.println("============================================================");
        System.out.println("           🏪 X-MARKET SUPERSTORE POS TERMINAL              ");
        System.out.println("      Hızlı Kasa, Stok Yönetimi ve Alışveriş Sistemi        ");
        System.out.println("============================================================");
    }

    private void printMenu() {
        Cart cart = controller.getCart();
        System.out.println("\n-------------------- [ KASA İŞLEM MENÜSÜ ] ------------------");
        System.out.println("  1- Reyondaki Ürünleri Listele");
        System.out.println("  2- Sepete Ürün Ekle (Kod & Adet ile)");
        System.out.println("  3- Sepeti Görüntüle (" + cart.getItemCount() + " Ürün | Toplam: " + String.format("%.2f ₺", cart.getTotalAmount()) + ")");
        System.out.println("  4- Sepetten Ürün Çıkar / Azalt");
        System.out.println("  5- İndirim Kuponu Uygula (%10 İndirim)");
        System.out.println("  6- Ödeme Yap & Fiş Al (Kasa Kapat)");
        System.out.println("  7- Sepeti Tamamen Temizle");
        System.out.println("  0- Çıkış Yap");
        System.out.println("-------------------------------------------------------------");
    }

    private void handleListProducts() {
        List<Product> products = controller.getAllProducts();
        System.out.println("\n====================== REYON ÜRÜN KATALOĞU ======================");
        System.out.printf("%-5s %-24s %-20s %-12s %-8s\n", "KOD", "ÜRÜN ADI", "KATEGORİ", "FİYAT", "STOK");
        System.out.println("-----------------------------------------------------------------");
        for (Product p : products) {
            System.out.printf("#%-4d %-24s %-20s %7.2f ₺   %d %s\n",
                    p.getCode(), p.getName(), p.getCategory().getDisplayName(), p.getUnitPrice(), p.getStock(), p.getUnitType().getSymbol());
        }
        System.out.println("=================================================================");
    }

    private void handleAddToCart() {
        System.out.print("Eklemek istediğiniz ürünün kodunu giriniz: ");
        try {
            int code = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Kaç adet eklemek istiyorsunuz?: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());

            boolean success = controller.addToCart(code, qty);
            if (success) {
                System.out.println("[+] Ürün başarıyla sepete eklendi!");
            }
        } catch (NumberFormatException e) {
            System.out.println("[-] Hata: Sayısal bir değer girmelisiniz!");
        }
    }

    private void handleViewCart() {
        Cart cart = controller.getCart();
        if (cart.isEmpty()) {
            System.out.println("[!] Sepetiniz şu anda boş.");
            return;
        }

        System.out.println("\n====================== ALIŞVERİŞ SEPETİNİZ ======================");
        for (CartItem item : cart.getItems()) {
            System.out.println(" 👉 " + item);
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("  Ara Toplam   : %10.2f ₺\n", cart.getSubtotal());
        if (cart.getDiscountAmount() > 0) {
            System.out.printf("  İndirim      : -%9.2f ₺\n", cart.getDiscountAmount());
        }
        System.out.printf("  KDV (%%10)    : %10.2f ₺\n", cart.getTaxAmount());
        System.out.printf("  GENEL TOPLAM : %10.2f ₺\n", cart.getTotalAmount());
        System.out.println("=================================================================");
    }

    private void handleRemoveFromCart() {
        Cart cart = controller.getCart();
        if (cart.isEmpty()) {
            System.out.println("[!] Sepetiniz boş!");
            return;
        }
        handleViewCart();
        System.out.print("Çıkarmak istediğiniz ürünün kodunu giriniz: ");
        try {
            int code = Integer.parseInt(scanner.nextLine().trim());
            controller.removeFromCart(code);
            System.out.println("[+] Ürün sepetten çıkarıldı.");
        } catch (NumberFormatException e) {
            System.out.println("[-] Hata: Geçerli bir kod girmelisiniz.");
        }
    }

    private void handleApplyDiscount() {
        controller.applyDiscount(0.10);
        System.out.println("[+] %10 Kupon İndirimi sepete uygulandı!");
    }

    private void handleCheckout() {
        Cart cart = controller.getCart();
        if (cart.isEmpty()) {
            System.out.println("[-] Sepetiniz boş! Ödeme yapamazsınız.");
            return;
        }

        double total = cart.getTotalAmount();
        System.out.printf("\nÖdenecek Tutar: %.2f ₺\n", total);
        System.out.println("Ödeme Yöntemi Seçiniz:");
        System.out.println("  1- Nakit");
        System.out.println("  2- Kredi / Banka Kartı");
        System.out.println("  3- Temassız / Mobil");
        System.out.print("Seçiminiz (1-3): ");

        String m = scanner.nextLine().trim();
        PaymentMethod pm = switch (m) {
            case "2" -> PaymentMethod.KREDI_KARTI;
            case "3" -> PaymentMethod.TEMASSIZ;
            default -> PaymentMethod.NAKIT;
        };

        double paid = total;
        if (pm == PaymentMethod.NAKIT) {
            System.out.print("Verilen Nakit Miktarı (₺): ");
            try {
                paid = Double.parseDouble(scanner.nextLine().replace(",", ".").trim());
            } catch (NumberFormatException e) {
                System.out.println("[-] Geçersiz tutar girildi.");
                return;
            }
        }

        try {
            Receipt receipt = controller.checkout(pm, paid);
            System.out.println("\n" + receipt.formatReceiptText());
            System.out.println("[+] Ödeme başarıyla tamamlandı ve fiş kesildi!");
        } catch (Exception e) {
            System.out.println("[-] Ödeme Başarısız: " + e.getMessage());
        }
    }

    private void handleClearCart() {
        controller.clearCart();
        System.out.println("[+] Sepet tamamen temizlendi.");
    }
}
