import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ürün listesi sarmalayıcısı - Geriye dönük uyumluluk sınıfı.
 */
public class UrunlerArrayList {
    private final ArrayList<String> urunler = new ArrayList<>();

    public void add(String urun) {
        if (urun != null && !urun.trim().isEmpty()) {
            urunler.add(urun.trim());
        }
    }

    public void remove(String urun) {
        if (urunler.contains(urun)) {
            urunler.remove(urun);
            System.out.println("[+] " + urun + " sepetten cikarildi.");
        } else {
            System.out.println("[-] Sepette boyle bir urun yok: " + urun);
        }
    }

    public void listele() {
        if (urunler.isEmpty()) {
            System.out.println("Sepetiniz bos.");
            return;
        }
        for (int i = 0; i < urunler.size(); i++) {
            System.out.println((i + 1) + ". " + urunler.get(i));
        }
    }

    public List<String> getUrunler() {
        return Collections.unmodifiableList(urunler);
    }
}
