package com.club.signup.config;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.format.DateTimeFormatter;

/**
 * Jackson 时间序列化配置
 * <p>
 * application.yml 中的 spring.jackson.date-format 只对 java.util.Date 生效，
 * 本项目实体统一使用 LocalDateTime，因此在此显式指定格式，
 * 避免接口返回 "2026-12-04T10:25:04" 这种带 T 的 ISO 字符串。
 * <p>
 * 统一格式：日期时间 yyyy-MM-dd HH:mm:ss，日期 yyyy-MM-dd，时间 HH:mm:ss
 * （序列化与反序列化保持一致，前端直接回传同格式字符串即可）
 */
@Configuration
public class JacksonConfig {

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String TIME_PATTERN = "HH:mm:ss";

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        DateTimeFormatter dateTime = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);
        DateTimeFormatter date = DateTimeFormatter.ofPattern(DATE_PATTERN);
        DateTimeFormatter time = DateTimeFormatter.ofPattern(TIME_PATTERN);

        return builder -> {
            builder.serializers(
                    new LocalDateTimeSerializer(dateTime),
                    new LocalDateSerializer(date),
                    new LocalTimeSerializer(time));
            builder.deserializers(
                    new LocalDateTimeDeserializer(dateTime),
                    new LocalDateDeserializer(date),
                    new LocalTimeDeserializer(time));
        };
    }
}
