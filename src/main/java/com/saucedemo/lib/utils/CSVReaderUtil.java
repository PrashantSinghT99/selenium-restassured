package com.saucedemo.lib.utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CSVReaderUtil {

    public static List<String[]> readCSV(String filePath) throws IOException, CsvValidationException {
        List<String[]> records = new ArrayList<>();
        try (CSVReader reader = new CSVReader(Files.newBufferedReader(
                Path.of(filePath), StandardCharsets.UTF_8))) {
            String[] line;
            while ((line = reader.readNext()) != null) {
                records.add(line);
            }
        }
        return records;
    }

    public static String[][] readCSVAsArray(String filePath) throws IOException, CsvValidationException {
        List<String[]> records = readCSV(filePath);
        return records.toArray(new String[0][]);
    }
}
