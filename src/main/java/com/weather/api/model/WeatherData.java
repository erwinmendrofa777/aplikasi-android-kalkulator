package com.weather.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherData {
    
    private String resolvedAddress;
    private String description;
    private CurrentConditions currentConditions;
    
    public String getResolvedAddress() {
        return resolvedAddress;
    }
    
    public void setResolvedAddress(String resolvedAddress) {
        this.resolvedAddress = resolvedAddress;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public CurrentConditions getCurrentConditions() {
        return currentConditions;
    }
    
    public void setCurrentConditions(CurrentConditions currentConditions) {
        this.currentConditions = currentConditions;
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentConditions {
        private String datetime;
        private Double temp;
        private Double humidity;
        private Double windspeed;
        private String conditions;
        private String icon;
        
        public String getDatetime() {
            return datetime;
        }
        
        public void setDatetime(String datetime) {
            this.datetime = datetime;
        }
        
        public Double getTemp() {
            return temp;
        }
        
        public void setTemp(Double temp) {
            this.temp = temp;
        }
        
        public Double getHumidity() {
            return humidity;
        }
        
        public void setHumidity(Double humidity) {
            this.humidity = humidity;
        }
        
        public Double getWindspeed() {
            return windspeed;
        }
        
        public void setWindspeed(Double windspeed) {
            this.windspeed = windspeed;
        }
        
        public String getConditions() {
            return conditions;
        }
        
        public void setConditions(String conditions) {
            this.conditions = conditions;
        }
        
        public String getIcon() {
            return icon;
        }
        
        public void setIcon(String icon) {
            this.icon = icon;
        }
    }
}
