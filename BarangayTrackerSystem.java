import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BarangayTrackerSystem {
    private static final String DATA_FILE = "barangay_data.txt";
    private List<EvacuationCenter> centers;
    private List<FamilyRecord> families;
    private ReliefInventory inventory;

    public BarangayTrackerSystem() {
        this.centers = new ArrayList<>();
        this.families = new ArrayList<>();
        if (!loadFromFile()) {
            seedInitialData();
            saveToFile();
        }
    }

    public void resetToDefault() {
        this.centers.clear();
        this.families.clear();
        seedInitialData();
        saveToFile();
    }

    private void seedInitialData() {
        try {
            centers.add(new EvacuationCenter(
                    1, "Brgy. Hall Covered Court", 45, 100, 8, 3, 2));
            centers.add(new EvacuationCenter(
                    2, "Malaking Pulo Elementary School Gym", 176, 200, 19, 12, 5));
            centers.add(new EvacuationCenter(
                    3, "Brgy. Ibaba Multi-Purpose Hall", 80, 80, 12, 6, 1));

            families.add(new FamilyRecord(
                    "HH-001", "Dela Cruz", "Juan Dela Cruz",
                    "Brgy. Hall Covered Court", 5,
                    0, 1, 0,
                    false, null,
                    true, "Oct 24, 2026 - 10:30 AM"));

            inventory = new ReliefInventory(150, 120);
        } catch (InvalidDataException ignored) {
        }
    }

    public void saveToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(DATA_FILE))) {
            out.println("INVENTORY|" + inventory.getFoodPacksRemaining() + "|" + inventory.getHygieneKitsRemaining());
            for (EvacuationCenter c : centers) {
                out.println("CENTER|" + c.getCenterNumber() + "|" + c.getName() + "|"
                        + c.getCurrentOccupancy() + "|" + c.getMaxCapacity() + "|"
                        + c.getSeniors() + "|" + c.getInfants() + "|" + c.getPwds());
            }
            for (FamilyRecord f : families) {
                out.println("FAMILY|" + f.getHouseholdId() + "|" + f.getFamilyName() + "|"
                        + f.getHeadOfFamily() + "|" + f.getAssignedCenter() + "|"
                        + f.getMembersCount() + "|" + f.getSeniorsCount() + "|"
                        + f.getInfantsCount() + "|" + f.getPwdsCount() + "|"
                        + f.isPack1Claimed() + "|" + (f.getPack1ClaimTimestamp() == null ? "NONE" : f.getPack1ClaimTimestamp()) + "|"
                        + f.isPack2Claimed() + "|" + (f.getPack2ClaimTimestamp() == null ? "NONE" : f.getPack2ClaimTimestamp()));
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save data to " + DATA_FILE + ": " + e.getMessage());
        }
    }

    private boolean loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 0) continue;

                if (parts[0].equals("INVENTORY") && parts.length == 3) {
                    inventory = new ReliefInventory(
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]));
                } else if (parts[0].equals("CENTER") && parts.length == 8) {
                    centers.add(new EvacuationCenter(
                            Integer.parseInt(parts[1]), parts[2],
                            Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                            Integer.parseInt(parts[5]), Integer.parseInt(parts[6]),
                            Integer.parseInt(parts[7])));
                } else if (parts[0].equals("FAMILY") && parts.length == 13) {
                    String p1Time = parts[10].equals("NONE") ? null : parts[10];
                    String p2Time = parts[12].equals("NONE") ? null : parts[12];
                    families.add(new FamilyRecord(
                            parts[1], parts[2], parts[3], parts[4],
                            Integer.parseInt(parts[5]), Integer.parseInt(parts[6]),
                            Integer.parseInt(parts[7]), Integer.parseInt(parts[8]),
                            Boolean.parseBoolean(parts[9]), p1Time,
                            Boolean.parseBoolean(parts[11]), p2Time));
                }
            }
            return !centers.isEmpty() && inventory != null;
        } catch (Exception e) {
            centers.clear();
            families.clear();
            return false;
        }
    }

    public String getDataFilePath() {
        return new File(DATA_FILE).getAbsolutePath();
    }

    public List<EvacuationCenter> getCenters() {
        return centers;
    }

    public List<FamilyRecord> getFamilies() {
        return families;
    }

    public EvacuationCenter getCenterByNumber(int number) {
        for (EvacuationCenter center : centers) {
            if (center.getCenterNumber() == number) {
                return center;
            }
        }
        return null;
    }

    public EvacuationCenter getCenterByName(String name) {
        for (EvacuationCenter center : centers) {
            if (center.getName().equalsIgnoreCase(name.trim())) {
                return center;
            }
        }
        return null;
    }

    public FamilyRecord findFamilyByIdOrName(String query) {
        if (query == null) return null;
        String trimmed = query.trim();
        for (FamilyRecord family : families) {
            if (family.getHouseholdId().equalsIgnoreCase(trimmed)
                    || family.getFamilyName().equalsIgnoreCase(trimmed)
                    || family.getHeadOfFamily().equalsIgnoreCase(trimmed)) {
                return family;
            }
        }
        return null;
    }

    public void registerFamily(String householdId, String familyName, String headOfFamily,
                               int centerNumber, int membersCount,
                               int seniors, int infants, int pwds) throws InvalidDataException {
        if (findFamilyByIdOrName(householdId) != null) {
            throw new InvalidDataException("Household ID '" + householdId + "' is already registered.");
        }
        EvacuationCenter center = getCenterByNumber(centerNumber);
        if (center == null) {
            throw new InvalidDataException("Evacuation center #" + centerNumber + " does not exist.");
        }
        center.addEvacuees(membersCount, seniors, infants, pwds);

        FamilyRecord record = new FamilyRecord(
                householdId, familyName, headOfFamily,
                center.getName(), membersCount,
                seniors, infants, pwds,
                false, null, false, null);
        families.add(record);
        saveToFile();
    }

    public void transferFamilyCenter(FamilyRecord family, int newCenterNumber) throws InvalidDataException {
        EvacuationCenter newCenter = getCenterByNumber(newCenterNumber);
        if (newCenter == null) {
            throw new InvalidDataException("Evacuation center #" + newCenterNumber + " does not exist.");
        }
        EvacuationCenter oldCenter = getCenterByName(family.getAssignedCenter());
        if (oldCenter != null && oldCenter.getCenterNumber() == newCenterNumber) {
            throw new InvalidDataException("Family is already assigned to " + newCenter.getName() + ".");
        }

        // Check if destination center has capacity first
        newCenter.addEvacuees(family.getMembersCount(), family.getSeniorsCount(),
                family.getInfantsCount(), family.getPwdsCount());

        // Free slots from previous center
        if (oldCenter != null) {
            oldCenter.removeEvacuees(family.getMembersCount(), family.getSeniorsCount(),
                    family.getInfantsCount(), family.getPwdsCount());
        }
        family.setAssignedCenter(newCenter.getName());
        saveToFile();
    }

    public void removeFamily(FamilyRecord family) {
        EvacuationCenter center = getCenterByName(family.getAssignedCenter());
        if (center != null) {
            center.removeEvacuees(family.getMembersCount(), family.getSeniorsCount(),
                    family.getInfantsCount(), family.getPwdsCount());
        }
        families.remove(family);
        saveToFile();
    }

    public ReliefInventory getInventory() {
        return inventory;
    }

    public String distributeFoodPackToFamily(FamilyRecord family) throws InvalidDataException {
        if (family == null) {
            throw new InvalidDataException("Family record cannot be null.");
        }
        if (family.isPack1Claimed()) {
            throw new InvalidDataException(family.getFamilyName()
                    + " Family has already claimed Pack #1 (Food Packs & Water).");
        }
        int previousCount = inventory.distributeFoodPack();
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a"));
        family.claimPack1(timestamp);
        saveToFile();
        return "Inventory updated: Food packs remaining reduced from "
                + previousCount + " to " + inventory.getFoodPacksRemaining() + ".";
    }

    public int getTotalEvacuees() {
        int total = 0;
        for (EvacuationCenter center : centers) total += center.getCurrentOccupancy();
        return total;
    }

    public int getTotalCapacity() {
        int total = 0;
        for (EvacuationCenter center : centers) total += center.getMaxCapacity();
        return total;
    }

    public int getTotalFamilies() {
        return families.size();
    }
}