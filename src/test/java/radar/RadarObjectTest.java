package radar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RadarObjectTest {

    private static RadarObject object(double distance, double speed) {
        return new RadarObject(1, "Vulture", distance, speed, "Missile");
    }

    @Test
    void exposesConstructorValues() {
        RadarObject o = new RadarObject(7, "Garuda", 42.5, 310, "Aircraft");
        assertEquals(7, o.getId());
        assertEquals("Garuda", o.getName());
        assertEquals(42.5, o.getDistance());
        assertEquals(310, o.getSpeed());
        assertEquals("Aircraft", o.getType());
    }

    @ParameterizedTest
    @CsvSource({
            "10, 600, CRITICAL",
            "19.9, 500.1, CRITICAL",
            "10, 500, HIGH",       // speed not above 500 -> falls through to HIGH
            "20, 600, HIGH",       // distance not below 20 -> falls through to HIGH
            "49.9, 200.1, HIGH",
            "10, 200, MODERATE",   // speed not above 200 -> MODERATE
            "50, 600, MODERATE",   // 50 km is the excluded HIGH boundary
            "99.9, 0, MODERATE",
            "100, 900, LOW",       // beyond 100 km, ignores speed
            "150, -50, LOW"
    })
    void classifiesThreatLevelByDistanceAndSpeed(double distance, double speed, String expected) {
        assertEquals(expected, object(distance, speed).threatLevel());
    }

    @Test
    void severeThreatCoversCriticalAndHighOnly() {
        assertTrue(object(10, 600).isSevereThreat());
        assertTrue(object(30, 400).isSevereThreat());
        assertFalse(object(80, 100).isSevereThreat());
        assertFalse(object(120, 900).isSevereThreat());
    }

    @Test
    void advanceMovesApproachingObjectCloser() {
        RadarObject o = object(100, 600);
        o.advance(1.0);
        assertEquals(90.0, o.getDistance(), 1e-9);
    }

    @Test
    void advanceMovesRecedingObjectFarther() {
        RadarObject o = object(100, -600);
        o.advance(1.0);
        assertEquals(110.0, o.getDistance(), 1e-9);
    }

    @Test
    void advanceClampsAtRadarCenter() {
        RadarObject o = object(5, 6000);
        o.advance(1.0);
        assertEquals(0.0, o.getDistance());
    }

    @Test
    void advanceWithZeroTimeKeepsDistance() {
        RadarObject o = object(75, 300);
        o.advance(0);
        assertEquals(75.0, o.getDistance());
    }

    @Test
    void settersUpdateMutableState() {
        RadarObject o = object(75, 300);
        o.setDistance(10);
        o.setSpeed(900);
        assertEquals(10, o.getDistance());
        assertEquals(900, o.getSpeed());
        assertEquals("CRITICAL", o.threatLevel());
    }

    @Test
    void describeContainsIdentityAndThreatLevel() {
        String line = new RadarObject(3, "Shakti", 15.0, 700.0, "Missile").describe();
        assertTrue(line.contains("ID: 3"), line);
        assertTrue(line.contains("Shakti"), line);
        assertTrue(line.contains("Missile"), line);
        assertTrue(line.contains("15.0 km"), line);
        assertTrue(line.contains("700.0 km/h"), line);
        assertTrue(line.endsWith("Threat: CRITICAL"), line);
    }

    @Test
    void displayPrintsDescribeLine() {
        RadarObject o = new RadarObject(4, "Nag", 30.0, 250.0, "Drone");
        assertEquals(o.describe() + System.lineSeparator(), ConsoleCapture.capture(o::display));
    }
}
