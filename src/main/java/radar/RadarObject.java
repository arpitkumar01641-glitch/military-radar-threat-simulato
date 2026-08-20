package radar;

public class RadarObject {
    private final int id;
    private final String name;
    private double distance; // km from radar center
    private double speed;    // km/h, positive = approaching
    private final String type;

    public RadarObject(int id, String name, double distance, double speed, String type) {
        this.id = id;
        this.name = name;
        this.distance = distance;
        this.speed = speed;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public String getType() {
        return type;
    }

    public String threatLevel() {
        if (distance < 20 && speed > 500) return "CRITICAL";
        if (distance < 50 && speed > 200) return "HIGH";
        if (distance < 100) return "MODERATE";
        return "LOW";
    }

    public boolean isSevereThreat() {
        String level = threatLevel();
        return level.equals("CRITICAL") || level.equals("HIGH");
    }

    /** Moves the object by its speed over the elapsed time, clamped at the radar center. */
    public void advance(double elapsedHours) {
        distance -= (speed * elapsedHours) / 60.0;
        if (distance < 0) distance = 0;
    }

    public String describe() {
        return String.format("ID: %d | %-10s | Type: %-8s | Distance: %6.1f km | Speed: %6.1f km/h | Threat: %s",
                id, name, type, distance, speed, threatLevel());
    }

    public void display() {
        System.out.println(describe());
    }
}
