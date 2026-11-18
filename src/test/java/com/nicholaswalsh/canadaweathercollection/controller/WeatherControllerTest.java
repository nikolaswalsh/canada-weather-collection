package com.nicholaswalsh.canadaweathercollection.controller;

import com.nicholaswalsh.canadaweathercollection.dto.ObservationDto;
import com.nicholaswalsh.canadaweathercollection.dto.StationDto;
import com.nicholaswalsh.canadaweathercollection.service.WeatherQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
public class WeatherControllerTest {

    @MockitoBean
    WeatherQueryService weatherQueryService;

    @Autowired
    MockMvc mockMvc;

    @Test
    void stationListTest() throws Exception {
        when(weatherQueryService.listAllStations()).thenReturn(List.of(
                new StationDto("6159123", "UXBRIDGE WEST", 44.098248, -79.163552)));

        mockMvc.perform(get("/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("6159123"))
                .andExpect(jsonPath("$[0].name").value("UXBRIDGE WEST"))
                .andExpect(jsonPath("$[0].latitude").value(44.098248))
                .andExpect(jsonPath("$[0].longitude").value(-79.163552));
    }

    @Test
    void observationDefaultLimitTest() throws Exception {
        Instant instant = Instant.parse("2026-09-16T00:00:00.000Z");

        when(weatherQueryService.recentObservationsForStation("6159123", 50)).thenReturn(List.of(
                new ObservationDto(instant, 17.7, 80.0, 7.9)));

        mockMvc.perform(get("/stations/6159123/observations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].observedAt").value("2026-09-16T00:00:00Z"))
                .andExpect(jsonPath("$[0].temperature").value(17.7))
                .andExpect(jsonPath("$[0].humidity").value(80.0))
                .andExpect(jsonPath("$[0].averageWindSpeed").value(7.9));
    }

    @Test
    void observationExplicitLimitTest() throws Exception {
        mockMvc.perform(get("/stations/6159123/observations?limit=5"));

        verify(weatherQueryService).recentObservationsForStation("6159123", 5);
    }

    @Test
    void unknownStationTest() throws Exception {
        when(weatherQueryService.recentObservationsForStation("nope", 50))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/stations/nope/observations")).andExpect(status().isNotFound());
    }
}
