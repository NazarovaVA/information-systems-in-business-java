package ru.edu.pr07;

public class PostPolicy implements DeliveryPolicy {
    // Параметр Варианта 2: минимальная стоимость доставки = 15
    public static final double MIN_COST = 15.0;
    public static final double MAX_WEIGHT_KG = 15.0;
    public static final double PER_KM_RATE = 2.0;

    @Override
    public boolean supports(DeliveryRequest r) {
        return r != null && r.weightKg() > 0 && r.weightKg() <= MAX_WEIGHT_KG && r.distanceKm() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        if (!supports(r)) {
            throw new IllegalArgumentException("Почтовая доставка недоступна (превышен лимит веса " + MAX_WEIGHT_KG + " кг)");
        }
        double calculated = r.distanceKm() * PER_KM_RATE;
        return Math.max(MIN_COST, calculated);
    }
}
