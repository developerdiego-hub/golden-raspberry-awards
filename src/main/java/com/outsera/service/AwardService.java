package com.outsera.service;

import com.outsera.dto.IntervalResponseDto;
import com.outsera.dto.ProducerIntervalDto;
import com.outsera.exception.DataProcessingException;
import com.outsera.exception.NoDataFoundException;
import com.outsera.model.Movie;
import com.outsera.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
public class AwardService {

    private final MovieRepository repository;

    public AwardService(MovieRepository repository) {
        this.repository = repository;
    }

    public IntervalResponseDto getProducerWinIntervals() {
        List<Movie> winningMovies = repository.findByWinnerTrueOrderByReleaseYearAsc();

        if (winningMovies.isEmpty()) {
            throw new NoDataFoundException("No winning film was found in the database.");
        }

        try {
            Map<String, List<Integer>> producerWins = groupWinsByProducer(winningMovies);
            List<ProducerIntervalDto> allIntervals = calculateAllIntervals(producerWins);

            if (allIntervals.isEmpty()) {
                return new IntervalResponseDto(List.of(), List.of());
            }

            return buildIntervalResponse(allIntervals);

        } catch (Exception e) {
            throw new DataProcessingException("Failed to process prize ranges due to inconsistent data.", e);
        }
    }

    private Map<String, List<Integer>> groupWinsByProducer(List<Movie> movies) {
        Map<String, List<Integer>> producerWins = new HashMap<>();

        for (Movie movie : movies) {
            parseProducers(movie.getProducers()).forEach(producer ->
                    producerWins.computeIfAbsent(producer, k -> new ArrayList<>())
                            .add(movie.getReleaseYear())
            );
        }
        return producerWins;
    }

    private List<String> parseProducers(String producersField) {
        if (producersField == null || producersField.isBlank()) {
            return List.of();
        }

        return Arrays.stream(producersField.replace(", and ", ", ").replace(" and ", ", ").split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
    }

    private List<ProducerIntervalDto> calculateAllIntervals(Map<String, List<Integer>> producerWins) {
        return producerWins.entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .flatMap(entry -> {
                    String producer = entry.getKey();
                    List<Integer> sortedYears = entry.getValue().stream().distinct().sorted().toList();

                    return IntStream.range(1, sortedYears.size())
                            .mapToObj(i -> {
                                int prevWin = sortedYears.get(i - 1);
                                int currentWin = sortedYears.get(i);
                                return new ProducerIntervalDto(producer, currentWin - prevWin, prevWin, currentWin);
                            });
                })
                .filter(dto -> dto.interval() > 0)
                .toList();
    }

    private IntervalResponseDto buildIntervalResponse(List<ProducerIntervalDto> intervals) {
        int minInterval = intervals.stream().mapToInt(ProducerIntervalDto::interval).min().orElse(0);
        int maxInterval = intervals.stream().mapToInt(ProducerIntervalDto::interval).max().orElse(0);

        List<ProducerIntervalDto> minList = intervals.stream()
                .filter(i -> i.interval() == minInterval)
                .sorted(Comparator.comparing(ProducerIntervalDto::producer))
                .toList();

        List<ProducerIntervalDto> maxList = intervals.stream()
                .filter(i -> i.interval() == maxInterval)
                .sorted(Comparator.comparing(ProducerIntervalDto::producer))
                .toList();

        return new IntervalResponseDto(minList, maxList);
    }
}
