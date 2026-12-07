package com.example.restaurant.presentation.ui;

import com.example.restaurant.presentation.controller.RestaurantController;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame(RestaurantController controller) {
        super("Касса официанта");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        CardLayout cards = new CardLayout();
        JPanel center = new JPanel(cards);
        OrderPanel orderPanel = new OrderPanel(controller);
        DishPanel dishPanel = new DishPanel(controller);
        TablePanel tablePanel = new TablePanel(controller);
        center.add(orderPanel, "orders");
        center.add(dishPanel, "dishes");
        center.add(tablePanel, "tables");

        JPanel sidebar = new JPanel(new GridLayout(0, 1, 5, 5));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        sidebar.setPreferredSize(new Dimension(170, 0));

        JButton ordersBtn = new JButton("Заказы");
        JButton dishesBtn = new JButton("Меню");
        JButton tablesBtn = new JButton("Столы");
        JButton exitBtn = new JButton("Выход");
        sidebar.add(ordersBtn);
        sidebar.add(dishesBtn);
        sidebar.add(tablesBtn);
        sidebar.add(exitBtn);

        ordersBtn.addActionListener(e -> { orderPanel.refresh(); cards.show(center, "orders"); });
        dishesBtn.addActionListener(e -> { dishPanel.refresh(); cards.show(center, "dishes"); });
        tablesBtn.addActionListener(e -> { tablePanel.refresh(); cards.show(center, "tables"); });
        exitBtn.addActionListener(e -> System.exit(0));

        add(sidebar, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);

        orderPanel.refresh();

        //potok
        BackgroundRefresher refresher = new BackgroundRefresher(5000, orderPanel::refreshAsync);
        Thread thread = new Thread(refresher, "orders-refresher");
        thread.setDaemon(true);
        thread.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                refresher.stop();
            }
        });
    }
}
