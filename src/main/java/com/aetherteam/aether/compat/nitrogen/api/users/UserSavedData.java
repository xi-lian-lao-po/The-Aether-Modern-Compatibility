// 内置 Nitrogen 用户信息世界存档数据
package com.aetherteam.aether.compat.nitrogen.api.users;

import com.aetherteam.aether.compat.nitrogen.NitrogenCompat;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class UserSavedData extends SavedData {
    public static final Codec<UserSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, User.CODEC).fieldOf("stored_users").forGetter(UserSavedData::getStoredUsers)
    ).apply(instance, map -> new UserSavedData(new HashMap<>(map))));

    public static final SavedDataType<UserSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(NitrogenCompat.MODID, "nitrogen_users"),
            UserSavedData::new,
            CODEC
    );

    private final Map<UUID, User> storedUsers;

    private UserSavedData() {
        this(new HashMap<>());
    }

    private UserSavedData(Map<UUID, User> storedUsers) {
        this.storedUsers = storedUsers;
    }

    Map<UUID, User> getStoredUsers() {
        return ImmutableMap.copyOf(this.storedUsers);
    }

    void modifyStoredUsers(UUID uuid, User user) {
        this.storedUsers.put(uuid, user);
        this.setDirty();
    }

    void removeStoredUsers(UUID uuid) {
        this.storedUsers.remove(uuid);
        this.setDirty();
    }
}
