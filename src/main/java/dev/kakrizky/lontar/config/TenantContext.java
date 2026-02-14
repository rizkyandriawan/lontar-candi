package dev.kakrizky.lontar.config;

import dev.kakrizky.lontar.entity.Publication;

/**
 * ThreadLocal holder for the current user's publication (tenant).
 */
public final class TenantContext {

    private static final ThreadLocal<Publication> CURRENT = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(Publication publication) {
        CURRENT.set(publication);
    }

    public static Publication get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
