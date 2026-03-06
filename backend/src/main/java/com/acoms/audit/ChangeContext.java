package com.acoms.audit;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Thread-local carrier for the current request's audit context.
 *
 * Usage (in a service method before saving):
 *   ChangeContext.set("User corrected deadline after legal review", userId, false);
 *   obligationRepository.save(obligation);
 *   ChangeContext.clear();
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ChangeContext {

    private static final ThreadLocal<ChangeContextHolder> CONTEXT = new ThreadLocal<>();

    public static void set(String changeReason, UUID userId, boolean isAiGenerated) {
        CONTEXT.set(new ChangeContextHolder(changeReason, userId, isAiGenerated));
    }

    public static ChangeContextHolder get() {
        return CONTEXT.get();
    }

    /** Must be called in a finally block to avoid context leaking across requests. */
    public static void clear() {
        CONTEXT.remove();
    }

    public record ChangeContextHolder(String changeReason, UUID userId, boolean isAiGenerated) {}
}
