# military-radar-threat-simulato

based on defence system

A console radar tracking simulator: detected objects are tracked within radar range, classified into
threat levels (CRITICAL / HIGH / MODERATE / LOW) from distance and speed, and moved over simulated
time steps.

## Project layout

```
src/main/java/radar/RadarObject.java           tracked object + threat classification
src/main/java/radar/RadarTracker.java          tracking state and radar rules
src/main/java/radar/RadarThreatSimulator.java  console menu (entry point)
src/test/java/radar/                           JUnit 5 tests
```

## Build and run

```bash
mvn package
java -cp target/classes radar.RadarThreatSimulator
```

## Tests and coverage

```bash
mvn test
```

JaCoCo writes a coverage report to `target/site/jacoco/index.html`.
