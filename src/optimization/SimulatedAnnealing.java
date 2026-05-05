package optimization;

import model.Plant;
import java.util.*;

public class SimulatedAnnealing {

    public static class Result {
        public List<Integer> bestSequence;
        public double bestCost;
        public List<Double> costHistory;

        public Result(List<Integer> bestSequence, double bestCost, List<Double> costHistory) {
            this.bestSequence = bestSequence;
            this.bestCost = bestCost;
            this.costHistory = costHistory;
        }
    }

    public static Result optimize(List<Plant> allPlants, List<Integer> plantsToWater,
                                  double initialTemp, double coolingRate,
                                  int maxIterations, double missedPenalty,
                                  double extraPenalty) {

        if (plantsToWater.isEmpty()) {
            return new Result(new ArrayList<>(), 0.0, new ArrayList<>());
        }

        // Random initial sequence
        List<Integer> currentSequence = new ArrayList<>(plantsToWater);
        Collections.shuffle(currentSequence);

        double currentCost = calculateCost(currentSequence, allPlants, plantsToWater,
                missedPenalty, extraPenalty);

        List<Integer> bestSequence = new ArrayList<>(currentSequence);
        double bestCost = currentCost;
        List<Double> costHistory = new ArrayList<>();

        double temperature = initialTemp;

        for (int iteration = 0; iteration < maxIterations; iteration++) {
            // Generate neighbor by swapping two random positions
            List<Integer> newSequence = new ArrayList<>(currentSequence);
            int i = (int) (Math.random() * newSequence.size());
            int j = (int) (Math.random() * newSequence.size());
            Collections.swap(newSequence, i, j);

            double newCost = calculateCost(newSequence, allPlants, plantsToWater,
                    missedPenalty, extraPenalty);
            double delta = newCost - currentCost;

            // Acceptance criteria
            if (delta < 0 || Math.random() < Math.exp(-delta / temperature)) {
                currentSequence = newSequence;
                currentCost = newCost;

                if (currentCost < bestCost) {
                    bestSequence = new ArrayList<>(currentSequence);
                    bestCost = currentCost;
                }
            }

            costHistory.add(currentCost);
            temperature *= coolingRate;
        }

        return new Result(bestSequence, bestCost, costHistory);
    }

    private static double calculateCost(List<Integer> sequence, List<Plant> allPlants,
                                        List<Integer> plantsToWater, double missedPenalty,
                                        double extraPenalty) {
        Set<Integer> sequenceSet = new HashSet<>(sequence);

        // Count missed plants (need water but not in sequence)
        int missed = 0;
        for (int plantId : plantsToWater) {
            if (!sequenceSet.contains(plantId)) {
                missed++;
            }
        }

        // Count extra watered (in sequence but don't need water)
        int extra = 0;
        for (int plantId : sequence) {
            Plant plant = allPlants.get(plantId);
            if (!plant.needsWater()) {
                extra++;
            }
        }

        // Calculate total distance
        double totalDistance = 0.0;
        for (int i = 0; i < sequence.size() - 1; i++) {
            Plant p1 = allPlants.get(sequence.get(i));
            Plant p2 = allPlants.get(sequence.get(i + 1));
            totalDistance += Plant.distance(p1, p2);
        }

        return missed * missedPenalty + extra * extraPenalty + totalDistance;
    }
}