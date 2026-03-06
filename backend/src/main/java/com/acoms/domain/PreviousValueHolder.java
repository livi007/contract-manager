package com.acoms.domain;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores the "before" snapshot of an Obligation keyed by its ID string.
 * Used by ObligationAuditListener.onPreUpdate → onPostUpdate handoff.
 */
final class PreviousValueHolder {
    private static final ThreadLocal<Map<String, Map<String, Object>>> STORE = ThreadLocal
            .withInitial(ConcurrentHashMap::new);

    static void set(String id, Map<String, Object> value) {
        STORE.get().put(id, value);
    }

    static Map<String, Object> get(String id) {
        return STORE.get().get(id);
    }

    static void clear(String id) {
        STORE.get().remove(id);
    }
}
