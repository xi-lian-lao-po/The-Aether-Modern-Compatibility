// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：perk/data/ClientMoaSkinPerkData.java）
package com.aetherteam.aether.perk.data;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.network.packet.serverbound.ServerMoaSkinPacket;
import com.aetherteam.aether.perk.CustomizationsOptions;
import com.aetherteam.aether.perk.types.MoaData;
import com.aetherteam.aether.perk.types.MoaSkins;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ClientMoaSkinPerkData extends ClientPerkData<MoaData> {
    public static final ClientMoaSkinPerkData INSTANCE = new com.aetherteam.aether.perk.data.ClientMoaSkinPerkData();
    private static final Map<UUID, MoaData> CLIENT_USER_SKIN_DATA = new HashMap<>();

    @Override
    public void syncFromClient(Player player) {
        if (this.canSync(player)) {
            User user = UserData.Client.getClientUser();
            UUID uuid = player.getUUID();
            UUID lastRiddenMoa = player.getData(AetherDataAttachments.AETHER_PLAYER).getLastRiddenMoa();
            CustomizationsOptions.INSTANCE.load();
            String moaSkinName = CustomizationsOptions.INSTANCE.getMoaSkin();
            Map<String, MoaSkins.MoaSkin> moaSkins = MoaSkins.getMoaSkins();
            Map<UUID, MoaData> userSkinsData = this.getClientPerkData();
            if (moaSkinName != null && !moaSkinName.isEmpty() && moaSkins.containsKey(moaSkinName)) {
                MoaSkins.MoaSkin moaSkin = MoaSkins.getMoaSkins().get(moaSkinName);
                MoaData moaData = new MoaData(lastRiddenMoa, moaSkin);
                if (!userSkinsData.containsKey(uuid)
                        || userSkinsData.get(uuid) == null
                        || (userSkinsData.get(uuid).moaUUID() == null && moaData.moaUUID() != null)
                        || (userSkinsData.get(uuid).moaSkin() == null && moaData.moaSkin() != null)
                        || (userSkinsData.get(uuid).moaUUID() != null && moaData.moaUUID() != null && !Objects.equals(userSkinsData.get(uuid).moaUUID(), moaData.moaUUID()))
                        || (userSkinsData.get(uuid).moaSkin() != null && moaData.moaSkin() != null && !Objects.equals(userSkinsData.get(uuid).moaSkin(), moaData.moaSkin()))) {
                    if (moaSkin.getUserPredicate().test(user)) {
                        com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Apply(player.getUUID(), new MoaData(lastRiddenMoa, moaSkin)));
                    }
                }
            } else if ((moaSkinName == null || moaSkinName.isEmpty()) && userSkinsData.containsKey(uuid) && userSkinsData.get(uuid) != null && (userSkinsData.get(uuid).moaUUID() != null || userSkinsData.get(uuid).moaSkin() != null)) {
                com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Remove(player.getUUID()));
            }
        }
    }

    @Override
    protected Map<UUID, MoaData> getMap() {
        return CLIENT_USER_SKIN_DATA;
    }
}
