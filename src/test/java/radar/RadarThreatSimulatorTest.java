package radar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RadarThreatSimulatorTest {

    @BeforeEach
    void resetRadarState() {
        RadarThreatSimulator.tracker = new RadarTracker();
    }

    /** Feeds the menu the given lines and returns everything the simulator printed. */
    private static String runSession(String... lines) {
        RadarThreatSimulator.sc = new Scanner(
                new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        return ConsoleCapture.capture(() -> RadarThreatSimulator.main(new String[0]));
    }

    @Test
    void menuExitPrintsShutdownMessageAndListsAllOptions() {
        String out = runSession("0");
        assertTrue(out.contains("MILITARY RADAR & THREAT DETECTION SYSTEM"), out);
        assertTrue(out.contains("Radar Range: 150.0 km"), out);
        assertTrue(out.contains("1. Add Detected Object"), out);
        assertTrue(out.contains("5. Remove Object"), out);
        assertTrue(out.contains("Radar shutting down... Jai Hind!"), out);
    }

    @Test
    void unknownChoiceIsRejectedAndLoopContinues() {
        String out = runSession("9", "0");
        assertTrue(out.contains("Invalid choice."), out);
        assertTrue(out.contains("Radar shutting down"), out);
    }

    @Test
    void emptyRadarReportsNoDetectionsAndNoThreats() {
        String out = runSession("2", "3", "0");
        assertTrue(out.contains("No objects currently detected."), out);
        assertTrue(out.contains("No critical or high threats detected."), out);
    }

    @Test
    void addTracksObjectInRangeAndShowsItInScan() {
        String out = runSession(
                "1", "Garuda", "Aircraft", "80", "400",
                "2",
                "0");
        assertTrue(out.contains("Object added to tracking."), out);
        assertTrue(out.contains("--- FULL RADAR SCAN ---"), out);
        assertTrue(out.contains("Garuda"), out);
        assertTrue(out.contains("Threat: MODERATE"), out);
    }

    @Test
    void addRejectsObjectOutsideRadarRange() {
        String out = runSession(
                "1", "Outsider", "Aircraft", "200", "400",
                "2",
                "0");
        assertTrue(out.contains("Object is outside radar range. Not tracked."), out);
        assertTrue(out.contains("No objects currently detected."), out);
    }

    @Test
    void criticalThreatFilterHidesLowerThreats() {
        String out = runSession(
                "1", "Shakti", "Missile", "10", "900",
                "1", "Calm", "Ship", "90", "40",
                "3",
                "0");
        assertTrue(out.contains("Shakti"), out);
        assertTrue(out.contains("Threat: CRITICAL"), out);
        assertEquals(-1, out.indexOf("Calm"), out);
    }

    @Test
    void simulateMovesObjectsCloserAndRescansRadar() {
        String out = runSession(
                "1", "Shakti", "Missile", "100", "600",
                "4", "1",
                "0");
        assertTrue(out.contains("Simulation updated."), out);
        assertTrue(out.contains("90.0 km"), out);
    }

    @Test
    void removeStopsTrackingObjectById() {
        String out = runSession(
                "1", "Garuda", "Aircraft", "80", "400",
                "5", "1",
                "2",
                "0");
        assertTrue(out.contains("Object removed from tracking (if existed)."), out);
        assertTrue(out.contains("No objects currently detected."), out);
    }
}
