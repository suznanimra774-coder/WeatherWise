package com.weatherwise.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.weatherwise.dao.SearchHistoryDAO;
import com.weatherwise.service.WeatherService;
import com.weatherwise.model.Weather;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/weather")
public class WeatherServlet extends HttpServlet {
    private final WeatherService service = new WeatherService();
    private final SearchHistoryDAO history = new SearchHistoryDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String city = req.getParameter("city");
            String latParam = req.getParameter("lat");
            String lonParam = req.getParameter("lon");

            JsonObject currentJson;
            if (city != null && !city.isBlank()) {
                currentJson = service.currentByCity(city.trim());
                history.save(currentJson.get("name").getAsString());
            } else if (latParam != null && lonParam != null) {
                currentJson = service.currentByCoordinates(
                    Double.parseDouble(latParam), Double.parseDouble(lonParam));
                history.save(currentJson.get("name").getAsString());
            } else {
                throw new IllegalArgumentException("Please provide a city or coordinates.");
            }

            Weather current = service.mapCurrent(currentJson);
            JsonArray forecastJson = service.forecast(current.lat, current.lon);
            List<Map<String,Object>> forecast = service.dailyForecast(forecastJson);

            JsonObject out = new JsonObject();
            out.add("current", gson.toJsonTree(current));
            out.add("forecast", gson.toJsonTree(forecast));
            out.add("history", gson.toJsonTree(history.findRecent()));
            resp.getWriter().print(gson.toJson(out));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage() == null ? "Unable to fetch weather." : e.getMessage());
            resp.getWriter().print(error);
        }
    }
}
