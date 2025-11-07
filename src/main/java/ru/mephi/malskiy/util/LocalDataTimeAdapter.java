package ru.mephi.malskiy.util;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class LocalDataTimeAdapter
        implements
            JsonSerializer<LocalDateTime>,
            JsonDeserializer<LocalDateTime> {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public LocalDateTime deserialize(
            JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext)
            throws JsonParseException {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return null;
        }

        return LocalDateTime.parse(jsonElement.getAsString(), ISO);
    }

    @Override
    public JsonElement serialize(
            LocalDateTime localDateTime, Type type, JsonSerializationContext jsonSerializationContext) {
        return new JsonPrimitive(localDateTime == null ? null : ISO.format(localDateTime));
    }
}
