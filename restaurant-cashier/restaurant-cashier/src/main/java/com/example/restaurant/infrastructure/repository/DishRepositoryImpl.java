package com.example.restaurant.infrastructure.repository;

import com.example.restaurant.domain.entity.Dish;
import com.example.restaurant.domain.repository.DishRepository;
import com.example.restaurant.infrastructure.datasource.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DishRepositoryImpl implements DishRepository {

    @Override
    public List<Dish> findAll() {
        List<Dish> list = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, category, price FROM dishes ORDER BY id")) {
            while (rs.next()) {
                list.add(new Dish(rs.getInt("id"), rs.getString("name"),
                        rs.getString("category"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void add(Dish d) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO dishes (name, category, price) VALUES (?, ?, ?)")) {
            ps.setString(1, d.name());
            ps.setString(2, d.category());
            ps.setDouble(3, d.price());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void update(Dish d) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE dishes SET name = ?, category = ?, price = ? WHERE id = ?")) {
            ps.setString(1, d.name());
            ps.setString(2, d.category());
            ps.setDouble(3, d.price());
            ps.setInt(4, d.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM dishes WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Нельзя удалить блюдо: оно используется в заказах", e);
        }
    }
}
