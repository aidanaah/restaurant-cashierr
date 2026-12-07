package com.example.restaurant.presentation.ui;

import com.example.restaurant.application.usecase.DishService;
import com.example.restaurant.presentation.controller.RestaurantController;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class DishPanel extends CrudPanel {
    private final RestaurantController controller;
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private volatile String selectedCategory = DishService.ALL;
    private volatile List<String> categories = new ArrayList<>();
    private boolean updating = false;

    public DishPanel(RestaurantController controller) {
        super("Меню (блюда)", new String[]{"ID", "Название", "Категория", "Цена, ₸"});
        this.controller = controller;

        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(new JLabel("Категория:"));
        toolbar.add(categoryFilter);
        categoryFilter.addActionListener(e -> {
            if (!updating && categoryFilter.getSelectedItem() != null) {
                selectedCategory = (String) categoryFilter.getSelectedItem();
                safe(() -> { });
            }
        });
    }

    @Override
    protected List<Object[]> loadRows() {
        categories = new ArrayList<>(controller.categories()); // Set -> список для фильтра
        return controller.dishesByCategory(selectedCategory).stream()
                .map(d -> new Object[]{d.id(), d.name(), d.category(), d.price()}).toList();
    }

    @Override
    protected void afterLoad() {
        updating = true;
        categoryFilter.removeAllItems();
        categoryFilter.addItem(DishService.ALL);
        for (String c : categories) categoryFilter.addItem(c);
        if (!categories.contains(selectedCategory)) selectedCategory = DishService.ALL;
        categoryFilter.setSelectedItem(selectedCategory);
        updating = false;
    }

    @Override
    protected void onAdd() {
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        Object[] form = {"Название:", name, "Категория:", category, "Цена:", price};
        if (JOptionPane.showConfirmDialog(this, form, "Новое блюдо", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.addDish(name.getText(), category.getText(), toDouble(price.getText()));
        }
    }

    @Override
    protected void onEdit(int id) {
        JTextField name = new JTextField(String.valueOf(selectedCell(1)));
        JTextField category = new JTextField(String.valueOf(selectedCell(2)));
        JTextField price = new JTextField(String.valueOf(selectedCell(3)));
        Object[] form = {"Название:", name, "Категория:", category, "Цена:", price};
        if (JOptionPane.showConfirmDialog(this, form, "Изменить блюдо", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.updateDish(id, name.getText(), category.getText(), toDouble(price.getText()));
        }
    }

    @Override
    protected void onDelete(int id) {
        controller.deleteDish(id);
    }
}
