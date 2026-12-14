# Hopla! 2.0.1

Dikey ekranda oynanan bir Android tırmanış oyunu. Android 6.0 ve üzeri ile OpenGL ES 2.0 gerekir. Paket adı `tr.hopla.summit`. İlk sürümün yanına kurulur. Eski sürümün kayıtlarını içe aktarmaz. Oyunu kaldırmak yerel ilerlemeyi siler.

## İlk tırmanış

1. Ana sayfada karakterini seç. Oyna düğmesine dokun. Sağa ya da sola hızlan, ardından sarı düğmeyle zıpla. Düğmeyi basılı tutarsan karakter yere değer değmez yeniden sıçrar.
2. Seri için önceki en yüksek katını geç ve 0,64 saniye içinde tekrar sıçra. Üçüncü kattan sonra kamera da yükselir. Kameranın altında kalırsan tur biter.
3. İlk 50 kata ulaşarak kule ödülünü kazan. Hedefler bölümünden İlk Adım unvanını da alabilirsin. Ana sayfada Oyna düğmesinin altındaki hedef ilgili sayfayı açar.
4. Stil bölümünde görünüşünü ücretsiz dene. Sarı satın alma düğmesine dokununca eşya hemen kullanılır. Envanter üzerinden değiştir. Kozmetik değişiklikler zıplama gücünü etkilemez.

## İlerleme

- Her yeni kat 1 altın, toplanan para 4 altın, mavi kristal 1 elmas verir. Genel kat rekorunu geçtiğinde tur başına bir kez 100 altın, her 100 katta 200 altın kazanırsın. 5, 10, 25 ve 50 seri bonusları sırasıyla 5, 15, 50 ve 150 altındır.
- 10 başlangıç karakterine ek olarak Ronin, Gölge, Vega, Drako ve Şövalye oyun altınıyla alınabilir. 8 kategoride toplam 120 satın alınabilir seçenek ve 32 özel ödül yuvası var. Gerçek parayla alışveriş ve reklam yok.
- Karakterler ayrı deneyim kazanır. Her 240 XP bir seviye getirir. 10 ile 80 arasında her 10 seviyede bir kategoriye özel Usta eşyası açılır. 90. seviyede 30 elmas kazanırsın. 100. seviyede son görünüm kalıcı olur.
- Seride iz, parıltı, kanat ve özel dönüşüm aşamaları var. Kıvıl 75 seride dokuz kuyruk kazanır. 100 seride özel müzik başlar.
- Günlük ve haftalık üçer görevi tamamlayıp ilgili sandığı aç. Günlük yenilenme UTC gece yarısında, haftalık yenilenme pazartesi günü aynı saatte gerçekleşir. Tur sırasında gün değişirse yenilenme tur sonuna kalır. Sekiz ayrı unvanın her biri için Hedefler bölümünde ilgili satıra dokun.

## Akrobasi

Stil → Akrobasi bölümünde bir hareketi izle ve seç. Takla, Vida, Çift takla ve Salto hareketlerinin renkli izleri ilk zıplayışta görünür. 15 satın alınabilir ve 4 özel seçeneğin her biri için hem OTO hem EKO testleri var. EKO, izlerin parıltı ve çizgi ayrıntılarını azaltır. Akrobasi zıplama mesafesini değiştirmez. 2.0.1 güncellemesini 2.0.0 üzerine kurabilirsin. İlerlemeyi korumak için önceki sürümü kaldırma.

## Kuleler ve oyun modları

Gök Adalar her 16 katta altı tema arasında geçiş yapar. Diğer kuleler Sakura, Buzul, Siber, Cehennem, Uzay, Antik Mısır, Su Altı, Karanlık Şato ve Tanrılar. Her kulede 50. kata ilk ulaşan oyuncu kendi cihazında 150 altın, 5 elmas ve ilgili kule kozmetiğini kazanır. Son iki kule ilk iki kuleyle kozmetik paylaşır.

| Mod | Hedef |
|---|---|
| Klasik | En yüksek kata ulaş. |
| Macera | Her 100 katta gelen muhafızı geçmek için kırmızı bölgelerden kaçıp üç canla 12 kat daha yüksel. Sekiz muhafızın her biri ayrı bir kozmetik açar. |
| Zamana karşı | 60 saniyede en yüksek kata çık. |
| Hardcore | Her inişte önceki en yüksek katını aş. |
| Altın avı | 60 saniyede en fazla hazineyi topla. |
| Kaçış | Yükselen lavdan kaç. |
| Günlük parkur | Herkes için aynı gün aynı Gök Adalar rotasını oyna. |

## Kayıt ve sıralama

İlerleme, envanter, kule ve mod rekorları telefonda tutulur. Oyun çevrimdışı çalışır. Dünya sıralaması için hazır bir genel sunucu tanımlı değildir. İsteğe bağlı ağ özelliği için Android internet izni kullanılır.

`python3 server/leaderboard.py` komutu SQLite kullanan örnek sunucuyu 127.0.0.1 üzerinde 9124 numaralı portta başlatır. Ortam değişkenleri `PORT` ve `HOPLA_DB` ile portu ve veritabanı yolunu seçebilirsin. Android istemcisi için bir HTTPS ters vekil sunucusuyla `/v1/classic` yolunu sun. Rekorlar → Dünya → Sunucu alanına HTTPS kök adresini yaz. Yenile ilk yedi skoru okur. Gönder, Klasik Gök Adalar rekorunu ve sunucuya özel rastgele oyuncu anahtarını yollar. Sunucu anahtarın özetini kaydeder ve otomatik takma ad üretir. İstemci skorları beyana dayanır. Genel kullanıma açmadan önce istek sınırlaması, skor doğrulama ve veri saklama kurallarını değerlendir.

## Performans

Ana menüde sağ üstteki OTO düğmesiyle EKO'ya geçebilirsin. EKO parçacık yoğunluğunu ve çizim çözünürlüğünü azaltır. Tüm karakterler ve temalar açık kalır.

- Sabit 120 Hz fizik adımı, oyunda yaklaşık 60 ve menüde 30 kare/sn hedefi. Uzun bir donma sonrasında bir karede en fazla 100 ms simüle edilir.
- Görüntü genişliği üst sınırı OTO'da 720, EKO'da 540 pikseldir. Düşük bellek sınıfında düşük çözünürlük ve küçültülmüş arka planlar kullanılır. OTO, 100 oyun karesinin en az 25'i 23 ms'yi aşarsa o oturumda yükü azaltır.
- Karakter ve platformlar gerçek zamanlı 3D üçgen ağlarıdır. Sabit açılı kamera, derinlik tamponu, yüz başına gölgelendirme, platform altında koyu kontur ve ayak gölgesi kullanılır. Uzak manzara ve arayüz iki boyutludur.
- Kare başına dört çizim çağrısı yapılır. Tek arayüz dokusu, 64 platformluk döngüsel bellek, 48 parçacık ve sabit boyutlu köşe tamponları kullanılır. Temalar başlangıçta yüklenir.
- 100 otomatik tırmanışta 17.561 kat geçildi. 100.000 ardışık platform çifti doğrulandı. 10 başlangıç karakteri ve 8 ekran yüksekliğiyle 80 koşunun tümünde 96. kata ulaşıldı. 15.360 genel stres karesine ek olarak 15 karakter, 10 kule ve 20 stilin her birinde muhafız ve dolu parçacık havuzuyla 6.000 sahne denendi. En yüksek değer 16.000 köşenin 14.364'sı oldu.
- Ham sonuçlar `test/Sonuc.txt` içinde. Süreler mikrosaniye cinsinden masaüstü JVM üzerinde fizik ve köşe üretimini kapsar. Android sürücüsü, GPU, görüntüleme, dokunma gecikmesi ve ısınma bu ölçümün dışında kalır. Fiziksel giriş seviyesi telefonda sürekli 60 FPS doğrulanmadı.

## Yeniden derleme

Linux, Python 3.10 veya üzeri, JDK 17, Android SDK platform 35, Build Tools 35.0.0 ve zip ile proje dizininde çalıştırılır. JAVA_HOME ve ANDROID_HOME tanımlı olmalı. APK üretiminde ağ bağlantısı veya Gradle gerekmez. İmzalama için kendine ait bir parola gir. İlk çalıştırmada proje dizininin bir üstünde signing.jks oluşur. Anahtar ve parolayı özel tut. Farklı anahtarla oluşturulan paket kurulu sürüm üzerine güncelleme olarak yüklenemez.

```bash
export PATH="$JAVA_HOME/bin:$PATH"
bash test.sh
read -rsp "İmzalama parolası " HOPLA_KEY
export HOPLA_KEY
bash build.sh
unset HOPLA_KEY
```

Çıktı `build/Hopla-2.0.1.apk`. Hazır dokular ve sesler pakete dahildir. Bunları tekrar üretmek istersen Python, NumPy, Pillow ve FFmpeg ile `python3 worlds.py` çalıştır. HOPLA_FONTS dizini altında poppins/Poppins_700Bold.ttf ve poppins/Poppins_700Bold_Italic.ttf dosyaları bulunmalıdır. Yazı tipleri arayüz dokusuna işlenmiştir. Font dosyaları depoda yoktur.
