import com.javamarket.Main;
import java.util.Scanner;

/**
 * MarketApp - Uygulama Başlatıcısı.
 * Kullanıcıya modern Görsel POS Arayüzü (GUI) veya Konsol Kasa Menüsü seçimi sunar.
 */
public class MarketApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("======================================================");
        System.out.println("         🏪 X-MARKET PRO POS & KASA SISTEMI           ");
        System.out.println("======================================================");
        System.out.println("Lutfen calistirma modunu seciniz:");
        System.out.println("  1- 🌟 Modern Gorsel Arayuz (Supermarket POS GUI)");
        System.out.println("  2- 💻 Gelismis Konsol Kumanda Menusu (CLI)");
        System.out.print("Seciminiz (1 veya 2, Varsayilan: 1): ");

        String choice = scanner.nextLine().trim();
        if (choice.equals("2")) {
            Main.main(new String[]{"--cli"});
        } else {
            System.out.println("\n[+] X-Market POS Gorsel Arayuzu (GUI) baslatiliyor...");
            Main.main(new String[]{});
        }
    }
}
