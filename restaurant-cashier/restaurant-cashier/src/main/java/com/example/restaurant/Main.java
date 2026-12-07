package com.example.restaurant;

import com.example.restaurant.application.usecase.DishService;
import com.example.restaurant.application.usecase.OrderService;
import com.example.restaurant.application.usecase.TableService;
import com.example.restaurant.infrastructure.datasource.DatabaseConfig;
import com.example.restaurant.infrastructure.repository.DishRepositoryImpl;
import com.example.restaurant.infrastructure.repository.OrderRepositoryImpl;
import com.example.restaurant.infrastructure.repository.TableRepositoryImpl;
import com.example.restaurant.presentation.controller.RestaurantController;
import com.example.restaurant.presentation.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConfig.initSchema();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Не удалось подключиться к базе данных:\n" + e.getMessage()
                            + "\n\nПроверьте db.properties и что база restaurant создана в DataGrip.",
                    "Ошибка БД", JOptionPane.ERROR_MESSAGE);
            return;
        }

        var dishRepo = new DishRepositoryImpl();
        var tableRepo = new TableRepositoryImpl();
        var orderRepo = new OrderRepositoryImpl();

        var controller = new RestaurantController(
                new DishService(dishRepo),
                new TableService(tableRepo),
                new OrderService(orderRepo, dishRepo, tableRepo));

        SwingUtilities.invokeLater(() -> new MainFrame(controller).setVisible(true));
    }
}
