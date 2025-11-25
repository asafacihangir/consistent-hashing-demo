# StreamVortex - Consistent Hashing Uygulaması

Bu proje, **Consistent Hashing (Tutarlı Hashleme)** algoritmasının Java ile uygulamasını içerir. "StreamVortex" video platformu senaryosu üzerinden çalışır.

## 📁 Proje Yapısı

```
src/main/java/
├── Node.java                    # Sunucu düğümü sınıfı
├── ConsistentHashRouter.java   # Ana consistent hashing implementasyonu
├── StreamVortexTest.java        # Senaryo test uygulaması
└── DistributionAnalysis.java    # 100K anahtar dağılım analizi
```

## 🎯 Özellikler

✅ **MD5 Hash Fonksiyonu**: Sunucular ve anahtarlar aynı sayısal uzayda (ring)
✅ **Sanal Düğümler (Virtual Nodes)**: Her fiziksel sunucu, halka üzerinde birden fazla noktada temsil edilir
✅ **TreeMap Yapısı**: Java TreeMap ile dairesel halka yapısı simülasyonu
✅ **Routing (Yönlendirme)**: Saat yönünde (clockwise) ilk sunucuyu bulma
✅ **İstatistiksel Analiz**: 100.000 anahtar ile standart sapma hesaplama

## 🚀 Derleme ve Çalıştırma

### Derleme
```bash
mvn clean compile
```

### Test Senaryosunu Çalıştırma
```bash
java -cp target/classes StreamVortexTest
```

Bu test:
- 5 sanal düğüm ile 3 sunucu ekler (Cache-A, Cache-B, Cache-C)
- 4 video anahtarının dağılımını gösterir
- Cache-B sunucusunun çöktüğünü simüle eder
- Yeni bir sunucu (Cache-D) ekler

### Dağılım Analizi (100K Anahtar)
```bash
java -cp target/classes DistributionAnalysis
```

Bu analiz:
- **Test 1**: virtualNodeCount=1 (sanalsız) ile 100.000 anahtar test eder
- **Test 2**: virtualNodeCount=100 (sanallı) ile 100.000 anahtar test eder
- Standart sapma, varyans ve yük dengeleme kalitesini hesaplar

## 📊 Test Sonuçları

### Sanal Düğüm OLMADAN (virtualNodeCount = 1)
- **Standart Sapma**: ~15,204
- **Yük Dengeleme**: %76.02 (Kötü)
- **En fazla yüklenen sunucu**: %48.45
- **En az yüklenen sunucu**: %5.15

### Sanal Düğümlerle (virtualNodeCount = 100)
- **Standart Sapma**: ~2,696
- **Yük Dengeleme**: %13.48 (İyi)
- **En fazla yüklenen sunucu**: %24.60
- **En az yüklenen sunucu**: %17.18

🎯 **Sonuç**: Sanal düğümler kullanıldığında standart sapma **5.6 kat azalıyor** ve yük dağılımı **çok daha homojen** oluyor!

## 🔑 Önemli Kavramlar

### 1. Consistent Hashing Nedir?
Geleneksel `hash(key) % n` yönteminin aksine, sunucu ekleme/çıkarma durumunda sadece **minimum düzeyde veri taşınmasını** sağlayan bir hash algoritmasıdır.

### 2. Sanal Düğümler (Virtual Nodes)
Bir fiziksel sunucunun halka üzerinde birden fazla noktada temsil edilmesi. Bu sayede:
- Yük dağılımı daha homojen olur
- "Hotspot" (aşırı yüklenen sunucu) riski azalır
- Farklı kapasiteli sunuculara farklı sayıda sanal düğüm atanabilir

### 3. TreeMap ve tailMap
- `TreeMap`: Anahtarları sıralı tutan Java veri yapısı
- `tailMap(hash)`: Verilen hash'ten büyük tüm anahtarları döndürür (saat yönünde ilerleme)

## 📚 Kaynak

Detaylı senaryo ve açıklamalar için: [scenario.md](scenario.md)

## 🛠️ Teknolojiler

- **Java 11**
- **Maven 3.x**
- **MD5 Hash Algoritması**

## 📄 Lisans

Bu proje eğitim amaçlıdır.