import java.util.*;

/**
 * İkinci Aşama Ödevi:
 * virtualNodeCount değerini 1 (sanalsız) ve 100 (sanallı) yaparak
 * 100.000 adet rastgele anahtar ile dağılımın standart sapmasını hesaplama
 */
public class DistributionAnalysis {

    public static void main(String[] args) {
        System.out.println("=== Consistent Hashing Dağılım Analizi ===\n");

        // Test parametreleri
        int keyCount = 100_000;
        int serverCount = 5;

        // Test 1: Sanal düğüm olmadan (virtualNodeCount = 1)
        System.out.println("📊 TEST 1: Sanal Düğüm OLMADAN (virtualNodeCount = 1)");
        runAnalysis(1, serverCount, keyCount);

        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 2: Sanal düğümlerle (virtualNodeCount = 100)
        System.out.println("📊 TEST 2: Sanal Düğümlerle (virtualNodeCount = 100)");
        runAnalysis(100, serverCount, keyCount);
    }

    private static void runAnalysis(int virtualNodeCount, int serverCount, int keyCount) {
        // Router oluştur
        ConsistentHashRouter router = new ConsistentHashRouter(virtualNodeCount);

        // Sunucuları ekle
        List<Node> servers = new ArrayList<>();
        for (int i = 0; i < serverCount; i++) {
            Node server = new Node("Server-" + (i + 1));
            servers.add(server);
            router.addNode(server);
        }

        // Her sunucu için isabet sayacı
        Map<Node, Integer> distribution = new HashMap<>();
        for (Node server : servers) {
            distribution.put(server, 0);
        }

        // 100.000 rastgele anahtar oluştur ve dağılımı test et
        System.out.println("\n🔄 " + keyCount + " adet rastgele anahtar test ediliyor...");
        for (int i = 0; i < keyCount; i++) {
            String key = "Key_" + UUID.randomUUID();
            Node targetServer = router.routeNode(key);
            distribution.put(targetServer, distribution.get(targetServer) + 1);
        }

        // Sonuçları yazdır
        System.out.println("\n📈 Dağılım Sonuçları:");
        System.out.println("-".repeat(50));

        List<Integer> counts = new ArrayList<>();
        for (Node server : servers) {
            int count = distribution.get(server);
            counts.add(count);
            double percentage = (count * 100.0) / keyCount;
            System.out.printf("%s: %,6d anahtar (%.2f%%)\n", server, count, percentage);
        }

        // İstatistiksel analiz
        System.out.println("\n📊 İstatistiksel Analiz:");
        System.out.println("-".repeat(50));

        double mean = calculateMean(counts);
        double stdDev = calculateStandardDeviation(counts, mean);
        double variance = stdDev * stdDev;
        int min = Collections.min(counts);
        int max = Collections.max(counts);

        System.out.printf("Ortalama (Mean):         %,.2f\n", mean);
        System.out.printf("Standart Sapma (StdDev): %,.2f\n", stdDev);
        System.out.printf("Varyans (Variance):      %,.2f\n", variance);
        System.out.printf("Minimum:                 %,d\n", min);
        System.out.printf("Maksimum:                %,d\n", max);
        System.out.printf("Fark (Max-Min):          %,d\n", max - min);

        // Yük dengeleme kalitesi
        double balance = (stdDev / mean) * 100;
        System.out.printf("\n✅ Yük Dengeleme Kalitesi: %.2f%%\n", balance);
        System.out.println("   (Düşük değer = Daha iyi dengeleme)");
    }

    /**
     * Ortalama hesapla
     */
    private static double calculateMean(List<Integer> values) {
        double sum = 0;
        for (int value : values) {
            sum += value;
        }
        return sum / values.size();
    }

    /**
     * Standart sapma hesapla
     */
    private static double calculateStandardDeviation(List<Integer> values, double mean) {
        double sumSquaredDiff = 0;
        for (int value : values) {
            double diff = value - mean;
            sumSquaredDiff += diff * diff;
        }
        double variance = sumSquaredDiff / values.size();
        return Math.sqrt(variance);
    }
}