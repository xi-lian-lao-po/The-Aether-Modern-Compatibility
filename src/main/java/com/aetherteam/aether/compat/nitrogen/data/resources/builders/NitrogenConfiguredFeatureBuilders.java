// 内置 Nitrogen 随机斑块地物配置（补足 MC 26.1.2 移除的 RandomPatchConfiguration，100% 兼容天境原包草丛与花丛地物）
package com.aetherteam.aether.compat.nitrogen.data.resources.builders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class NitrogenConfiguredFeatureBuilders {
    public static final Feature<RandomPatchConfiguration> RANDOM_PATCH_FEATURE = new RandomPatchFeature(RandomPatchConfiguration.CODEC);

    private NitrogenConfiguredFeatureBuilders() {}

    public static RandomPatchConfiguration grassPatch(BlockStateProvider state, int tries) {
        return new RandomPatchConfiguration(tries, 7, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(state)));
    }

    public static RandomPatchConfiguration tallGrassPatch(BlockStateProvider state) {
        return new RandomPatchConfiguration(96, 7, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(state)));
    }

    public record RandomPatchConfiguration(int tries, int xzSpread, int ySpread, Holder<PlacedFeature> feature) implements FeatureConfiguration {
        public static final Codec<RandomPatchConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("tries").orElse(128).forGetter(RandomPatchConfiguration::tries),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("xz_spread").orElse(7).forGetter(RandomPatchConfiguration::xzSpread),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("y_spread").orElse(3).forGetter(RandomPatchConfiguration::ySpread),
                PlacedFeature.CODEC.fieldOf("feature").forGetter(RandomPatchConfiguration::feature)
        ).apply(i, RandomPatchConfiguration::new));
    }

    public static class RandomPatchFeature extends Feature<RandomPatchConfiguration> {
        public RandomPatchFeature(Codec<RandomPatchConfiguration> codec) {
            super(codec);
        }

        @Override
        public boolean place(FeaturePlaceContext<RandomPatchConfiguration> context) {
            RandomPatchConfiguration config = context.config();
            RandomSource random = context.random();
            BlockPos origin = context.origin();
            WorldGenLevel level = context.level();
            int placed = 0;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            int xzBound = config.xzSpread() + 1;
            int yBound = config.ySpread() + 1;
            for (int i = 0; i < config.tries(); i++) {
                cursor.setWithOffset(
                        origin,
                        random.nextInt(xzBound) - random.nextInt(xzBound),
                        random.nextInt(yBound) - random.nextInt(yBound),
                        random.nextInt(xzBound) - random.nextInt(xzBound)
                );
                if (config.feature().value().place(level, context.chunkGenerator(), random, cursor)) {
                    placed++;
                }
            }
            return placed > 0;
        }
    }
}
