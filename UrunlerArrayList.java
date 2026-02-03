public class UrunlerArrayList {
    java.util.ArrayList<String> urunler=new java.util.ArrayList<>();
    public void add(String urun){
        urunler.add(urun);
    }
    public void remove(String urun){
        if(urunler.contains(urun)){
            urunler.remove(urun);
        }else{
            System.out.println("sepette böyle bir ürün yok");
        }
    }
    public void listele(){
        for(String urun:urunler){
            System.out.println(urun);
        }
    }
}
