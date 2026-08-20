# WeatherWise – Java Full-Stack Weather Application

A portfolio-ready weather dashboard using Java Servlets/JSP, JavaScript, MySQL and the OpenWeather API.

## Features
- City-based current weather search
- Current-location weather using browser geolocation
- Temperature, feels-like temperature, humidity, pressure, visibility and wind
- Sunrise/sunset
- 5-day forecast using OpenWeather's forecast endpoint
- Search history stored in MySQL
- Responsive modern UI
- API key kept on the server side
- Error handling for invalid cities and API failures

## Requirements
- JDK 17+
- Maven 3.9+
- Apache Tomcat 10.1+
- MySQL 8+
- OpenWeather API key

## Setup
1. Create a MySQL database by running `database/weatherwise.sql`.
2. Open `src/main/java/com/weatherwise/util/DBConnection.java` and change:
   - DB username
   - DB password
3. Open `src/main/java/com/weatherwise/util/WeatherConfig.java` and set your OpenWeather API key.
4. Build:
   `mvn clean package`
5. Copy `target/WeatherWise.war` to Tomcat's `webapps` folder.
6. Start Tomcat.
7. Open:
   `http://localhost:8080/WeatherWise/`

## OpenWeather
The application uses OpenWeather's current-weather and 5-day/3-hour forecast endpoints. Get an API key from your OpenWeather account and place it in `WeatherConfig.java`.

## Notes
For production deployment, do not hard-code credentials. Use environment variables or a secrets manager.
