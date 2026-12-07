package com.example.restaurant.application.usecase;

import com.example.restaurant.application.dto.OrderDto;
import com.example.restaurant.application.event.OrderListener;
import com.example.restaurant.application.strategy.DiscountFactory;
import com.example.restaurant.domain.entity.Dish;
import com.example.restaurant.domain.entity.Order;
import com.example.restaurant.domain.entity.RestaurantTable;
import com.example.restaurant.domain.repository.DishRepository;
import com.example.restaurant.domain.repository.OrderRepository;
import com.example.restaurant.domain.repository.TableRepository;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;


public class OrderService {
    private final OrderRepository orders;
    private final DishRepository dishes;
    private final TableRepository tables;
    private final List<OrderListener> listeners = new CopyOnWriteArrayList<>();

    public OrderService(OrderRepository orders, DishRepository dishes, TableRepository tables) {
        this.orders = orders;
        this.dishes = dishes;
        this.tables = tables;
    }

    public void addListener(OrderListener listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        for (OrderListener l : listeners) {
            l.onOrdersChanged();
        }
    }

    public List<OrderDto> getAll() {
        Map<Integer, Dish> dishMap = new HashMap<>();
        for (Dish d : dishes.findAll()) dishMap.put(d.id(), d);
        Map<Integer, RestaurantTable> tableMap = new HashMap<>();
        for (RestaurantTable t : tables.findAll()) tableMap.put(t.id(), t);

        return orders.findAll().stream().map(o -> {
            Dish d = dishMap.get(o.dishId());
            RestaurantTable t = tableMap.get(o.tableId());
            return new OrderDto(o.id(),
                    t == null ? 0 : t.number(),
                    d == null ? "?" : d.name(),
                    o.quantity(),
                    d == null ? 0 : d.price() * o.quantity(),
                    o.status());
        }).toList();
    }

    public void add(int tableId, int dishId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Количество должно быть больше 0");
        orders.add(new Order(0, tableId, dishId, quantity, Order.OPEN));
        fireChanged();
    }

    public void change(int id, int quantity, String status) {
        if (quantity <= 0) throw new IllegalArgumentException("Количество должно быть больше 0");
        Order old = find(id);
        orders.update(new Order(id, old.tableId(), old.dishId(), quantity, status));
        fireChanged();
    }

    public void pay(int id) {
        Order old = find(id);
        orders.update(new Order(id, old.tableId(), old.dishId(), old.quantity(), Order.PAID));
        fireChanged();
    }

    public void delete(int id) {
        orders.delete(id);
        fireChanged();
    }


    public int deletePaid() {
        List<Order> all = new java.util.ArrayList<>(orders.findAll());
        int count = 0;
        Iterator<Order> it = all.iterator();
        while (it.hasNext()) {
            Order o = it.next();
            if (Order.PAID.equals(o.status())) {
                orders.delete(o.id());
                it.remove();
                count++;
            }
        }
        if (count > 0) fireChanged();
        return count;
    }

    public double paidTotal() {
        double sum = 0;
        for (OrderDto o : getAll()) {
            if (Order.PAID.equals(o.status())) sum += o.total();
        }
        return sum;
    }

    public double applyDiscount(String strategyName, double sum) {
        return DiscountFactory.create(strategyName).apply(sum);
    }

    private Order find(int id) {
        return orders.findAll().stream().filter(o -> o.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
    }
}
