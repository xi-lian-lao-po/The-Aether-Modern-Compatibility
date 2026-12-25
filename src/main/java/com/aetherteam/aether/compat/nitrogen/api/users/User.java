// 内置 Nitrogen 赞助者与身份数据模型（保留可空读取接口以兼容天境特权逻辑）
package com.aetherteam.aether.compat.nitrogen.api.users;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public final class User {
    public static final Codec<User> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Tier.CODEC.optionalFieldOf("highest_past_tier").forGetter(u -> Optional.ofNullable(u.highestPastTier)),
            Tier.CODEC.optionalFieldOf("current_tier").forGetter(u -> Optional.ofNullable(u.currentTier)),
            Codec.STRING.fieldOf("renewal_data").forGetter(User::getRenewalDate),
            Group.CODEC.optionalFieldOf("highest_group").forGetter(u -> Optional.ofNullable(u.highestGroup))
    ).apply(instance, (past, cur, renewal, grp) -> new User(past.orElse(null), cur.orElse(null), renewal, grp.orElse(null))));

    public static final StreamCodec<FriendlyByteBuf, User> STREAM_CODEC = StreamCodec.composite(
            Tier.STREAM_CODEC.apply(ByteBufCodecs::optional), u -> Optional.ofNullable(u.highestPastTier),
            Tier.STREAM_CODEC.apply(ByteBufCodecs::optional), u -> Optional.ofNullable(u.currentTier),
            ByteBufCodecs.STRING_UTF8, User::getRenewalDate,
            Group.STREAM_CODEC.apply(ByteBufCodecs::optional), u -> Optional.ofNullable(u.highestGroup),
            (past, cur, renewal, grp) -> new User(past.orElse(null), cur.orElse(null), renewal, grp.orElse(null))
    );

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    @Nullable
    private Tier highestPastTier;
    @Nullable
    private Tier currentTier;
    private String renewalDate;
    @Nullable
    private Group highestGroup;

    public User(@Nullable Tier highestPastTier, @Nullable Tier currentTier, String renewalDate, @Nullable Group highestGroup) {
        this.highestPastTier = highestPastTier;
        this.currentTier = currentTier;
        this.renewalDate = renewalDate;
        this.highestGroup = highestGroup;
    }

    @Nullable
    public Tier getHighestPastTier() {
        return this.highestPastTier;
    }

    public int getHighestPastTierLevel() {
        return this.highestPastTier != null ? this.highestPastTier.getLevel() : 0;
    }

    @Nullable
    public Tier getCurrentTier() {
        return this.currentTier;
    }

    public int getCurrentTierLevel() {
        return this.currentTier != null ? this.currentTier.getLevel() : 0;
    }

    public String getRenewalDate() {
        return this.renewalDate;
    }

    @Nullable
    public Group getHighestGroup() {
        return this.highestGroup;
    }

    public enum Tier implements StringRepresentable {
        HUMAN(0, 2429462, Component.translatable("nitrogen_internals.patreon.tier.human")),
        ASCENTAN(1, 616325, Component.translatable("nitrogen_internals.patreon.tier.ascentan")),
        VALKYRIE(2, 616326, Component.translatable("nitrogen_internals.patreon.tier.valkyrie")),
        ARKENZUS(3, 616327, Component.translatable("nitrogen_internals.patreon.tier.arkenzus"));

        public static final Codec<Tier> CODEC = StringRepresentable.fromEnum(Tier::values);
        public static final StreamCodec<FriendlyByteBuf, Tier> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Tier::name, Tier::valueOf);

        private final int level;
        private final int id;
        private final Component displayName;

        Tier(int level, int id, Component displayName) {
            this.level = level;
            this.id = id;
            this.displayName = displayName;
        }

        public int getLevel() {
            return this.level;
        }

        public int getId() {
            return this.id;
        }

        public Component getDisplayName() {
            return this.displayName;
        }

        @Nullable
        public static Tier byId(int id) {
            return switch (id) {
                case 2429462 -> HUMAN;
                case 616325 -> ASCENTAN;
                case 616326 -> VALKYRIE;
                case 616327 -> ARKENZUS;
                default -> null;
            };
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Group implements StringRepresentable {
        AETHER_TEAM(7),
        MODDING_LEGACY(6),
        CONTRIBUTOR(5),
        LEGACY_CONTRIBUTOR(4),
        STAFF(3),
        CELEBRITY(2),
        TRANSLATOR(1);

        public static final Codec<Group> CODEC = StringRepresentable.fromEnum(Group::values);
        public static final StreamCodec<FriendlyByteBuf, Group> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Group::name, Group::valueOf);

        private final int level;

        Group(int level) {
            this.level = level;
        }

        public int getLevel() {
            return this.level;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
