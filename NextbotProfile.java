package com.ultimateescape.profile;

/** Immutable configuration for one named Nextbot variant. */
public record NextbotProfile(String id, String name, double speed, float damage, float width, float height) {
    public NextbotProfile {
        if (id == null || !id.matches("[a-z0-9_-]{1,32}")) throw new IllegalArgumentException("Invalid profile id");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        speed = Math.max(0.1D, Math.min(4.0D, speed));
        damage = Math.max(0.0F, Math.min(1000.0F, damage));
        width = Math.max(0.25F, Math.min(4.0F, width));
        height = Math.max(0.5F, Math.min(6.0F, height));
    }
}
