package com.nicholaswalsh.canadaweathercollection.controller;

import com.nicholaswalsh.canadaweathercollection.dto.ObservationDto;
import com.nicholaswalsh.canadaweathercollection.dto.StationDto;
import com.nicholaswalsh.canadaweathercollection.service.WeatherQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WeatherController {

    private final WeatherQueryService weatherQueryService;

    public WeatherController(WeatherQueryService weatherQueryService) {
        this.weatherQueryService = weatherQueryService;
    }

    @GetMapping("/stations")
    public List<StationDto> listAllStations() {
        List<StationDto> stationDtos = weatherQueryService.listAllStations();
        return stationDtos;
    }

    @GetMapping("/stations/{id}/observations")
    public List<ObservationDto> recentObservationsForStation(@PathVariable final String id,
                                                @RequestParam(defaultValue = "50") final int limit) {
        List<ObservationDto> observationDtos = weatherQueryService.recentObservationsForStation(id, limit);
        return observationDtos;
    }
}
