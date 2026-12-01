package ua.ztu.mapz.delivery.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Журнал у памʼяті — для локального запуску без бази даних. */
public class InMemoryCourierEventLog implements CourierEventLog {
    private final Map<String, List<String>> log = new ConcurrentHashMap<>();

    @Override
    public void append(String courierId, String event, String newState) {
        log.computeIfAbsent(courierId, k -> new ArrayList<>()).add(event + " -> " + newState);
    }

    @Override
    public List<String> history(String courierId) {
        return List.copyOf(log.getOrDefault(courierId, List.of()));
    }
}
