package com.weatherapi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weatherapi.model.WeatherData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${visual.crossing.api.key}")
    private String apiKey;

    @Value("${visual.crossing.api.url}")
    private String apiUrl;

    private static final int CACHE_EXPIRATION_SECONDS = 43200; // 12 hours

    public WeatherService(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.restTemplate = new RestTemplate();
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public WeatherData getWeather(String city) {
        String cacheKey = "weather:" + city;

        // Try to get from cache first
        WeatherData cachedData = getFromCache(cacheKey);
        if (cachedData != null) {
            return cachedData;
        }

        // Fetch from API
        WeatherData weatherData = fetchFromApi(city);

        // Cache the result
        cacheWeatherData(cacheKey, weatherData);

        return weatherData;
    }

    private WeatherData getFromCache(String key) {
        try {
            String json = (String) redisTemplate.opsForValue().get(key);
            if (json != null) {
                return objectMapper.readValue(json, WeatherData.class);
            }
        } catch (Exception e) {
            // Log error and continue
            System.err.println("Error retrieving from cache: " + e.getMessage());
        }
        return null;
    }

    private void cacheWeatherData(String key, WeatherData data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            redisTemplate.opsForValue().set(key, json, Duration.ofSeconds(CACHE_EXPIRATION_SECONDS));
        } catch (Exception e) {
            // Log error and continue
            System.err.println("Error caching data: " + e.getMessage());
        }
    }

    private WeatherData fetchFromApi(String city) {
        String url = apiUrl + "/" + city + "?unitGroup=metric&key=" + apiKey + "&contentType=json";
        try {
            String response = restTemplate.getForObject(url, String.class);
            return objectMapper.readValue(response, WeatherData.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch weather data for city: " + city, e);
        }
    }
}