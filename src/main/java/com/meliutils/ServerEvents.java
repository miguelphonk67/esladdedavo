package com.meliutils;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.Collection;

public class ServerEvents {

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();
        d.register(Commands.literal("ragelock")
                .requires(s -> s.hasPermission(2) && CoreApi.ok())
                .then(Commands.literal("on")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(c -> set(c, true))))
                .then(Commands.literal("off")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(c -> set(c, false))))
                .then(Commands.literal("list").executes(this::list)));
        d.register(Commands.literal("meliutils")
                .requires(src -> src.hasPermission(2) && CoreApi.ok())
                .then(Commands.literal("scan")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(c -> {
                                    var players = EntityArgument.getPlayers(c, "targets");
                                    for (ServerPlayer p : players) AntiCheat.request(p);
                                    c.getSource().sendSuccess(() -> Component.literal(
                                            "Verificacion enviada a " + players.size() + " jugador(es)"), true);
                                    return players.size();
                                })))
                .then(Commands.literal("mods")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(c -> ModsCheck.request(c.getSource(), EntityArgument.getPlayer(c, "target"))))));
    }

    private int set(CommandContext<CommandSourceStack> c, boolean value) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "targets");
        LockData data = LockData.get(c.getSource().getServer());
        for (ServerPlayer p : players) {
            data.set(p.getUUID(), value);
            Net.CH.send(PacketDistributor.PLAYER.with(() -> p), new LockPacket(value));
        }
        c.getSource().sendSuccess(() -> Component.literal(
                "Anti-ragequit " + (value ? "ACTIVADO" : "DESACTIVADO") + " para " + players.size() + " jugador(es)"), true);
        return players.size();
    }

    private int list(CommandContext<CommandSourceStack> c) {
        var server = c.getSource().getServer();
        LockData data = LockData.get(server);
        StringBuilder sb = new StringBuilder();
        for (var id : data.all()) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (sb.length() > 0) sb.append(", ");
            sb.append(p != null ? p.getGameProfile().getName() : id + " (offline)");
        }
        String out = sb.length() == 0 ? "Nadie está bloqueado" : "Bloqueados: " + sb;
        c.getSource().sendSuccess(() -> Component.literal(out), false);
        return data.all().size();
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!CoreApi.ok()) return;
        if (e.getEntity() instanceof ServerPlayer p && LockData.get(p.server).isLocked(p.getUUID())) {
            Net.CH.send(PacketDistributor.PLAYER.with(() -> p), new LockPacket(true));
        }
        if (e.getEntity() instanceof ServerPlayer sp) AntiCheat.request(sp);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) { AntiCheat.tick(e.getServer()); ModsCheck.tick(e.getServer()); }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) { AntiCheat.forget(sp.getUUID()); ModsCheck.forget(sp.getUUID()); }
        if (e.getEntity() instanceof ServerPlayer p && LockData.get(p.server).isLocked(p.getUUID())) {
            Component msg = Component.literal("[MeliUtils] " + p.getGameProfile().getName()
                    + " se desconectó estando bloqueado.");
            for (ServerPlayer op : p.server.getPlayerList().getPlayers()) {
                if (op.hasPermissions(2)) op.sendSystemMessage(msg);
            }
        }
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent e) {
        if (!CoreApi.ok()) {
            com.mojang.logging.LogUtils.getLogger().error(
                    "[MeliUtils] DESACTIVADO: falta MeliCore en el servidor.");
        }
    }
}
