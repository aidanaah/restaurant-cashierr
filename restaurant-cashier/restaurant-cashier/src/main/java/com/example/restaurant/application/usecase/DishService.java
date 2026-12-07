package com.example.restaurant.application.usecase;

import com.example.restaurant.domain.entity.Dish;
import com.example.restaurant.domain.repository.DishRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class DishService {
    public static final String ALL = "Все";
    private final DishRepository repository;

    public DishService(DishRepository repository) {
        this.repository = repository;
    }

    public List<Dish> getAll() {
        return repository.findAll();
    }

    public List<Dish> getByCategory(String category) {
        List<Dish> result = new ArrayList<>();
        for (Dish d : repository.findAll()) {
            if (category == null || ALL.equals(category) || d.category().equals(category)) {
                result.add(d);
            }
        }
        return result;
    }

    public Set<String> getCategories() {
        Set<String> categories = new TreeSet<>();
        for (Dish d : repository.findAll()) {
            categories.add(d.category());
        }
        return categories;
    }

    public void add(String name, String category, double price) {
        validate(name, category, price);
        repository.add(new Dish(0, name.trim(), category.trim(), price));
    }

    public void update(int id, String name, String category, double price) {
        validate(name, category, price);
        repository.update(new Dish(id, name.trim(), category.trim(), price));
    }

    public void delete(int id) {
        repository.delete(id);
    }

    private void validate(String name, String category, double price) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Введите название блюда");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Введите категорию");
        if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной");
    }
}
