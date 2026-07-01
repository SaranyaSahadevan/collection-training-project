package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CsvImportService {

    public ImportResult importAnimals(Path inputPath) {

        log.info("Starting import from {}", inputPath);

        List<Animal> allAnimals = new ArrayList<>();
        int skippedRows = 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        try {
            List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);

            for (int i = 1; i < lines.size(); i++) {

                String line = lines.get(i);
                String[] parts = line.split(",");

                if (parts.length != 5) {
                    log.warn("Row {} skipped: malformed row -> {}", i + 1, line);
                    skippedRows++;
                    continue;
                }

                String name = parts[0].trim();
                String species = parts[1].trim();

                if (name.isBlank() || species.isBlank()) {
                    log.warn("Row {} skipped: missing name/species -> {}", i + 1, line);
                    skippedRows++;
                    continue;
                }

                Integer age = null;

                if (!parts[2].trim().isBlank()) {
                    try {
                        age = Integer.parseInt(parts[2].trim());
                    } catch (NumberFormatException e) {
                        log.warn("Row {} skipped: invalid age -> {}", i + 1, line);
                        skippedRows++;
                        continue;
                    }
                }

                String vaccinatedValue = parts[3].trim();

                if (!vaccinatedValue.equalsIgnoreCase("true")
                        && !vaccinatedValue.equalsIgnoreCase("false")) {
                    log.warn("Row {} skipped: invalid vaccinated value -> {}", i + 1, line);
                    skippedRows++;
                    continue;
                }

                boolean vaccinated = Boolean.parseBoolean(vaccinatedValue);

                try {
                    LocalDate intakeDate = LocalDate.parse(parts[4].trim(), formatter);

                    allAnimals.add(new Animal(
                            name,
                            species,
                            age,
                            vaccinated,
                            intakeDate
                    ));

                } catch (Exception e) {
                    log.warn("Row {} skipped: invalid date -> {}", i + 1, line);
                    skippedRows++;
                }
            }

        } catch (IOException e) {
            log.error("Failed to read file {}", inputPath, e);
        }

        return new ImportResult(allAnimals, skippedRows);
    }
}