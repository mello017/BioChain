#  BioChain — Biyomedikal Soğuk Zincir ve Organ / Aşı Nakil Telemetri Paneli

**BioChain**, organ nakil üniteleri ve ultra soğuk mRNA/kök hücre aşılarının kritik transfer süreçlerini anlık olarak izlemek için geliştirilmiş bir **Java Swing** masaüstü simülasyon ve erken uyarı uygulamasıdır.

---

## Projenin Amacı

Klasik kargo ve stok takip sistemleri yalnızca ürün adı ve adet bilgisini saklarken, biyolojik materyallerde zaman ve çevre koşullarına bağlı olarak hızla tükenen **canlılık süresini** hesaplayamaz. **BioChain**; her kapsül türünü kendi fiziksel sıcaklık eşikleri ve bozulma hızlarıyla simüle ederek operatöre zamanında karar alma desteği sunar.

---

##  Temel Özellikler

* **3 Bölgeli Kontrol Paneli (Ice Blue & Medical Teal Tema):**
  * **Sol Komuta Merkezi:** Toplam, Normal, Acil Rota ve Karantina canlı sayaç kartları ile hızlı kontrol butonları.
  * **Orta Telemetri Tablosu:** Renk değiştiren `JProgressBar` canlılık çubukları, durum rozetleri, dinamik **Acil Rota** alarm bandı, kapsül türü filtreleme ve anlık arama.
  * **Sağ Canlı Kapsül Monitörü:** Seçili satırın sıcaklık, kalan süre, sensör ve durum bilgilerini dinamik renk tepkisiyle sergileyen detay kartı.
* **Türe Özgü Fiziksel Kurallar:**
  * **Organ Nakil Ünitesi (`+2.0 °C` – `+6.0 °C`, 240 dk):** Araç sarsıntı seviyesi `6` ve üzerine çıktığında bozulma hızı 2 katına çıkar.
  * **Ultra Soğuk Aşı Kapsülü (`-80.0 °C` – `-60.0 °C`, 720 dk):** Her kapak açılışında iç sıcaklık `+4.5 °C` yükselir ve kalan etkinlik süresi 15 dk ekstra kısalır.
* **Zaman Simülasyonu ve Anomali Testleri:**
  * `+30 Dk Simüle Et` butonuyla aktif tüm kapsüller kendi bozulma kurallarına göre eşzamanlı ilerletilir.
  * `Sarsıntı / Kapak Testi` ile seçili kapsül üzerinde saha anomalileri canlı olarak test edilir.
* **Otonom Karar Mekanizması:**
  * **NORMAL (Yeşil):** Güvenli sıcaklık ve `%25` üzeri canlılık.
  * **ACİL ROTA (Turuncu):** Canlılık `%25` ve altına düştüğünde otomatik alarm şeridi.
  * **KARANTİNA (Kırmızı):** Sıcaklık sınırı ihlali, kapak limiti aşımı veya sürenin sıfırlanması durumunda kilitli durum.
* **Veri Güvenliği ve Hata Koruması:**
  * Türe göre ilgisiz form alanlarını otomatik kilitleme (`setEnabled`).
  * Tekrarlanan kapsül kodu engeli ve mutlak sıfır (`-273.15 °C`) / sınır değer kontrolleri.
  * `try-catch` (`NumberFormatException` ve `IllegalArgumentException`) ile kullanıcı dostu uyarı pencereleri.
  * Doğrudan tablo hücresi düzenlemesini engelleyen korumalı yapı (`isCellEditable = false`).

---

##  Kullanılan OOP Kavramları

* **Soyut Sınıf ve Kalıtım (`abstract` / `extends`):** `TasiyiciKapsul` ana sınıfından türeyen `OrganKapsulu` ve `UltraSogukAsiKapsulu` alt sınıfları.
* **Çok Biçimlilik (Polymorphism):** Tek bir kapsül listesi üzerinde farklı kapsül türlerinin zaman ilerletme ve anomali metotlarına kendi kurallarıyla tepki vermesi.
* **Kapsülleme ve Doğrulama:** Kritik veri alanlarının korunması ve geçersiz değerlerin `IllegalArgumentException` ile engellenmesi.
* **Özel Swing Bileşenleri:** `JPanel` ve `JButton` sınıflarından türetilen `YuvarlakPanel` ve `ModernButon` sınıflarında `paintComponent` metodunun `@Override` edilmesi.

---

## 📂 Proje Klasör Yapısı

```text
BioChain/
├── src/
│   ├── Main.java                      # Uygulama başlangıç noktası
│   ├── model/                         # TasiyiciKapsul, OrganKapsulu, UltraSogukAsiKapsulu, Durum
│   ├── servis/                        # TelemetriYoneticisi (iş mantığı ve simülasyon)
│   ├── bilesenler/                    # Tema, YuvarlakPanel, ModernButon
│   └── arayuz/                        # AnaPencere, KapsulEkleDiyalog
├── BioChain.iml
└── .gitignore
```

---

##  Kurulum ve Çalıştırma

1. Depoyu bilgisayarınıza indirin veya klonlayın:
   ```bash
   git clone https://github.com/mello017/BioChain.git
   ```
2. Projeyi **IntelliJ IDEA** (veya başka bir Java IDE) ile açın.
3. `src/Main.java` dosyasını çalıştırın. 

---

##  Ekran Görüntüleri


### Ana Kontrol Paneli (Normal Seyir)
![Ana Kontrol Paneli](screenshots/01-ana-ekran.png)

### Yeni Kapsül Kaydı ve Form Kontrolü
![Yeni Kapsül Formu](screenshots/02-yeni-kapsul.png)

### Acil Rota Alarmı (%25 Altı)
![Acil Rota Alarmı](screenshots/03-acil-rota.png)

### Karantina Durumu (Kritik İhlal)
![Karantina Durumu](screenshots/04-karantina.png)
---

##  Proje Ekibi

| Ad Soyad | Öğrenci Numarası | Sorumluluk Alanı |
| :--- | :--- | :--- |
| **Berat Emir** | 202507012027 | Sistem Mimarisi & Kapsül Modelleri |
| **Hasan Oğuz Uysal** | 202507012032 | Simülasyon & Karar Algoritmaları |
| **Bulut Deniz Avcı** | 202507012057 | Kullanıcı Arayüzü, Özel Bileşenler & Test Süreçleri |
