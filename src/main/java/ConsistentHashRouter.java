import java.security.MessageDigest;
import java.util.SortedMap;
import java.util.TreeMap;
import java.nio.charset.StandardCharsets;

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
  // Not: Senaryoda "getRouter" metodu isteniyor, ancak "routeNode" daha açıklayıcı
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

  // Alternatif metod adı: getRouter (senaryoda istenen isim)
  public Node getRouter(String objectKey) {
    return routeNode(objectKey);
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

  // Halka durumunu görmek için yardımcı metod
  public int getRingSize() {
    return ring.size();
  }
}