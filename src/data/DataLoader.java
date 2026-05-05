package data;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    public static class TrainingSample {
        public double soilMoisture;
        public double lastWatered;
        public double plantType;
        public int needsWater;

        public TrainingSample(double soilMoisture, double lastWatered,
                              double plantType, int needsWater) {
            this.soilMoisture = soilMoisture;
            this.lastWatered = lastWatered;
            this.plantType = plantType;
            this.needsWater = needsWater;
        }

        public double[] getFeatures() {
            return new double[]{soilMoisture, lastWatered, plantType};
        }
    }

    public static List<TrainingSample> loadData(String filePath) throws Exception {
        System.out.println("=== Starting to load Data.xlsx ===");
        List<TrainingSample> samples = new ArrayList<>();

        // Find the file
        File excelFile = new File(System.getProperty("user.dir"), "Data.xlsx");
        if (!excelFile.exists()) {
            excelFile = new File("Data.xlsx");
        }

        if (!excelFile.exists()) {
            throw new Exception("Data.xlsx not found at: " + excelFile.getAbsolutePath());
        }

        System.out.println("Loading from: " + excelFile.getAbsolutePath());
        System.out.println("File size: " + excelFile.length() + " bytes");

        // Try with try-with-resources to ensure proper closing
        FileInputStream fis = null;
        Workbook workbook = null;

        try {
            fis = new FileInputStream(excelFile);
            System.out.println("FileInputStream opened successfully");

            // Create workbook
            workbook = WorkbookFactory.create(fis);
            System.out.println("Workbook created successfully: " + workbook.getClass().getSimpleName());

            Sheet sheet = workbook.getSheetAt(0);
            System.out.println("Sheet name: " + sheet.getSheetName());
            System.out.println("Sheet rows: " + sheet.getPhysicalNumberOfRows());

            boolean firstRow = true;
            int rowCount = 0;
            int errorCount = 0;

            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false;
                    System.out.println("Skipping header row");
                    continue;
                }

                try {
                    // Check if row is empty
                    if (row.getCell(0) == null || row.getCell(1) == null ||
                            row.getCell(2) == null || row.getCell(3) == null) {
                        errorCount++;
                        continue;
                    }

                    double soilMoisture = row.getCell(0).getNumericCellValue();
                    double lastWatered = row.getCell(1).getNumericCellValue();
                    double plantType = row.getCell(2).getNumericCellValue();
                    int needsWater = (int) row.getCell(3).getNumericCellValue();

                    samples.add(new TrainingSample(soilMoisture, lastWatered, plantType, needsWater));
                    rowCount++;

                    if (rowCount % 20 == 0) {
                        System.out.println("Loaded " + rowCount + " samples...");
                    }

                } catch (Exception e) {
                    errorCount++;
                    System.err.println("Error on row " + (rowCount + 1) + ": " + e.getMessage());
                }
            }

            System.out.println("=== Loading Complete ===");
            System.out.println("Successfully loaded: " + samples.size() + " samples");
            System.out.println("Errors encountered: " + errorCount);

            if (samples.isEmpty()) {
                throw new Exception("No valid data rows found in Data.xlsx");
            }

        } catch (Exception e) {
            System.err.println("Excel reading error: " + e.getMessage());
            e.printStackTrace();
            throw new Exception("Failed to read Excel file: " + e.getMessage());
        } finally {
            // Close resources
            if (workbook != null) {
                try { workbook.close(); } catch (Exception e) {}
            }
            if (fis != null) {
                try { fis.close(); } catch (Exception e) {}
            }
        }

        return samples;
    }

    public static void splitData(List<TrainingSample> allSamples,
                                 List<TrainingSample> training,
                                 List<TrainingSample> validation,
                                 double trainRatio) {
        java.util.Collections.shuffle(allSamples);
        int trainSize = (int) (allSamples.size() * trainRatio);

        System.out.println("Splitting data: " + trainSize + " training, " +
                (allSamples.size() - trainSize) + " validation");

        for (int i = 0; i < allSamples.size(); i++) {
            if (i < trainSize) {
                training.add(allSamples.get(i));
            } else {
                validation.add(allSamples.get(i));
            }
        }
    }
}