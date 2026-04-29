package com.office.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static final List<DateTimeFormatter> FORMATTERS = new ArrayList<>();
    
    static {
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        FORMATTERS.add(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        FORMATTERS.add(DateTimeFormatter.ISO_DATE_TIME);
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"));
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        FORMATTERS.add(DateTimeFormatter.ISO_INSTANT);
    }

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DEFAULT_FORMATTER));
            builder.deserializerByType(LocalDateTime.class, new CustomLocalDateTimeDeserializer());
        };
    }
    
    public static class CustomLocalDateTimeDeserializer extends LocalDateTimeDeserializer {
        
        private static final long serialVersionUID = 1L;
        
        public CustomLocalDateTimeDeserializer() {
            super(DEFAULT_FORMATTER);
        }
        
        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext context)
                throws IOException, JsonProcessingException {
            String text = parser.getText().trim();
            
            if (text == null || text.isEmpty()) {
                return null;
            }
            
            if (text.endsWith("Z")) {
                try {
                    Instant instant = Instant.parse(text);
                    return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                } catch (DateTimeParseException ignored) {
                }
            }
            
            for (DateTimeFormatter formatter : FORMATTERS) {
                try {
                    return LocalDateTime.parse(text, formatter);
                } catch (DateTimeParseException ignored) {
                }
            }
            
            throw new DateTimeParseException(
                "Cannot deserialize value of type `java.time.LocalDateTime` from String \"" + text + "\"",
                text, 0);
        }
    }
}
