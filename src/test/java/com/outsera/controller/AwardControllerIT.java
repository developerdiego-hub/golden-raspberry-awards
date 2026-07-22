package com.outsera.controller;

import com.outsera.repository.MovieRepository;
import com.outsera.service.DataLoaderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AwardControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataLoaderService dataLoaderService;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setup() {
        dataLoaderService.loadData();
    }

    @Test
    void shouldReturnExpectedProducerAwardIntervalsFromDefaultCsv() throws Exception {
        final String expectedJson = new String(
                Objects.requireNonNull(getClass().getClassLoader()
                                .getResourceAsStream("expected-award-intervals.json"))
                        .readAllBytes(),
                StandardCharsets.UTF_8);

        mockMvc.perform(get("/api/awards/intervals"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    @Test
    void shouldReturnNotFoundWhenDatabaseIsEmpty() throws Exception {
        movieRepository.deleteAll();

        mockMvc.perform(get("/api/awards/intervals"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("No winning film was found in the database."));
    }
}
