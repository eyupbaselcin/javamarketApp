# 🏪 X-Market Superstore POS & Shopping System (Java 25 Enterprise Edition)

Bu proje, temel bir market alışveriş uygulamasının **Clean Code**, **SOLID prensipleri**, **Kurumsal Katmanlı Mimari (MVC)**, **Observer (Gözlemci) Tasarım Deseni**, **Stok & Kasa Yönetimi** ve modern bir **Süpermarket POS Grafiksel Kullanıcı Arayüzü (GUI)** ile kurumsal düzeyde bir perakende yazılımına dönüştürülmüş halidir.

## 📸 Ekran Görüntüsü

![X-Market POS Kasa Ekranı](docs/pos-ekran.png)

---

## ⚡ HIZLI BAŞLATMA (Nasıl Çalıştırılır?)

Projenizi çalıştırmanın **4 farklı ve pratik yolu** mevcuttur:

### 1️⃣ Yöntem: Çift Tıklayarak Çalıştırma (En Kolay Yol 🖱️)

Proje klasörünü dosya yöneticisinde (Windows Gezgini) açın:

| Dosya Adı | Açıklama | Ne Yapar? |
| :--- | :--- | :--- |
| **`run-gui.bat`** | 🌟 **Süpermarket POS Kasa (GUI)** | Çift tıkladığınızda kodları derler ve **Market Kasa Arayüzünü** açar. |
| **`run-cli.bat`** | 💻 **Konsol Kasa Menüsü (CLI)** | Çift tıkladığınızda terminal üzerinden çalışan interaktif kasa menüsünü başlatır. |
| **`run-tests.bat`** | 🧪 **Birim Testleri** | Çift tıkladığınızda tüm iş kurallarını (Birim Testleri) otomatik koşturur ve sonuçları gösterir. |

---

### 2️⃣ Yöntem: Terminal / PowerShell ile Çalıştırma

Proje dizininde PowerShell veya Komut İstemi (CMD) açarak:

#### 🏪 Süpermarket POS Kasa Arayüzünü (GUI) Başlatmak İçin:
```powershell
.\run-gui.ps1
```
*(veya CMD üzerinden `run-gui.bat`)*

#### 💻 Konsol (CLI) Menüsünü Başlatmak İçin:
```powershell
.\run-cli.ps1
```
*(veya CMD üzerinden `run-cli.bat`)*

#### 🧪 Birim Testleri Çalıştırmak İçin:
```powershell
.\run-tests.ps1
```

---

### 3️⃣ Yöntem: VS Code veya IntelliJ IDEA İçinden Çalıştırma (IDE)

1. Projeyi IDE'nizde açın.
2. `src/main/java/com/javamarket/Main.java` dosyasını açın.
3. `main` fonksiyonunun yanındaki yeşil **Run ▶** butonuna tıklayın:
   - **Görsel Arayüz (GUI)** için doğrudan çalıştırın.
   - **Konsol Modu (CLI)** için çalıştırma argümanına `--cli` ekleyin.

---

### 4️⃣ Yöntem: Maven ile Derleme ve Paketleme

```bash
# 1. Projeyi derleyin ve paketleyin
mvn clean package

# 2. Üretilen çalıştırılabilir JAR dosyasını başlatın
java -jar target/market-pos-system-2.0.0.jar
```

---

## 🛒 Süpermarket POS Sistemi Özellikleri

1. **Dinamik Reyon & Ürün Kataloğu:**
   - 7 Farklı Kategori: *Manav & Sebze-Meyve, Temel Gıda, Süt & Kahvaltılık, Fırın, İçecekler, Temizlik, Atıştırmalık*.
   - **Canlı Arama Çubuğu:** Ürün adı veya kod numarasını yazdığınız anda saniyesinde filtreleme.
   - **Ürün Kartları:** Her ürünün görsel kategorisi, birim fiyatı (₺), birim türü (kg/adet/paket) ve gerçek zamanlı kalan stok miktarı.
2. **Gelişmiş Alışveriş Sepeti (Kasa):**
   - Tek tıkla sepete ekleme, adet artırma ve azaltma.
   - **Gerçek Zamanlı Hesaplama:**
     - Ara Toplam (₺)
     - %10 Kupon İndirimi Desteği
     - KDV Tutarı (%10)
     - **Genel Toplam (₺)**
3. **Kasa & Ödeme Diyaloğu:**
   - **Ödeme Seçenekleri:** Nakit, Kredi/Banka Kartı, Temassız Mobil Ödeme.
   - Nakit ödemelerde verilen tutara göre **otomatik para üstü hesaplama**.
   - **Termal Satış Fişi / Fatura Önizlemesi:** Ayrıntılı ürün dökümü, fiş numarası, tarih/saat, KDV ve para üstü dökümü.
4. **Stok & Ürün Yönetimi:**
   - Satış tamamlandığında ürün stokları depodan otomatik olarak düşer.
   - Markete yeni ürün ekleme ve tükenen stokları güncelleme paneli.

---

## 🌟 Neler Değişti? (Profesyonel Dönüşüm Özeti)

| Kriter | Eski Kod Yapısı | Yeni Profesyonel Mimari |
| :--- | :--- | :--- |
| **Mimari** | Sadece String listesi ve sabit switch-case | **Katmanlı Mimari (MVC - Model View Controller)** |
| **Arayüz (UI)** | Sadece Scanner ile ürün kodu alma | **Modern Süpermarket POS Kasa (Swing GUI)** + **CLI** |
| **Tasarım Deseni** | Yok | **Observer (Event-Driven)**, **Repository**, **Adapter** |
| **Ürün & Sepet** | Sadece ürün adı tutuluyordu | **Product, CartItem, Cart, Receipt** nesneleri |
| **Stok & Muhasebe** | Fiyat, stok ve KDV yoktu | **Birim Fiyat (₺), KDV (%10), İndirim, Stok Takibi, Fiş** |
| **Test Edilebilirlik** | Test yazılamaz durumdaydı | **Tam Kapsamlı Birim Testler (Unit Tests)** |

---

## 🏗️ Proje Dizin Yapısı

```
javamarketApp/
├── src/main/java/com/javamarket/
│   ├── controller/
│   │   └── MarketController.java         # Arayüz ile Servis katmanını bağlayan MVC Kontrolörü
│   ├── enums/
│   │   ├── ProductCategory.java          # Manav, Temel Gıda, Süt, Fırın, İçecek vb.
│   │   ├── PaymentMethod.java            # Nakit, Kredi Kartı, Temassız
│   │   └── UnitType.java                 # kg, adet, paket, L
│   ├── event/
│   │   └── CartEventListener.java        # Observer Deseni (Sepet ve Kasa bildirimleri)
│   ├── exception/
│   │   ├── MarketException.java          # Temel istisna
│   │   ├── ProductNotFoundException.java # Ürün bulunamadı hatası
│   │   └── InsufficientStockException.java # Yetersiz stok hatası
│   ├── model/
│   │   ├── Product.java                  # Ürün modeli (Kod, İsim, Fiyat, Stok, Kategori)
│   │   ├── CartItem.java                 # Sepet satır kalemi
│   │   ├── Cart.java                     # Sepet, KDV, İndirim ve Toplam hesabı
│   │   └── Receipt.java                  # Fatura / Satış fişi modeli
│   ├── repository/
│   │   ├── ProductRepository.java        # Veri erişim soyutlaması
│   │   └── InMemoryProductRepository.java# 24+ market ürünü veri kataloğu
│   ├── service/
│   │   ├── MarketService.java            # İş kuralları arayüzü
│   │   └── MarketServiceImpl.java        # Sepet yönetimi, stok düşümü, satış kuralları
│   ├── ui/
│   │   ├── gui/
│   │   │   └── MarketPosGui.java         # POS Kasa ve Ürün Reyonu Arayüzü (Swing)
│   │   └── console/
│   │       └── ConsoleMarketApp.java     # İnteraktif ASCII Konsol Kasa Menüsü
│   └── Main.java                         # Dependency Injection ve Uygulama Başlatıcısı
│
├── src/test/java/com/javamarket/
│   └── MarketServiceTest.java            # Birim Test Paketi
│
├── run-gui.bat / run-gui.ps1             # 🌟 Süpermarket POS GUI'yi başlat
├── run-cli.bat / run-cli.ps1             # 💻 Konsol Kasa Menüsünü başlat
├── run-tests.bat / run-tests.ps1         # 🧪 Birim Testleri çalıştır
├── pom.xml                               # Maven Yapılandırma Dosyası
├── Alisveris.java, Xmarket.java, ...     # Geriye dönük uyumluluk adaptörleri
└── README.md                             # Proje Dokümantasyonu
```

---

## 🧪 Birim Test Sonuçları

```
==================================================
  RUNNING X-MARKET APPLICATION UNIT TESTS         
==================================================
 [PASS] Cart should have 2 items
 [PASS] Subtotal should be 69.00 TL
 [PASS] Tax should be 10%
 [PASS] Total amount with tax
 [PASS] Stock should decrease by 5 after checkout
 [PASS] Cart should be cleared after checkout
 [PASS] Receipt ID should be generated
 [PASS] Properly throws InsufficientStockException
 [PASS] Properly throws ProductNotFoundException
 [PASS] Discount amount should be 10.00 TL
 [PASS] Tax on discounted subtotal
 [PASS] Total after discount and tax
 [PASS] Quantity should decrease from 3 to 2
 [PASS] Cart should be empty after item removal
==================================================
TEST RESULTS: 14 PASSED, 0 FAILED.
==================================================
```
