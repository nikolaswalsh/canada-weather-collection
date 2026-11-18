package com.nicholaswalsh.canadaweathercollection.service;

import com.nicholaswalsh.canadaweathercollection.dto.ObservationDto;
import com.nicholaswalsh.canadaweathercollection.dto.StationDto;
import com.nicholaswalsh.canadaweathercollection.model.Observation;
import com.nicholaswalsh.canadaweathercollection.model.Station;
import com.nicholaswalsh.canadaweathercollection.repository.ObservationRepository;
import com.nicholaswalsh.canadaweathercollection.repository.StationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class WeatherQueryService {

    private final StationRepository stationRepository;

    private final ObservationRepository observationRepository;

    public WeatherQueryService (StationRepository stationRepository, ObservationRepository observationRepository) {
        this.stationRepository = stationRepository;
        this.observationRepository = observationRepository;
    }

    public List<StationDto> listAllStations() {
        List<StationDto> stationDtos = new ArrayList<>();
        List<Station> stations = stationRepository.findAll();
        for (Station station : stations) {
            StationDto stationDto = new StationDto(station.getStationID(), station.getStationName(),
                    station.getLatitude(), station.getLongitude());
            stationDtos.add(stationDto);
        }
        return stationDtos;
    }

    public List<ObservationDto> recentObservationsForStation(final String stationID, final int limit) {
        if (!stationRepository.existsById(stationID)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        List<ObservationDto> observationDtos = new ArrayList<>();
        int clampedLimit = Math.clamp(limit, 1, 500);
        PageRequest pageRequest = PageRequest.of(0, clampedLimit);
        List<Observation> observations =
                observationRepository.findByObsIdStationIDOrderByObsIdObsDateTimeDesc(stationID, pageRequest);
        for (Observation observation : observations) {
            ObservationDto observationDto = new ObservationDto(observation.getObsId().getObsDateTime(),
                    observation.getTemperature(), observation.getHumidity(), observation.getAvgWindSpeed());
            observationDtos.add(observationDto);
        }
        return observationDtos;
    }
}
