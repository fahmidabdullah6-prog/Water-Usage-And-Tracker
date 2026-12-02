/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: WaterTrackerApp.java - Role 4
 *
 * What it does: The main program. Shows a Scanner menu (1 Add fixture,
 *   2 Record water usage, 3 View total and cost, 4 High users and tips,
 *   5 Exit). main() demonstrates object creation, getters, setters,
 *   inheritance and polymorphism.
 * Expected output (sample data): Total 4,860.0 L, Daily Average 162.0 L,
 *   Estimated Cost RM 9.72, Highest User Shower (46.9%).
 * Notes: This class only handles input and output; all calculations are in
 *   Household and the fixture classes. Invalid input is asked again, and
 *   IllegalArgumentException is caught in the menu loop so the program does
 *   not crash. Data is lost when the program closes.
 */

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class WaterTrackerApp {

    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       WATER USAGE TRACKER");
        System.out.println("   SDG 6 - Clean Water and Sanitation");
        System.out.println("==================================");

        // Object creation
        String name = readRequiredText("Enter household name: ");
        Household household = new Household(name);

        // Setter usage (blank keeps the default)
        household.setTrackingPeriodDays(readPositiveIntOrDefault(
                "Tracking period in days (blank = " + household.getTrackingPeriodDays() + "): ",
                household.getTrackingPeriodDays()));
        household.setTariffPerCubicMetre(readNonNegativeDoubleOrDefault(
                String.format(Locale.ROOT, "Water tariff in RM per m3 (blank = %.2f): ",
                        household.getTariffPerCubicMetre()),
                household.getTariffPerCubicMetre()));

        // Getter usage
        System.out.printf(Locale.ROOT,
                "Tracking period: %d days | Tariff: RM %.2f/m3 | High usage: above %.1f L%n",
                household.getTrackingPeriodDays(), household.getTariffPerCubicMetre(),
                household.getHighUsageThreshold());

        if (readYesNo("Load the sample household from the assignment? (y/n): ")) {
            loadSampleData(household);
        }

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Choose an option (1-5): ");
            try {
                switch (choice) {
                    case 1:
                        addFixture(household);
                        break;
                    case 2:
                        recordWaterUsage(household);
                        break;
                    case 3:
                        showReport(household);
                        break;
                    case 4:
                        showHighConsumption(household);
                        break;
                    case 5:
                        System.out.println("Thank you for using Water Usage Tracker. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose a menu option from 1 to 5.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Input error: " + ex.getMessage());
            }
        }
    }

    /** Loads the assignment's sample household (Shower 2,280 L, Toilet 1,620 L, Washer 960 L). */
    private static void loadSampleData(Household household) {
        // Polymorphism: subclass objects stored in parent-class references
        WaterFixture[] samples = {
                new ShowerFixture("Shower", "Master Bathroom", 9.5, 200),
                new ToiletFixture("Toilet", "Master Bathroom", 6.0, 270),
                new ApplianceFixture("Washing Machine", "Laundry", 80.0, 12)
        };

        // Setter usage: change the shower time to 240 minutes (8 min x 30 days)
        ShowerFixture shower = (ShowerFixture) samples[0];
        shower.setDuration(240);

        System.out.println("\nSample fixtures (calculateWaterUsage() runs each subclass's own formula):");
        for (WaterFixture fixture : samples) {
            household.addFixture(fixture);
            System.out.println("  " + fixture);
        }
        System.out.println("Sample loaded. Choose 3 or 4 to see the report.");
    }

    /** Prints the main menu options. */
    private static void showMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Add fixture");
        System.out.println("2. Record water usage");
        System.out.println("3. View total consumption and estimated cost");
        System.out.println("4. Show high-consumption fixtures and saving tips");
        System.out.println("5. Exit");
    }

    /** Menu 1: creates the chosen fixture type and adds it to the household. */
    private static void addFixture(Household household) {
        System.out.println("\nChoose fixture type:");
        System.out.println("1. Shower");
        System.out.println("2. Toilet");
        System.out.println("3. Appliance (e.g. washing machine)");
        System.out.println("4. Other fixture (e.g. garden hose)");
        int type = readInt("Type (1-4): ");
        if (type < 1 || type > 4) {
            System.out.println("Invalid fixture type. Choose 1 to 4.");
            return;
        }

        String name = readRequiredText("Fixture name: ");
        // Check for a duplicate name before asking for the other details
        if (household.findFixtureByName(name) != null) {
            System.out.println("A fixture named \"" + name + "\" already exists. Use a different name.");
            return;
        }
        String location = readRequiredText("Location in house: ");
        WaterFixture fixture;

        switch (type) {
            case 1:
                double flowRate = readPositiveDouble("Flow rate (litres/minute): ");
                double duration = readPositiveDouble("Total usage duration (minutes): ");
                fixture = new ShowerFixture(name, location, flowRate, duration);
                break;
            case 2:
                double litresPerFlush = readPositiveDouble("Litres per flush: ");
                int flushes = readPositiveInt("Number of flushes: ");
                fixture = new ToiletFixture(name, location, litresPerFlush, flushes);
                break;
            case 3:
                double litresPerCycle = readPositiveDouble("Litres per cycle: ");
                int cycles = readPositiveInt("Number of cycles: ");
                fixture = new ApplianceFixture(name, location, litresPerCycle, cycles);
                break;
            default:
                fixture = new WaterFixture(name, location);
                fixture.setWaterConsumed(readNonNegativeDouble("Initial usage (litres): "));
                break;
        }

        household.addFixture(fixture);
        System.out.printf(Locale.ROOT, "Added: %s (%s) | %.1f L%n",
                fixture.getName(), fixture.getLocation(), fixture.calculateWaterUsage());
        System.out.println("This is the fixture's current usage estimate. Dated records can be added from menu 2.");
    }

    /** Menu 2: saves a dated usage record for a chosen fixture. */
    private static void recordWaterUsage(Household household) {
        if (household.getFixtures().isEmpty()) {
            System.out.println("Add at least one fixture first (menu 1).");
            return;
        }
        printFixtures(household);
        String fixtureName = readRequiredText("Enter a fixture name from the list: ");
        WaterFixture fixture = household.findFixtureByName(fixtureName);
        if (fixture == null) {
            System.out.println("Fixture not found. Check its name and try again.");
            return;
        }
        LocalDate date = readDate("Usage date (YYYY-MM-DD, blank = today): ");
        System.out.println("1. Use the fixture's calculated usage");
        System.out.println("2. Enter actual litres used");
        int mode = readInt("Choose recording method (1-2): ");
        WaterUsageRecord record;
        if (mode == 1) {
            record = household.recordUsage(fixture, date);
        } else if (mode == 2) {
            double litres = readNonNegativeDouble("Litres used: ");
            record = household.recordUsage(fixture, date, litres);
        } else {
            System.out.println("Invalid recording method; no record was saved.");
            return;
        }
        System.out.println("Recorded: " + record);
        System.out.println("Note: once a fixture has dated records, its report usage is the sum of those records, not the initial estimate plus records.");
    }

    /** Menu 3: prints usage per fixture, total, daily average, cost and highest user. */
    private static void showReport(Household household) {
        System.out.println("\n========== WATER USAGE REPORT ==========");
        System.out.println("Household: " + household.getHouseholdName());
        System.out.printf(Locale.ROOT, "Period: %d days%n", household.getTrackingPeriodDays());
        if (!hasFixtures(household)) {
            return;
        }
        for (WaterFixture fixture : household.getFixtures()) {
            printReportLine(fixture.getName(),
                    String.format(Locale.ROOT, "%,.1f L", household.getFixtureUsage(fixture)));
        }
        System.out.println("----------------------------------------");
        printReportLine("Total", String.format(Locale.ROOT, "%,.1f L",
                household.calculateTotalConsumption()));
        printReportLine("Daily Average", String.format(Locale.ROOT, "%,.1f L",
                household.calculateDailyAverage()));
        printReportLine("Estimated Cost", String.format(Locale.ROOT, "RM %,.2f",
                household.calculateEstimatedCost()));
        printHighestUser(household);
        printReportLine("Tariff Used", String.format(Locale.ROOT, "RM %.2f per m3",
                household.getTariffPerCubicMetre()));
        System.out.println("Estimate only; it is not an official water bill.");
    }

    /** Menu 4: lists high-consumption fixtures, the highest user and saving tips. */
    private static void showHighConsumption(Household household) {
        System.out.println("\n====== HIGH CONSUMPTION & SAVING TIPS ======");
        if (!hasFixtures(household)) {
            return;
        }
        System.out.printf(Locale.ROOT, "High-usage threshold: more than %,.1f L%n",
                household.getHighUsageThreshold());
        List<WaterFixture> high = household.getHighConsumptionFixtures();
        if (high.isEmpty()) {
            System.out.println("No fixtures are above the threshold.");
        } else {
            for (WaterFixture fixture : high) {
                System.out.printf(Locale.ROOT, "HIGH: %s - %,.1f L%n",
                        fixture.getName(), household.getFixtureUsage(fixture));
            }
        }
        printHighestUser(household);
        for (String tip : household.getSavingTips()) {
            System.out.println("Tip: " + tip);
        }
    }

    // ---------- Output helpers ----------

    /** Returns false (and prints a hint) if there are no fixtures yet. */
    private static boolean hasFixtures(Household household) {
        if (household.getFixtures().isEmpty()) {
            System.out.println("No fixtures added yet. Use menu 1 to begin.");
            return false;
        }
        return true;
    }

    /** Prints "label : value" with aligned colons. */
    private static void printReportLine(String label, String value) {
        System.out.printf(Locale.ROOT, "%-16s : %s%n", label, value);
    }

    /** Prints the highest user and its share, e.g. "Shower (46.9%)". */
    private static void printHighestUser(Household household) {
        WaterFixture highest = household.getHighestUsingFixture();
        if (highest != null) {
            printReportLine("Highest User", String.format(Locale.ROOT, "%s (%.1f%%)",
                    highest.getName(), household.calculatePercentageShare(highest)));
        }
    }

    /** Lists all fixtures by name and location. */
    private static void printFixtures(Household household) {
        System.out.println("\nAvailable fixtures:");
        for (WaterFixture fixture : household.getFixtures()) {
            System.out.printf("- %s (%s)%n", fixture.getName(), fixture.getLocation());
        }
    }

    // ---------- Input helpers (read whole lines; re-ask until valid) ----------

    /** Returns true for y/yes, false for n/no. */
    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = INPUT.nextLine().trim().toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    /** Whole number above zero; blank returns the default. */
    private static int readPositiveIntOrDefault(String prompt, int defaultValue) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            if (text.isEmpty()) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(text);
                if (value > 0) {
                    return value;
                }
                System.out.println("Enter a number greater than zero.");
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number, please.");
            }
        }
    }

    /** Number of zero or more; blank returns the default. */
    private static double readNonNegativeDoubleOrDefault(String prompt, double defaultValue) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            if (text.isEmpty()) {
                return defaultValue;
            }
            try {
                double value = Double.parseDouble(text);
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
                System.out.println("Enter zero or a positive number.");
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number, please (e.g. 2.00).");
            }
        }
    }

    /** Text that cannot be empty. */
    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    /** Any whole number. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(INPUT.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number, please.");
            }
        }
    }

    /** Whole number above zero. */
    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    /** Number above zero. */
    private static double readPositiveDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (Double.isFinite(value) && value > 0) {
                return value;
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    /** Number of zero or more. */
    private static double readNonNegativeDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (Double.isFinite(value) && value >= 0) {
                return value;
            }
            System.out.println("Enter zero or a positive number.");
        }
    }

    /** Any number. */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(INPUT.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number, please (e.g. 9.5).");
            }
        }
    }

    /** Date in YYYY-MM-DD (blank = today); future dates are rejected. */
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            try {
                LocalDate date = text.isEmpty() ? LocalDate.now() : LocalDate.parse(text);
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Future dates are not allowed. Try again.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD, e.g. 2026-11-20.");
            }
        }
    }
}
