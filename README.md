# military-radar-threat-simulato
based on defence system

```java
import java.util.*;
import java.util.function.Predicate;

enum ThreatLevel {
    CRITICAL, HIGH, MODERATE, LOW;

    boolean isUrgent() {
        return this == CRITICAL || this == HIGH;
    }
}

class ConsoleInput {
    private final Scanner sc;

    ConsoleInput(Scanner sc) {
        this.sc = sc;
    }

    String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    int readInt(String prompt) {
        return Integer.parseInt(readString(prompt));
    }

    double readDouble(String prompt) {
        return Double.parseDouble(readString(prompt));
    }
}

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

    ThreatLevel threatLevel() {
        if (distance < 20 && speed > 500) return ThreatLevel.CRITICAL;
        if (distance < 50 && speed > 200) return ThreatLevel.HIGH;
        if (distance < 100) return ThreatLevel.MODERATE;
        return ThreatLevel.LOW;
    }

    void display() {
        System.out.printf("ID: %d | %-10s | Type: %-8s | Distance: %6.1f km | Speed: %6.1f km/h | Threat: %s%n",
                id, name, type, distance, speed, threatLevel());
    }
}

class RadarReport {
    static void print(String header, List<RadarObject> objects, Predicate<RadarObject> filter, String emptyMessage) {
        List<RadarObject> matches = new ArrayList<>();
        for (RadarObject o : objects) {
            if (filter.test(o)) matches.add(o);
        }
        if (matches.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        System.out.println(header);
        for (RadarObject o : matches) o.display();
    }
}

public class RadarThreatSimulator {
    static List<RadarObject> objects = new ArrayList<>();
    static ConsoleInput input = new ConsoleInput(new Scanner(System.in));
    static int nextId = 1;
    static final double RADAR_RANGE_KM = 150;

    static final String[] MENU_OPTIONS = {
            "1. Add Detected Object",
            "2. Full Radar Scan (Display All)",
            "3. Show Critical/High Threats Only",
            "4. Simulate Time Step (objects move closer/farther)",
            "5. Remove Object (destroyed/out of range)",
            "0. Exit"
    };

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = input.readInt("Enter choice: ");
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
        for (String option : MENU_OPTIONS) System.out.println(option);
    }

    static void addObject() {
        String name = input.readString("Enter Object Name: ");
        String type = input.readString("Enter Type (Aircraft/Missile/Drone/Ship): ");
        double distance = input.readDouble("Enter Distance from radar (km): ");
        double speed = input.readDouble("Enter Speed (km/h, positive = approaching): ");

        if (distance > RADAR_RANGE_KM) {
            System.out.println("Object is outside radar range. Not tracked.");
            return;
        }
        objects.add(new RadarObject(nextId++, name, distance, speed, type));
        System.out.println("Object added to tracking.");
    }

    static void scanRadar() {
        RadarReport.print("--- FULL RADAR SCAN ---", objects, o -> true,
                "No objects currently detected.");
    }

    static void showCriticalThreats() {
        RadarReport.print("--- CRITICAL / HIGH THREATS ---", objects, o -> o.threatLevel().isUrgent(),
                "No critical or high threats detected.");
    }

    static void simulateApproach() {
        double time = input.readDouble("Enter time elapsed (hours, e.g. 0.1): ");
        for (RadarObject o : objects) {
            o.distance -= (o.speed * time) / 60.0; // approaching reduces distance
            if (o.distance < 0) o.distance = 0;
        }
        System.out.println("Simulation updated. Objects may have moved closer.");
        scanRadar();
    }

    static void removeObject() {
        int id = input.readInt("Enter Object ID to remove: ");
        objects.removeIf(o -> o.id == id);
        System.out.println("Object removed from tracking (if existed).");
    }
}
```
