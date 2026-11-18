package com.nicholaswalsh.canadaweathercollection.service;

import com.nicholaswalsh.canadaweathercollection.dto.ObservationDto;
import com.nicholaswalsh.canadaweathercollection.dto.StationDto;
import com.nicholaswalsh.canadaweathercollection.model.Observation;
import com.nicholaswalsh.canadaweathercollection.model.ObservationId;
import com.nicholaswalsh.canadaweathercollection.model.Station;
import com.nicholaswalsh.canadaweathercollection.repository.ObservationRepository;
import com.nicholaswalsh.canadaweathercollection.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WeatherQueryServiceTest {

    @Mock
    private StationRepository stationRepository;

    @Mock
    private ObservationRepository observationRepository;

    @Captor
    ArgumentCaptor<Pageable> pageableArgumentCaptor;

    WeatherQueryService weatherQueryService;

    @BeforeEach
    public void setUp() {
        weatherQueryService = new WeatherQueryService(stationRepository, observationRepository);
    }

    @Test
    void stationsMappedToDTOsTest() {
        Station station = new Station();
        station.setStationID("6159123");
        station.setStationName("UXBRIDGE WEST");
        station.setLatitude(44.098248);
        station.setLongitude(-79.163552);

        List<Station> stationList = new ArrayList<>();
        stationList.add(station);

        when(stationRepository.findAll()).thenReturn(stationList);

        List<StationDto> stationDTOList = weatherQueryService.listAllStations();
        StationDto stationDto = stationDTOList.getFirst();

        assertEquals(station.getStationID(), stationDto.id());
        assertEquals(station.getStationName(), stationDto.name());
        assertEquals(station.getLatitude(), stationDto.latitude());
        assertEquals(station.getLongitude(), stationDto.longitude());
    }

    @Test
    void unknownStationTest() {
        when(stationRepository.existsById("nope")).thenReturn(false);
        ResponseStatusException rse = assertThrows(ResponseStatusException.class,
                () -> weatherQueryService.recentObservationsForStation("nope", 10));
        assertEquals(HttpStatus.NOT_FOUND, rse.getStatusCode());
        verifyNoInteractions(observationRepository);
    }

    @Test
    void limitIsLowTest() {
        when(stationRepository.existsById(eq("6159123"))).thenReturn(true);
        weatherQueryService.recentObservationsForStation("6159123", 0);

        verify(observationRepository).findByObsIdStationIDOrderByObsIdObsDateTimeDesc(eq("6159123"),
                pageableArgumentCaptor.capture());

        assertEquals(1, pageableArgumentCaptor.getValue().getPageSize());
    }

    @Test
    void limitIsHighTest() {
        when(stationRepository.existsById(eq("6159123"))).thenReturn(true);
        weatherQueryService.recentObservationsForStation("6159123", 501);

        verify(observationRepository).findByObsIdStationIDOrderByObsIdObsDateTimeDesc(eq("6159123"),
                pageableArgumentCaptor.capture());

        assertEquals(500, pageableArgumentCaptor.getValue().getPageSize());
    }

    @Test
    void observationsMappedToDTOsTest() {
        Station station = new Station();
        station.setStationID("6159123");
        station.setStationName("UXBRIDGE WEST");
        station.setLatitude(44.098248);
        station.setLongitude(-79.163552);

        Instant instant = Instant.parse("2026-09-16T00:00:00.000Z");
        ObservationId observationId = new ObservationId("6159123", instant);

        Observation observation = new Observation();
        observation.setStation(station);
        observation.setObsId(observationId);
        observation.setAvgWindSpeed(7.9);
        observation.setHumidity(80.0);
        observation.setTemperature(17.7);

        Observation observation2 = new Observation();
        observation2.setStation(station);
        observation2.setObsId(observationId);
        observation2.setAvgWindSpeed(7.9);
        observation2.setHumidity(80.0);
        observation2.setTemperature(null);

        when(stationRepository.existsById("6159123")).thenReturn(true);
        when(observationRepository.findByObsIdStationIDOrderByObsIdObsDateTimeDesc(eq("6159123"),
                any(Pageable.class))).thenReturn(List.of(observation, observation2));

        List<ObservationDto> observationDTOs =
                weatherQueryService.recentObservationsForStation("6159123", 10);
        ObservationDto observationDto = observationDTOs.get(0);
        ObservationDto observationDto2 = observationDTOs.get(1);

        assertEquals(instant, observationDto.observedAt());
        assertEquals(observation.getAvgWindSpeed(), observationDto.averageWindSpeed());
        assertEquals(observation.getHumidity(), observationDto.humidity());
        assertEquals(observation.getTemperature(), observationDto.temperature());

        assertEquals(instant, observationDto2.observedAt());
        assertEquals(observation2.getAvgWindSpeed(), observationDto2.averageWindSpeed());
        assertEquals(observation2.getHumidity(), observationDto2.humidity());
        assertEquals(observation2.getTemperature(), observationDto2.temperature());
    }
}
