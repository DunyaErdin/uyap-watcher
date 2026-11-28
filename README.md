# UYAP Watcher

UYAP SMS bildirimlerini kaçırmamak için geliştirilmiş küçük ve yerel çalışan bir Android uygulaması.

UYAP Watcher, Android cihazına gelen **4060 / UYAP SMS bildirimlerini** takip eder. Yeni bir UYAP bildirimi algılandığında kendi yüksek öncelikli bildirimini oluşturur ve kullanıcı **“GÖRDÜM”** diyene kadar belirli aralıklarla hatırlatmaya devam eder.

> Bu proje Adalet Bakanlığı veya UYAP tarafından geliştirilmemiştir ve UYAP ile resmî bir bağlantısı yoktur. Yalnızca kişisel bildirim takibi amacıyla geliştirilmiş bağımsız bir araçtır.

## Özellikler

- 4060 / UYAP SMS bildirimlerini otomatik algılama
- Normal SMS'leri görmezden gelme
- Bekleyen UYAP bildirimlerini cihazda yerel olarak saklama
- Yüksek öncelikli Android bildirimi
- **GÖRDÜM** ile bildirimi onaylama
- Görülmeyen bildirimler için otomatik hatırlatma:
  - 30 dakika
  - 2 saat
  - 6 saat
  - Sonrasında görülene kadar her 6 saatte bir
- Uygulama process'i kapansa bile reminder'ların devam etmesi
- Telefon yeniden başlatıldığında bekleyen bildirimlerin geri yüklenmesi
- Test UYAP bildirimi oluşturabilme
- Backend veya internet bağlantısı gerektirmeme

## Nasıl Çalışır?

```text
UYAP / 4060 SMS
      ↓
Google Messages
      ↓
NotificationListenerService
      ↓
UYAP Watcher
      ↓
Yerel kayıt
      ↓
UYAP bildirimi
      ↓
GÖRDÜM?
  ┌───┴────┐
 Evet     Hayır
  ↓         ↓
Kapat    Hatırlat
```

UYAP Watcher doğrudan UYAP sistemine bağlanmaz, UYAP web sitesini scrape etmez ve herhangi bir otomatik giriş işlemi gerçekleştirmez.

Uygulama, cihazdaki SMS uygulamasının oluşturduğu Android bildirimlerini `NotificationListenerService` üzerinden takip eder.

## Gizlilik

UYAP Watcher tamamen cihaz üzerinde çalışır.

- Backend yoktur.
- Firebase kullanılmaz.
- SMS içerikleri herhangi bir sunucuya gönderilmez.
- İnternet bağlantısı gerekmez.
- Hukuki/SMS içerikleri Logcat'e yazılmaz.
- Bekleyen bildirimler yalnızca cihazın yerel depolamasında tutulur.

## Gereksinimler

- Android 8.0+ (`minSdk 26`)
- Bildirim erişimi
- Uygulama bildirim izni
- Google Messages

Mevcut sürüm SMS kaynağı olarak:

```text
com.google.android.apps.messaging
```

paketini kullanmaktadır.

Başka SMS uygulamaları için ilgili package filtresinin değiştirilmesi gerekir.

## Kurulum

Projeyi klonlayın:

```bash
git clone <repository-url>
cd uyap-watcher
```

Gereksinimler:

```text
JDK 17
Android SDK
Android API 37
Android Build Tools 36
ADB
```

Debug APK oluşturmak için:

```bash
./gradlew assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

ADB ile yüklemek için:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Bazı Xiaomi / HyperOS cihazlarında streamed install sorun çıkarırsa:

```bash
adb install --no-streaming -r app/build/outputs/apk/debug/app-debug.apk
```

## İlk Kurulum

Uygulamayı yükledikten sonra:

1. UYAP Watcher'ı açın.
2. **Bildirim erişimini** etkinleştirin.
3. Android bildirim iznini verin.
4. Uygulama içerisindeki **TEST UYAP BİLDİRİMİ** butonuyla sistemi doğrulayın.

Xiaomi / HyperOS cihazlarında güvenilir arka plan çalışması için ayrıca:

```text
Arka planda otomatik başlatma → Açık
Pil kullanımı → Kısıtlama yok
```

önerilir.

## Yeniden Başlatma Desteği

Telefon yeniden başladığında uygulama ekranı otomatik olarak açılmaz.

Bunun yerine:

```text
BOOT_COMPLETED
      ↓
WorkManager
      ↓
Bekleyen UYAP bildirimlerini kontrol et
      ↓
Gerekliyse bildirimi yeniden göster
```

akışı kullanılır.

Bu sayede kullanıcı deneyimini bozan otomatik Activity açılışlarına ihtiyaç duyulmaz.

## Test Modu

Gerçek bir 4060 SMS'i beklemeden uygulamanın davranışını test etmek için ana ekrandaki:

```text
TEST UYAP BİLDİRİMİ
```

butonu kullanılabilir.

Test modunda reminder süreleri kısaltılmıştır:

```text
20 saniye
40 saniye
60 saniye
```

Production'daki gerçek UYAP olaylarında ise normal reminder planı kullanılır.

## Teknik Yapı

Proje bilinçli olarak küçük tutulmuştur.

Kullanılan temel Android bileşenleri:

- Kotlin
- `NotificationListenerService`
- `WorkManager`
- `BroadcastReceiver`
- `SharedPreferences`
- Android `NotificationManager`

Backend, dependency injection framework'ü veya gereksiz mimari katmanlar kullanılmamaktadır.

## Uyarı

Bu uygulama yalnızca yardımcı bir **erken uyarı / hatırlatma aracıdır**.

UYAP SMS hizmeti veya bu uygulamanın ürettiği bildirimler, resmî elektronik/fiziksel tebligatların yerine geçtiği varsayılarak kullanılmamalıdır.

Önemli hukuki süreçlerde resmî UYAP kanalları ve ilgili tebligatlar esas alınmalıdır.

## Lisans

Lisans bilgileri için repository içerisindeki `LICENSE` dosyasına bakınız.
