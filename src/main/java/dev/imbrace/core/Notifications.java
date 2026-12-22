package dev.imbrace.core;

import java.util.ArrayList;
import java.util.List;

/** Tiny toast queue shown by the Overlay module. */
public final class Notifications {
    public static final long LIFETIME_MS = 2200;

    public record Toast(String text, long createdMs) {}

    private static final List<Toast> TOASTS = new ArrayList<>();

    private Notifications() {}

    public static void push(String text) {
        TOASTS.add(new Toast(text, System.currentTimeMillis()));
        if (TOASTS.size() > 5) TOASTS.remove(0);
    }

    public static List<Toast> active() {
        long now = System.currentTimeMillis();
        TOASTS.removeIf(t -> now - t.createdMs() > LIFETIME_MS);
        return TOASTS;
    }
}
