package com.example.restaurant.infrastructure.repository;

import com.example.restaurant.domain.entity.RestaurantTable;
import com.example.restaurant.domain.repository.TableRepository;
import com.example.restaurant.infrastructure.datasource.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TableRepositoryImpl implements TableRepository {

    @Override
    public List<RestaurantTable> findAll() {
        List<RestaurantTable> list = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, table_number, seats FROM restaurant_tables ORDER BY table_number")) {
            while (rs.next()) {
                list.add(new RestaurantTable(rs.getInt("id"), rs.getInt("table_number"), rs.getInt("seats")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void add(RestaurantTable t) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO restaurant_tables (table_number, seats) VALUES (?, ?)")) {
            ps.setInt(1, t.number());
            ps.setInt(2, t.seats());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось добавить стол (возможно, такой номер уже есть)", e);
        }
    }

    @Override
    public void update(RestaurantTable t) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE restaurant_tables SET table_number = ?, seats = ? WHERE id = ?")) {
            ps.setInt(1, t.number());
            ps.setInt(2, t.seats());
            ps.setInt(3, t.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось изменить стол (возможно, такой номер уже есть)", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM restaurant_tables WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
