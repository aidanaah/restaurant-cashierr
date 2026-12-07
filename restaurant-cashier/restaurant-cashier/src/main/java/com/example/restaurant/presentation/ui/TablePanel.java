package com.example.restaurant.presentation.ui;

import com.example.restaurant.presentation.controller.RestaurantController;

import javax.swing.*;
import java.util.List;

public class TablePanel extends CrudPanel {
    private final RestaurantController controller;

    public TablePanel(RestaurantController controller) {
        super("Столы", new String[]{"ID", "Номер стола", "Мест"});
        this.controller = controller;
    }

    @Override
    protected List<Object[]> loadRows() {
        return controller.tables().stream()
                .map(t -> new Object[]{t.id(), t.number(), t.seats()}).toList();
    }

    @Override
    protected void onAdd() {
        JTextField number = new JTextField();
        JTextField seats = new JTextField();
        Object[] form = {"Номер стола:", number, "Количество мест:", seats};
        if (JOptionPane.showConfirmDialog(this, form, "Новый стол", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.addTable(toInt(number.getText()), toInt(seats.getText()));
        }
    }

    @Override
    protected void onEdit(int id) {
        JTextField number = new JTextField(String.valueOf(selectedCell(1)));
        JTextField seats = new JTextField(String.valueOf(selectedCell(2)));
        Object[] form = {"Номер стола:", number, "Количество мест:", seats};
        if (JOptionPane.showConfirmDialog(this, form, "Изменить стол", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.updateTable(id, toInt(number.getText()), toInt(seats.getText()));
        }
    }

    @Override
    protected void onDelete(int id) {
        controller.deleteTable(id);
    }
}
