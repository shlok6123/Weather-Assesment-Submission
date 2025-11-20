package com.weather.WeatherApp.service;

import com.weather.WeatherApp.exception.CityNotFoundException;
import com.weather.WeatherApp.model.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "weatherData", key = "#city.toLowerCase()")
    public WeatherResponse getWeather(String city) {
        String url = String.format("%s?q=%s&appid=%s&units=metric", apiUrl, city, apiKey);

        try {
            // DEBUG: Print the URL to console to ensure it looks correct
            System.out.println("Calling API: " + url);
            return restTemplate.getForObject(url, WeatherResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new CityNotFoundException("City not found: " + city);
        } catch (HttpClientErrorException.Unauthorized e) {
            // Explicitly catch 401 errors
            System.out.println("API Key Error: " + e.getResponseBodyAsString());
            throw new RuntimeException("Invalid API Key - Wait for activation or check application.properties");
        } catch (Exception e) {
            // Print the FULL error to the console
            e.printStackTrace();
            throw new RuntimeException("Error details: " + e.getMessage());
        }
    }
}