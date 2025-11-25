public class StreamVortexTest {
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

        // Yeni sunucu ekleme senaryosu
        System.out.println("\n--- Yeni Sunucu Ekleniyor (Cache-D) ---");
        Node server4 = new Node("192.168.1.40 (Cache-D)");
        router.addNode(server4);

        System.out.println("\n--- Yeni Sunucu Sonrası Dağıtım ---");
        for (String key : videoKeys) {
            System.out.println("Video: " + key + " => Sunucu: " + router.routeNode(key));
        }
    }
}