/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: WaterUsageRecord.java   (Role 3 - Data Records & Calculation Logic)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    Stores ONE dated water usage entry: which fixture was used, on which
 *    date, how many litres it used, and an optional note.
 *    Example: "2026-11-20 | Master Bath Shower | 76.0 L | morning shower"
 *
 *  HOW IT WORKS
 *    - Association: every record HAS-A reference to a WaterFixture object.
 *      The record does not own or copy the fixture; it simply points to the
 *      same fixture object that the Household stores in its fixture list.
 *    - Encapsulation: all fields are private and only changed through public
 *      setters that validate the value first.
 *    - Polymorphism: the constructor WaterUsageRecord(fixture, date) reads the
 *      litres by calling fixture.calculateWaterUsage() through a WaterFixture
 *      reference. Java picks the correct overridden version at runtime
 *      (ShowerFixture, ToiletFixture or ApplianceFixture).
 *
 *  EXPECTED RESULTS
 *    WaterFixture s = new ShowerFixture("Shower", 9.5, 8);
 *    new WaterUsageRecord(s, LocalDate.of(2026, 11, 20)).getLitresUsed()      -> 76.0
 *    new WaterUsageRecord(s, LocalDate.of(2026, 11, 20), 50).getLitresUsed()  -> 50.0
 *    null fixture, null date, future date, or negative litres
 *                                                -> IllegalArgumentException
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - Litres are captured at the moment the record is created. If the
 *      fixture's settings change later (e.g. setDuration()), OLD records keep
 *      their original litres, which is correct for a usage history.
 *    - Dates in the future are rejected because you cannot record water that
 *      has not been used yet.
 *    - Zero litres is allowed (e.g. "fixture not used today").
 * ============================================================================
 */

import java.time.LocalDate;
import java.util.Locale;

public class WaterUsageRecord {

    /* ---------- Fields (private = encapsulation) ---------- */
    private WaterFixture fixture; // association: the fixture this entry belongs to
    private LocalDate date;       // the day the water was used
    private double litresUsed;    // litres used on that day (0 or more)
    private String note;          // optional comment, never null ("" if none)

    /* ---------- Constructors ---------- */

    /**
     * Creates a record whose litres come from the fixture's own formula.
     * This is a POLYMORPHIC call: fixture.calculateWaterUsage() runs the
     * subclass version (shower, toilet or appliance) at runtime.
     *
     * @param fixture the fixture that used the water (not null)
     * @param date    the day of use (not null, not in the future)
     * @throws IllegalArgumentException if any value is invalid
     */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date) {
        this(fixture, date, requireFixture(fixture).calculateWaterUsage(), "");
    }

    /**
     * Creates a record with a litres value entered by the user.
     *
     * @param fixture    the fixture that used the water (not null)
     * @param date       the day of use (not null, not in the future)
     * @param litresUsed litres used (0 or more)
     * @throws IllegalArgumentException if any value is invalid
     */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date, double litresUsed) {
        this(fixture, date, litresUsed, "");
    }

    /**
     * Full constructor. All other constructors call this one, so the
     * validation is written only once (no duplicated code).
     *
     * @param fixture    the fixture that used the water (not null)
     * @param date       the day of use (not null, not in the future)
     * @param litresUsed litres used (0 or more)
     * @param note       optional note (null is stored as "")
     * @throws IllegalArgumentException if any value is invalid
     */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date, double litresUsed, String note) {
        setFixture(fixture);
        setDate(date);
        setLitresUsed(litresUsed);
        setNote(note);
    }

    /* ---------- Getters ---------- */

    /** @return the fixture this record belongs to */
    public WaterFixture getFixture() {
        return fixture;
    }

    /** @return the date the water was used */
    public LocalDate getDate() {
        return date;
    }

    /** @return litres used on that date */
    public double getLitresUsed() {
        return litresUsed;
    }

    /** @return the note ("" if no note was given) */
    public String getNote() {
        return note;
    }

    /* ---------- Setters (validate, then store) ---------- */

    /**
     * @param fixture the fixture that used the water (not null)
     * @throws IllegalArgumentException if fixture is null
     */
    public void setFixture(WaterFixture fixture) {
        this.fixture = requireFixture(fixture);
    }

    /**
     * @param date the day of use (not null, not after today)
     * @throws IllegalArgumentException if the date is null or in the future
     */
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Usage date cannot be empty.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Usage date cannot be in the future.");
        }
        this.date = date;
    }

    /**
     * @param litresUsed litres used (0 or more)
     * @throws IllegalArgumentException if negative or not a number
     */
    public void setLitresUsed(double litresUsed) {
        // "!(x >= 0)" instead of "x < 0" so that NaN is rejected too.
        if (!(litresUsed >= 0)) {
            throw new IllegalArgumentException("Litres used cannot be negative.");
        }
        this.litresUsed = litresUsed;
    }

    /** @param note optional note; null becomes "" and spaces are trimmed */
    public void setNote(String note) {
        this.note = (note == null) ? "" : note.trim();
    }

    /* ---------- Display ---------- */

    /** e.g. "2026-11-20 | Master Bath Shower | 76.0 L | morning shower" */
    @Override
    public String toString() {
        String text = String.format(Locale.ROOT, "%s | %s | %.1f L",
                date, fixture.getName(), litresUsed);
        return note.isEmpty() ? text : text + " | " + note;
    }

    /* ---------- Internal helper ---------- */

    /** Returns the fixture, or throws if it is null. */
    private static WaterFixture requireFixture(WaterFixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be empty.");
        }
        return fixture;
    }
}
