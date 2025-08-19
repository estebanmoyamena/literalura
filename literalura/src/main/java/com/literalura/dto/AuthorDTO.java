package com.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthorDTO(
        String name,
        Integer birth_year,
        Integer death_year
) {
    public Integer birthYear() { return birth_year; }
    public Integer deathYear() { return death_year; }
}