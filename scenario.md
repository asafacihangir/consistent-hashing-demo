# 🎬 Senaryo: "StreamVortex" Video Platformu

**Sen:** "StreamVortex" isimli, milyonlarca kullanıcısı olan yeni nesil bir video akış platformunda **Backend Mühendisi**'sin.

## 📊 Durum
Platformun videoları önbelleğe (cache) aldığı **5 adet** yüksek kapasiteli sunucusu (**Cache Node**) var. Şu anda gelen istekleri `hash(video_id) % 5` yöntemiyle sunuculara dağıtıyorsunuz.

## ⚠️ Problem

1. Trafik arttığında sisteme **6. bir sunucu** eklediğinizde, mevcut önbellekteki verilerin neredeyse **%100'ünün** yeri değişiyor (**re-hashing**). Bu da veritabanına ani bir yük binmesine (**cache stampede**) ve sistemin kilitlenmesine yol açıyor.

2. Bazı sunucular diğerlerinden **daha güçlü**, ancak hepsi **eşit yük** alıyor.

## 🎯 Görev (Mini Ödev)
Java kullanarak, sunucu eklenip çıkarıldığında sadece **minimum düzeyde veri taşıması** gerektiren ve yükü **sanal düğümler (Virtual Nodes)** ile dengeleyen bir **Consistent Hashing (Tutarlı Hashleme)** mekanizması geliştir.

## 🛠️ Uygulamalı Görev Adımları

1. **Hash Fonksiyonu:** MD5 veya benzeri bir hash algoritması kullanarak hem sunucuları (IP veya isim) hem de verileri (key) aynı sayısal uzayda (ring) eşle.

2. **Sanal Düğümler (Virtual Nodes):** Her fiziksel sunucuyu halka (ring) üzerinde birden fazla noktada temsil et (Örn: Server1 için `Server1-0`, `Server1-1`, `Server1-2`...). Bu, yükün daha homojen dağılmasını sağlar.

3. **Halka Yapısı:** Java'daki `TreeMap` (`SortedMap`) yapısını kullanarak bu dairesel yapıyı simüle et.

4. **Yönlendirme (Routing):** Gelen bir istek için halkanın üzerinde saat yönünde (clockwise) ilk sunucuyu bulan `getRouter` metodunu yaz.

## 💡 Çözüm Referans Kodu (Java)
Aşağıdaki kod, bu senaryoyu çözmek için kullanabileceğiniz referans uygulamadır:

```java

import java.security.MessageDigest;
import java.util.SortedMap;
import java.util.TreeMap;
import java.nio.charset.StandardCharsets;

// Sunucu düğümlerini temsil eden basit sınıf
class Node {
private String ipAddress;

    public Node(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    @Override
    public String toString() {
        return ipAddress;
    }
}

public class ConsistentHashRouter {
// Halkayı temsil eden SortedMap (Hash Değeri -> Sunucu)
private final SortedMap<Integer, Node> ring = new TreeMap<>();
// Her sunucu için kaç tane sanal düğüm oluşturulacağı (Yük dengeleme için)
private final int virtualNodeCount;

    public ConsistentHashRouter(int virtualNodeCount) {
        this.virtualNodeCount = virtualNodeCount;
    }

    // 1. Adım: Sunucu Ekleme (Sanal Düğümlerle Birlikte)
    public void addNode(Node node) {
        for (int i = 0; i < virtualNodeCount; i++) {
            // Sanal düğüm anahtarı: "192.168.1.1#0", "192.168.1.1#1" vb.
            String virtualNodeKey = node.toString() + "#" + i;
            int hash = computeHash(virtualNodeKey);
            ring.put(hash, node);
        }
        System.out.println("Sisteme eklendi: " + node + " (" + virtualNodeCount + " sanal düğüm)");
    }

    // 2. Adım: Sunucu Çıkarma
    public void removeNode(Node node) {
        for (int i = 0; i < virtualNodeCount; i++) {
            String virtualNodeKey = node.toString() + "#" + i;
            int hash = computeHash(virtualNodeKey);
            ring.remove(hash);
        }
        System.out.println("Sistemden çıkarıldı: " + node);
    }

    // 3. Adım: İlgili Anahtar İçin Sunucuyu Bulma (Saat Yönü Mantığı)
    public Node routeNode(String objectKey) {
        if (ring.isEmpty()) {
            return null;
        }

        int hash = computeHash(objectKey);

        // Halka üzerinde bu hash'ten büyük veya eşit olan kısımları al (TailMap)
        if (!ring.containsKey(hash)) {
            SortedMap<Integer, Node> tailMap = ring.tailMap(hash);
            
            // Eğer kuyruk boşsa (halkanın sonuna geldik), başa dön (Circle yapısı)
            hash = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        }

        return ring.get(hash);
    }

    // Yardımcı Metot: MD5 Hash Fonksiyonu
    private int computeHash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));
            // Basitleştirilmiş int dönüşümü (Gerçek sistemlerde 64-bit/128-bit kullanılır)
            return ((digest[0] & 0xFF) << 24) | 
                   ((digest[1] & 0xFF) << 16) | 
                   ((digest[2] & 0xFF) << 8) | 
                   (digest[3] & 0xFF);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // TEST SENARYOSU
    public static void main(String[] args) {
        // Her fiziksel sunucu için 5 sanal düğüm (replicas)
        ConsistentHashRouter router = new ConsistentHashRouter(5);

        // Sunucuları ekle
        Node server1 = new Node("192.168.1.10 (Cache-A)");
        Node server2 = new Node("192.168.1.20 (Cache-B)");
        Node server3 = new Node("192.168.1.30 (Cache-C)");

        router.addNode(server1);
        router.addNode(server2);
        router.addNode(server3);

        // Veri simülasyonu
        String[] videoKeys = {"Video_avatar_hd", "Video_matrix_4k", "Video_inception_1080p", "Video_interstellar_hd"};

        System.out.println("\n--- İlk Dağıtım ---");
        for (String key : videoKeys) {
            System.out.println("Video: " + key + " => Sunucu: " + router.routeNode(key));
        }

        // SENARYO: Cache-B Çöküyor (Sistemden çıkıyor)
        System.out.println("\n--- Cache-B ÇÖKTÜ! ---");
        router.removeNode(server2);

        System.out.println("\n--- Çökme Sonrası Dağıtım (Sadece Cache-B verileri taşınmalı) ---");
        for (String key : videoKeys) {
            System.out.println("Video: " + key + " => Sunucu: " + router.routeNode(key));
        }
    }
}
```

## 🔍 Kodun Önemli Noktaları

### 1. TreeMap Kullanımı
Java'da **TreeMap** anahtarları sıralı tutar. Bu özellik, consistent hashing'in **"halka" mantığını** simüle etmek için kritiktir.

### 2. tailMap(hash)
Bu metod, aradığımız hash değerinden büyük olan (yani saat yönünde ilerlediğimizde karşılaşacağımız) tüm düğümleri getirir.

### 3. Sanal Düğümler (Virtual Nodes)
Koddaki `virtualNodeCount`, bir sunucunun halkada kaç kez görüneceğini belirler. Bu sayıyı artırmak (örn: **100** veya **200** yapmak), verilerin sunuculara çok daha eşit dağılmasını sağlar ve **"hotspot"** (aşırı yüklenen sunucu) riskini azaltır.

---

## 📈 İkinci Aşama Ödevi
`virtualNodeCount` değerini **1** (sanalsız) ve **100** (sanallı) yaparak **100.000 adet** rastgele anahtar (key) ile dağılımın **standart sapmasını (standard deviation)** hesaplayıp kıyaslayabilirsiniz.