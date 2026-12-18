package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory f) {
        if (f == null) {
            throw new IllegalArgumentException("Фабрика политик доставки не может быть null");
        }
        this.factory = f;
    }

    public double calculate(DeliveryRequest r) {
        if (r == null) {
            throw new IllegalArgumentException("Запрос доставки не может быть null");
        }
        DeliveryPolicy p = factory.get(r.type());
        if (!p.supports(r)) {
            throw new IllegalArgumentException("Unsupported delivery");
        }
        return p.calculateCost(r);
    }
}
