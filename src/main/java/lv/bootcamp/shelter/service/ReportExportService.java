package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportExportService {

    public void writeReport(Path outputPath, ShelterReportData reportData) {

        try {
            Files.createDirectories(outputPath.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {

                writer.write("Shelter Upload Report");
                writer.newLine();
                writer.write("Generated: " + LocalDate.now());
                writer.newLine();
                writer.newLine();

                writer.write("Total Imported: " + reportData.importResult().allAnimals().size());
                writer.newLine();
                writer.write("Total Skipped: " + reportData.importResult().skippedRows());
                writer.newLine();
                writer.newLine();

                writer.write("Unique Species:");
                writer.newLine();

                for (String species : reportData.uniqueSpecies()) {
                    writer.write("- " + species);
                    writer.newLine();
                }

                writer.newLine();
                writer.write("Per Species Report");
                writer.newLine();

                for (Map.Entry<String, List<Animal>> entry : reportData.animalsBySpecies().entrySet()) {

                    String species = entry.getKey();
                    List<Animal> animals = entry.getValue();

                    long vaccinated = reportData.vaccinatedCounts()
                            .getOrDefault(species, 0L);

                    writer.write(species);
                    writer.newLine();
                    writer.write("  Total: " + animals.size());
                    writer.newLine();
                    writer.write("  Vaccinated: " + vaccinated);
                    writer.newLine();

                    Animal oldest = reportData.oldestAnimals().get(species);

                    if (oldest != null) {
                        writer.write("  Oldest: "
                                + oldest.getName()
                                + " ("
                                + oldest.getAge()
                                + " years)");
                        writer.newLine();
                    }

                    writer.newLine();
                }

                writer.write("Needs Vet Input:");
                writer.newLine();

                if (reportData.animalsNeedingVetInput().isEmpty()) {
                    writer.write("None");
                } else {
                    writer.write(String.join(", ", reportData.animalsNeedingVetInput()));
                }

                writer.newLine();
            }

            System.out.println("Report created: " + outputPath.toAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}