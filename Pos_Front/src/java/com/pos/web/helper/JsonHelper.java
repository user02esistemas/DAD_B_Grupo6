package com.pos.web.helper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Helper para serializar respuestas JSON.
 * Registra un TypeAdapter para LocalDateTime para evitar problemas de
 * reflexion en JDK 16+ (los modulos java.time estan cerrados por defecto).
 */
public final class JsonHelper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
                    return new JsonPrimitive(src.format(DATE_FORMATTER));
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    return LocalDateTime.parse(json.getAsString(), DATE_FORMATTER);
                }
            })
            .create();

    private JsonHelper() {}

    public static String toJson(Object obj) {
        return GSON.toJson(obj);
    }

    public static void enviarJson(HttpServletResponse response, Object obj) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.write(GSON.toJson(obj));
        }
    }

    public static void enviarJson(HttpServletResponse response, int status, Object obj) throws IOException {
        response.setStatus(status);
        enviarJson(response, obj);
    }

    public static void enviarError(HttpServletResponse response, int status, String mensaje) throws IOException {
        enviarJson(response, status, new Respuesta(false, mensaje));
    }

    public static void enviarOk(HttpServletResponse response, Object data) throws IOException {
        enviarJson(response, new Respuesta(true, "OK", data));
    }

    public static class Respuesta {
        public boolean success;
        public String message;
        public Object data;

        public Respuesta(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public Respuesta(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
    }
}