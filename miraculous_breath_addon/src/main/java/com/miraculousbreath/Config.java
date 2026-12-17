package com.miraculousbreath;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.ConfigValue<String> NAMESPACE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PREFIXES;

    private static final List<String> DEFAULT_PREFIXES = List.of(
            "yoyo",
            "cat_staff",
            "butterfly_cane",
            "flute",
            "turtle_shield",
            "bee_spinning_top",
            "peacock_fan",
            "snake_lyre",
            "rabbit_umbrella"
    );

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        NAMESPACE = b.comment("Mod id (item namespace) of Nastia's Miracle Stones.")
                .define("namespace", "nastyas_miracle_stones_mod");
        PREFIXES = b.comment("Any item in that namespace whose name STARTS WITH one of these counts as a weapon",
                        "that can use breathing mode. Add more lines here to support more weapons.")
                .defineListAllowEmpty("weaponPrefixes", DEFAULT_PREFIXES, o -> o instanceof String);
        SPEC = b.build();
    }

    private Config() {}
}
