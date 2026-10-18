package com.ceylonguidehub.entity;

public final class Stars {
    private Stars() { }

    public static String of(double rating) {
        int full = (int) Math.max(0, Math.min(5, Math.round(rating)));
        return "\u2605".repeat(full) + "\u2606".repeat(5 - full);
    }
}
