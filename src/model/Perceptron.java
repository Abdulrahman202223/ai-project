package model;

import data.DataLoader;
import java.util.List;

public class Perceptron {
    private double[] weights;
    private double bias;
    private double learningRate;
    private List<Double> trainingHistory;
    private List<Double> validationHistory;

    public Perceptron(int inputSize, double learningRate) {
        this.weights = new double[inputSize];
        this.bias = 0.0;
        this.learningRate = learningRate;
        this.trainingHistory = new java.util.ArrayList<>();
        this.validationHistory = new java.util.ArrayList<>();

        // Initialize weights with small random values
        for (int i = 0; i < weights.length; i++) {
            weights[i] = (Math.random() - 0.5) * 0.1;
        }

        System.out.println("Perceptron initialized with:");
        System.out.println("  - Input size: " + inputSize);
        System.out.println("  - Learning rate: " + learningRate);
        System.out.println("  - Initial weights: " + java.util.Arrays.toString(weights));
        System.out.println("  - Initial bias: " + bias);
    }

    public int predict(double[] features) {
        double sum = bias;
        for (int i = 0; i < weights.length; i++) {
            sum += weights[i] * features[i];
        }
        return sum >= 0 ? 1 : 0;
    }

    public void train(List<DataLoader.TrainingSample> trainingData,
                      List<DataLoader.TrainingSample> validationData,
                      int epochs) {

        System.out.println("\n=== Starting Perceptron Training ===");
        System.out.println("Training samples: " + trainingData.size());
        System.out.println("Validation samples: " + validationData.size());
        System.out.println("Total epochs: " + epochs);
        System.out.println("Learning rate: " + learningRate);
        System.out.println("=====================================\n");

        for (int epoch = 0; epoch < epochs; epoch++) {
            // Training phase
            int correct = 0;
            int updates = 0;

            for (DataLoader.TrainingSample sample : trainingData) {
                double[] features = sample.getFeatures();
                int prediction = predict(features);
                int actual = sample.needsWater;
                int error = actual - prediction;

                if (error != 0) {
                    updates++;
                    // Update weights
                    for (int i = 0; i < weights.length; i++) {
                        weights[i] += learningRate * error * features[i];
                    }
                    bias += learningRate * error;
                }

                if (prediction == actual) correct++;
            }

            double trainAccuracy = (double) correct / trainingData.size();
            trainingHistory.add(trainAccuracy);

            // Validation phase
            int valCorrect = 0;
            for (DataLoader.TrainingSample sample : validationData) {
                int prediction = predict(sample.getFeatures());
                if (prediction == sample.needsWater) valCorrect++;
            }
            double valAccuracy = (double) valCorrect / validationData.size();
            validationHistory.add(valAccuracy);

            // Print progress every 10 epochs or first/last epoch
            if (epoch == 0 || epoch == epochs-1 || (epoch + 1) % 10 == 0) {
                System.out.printf("Epoch %3d: Train Acc = %6.2f%% (%d/%d), Val Acc = %6.2f%% (%d/%d), Updates = %d\n",
                        epoch,
                        trainAccuracy * 100, correct, trainingData.size(),
                        valAccuracy * 100, valCorrect, validationData.size(),
                        updates);
            }

            // Early stopping if perfect accuracy achieved
            if (trainAccuracy == 1.0 && valAccuracy == 1.0) {
                System.out.println("\n✓ Perfect accuracy achieved! Stopping early at epoch " + epoch);
                break;
            }
        }

        System.out.println("\n=== Training Complete ===");
        System.out.println("Final training accuracy: " + (getAccuracy(trainingData) * 100) + "%");
        System.out.println("Final validation accuracy: " + (getAccuracy(validationData) * 100) + "%");
        System.out.println("Final weights: " + java.util.Arrays.toString(weights));
        System.out.println("Final bias: " + bias);
        System.out.println("========================\n");
    }

    public double getAccuracy(List<DataLoader.TrainingSample> data) {
        if (data.isEmpty()) return 0.0;
        int correct = 0;
        for (DataLoader.TrainingSample sample : data) {
            if (predict(sample.getFeatures()) == sample.needsWater) {
                correct++;
            }
        }
        return (double) correct / data.size();
    }

    public int[][] getConfusionMatrix(List<DataLoader.TrainingSample> data) {
        int[][] matrix = new int[2][2]; // [actual][predicted]
        for (DataLoader.TrainingSample sample : data) {
            int actual = sample.needsWater;
            int predicted = predict(sample.getFeatures());
            matrix[actual][predicted]++;
        }
        return matrix;
    }

    public List<Double> getTrainingHistory() { return trainingHistory; }
    public List<Double> getValidationHistory() { return validationHistory; }
    public double[] getWeights() { return weights; }
    public double getBias() { return bias; }
}