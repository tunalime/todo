# GSD Todo

Spring Boot + Thymeleaf ile yazılmış, katmanlı mimarili görev yönetim uygulaması.

## Teknolojiler
- Java 25
- Spring Boot 3.5.7 (Web, Data JPA, Validation, Thymeleaf)
- H2 (bellek-içi veritabanı)
- JUnit 5 + Mockito

## Mimari (katmanlı)
```
controller  -> HTTP istekleri, form doğrulama, yönlendirme
service     -> iş kuralları (başlık zorunlu, geçmiş tarih engeli, filtre/sıralama)
repository  -> JPA veri erişimi
entity      -> Task, Priority
dto         -> TaskForm (form + doğrulama)
```

## Özellikler
- Görev ekleme, listeleme, güncelleme, silme
- Tamamlandı / tamamlanmadı arasında geçiş
- Başlık zorunlu, açıklama/son tarih/kategori opsiyonel
- Öncelik: Düşük / Orta / Yüksek
- Filtreleme: Tümü / Aktif / Tamamlanan
- Arama (başlık + açıklama) ve sıralama (en yeni / son tarih / öncelik)
- Geçmiş tarihli ve tamamlanmamış görevler "Gecikmiş" olarak farklı gösterilir
- Geçmiş tarih ile görev eklemek engellenir
- Anlamlı hata ve durum mesajları (başarı / hata bildirimleri)

## Çalıştırma
```bash
mvn spring-boot:run
```
Uygulama: http://localhost:8080

## Test
```bash
mvn test
```

## Sonraki adım
Görev açılışlarını loglayan mini mikroservis. Bunun için `TaskCreationNotifier`
arayüzü hazır bir bağlantı noktasıdır; şu an `LoggingTaskCreationNotifier` uygulama
loguna yazar, ileride HTTP tabanlı bir implementasyonla değiştirilebilir.
