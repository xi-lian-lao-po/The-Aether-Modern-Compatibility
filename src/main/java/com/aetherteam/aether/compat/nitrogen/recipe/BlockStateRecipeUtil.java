// 内置 Nitrogen 方块状态配方工具
package com.aetherteam.aether.compat.nitrogen.recipe;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;

public final class BlockStateRecipeUtil {
    public static Codec<ResourceKey<Biome>> RESOURCE_KEY_CODEC = Codec.STRING.comapFlatMap((to) -> !to.startsWith("#")
        ? DataResult.success(ResourceKey.create(Registries.BIOME, Identifier.parse(to)))
        : DataResult.error(() -> "Value is not a resource key"), (from) -> from.identifier().toString());
    public static Codec<TagKey<Biome>> TAG_KEY_CODEC = Codec.STRING.comapFlatMap((to) -> to.startsWith("#")
        ? DataResult.success(TagKey.create(Registries.BIOME, Identifier.parse(to.replace("#", ""))))
        : DataResult.error(() -> "Value is not a tag key"), (from) -> "#" + from.location());
    public static Codec<Either<ResourceKey<Biome>, TagKey<Biome>>> KEY_CODEC = Codec.xor(RESOURCE_KEY_CODEC, TAG_KEY_CODEC);
    public static StreamCodec<RegistryFriendlyByteBuf, Either<ResourceKey<Biome>, TagKey<Biome>>> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(KEY_CODEC);

    public static void executeFunction(Level level, BlockPos pos, Optional<CacheableFunction> function) {
        if (level instanceof ServerLevel serverLevel) {
            function.ifPresent((cacheableFunction) -> {
                MinecraftServer minecraftServer = serverLevel.getServer();
                cacheableFunction.get(minecraftServer.getFunctions()).ifPresent(command -> {
                    CommandSourceStack context = minecraftServer.getFunctions().getGameLoopSender()
                        .withPosition(Vec3.atBottomCenterOf(pos))
                        .withLevel(serverLevel);
                    minecraftServer.getFunctions().execute(command, context);
                });
            });
        }
    }

    public static Optional<CacheableFunction> buildFunction(Optional<Identifier> functionLocation) {
        return functionLocation.map(CacheableFunction::new);
    }

    public static void writePair(FriendlyByteBuf buffer, BlockPropertyPair pair) {
        Identifier blockLocation = BuiltInRegistries.BLOCK.getKey(pair.block());
        if (pair.block().defaultBlockState().isAir() && pair.properties().isEmpty()) {
            buffer.writeBoolean(false);
        } else {
            buffer.writeBoolean(true);
            buffer.writeUtf(blockLocation.toString());
            buffer.writeOptional(pair.properties(), ((friendlyByteBuf, propertyComparableMap) -> {
                CompoundTag tag = new CompoundTag();
                for (Property.Value<?> entry : propertyComparableMap) {
                    Property<?> property = entry.property();
                    tag.putString(property.getName(), getName(property, entry.value()));
                }
                friendlyByteBuf.writeNbt(tag);
            }));
        }
    }

    @SuppressWarnings("unchecked")
    public static BlockPropertyPair readPair(FriendlyByteBuf buffer) {
        if (!buffer.readBoolean()) {
            return BlockPropertyPair.of(Blocks.AIR, Optional.empty());
        } else {
            String blockString = buffer.readUtf();
            Identifier blockLocation = Identifier.parse(blockString);
            Block block = BuiltInRegistries.BLOCK.getValue(blockLocation);

            Optional<HashSet<Property.Value<?>>> propertiesOptional = buffer.readOptional((friendlyByteBuf -> {
                HashSet<Property.Value<?>> properties = new HashSet<>();
                CompoundTag tag = friendlyByteBuf.readNbt();
                if (tag != null) {
                    for (String propertyName : tag.keySet()) {
                        Property<?> property = block.getStateDefinition().getProperty(propertyName);
                        if (property != null) {
                            Optional<Comparable<?>> comparable = (Optional<Comparable<?>>) property.getValue(tag.getStringOr(propertyName, ""));
                            comparable.ifPresent(value -> properties.add(new Property.Value(property, value)));
                        }
                    }
                }
                return properties;
            }));

            return BlockPropertyPair.of(block, propertiesOptional);
        }
    }

    public static void biomeKeyToJson(JsonObject json, Optional<ResourceKey<Biome>> biomeKey) {
        biomeKey.ifPresent((key) -> json.addProperty("biome", key.identifier().toString()));
    }

    public static void biomeTagToJson(JsonObject json, Optional<TagKey<Biome>> biomeTag) {
        biomeTag.ifPresent((tag) -> json.addProperty("biome", "#" + tag.location()));
    }

    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>, V extends T> BlockState setHelper(Property.Value<?> properties, BlockState state) {
        return state.setValue((Property<T>) properties.property(), (V) properties.value());
    }

    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> String getName(Property<T> property, Comparable<?> value) {
        return property.getName((T) value);
    }
}
