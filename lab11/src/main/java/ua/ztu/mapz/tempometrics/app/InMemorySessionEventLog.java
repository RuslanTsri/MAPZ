package ua.ztu.mapz.tempometrics.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemorySessionEventLog implements SessionEventLog {
    private final Map<String, List<String>> storage = new ConcurrentHashMap<>();

    @Override
    public void append(String sessionId, String event, String resultingState) {
        storage.computeIfAbsent(sessionId, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(event + "->" + resultingState);
    }

    @Override
    public List<String> history(String sessionId) {
        return storage.getOrDefault(sessionId, Collections.emptyList());
    }
}
