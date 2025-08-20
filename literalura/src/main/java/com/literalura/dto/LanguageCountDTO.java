package com.literalura.dto;

public record LanguageCountDTO(String language, Long count) {
    @Override
    public String toString() {
        return "🗣️ " + language + ": " + count + " libro" + (count != 1 ? "s" : "");
    }
}