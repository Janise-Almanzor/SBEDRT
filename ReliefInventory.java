public class ReliefInventory {
    private int foodPacksRemaining;
    private int hygieneKitsRemaining;

    public ReliefInventory(int foodPacksRemaining, int hygieneKitsRemaining) throws InvalidDataException {
        if (foodPacksRemaining < 0 || hygieneKitsRemaining < 0) {
            throw new InvalidDataException("Inventory counts cannot be negative.");
        }
        this.foodPacksRemaining = foodPacksRemaining;
        this.hygieneKitsRemaining = hygieneKitsRemaining;
    }

    public int getFoodPacksRemaining() {
        return foodPacksRemaining;
    }

    public int getHygieneKitsRemaining() {
        return hygieneKitsRemaining;
    }

    public void addFoodPacks(int amount) throws InvalidDataException {
        if (amount <= 0) {
            throw new InvalidDataException("Restock amount must be greater than zero.");
        }
        this.foodPacksRemaining += amount;
    }

    public void addHygieneKits(int amount) throws InvalidDataException {
        if (amount <= 0) {
            throw new InvalidDataException("Restock amount must be greater than zero.");
        }
        this.hygieneKitsRemaining += amount;
    }

    public int distributeFoodPack() throws InvalidDataException {
        if (foodPacksRemaining <= 0) {
            throw new InvalidDataException("No food packs remaining in inventory.");
        }
        int previous = foodPacksRemaining;
        foodPacksRemaining--;
        return previous;
    }

    public int distributeHygieneKit() throws InvalidDataException {
        if (hygieneKitsRemaining <= 0) {
            throw new InvalidDataException("No hygiene kits remaining in inventory.");
        }
        int previous = hygieneKitsRemaining;
        hygieneKitsRemaining--;
        return previous;
    }
}