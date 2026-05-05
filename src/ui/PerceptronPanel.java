package ui;

import model.Perceptron;
import data.DataLoader;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PerceptronPanel extends JPanel {
    private MainFrame parent;
    private JTextArea outputArea;
    private JProgressBar progressBar;
    private JLabel accuracyLabel;
    private JButton trainButton;

    public PerceptronPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBorder(new javax.swing.border.TitledBorder("Perceptron Training"));

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());

        trainButton = new JButton("Train Perceptron");
        trainButton.addActionListener(e -> trainPerceptron());
        controlPanel.add(trainButton);

        JButton testButton = new JButton("Test Single Plant");
        testButton.addActionListener(e -> testSinglePlant());
        controlPanel.add(testButton);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        controlPanel.add(progressBar);

        accuracyLabel = new JLabel("Accuracy: Not trained yet");
        controlPanel.add(accuracyLabel);

        add(controlPanel, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void trainPerceptron() {
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // Step 1: Loading data
                    publish("========================================\n");
                    publish("STARTING PERCEPTRON TRAINING\n");
                    publish("========================================\n\n");

                    publish("[1/5] Loading data from Data.xlsx...\n");
                    publish("Searching for Data.xlsx in project directories...\n");
                    publish("Current working directory: " + System.getProperty("user.dir") + "\n\n");

                    List<DataLoader.TrainingSample> allSamples = null;

                    try {
                        allSamples = DataLoader.loadData("Data.xlsx");
                    } catch (Exception e) {
                        publish("ERROR: " + e.getMessage() + "\n");
                        e.printStackTrace();
                        publish("\nPlease ensure Data.xlsx is in the project root folder.\n");
                        publish("Copy Data.xlsx to: " + System.getProperty("user.dir") + "\n");
                        throw e;
                    }

                    if (allSamples == null || allSamples.isEmpty()) {
                        publish("\nERROR: No data loaded from Data.xlsx!\n");
                        publish("Please check the file format. Expected columns: soil_moisture, last_watered, plant_type, needs_water\n");
                        return null;
                    }

                    publish(String.format("✓ Successfully loaded %d samples from Data.xlsx\n\n", allSamples.size()));

                    // Show first few samples for verification
                    publish("First 3 samples for verification:\n");
                    for (int i = 0; i < Math.min(3, allSamples.size()); i++) {
                        DataLoader.TrainingSample sample = allSamples.get(i);
                        publish(String.format("  Sample %d: moisture=%.0f, lastWatered=%.0f, type=%.0f, needsWater=%d\n",
                                i+1, sample.soilMoisture, sample.lastWatered, sample.plantType, sample.needsWater));
                    }
                    publish("\n");

                    // Step 2: Split data
                    publish("[2/5] Splitting data into training and validation sets...\n");
                    java.util.List<DataLoader.TrainingSample> training = new java.util.ArrayList<>();
                    java.util.List<DataLoader.TrainingSample> validation = new java.util.ArrayList<>();
                    DataLoader.splitData(allSamples, training, validation, 0.8);

                    publish(String.format("✓ Training set: %d samples (80%%)\n", training.size()));
                    publish(String.format("✓ Validation set: %d samples (20%%)\n\n", validation.size()));

                    // Step 3: Create and train perceptron
                    publish("[3/5] Creating Perceptron model...\n");
                    Perceptron perceptron = new Perceptron(3, 0.1);
                    publish("✓ Perceptron created with 3 input features\n");
                    publish("  - Soil Moisture\n");
                    publish("  - Last Watered\n");
                    publish("  - Plant Type (0=Cactus, 1=Flower, 2=Herb)\n\n");

                    publish("[4/5] Training Perceptron for 100 epochs...\n");
                    publish("----------------------------------------\n");
                    publish("Epoch\tTraining Acc\tValidation Acc\n");
                    publish("----------------------------------------\n");

                    // Train with progress updates
                    for (int epoch = 0; epoch < 100; epoch++) {
                        // Train one epoch at a time to show progress
                        java.util.List<DataLoader.TrainingSample> singleEpochTraining = new java.util.ArrayList<>(training);
                        java.util.List<DataLoader.TrainingSample> singleEpochValidation = new java.util.ArrayList<>(validation);
                        perceptron.train(singleEpochTraining, singleEpochValidation, 1);

                        // Update progress
                        int progress = (epoch + 1);
                        setProgress(progress);
                        progressBar.setValue(progress);

                        // Show progress every 10 epochs
                        if (epoch % 10 == 0 || epoch == 99) {
                            double trainAcc = perceptron.getAccuracy(training);
                            double valAcc = perceptron.getAccuracy(validation);
                            publish(String.format("%d\t\t%.2f%%\t\t%.2f%%\n",
                                    epoch, trainAcc * 100, valAcc * 100));

                            // Force UI update
                            outputArea.setCaretPosition(outputArea.getDocument().getLength());
                        }
                    }

                    publish("----------------------------------------\n");
                    publish("✓ Training complete!\n\n");

                    parent.setPerceptron(perceptron);

                    // Step 5: Show results
                    publish("[5/5] Calculating final results...\n\n");

                    double finalTrainAcc = perceptron.getAccuracy(training);
                    double finalValAcc = perceptron.getAccuracy(validation);

                    publish("========================================\n");
                    publish("FINAL RESULTS\n");
                    publish("========================================\n\n");
                    publish(String.format("Training Accuracy: %.2f%% (%d/%d correct)\n",
                            finalTrainAcc * 100,
                            (int)(finalTrainAcc * training.size()),
                            training.size()));
                    publish(String.format("Validation Accuracy: %.2f%% (%d/%d correct)\n",
                            finalValAcc * 100,
                            (int)(finalValAcc * validation.size()),
                            validation.size()));
                    publish("\n");

                    // Confusion Matrix
                    int[][] confusion = perceptron.getConfusionMatrix(validation);
                    publish("Confusion Matrix (Validation Set):\n");
                    publish("=============================\n");
                    publish("                 Predicted\n");
                    publish("                 No    Yes\n");
                    publish(String.format("Actual No      %3d   %3d\n", confusion[0][0], confusion[0][1]));
                    publish(String.format("Actual Yes     %3d   %3d\n", confusion[1][0], confusion[1][1]));
                    publish("\n");

                    // Calculate metrics
                    double precision = confusion[1][1] / (double)(confusion[1][1] + confusion[0][1]);
                    double recall = confusion[1][1] / (double)(confusion[1][1] + confusion[1][0]);
                    double f1 = 2 * (precision * recall) / (precision + recall);

                    publish("Performance Metrics:\n");
                    publish("-------------------\n");
                    publish(String.format("Precision: %.2f%%\n", precision * 100));
                    publish(String.format("Recall: %.2f%%\n", recall * 100));
                    publish(String.format("F1-Score: %.2f%%\n", f1 * 100));
                    publish("\n");

                    // Final Weights
                    publish("Learned Weights:\n");
                    publish("----------------\n");
                    double[] weights = perceptron.getWeights();
                    publish(String.format("Soil Moisture weight: %.4f\n", weights[0]));
                    publish(String.format("Last Watered weight: %.4f\n", weights[1]));
                    publish(String.format("Plant Type weight: %.4f\n", weights[2]));
                    publish(String.format("Bias term: %.4f\n", perceptron.getBias()));
                    publish("\n");

                    publish("Interpretation:\n");
                    publish("----------------\n");
                    if (weights[0] < 0) {
                        publish("• Higher soil moisture → LESS likely to need water\n");
                    } else {
                        publish("• Higher soil moisture → MORE likely to need water\n");
                    }
                    if (weights[1] > 0) {
                        publish("• More hours since last watering → MORE likely to need water\n");
                    } else {
                        publish("• More hours since last watering → LESS likely to need water\n");
                    }
                    publish("\n");

                    publish("========================================\n");
                    publish("TRAINING COMPLETE! You can now:\n");
                    publish("1. Test individual plants using 'Test Single Plant'\n");
                    publish("2. Add plants to the garden\n");
                    publish("3. Run Simulated Annealing optimization\n");
                    publish("========================================\n");

                    SwingUtilities.invokeLater(() -> {
                        accuracyLabel.setText(String.format("Accuracy: %.2f%%", finalValAcc * 100));
                        parent.refreshAll();
                        JOptionPane.showMessageDialog(PerceptronPanel.this,
                                String.format("Training Complete!\n\nValidation Accuracy: %.2f%%\nYou can now add plants and run optimization.", finalValAcc * 100),
                                "Training Success", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (Exception e) {
                    publish("\n❌ FATAL ERROR: " + e.getMessage() + "\n");
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(PerceptronPanel.this,
                                "Training failed: " + e.getMessage() + "\n\nCheck the console for details.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                for (String chunk : chunks) {
                    outputArea.append(chunk);
                    System.out.print(chunk); // Also print to console for debugging
                }
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
            }

            @Override
            protected void done() {
                trainButton.setEnabled(true);
                progressBar.setValue(100);
            }
        };

        trainButton.setEnabled(false);
        outputArea.setText("");
        progressBar.setValue(0);
        worker.execute();
    }

    private void testSinglePlant() {
        if (parent.getPerceptron() == null) {
            JOptionPane.showMessageDialog(this,
                    "Please train the perceptron first!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JPanel panel = new JPanel(new GridLayout(4, 2));
        JTextField moistureField = new JTextField();
        JTextField lastWateredField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Cactus", "Flower", "Herb"});

        panel.add(new JLabel("Soil Moisture (0-100):"));
        panel.add(moistureField);
        panel.add(new JLabel("Last Watered (0-48 hrs):"));
        panel.add(lastWateredField);
        panel.add(new JLabel("Plant Type:"));
        panel.add(typeCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Test Plant",
                JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double moisture = Double.parseDouble(moistureField.getText());
                double lastWatered = Double.parseDouble(lastWateredField.getText());
                int type = typeCombo.getSelectedIndex();

                double[] features = {moisture, lastWatered, type};
                int prediction = parent.getPerceptron().predict(features);

                String message = String.format(
                        "Plant Analysis:\n\n" +
                                "Soil Moisture: %.1f\n" +
                                "Last Watered: %.1f hours\n" +
                                "Plant Type: %s\n\n" +
                                "Prediction: %s WATER",
                        moisture, lastWatered, typeCombo.getSelectedItem(),
                        prediction == 1 ? "NEEDS" : "DOES NOT NEED"
                );

                JOptionPane.showMessageDialog(this, message, "Prediction Result",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        // Refresh any dynamic content if needed
    }
}