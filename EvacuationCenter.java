public class EvacuationCenter implements CapacityAlertable {
    private int centerNumber;
    private String name;
    private int currentOccupancy;
    private int maxCapacity;
    private int seniors;
    private int infants;
    private int pwds;

    public EvacuationCenter(int centerNumber, String name, int currentOccupancy,
                            int maxCapacity, int seniors, int infants, int pwds)
            throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Center name cannot be empty.");
        }
        if (maxCapacity <= 0) {
            throw new InvalidDataException("Maximum capacity must be greater than zero.");
        }
        if (currentOccupancy < 0 || currentOccupancy > maxCapacity) {
            throw new InvalidDataException("Current occupancy must be between 0 and " + maxCapacity + ".");
        }
        if (seniors < 0 || infants < 0 || pwds < 0) {
            throw new InvalidDataException("Vulnerable counts cannot be negative.");
        }

        this.centerNumber = centerNumber;
        this.name = name.trim();
        this.currentOccupancy = currentOccupancy;
        this.maxCapacity = maxCapacity;
        this.seniors = seniors;
        this.infants = infants;
        this.pwds = pwds;
    }

    public int getCenterNumber() {
        return centerNumber;
    }

    public String getName() {
        return name;
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getAvailableSlots() {
        return Math.max(0, maxCapacity - currentOccupancy);
    }

    public int getSeniors() {
        return seniors;
    }

    public int getInfants() {
        return infants;
    }

    public int getPwds() {
        return pwds;
    }

    public int getOccupancyPercent() {
        return (int) Math.round((currentOccupancy * 100.0) / maxCapacity);
    }

    public void addEvacuees(int members, int addSeniors, int addInfants, int addPwds)
            throws InvalidDataException {
        if (members <= 0) {
            throw new InvalidDataException("Family member count must be greater than zero.");
        }
        if (currentOccupancy + members > maxCapacity) {
            throw new InvalidDataException("Center has reached or will exceed maximum capacity ("
                    + currentOccupancy + "/" + maxCapacity + ").");
        }
        if (addSeniors < 0 || addInfants < 0 || addPwds < 0) {
            throw new InvalidDataException("Vulnerable counts cannot be negative.");
        }
        if (addSeniors + addInfants + addPwds > members) {
            throw new InvalidDataException("Vulnerable members cannot exceed total family members.");
        }

        this.currentOccupancy += members;
        this.seniors += addSeniors;
        this.infants += addInfants;
        this.pwds += addPwds;
    }

    public void removeEvacuees(int members, int remSeniors, int remInfants, int remPwds) {
        if (members <= 0) {
            return;
        }
        this.currentOccupancy = Math.max(0, this.currentOccupancy - members);
        this.seniors = Math.max(0, this.seniors - Math.max(0, remSeniors));
        this.infants = Math.max(0, this.infants - Math.max(0, remInfants));
        this.pwds = Math.max(0, this.pwds - Math.max(0, remPwds));
    }

    @Override
    public String getCapacityStatus() {
        int pct = getOccupancyPercent();
        if (currentOccupancy >= maxCapacity || pct >= 100) {
            return "FULL (" + pct + "%)";
        } else if (pct >= 80) {
            return "NEAR CAPACITY (" + pct + "%)";
        }
        return "Normal";
    }

    @Override
    public String getAlertMessage() {
        int pct = getOccupancyPercent();
        if (currentOccupancy >= maxCapacity || pct >= 100) {
            return "ALERT: Center has reached maximum capacity! Redirect new evacuees.";
        } else if (pct >= 80) {
            return "ALERT: Center is nearing maximum capacity!";
        }
        return null;
    }

    public String formatVulnerableBreakdown() {
        String seniorLabel = (seniors == 1) ? "1 Senior" : seniors + " Seniors";
        String infantLabel = (infants == 1) ? "1 Infant" : infants + " Infants";
        String pwdLabel = (pwds == 1) ? "1 PWD" : pwds + " PWDs";
        return seniorLabel + ", " + infantLabel + ", " + pwdLabel;
    }

    public String formatMonitorBlock() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(centerNumber).append("] ").append(name).append("\n");
        sb.append("- Status: ").append(getCapacityStatus()).append("\n");
        sb.append("- Current Occupancy: ").append(currentOccupancy).append(" / ").append(maxCapacity).append(" persons\n");
        sb.append("- Vulnerable Breakdown: ").append(formatVulnerableBreakdown());
        String alert = getAlertMessage();
        if (alert != null) {
            sb.append("\n- ").append(alert);
        }
        return sb.toString();
    }
}