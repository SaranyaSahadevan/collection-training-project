package lv.bootcamp.shelter;

import lv.bootcamp.shelter.service.CsvImportService;
import lv.bootcamp.shelter.service.ReportExportService;
import lv.bootcamp.shelter.service.ShelterAnalyticsService;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ShelterCsvApplication {

    public static void main(String[] args) throws IOException {

        Path inputPath = Path.of("src", "main", "resources", "data", "intake.csv");

        String reportName = "upload-report-"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + ".txt";

        Path outputPath = Path.of("output", reportName);
        Path processedFile = Path.of("output", "processed-files.txt");

        Files.createDirectories(processedFile.getParent());

        if (!Files.exists(processedFile)) {
            Files.createFile(processedFile);
        }

        List<String> processed = Files.readAllLines(processedFile, StandardCharsets.UTF_8);

        String fileName = inputPath.getFileName().toString();

        if (processed.contains(fileName)) {
            System.out.println("File already processed. Skipping...");
            return;
        }

        CsvImportService importService = new CsvImportService();
        ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
        ReportExportService reportExportService = new ReportExportService();

        ImportResult importResult = importService.importAnimals(inputPath);
        ShelterReportData reportData = analyticsService.buildReportData(importResult);

        reportExportService.writeReport(outputPath, reportData);

        processed.add(fileName);
        Files.write(processedFile, processed, StandardCharsets.UTF_8);

        System.out.println("Finished successfully.");
    }
}