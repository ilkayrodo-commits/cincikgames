# Cincik Not

Android için el yazısı + ses ile not alma uygulaması ve ana ekran widget'ı.

- **El yazısı → metin:** Alttaki alana parmakla yaz; elini kaldırınca (≈1 sn) yazı metne dönüşür
  (Google ML Kit Digital Ink, Türkçe model; ilk açılışta bir kez indirilir, sonra internetsiz çalışır).
- **Hesap:** `12 + 7 =` gibi `=` ile biten bir işlem yazınca sonuç otomatik eklenir.
  `= Hesapla` düğmesi imlecin bulunduğu satırı hesaplar. Desteklenenler: `+ - x × * ÷ : / ^ √ ( )`, ondalık için `,` veya `.`.
- **Ses → metin:** `🎤 Konuş` telefonun Google ses tanımasını (tr-TR) kullanır.
- **Kopyala:** Notun tamamını panoya kopyalar. `⌫` uzun basınca notu siler.
- **Widget:** Ana ekrana "Cincik Not" widget'ını ekle; son notu gösterir, `Yaz` / `Konuş` ile uygulamayı açar.

## İndirme

Her push'ta GitHub Actions APK'yı derleyip bir Release olarak yayınlar:
https://github.com/ilkayrodo-commits/cincikgames/releases/latest

`app/debug.keystore.b64` (derlemede `debug.keystore` olarak açılır) yalnızca test imzası içindir (her derleme aynı imzayla çıksın, güncelleme kaldırmadan kurulabilsin diye).

---

# Cincik Duvar (`wallpapers/`)

10 hareketli Android canlı duvar kağıdı. Galeride dokun → tam ekran önizle → **Uygula**.

| | Sahne | Hareket |
|---|---|---|
| 1 | Galata Saçları | Kullanıcının duvar kağıdı: saçlar tek parça, kopmasız bir hareket alanıyla kendi üzerinde dalgalanır (yukarı ilerleyen geniş dalgalar + akışkan kıvrılma). Kule tamamen sabit. Telefonu eğince derinlik, dokununca saçlar itilir. |
| 2 | İstanbul Gecesi | Hilal, aydınlatılmış camiler, boğazda yansımalar, geçen vapur |
| 3 | Kuzey Işıkları | Karlı dağlar, göl yansıması, aurora perdeleri |
| 4 | Retro Gün Batımı | Neon ızgara, çizgili güneş |
| 5 | Derin Uzay | Akan bulutsu, kayan yıldızlar |
| 6 | Yağmurlu Cam | Kayan damlalar, bulanık şehir ışıkları; dokununca cam silinir |
| 7 | Okyanus Altı | Işık huzmeleri, kostikler, kabarcıklar, yosunlar |
| 8 | Sakura | Süzülen kiraz yaprakları |
| 9 | Altın Mermer | Akan altın damarlar; dokununca girdap |
| 10 | Lav Lambası | Birleşip ayrılan damlalar |

- Sahneler `app/src/main/assets/shaders/*.frag` (GLSL ES 1.0, ortak başlık `common.glsl`).
- Galata görüntüsü `tools/clean_galata.py` ile ekran görüntüsündeki saat/tarih/simgelerden temizlendi,
  haritalar `tools/galata_maps.py` ile üretildi: saç/gökyüzü/kule ayrımı, kuleye yaklaştıkça ~80 px'lik
  rampayla sıfıra inen hareket ağırlığı ve yumuşak paralaks katmanı.
- `tools/render_shader.js`: sahneleri başsız Chromium'da WebGL ile çizer (önizleme/küçük resim).
- Pil için ~30 fps, görünmezken durur; ağır sahneler düşük çözünürlükte çizilip büyütülür.

---

# Minik Gezgin (`buddy/`)

Ekranda keyfine göre dolaşan turuncu piksel karakter (Claude Code'un yürüyen karakterinden esinlenen özgün çizim).

- Simgeye dokun → karakter ekrana çıkar ve el sallar: yürür, bakınır, göz kırpar, zıplar, dans eder, duvara tırmanır, oturur, uyuklar (z z z), uyanınca gerinir. Gece (23–07) daha çok uyur.
- **Basılı tut → iş menüsü:** 🎨 Resim çiz (bere + şövale, resmi adım adım boyar), 🍳 Yemek yap (aşçı şapkası, kaynayan tencere → çorba), 🧹 Temizlik yap (süpürgeyle gezer, toz bulutları, parıltı), 💃 Dans et, 😴 Uyu.
- Karaktere dokun → kalple zıplar.
- Tutup sürükle → ekranın üstünde **✕** belirir; oraya bırak → küçülerek kapanır. Simgeye tekrar dokununca geri gelir.
- **İsim:** İlk açılışta isim ister; 🎲 ile kendine isim uydurabilir.
- **Gardırop (uygulamanın içi):** 6 kategori x 10 parça (şapka, gözlük, ceket, tişört, pantolon, ayakkabı), 10 hazır kombin, rastgele kombin, kombin kaydetme. Kıyafetler her pozda (yürüme, oturma, dans, tırmanma) otomatik yerine oturur (`Dresser.kt`).
- **🌪 Kaos:** Ekrana domates ve yumurta fırlatır, sprey boyayla çizer, camı çatlatır; sonra sünger ile siler. Ekrandaki hiçbir şeye gerçekten dokunmaz; dokununca hemen temizliğe geçer.
- "Diğer uygulamaların üzerinde göster" izni gerekir (ilk açılışta yönlendirir). Ekran kapanınca durur.
- Kareler `app/src/main/assets/sprites.txt` dosyasında (16 sütun, metin olarak); `tools/sprite_preview.py` ile önizlenir.

---

# Cincik Tıkla (`clicker/`)

3 hedefli otomatik tıklayıcı: hedefler sürükle-bırak ile yerleştirilir; ▶ ile 1 → 2 → 3 sırasıyla saniyede bir
tıklar (tam tur 3 sn), ⏸ ile durana kadar sonsuz döngü. Tıklamalar erişilebilirlik servisinin hareket gönderme
özelliğiyle yapılır (`ClickService.kt`); çalışırken hedefler dokunmayı alttaki uygulamaya geçirir.
Zamanlama başlangıca göre hesaplanır, gecikme birikmez (`ClickPlan.kt`, testli).

---

## İmza

İndirme linklerindeki APK'lar `CN=Cincik Games` anahtarıyla imzalanır
(sertifika SHA-256: `12:2D:95:8F:19:D6:F1:B6:B2:8E:6A:09:C2:78:F5:F4:01:D2:F2:10:7B:09:21:00:97:9C:0A:00:97:4E:9D:69`).
Anahtar dosyası depoda tutulmaz. CI, GitHub Actions gizli değişkenlerinden (`CINCIK_RELEASE_KEYSTORE_B64`,
`CINCIK_RELEASE_PASSWORD`) imzalı sürüm derler; bunlar yoksa yeni sürüm yayınlamaz.
Yerel geliştirme derlemeleri (`assembleDebug`) test anahtarıyla imzalanmaya devam eder.
