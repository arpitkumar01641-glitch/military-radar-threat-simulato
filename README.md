# military-radar-threat-simulato

based on defence system

A console radar/threat-detection simulator. The source lives in `RadarThreatSimulator.java`
(previously it was pasted into this README, which meant it could not be compiled or reviewed).

## Run

```bash
javac RadarThreatSimulator.java
java RadarThreatSimulator
```

## Menu

1. Add Detected Object
2. Full Radar Scan (Display All)
3. Show Critical/High Threats Only
4. Simulate Time Step (objects move closer/farther)
5. Remove Object (destroyed/out of range)
0. Exit

Radar range is 150 km; objects detected beyond that range are not tracked.

## Threat levels

| Level    | Condition                            |
| -------- | ------------------------------------ |
| CRITICAL | distance < 20 km and speed > 500 km/h |
| HIGH     | distance < 50 km and speed > 200 km/h |
| MODERATE | distance < 100 km                    |
| LOW      | otherwise                            |

## Input handling

* Non-numeric or blank input is reported (`'abc' is not a whole number`) and the menu is
  redisplayed instead of the program crashing with a `NumberFormatException`.
* Object type must be one of Aircraft/Drone/Missile/Ship (case-insensitive); distance, speed and
  elapsed time must be finite numbers, and distance/time must not be negative.
* Removing an unknown object ID reports the failure and lists the tracked IDs, instead of claiming
  success.
* If stdin closes (EOF, e.g. piped input), the radar reports the truncated prompt on stderr and
  exits with status 1 rather than looping on an exhausted `Scanner`.
