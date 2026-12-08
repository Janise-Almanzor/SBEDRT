public class FamilyRecord {
    private String householdId;
    private String familyName;
    private String headOfFamily;
    private String assignedCenter;
    private int membersCount;
    private int seniorsCount;
    private int infantsCount;
    private int pwdsCount;
    private boolean pack1Claimed;
    private String pack1ClaimTimestamp;
    private boolean pack2Claimed;
    private String pack2ClaimTimestamp;

    public FamilyRecord(String householdId, String familyName, String headOfFamily,
                        String assignedCenter, int membersCount,
                        int seniorsCount, int infantsCount, int pwdsCount,
                        boolean pack1Claimed, String pack1ClaimTimestamp,
                        boolean pack2Claimed, String pack2ClaimTimestamp)
            throws InvalidDataException {
        if (householdId == null || householdId.trim().isEmpty()) {
            throw new InvalidDataException("Household ID cannot be empty.");
        }
        if (familyName == null || familyName.trim().isEmpty()) {
            throw new InvalidDataException("Family name cannot be empty.");
        }
        if (headOfFamily == null || headOfFamily.trim().isEmpty()) {
            throw new InvalidDataException("Head of family cannot be empty.");
        }
        if (membersCount <= 0) {
            throw new InvalidDataException("Family members count must be at least 1.");
        }

        this.householdId = householdId.trim();
        this.familyName = familyName.trim();
        this.headOfFamily = headOfFamily.trim();
        this.assignedCenter = assignedCenter.trim();
        this.membersCount = membersCount;
        this.seniorsCount = seniorsCount;
        this.infantsCount = infantsCount;
        this.pwdsCount = pwdsCount;
        this.pack1Claimed = pack1Claimed;
        this.pack1ClaimTimestamp = pack1ClaimTimestamp;
        this.pack2Claimed = pack2Claimed;
        this.pack2ClaimTimestamp = pack2ClaimTimestamp;
    }

    public String getHouseholdId() { return householdId; }
    public String getFamilyName() { return familyName; }
    public String getHeadOfFamily() { return headOfFamily; }
    public String getAssignedCenter() { return assignedCenter; }
    public void setAssignedCenter(String assignedCenter) { this.assignedCenter = assignedCenter.trim(); }
    public int getMembersCount() { return membersCount; }
    public int getSeniorsCount() { return seniorsCount; }
    public int getInfantsCount() { return infantsCount; }
    public int getPwdsCount() { return pwdsCount; }
    public boolean isPack1Claimed() { return pack1Claimed; }
    public String getPack1ClaimTimestamp() { return pack1ClaimTimestamp; }
    public boolean isPack2Claimed() { return pack2Claimed; }
    public String getPack2ClaimTimestamp() { return pack2ClaimTimestamp; }

    public void updateCounts(int members, int seniors, int infants, int pwds) throws InvalidDataException {
        if (members <= 0) {
            throw new InvalidDataException("Family members count must be at least 1.");
        }
        if (seniors < 0 || infants < 0 || pwds < 0 || (seniors + infants + pwds > members)) {
            throw new InvalidDataException("Invalid vulnerable counts.");
        }
        this.membersCount = members;
        this.seniorsCount = seniors;
        this.infantsCount = infants;
        this.pwdsCount = pwds;
    }

    public void claimPack1(String timestamp) throws InvalidDataException {
        if (pack1Claimed) {
            throw new InvalidDataException("Pack #1 (Food Packs & Water) has already been claimed.");
        }
        this.pack1Claimed = true;
        this.pack1ClaimTimestamp = timestamp;
    }

    public void claimPack2(String timestamp) throws InvalidDataException {
        if (pack2Claimed) {
            throw new InvalidDataException("Pack #2 (Hygiene Kit) has already been claimed.");
        }
        this.pack2Claimed = true;
        this.pack2ClaimTimestamp = timestamp;
    }

    public String getVulnerabilitySummary() {
        StringBuilder parts = new StringBuilder();
        if (infantsCount > 0) parts.append("Has Infant (").append(infantsCount).append(")");
        if (seniorsCount > 0) {
            if (parts.length() > 0) parts.append(", ");
            parts.append("Has Senior (").append(seniorsCount).append(")");
        }
        if (pwdsCount > 0) {
            if (parts.length() > 0) parts.append(", ");
            parts.append("Has PWD (").append(pwdsCount).append(")");
        }
        return (parts.length() == 0) ? "None" : parts.toString();
    }

    public String formatPack1Status() {
        if (!pack1Claimed) return "[X] Pack #1 (Food Packs & Water): NOT YET CLAIMED";
        return "[ ] Pack #1 (Food Packs & Water): ALREADY CLAIMED (" + pack1ClaimTimestamp + ")";
    }

    public String formatPack2Status() {
        if (!pack2Claimed) return "[X] Pack #2 (Hygiene Kit): NOT YET CLAIMED";
        return "[ ] Pack #2 (Hygiene Kit): ALREADY CLAIMED (" + pack2ClaimTimestamp + ")";
    }
}