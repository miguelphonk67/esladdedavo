package com.meliutils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Guarda quién está bloqueado, para que siga bloqueado aunque se desconecte y vuelva a entrar. */
public class LockData extends SavedData {
    private final Set<UUID> locked = new HashSet<>();

    public static LockData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(LockData::load, LockData::new, MeliUtils.MODID);
    }

    public static LockData load(CompoundTag tag) {
        LockData d = new LockData();
        ListTag list = tag.getList("locked", Tag.TAG_INT_ARRAY);
        for (Tag t : list) d.locked.add(NbtUtils.loadUUID(t));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (UUID id : locked) list.add(NbtUtils.createUUID(id));
        tag.put("locked", list);
        return tag;
    }

    public boolean isLocked(UUID id) { return locked.contains(id); }

    public void set(UUID id, boolean value) {
        if (value ? locked.add(id) : locked.remove(id)) setDirty();
    }

    public Set<UUID> all() { return locked; }
}
