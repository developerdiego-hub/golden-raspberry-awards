package com.outsera.controller;

import com.outsera.repository.MovieRepository;
import com.outsera.service.DataLoaderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AwardControllerIT {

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
    public void shouldGetProducerAwardIntervalsSuccessfully() throws Exception {
        mockMvc.perform(get("/api/awards/intervals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min").exists())
                .andExpect(jsonPath("$.max").exists())
                .andExpect(jsonPath("$.min").isArray())
                .andExpect(jsonPath("$.max").isArray())
                .andExpect(jsonPath("$.min[0].interval").exists())
                .andExpect(jsonPath("$.max[0].interval").exists());
    }

    @Test
    public void shouldReturnNotFoundWhenDatabaseIsEmpty() throws Exception {
        movieRepository.deleteAll();

        mockMvc.perform(get("/api/awards/intervals")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No winning film was found in the database."));
    }
}
