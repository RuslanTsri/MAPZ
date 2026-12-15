package ua.ztu.mapz.tempometrics.app;

import java.util.List;

public interface SessionEventLog {
    void append(String sessionId, String event, String resultingState);
    List<String> history(String sessionId);
}
