package com.example.terratrack;

import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class CsvPlantRepository {
    private static final String HEADER =
            "plant_id,user_id,care_id,nickname,placement,light_exposure,date_added,notes,photo_path";
    private final Path file;

    CsvPlantRepository(Path directory) {
        file = directory.toAbsolutePath().resolve("plants.csv");
    }

    List<Plant> load() throws IOException {
        if (Files.notExists(file)) {
            Files.createDirectories(file.getParent());
            try (InputStream seed = CsvPlantRepository.class.getResourceAsStream("plants.csv")) {
                if (seed == null) {
                    throw new IOException("The bundled plant data is missing.");
                }
                Files.copy(seed, file);
            }
        }

        List<Plant> plants = new ArrayList<>();
        try (PushbackReader reader = new PushbackReader(Files.newBufferedReader(file))) {
            List<String> header = readRow(reader);
            if (header == null || !HEADER.equals(String.join(",", header))) {
                throw new IOException("Unrecognized plants.csv header.");
            }
            List<String> row;
            while ((row = readRow(reader)) != null) {
                if (row.equals(List.of(""))) {
                    continue;
                }
                if (row.size() != 9) {
                    throw new IOException("Expected nine fields in each plant record.");
                }
                plants.add(new Plant(Integer.parseInt(row.get(0)), Integer.parseInt(row.get(1)),
                        row.get(2), row.get(3), row.get(4), row.get(5),
                        LocalDate.parse(row.get(6)), row.get(7), row.get(8)));
            }
        } catch (IllegalArgumentException | java.time.DateTimeException exception) {
            throw new IOException("Invalid plant ID or date in plants.csv.", exception);
        }
        return plants;
    }

    void save(List<Plant> plants) throws IOException {
        Path temporary = Files.createTempFile(file.getParent(), "plants-", ".csv");
        try {
            try (var writer = Files.newBufferedWriter(temporary)) {
                writer.write(HEADER);
                writer.newLine();
                for (Plant plant : plants) {
                    writer.write(row(Integer.toString(plant.id()), Integer.toString(plant.userId()),
                            plant.careId(), plant.nickname(), plant.placement(), plant.lightExposure(),
                            plant.dateAdded().toString(), plant.notes(), plant.photoPath()));
                    writer.newLine();
                }
            }
            // Keep the previous file intact until the replacement has been fully written.
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String row(String... fields) {
        return Arrays.stream(fields)
                .map(field -> "\"" + field.replace("\"", "\"\"") + "\"")
                .collect(Collectors.joining(","));
    }

    private static List<String> readRow(PushbackReader reader) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;
        int character;
        while ((character = reader.read()) != -1) {
            if (quoted) {
                if (character == '"') {
                    int next = reader.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        quoted = false;
                        closedQuote = true;
                        if (next != -1) {
                            reader.unread(next);
                        }
                    }
                } else {
                    field.append((char) character);
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closedQuote = false;
            } else if (character == '\n' || character == '\r') {
                if (character == '\r') {
                    int next = reader.read();
                    if (next != -1 && next != '\n') {
                        reader.unread(next);
                    }
                }
                fields.add(field.toString());
                return fields;
            } else if (character == '"' && field.isEmpty() && !closedQuote) {
                quoted = true;
            } else {
                if (closedQuote || character == '"') {
                    throw new IOException("Malformed quoted field in plants.csv.");
                }
                field.append((char) character);
            }
        }
        if (quoted) {
            throw new IOException("Unclosed quoted field in plants.csv.");
        }
        if (fields.isEmpty() && field.isEmpty() && !closedQuote) {
            return null;
        }
        fields.add(field.toString());
        return fields;
    }
}
