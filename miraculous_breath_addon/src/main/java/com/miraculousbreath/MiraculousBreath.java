package com.miraculousbreath;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(MiraculousBreath.MODID)
public class MiraculousBreath {
    public static final String MODID = "miraculous_breath";

    public MiraculousBreath() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        Network.register();
    }
}
