// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：perk/data/PerkSavedData.java）
package com.aetherteam.aether.perk.data;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.perk.types.DeveloperGlow;
import com.aetherteam.aether.perk.types.Halo;
import com.aetherteam.aether.perk.types.MoaData;
import com.aetherteam.aether.perk.types.MoaSkins;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PerkSavedData extends SavedData {
    public static final String FILE_NAME = "perks";

    private static final Codec<MoaData> MOA_DATA_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.optionalFieldOf("MoaUUID").forGetter(data -> Optional.ofNullable(data.moaUUID())),
            Codec.STRING.optionalFieldOf("MoaSkin").forGetter(data -> Optional.ofNullable(data.moaSkin()).map(MoaSkins.MoaSkin::getId))
    ).apply(instance, (moaUUID, skinId) -> new MoaData(
            moaUUID.orElse(null),
            skinId.map(id -> MoaSkins.getMoaSkins().get(id)).orElse(null)
    )));

    private static final Codec<Halo> HALO_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("HexColor").forGetter(halo -> Optional.ofNullable(halo.hexColor()))
    ).apply(instance, hexColor -> new Halo(hexColor.orElse(null))));

    private static final Codec<DeveloperGlow> DEVELOPER_GLOW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("HexColor").forGetter(glow -> Optional.ofNullable(glow.hexColor()))
    ).apply(instance, hexColor -> new DeveloperGlow(hexColor.orElse(null))));

    public static final Codec<PerkSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, MOA_DATA_CODEC).optionalFieldOf("StoredSkinData", Map.of()).forGetter(PerkSavedData::getStoredSkinData),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, HALO_CODEC).optionalFieldOf("StoredHaloData", Map.of()).forGetter(PerkSavedData::getStoredHaloData),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, DEVELOPER_GLOW_CODEC).optionalFieldOf("StoredDeveloperGlowData", Map.of()).forGetter(PerkSavedData::getStoredDeveloperGlowData)
    ).apply(instance, PerkSavedData::new));

    public static final SavedDataType<PerkSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Aether.MODID, FILE_NAME),
            PerkSavedData::create,
            CODEC
    );

    private final Map<UUID, MoaData> storedSkinData;
    private final Map<UUID, Halo> storedHaloData;
    private final Map<UUID, DeveloperGlow> storedDeveloperGlowData;

    private PerkSavedData() {
        this.storedSkinData = new HashMap<>();
        this.storedHaloData = new HashMap<>();
        this.storedDeveloperGlowData = new HashMap<>();
    }

    private PerkSavedData(Map<UUID, MoaData> skinData, Map<UUID, Halo> haloData, Map<UUID, DeveloperGlow> glowData) {
        this.storedSkinData = new HashMap<>(skinData);
        this.storedHaloData = new HashMap<>(haloData);
        this.storedDeveloperGlowData = new HashMap<>(glowData);
    }

    public static PerkSavedData create() {
        return new PerkSavedData();
    }

    public static PerkSavedData compute(SavedDataStorage dataStorage) {
        return dataStorage.computeIfAbsent(TYPE);
    }

    Map<UUID, MoaData> getStoredSkinData() {
        return ImmutableMap.copyOf(this.storedSkinData);
    }

    void modifyStoredSkinData(UUID uuid, MoaData moaData) {
        this.storedSkinData.put(uuid, moaData);
        this.setDirty();
    }

    void removeStoredSkinData(UUID uuid) {
        this.storedSkinData.remove(uuid);
        this.setDirty();
    }

    Map<UUID, Halo> getStoredHaloData() {
        return ImmutableMap.copyOf(this.storedHaloData);
    }

    void modifyStoredHaloData(UUID uuid, Halo halo) {
        this.storedHaloData.put(uuid, halo);
        this.setDirty();
    }

    void removeStoredHaloData(UUID uuid) {
        this.storedHaloData.remove(uuid);
        this.setDirty();
    }

    Map<UUID, DeveloperGlow> getStoredDeveloperGlowData() {
        return ImmutableMap.copyOf(this.storedDeveloperGlowData);
    }

    void modifyStoredDeveloperGlowData(UUID uuid, DeveloperGlow developerGlow) {
        this.storedDeveloperGlowData.put(uuid, developerGlow);
        this.setDirty();
    }

    void removeStoredDeveloperGlowData(UUID uuid) {
        this.storedDeveloperGlowData.remove(uuid);
        this.setDirty();
    }
}
