
import java.util.*;

// Oyun ayarlarını tutan sınıf
class OyunAyar {
    int min, max, maxDeneme, zamanLimiti;

    // Oyun ayarlarını başlatan kurucu metot
    public OyunAyar(int min, int max, int maxDeneme, int zamanLimiti) {
        this.min = min;
        this.max = max;
        this.maxDeneme = maxDeneme;
        this.zamanLimiti = zamanLimiti;
    }

    // Zaman limiti aktif mi kontrolü
    public boolean zamanAktif() {
        return zamanLimiti > 0;
    }
}

public class SayiTahminOyunu {
    private int gizliSayi; // Kullanıcının tahmin etmesi gereken sayı
    private int kalanDeneme; // Kullanıcının kalan tahmin hakkı
    private boolean kazandi; // Oyuncu kazanmış mı kontrolü
    private boolean bitti;   // Oyunun bitip bitmediği
    private long baslangicZamani; // Oyunun başladığı zaman
    private OyunAyar ayar;  // Oyun ayarları
    private Scanner girdi;  // Kullanıcıdan giriş almak için Scanner
    private List<Integer> denemeler; // Kullanıcının yaptığı tahminler

    // Oyun sınıfının kurucusu
    public SayiTahminOyunu(OyunAyar ayar, Scanner scanner) {
        this.ayar = ayar;
        // Gizli sayıyı rastgele üret
        this.gizliSayi = new Random().nextInt(ayar.max - ayar.min + 1) + ayar.min;

        // Oyun durumunu başlat
        this.kalanDeneme = ayar.maxDeneme;
        this.kazandi = false;
        this.bitti = false;
        this.girdi = scanner; // Main’den gelen Scanner
        this.denemeler = new ArrayList<>();
        this.baslangicZamani = System.currentTimeMillis(); // Zamanı kaydet
    }
    
    // Kalan süreyi saniye cinsinden hesaplar
    private long kalanSaniye() {
        if (!ayar.zamanAktif()) return -1; // Zaman limiti yoksa -1 döndür
        long gecenSaniye = (System.currentTimeMillis() - baslangicZamani) / 1000;
        return Math.max(0, ayar.zamanLimiti - gecenSaniye);
    }

    // Zaman doldu mu kontrolü
    private boolean zamanBittiMi() { 
        return ayar.zamanAktif() && kalanSaniye() <= 0; 
    }

    // Oyunu başlatan metod
    public void baslat() {
        System.out.println("\n=== SAYI TAHMİN OYUNU BAŞLADI ===");
        System.out.println("Aralık: " + ayar.min + " - " + ayar.max);
        System.out.println("Tahmin etme hakkın: " + ayar.maxDeneme);
        if (ayar.zamanAktif()) System.out.println("Zaman limitin: " + ayar.zamanLimiti + " saniye.");

        while (!bitti) {
            
            // 1. ZAMAN VE DENEME KONTROLÜ
            if (zamanBittiMi()) {
                System.out.println("\n----------------------------------------");
                System.out.println(" SÜRE DOLDU! Tahmin etme hakkın sona erdi.");
                bitti = true;
                break;
            }
            if (kalanDeneme == 0) {
                bitti = true; 
                System.out.println("\n----------------------------------------");
                System.out.println("Out of attempts! The number was " + gizliSayi + ". Better luck next time."); 
                break; 
            }

            // 2. BİLGİLENDİRME: Kalan deneme ve zaman göster
            System.out.println("\n----------------------------------------");
            System.out.printf("Kalan Deneme: %d", kalanDeneme);
            if (ayar.zamanAktif()) {
                System.out.printf(" | Kalan Zaman: %d saniye", kalanSaniye());
            }
            System.out.println(); // Yeni satır
            
            // 3. KULLANICI GİRDİSİ
            System.out.print("Tahmin gir (" + ayar.min + "-" + ayar.max + "): ");
            String line = girdi.nextLine().trim();
            if (line.isEmpty()) continue; // Boş girişleri yok say

            int tahmin;
            try { 
                tahmin = Integer.parseInt(line); // String’i int’e çevir
            } catch (NumberFormatException e) { 
                System.out.println("Lütfen " + ayar.min + "-" + ayar.max + " arasında bir tam sayı girin."); 
                continue; // Hatalı giriş denemeye sayılmaz
            }

            if (tahmin < ayar.min || tahmin > ayar.max) {
                System.out.println("Aralık dışı değer!"); 
                continue; // Aralık dışı değer denemeye sayılmaz
            }

            // 4. TAHMİNİ DEĞERLENDİR
            denemeler.add(tahmin); // Tahmini listeye ekle
            kalanDeneme--; // Deneme hakkını azalt

            if (tahmin < gizliSayi) System.out.println("Too Low!"); // Tahmin küçük
            else if (tahmin > gizliSayi) System.out.println("Too High!"); // Tahmin büyük
            else { 
                kazandi = true; 
                bitti = true; 
                System.out.println("Correct! " + (denemeler.size()) + " denemede kazandınız."); 
            }
        }

        // Oyun bitince özet göster
        oyunOzeti();
    }

    // Oyun özetini gösteren metod
    private void oyunOzeti() {
        System.out.println("\n=== OYUN ÖZETİ ===");
        System.out.println("Hedef sayı: " + gizliSayi);
        System.out.println("Yapılan tahmin sayısı: " + denemeler.size());
        if (!denemeler.isEmpty()) {
             System.out.println("Tahminler: " + denemeler);
        }
        System.out.println(kazandi ? " Tebrikler! Oyunu KAZANDINIZ!" : " Maalesef, KAYBETTİNİZ.");
    }

    // Main metodu
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Kullanıcıdan oyun aralığı seçimi
        System.out.print("Aralık seç: (1) 1-100 (varsayılan 7 deneme, 60 sn) | (2) 1-1000 (varsayılan 10 deneme, 120 sn) : ");
        int secim;
        try { secim = sc.nextInt(); } catch (InputMismatchException e) { secim = 1; }
        
        int min = 1, max;
        int varsayilanDeneme;
        if (secim == 2) {
            max = 1000;
            varsayilanDeneme = 10;
        } else {
            max = 100;
            varsayilanDeneme = 7;
        }

        // Maksimum deneme sayısını al
        System.out.print("Maksimum deneme (" + varsayilanDeneme + "): ");
        int deneme = varsayilanDeneme;
        try { deneme = sc.nextInt(); if (deneme <= 0) deneme = varsayilanDeneme; } catch (InputMismatchException e) {}

        // Zaman limiti kullanımı
        System.out.print("Zaman limiti kullanılsın mı? (e/h): ");
        sc.nextLine(); // Tampon temizle
        String z = sc.nextLine().trim().toLowerCase();
        
        int varsayilanZaman = (max == 100) ? 60 : 120;
        int zaman = 0;
        
        if (z.startsWith("e")) {
             System.out.print("Toplam saniye (" + varsayilanZaman + "): ");
             zaman = varsayilanZaman;
             try { zaman = sc.nextInt(); if (zaman <= 0) zaman = varsayilanZaman; } catch (InputMismatchException e) {}
             sc.nextLine(); // Tampon temizle
        }

        // Oyun ayarlarını oluştur
        OyunAyar ayar = new OyunAyar(min, max, deneme, zaman);
        
        // Oyunu başlat
        new SayiTahminOyunu(ayar, sc).baslat(); 
    }
}
