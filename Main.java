import java.util.Scanner;

public class Main {
    private static final String DIVIDER_LONG = "======================================================";
    private static final String DIVIDER_SHORT = "------------------------------------------------------";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        BarangayTrackerSystem system = new BarangayTrackerSystem();
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Please enter your choice (1-7): ");
            System.out.println(DIVIDER_SHORT);

            try {
                switch (choice) {
                    case 1:
                        System.out.println();
                        registerEvacueeMenu(system);
                        break;
                    case 2:
                        System.out.println();
                        viewCapacityMonitor(system);
                        break;
                    case 3:
                        System.out.println();
                        manageInventoryMenu(system);
                        break;
                    case 4:
                        System.out.println();
                        trackReliefDistribution(system);
                        break;
                    case 5:
                        System.out.println();
                        manageOrRemoveFamilyMenu(system);
                        break;
                    case 6:
                        System.out.println();
                        generateSummaryReport(system);
                        break;
                    case 7:
                        system.saveToFile();
                        running = false;
                        System.out.println("Data saved to barangay_data.txt. System shut down cleanly!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from 1 to 7.");
                        pauseForEnter();
                }
            } catch (InvalidDataException e) {
                System.out.println("ERROR: " + e.getMessage());
                System.out.println(DIVIDER_SHORT);
                pauseForEnter();
            }
        }
    }

    private static void printMainMenu() {
        System.out.println(DIVIDER_LONG);
        System.out.println("   SMART BARANGAY EVACUATION & DISASTER RELIEF TRACKER");
        System.out.println(DIVIDER_LONG);
        System.out.println("[System Status: Active | Connected to Local Database]");
        System.out.println();
        System.out.println("--- MAIN MENU ---");
        System.out.println("1. Register Evacuee / Family");
        System.out.println("2. View Evacuation Center Capacity Monitor");
        System.out.println("3. Manage Relief Goods Inventory");
        System.out.println("4. Track Relief Distribution");
        System.out.println("5. Update / Remove Evacuee Family");
        System.out.println("6. Generate Summary Reports");
        System.out.println("7. Save & Exit System");
        System.out.println();
    }

    private static void registerEvacueeMenu(BarangayTrackerSystem system) throws InvalidDataException {
        System.out.println("--- REGISTER EVACUEE / FAMILY ---");
        String hhId = readNonEmpty("Enter Household ID: ");
        String familyName = readNonEmpty("Enter Family Name: ");
        String headName = readNonEmpty("Enter Head of Family: ");

        for (EvacuationCenter center : system.getCenters()) {
            System.out.println("  [" + center.getCenterNumber() + "] " + center.getName()
                    + " (" + center.getCurrentOccupancy() + "/" + center.getMaxCapacity()
                    + " - " + center.getCapacityStatus() + ")");
        }

        int centerNum = readInt("Select Evacuation Center Number: ");
        int members = readInt("Total Family Members Count: ");
        int seniors = readInt("Number of Seniors: ");
        int infants = readInt("Number of Infants: ");
        int pwds = readInt("Number of PWDs: ");

        system.registerFamily(hhId, familyName, headName, centerNum, members, seniors, infants, pwds);
        System.out.println(DIVIDER_SHORT);
        System.out.println("SUCCESS: " + familyName + " Family registered and saved!");
        System.out.println(DIVIDER_SHORT);
        pauseForEnter();
    }

    private static void viewCapacityMonitor(BarangayTrackerSystem system) {
        System.out.println("--- EVACUATION CENTER CAPACITY MONITOR ---");
        for (EvacuationCenter center : system.getCenters()) {
            System.out.println();
            System.out.println(center.formatMonitorBlock());
        }
        System.out.println();
        System.out.println(DIVIDER_SHORT);
        pauseForEnter();
    }

    private static void manageInventoryMenu(BarangayTrackerSystem system) throws InvalidDataException {
        System.out.println("--- MANAGE RELIEF GOODS INVENTORY ---");
        System.out.println("Current Stock:");
        System.out.println("- Pack #1 (Food Packs & Water): " + system.getInventory().getFoodPacksRemaining());
        System.out.println("- Pack #2 (Hygiene Kit): " + system.getInventory().getHygieneKitsRemaining());
        System.out.println();
        System.out.println("1. Restock Food Packs & Water");
        System.out.println("2. Restock Hygiene Kits");
        System.out.println("3. Back to Main Menu");
        int opt = readInt("Choose an action (1-3): ");

        if (opt == 1) {
            int qty = readInt("Enter quantity of Food Packs to add: ");
            system.getInventory().addFoodPacks(qty);
            system.saveToFile();
            System.out.println("SUCCESS: Food packs updated to "
                    + system.getInventory().getFoodPacksRemaining() + ".");
        } else if (opt == 2) {
            int qty = readInt("Enter quantity of Hygiene Kits to add: ");
            system.getInventory().addHygieneKits(qty);
            system.saveToFile();
            System.out.println("SUCCESS: Hygiene kits updated to "
                    + system.getInventory().getHygieneKitsRemaining() + ".");
        } else if (opt != 3) {
            System.out.println("Invalid inventory option.");
        }
        System.out.println(DIVIDER_SHORT);
        pauseForEnter();
    }

    private static void trackReliefDistribution(BarangayTrackerSystem system) throws InvalidDataException {
        System.out.println("--- HOUSEHOLD RELIEF DISTRIBUTION TRACKER ---");
        String query = readNonEmpty("Enter Household ID or Family Name: ");
        System.out.println(DIVIDER_SHORT);

        FamilyRecord family = system.findFamilyByIdOrName(query);
        if (family == null) {
            System.out.println("No family record found matching '" + query + "'.");
            System.out.println(DIVIDER_SHORT);
            pauseForEnter();
            return;
        }

        System.out.println("Family Found:");
        System.out.println("- Head of Family: " + family.getHeadOfFamily());
        System.out.println("- Assigned Center: " + family.getAssignedCenter());
        System.out.println("- Family Members Count: " + family.getMembersCount());
        System.out.println("- Vulnerability Status: " + family.getVulnerabilitySummary());
        System.out.println();
        System.out.println("Relief Pack Status:");
        System.out.println(family.formatPack1Status());
        System.out.println(family.formatPack2Status());
        System.out.println();

        String confirm = readNonEmpty(
                "Confirm distribution of Food Packs & Water to " + family.getFamilyName() + " Family? (y/n): ");
        System.out.println(DIVIDER_SHORT);

        if (confirm.equalsIgnoreCase("y")) {
            String updateMsg = system.distributeFoodPackToFamily(family);
            System.out.println("SUCCESS: Relief pack successfully logged and distributed!");
            System.out.println(updateMsg);
            System.out.println(DIVIDER_SHORT);
        } else {
            System.out.println("Distribution cancelled.");
            System.out.println(DIVIDER_SHORT);
        }
        pauseForEnter();
    }

    private static void manageOrRemoveFamilyMenu(BarangayTrackerSystem system) throws InvalidDataException {
        System.out.println("--- UPDATE / REMOVE EVACUEE FAMILY ---");
        System.out.println("1. Transfer Family to Another Evacuation Center");
        System.out.println("2. Remove Family (Returned Home / Left Center)");
        System.out.println("3. Reset All Records to Default Seed Data");
        System.out.println("4. Back to Main Menu");
        int opt = readInt("Choose an action (1-4): ");
        System.out.println(DIVIDER_SHORT);

        if (opt == 1 || opt == 2) {
            String query = readNonEmpty("Enter Household ID or Family Name: ");
            FamilyRecord family = system.findFamilyByIdOrName(query);
            if (family == null) {
                System.out.println("No family record found matching '" + query + "'.");
                System.out.println(DIVIDER_SHORT);
                pauseForEnter();
                return;
            }

            System.out.println("Selected Family: " + family.getHeadOfFamily()
                    + " (" + family.getMembersCount() + " members | " + family.getAssignedCenter() + ")");

            if (opt == 1) {
                for (EvacuationCenter center : system.getCenters()) {
                    System.out.println("  [" + center.getCenterNumber() + "] " + center.getName()
                            + " (" + center.getCurrentOccupancy() + "/" + center.getMaxCapacity()
                            + " - " + center.getCapacityStatus() + ")");
                }
                int newCenter = readInt("Select New Evacuation Center Number: ");
                system.transferFamilyCenter(family, newCenter);
                System.out.println("SUCCESS: Family transferred and center capacities updated!");
            } else {
                String confirm = readNonEmpty("Confirm removing " + family.getFamilyName()
                        + " Family and freeing " + family.getMembersCount() + " slot(s)? (y/n): ");
                if (confirm.equalsIgnoreCase("y")) {
                    system.removeFamily(family);
                    System.out.println("SUCCESS: Family removed and evacuation center slots freed!");
                } else {
                    System.out.println("Removal cancelled.");
                }
            }
        } else if (opt == 3) {
            String confirm = readNonEmpty("Reset barangay_data.txt back to initial default values? (y/n): ");
            if (confirm.equalsIgnoreCase("y")) {
                system.resetToDefault();
                System.out.println("SUCCESS: Records reset to default starting values.");
            } else {
                System.out.println("Reset cancelled.");
            }
        }
        System.out.println(DIVIDER_SHORT);
        pauseForEnter();
    }

    private static void generateSummaryReport(BarangayTrackerSystem system) {
        System.out.println("--- SUMMARY REPORTS ---");
        System.out.println("- Registered Families: " + system.getTotalFamilies());
        System.out.println("- Total Evacuees / Occupancy: " + system.getTotalEvacuees()
                + " / " + system.getTotalCapacity() + " persons");
        System.out.println("- Food Packs & Water Remaining: " + system.getInventory().getFoodPacksRemaining());
        System.out.println("- Hygiene Kits Remaining: " + system.getInventory().getHygieneKitsRemaining());
        System.out.println("- Storage File: " + system.getDataFilePath());
        System.out.println(DIVIDER_SHORT);
        pauseForEnter();
    }

    private static void pauseForEnter() {
        System.out.println("Press [Enter] to return to the Main Menu");
        scanner.nextLine();
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }
}