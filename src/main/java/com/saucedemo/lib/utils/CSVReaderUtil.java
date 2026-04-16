package com.saucedemo.lib.utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVReaderUtil {

    public static List<String[]> readCSV(String filePath) throws IOException, CsvValidationException {
        List<String[]> records = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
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
