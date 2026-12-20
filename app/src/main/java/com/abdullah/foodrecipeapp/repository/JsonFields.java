package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Small helpers shared by the JSON mappers. */
final class JsonFields {

    private JsonFields() {
    }

    /**
     * Returns a field that must exist.
     *
     * @param o   the JSON object
     * @param key the field name
     * @return the field value
     * @throws StorageException if the field is missing or null
     */
    static JsonElement require(JsonObject o, String key) {
        JsonElement element = o.get(key);
        if (element == null || element.isJsonNull()) {
            throw new StorageException("Missing field: " + key);
        }
        return element;
    }
    /**
     * Returns a whole-number field that may be missing.
     *
     * @param o            the JSON object
     * @param key          the field name
     * @param defaultValue value to use if the field is missing
     * @return the number, or defaultValue
     */
    static int optionalInt(JsonObject o, String key, int defaultValue) {
        JsonElement element = o.get(key);
        return (element == null || element.isJsonNull()) ? defaultValue : element.getAsInt();
    }

    /**
     * Returns a text field that may be missing.
     *
     * @param o   the JSON object
     * @param key the field name
     * @return the text, or an empty string if the field is missing
     */
    static String optional(JsonObject o, String key) {
        JsonElement element = o.get(key);
        return (element == null || element.isJsonNull()) ? "" : element.getAsString();
    }
}