package com.example.restaurant.presentation.ui;

import com.example.restaurant.domain.entity.Order;
import com.example.restaurant.presentation.controller.RestaurantController;

import javax.swing.*;
import java.util.List;

public class OrderPanel extends CrudPanel {
    private final RestaurantController controller;
    private final JLabel totalLabel = new JLabel();
    private final JComboBox<String> discountBox;

    private record Item(int id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    public OrderPanel(RestaurantController controller) {
        super("Заказы (касса)", new String[]{"ID", "Стол", "Блюдо", "Кол-во", "Сумма, ₸", "Статус"});
        this.controller = controller;
        this.discountBox = new JComboBox<>(controller.discountNames().toArray(new String[0]));

        JButton payBtn = new JButton("Оплатить");
        payBtn.addActionListener(e -> {
            Integer id = selectedId();
            if (id != null) safe(() -> controller.payOrder(id));
        });
        toolbar.add(payBtn);

        JButton clearBtn = new JButton("Очистить оплаченные");
        clearBtn.addActionListener(e -> safe(() -> {
            int n = controller.deletePaidOrders();
            JOptionPane.showMessageDialog(this, "Удалено оплаченных заказов: " + n);
        }));
        toolbar.add(clearBtn);

        JButton revenueBtn = new JButton("Выручка");
        revenueBtn.addActionListener(e -> new Thread(() -> {
            try {
                double sum = controller.paidTotal();
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        String.format("Выручка (оплаченные заказы): %.2f ₸", sum)));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE));
            }
        }, "revenue-thread").start());
        toolbar.add(revenueBtn);

        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(discountBox);
        discountBox.addActionListener(e -> updateTotal());
        totalLabel.setFont(totalLabel.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        toolbar.add(totalLabel);

        // Observer: любое изменение заказов в сервисе -> панель сама обновляется
        controller.addOrderListener(this::refreshAsync);
    }

    @Override
    protected List<Object[]> loadRows() {
        return controller.orders().stream()
                .map(o -> new Object[]{o.id(), o.tableNumber(), o.dishName(), o.quantity(), o.total(), o.status()})
                .toList();
    }

    @Override
    protected void afterLoad() {
        updateTotal();
    }

    private void updateTotal() {
        double sum = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Order.OPEN.equals(model.getValueAt(i, 5))) {
                sum += (Double) model.getValueAt(i, 4);
            }
        }
        double toPay = controller.discounted((String) discountBox.getSelectedItem(), sum);
        totalLabel.setText(String.format("К оплате: %.2f ₸", toPay));
    }

    @Override
    protected void onAdd() {
        JComboBox<Item> tables = new JComboBox<>(controller.tables().stream()
                .map(t -> new Item(t.id(), "Стол " + t.number())).toArray(Item[]::new));
        JComboBox<Item> dishes = new JComboBox<>(controller.dishes().stream()
                .map(d -> new Item(d.id(), d.name() + " — " + d.price() + " ₸")).toArray(Item[]::new));
        JTextField qty = new JTextField("1");
        if (tables.getItemCount() == 0 || dishes.getItemCount() == 0) {
            throw new IllegalArgumentException("Сначала добавьте столы и блюда");
        }
        Object[] form = {"Стол:", tables, "Блюдо:", dishes, "Количество:", qty};
        if (JOptionPane.showConfirmDialog(this, form, "Новый заказ", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.addOrder(((Item) tables.getSelectedItem()).id(),
                    ((Item) dishes.getSelectedItem()).id(), toInt(qty.getText()));
        }
    }

    @Override
    protected void onEdit(int id) {
        JTextField qty = new JTextField(String.valueOf(selectedCell(3)));
        JComboBox<String> status = new JComboBox<>(new String[]{Order.OPEN, Order.PAID});
        status.setSelectedItem(selectedCell(5));
        Object[] form = {"Количество:", qty, "Статус:", status};
        if (JOptionPane.showConfirmDialog(this, form, "Изменить заказ", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            controller.changeOrder(id, toInt(qty.getText()), (String) status.getSelectedItem());
        }
    }

    @Override
    protected void onDelete(int id) {
        controller.deleteOrder(id);
    }
}
