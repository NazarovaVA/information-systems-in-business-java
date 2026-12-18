package ru.edu.pr07;

public record DeliveryRequest(DeliveryType type, double distanceKm, double weightKg, double orderAmount) {
    public DeliveryRequest {
        if (type == null) {
            throw new IllegalArgumentException("Тип доставки не может быть null");
        }
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Расстояние не может быть отрицательным");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Вес заказа должен быть больше 0");
        }
        if (orderAmount < 0) {
            throw new IllegalArgumentException("Сумма заказа не может быть отрицательной");
        }
    }
}
