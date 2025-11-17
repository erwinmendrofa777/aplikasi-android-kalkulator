package com.weather.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.SetParams;

@Service
public class CacheService {
    
    private static final int CACHE_EXPIRATION_SECONDS = 12 * 60 * 60; // 12 hours
    private static final String CACHE_KEY_PREFIX = "weather:";
    
    @Autowired
    private JedisPool jedisPool;
    
    public String get(String city) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = CACHE_KEY_PREFIX + city.toLowerCase();
            return jedis.get(key);
        } catch (Exception e) {
            System.err.println("Error getting from cache: " + e.getMessage());
            return null;
        }
    }
    
    public void set(String city, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = CACHE_KEY_PREFIX + city.toLowerCase();
            SetParams params = new SetParams().ex(CACHE_EXPIRATION_SECONDS);
            jedis.set(key, value, params);
            System.out.println("Cached weather data for " + city + " with 12-hour expiration");
        } catch (Exception e) {
            System.err.println("Error setting cache: " + e.getMessage());
        }
    }
    
    public void delete(String city) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = CACHE_KEY_PREFIX + city.toLowerCase();
            jedis.del(key);
        } catch (Exception e) {
            System.err.println("Error deleting from cache: " + e.getMessage());
        }
    }
    
    public boolean exists(String city) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = CACHE_KEY_PREFIX + city.toLowerCase();
            return jedis.exists(key);
        } catch (Exception e) {
            System.err.println("Error checking cache existence: " + e.getMessage());
            return false;
        }
    }
}
