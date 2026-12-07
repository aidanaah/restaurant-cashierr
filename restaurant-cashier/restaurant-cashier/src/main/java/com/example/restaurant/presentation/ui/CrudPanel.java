package com.example.restaurant.presentation.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public abstract class CrudPanel extends JPanel {
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

    protected CrudPanel(String title, String[] columns) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel(title);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 20f));
        add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Изменить");
        JButton delBtn = new JButton("Удалить");
        JButton refreshBtn = new JButton("Обновить");
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> safe(this::onAdd));
        editBtn.addActionListener(e -> {
            Integer id = selectedId();
            if (id != null) safe(() -> onEdit(id));
        });
        delBtn.addActionListener(e -> {
            Integer id = selectedId();
            if (id != null && JOptionPane.showConfirmDialog(this, "Удалить выбранную запись?",
                    "Подтверждение", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                safe(() -> onDelete(id));
            }
        });
        refreshBtn.addActionListener(e -> safe(() -> { }));
    }

    protected abstract List<Object[]> loadRows();

    protected abstract void onAdd();

    protected abstract void onEdit(int id);

    protected abstract void onDelete(int id);

    /** Перечитывает данные из БД и показывает в таблице. */
    public void refresh() {
        show(loadRows());
    }

    /** Читает БД в текущем (фоновом) потоке, а таблицу обновляет в потоке Swing. */
    public void refreshAsync() {
        try {
            List<Object[]> rows = loadRows();
            SwingUtilities.invokeLater(() -> show(rows));
        } catch (Exception ex) {
            System.err.println("Не удалось обновить данные: " + ex.getMessage());
        }
    }

    private void show(List<Object[]> rows) {
        int selRow = table.getSelectedRow();
        Integer selId = selRow >= 0 ? (Integer) model.getValueAt(selRow, 0) : null;
        model.setRowCount(0);
        for (Object[] row : rows) model.addRow(row);
        if (selId != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (selId.equals(model.getValueAt(i, 0))) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        afterLoad();
    }

    /** Хук: вызывается после обновления таблицы (в потоке Swing). */
    protected void afterLoad() {
    }

    /** Выполняет действие (оно меняет БД), затем обновляет таблицу. Ошибки показывает в окне. */
    protected void safe(Runnable action) {
        try {
            action.run();
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    protected Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите строку в таблице");
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    protected Object selectedCell(int column) {
        return model.getValueAt(table.getSelectedRow(), column);
    }

    protected static double toDouble(String s) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите корректное число");
        }
    }

    protected static int toInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите целое число");
        }
    }
}
