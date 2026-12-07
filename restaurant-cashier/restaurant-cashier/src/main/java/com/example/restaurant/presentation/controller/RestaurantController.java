package com.example.restaurant.presentation.controller;

import com.example.restaurant.application.dto.OrderDto;
import com.example.restaurant.application.event.OrderListener;
import com.example.restaurant.application.strategy.DiscountFactory;
import com.example.restaurant.application.usecase.DishService;
import com.example.restaurant.application.usecase.OrderService;
import com.example.restaurant.application.usecase.TableService;
import com.example.restaurant.domain.entity.Dish;
import com.example.restaurant.domain.entity.RestaurantTable;

import java.util.List;
import java.util.Set;

public class RestaurantController {
    private final DishService dishService;
    private final TableService tableService;
    private final OrderService orderService;

    public RestaurantController(DishService dishService, TableService tableService, OrderService orderService) {
        this.dishService = dishService;
        this.tableService = tableService;
        this.orderService = orderService;
    }

    // блюда
    public List<Dish> dishes() { return dishService.getAll(); }
    public List<Dish> dishesByCategory(String category) { return dishService.getByCategory(category); }
    public Set<String> categories() { return dishService.getCategories(); }
    public void addDish(String name, String category, double price) { dishService.add(name, category, price); }
    public void updateDish(int id, String name, String category, double price) { dishService.update(id, name, category, price); }
    public void deleteDish(int id) { dishService.delete(id); }

    // столы
    public List<RestaurantTable> tables() { return tableService.getAll(); }
    public void addTable(int number, int seats) { tableService.add(number, seats); }
    public void updateTable(int id, int number, int seats) { tableService.update(id, number, seats); }
    public void deleteTable(int id) { tableService.delete(id); }

    // заказы
    public List<OrderDto> orders() { return orderService.getAll(); }
    public void addOrder(int tableId, int dishId, int qty) { orderService.add(tableId, dishId, qty); }
    public void changeOrder(int id, int qty, String status) { orderService.change(id, qty, status); }
    public void payOrder(int id) { orderService.pay(id); }
    public void deleteOrder(int id) { orderService.delete(id); }
    public int deletePaidOrders() { return orderService.deletePaid(); }
    public double paidTotal() { return orderService.paidTotal(); }
    public double discounted(String strategyName, double sum) { return orderService.applyDiscount(strategyName, sum); }
    public List<String> discountNames() { return DiscountFactory.names(); }
    public void addOrderListener(OrderListener listener) { orderService.addListener(listener); }
}
