package com.example.ekzamen;

public class HourlyWeather {
    private String time;        // Время
    private String temperature; // Температура
  // Условия

    public HourlyWeather(String time, String temperature) {
        this.time = time;
        this.temperature = temperature;
    }

    public String getTime() {
        return time;
    }

    public String getTemperature() {
        return temperature;
    }


}
