package radar;

import java.util.List;
import java.util.Scanner;

public class RadarThreatSimulator {
    static RadarTracker tracker = new RadarTracker();
    static Scanner sc = new Scanner(System.in);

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
        System.out.println("Radar Range: " + tracker.getRangeKm() + " km");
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

        if (tracker.add(name, type, distance, speed) == null) {
            System.out.println("Object is outside radar range. Not tracked.");
            return;
        }
        System.out.println("Object added to tracking.");
    }

    static void scanRadar() {
        if (tracker.isEmpty()) {
            System.out.println("No objects currently detected.");
            return;
        }
        System.out.println("--- FULL RADAR SCAN ---");
        for (RadarObject o : tracker.getObjects()) o.display();
    }

    static void showCriticalThreats() {
        System.out.println("--- CRITICAL / HIGH THREATS ---");
        List<RadarObject> threats = tracker.severeThreats();
        for (RadarObject o : threats) o.display();
        if (threats.isEmpty()) System.out.println("No critical or high threats detected.");
    }

    static void simulateApproach() {
        System.out.print("Enter time elapsed (hours, e.g. 0.1): ");
        double time = Double.parseDouble(sc.nextLine());
        tracker.simulate(time);
        System.out.println("Simulation updated. Objects may have moved closer.");
        scanRadar();
    }

    static void removeObject() {
        System.out.print("Enter Object ID to remove: ");
        int id = Integer.parseInt(sc.nextLine());
        tracker.remove(id);
        System.out.println("Object removed from tracking (if existed).");
    }
}
