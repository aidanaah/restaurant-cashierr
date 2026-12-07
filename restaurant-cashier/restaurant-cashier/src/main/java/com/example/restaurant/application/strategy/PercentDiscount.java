package com.example.restaurant.application.strategy;

public class PercentDiscount implements DiscountStrategy {
    private final int percent;

    public PercentDiscount(int percent) {
        this.percent = percent;
    }

    @Override
    public double apply(double total) {
        return total * (100 - percent) / 100.0;
    }
}
