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

    public static final ModConfigSpec SERVER_SPEC = SERVER.build();

    private CSConfig() {
    }
}
