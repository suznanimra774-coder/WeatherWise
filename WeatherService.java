package com.weatherwise.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weatherwise.model.Weather;
import com.weatherwise.util.WeatherConfig;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WeatherService {
    private final HttpClient client = HttpClient.newHttpClient();

    private JsonObject getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            JsonObject error = JsonParser.parseString(response.body()).getAsJsonObject();
            String msg = error.has("message") ? error.get("message").getAsString() : "Weather API request failed";
            throw new IOException(msg);
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    public JsonObject currentByCity(String city) throws IOException, InterruptedException {
        String encoded = URLEncoder.encode(city, StandardCharsets.UTF_8);
        return getJson("https://api.openweathermap.org/data/2.5/weather?q=" + encoded
                + "&units=metric&appid=" + WeatherConfig.API_KEY);
    }

    public JsonObject currentByCoordinates(double lat, double lon) throws IOException, InterruptedException {
        return getJson("https://api.openweathermap.org/data/2.5/weather?lat=" + lat
                + "&lon=" + lon + "&units=metric&appid=" + WeatherConfig.API_KEY);
    }

    public JsonArray forecast(double lat, double lon) throws IOException, InterruptedException {
        JsonObject data = getJson("https://api.openweathermap.org/data/2.5/forecast?lat=" + lat
                + "&lon=" + lon + "&units=metric&appid=" + WeatherConfig.API_KEY);
        return data.getAsJsonArray("list");
    }

    public Weather mapCurrent(JsonObject o) {
        Weather w = new Weather();
        w.name = o.get("name").getAsString();
        w.country = o.getAsJsonObject("sys").get("country").getAsString();
        JsonObject main = o.getAsJsonObject("main");
        JsonObject wind = o.getAsJsonObject("wind");
        JsonObject coord = o.getAsJsonObject("coord");
        JsonObject sys = o.getAsJsonObject("sys");
        w.temperature = main.get("temp").getAsDouble();
        w.feelsLike = main.get("feels_like").getAsDouble();
        w.humidity = main.get("humidity").getAsInt();
        w.pressure = main.get("pressure").getAsInt();
        w.visibility = o.has("visibility") ? o.get("visibility").getAsInt() : 0;
        w.windSpeed = wind.get("speed").getAsDouble();
        w.lat = coord.get("lat").getAsDouble();
        w.lon = coord.get("lon").getAsDouble();
        w.sunrise = sys.get("sunrise").getAsLong();
        w.sunset = sys.get("sunset").getAsLong();
        JsonObject weather = o.getAsJsonArray("weather").get(0).getAsJsonObject();
        w.description = weather.get("description").getAsString();
        w.icon = weather.get("icon").getAsString();
        return w;
    }

    public List<Map<String,Object>> dailyForecast(JsonArray list) {
        Map<String, Map<String,Object>> days = new LinkedHashMap<>();
        for (var el : list) {
            JsonObject x = el.getAsJsonObject();
            String date = x.get("dt_txt").getAsString().substring(0,10);
            if (days.size() >= 5 && !days.containsKey(date)) continue;
            JsonObject main = x.getAsJsonObject("main");
            JsonObject weather = x.getAsJsonArray("weather").get(0).getAsJsonObject();
            Map<String,Object> d = days.computeIfAbsent(date, k -> {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("date", date); m.put("temp", main.get("temp").getAsDouble());
                m.put("min", main.get("temp_min").getAsDouble());
                m.put("max", main.get("temp_max").getAsDouble());
                m.put("icon", weather.get("icon").getAsString());
                m.put("description", weather.get("description").getAsString());
                return m;
            });
            d.put("min", Math.min((double)d.get("min"), main.get("temp_min").getAsDouble()));
            d.put("max", Math.max((double)d.get("max"), main.get("temp_max").getAsDouble()));
        }
        return new ArrayList<>(days.values()).subList(0, Math.min(5, days.size()));
    }
}
