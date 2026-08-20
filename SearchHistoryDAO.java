package com.weatherwise.dao;

import com.weatherwise.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchHistoryDAO {
    public void save(String city) {
        String sql = "INSERT INTO search_history(city) VALUES(?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, city);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    public List<String> findRecent() {
        List<String> result = new ArrayList<>();
        String sql = "SELECT city FROM search_history ORDER BY searched_at DESC LIMIT 5";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while(rs.next()) result.add(rs.getString("city"));
        } catch (SQLException ignored) {}
        return result;
    }
}
