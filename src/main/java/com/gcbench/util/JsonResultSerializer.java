package com.gcbench.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gcbench.model.BenchmarkResult;

public final class JsonResultSerializer {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private JsonResultSerializer() {
    }

    public static String serialize(BenchmarkResult result) {
        try {
            return MAPPER.writeValueAsString(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize benchmark result", e);
        }
    }

    public static BenchmarkResult deserialize(String json) {
        try {
            return MAPPER.readValue(json, BenchmarkResult.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize benchmark result: " + json, e);
        }
    }
}
