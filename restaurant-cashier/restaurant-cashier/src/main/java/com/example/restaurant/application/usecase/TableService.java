package com.example.restaurant.application.usecase;

import com.example.restaurant.domain.entity.RestaurantTable;
import com.example.restaurant.domain.repository.TableRepository;

import java.util.List;

public class TableService {
    private final TableRepository repository;

    public TableService(TableRepository repository) {
        this.repository = repository;
    }

    public List<RestaurantTable> getAll() {
        return repository.findAll();
    }

    public void add(int number, int seats) {
        validate(number, seats);
        repository.add(new RestaurantTable(0, number, seats));
    }

    public void update(int id, int number, int seats) {
        validate(number, seats);
        repository.update(new RestaurantTable(id, number, seats));
    }

    public void delete(int id) {
        repository.delete(id);
    }

    private void validate(int number, int seats) {
        if (number <= 0) throw new IllegalArgumentException("Номер стола должен быть больше 0");
        if (seats <= 0) throw new IllegalArgumentException("Количество мест должно быть больше 0");
    }
}
