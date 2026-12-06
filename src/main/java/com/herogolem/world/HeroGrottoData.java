package com.herogolem.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HeroGrottoData extends SavedData {
    private final Set<String> built = new HashSet<>();
    private final Map<String, int[]> sanctums = new HashMap<>();
    private final Set<String> announced = new HashSet<>();

    public static HeroGrottoData load(CompoundTag tag) {
        HeroGrottoData data = new HeroGrottoData();
        readList(tag, "Built", data.built);
        readList(tag, "Announced", data.announced);
        CompoundTag map = tag.getCompound("Sanctums");
        for (String key : map.getAllKeys()) {
            int[] pos = map.getIntArray(key);
            if (pos.length == 3) {
                data.sanctums.put(key, pos);
            }
        }
        return data;
    }

    private static void readList(CompoundTag tag, String name, Set<String> target) {
        ListTag list = tag.getList(name, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            target.add(list.getString(i));
        }
    }

    private static ListTag writeList(Set<String> source) {
        ListTag list = new ListTag();
        for (String value : source) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("Built", writeList(built));
        tag.put("Announced", writeList(announced));
        CompoundTag map = new CompoundTag();
        for (Map.Entry<String, int[]> entry : sanctums.entrySet()) {
            map.putIntArray(entry.getKey(), entry.getValue());
        }
        tag.put("Sanctums", map);
        return tag;
    }

    public boolean hasGrotto(String key) { return built.contains(key); }

    public void addGrotto(String key) {
        built.add(key);
        setDirty();
    }

    public void setSanctum(String key, int x, int y, int z) {
        sanctums.put(key, new int[]{x, y, z});
        setDirty();
    }

    public boolean isNearSanctum(double x, double y, double z) {
        for (int[] pos : sanctums.values()) {
            double dx = x - pos[0];
            double dy = y - pos[1];
            double dz = z - pos[2];
            if (dx * dx + dy * dy + dz * dz < 24.0D * 24.0D) {
                return true;
            }
        }
        return false;
    }

    public boolean announce(String key) {
        if (announced.contains(key)) {
            return false;
        }
        announced.add(key);
        setDirty();
        return true;
    }
}
