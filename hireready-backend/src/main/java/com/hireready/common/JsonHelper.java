package com.hireready.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Helper for safe JSON serialization/deserialization of MySQL/H2 JSON columns.
 * Handles both raw JSON values (MySQL) and JSON-stringified values (H2 JSON column).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JsonHelper {

    private final ObjectMapper objectMapper;

    public String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize JSON value: {}", ex.getMessage());
            return null;
        }
    }

    public List<String> toStringList(String json) {
        JsonNode node = unwrap(json);
        if (node == null || !node.isArray()) {
            return Collections.emptyList();
        }
        return objectMapper.convertValue(node, new TypeReference<>() {});
    }

    public List<Integer> toIntList(String json) {
        JsonNode node = unwrap(json);
        if (node == null || !node.isArray()) {
            return Collections.emptyList();
        }
        return objectMapper.convertValue(node, new TypeReference<>() {});
    }

    public Object toObject(String json) {
        JsonNode node = unwrap(json);
        if (node == null || node.isNull()) {
            return null;
        }
        return objectMapper.convertValue(node, Object.class);
    }

    private JsonNode unwrap(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            if (node != null && node.isTextual()) {
                String inner = node.asText();
                if ((inner.startsWith("[") && inner.endsWith("]"))
                        || (inner.startsWith("{") && inner.endsWith("}"))) {
                    return objectMapper.readTree(inner);
                }
            }
            return node;
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse JSON value: {}", ex.getMessage());
            return null;
        }
    }
}
