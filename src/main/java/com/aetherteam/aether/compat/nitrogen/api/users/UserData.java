// 内置 Nitrogen 用户客户端与服务端数据缓存
package com.aetherteam.aether.compat.nitrogen.api.users;

import com.aetherteam.aether.compat.nitrogen.NitrogenCompat;
import com.aetherteam.aether.compat.nitrogen.network.packet.clientbound.UpdateUserInfoPacket;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class UserData {
    private UserData() {}

    public static class Client {
        private static User CLIENT_USER;

        public static User getClientUser() {
            return CLIENT_USER;
        }

        public static void setClientUser(User clientUser) {
            CLIENT_USER = clientUser;
        }
    }

    public static class Server {
        private static final Map<UUID, User> STORED_USERS = new HashMap<>();

        public static void initializeFromCache(MinecraftServer server) {
            STORED_USERS.putAll(getSavedMap(server));
        }

        public static void sendUserRequest(MinecraftServer server, ServerPlayer serverPlayer, UUID uuid) {
            if (server == null) {
                return;
            }
            try {
                HttpClient client = HttpClient.newBuilder()
                        .version(HttpClient.Version.HTTP_1_1)
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .connectTimeout(Duration.ofSeconds(10))
                        .build();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://raw.githubusercontent.com/The-Aether-Team/.github/main/supporters/database.json"))
                        .timeout(Duration.ofSeconds(30))
                        .header("Content-Type", "application/json")
                        .build();
                client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                        .thenApply(HttpResponse::body)
                        .thenAccept(response -> server.execute(() -> parseUserData(server, serverPlayer, uuid, response)))
                        .exceptionally(ex -> null);
            } catch (Exception ignored) {
            }
        }

        private static void parseUserData(MinecraftServer server, ServerPlayer serverPlayer, UUID uuid, String response) {
            try {
                JsonElement data = JsonParser.parseString(response);
                if (data == null || data.isJsonNull() || !data.isJsonArray()) {
                    return;
                }
                JsonArray array = data.getAsJsonArray();
                Optional<JsonElement> jsonOptional = array.asList().stream().filter(element -> {
                    if (element.isJsonObject()) {
                        JsonObject entry = element.getAsJsonObject();
                        return entry.has("uuid") && entry.get("uuid").getAsString().equalsIgnoreCase(uuid.toString());
                    }
                    return false;
                }).findFirst();
                if (jsonOptional.isEmpty() || !jsonOptional.get().isJsonObject()) {
                    return;
                }
                JsonObject json = jsonOptional.get().getAsJsonObject();

                User.Tier currentTier = null;
                try {
                    JsonElement el = json.get("currentTier");
                    if (el != null && !el.isJsonNull()) {
                        int id = el.getAsInt();
                        if (id != -1) {
                            currentTier = User.Tier.byId(id);
                        }
                    }
                } catch (Exception e) {
                    NitrogenCompat.LOGGER.error("Failed to parse currentTier: {}", e.getMessage());
                }

                User.Tier highestPastTier = null;
                JsonElement pastEl = json.get("pastTiers");
                if (pastEl != null && pastEl.isJsonArray()) {
                    int level = 0;
                    for (JsonElement item : pastEl.getAsJsonArray()) {
                        try {
                            int id = item.getAsInt();
                            if (id != -1) {
                                User.Tier tier = User.Tier.byId(id);
                                if (tier != null && tier.getLevel() > level) {
                                    level = tier.getLevel();
                                    highestPastTier = tier;
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }

                User.Group highestGroup = null;
                JsonElement grpEl = json.get("groups");
                if (grpEl != null && grpEl.isJsonArray()) {
                    int level = 0;
                    for (JsonElement item : grpEl.getAsJsonArray()) {
                        try {
                            User.Group group = User.Group.valueOf(item.getAsString().toUpperCase(Locale.ROOT));
                            if (group.getLevel() > level) {
                                level = group.getLevel();
                                highestGroup = group;
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }

                if (currentTier != null || highestPastTier != null || highestGroup != null) {
                    User user = new User(highestPastTier, currentTier, ZonedDateTime.now(ZoneId.of("UTC")).plusDays(1).format(User.DATE_FORMAT), highestGroup);
                    modifySavedData(server, uuid, user);
                    STORED_USERS.put(uuid, user);
                    PacketDistributor.sendToPlayer(serverPlayer, new UpdateUserInfoPacket(user));
                }
            } catch (Exception ignored) {
            }
        }

        public static Map<UUID, User> getStoredUsers() {
            return ImmutableMap.copyOf(STORED_USERS);
        }
    }

    private static Map<UUID, User> getSavedMap(MinecraftServer server) {
        return getSavedData(server).getStoredUsers();
    }

    private static void modifySavedData(MinecraftServer server, UUID uuid, User user) {
        getSavedData(server).modifyStoredUsers(uuid, user);
    }

    private static UserSavedData getSavedData(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(UserSavedData.TYPE);
    }
}
