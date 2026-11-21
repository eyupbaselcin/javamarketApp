import com.javamarket.controller.MarketController;
import com.javamarket.enums.PaymentMethod;
import com.javamarket.model.CartItem;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;
import com.javamarket.repository.InMemoryProductRepository;
import com.javamarket.service.MarketServiceImpl;

import java.util.Scanner;

/**
 * Xmarket Sınıfı - Profesyonel Servis Katmanı ile Entegre Edilmiş Sürüm.
 * Orijinal metod isimlerini (urunler, urunEkle, urunCikar, urunListele) korurken
 * arkasında SOLID, Repository ve Service mimarisi barındırır.
 */
public class Xmarket extends Alisveris {
    private final MarketController controller;
    private final Scanner scanner = new Scanner(System.in);

    public Xmarket() {
        this.controller = new MarketController(new MarketServiceImpl(new InMemoryProductRepository()));
    }

    public static void urunler() {
        System.out.println("\n--- X-MARKET POPULER URUNLER ---");
        System.out.println("1-  Domates   (34.50 TL / kg)");
        System.out.println("2-  Patates   (19.90 TL / kg)");
        System.out.println("3-  Biber     (42.00 TL / kg)");
        System.out.println("4-  Sogan     (16.50 TL / kg)");
        System.out.println("5-  Salatalik (28.00 TL / kg)");
        System.out.println("6-  Muz       (69.90 TL / kg)");
        System.out.println("7-  Elma      (32.50 TL / kg)");
        System.out.println("8-  Armut     (38.00 TL / kg)");
        System.out.println("9-  Cilek     (85.00 TL / pkt)");
        System.out.println("10- Karpuz    (18.00 TL / kg)");
        System.out.println("--------------------------------");
    }

    @Override
    public void urunEkle() {
        urunler();
        System.out.print("Kac adet/cesit urun eklemek istiyorsunuz?: ");
        try {
            int adet = scanner.nextInt();
            for (int i = 0; i < adet; i++) {
                System.out.print((i + 1) + ". Urun kodunu giriniz (1-10): ");
                int kod = scanner.nextInt();
                boolean eklendi = controller.addToCart(kod, 1);
                if (eklendi) {
                    Product p = controller.getProductByCode(kod).orElse(null);
                    System.out.println("[+] " + (p != null ? p.getName() : "Urun") + " sepete eklendi.");
                } else {
                    System.out.println("[-] Gecersiz kod veya yetersiz stok!");
                }
            }
        } catch (Exception e) {
            System.out.println("[-] Hatali giris yapildi.");
            scanner.nextLine();
        }
    }

    @Override
    public void urunCikar() {
        System.out.print("Cikarmak istediginiz urunun kodunu giriniz: ");
        try {
            int kod = scanner.nextInt();
            controller.removeFromCart(kod);
            System.out.println("[+] Urun sepetten cikarildi.");
        } catch (Exception e) {
            System.out.println("[-] Hatali kod girildi.");
            scanner.nextLine();
        }
    }

    @Override
    public void urunListele() {
        System.out.println("\n--- SEPETINIZDEKI URUNLER ---");
        if (controller.getCart().isEmpty()) {
            System.out.println("Sepetiniz bos.");
            return;
        }
        for (CartItem item : controller.getCart().getItems()) {
            System.out.printf("👉 %-16s x%-2d  (%6.2f TL) = %7.2f TL\n",
                    item.getProduct().getName(), item.getQuantity(),
                    item.getProduct().getUnitPrice(), item.getSubtotal());
        }
        System.out.printf("Genel Toplam (KDV Dahil): %.2f TL\n", controller.getCart().getTotalAmount());
    }

    public MarketController getController() {
        return controller;
    }
}
