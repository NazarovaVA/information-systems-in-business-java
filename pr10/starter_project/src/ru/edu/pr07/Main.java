package ru.edu.pr07;

public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск проверок ПР10:");
        runChecks();
    }

    public static void runChecks() {
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());

        // 1. Корректное типовое значение (стандартная доставка и самовывоз)
        double standardCost = service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 10, 5, 1500));
        if (standardCost != 300.0) throw new AssertionError(); // 200 + 10*10
        double pickupCost = service.calculate(new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 1000));
        if (pickupCost != 0.0) throw new AssertionError();
        System.out.println("PASS: Типовой расчёт STANDARD (300.0) и PICKUP (0.0) выполнен верно");

        // 2. Нижняя граница минимальной стоимости (Вариант 2: MIN_COST = 15.0)
        // При дистанции 3 км расчёт 3 * 2.0 = 6.0 < 15.0 -> срабатывает минимальный порог 15.0
        double postMinCost = service.calculate(new DeliveryRequest(DeliveryType.POST, 3, 2, 500));
        if (postMinCost != 15.0) throw new AssertionError();
        System.out.println("PASS: Нижняя граница минимальной стоимости POST (15.0, Вариант 2) соблюдена");

        // 3. Превышение порога минимальной стоимости и верхняя граница веса
        // При дистанции 20 км расчёт 20 * 2.0 = 40.0 > 15.0 -> возвращается 40.0
        double postNormalCost = service.calculate(new DeliveryRequest(DeliveryType.POST, 20, 15, 500));
        if (postNormalCost != 40.0) throw new AssertionError();
        System.out.println("PASS: Расчёт POST выше минимума (40.0) и граничный вес 15 кг разрешены");

        // 4. Превышение верхней границы веса (невозможная доставка -> исключение)
        try {
            service.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 5, 12, 2000)); // лимит 10 кг
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Превышение лимита веса для EXPRESS заблокировано");
        }

        // 5. Пустое / отсутствующее значение (null тип или null запрос)
        try {
            service.calculate(new DeliveryRequest(null, 5, 2, 1000));
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Пустой тип доставки (null) заблокирован");
        }

        try {
            service.calculate(null);
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Пустой запрос (null) и null-тип доставки заблокированы");
        }

        // 6. Значение неверного формата (отрицательное расстояние или нулевой вес)
        try {
            service.calculate(new DeliveryRequest(DeliveryType.STANDARD, -5, 2, 1000));
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Отрицательное расстояние заблокировано");
        }

        // 7. Проверка бесплатной доставки при крупном заказе (конфликт/особое условие)
        double freeStandard = service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 15, 5, 3500));
        if (freeStandard != 0.0) throw new AssertionError();
        System.out.println("PASS: Бесплатная доставка STANDARD при заказе >= 3000 работает корректно");
    }
}
