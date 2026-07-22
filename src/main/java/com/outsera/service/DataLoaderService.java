package com.outsera.service;

import com.outsera.exception.DataProcessingException;
import com.outsera.model.Movie;
import com.outsera.repository.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@Service
public class DataLoaderService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoaderService.class);
    private static final String CSV_FILE_PATH = "movielist.csv";
    private static final String CSV_DELIMITER = ";";

    private final MovieRepository repository;

    public DataLoaderService(final MovieRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        loadData();
    }

    @Transactional
    public void loadData() {
        log.info("Cleaning database and starting data load from: {}", CSV_FILE_PATH);
        repository.deleteAll();

        final ClassPathResource resource = new ClassPathResource(CSV_FILE_PATH);

        try (final BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            final List<Movie> movies = reader.lines()
                    .skip(1)
                    .map(this::parseLineToMovie)
                    .filter(Objects::nonNull)
                    .toList();

            repository.saveAll(movies);
            log.info("Data loading completed. {} movies imported.", movies.size());

        } catch (IOException e) {
            log.error("Critical I/O error when opening the CSV file.", e);
            throw new DataProcessingException("Unable to access the import CSV file.", e);
        }
    }

    private Movie parseLineToMovie(final String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        final String[] columns = line.split(CSV_DELIMITER, -1);

        if (columns.length < 4) {
            return null;
        }

        try {
            final Movie movie = new Movie();
            movie.setReleaseYear(Integer.parseInt(columns[0].trim()));
            movie.setTitle(columns[1].trim());
            movie.setStudios(columns[2].trim());
            movie.setProducers(columns[3].trim());

            final boolean isWinner = columns.length > 4 && "yes".equalsIgnoreCase(columns[4].trim());
            movie.setWinner(isWinner);

            return movie;
        } catch (NumberFormatException e) {
            log.warn("Skipping invalid line: {}", line);
            return null;
        }
    }
}
