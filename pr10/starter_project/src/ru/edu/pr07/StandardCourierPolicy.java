package ru.edu.pr07;

public class StandardCourierPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 20.0;
    public static final double MAX_DISTANCE_KM = 50.0;
    public static final double BASE_COST = 200.0;
    public static final double PER_KM_RATE = 10.0;
    public static final double FREE_DELIVERY_THRESHOLD = 3000.0;

    @Override
    public boolean supports(DeliveryRequest r) {
        return r != null
                && r.weightKg() > 0 && r.weightKg() <= MAX_WEIGHT_KG
                && r.distanceKm() >= 0 && r.distanceKm() <= MAX_DISTANCE_KM;
    }

    @Override
    public double calculateCost(DeliveryRequest r) {
        if (!supports(r)) {
            throw new IllegalArgumentException("Стандартная доставка недоступна для данных параметров");
        }
        if (r.orderAmount() >= FREE_DELIVERY_THRESHOLD) {
            return 0.0;
        }
        return BASE_COST + r.distanceKm() * PER_KM_RATE;
    }
}
