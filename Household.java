/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: Household.java - Role 3
 *
 * What it does: Holds the household's fixtures and usage records
 *   (association) and does all the calculations: total litres, daily average,
 *   estimated cost, high-consumption fixtures, highest user and saving tips.
 * Expected output (sample, 30 days, RM 2.00 per m3):
 *   Shower 2,280 L + Toilet 1,620 L + Washing Machine 960 L = 4,860 L
 *   Daily average 162 L | Cost RM 9.72 | Highest user Shower (46.9%)
 *   High consumption (above 1,500 L): Shower, Toilet
 * Notes: A fixture's usage is the sum of its records if it has any,
 *   otherwise its own calculateWaterUsage() result, so water is never counted
 *   twice. Calculations return 0 or null for an empty household instead of
 *   dividing by zero. The list getters are read-only, so records can only be
 *   added through the validated methods.
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Household {

    // ---------- Constants ----------
    public static final double LITRES_PER_CUBIC_METRE = 1000.0;
    public static final double DEFAULT_TARIFF_PER_CUBIC_METRE = 2.00; // RM per m3
    public static final double DEFAULT_HIGH_USAGE_THRESHOLD = 1500.0; // litres
    public static final int DEFAULT_TRACKING_PERIOD_DAYS = 30;

    // Used by the saving tips
    private static final double SHOWER_MINUTES_SAVED_PER_DAY = 2.0;
    private static final double EFFICIENT_FLUSH_LITRES = 4.5;  // dual-flush toilet
    private static final double GENERAL_SAVING_RATE = 0.10;    // 10%

    private String householdName;
    private double tariffPerCubicMetre;
    private double highUsageThreshold;
    private int trackingPeriodDays;

    // Association: a household has many fixtures and many usage records.
    private final List<WaterFixture> fixtures = new ArrayList<>();
    private final List<WaterUsageRecord> records = new ArrayList<>();

    /** Household with the default tariff, threshold and period. */
    public Household(String householdName) {
        this(householdName, DEFAULT_TARIFF_PER_CUBIC_METRE,
                DEFAULT_HIGH_USAGE_THRESHOLD, DEFAULT_TRACKING_PERIOD_DAYS);
    }

    public Household(String householdName, double tariffPerCubicMetre,
                     double highUsageThreshold, int trackingPeriodDays) {
        setHouseholdName(householdName);
        setTariffPerCubicMetre(tariffPerCubicMetre);
        setHighUsageThreshold(highUsageThreshold);
        setTrackingPeriodDays(trackingPeriodDays);
    }

    // ---------- Getters ----------

    public String getHouseholdName() {
        return householdName;
    }

    public double getTariffPerCubicMetre() {
        return tariffPerCubicMetre;
    }

    public double getHighUsageThreshold() {
        return highUsageThreshold;
    }

    public int getTrackingPeriodDays() {
        return trackingPeriodDays;
    }

    /** Read-only list; use addFixture() to add. */
    public List<WaterFixture> getFixtures() {
        return Collections.unmodifiableList(fixtures);
    }

    /** Read-only list; use recordUsage() to add. */
    public List<WaterUsageRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    // ---------- Setters (validate before storing) ----------

    /** Name cannot be empty. */
    public void setHouseholdName(String householdName) {
        if (householdName == null || householdName.trim().isEmpty()) {
            throw new IllegalArgumentException("Household name cannot be empty.");
        }
        this.householdName = householdName.trim();
    }

    /** Tariff cannot be negative. */
    public void setTariffPerCubicMetre(double tariffPerCubicMetre) {
        if (!(tariffPerCubicMetre >= 0)) {
            throw new IllegalArgumentException("Tariff cannot be negative.");
        }
        this.tariffPerCubicMetre = tariffPerCubicMetre;
    }

    /** Threshold must be greater than zero. */
    public void setHighUsageThreshold(double highUsageThreshold) {
        if (!(highUsageThreshold > 0)) {
            throw new IllegalArgumentException("High-usage threshold must be greater than zero.");
        }
        this.highUsageThreshold = highUsageThreshold;
    }

    /** Period must be at least 1 day. */
    public void setTrackingPeriodDays(int trackingPeriodDays) {
        if (trackingPeriodDays <= 0) {
            throw new IllegalArgumentException("Tracking period must be at least 1 day.");
        }
        this.trackingPeriodDays = trackingPeriodDays;
    }

    // ---------- Fixtures and records ----------

    /** Adds a fixture. Names must be unique (case-insensitive). */
    public void addFixture(WaterFixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be empty.");
        }
        if (findFixtureByName(fixture.getName()) != null) {
            throw new IllegalArgumentException(
                    "A fixture named \"" + fixture.getName() + "\" already exists.");
        }
        fixtures.add(fixture);
    }

    /** Finds a fixture by name, ignoring case. Returns null if not found. */
    public WaterFixture findFixtureByName(String name) {
        if (name == null) {
            return null;
        }
        for (WaterFixture fixture : fixtures) {
            if (fixture.getName().equalsIgnoreCase(name.trim())) {
                return fixture;
            }
        }
        return null;
    }

    /** Records usage using the fixture's own formula. */
    public WaterUsageRecord recordUsage(WaterFixture fixture, LocalDate date) {
        requireOwnFixture(fixture);
        WaterUsageRecord record = new WaterUsageRecord(fixture, date);
        records.add(record);
        return record;
    }

    /** Records usage with litres entered by the user. */
    public WaterUsageRecord recordUsage(WaterFixture fixture, LocalDate date, double litresUsed) {
        requireOwnFixture(fixture);
        WaterUsageRecord record = new WaterUsageRecord(fixture, date, litresUsed);
        records.add(record);
        return record;
    }

    /** All records for one fixture. */
    public List<WaterUsageRecord> getRecordsForFixture(WaterFixture fixture) {
        List<WaterUsageRecord> result = new ArrayList<>();
        for (WaterUsageRecord record : records) {
            if (record.getFixture() == fixture) {
                result.add(record);
            }
        }
        return result;
    }

    /** All records from start to end date (both included). */
    public List<WaterUsageRecord> getRecordsBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be empty.");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        List<WaterUsageRecord> result = new ArrayList<>();
        for (WaterUsageRecord record : records) {
            LocalDate d = record.getDate();
            if (!d.isBefore(start) && !d.isAfter(end)) {
                result.add(record);
            }
        }
        return result;
    }

    // ---------- Calculations ----------

    /** Sum of the fixture's records, or its own formula if it has no records yet. */
    public double getFixtureUsage(WaterFixture fixture) {
        double sum = 0.0;
        boolean hasRecords = false;
        for (WaterUsageRecord record : records) {
            if (record.getFixture() == fixture) {
                sum += record.getLitresUsed();
                hasRecords = true;
            }
        }
        // Polymorphism: the subclass formula runs here when there are no records.
        return hasRecords ? sum : fixture.calculateWaterUsage();
    }

    /** Total litres for all fixtures, e.g. 2280 + 1620 + 960 = 4860. */
    public double calculateTotalConsumption() {
        double total = 0.0;
        for (WaterFixture fixture : fixtures) {
            total += getFixtureUsage(fixture);
        }
        return total;
    }

    /** Total / tracking days, e.g. 4860 / 30 = 162. */
    public double calculateDailyAverage() {
        return calculateTotalConsumption() / trackingPeriodDays;
    }

    /** Litres / 1000 x tariff, e.g. 4860 / 1000 x 2.00 = RM 9.72. */
    public double calculateEstimatedCost() {
        return calculateTotalConsumption() / LITRES_PER_CUBIC_METRE * tariffPerCubicMetre;
    }

    /** Fixture litres / total x 100, e.g. 2280 / 4860 x 100 = 46.9%. Returns 0 if total is 0. */
    public double calculatePercentageShare(WaterFixture fixture) {
        double total = calculateTotalConsumption();
        if (total == 0) {
            return 0.0;
        }
        return getFixtureUsage(fixture) / total * 100.0;
    }

    /** True if the fixture uses more than the threshold. */
    public boolean isHighConsumption(WaterFixture fixture) {
        return getFixtureUsage(fixture) > highUsageThreshold;
    }

    /** All fixtures above the threshold. */
    public List<WaterFixture> getHighConsumptionFixtures() {
        List<WaterFixture> result = new ArrayList<>();
        for (WaterFixture fixture : fixtures) {
            if (isHighConsumption(fixture)) {
                result.add(fixture);
            }
        }
        return result;
    }

    /** The fixture using the most water, or null if there are none. */
    public WaterFixture getHighestUsingFixture() {
        WaterFixture highest = null;
        double highestUsage = -1.0;
        for (WaterFixture fixture : fixtures) {
            double usage = getFixtureUsage(fixture);
            if (usage > highestUsage) {
                highest = fixture;
                highestUsage = usage;
            }
        }
        return highest;
    }

    // ---------- Saving tips ----------

    /**
     * A tip based on the fixture type:
     * shower = flow rate x 2 min x days, toilet = (litres per flush - 4.5) x flushes,
     * appliance = one cycle saved, other = 10% of its usage.
     */
    public String getSavingTip(WaterFixture fixture) {
        String name = fixture.getName();

        if (fixture instanceof ShowerFixture) {
            ShowerFixture shower = (ShowerFixture) fixture;
            double saving = shower.getFlowRate() * SHOWER_MINUTES_SAVED_PER_DAY * trackingPeriodDays;
            return String.format(Locale.ROOT,
                    "%s: Reducing shower time by %.0f minutes could save about %,.0f L over %d days.",
                    name, SHOWER_MINUTES_SAVED_PER_DAY, saving, trackingPeriodDays);
        }

        if (fixture instanceof ToiletFixture) {
            ToiletFixture toilet = (ToiletFixture) fixture;
            if (toilet.getLitresPerFlush() > EFFICIENT_FLUSH_LITRES) {
                double saving = (toilet.getLitresPerFlush() - EFFICIENT_FLUSH_LITRES)
                        * toilet.getNumberOfFlushes();
                return String.format(Locale.ROOT,
                        "%s: Switching to a %.1f L dual-flush toilet could save about %,.0f L.",
                        name, EFFICIENT_FLUSH_LITRES, saving);
            }
            return name + ": Already water-efficient. Check the cistern for silent leaks regularly.";
        }

        if (fixture instanceof ApplianceFixture) {
            ApplianceFixture appliance = (ApplianceFixture) fixture;
            return String.format(Locale.ROOT,
                    "%s: Run only full loads. Each cycle you skip saves about %,.0f L.",
                    name, appliance.getLitresPerCycle());
        }

        double saving = getFixtureUsage(fixture) * GENERAL_SAVING_RATE;
        return String.format(Locale.ROOT,
                "%s: Fix leaks and turn the tap off when not in use. Cutting use by 10%% saves about %,.0f L.",
                name, saving);
    }

    /** Tips for every high user, or for the highest user if none is above the threshold. */
    public List<String> getSavingTips() {
        List<String> tips = new ArrayList<>();
        for (WaterFixture fixture : getHighConsumptionFixtures()) {
            tips.add(getSavingTip(fixture));
        }
        if (tips.isEmpty() && !fixtures.isEmpty()) {
            tips.add(getSavingTip(getHighestUsingFixture()));
        }
        return tips;
    }

    /** Throws if the fixture is not part of this household. */
    private void requireOwnFixture(WaterFixture fixture) {
        if (fixture == null || !fixtures.contains(fixture)) {
            throw new IllegalArgumentException("Fixture must be added to the household first.");
        }
    }
}
