package ui;

import javax.swing.*;
import java.awt.*;
import model.Plant;
import model.Perceptron;
import java.util.List;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private GardenPanel gardenPanel;
    private PerceptronPanel perceptronPanel;
    private SAPanel saPanel;
    private List<Plant> plants;
    private Perceptron perceptron;

    public MainFrame() {
        setTitle("Smart Plant Watering Scheduler");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLayout(new BorderLayout());

        plants = new ArrayList<>();

        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();

        // Garden Panel
        gardenPanel = new GardenPanel(this);
        tabbedPane.addTab("Garden", gardenPanel);

        // Perceptron Panel
        perceptronPanel = new PerceptronPanel(this);
        tabbedPane.addTab("Perceptron Training", perceptronPanel);

        // SA Panel
        saPanel = new SAPanel(this);
        tabbedPane.addTab("Route Optimization", saPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        setLocationRelativeTo(null);
    }

    public void addPlant(Plant plant) {
        plants.add(plant);
        gardenPanel.refresh();
    }

    public List<Plant> getPlants() {
        return plants;
    }

    public void setPerceptron(Perceptron p) {
        this.perceptron = p;
    }

    public Perceptron getPerceptron() {
        return perceptron;
    }

    public void refreshAll() {
        gardenPanel.refresh();
        perceptronPanel.refresh();
        saPanel.refresh();
    }
}