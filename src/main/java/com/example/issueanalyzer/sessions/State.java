package com.example.issueanalyzer.sessions;

import java.util.HashMap;
import java.util.Map;

/**
 * Simulated state holder to bypass ADK schema generation limitations with ToolContext.
 */
public class State {
    private static final ThreadLocal<Map<String, Object>> state = ThreadLocal.withInitial(HashMap::new);

    public static Map<String, Object> get() {
        return state.get();
    }
}
