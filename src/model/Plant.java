package model;

public class Plant {
    private int id;
    private double x;
    private double y;
    private double soilMoisture;
    private double lastWatered;
    private int plantType; // 0=cactus, 1=flower, 2=herb
    private boolean needsWater; // Predicted by perceptron

    public Plant(int id, double x, double y, double soilMoisture,
                 double lastWatered, int plantType) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.soilMoisture = soilMoisture;
        this.lastWatered = lastWatered;
        this.plantType = plantType;
        this.needsWater = false;
    }

    // Getters
    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSoilMoisture() { return soilMoisture; }
    public double getLastWatered() { return lastWatered; }
    public int getPlantType() { return plantType; }
    public boolean needsWater() { return needsWater; }

    // Setters
    public void setNeedsWater(boolean needsWater) { this.needsWater = needsWater; }

    public double[] getFeatures() {
        return new double[]{soilMoisture, lastWatered, plantType};
    }

    public static double distance(Plant a, Plant b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public String getPlantTypeString() {
        switch (plantType) {
            case 0: return "Cactus";
            case 1: return "Flower";
            case 2: return "Herb";
            default: return "Unknown";
        }
    }
}