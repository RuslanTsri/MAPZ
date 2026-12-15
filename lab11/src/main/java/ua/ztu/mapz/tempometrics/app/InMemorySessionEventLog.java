package ua.ztu.mapz.tempometrics.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemorySessionEventLog implements SessionEventLog {
    private final Map<String, List<String>> store = new ConcurrentHashMap<>();

    @Override
    public void append(String sessionId, String event, String resultingState) {
        store.computeIfAbsent(sessionId, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(event + " -> " + resultingState);
    }

    @Override
    public List<String> history(String sessionId) {
        return store.getOrDefault(sessionId, Collections.emptyList());
    }
}
