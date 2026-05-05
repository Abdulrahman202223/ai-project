package ui;

import model.Plant;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.border.TitledBorder;

public class GardenPanel extends JPanel {
    private MainFrame parent;
    private JPanel drawingPanel;
    private JPanel controlPanel;
    private List<Integer> wateringSequence;

    public GardenPanel(MainFrame parent) {
        this.parent = parent;
        this.wateringSequence = new java.util.ArrayList<>();
        setLayout(new BorderLayout());
        setBorder(new TitledBorder("Garden Layout"));

        // Drawing panel
        drawingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGarden(g);
            }
        };
        drawingPanel.setBackground(new Color(34, 139, 34)); // Forest green
        drawingPanel.setPreferredSize(new Dimension(600, 500));

        // Control panel
        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(new TitledBorder("Add New Plant"));

        JTextField xField = new JTextField(5);
        JTextField yField = new JTextField(5);
        JTextField moistureField = new JTextField(5);
        JTextField lastWateredField = new JTextField(5);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Cactus", "Flower", "Herb"});

        JButton addButton = new JButton("Add Plant");
        addButton.addActionListener(e -> {
            try {
                double x = Double.parseDouble(xField.getText());
                double y = Double.parseDouble(yField.getText());
                double moisture = Double.parseDouble(moistureField.getText());
                double lastWatered = Double.parseDouble(lastWateredField.getText());
                int type = typeCombo.getSelectedIndex();

                int id = parent.getPlants().size();
                Plant plant = new Plant(id, x, y, moisture, lastWatered, type);

                // Predict using perceptron if available
                if (parent.getPerceptron() != null) {
                    int prediction = parent.getPerceptron().predict(plant.getFeatures());
                    plant.setNeedsWater(prediction == 1);
                }

                parent.addPlant(plant);
                refresh();

                xField.setText("");
                yField.setText("");
                moistureField.setText("");
                lastWateredField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(GardenPanel.this,
                        "Please enter valid numbers", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        controlPanel.add(new JLabel("X Coordinate:"));
        controlPanel.add(xField);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(new JLabel("Y Coordinate:"));
        controlPanel.add(yField);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(new JLabel("Soil Moisture (0-100):"));
        controlPanel.add(moistureField);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(new JLabel("Last Watered (0-48 hrs):"));
        controlPanel.add(lastWateredField);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(new JLabel("Plant Type:"));
        controlPanel.add(typeCombo);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(addButton);

        JButton clearButton = new JButton("Clear All Plants");
        clearButton.addActionListener(e -> {
            parent.getPlants().clear();
            refresh();
        });
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(clearButton);

        add(drawingPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);

        // Mouse listener for clicking on plants
        drawingPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handlePlantClick(e.getX(), e.getY());
            }
        });
    }

    private void drawGarden(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        List<Plant> plants = parent.getPlants();

        // Draw grid lines
        g2d.setColor(new Color(50, 200, 50));
        for (int i = 0; i <= drawingPanel.getWidth(); i += 50) {
            g2d.drawLine(i, 0, i, drawingPanel.getHeight());
            g2d.drawLine(0, i, drawingPanel.getWidth(), i);
        }

        // Draw plants
        for (Plant plant : plants) {
            int x = (int) plant.getX();
            int y = (int) plant.getY();

            // Color based on needs water
            if (plant.needsWater()) {
                g2d.setColor(Color.RED);
            } else {
                g2d.setColor(Color.GREEN);
            }

            g2d.fillOval(x - 10, y - 10, 20, 20);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(x - 10, y - 10, 20, 20);
            g2d.drawString(String.valueOf(plant.getId()), x - 5, y + 5);
        }

        // Draw watering sequence if exists
        if (wateringSequence != null && wateringSequence.size() > 1) {
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2));

            for (int i = 0; i < wateringSequence.size() - 1; i++) {
                Plant p1 = plants.get(wateringSequence.get(i));
                Plant p2 = plants.get(wateringSequence.get(i + 1));
                g2d.drawLine((int) p1.getX(), (int) p1.getY(),
                        (int) p2.getX(), (int) p2.getY());
            }
        }
    }

    private void handlePlantClick(int mouseX, int mouseY) {
        List<Plant> plants = parent.getPlants();
        for (Plant plant : plants) {
            int x = (int) plant.getX();
            int y = (int) plant.getY();
            if (Math.abs(mouseX - x) <= 10 && Math.abs(mouseY - y) <= 10) {
                String message = String.format(
                        "Plant ID: %d\nType: %s\nSoil Moisture: %.1f\nLast Watered: %.1f hrs\nNeeds Water: %s",
                        plant.getId(),
                        plant.getPlantTypeString(),
                        plant.getSoilMoisture(),
                        plant.getLastWatered(),
                        plant.needsWater() ? "YES" : "NO"
                );
                JOptionPane.showMessageDialog(this, message, "Plant Details",
                        JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
    }

    public void setWateringSequence(List<Integer> sequence) {
        this.wateringSequence = sequence;
        drawingPanel.repaint();
    }

    public void refresh() {
        drawingPanel.repaint();
    }
}