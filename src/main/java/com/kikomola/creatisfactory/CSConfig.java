package com.kikomola.creatisfactory;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CSConfig {
    private static final ModConfigSpec.Builder SERVER = new ModConfigSpec.Builder();

    static {
        SERVER.comment("Contador de cinta / Belt counter").push("beltCounter");
    }

    /** Caudal (items/min) con el que un contador recién colocado emite redstone 15. */
    public static final ModConfigSpec.IntValue BELT_COUNTER_DEFAULT_MAX = SERVER
            .comment("Default flow (items/min) at which a newly placed Belt Counter outputs a full redstone signal (15).",
                    "Each counter can be tuned in-game with the value box on its top.")
            .defineInRange("defaultMaxRate", 240, 1, 1000);

    static {
        SERVER.pop();
    }

    static {
        SERVER.comment("Meteoritos / Meteors").push("meteors");
    }

    public static final ModConfigSpec.BooleanValue METEORS_ENABLED = SERVER
            .comment("Whether meteors fall after the Optics phase of the Great Astrolabe is built.",
                    "If disabled, meteoric iron can only be obtained with commands or other mods.")
            .define("enabled", true);

    public static final ModConfigSpec.IntValue METEOR_INTERVAL = SERVER
            .comment("Average ticks between meteors (24000 = one Minecraft day). Each wait varies by ±25%.")
            .defineInRange("interval", 24000, 1200, 1_000_000);

    public static final ModConfigSpec.IntValue METEOR_WARNING = SERVER
            .comment("Ticks between the warning (and the detector mark) and the impact.")
            .defineInRange("warningTicks", 2400, 200, 24000);

    static {
        SERVER.pop();
        SERVER.comment("Progresión / Progression").push("progression");
    }

    public static final ModConfigSpec.DoubleValue DELIVERY_MULTIPLIER = SERVER
            .comment("Multiplier applied to every tier and phase delivery amount (0.25 = quarter, 2 = double).")
            .defineInRange("deliveryMultiplier", 1.0, 0.01, 100.0);

    public static final ModConfigSpec.BooleanValue LOCK_UNREACHED_TIERS = SERVER
            .comment("Whether blocks from tiers not yet reached can't be placed in survival.")
            .define("lockUnreachedTiers", true);

    static {
        SERVER.pop();
    }

    public static final ModConfigSpec SERVER_SPEC = SERVER.build();

    private CSConfig() {
    }
}
