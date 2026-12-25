# Denezo Client (mod) v0.8.1 — Fabric 1.21.11

Sadece istemci. Denezo Client launcher'ı bu modu otomatik kurar ve kilitler (silinemez, kapatılamaz).

- **Ana menü:** Vanilla menünün yerine Denezo resmi. Sadece saçlar dalgalanır (çizim yok, hazır resim). Butonlar solda, yarı saydam cam.
- **Sağ Shift:** Modül listesi. Şimdilik 2 modül:
  - **Şeytan Kanatları** (Kozmetik): siyah/kızıl kanatlar ve kırmızı hale. Boyut ve çırpma ayarlı. Sadece kendi karakterinde, üçüncü kişi bakışında görünür.
  - **Fullbright**: karanlıkta her yer aydınlık (sadece istemcide).
- **ESC menüsü:** Arka plan da aynı resim (modül listesinden kapatılabilir).

Ayar dosyası: `config/denezoclient.properties`.

## Derleme (GitHub)
1. Bu klasörün içindekileri yeni bir repoya yükle (repo adında nokta olmasın).
2. Actions > Build jar çalışınca `DenezoClient-jar` artifact'ından `DenezoClient-0.8.1.jar` iner.
3. Jar'ı launcher'ın `bundled-mods/` klasörüne koy (launcher kilitli paket olarak kurar).

Not: Resim sana ait kaynaktandır; yayınlarsan kullanım hakkı senin sorumluluğundadır. Kod gerçek Minecraft ile derlenip denenmedi.

## v0.8.0
- Animasyon paketi aç/kapat (Oyun sayfası). Yeni sade logo.

## v0.7.0
- Günlük Görevler (çarktan): Gezgin (1000 blok), Zıpzıp (100 zıplama), Oyuncu (30 dk), Tıkla (500 tık). Her gün yenilenir, tamamlayınca D Point ödülü alınır. Görev dosyası imzasız ve yerel.
- Mod logosu (mor "D"): Mod Menu ve mod listesinde görünür.
- Launcher "Denezo Pack" kaynak paketini kurar (mor artı imleç, hotbar seçimi, XP çubuğu, butonlar).

## v0.6.0
- HUD paketi (Araçlar sayfası): ping, CPS sayacı, hız, saat, oyun günü, zırh ve eldeki eşya dayanıklılığı, HUD rengi (Mor/Mavi/Yeşil/Kırmızı/Beyaz). Her 1 saatlik oyunda "+400 D kazandın!" bildirimi.

## v0.5.0
- Sağ Shift artık yuvarlak kategori menüsü (Kozmetik, Görüş, Araçlar, Oyun, Market, Galeri; boş dilimlerde "Yakında"). Menüler animasyonla açılır.
- D Market (Alt + P, ESC menüsü veya çarktan): kartlı mağaza. Şeytan Kanatları 1500 D, Neon Kulaklar 900 D, Mor Aura 1200 D. Alınanlar mağazadan takılıp çıkarılır; Kozmetik sayfasında boyut ayarları var.
- Müzik: launcher'dan seçilir (mod içinde müzik yok).

## v0.4.0
- D Point: oyundayken saatte 400 D kazanılır (launcher ile paylaşılan imzalı profil dosyası). D Point Mağazası: Şeytan Kanatları 1500 D, "sınırlı seri 3 adet" etiketiyle. Kanatlar artık mağazadan alınınca çalışır.
- ESC menüsünde alt sırada "Ekran Görüntüleri" (liste, aç, sil, klasörü aç) ve "D Mağaza" düğmeleri. Sağ Shift listesinde de aynıları var.
- El sallama: boştayken 45-90 saniyede bir kolunu sallar (kapatılabilir).
- Kurucu rozeti: launcher'da profil kodu girilince ekranın solunda Denezo logosu ve "D kurucu" görünür.
- Sınırlar: bakiye ve rozet sadece bu bilgisayarda geçerlidir; "3 adet sınırlı" stok herkes için ortak değildir; başkaları rozetini görmez (bunlar sunucu ister). Ekran kaydı menüsü yok.

## v0.3.1
- Yeni modüller (ARAÇLAR): Bilgi HUD (FPS/koordinat/yön), Tuş göstergesi (WASD), Otomatik koşu, Yakınlaştırma (C tuşu, gücü ayarlanır). Modül listesi sığmazsa fare tekerleğiyle kayar.
- ESC arka plan şeffaflığı ayarı: Sağ Shift > OYUN > "ESC arka plan şeffaflığı" (%0-%100). %100'de resim tam kaplar, daha azında oyun dünyası resmin arkasından görünür.

## v0.2.1
- ESC menüsü: butonlar yarı saydam cam, menü açılırken butonlar soldan kayarak belirir (vanilla butonlar görünmez olur, tıklama aynen çalışır).
- Kasma koruması (Sağ Shift listesi > OYUN): FPS 5 saniye boyunca 30'un altında kalırsa çizim mesafesi, parçacıklar ve uzak varlıklar adım adım kısılır. Ayar dosyasına yazılmaz. İstersen kapatılır.
- Launcher ile birlikte: Sodium ve Fabric API zorunlu paket; launcher kurulmadan oyunu başlatmaz.

## v0.8.1
- Kelebek bıçak: Netherite kılıç 3D bıçak modeli (kaynak paketi). V tuşu: elde netherite kılıç varken bıçak çevirme animasyonu. Modül listesi > Oyun > "Kelebek bıçak çevirme" ile kapanır. Viewmodel modlarıyla çakışmaz (mixin yok, HUD üstünde çizilir).
