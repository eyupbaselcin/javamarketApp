import java.util.Scanner;

public class MarketApp {
    static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) throws Exception {
        System.out.println("Markete hoşgeldiniz!");
        Xmarket xmarket=new Xmarket();
        Xmarket.urunler();
        xmarket.urunEkle();
        System.out.println("ürün çılarmak ister misiniz? (evet/hayır)");
        String cevap=scanner.next();
        if(cevap.equalsIgnoreCase("evet")){
            xmarket.urunCikar();
        }else{
            System.out.println("alışverişe devam edebilirsiniz.");
        }
        System.out.println("sepetinizdeki ürünler:");
        xmarket.urunListele();
        System.out.println("iyi günler dileriz!");

    }
}
