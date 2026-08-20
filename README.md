# military-radar-threat-simulato
based on defence system
import java.util.*;

class RadarObject {
    int id;
    String name;
    double distance;  // km from radar center
    double speed;     // km/h, positive = approaching
    String type;      // Aircraft, Missile, Drone, Ship

    RadarObject(int id, String name, double distance, double speed, String type) {
        this.id = id;
        this.name = name;
        this.distance = distance;
        this.speed = speed;
        this.type = type;
    }

    String threatLevel() {
        if (distance < 20 && speed > 500) return "CRITICAL";
        if (distance < 50 && speed > 200) return "HIGH";
        if (distance < 100) return "MODERATE";
        return "LOW";
    }

    void display() {
        System.out.printf("ID: %d | %-10s | Type: %-8s | Distance: %6.1f km | Speed: %6.1f km/h | Threat: %s%n",
                id, name, type, distance, speed, threatLevel());
    }
}

public class RadarThreatSimulator {
    static List<RadarObject> objects = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static int nextId = 1;
    static final double RADAR_RANGE_KM = 150;

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1 -> addObject();
                case 2 -> scanRadar();
                case 3 -> showCriticalThreats();
                case 4 -> simulateApproach();
                case 5 -> removeObject();
                case 0 -> System.out.println("Radar shutting down... Jai Hind!");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    static void printMenu() {
        System.out.println("\n===== MILITARY RADAR & THREAT DETECTION SYSTEM =====");
        System.out.println("Radar Range: " + RADAR_RANGE_KM + " km");
        System.out.println("1. Add Detected Object");
        System.out.println("2. Full Radar Scan (Display All)");
        System.out.println("3. Show Critical/High Threats Only");
        System.out.println("4. Simulate Time Step (objects move closer/farther)");
        System.out.println("5. Remove Object (destroyed/out of range)");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    static void addObject() {
        System.out.print("Enter Object Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Type (Aircraft/Missile/Drone/Ship): ");
        String type = sc.nextLine();
        System.out.print("Enter Distance from radar (km): ");
        double distance = Double.parseDouble(sc.nextLine());
        System.out.print("Enter Speed (km/h, positive = approaching): ");
        double speed = Double.parseDouble(sc.nextLine());

        if (distance > RADAR_RANGE_KM) {
            System.out.println("Object is outside radar range. Not tracked.");
            return;
        }
        objects.add(new RadarObject(nextId++, name, distance, speed, type));
        System.out.println("Object added to tracking.");
    }

    static void scanRadar() {
        if (objects.isEmpty()) {
            System.out.println("No objects currently detected.");
            return;
        }
        System.out.println("--- FULL RADAR SCAN ---");
        for (RadarObject o : objects) o.display();
    }

    static void showCriticalThreats() {
        boolean any = false;
        System.out.println("--- CRITICAL / HIGH THREATS ---");
        for (RadarObject o : objects) {
            String t = o.threatLevel();
            if (t.equals("CRITICAL") || t.equals("HIGH")) {
                o.display();
                any = true;
            }
        }
        if (!any) System.out.println("No critical or high threats detected.");
    }

    static void simulateApproach() {
        System.out.print("Enter time elapsed (hours, e.g. 0.1): ");
        double time = Double.parseDouble(sc.nextLine());
        for (RadarObject o : objects) {
            o.distance -= (o.speed * time) / 60.0; // approaching reduces distance
            if (o.distance < 0) o.distance = 0;
        }
        System.out.println("Simulation updated. Objects may have moved closer.");
        scanRadar();
    }

    static void removeObject() {
        System.out.print("Enter Object ID to remove: ");
        int id = Integer.parseInt(sc.nextLine());
        objects.removeIf(o -> o.id == id);
        System.out.println("Object removed from tracking (if existed).");
    }
}
