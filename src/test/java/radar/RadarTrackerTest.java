package radar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RadarTrackerTest {

    private RadarTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new RadarTracker();
    }

    @Test
    void startsEmptyWithDefaultRange() {
        assertTrue(tracker.isEmpty());
        assertEquals(RadarTracker.RADAR_RANGE_KM, tracker.getRangeKm());
        assertTrue(tracker.getObjects().isEmpty());
    }

    @Test
    void honoursCustomRange() {
        RadarTracker shortRange = new RadarTracker(40);
        assertEquals(40, shortRange.getRangeKm());
        assertTrue(shortRange.inRange(40));
        assertFalse(shortRange.inRange(40.1));
        assertNull(shortRange.add("Ghost", "Drone", 50, 100));
    }

    @Test
    void addAssignsIncrementingIdsAndStoresFields() {
        RadarObject first = tracker.add("Garuda", "Aircraft", 80, 400);
        RadarObject second = tracker.add("Nag", "Drone", 30, 120);

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals("Garuda", first.getName());
        assertEquals("Aircraft", first.getType());
        assertEquals(80, first.getDistance());
        assertEquals(400, first.getSpeed());
        assertEquals(List.of(first, second), tracker.getObjects());
        assertFalse(tracker.isEmpty());
    }

    @Test
    void addAcceptsObjectExactlyAtRangeLimit() {
        assertNotNull(tracker.add("Edge", "Ship", RadarTracker.RADAR_RANGE_KM, 10));
        assertEquals(1, tracker.getObjects().size());
    }

    @Test
    void addRejectsObjectBeyondRangeWithoutConsumingId() {
        assertNull(tracker.add("Outsider", "Aircraft", 150.1, 500));
        assertTrue(tracker.isEmpty());
        assertEquals(1, tracker.add("Insider", "Aircraft", 100, 500).getId());
    }

    @Test
    void removeDeletesMatchingIdOnly() {
        tracker.add("Garuda", "Aircraft", 80, 400);
        RadarObject nag = tracker.add("Nag", "Drone", 30, 120);

        assertTrue(tracker.remove(1));
        assertEquals(List.of(nag), tracker.getObjects());
    }

    @Test
    void removeReportsFalseForUnknownId() {
        tracker.add("Garuda", "Aircraft", 80, 400);
        assertFalse(tracker.remove(99));
        assertEquals(1, tracker.getObjects().size());
    }

    @Test
    void severeThreatsReturnsCriticalAndHighInTrackingOrder() {
        RadarObject critical = tracker.add("Shakti", "Missile", 10, 900);
        tracker.add("Calm", "Ship", 90, 40);
        RadarObject high = tracker.add("Garuda", "Aircraft", 45, 350);
        tracker.add("FarAway", "Aircraft", 140, 900);

        assertEquals(List.of(critical, high), tracker.severeThreats());
    }

    @Test
    void severeThreatsIsEmptyWhenNothingDangerous() {
        tracker.add("Calm", "Ship", 90, 40);
        assertTrue(tracker.severeThreats().isEmpty());
    }

    @Test
    void simulateAdvancesEveryTrackedObject() {
        RadarObject approaching = tracker.add("Shakti", "Missile", 100, 600);
        RadarObject receding = tracker.add("Ship", "Ship", 100, -600);
        RadarObject overshooting = tracker.add("Impact", "Missile", 5, 6000);

        tracker.simulate(1.0);

        assertEquals(90.0, approaching.getDistance(), 1e-9);
        assertEquals(110.0, receding.getDistance(), 1e-9);
        assertEquals(0.0, overshooting.getDistance());
    }

    @Test
    void simulateOnEmptyTrackerIsNoOp() {
        tracker.simulate(5);
        assertTrue(tracker.isEmpty());
    }

    @Test
    void objectsViewIsUnmodifiable() {
        RadarObject o = tracker.add("Garuda", "Aircraft", 80, 400);
        List<RadarObject> view = tracker.getObjects();
        assertThrows(UnsupportedOperationException.class, () -> view.remove(o));
    }
}
