import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/** Raised when the input stream ends, so the caller can shut the radar down instead of looping forever. */
class InputClosedException extends Exception {
    private static final long serialVersionUID = 1L;

    InputClosedException(String message) {
        super(message);
    }
}

class RadarObject {
    static final Set<String> VALID_TYPES = Set.of("Aircraft", "Missile", "Drone", "Ship");

    final int id;
    final String name;
    double distance; // km from radar center
    double speed;    // km/h, positive = approaching
    final String type;

    RadarObject(int id, String name, double distance, double speed, String type) {
        if (id <= 0) {
            throw new IllegalArgumentException("Object id must be positive, got " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Object name must not be blank");
        }
        if (!VALID_TYPES.contains(type)) {
            throw new IllegalArgumentException("Unknown object type '" + type + "', expected one of " + VALID_TYPES);
        }
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException("Distance must be a finite value >= 0, got " + distance);
        }
        if (!Double.isFinite(speed)) {
            throw new IllegalArgumentException("Speed must be a finite value, got " + speed);
        }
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
        try {
            runRadarLoop();
        } catch (InputClosedException e) {
            System.err.println("Radar input stream closed unexpectedly: " + e.getMessage());
            System.exit(1);
        }
    }

    static void runRadarLoop() throws InputClosedException {
        int choice = -1;
        do {
            printMenu();
            try {
                choice = readInt("Enter choice: ");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid choice: " + e.getMessage());
                continue;
            }
            try {
                switch (choice) {
                    case 1 -> addObject();
                    case 2 -> scanRadar();
                    case 3 -> showCriticalThreats();
                    case 4 -> simulateApproach();
                    case 5 -> removeObject();
                    case 0 -> System.out.println("Radar shutting down... Jai Hind!");
                    default -> System.out.println("Invalid choice: " + choice + " is not a menu option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Command failed: " + e.getMessage());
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
    }

    static String readLine(String prompt) throws InputClosedException {
        System.out.print(prompt);
        try {
            return sc.nextLine();
        } catch (NoSuchElementException e) {
            throw new InputClosedException("no more input available while reading \"" + prompt.trim() + "\"");
        }
    }

    static String readNonBlank(String prompt) throws InputClosedException {
        String value = readLine(prompt).trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("a value is required for \"" + prompt.trim() + "\"");
        }
        return value;
    }

    static int readInt(String prompt) throws InputClosedException {
        String raw = readNonBlank(prompt);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a whole number", e);
        }
    }

    static double readDouble(String prompt) throws InputClosedException {
        String raw = readNonBlank(prompt);
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a number", e);
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("'" + raw + "' is not a finite number");
        }
        return value;
    }

    static String readType(String prompt) throws InputClosedException {
        String raw = readNonBlank(prompt);
        return RadarObject.VALID_TYPES.stream()
                .filter(t -> t.equalsIgnoreCase(raw))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown type '" + raw + "', expected one of "
                        + RadarObject.VALID_TYPES.stream().sorted().collect(Collectors.joining("/"))));
    }

    static void addObject() throws InputClosedException {
        String name = readNonBlank("Enter Object Name: ");
        String type = readType("Enter Type ("
                + RadarObject.VALID_TYPES.stream().sorted().collect(Collectors.joining("/")) + "): ");
        double distance = readDouble("Enter Distance from radar (km): ");
        double speed = readDouble("Enter Speed (km/h, positive = approaching): ");

        if (distance < 0) {
            throw new IllegalArgumentException("distance must be >= 0, got " + distance);
        }
        if (distance > RADAR_RANGE_KM) {
            System.out.println("Object is outside radar range (" + RADAR_RANGE_KM + " km). Not tracked.");
            return;
        }
        objects.add(new RadarObject(nextId++, name, distance, speed, type));
        System.out.println("Object added to tracking with ID " + (nextId - 1) + ".");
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

    static void simulateApproach() throws InputClosedException {
        double hours = readDouble("Enter time elapsed (hours, e.g. 0.1): ");
        if (hours < 0) {
            throw new IllegalArgumentException("time elapsed must be >= 0, got " + hours);
        }
        if (objects.isEmpty()) {
            System.out.println("No objects to simulate.");
            return;
        }
        for (RadarObject o : objects) {
            o.distance -= o.speed * hours;
            if (o.distance < 0) {
                System.out.printf(Locale.ROOT, "ID %d (%s) reached the radar center; distance clamped to 0 km.%n",
                        o.id, o.name);
                o.distance = 0;
            }
        }
        System.out.println("Simulation updated. Objects may have moved closer.");
        scanRadar();
    }

    static void removeObject() throws InputClosedException {
        int id = readInt("Enter Object ID to remove: ");
        if (!objects.removeIf(o -> o.id == id)) {
            throw new IllegalArgumentException("no tracked object with ID " + id
                    + " (tracked IDs: " + trackedIds() + ")");
        }
        System.out.println("Object " + id + " removed from tracking.");
    }

    static String trackedIds() {
        if (objects.isEmpty()) {
            return "none";
        }
        return objects.stream().map(o -> String.valueOf(o.id)).collect(Collectors.joining(", "));
    }
}
