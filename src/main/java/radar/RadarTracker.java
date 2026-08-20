package radar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tracking state and rules of the radar, independent of any console interaction. */
public class RadarTracker {
    public static final double RADAR_RANGE_KM = 150;

    private final List<RadarObject> objects = new ArrayList<>();
    private final double rangeKm;
    private int nextId = 1;

    public RadarTracker() {
        this(RADAR_RANGE_KM);
    }

    public RadarTracker(double rangeKm) {
        this.rangeKm = rangeKm;
    }

    public double getRangeKm() {
        return rangeKm;
    }

    public List<RadarObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public boolean isEmpty() {
        return objects.isEmpty();
    }

    public boolean inRange(double distance) {
        return distance <= rangeKm;
    }

    /** Tracks a new object, or returns null when it is outside radar range. */
    public RadarObject add(String name, String type, double distance, double speed) {
        if (!inRange(distance)) return null;
        RadarObject object = new RadarObject(nextId++, name, distance, speed, type);
        objects.add(object);
        return object;
    }

    public boolean remove(int id) {
        return objects.removeIf(o -> o.getId() == id);
    }

    public List<RadarObject> severeThreats() {
        List<RadarObject> threats = new ArrayList<>();
        for (RadarObject o : objects) {
            if (o.isSevereThreat()) threats.add(o);
        }
        return threats;
    }

    public void simulate(double elapsedHours) {
        for (RadarObject o : objects) o.advance(elapsedHours);
    }
}
