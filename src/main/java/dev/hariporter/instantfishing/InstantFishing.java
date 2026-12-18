package dev.hariporter.instantfishing;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(InstantFishing.ID)
public final class InstantFishing{
    public static final String ID="instantfishing";
    public static final String FILE="instant-fishing-neoforge.toml";
    private static final ModConfigSpec.Builder B=new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue ENABLED=B.comment("Automatically reel the exact original vanilla rod only at the first native wet fishing opportunity. False is ordinary vanilla fishing.").define("instantCatch",true);
    private static final ModConfigSpec SPEC=B.build();
    public InstantFishing(ModContainer c){c.registerConfig(ModConfig.Type.COMMON,SPEC,FILE);}
    public static boolean enabled(){return !SPEC.isLoaded()||ENABLED.get();}
}
