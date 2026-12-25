// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/resources/registries/AetherMoaTypes.java）
package com.aetherteam.aether.data.resources.registries;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.api.registers.MoaType;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;

import javax.annotation.Nullable;
import java.util.Optional;

public class AetherMoaTypes {
    public static final ResourceKey<Registry<MoaType>> MOA_TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Aether.MODID, "moa_type"));

    public static final ResourceKey<MoaType> BLUE = createKey("blue");
    public static final ResourceKey<MoaType> WHITE = createKey("white");
    public static final ResourceKey<MoaType> BLACK = createKey("black");

    private static ResourceKey<MoaType> createKey(String name) {
        return ResourceKey.create(AetherMoaTypes.MOA_TYPE_REGISTRY_KEY, Identifier.fromNamespaceAndPath(Aether.MODID, name));
    }

    @Nullable
    public static ResourceKey<MoaType> getResourceKey(RegistryAccess registryAccess, String location) {
        return getResourceKey(registryAccess, Identifier.parse(location));
    }

    @Nullable
    public static ResourceKey<MoaType> getResourceKey(RegistryAccess registryAccess, Identifier location) {
        MoaType moaType = getMoaType(registryAccess, location);
        if (moaType != null) {
            return registryAccess.lookupOrThrow(AetherMoaTypes.MOA_TYPE_REGISTRY_KEY).getResourceKey(moaType).orElse(null);
        } else {
            return null;
        }
    }

    @Nullable
    public static ResourceKey<MoaType> getResourceKey(RegistryAccess registryAccess, MoaType moaType) {
        return registryAccess.lookupOrThrow(AetherMoaTypes.MOA_TYPE_REGISTRY_KEY).getResourceKey(moaType).orElse(null);
    }

    @Nullable
    public static MoaType getMoaType(RegistryAccess registryAccess, String location) {
        return getMoaType(registryAccess, Identifier.parse(location));
    }

    @Nullable
    public static MoaType getMoaType(RegistryAccess registryAccess, Identifier location) {
        return registryAccess.lookupOrThrow(AetherMoaTypes.MOA_TYPE_REGISTRY_KEY).getValue(location);
    }

    public static MoaType getWeightedChance(RegistryAccess registryAccess, RandomSource random) {
        Registry<MoaType> moaTypeRegistry = registryAccess.lookupOrThrow(AetherMoaTypes.MOA_TYPE_REGISTRY_KEY);
        WeightedList.Builder<MoaType> weightedListBuilder = WeightedList.builder();
        moaTypeRegistry.listElements().forEach((moaType) -> weightedListBuilder.add(moaType.value(), moaType.value().spawnChance()));
        WeightedList<MoaType> weightedList = weightedListBuilder.build();
        Optional<MoaType> moaType = weightedList.getRandom(random);
        return moaType.orElse(moaTypeRegistry.getValue(AetherMoaTypes.BLUE));
    }
}
