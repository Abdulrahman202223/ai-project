package ui;

import model.Plant;
import optimization.SimulatedAnnealing;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.border.TitledBorder;

public class SAPanel extends JPanel {
    private MainFrame parent;
    private JTextArea outputArea;
    private JTextField tempField;
    private JTextField coolingField;
    private JTextField iterationsField;
    private JTextField missedPenaltyField;
    private JTextField extraPenaltyField;
    private JButton optimizeButton;
    private JTextArea sequenceArea;

    public SAPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBorder(new TitledBorder("Simulated Annealing Optimization"));

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Parameters
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        controlPanel.add(new JLabel("Initial Temperature:"), gbc);
        gbc.gridx = 1;
        tempField = new JTextField("1000", 10);
        controlPanel.add(tempField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        controlPanel.add(new JLabel("Cooling Rate (0.9-0.999):"), gbc);
        gbc.gridx = 1;
        coolingField = new JTextField("0.995", 10);
        controlPanel.add(coolingField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        controlPanel.add(new JLabel("Max Iterations:"), gbc);
        gbc.gridx = 1;
        iterationsField = new JTextField("5000", 10);
        controlPanel.add(iterationsField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        controlPanel.add(new JLabel("Missed Plant Penalty:"), gbc);
        gbc.gridx = 1;
        missedPenaltyField = new JTextField("100", 10);
        controlPanel.add(missedPenaltyField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        controlPanel.add(new JLabel("Extra Water Penalty:"), gbc);
        gbc.gridx = 1;
        extraPenaltyField = new JTextField("50", 10);
        controlPanel.add(extraPenaltyField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        optimizeButton = new JButton("Run Optimization");
        optimizeButton.addActionListener(e -> runOptimization());
        controlPanel.add(optimizeButton, gbc);

        add(controlPanel, BorderLayout.NORTH);

        // Output area
        JPanel outputPanel = new JPanel(new GridLayout(1, 2));

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(new TitledBorder("Optimization Log"));

        sequenceArea = new JTextArea();
        sequenceArea.setEditable(false);
        sequenceArea.setFont(new Font("Monospaced", Font.BOLD, 12));
        JScrollPane seqScroll = new JScrollPane(sequenceArea);
        seqScroll.setBorder(new TitledBorder("Optimal Watering Sequence"));

        outputPanel.add(scrollPane);
        outputPanel.add(seqScroll);

        add(outputPanel, BorderLayout.CENTER);
    }

    private void runOptimization() {
        List<Plant> plants = parent.getPlants();
        if (plants.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please add plants to the garden first!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (parent.getPerceptron() == null) {
            JOptionPane.showMessageDialog(this,
                    "Please train the perceptron first to predict watering needs!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Update predictions for all plants
        for (Plant plant : plants) {
            int prediction = parent.getPerceptron().predict(plant.getFeatures());
            plant.setNeedsWater(prediction == 1);
        }

        // Get plants that need water
        List<Integer> plantsToWater = new ArrayList<>();
        for (Plant plant : plants) {
            if (plant.needsWater()) {
                plantsToWater.add(plant.getId());
            }
        }

        if (plantsToWater.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No plants need watering at this time!",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Parse parameters
        double initialTemp;
        double coolingRate;
        int maxIterations;
        double missedPenalty;
        double extraPenalty;

        try {
            initialTemp = Double.parseDouble(tempField.getText());
            coolingRate = Double.parseDouble(coolingField.getText());
            maxIterations = Integer.parseInt(iterationsField.getText());
            missedPenalty = Double.parseDouble(missedPenaltyField.getText());
            extraPenalty = Double.parseDouble(extraPenaltyField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid parameter values!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Run SA in background
        SwingWorker<SimulatedAnnealing.Result, String> worker =
                new SwingWorker<SimulatedAnnealing.Result, String>() {

                    @Override
                    protected SimulatedAnnealing.Result doInBackground() throws Exception {
                        publish("Starting Simulated Annealing Optimization...\n");
                        publish(String.format("Plants needing water: %d\n", plantsToWater.size()));
                        publish(String.format("Initial Temperature: %.2f\n", initialTemp));
                        publish(String.format("Cooling Rate: %.4f\n", coolingRate));
                        publish(String.format("Max Iterations: %d\n\n", maxIterations));

                        publish("Optimizing...\n");
                        SimulatedAnnealing.Result result = SimulatedAnnealing.optimize(
                                plants, plantsToWater, initialTemp, coolingRate,
                                maxIterations, missedPenalty, extraPenalty
                        );

                        publish("\nOptimization Complete!\n");
                        publish(String.format("Final Cost: %.2f\n", result.bestCost));
                        publish(String.format("Converged after %d iterations\n", result.costHistory.size()));

                        return result;
                    }

                    @Override
                    protected void process(java.util.List<String> chunks) {
                        for (String chunk : chunks) {
                            outputArea.append(chunk);
                        }
                        outputArea.setCaretPosition(outputArea.getDocument().getLength());
                    }

                    @Override
                    protected void done() {
                        try {
                            SimulatedAnnealing.Result result = get();

                            // Display sequence
                            StringBuilder seq = new StringBuilder();
                            seq.append("Optimal Watering Order:\n\n");
                            seq.append("Step\tPlant ID\tType\n");
                            seq.append("----\t--------\t----\n");

                            for (int i = 0; i < result.bestSequence.size(); i++) {
                                int plantId = result.bestSequence.get(i);
                                Plant plant = plants.get(plantId);
                                seq.append(String.format("%d\t%d\t\t%s\n",
                                        i + 1, plantId, plant.getPlantTypeString()));
                            }

                            seq.append("\n");
                            seq.append(String.format("Total Distance: %.2f units\n",
                                    calculateTotalDistance(result.bestSequence, plants)));
                            seq.append(String.format("Plants Watered: %d\n", result.bestSequence.size()));

                            int missed = countMissed(plants, result.bestSequence);
                            int extra = countExtra(plants, result.bestSequence);
                            seq.append(String.format("Missed (needed water): %d\n", missed));
                            seq.append(String.format("Extra Watered: %d\n", extra));
                            seq.append(String.format("Total Cost: %.2f\n", result.bestCost));

                            sequenceArea.setText(seq.toString());

                            // Update garden visualization
                            GardenPanel gardenPanel = (GardenPanel) ((JTabbedPane) getParent().getParent())
                                    .getComponentAt(0);
                            gardenPanel.setWateringSequence(result.bestSequence);

                            optimizeButton.setEnabled(true);

                        } catch (Exception e) {
                            e.printStackTrace();
                            JOptionPane.showMessageDialog(SAPanel.this,
                                    "Optimization failed: " + e.getMessage(),
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            optimizeButton.setEnabled(true);
                        }
                    }
                };

        optimizeButton.setEnabled(false);
        outputArea.setText("");
        sequenceArea.setText("");
        worker.execute();
    }

    private double calculateTotalDistance(List<Integer> sequence, List<Plant> plants) {
        double total = 0.0;
        for (int i = 0; i < sequence.size() - 1; i++) {
            Plant p1 = plants.get(sequence.get(i));
            Plant p2 = plants.get(sequence.get(i + 1));
            total += Plant.distance(p1, p2);
        }
        return total;
    }

    private int countMissed(List<Plant> plants, List<Integer> sequence) {
        java.util.Set<Integer> seqSet = new java.util.HashSet<>(sequence);
        int missed = 0;
        for (Plant plant : plants) {
            if (plant.needsWater() && !seqSet.contains(plant.getId())) {
                missed++;
            }
        }
        return missed;
    }

    private int countExtra(List<Plant> plants, List<Integer> sequence) {
        int extra = 0;
        for (int plantId : sequence) {
            if (!plants.get(plantId).needsWater()) {
                extra++;
            }
        }
        return extra;
    }

    public void refresh() {
        // Refresh if needed
    }
}