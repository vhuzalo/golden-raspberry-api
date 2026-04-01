package com.vagnerhuzalo.goldenraspberry.api.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vagnerhuzalo.goldenraspberry.api.domain.Movie;
import com.vagnerhuzalo.goldenraspberry.api.domain.Producer;
import com.vagnerhuzalo.goldenraspberry.api.exception.CsvImportException;
import com.vagnerhuzalo.goldenraspberry.api.repository.MovieRepository;
import com.vagnerhuzalo.goldenraspberry.api.repository.ProducerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CsvMovieImportService {

    private static final Pattern PRODUCER_SEPARATOR = Pattern.compile("\\s*(?:,|\\band\\b)\\s*");

    private final MovieRepository movieRepository;
    private final ProducerRepository producerRepository;

    @Transactional
    public void importCsv(Resource resource) {
        if (movieRepository.count() > 0) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = CSVFormat.DEFAULT.builder()
                 .setHeader()
                 .setSkipHeaderRecord(true)
                 .setDelimiter(';')
                 .setTrim(true)
                 .get()
                 .parse(reader)) {

            int lineNumber = 1;
            for (CSVRecord record : parser) {
                movieRepository.save(buildMovie(record, ++lineNumber));
            }
        } catch (IOException exception) {
            throw new CsvImportException("Failed to read CSV file.", exception);
        }
    }

    private Movie buildMovie(CSVRecord record, int lineNumber) {
        Movie movie = new Movie(
            parseYear(required(record, "year", lineNumber), lineNumber),
            required(record, "title", lineNumber),
            required(record, "studios", lineNumber),
            parseWinner(optional(record, "winner"), lineNumber)
        );

        for (String producerName : parseProducerNames(required(record, "producers", lineNumber), lineNumber)) {
            Producer producer = producerRepository.findByName(producerName)
                .orElseGet(() -> producerRepository.save(new Producer(producerName)));
            movie.addProducer(producer);
        }

        return movie;
    }

    private String required(CSVRecord record, String column, int lineNumber) {
        String value = optional(record, column);
        if (value.isEmpty()) {
            throw new CsvImportException("Line " + lineNumber + " has blank required field '" + column + "'.");
        }
        return value;
    }

    private String optional(CSVRecord record, String column) {
        try {
            return Optional.ofNullable(record.get(column)).orElse("").trim();
        } catch (IllegalArgumentException exception) {
            throw new CsvImportException("CSV is missing required column '" + column + "'.", exception);
        }
    }

    private int parseYear(String value, int lineNumber) {
        try {
            int year = Integer.parseInt(value);
            if (year < 1888 || year > 3000) {
                throw new CsvImportException("Line " + lineNumber + " has invalid year '" + value + "'.");
            }
            return year;
        } catch (NumberFormatException exception) {
            throw new CsvImportException("Line " + lineNumber + " has non-numeric year '" + value + "'.", exception);
        }
    }

    private boolean parseWinner(String value, int lineNumber) {
        if (value.isEmpty()) {
            return false;
        }
        if ("yes".equalsIgnoreCase(value)) {
            return true;
        }
        throw new CsvImportException("Line " + lineNumber + " has invalid winner value '" + value + "'.");
    }

    private Set<String> parseProducerNames(String value, int lineNumber) {
        Set<String> names = new LinkedHashSet<>();
        for (String rawName : PRODUCER_SEPARATOR.split(value.trim())) {
            String name = rawName.trim().replaceAll("\\s+", " ");
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        if (names.isEmpty()) {
            throw new CsvImportException("Line " + lineNumber + " does not contain any valid producer name.");
        }
        return names;
    }
}