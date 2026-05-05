package data;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CSVDataLoader {

    public static List<DataLoader.TrainingSample> loadData(String filePath) throws Exception {
        List<DataLoader.TrainingSample> samples = new ArrayList<>();

        String csvFile = "Data.csv";
        if (!new java.io.File(csvFile).exists()) {
            csvFile = "src/Data.csv";
        }

        System.out.println("Loading CSV from: " + new java.io.File(csvFile).getAbsolutePath());

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean firstLine = true;
            int count = 0;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] values = line.split(",");
                if (values.length >= 4) {
                    double soilMoisture = Double.parseDouble(values[0].trim());
                    double lastWatered = Double.parseDouble(values[1].trim());
                    double plantType = Double.parseDouble(values[2].trim());
                    int needsWater = Integer.parseInt(values[3].trim());

                    samples.add(new DataLoader.TrainingSample(soilMoisture, lastWatered, plantType, needsWater));
                    count++;
                }
            }

            System.out.println("Loaded " + count + " samples from CSV");
        }

        return samples;
    }
}