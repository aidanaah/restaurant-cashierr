package com.example.restaurant.application.strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DiscountFactory {
    private static final Map<String, DiscountStrategy> STRATEGIES = new LinkedHashMap<>();

    static {
        STRATEGIES.put("Без скидки", new NoDiscount());
        STRATEGIES.put("Скидка 5%", new PercentDiscount(5));
        STRATEGIES.put("Скидка 10%", new PercentDiscount(10));
        STRATEGIES.put("Скидка 15%", new PercentDiscount(15));
    }

    private DiscountFactory() {
    }

    public static List<String> names() {
        return new ArrayList<>(STRATEGIES.keySet());
    }

    public static DiscountStrategy create(String name) {
        return STRATEGIES.getOrDefault(name, new NoDiscount());
    }
}
