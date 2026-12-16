package com.meliutils;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class MeliConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ANTICHEAT_ENABLED;
    public static final ForgeConfigSpec.IntValue TIMEOUT_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> KEYWORDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("anticheat");
        ANTICHEAT_ENABLED = b.comment("Activa la verificacion de clientes no permitidos al entrar al server")
                .define("enabled", true);
        TIMEOUT_SECONDS = b.comment("Segundos que tiene el cliente para responder a la verificacion antes de ser expulsado")
                .defineInRange("timeoutSeconds", 15, 5, 120);
        KEYWORDS = b.comment("Palabras (en minusculas) que, si aparecen en mods, archivos, argumentos de Java o hilos del cliente, causan expulsion")
                .defineList("blockedKeywords", List.of("doomsday"), o -> o instanceof String);
        b.pop();
        SPEC = b.build();
    }
}
