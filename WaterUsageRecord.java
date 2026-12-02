/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: WaterUsageRecord.java - Role 3
 *
 * What it does: Stores one dated usage entry: which fixture, the date, the
 *   litres used and an optional note. Each record is linked to (associated
 *   with) one WaterFixture object.
 * Expected output: a record for a 9.5 L/min x 8 min shower, created without
 *   litres, stores 76.0 L. A null fixture, future date or negative litres is
 *   rejected.
 * Notes: Litres are saved when the record is created, so changing the
 *   fixture later does not change old records. Zero litres is allowed.
 */

import java.time.LocalDate;
import java.util.Locale;

public class WaterUsageRecord {

    private WaterFixture fixture; // association: the fixture this entry belongs to
    private LocalDate date;
    private double litresUsed;
    private String note;

    /** Litres come from the fixture's own formula (polymorphic call). */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date) {
        this(fixture, date, requireFixture(fixture).calculateWaterUsage(), "");
    }

    /** Litres entered by the user. */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date, double litresUsed) {
        this(fixture, date, litresUsed, "");
    }

    /** Full constructor; the others call this one so validation is written once. */
    public WaterUsageRecord(WaterFixture fixture, LocalDate date, double litresUsed, String note) {
        setFixture(fixture);
        setDate(date);
        setLitresUsed(litresUsed);
        setNote(note);
    }

    // ---------- Getters ----------

    public WaterFixture getFixture() {
        return fixture;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getLitresUsed() {
        return litresUsed;
    }

    public String getNote() {
        return note;
    }

    // ---------- Setters (validate before storing) ----------

    /** Fixture cannot be null. */
    public void setFixture(WaterFixture fixture) {
        this.fixture = requireFixture(fixture);
    }

    /** Date cannot be empty or in the future. */
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Usage date cannot be empty.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Usage date cannot be in the future.");
        }
        this.date = date;
    }

    /** Litres cannot be negative. "!(x >= 0)" also rejects NaN. */
    public void setLitresUsed(double litresUsed) {
        if (!(litresUsed >= 0)) {
            throw new IllegalArgumentException("Litres used cannot be negative.");
        }
        this.litresUsed = litresUsed;
    }

    /** Optional; null is stored as "". */
    public void setNote(String note) {
        this.note = (note == null) ? "" : note.trim();
    }

    /** e.g. "2026-11-20 | Shower | 76.0 L | morning shower" */
    @Override
    public String toString() {
        String text = String.format(Locale.ROOT, "%s | %s | %.1f L",
                date, fixture.getName(), litresUsed);
        return note.isEmpty() ? text : text + " | " + note;
    }

    /** Returns the fixture, or throws if it is null. */
    private static WaterFixture requireFixture(WaterFixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be empty.");
        }
        return fixture;
    }
}
