// Sunucu düğümlerini temsil eden basit sınıf
public class Node {
    private final String ipAddress;

    public Node(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return ipAddress;
    }
}