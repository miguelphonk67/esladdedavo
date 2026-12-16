package com.meliutils;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Logica de servidor: pide la revision, espera la respuesta y expulsa si no llega o sale algo. */
public class AntiCheat {
    private static final Map<UUID, Long> pending = new HashMap<>();

    public static void request(ServerPlayer p) {
        if (!CoreApi.ok() || !MeliConfig.ANTICHEAT_ENABLED.get()) return;
        List<String> kws = new ArrayList<>(MeliConfig.KEYWORDS.get());
        pending.put(p.getUUID(), p.server.getTickCount() + MeliConfig.TIMEOUT_SECONDS.get() * 20L);
        Net.CH.send(PacketDistributor.PLAYER.with(() -> p), new ScanRequestPacket(kws));
    }

    public static void forget(UUID id) { pending.remove(id); }

    public static void onReport(ServerPlayer p, List<String> findings) {
        if (pending.remove(p.getUUID()) == null) return; // respuesta no pedida: se ignora
        if (findings.isEmpty()) return;
        String what = String.join(", ", findings.subList(0, Math.min(findings.size(), 5)));
        alertOps(p.server, "[MeliUtils] " + p.getGameProfile().getName() + " expulsado, detectado: " + what);
        p.connection.disconnect(Component.literal("MeliUtils: cliente no permitido (" + findings.get(0) + ")"));
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0 || pending.isEmpty()) return;
        Iterator<Map.Entry<UUID, Long>> it = pending.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (server.getTickCount() < en.getValue()) continue;
            it.remove();
            ServerPlayer p = server.getPlayerList().getPlayer(en.getKey());
            if (p != null) {
                alertOps(server, "[MeliUtils] " + p.getGameProfile().getName() + " expulsado: no respondio a la verificacion.");
                p.connection.disconnect(Component.literal("MeliUtils: no se recibio la verificacion del cliente."));
            }
        }
    }

    private static void alertOps(MinecraftServer server, String text) {
        Component msg = Component.literal(text);
        server.sendSystemMessage(msg);
        for (ServerPlayer op : server.getPlayerList().getPlayers()) {
            if (op.hasPermissions(2)) op.sendSystemMessage(msg);
        }
    }
}
