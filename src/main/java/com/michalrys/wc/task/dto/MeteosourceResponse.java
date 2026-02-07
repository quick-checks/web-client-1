package com.michalrys.wc.task.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MeteosourceResponse(Hourly hourly) {
}
