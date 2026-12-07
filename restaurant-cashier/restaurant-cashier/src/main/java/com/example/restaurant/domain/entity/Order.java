package com.example.restaurant.domain.entity;

public record Order(int id, int tableId, int dishId, int quantity, String status) {
    public static final String OPEN = "OPEN";
    public static final String PAID = "PAID";
}
