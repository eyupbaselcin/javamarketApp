import java.util.Scanner;

public class Xmarket extends Alisveris {
     UrunlerArrayList urunlerArrayList=new UrunlerArrayList();
    static Scanner scanner = new Scanner(System.in);
    public static void urunler(){
        System.out.println("Ürünler listeleniyor...");
        System.out.println("domates kodu :1 ");
        System.out.println("patates kodu :2 ");
        System.out.println("biber kodu :3 ");
        System.out.println("soğan kodu :4 ");
        System.out.println("salatalık kodu :5 ");
        System.out.println("muz kodu :6 ");
        System.out.println("elma kodu :7 ");
        System.out.println("armut kodu :8 ");
        System.out.println("çilek kodu :9 ");
        System.out.println("karpuz kodu :10 ");
    }
    @Override
    public void urunEkle() {
        System.out.println("eklemek istediğniz ürünün kod numarsını giriniz:");
        urunler();
        System.out.println("kaç adet ürün eklemek istiyorsunuz?");
        int adet=scanner.nextInt();
        System.out.println("ürün kodlarını giriniz:");
        for(int i=0;i<adet;i++){
            int urunkod=scanner.nextInt();
            switch(urunkod){
                case 1:
                    System.out.println("domates sepete eklendi");urunlerArrayList.add("domates"); break;
                case 2:
                    System.out.println("patates sepete eklendi");urunlerArrayList.add("patates");break;
                case 3:
                    System.out.println("biber sepete eklendi");  urunlerArrayList.add("biber"); break;
                case 4:
                    System.out.println("soğan sepete eklendi"); urunlerArrayList.add("soğan");break;
                case 5:
                    System.out.println("salatalık sepete eklendi");urunlerArrayList.add("salatalık"); break;
                case 6:
                    System.out.println("muz sepete eklendi");urunlerArrayList.add("muz"); break;
                case 7:
                    System.out.println("elma sepete eklendi"); urunlerArrayList.add("elma"); break;
                case 8:
                    System.out.println("armut sepete eklendi");urunlerArrayList.add("armut"); break;
                case 9:
                    System.out.println("çilek sepete eklendi"); urunlerArrayList.add("çilek"); break;
                case 10:
                    System.out.println("karpuz sepete eklendi");urunlerArrayList.add("karpuz"); break;
                default:
                    System.out.println("geçersiz kod numarası"); break;
            }
        }
    }
    @Override
    public void urunCikar() {
        System.out.println("çıkarmak istediğiniz ürünün kod numarsını giriniz:");
        int urunkod=scanner.nextInt();
        switch(urunkod){
            case 1:
                System.out.println("domates sepetten çıkarıldı"); 
                urunlerArrayList.remove("domates"); break;
            case 2:
                System.out.println("patates sepetten çıkarıldı"); urunlerArrayList.remove("patates");  break;
            case 3:
                System.out.println("biber sepetten çıkarıldı");  urunlerArrayList.remove("biber"); break;
            case 4:
                System.out.println("soğan sepetten çıkarıldı"); urunlerArrayList.remove("soğan");break;
            case 5:
                System.out.println("salatalık sepetten çıkarıldı");urunlerArrayList.remove("salatalık"); break;
            case 6:
                System.out.println("muz sepetten çıkarıldı");urunlerArrayList.remove("muz"); break;
            case 7:
                System.out.println("elma sepetten çıkarıldı");urunlerArrayList.remove("elma"); break;
            case 8:
                System.out.println("armut sepetten çıkarıldı");urunlerArrayList.remove("armut"); break;
            case 9:
                System.out.println("çilek sepetten çıkarıldı");urunlerArrayList.remove("çilek"); break;
            case 10:
                System.out.println("karpuz sepetten çıkarıldı");urunlerArrayList.remove("karpuz"); break;
            default:
                System.out.println("geçersiz kod numarası"); break;
        }
        
    }
    @Override
    public void urunListele() {
        System.out.println("sepetinizdeki ürünler:");
        urunlerArrayList.listele();
    }

}
