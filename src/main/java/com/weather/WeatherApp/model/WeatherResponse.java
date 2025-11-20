package com.weather.WeatherApp.model;

import lombok.Data;

import java.util.List;

@Data
public class WeatherResponse {
    private String name;
    private Main main;
    private List<Weather> weather;
    private Wind wind;

    @Data
    public static class Main {
        private double temp;
        private double feels_like;
        private int humidity;
        private int pressure;
    }

}
