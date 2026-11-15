package com.nicholaswalsh.canadaweathercollection.dto;

import java.time.Instant;

public record ObservationDto (Instant observedAt, Double temperature, Double humidity, Double averageWindSpeed) {

}
