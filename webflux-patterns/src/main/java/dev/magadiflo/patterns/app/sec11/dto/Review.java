package dev.magadiflo.patterns.app.sec11.dto;

public record Review(Integer id,
                     String user,
                     Integer rating,
                     String comment) {
}
