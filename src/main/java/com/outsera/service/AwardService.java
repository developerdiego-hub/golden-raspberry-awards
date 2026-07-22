package com.outsera.service;

import com.outsera.dto.IntervalResponseDto;
import com.outsera.dto.ProducerIntervalDto;
import com.outsera.exception.DataProcessingException;
import com.outsera.exception.NoDataFoundException;
import com.outsera.model.Movie;
import com.outsera.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AwardService {

    private final MovieRepository repository;

    public AwardService(final MovieRepository repository) {
        this.repository = repository;
    }

    public IntervalResponseDto getProducerWinIntervals() {
        final List<Movie> winningMovies = repository.findByWinnerTrueOrderByReleaseYearAsc();

        if (winningMovies.isEmpty()) {
            throw new NoDataFoundException("No winning film was found in the database.");
        }

        try {
            return calculateIntervalsInSinglePass(winningMovies);
        } catch (Exception e) {
            throw new DataProcessingException("Failed to process prize ranges due to inconsistent data.", e);
        }
    }

    private IntervalResponseDto calculateIntervalsInSinglePass(final List<Movie> movies) {
        final Map<String, Integer> lastWinMap = new HashMap<>();

        int minInterval = Integer.MAX_VALUE;
        int maxInterval = Integer.MIN_VALUE;

        final List<ProducerIntervalDto> minList = new ArrayList<>();
        final List<ProducerIntervalDto> maxList = new ArrayList<>();

        for (final Movie movie : movies) {
            final int currentYear = movie.getReleaseYear();
            final List<String> producers = parseProducers(movie.getProducers());

            for (final String producer : producers) {
                final Integer previousYear = lastWinMap.get(producer);

                if (previousYear != null) {
                    final int interval = currentYear - previousYear;

                    if (interval > 0) {
                        final ProducerIntervalDto dto = new ProducerIntervalDto(producer, interval, previousYear, currentYear);

                        if (interval < minInterval) {
                            minInterval = interval;
                            minList.clear();
                        }

                        if (interval == minInterval) {
                            minList.add(dto);
                        }

                        if (interval > maxInterval) {
                            maxInterval = interval;
                            maxList.clear();
                        }

                        if (interval == maxInterval) {
                            maxList.add(dto);
                        }
                    }
                }

                lastWinMap.put(producer, currentYear);
            }
        }

        minList.sort(Comparator.comparing(ProducerIntervalDto::producer));
        maxList.sort(Comparator.comparing(ProducerIntervalDto::producer));

        return new IntervalResponseDto(
                minList.isEmpty() ? List.of() : minList,
                maxList.isEmpty() ? List.of() : maxList
        );
    }

    private List<String> parseProducers(final String producersField) {
        if (producersField == null || producersField.isBlank()) {
            return List.of();
        }

        final String[] split = producersField.replace(", and ", ", ")
                .replace(" and ", ", ")
                .split(",");

        final List<String> validProducers = new ArrayList<>();
        for (final String name : split) {
            final String trimmed = name.trim();

            if (!trimmed.isEmpty()) {
                validProducers.add(trimmed);
            }
        }
        return validProducers;
    }
}
