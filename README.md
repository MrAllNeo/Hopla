# Hopla! 1.0

Dikey ekranda oynanan, çevrimdışı bir Android tırmanış oyunu. Paket adı `tr.hopla.sky`. Android 6.0 ve üzeri, OpenGL ES 2.0 gerektirir. Reklam, hesap ve uygulama içi satın alma yoktur.

## Nasıl oynanır?

1. Ana menüde yanlardaki oklarla bir karakter seç ve Oyna'ya dokun.
2. Sağ veya sol okla hız kazan. Sarı yukarı okla zıpla. Tuşu basılı tutarsan karakter yere değer değmez yeniden sıçrar. Hızlı bir koşu ve yeterli seri bonusuyla tek seferde üç kat çıkabilirsin.
3. Her inişte önceki en yüksek katını geç ve en geç 0,64 saniye içinde tekrar sıçra. Üçüncü başarılı inişte özel iz açılır. Aynı kata veya daha aşağıya inmek seriyi bitirir.
4. Üçüncü kattan itibaren kamera kendiliğinden de yükselir. Kameranın altında kalırsan tur biter. Üstteki duraklatma tuşuyla ara verebilirsin.
5. Her 16 katta ortam değişir. Altı bölgeden sonra döngü sürer. En iyi katın, ses ve performans tercihlerin ve karakterin cihazda saklanır.

| Karakter | Seri efekti |
|---|---|
| Kıvıl | Alev |
| Pof | Kalp |
| Kutup | Kar kristali |
| Volt | Yıldırım |
| Bambu | Yaprak |
| Misket | Pati |
| Atlas | Yıldız |
| Luna | Hilal |
| Filiz | Çiçek |
| Mercan | Kabarcık |

## Performans

Ana menüde sağ üstteki OTO düğmesiyle EKO'ya geçebilirsin. EKO parçacık yoğunluğunu ve çizim çözünürlüğünü azaltır. Tüm karakterler ve temalar açık kalır.

- Sabit 120 Hz fizik adımı, oyunda yaklaşık 60 ve menüde 30 kare/sn hedefi. Uzun bir donma sonrasında bir karede en fazla 100 ms simüle edilir.
- Görüntü genişliği üst sınırı OTO'da 720, EKO'da 540 pikseldir. Düşük bellek sınıfında düşük çözünürlük ve küçültülmüş arka planlar kullanılır. OTO, 100 oyun karesinin en az 25'i 23 ms'yi aşarsa o oturumda yükü azaltır.
- Karakter ve platformlar gerçek zamanlı 3D üçgen ağlarıdır. Sabit açılı kamera, derinlik tamponu, yüz başına gölgelendirme, platform altında koyu kontur ve ayak gölgesi kullanılır. Uzak manzara ve arayüz iki boyutludur.
- Kare başına dört çizim çağrısı yapılır. Tek arayüz dokusu, 64 platformluk döngüsel bellek, 48 parçacık ve sabit boyutlu köşe tamponları kullanılır. Temalar başlangıçta yüklenir.
- Derleme bilgisayarındaki 6.000 karelik koşuda ortalama üçgen sayısı OTO'da 1.921 ve EKO'da 1.808 oldu. Bu değerler kare başına çizilen geometri miktarını gösterir.
- 100 tırmanışın toplamı 17.560 kat oldu. 100.000 ardışık platform çiftinin yatay aralığı doğrulandı. 10 karakter ve 8 sanal ekran yüksekliğinin her birleşiminde otomatik oyuncu ilk 96 katı geçti. Altı tema, menüler ve dolu parçacık havuzuyla üretilen 15.360 stres karesinde en büyük kullanım 12.000 köşenin 6.852'siydi.
- Ham sonuçlar `test/Sonuc.txt` içinde. Süreler mikrosaniye cinsinden masaüstü JVM üzerinde fizik ve köşe üretimini kapsar. Android sürücüsü, GPU, görüntüleme, dokunma gecikmesi ve ısınma bu ölçümün dışında kalır. Fiziksel giriş seviyesi telefonda sürekli 60 FPS doğrulanmadı.

## Yeniden derleme

Linux, JDK 17, Android SDK platform 35, Build Tools 35.0.0 ve zip ile proje dizininde çalıştırılır. JAVA_HOME ve ANDROID_HOME tanımlı olmalı. APK üretiminde ağ bağlantısı veya Gradle gerekmez. İmzalama için kendine ait bir parola gir. İlk çalıştırmada proje dizininin bir üstünde signing.jks oluşur. Anahtar ve parolayı özel tut. Farklı anahtarla oluşturulan paket kurulu sürüm üzerine güncelleme olarak yüklenemez.

```bash
export PATH="$JAVA_HOME/bin:$PATH"
bash test.sh
read -rsp "İmzalama parolası " HOPLA_KEY
export HOPLA_KEY
bash build.sh
unset HOPLA_KEY
```

Çıktı `build/Hopla-1.0.apk`. Hazır dokular ve sesler pakete dahildir. Bunları tekrar üretmek istersen Python, NumPy, Pillow ile `python art.py` çalıştır. HOPLA_FONTS dizini altında poppins/Poppins_700Bold.ttf ve poppins/Poppins_700Bold_Italic.ttf dosyaları bulunmalıdır. Yazı tipleri arayüz dokusuna işlenmiştir. Font dosyaları depoda yoktur.
