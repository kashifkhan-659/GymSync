package com.gymsync.bl.domain;

import java.util.HashMap;
import java.util.Map;

/**
 * addition (§11.4): hands out the next id per table. Stores call seed() after loading.
 * All three user tables share the sequence "users".
 */
public final class Ids {

    private static final Map<String, Integer> lastIds = new HashMap<>();

    private Ids() {
    }

    public static synchronized int next(String table) {
        return lastIds.merge(table, 1, Integer::sum);
    }

    public static synchronized void seed(String table, int maxId) {
        lastIds.merge(table, maxId, Math::max);
    }
}
