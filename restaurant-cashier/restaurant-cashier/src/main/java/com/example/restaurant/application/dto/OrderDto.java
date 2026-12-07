package com.example.restaurant.application.dto;

public record OrderDto(int id, int tableNumber, String dishName, int quantity, double total, String status) {
}
