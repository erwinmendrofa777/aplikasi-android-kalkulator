# Weather API Wrapper Service

A Java Spring Boot REST API service that wraps the Visual Crossing Weather API with Redis caching for improved performance and reduced API calls.

## Features

- **Weather Data Retrieval**: Fetch current weather data for any city
- **Redis Caching**: Automatic caching with 12-hour expiration
- **Cache Strategy**: Cache-first approach to minimize external API calls
- **RESTful API**: Clean REST endpoints for easy integration
- **Error Handling**: Comprehensive error handling and validation

## Technologies Used

- **Java 17**
- **Spring Boot 3.1.5**
- **Redis** (with Jedis client)
- **OkHttp** for HTTP requests
- **Jackson** for JSON processing
- **Gradle** for build management

## Prerequisites

- Java 17 or higher
- Redis server (running on localhost:6379 or configured)
- Visual Crossing Weather API key (free tier available)

## Setup

1. **Clone the repository**

2. **Install Redis**
   ```bash
   # On Amazon Linux 2023
   sudo dnf install redis -y
   sudo systemctl start redis
   sudo systemctl enable redis
   ```

3. **Get Weather API Key**
   - Visit [Visual Crossing Weather API](https://www.visualcrossing.com/weather-api)
   - Sign up for a free account
   - Copy your API key

4. **Configure Environment Variables**
   ```bash
   cp .env.example .env
   # Edit .env and add your API key
   export WEATHER_API_KEY=your_actual_api_key_here
   ```

5. **Build the Project**
   ```bash
   ./gradlew build
   ```

6. **Run the Application**
   ```bash
   ./gradlew bootRun
   ```

The service will start on `http://localhost:8080`

## API Endpoints

### Get Weather by City
```
GET /api/weather/{city}
```

**Example Request:**
```bash
curl http://localhost:8080/api/weather/London
```

**Example Response:**
```json
{
  "city": "London, England, United Kingdom",
  "description": "Partly cloudy throughout the day.",
  "temperature": 15.5,
  "humidity": 72.0,
  "windSpeed": 12.3,
  "conditions": "Partly cloudy",
  "datetime": "14:30:00",
  "fromCache": false
}
```

### Health Check
```
GET /api/health
```

**Example Response:**
```json
{
  "status": "UP",
  "service": "Weather API Wrapper"
}
```

## Caching Strategy

- **Cache Key Format**: `weather:{city_name_lowercase}`
- **TTL (Time To Live)**: 12 hours (43,200 seconds)
- **Cache Behavior**:
  - First request: Fetches from Visual Crossing API and stores in Redis
  - Subsequent requests: Returns cached data (indicated by `fromCache: true`)
  - After 12 hours: Cache expires automatically, next request fetches fresh data

## Project Structure

```
src/main/java/com/weather/api/
├── WeatherApiApplication.java      # Main Spring Boot application
├── controller/
│   └── WeatherController.java      # REST API endpoints
├── service/
│   ├── WeatherService.java         # Business logic
│   └── CacheService.java           # Redis cache operations
├── client/
│   └── VisualCrossingClient.java   # External API client
├── model/
│   ├── WeatherResponse.java        # API response DTO
│   └── WeatherData.java            # Visual Crossing API model
└── config/
    └── RedisConfig.java            # Redis configuration
```

## Testing

### Manual Testing

1. **Test Cache Miss (First Request)**
   ```bash
   curl http://localhost:8080/api/weather/Paris
   ```
   Check logs for: `Cache MISS for city: Paris. Fetching from API...`

2. **Test Cache Hit (Second Request)**
   ```bash
   curl http://localhost:8080/api/weather/Paris
   ```
   Check logs for: `Cache HIT for city: Paris`
   Response will have `"fromCache": true`

3. **Test Different Cities**
   ```bash
   curl http://localhost:8080/api/weather/Tokyo
   curl http://localhost:8080/api/weather/NewYork
   curl http://localhost:8080/api/weather/Sydney
   ```

### Verify Redis Cache

```bash
# Connect to Redis CLI
redis-cli

# List all weather cache keys
KEYS weather:*

# Check TTL for a specific city
TTL weather:london

# Get cached data
GET weather:london
```

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Server port
server.port=8080

# Weather API key
weather.api.key=${WEATHER_API_KEY}

# Redis connection
redis.host=${REDIS_HOST:localhost}
redis.port=${REDIS_PORT:6379}
```

## Error Handling

The API handles various error scenarios:

- **Invalid city name**: Returns 500 with error message
- **API key missing/invalid**: Returns 500 with error message
- **Redis connection failure**: Falls back to direct API calls (logs error)
- **Network issues**: Returns 500 with descriptive error

## Performance Benefits

- **Reduced API Calls**: Cached responses eliminate redundant external API calls
- **Faster Response Times**: Redis cache provides sub-millisecond response times
- **Cost Savings**: Minimizes usage of Visual Crossing API quota
- **Automatic Cleanup**: 12-hour TTL ensures data freshness without manual intervention

## License

MIT License
