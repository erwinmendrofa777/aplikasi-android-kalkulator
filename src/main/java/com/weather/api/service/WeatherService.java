package com.weather.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.api.client.VisualCrossingClient;
import com.weather.api.model.WeatherData;
import com.weather.api.model.WeatherResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WeatherService {
    
    @Autowired
    private CacheService cacheService;
    
    @Autowired
    private VisualCrossingClient weatherClient;
    
    private final ObjectMapper objectMapper;
    
    public WeatherService() {
        this.objectMapper = new ObjectMapper();
    }
    
    public WeatherResponse getWeather(String city) throws IOException {
        String cachedData = cacheService.get(city);
        
        if (cachedData != null) {
            System.out.println("Cache HIT for city: " + city);
            WeatherResponse response = objectMapper.readValue(cachedData, WeatherResponse.class);
            response.setFromCache(true);
            return response;
        }
        
        System.out.println("Cache MISS for city: " + city + ". Fetching from API...");
        WeatherData weatherData = weatherClient.getWeather(city);
        
        WeatherResponse response = buildWeatherResponse(weatherData, city, false);
        
        String jsonResponse = objectMapper.writeValueAsString(response);
        cacheService.set(city, jsonResponse);
        
        return response;
    }
    
    private WeatherResponse buildWeatherResponse(WeatherData data, String city, boolean fromCache) {
        WeatherResponse response = new WeatherResponse();
        response.setCity(data.getResolvedAddress() != null ? data.getResolvedAddress() : city);
        response.setDescription(data.getDescription());
        response.setFromCache(fromCache);
        
        if (data.getCurrentConditions() != null) {
            WeatherData.CurrentConditions current = data.getCurrentConditions();
            response.setTemperature(current.getTemp());
            response.setHumidity(current.getHumidity());
            response.setWindSpeed(current.getWindspeed());
            response.setConditions(current.getConditions());
            response.setDatetime(current.getDatetime());
        }
        
        return response;
    }
}
