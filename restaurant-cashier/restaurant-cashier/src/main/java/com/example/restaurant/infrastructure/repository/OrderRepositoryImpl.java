package com.example.restaurant.infrastructure.repository;

import com.example.restaurant.domain.entity.Order;
import com.example.restaurant.domain.repository.OrderRepository;
import com.example.restaurant.infrastructure.datasource.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepositoryImpl implements OrderRepository {

    @Override
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, table_id, dish_id, quantity, status FROM orders ORDER BY id")) {
            while (rs.next()) {
                list.add(new Order(rs.getInt("id"), rs.getInt("table_id"), rs.getInt("dish_id"),
                        rs.getInt("quantity"), rs.getString("status")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void add(Order o) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO orders (table_id, dish_id, quantity, status) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, o.tableId());
            ps.setInt(2, o.dishId());
            ps.setInt(3, o.quantity());
            ps.setString(4, o.status());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void update(Order o) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE orders SET table_id = ?, dish_id = ?, quantity = ?, status = ? WHERE id = ?")) {
            ps.setInt(1, o.tableId());
            ps.setInt(2, o.dishId());
            ps.setInt(3, o.quantity());
            ps.setString(4, o.status());
            ps.setInt(5, o.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
