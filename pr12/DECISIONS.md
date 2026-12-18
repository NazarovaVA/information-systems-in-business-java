# Принципиальные решения

1. **Использование чистых конвейеров `Stream API` без мутации входных и внешних коллекций.**
   Все аналитические методы `SalesAnalyticsService` (`topSales`, `maxSale`, `totalsByManager`, `averageByRegion`) работают поверх `sales.stream()` и завершаются стандартными терминальными операциями (`.toList()`, `.max()`, `Collectors.groupingBy(...)`, `.average()`), не изменяя исходный список `sales` и не используя `forEach` с побочными эффектами.

2. **Локализация правил сортировки в композитном `Comparator` и безопасная работа с пустыми данными через `Optional` и `orElse`.**
   Двухуровневая сортировка по сумме и вторичному полю `Sale::id` (Вариант 2) вынесена в единую константу `TOP_SALES_COMPARATOR` в `SalesAnalyticsService`. Для отсутствующих данных `maxSale` возвращает `Optional<Sale>` (`Optional.empty()` на пустом списке), а `averageByRegion` — `0.0` через `.orElse(0.0)`, исключая `NoSuchElementException`.
