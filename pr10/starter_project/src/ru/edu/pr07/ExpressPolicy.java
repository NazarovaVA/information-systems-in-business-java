package ru.edu.pr07;

public class ExpressPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 10.0;
    public static final double MAX_DISTANCE_KM = 30.0;
    public static final double BASE_COST = 400.0;
    public static final double PER_KM_RATE = 25.0;
    public static final double PER_KG_RATE = 15.0;

    @Override
    public boolean supports(DeliveryRequest r) {
        return r != null
                && r.weightKg() > 0 && r.weightKg() <= MAX_WEIGHT_KG
                && r.distanceKm() >= 0 && r.distanceKm() <= MAX_DISTANCE_KM;
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        if (!supports(r)) {
            throw new IllegalArgumentException("Экспресс-доставка недоступна для данных параметров");
        }
        return BASE_COST + r.distanceKm() * PER_KM_RATE + r.weightKg() * PER_KG_RATE;
    }
}
