package com.hp.compat.aether_modern_compat.pack;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.hp.hpslib.archive.OriginalArchive;
import org.slf4j.Logger;

public final class AetherArchivePack {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MOD_ID = "aether_modern_compat";
    private static final String ORIGINAL_MOD_ID = "aether";
    private static final String EMBEDDED_NITROGEN = "META-INF/jarjar/nitrogen_internals-1.21.1-1.1.25-neoforge.jar";
    private static final String EMBEDDED_CUMULUS = "META-INF/jarjar/cumulus_menus-1.21.1-2.0.7-neoforge.jar";
    private static final int MAX_ENTRY_BYTES = 16 * 1024 * 1024;
    private static final long MAX_TOTAL_BYTES = 128L * 1024 * 1024;
    private static final Set<String> ALLOWED_CLIENT_PACKS = Set.of(
            "classic_base", "classic_b173", "classic_125", "colorblind", "ctm_fix", "tips", "tooltips"
    );
    private static final Set<String> ALLOWED_SERVER_PACKS = Set.of(
            "ruined_portal", "temporary_freezing"
    );

    public record ArchiveSnapshot(
            Map<String, byte[]> mainEntries,
            Map<String, Map<String, byte[]>> builtinPacks,
            Map<String, byte[]> nitrogenAssets,
            Map<String, byte[]> cumulusAssets
    ) {}

    // 天境 I 全部护甲与靴子套装名（与原包 textures/models/armor/*_layer_1/2.png 一一对应）。
    private static final List<String> ARMOR_SUITS = List.of(
            "zanite", "gravitite", "neptune", "phoenix", "obsidian", "valkyrie", "sentry"
    );
    // 使用 BlockStateIngredient 的配方类型集合，其 ingredient/bypass 保持 {"block":...}/{"tag":...} 对象格式。
    private static final Set<String> BLOCK_STATE_RECIPE_TYPES = Set.of(
            "aether:accessory_freezable",
            "aether:ambrosium_enchanting",
            "aether:block_placement_ban",
            "aether:icestone_freezable",
            "aether:placement_conversion",
            "aether:swet_ball_conversion"
    );
    // 26.1.2 NeoForge 要求扩展 MobCategory 的序列化名称以本模组 ID 为前缀，实时改写群系与地牢结构中的生成键名。
    private static final Map<String, String> MOB_CATEGORY_REMAP = Map.of(
            "aether:aether_surface_monster", "aether_modern_compat:aether_surface_monster",
            "aether:aether_darkness_monster", "aether_modern_compat:aether_darkness_monster",
            "aether:aether_sky_monster", "aether_modern_compat:aether_sky_monster",
            "aether:aether_aerwhale", "aether_modern_compat:aether_aerwhale"
    );
    // 需特殊客户端条件/着色物品定义的物品集合。
    private static final Set<String> BOW_ITEMS = Set.of("phoenix_bow");
    // 原版 1.21.1 支持盔甲纹饰的手套物品集合，26.1.2 统一改写为 trim_material select 客户端物品定义。
    private static final Set<String> TRIMMABLE_GLOVES = Set.of(
            "leather_gloves", "chainmail_gloves", "iron_gloves", "golden_gloves", "diamond_gloves", "netherite_gloves",
            "zanite_gloves", "gravitite_gloves", "neptune_gloves", "phoenix_gloves", "obsidian_gloves", "valkyrie_gloves"
    );
    private static final List<String> GLOVE_TRIM_MATERIALS = List.of(
            "quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst"
    );
    // 原版 1.21.1 天境 20 种刷怪蛋配色表（主色、斑点色），用于在 26.1.2 运行时程序化生成 16x16 贴图替代已移除的 template_spawn_egg。
    private static final Map<String, int[]> SPAWN_EGG_COLORS = buildSpawnEggColors();
    // 16x16 经典刷怪蛋轮廓与斑点掩码（0=透明, 1=主色外框阴影, 2=主色, 3=主色高光, 4=斑点色, 5=斑点高光）。
    private static final String[] SPAWN_EGG_MASK = {
            "................",
            "......1111......",
            ".....122221.....",
            "....12332441....",
            "....12322451....",
            "...1222222421...",
            "...1244222221...",
            "..122454222221..",
            "..122242224421..",
            "..122222245421..",
            "..124222224221..",
            "..124422222221..",
            "...1222222421...",
            "...1122222211...",
            "....11122111....",
            "......1111......"
    };

    private static Map<String, int[]> buildSpawnEggColors() {
        Map<String, int[]> m = new LinkedHashMap<>();
        m.put("aechor_plant_spawn_egg", new int[]{0x076178, 0x4BC69E});
        m.put("aerbunny_spawn_egg", new int[]{0xE2FCFF, 0xFFDFF9});
        m.put("aerwhale_spawn_egg", new int[]{0xC0E7FD, 0x879EAA});
        m.put("cockatrice_spawn_egg", new int[]{0x6CB15C, 0x6C579D});
        m.put("fire_minion_spawn_egg", new int[]{0xFF6D01, 0xFEF500});
        m.put("flying_cow_spawn_egg", new int[]{0xD8D8D8, 0xFFD939});
        m.put("mimic_spawn_egg", new int[]{0xB18132, 0x605A4E});
        m.put("moa_spawn_egg", new int[]{0x87BFEF, 0x7A7A7A});
        m.put("phyg_spawn_egg", new int[]{0xFFC1D0, 0xFFD939});
        m.put("sentry_spawn_egg", new int[]{0x808080, 0x3A8AEC});
        m.put("sheepuff_spawn_egg", new int[]{0xE2FCFF, 0xCB9090});
        m.put("blue_swet_spawn_egg", new int[]{0x4FB1DA, 0xCDDA4F});
        m.put("golden_swet_spawn_egg", new int[]{0xCDDA4F, 0x4FB1DA});
        m.put("whirlwind_spawn_egg", new int[]{0x9FC3F7, 0xFFFFFF});
        m.put("evil_whirlwind_spawn_egg", new int[]{0x9FC3F7, 0x111111});
        m.put("valkyrie_spawn_egg", new int[]{0xF9F5E3, 0xF2D200});
        m.put("valkyrie_queen_spawn_egg", new int[]{0xF2D200, 0xF9F5E3});
        m.put("slider_spawn_egg", new int[]{0xA7A7A7, 0x5C9FF2});
        m.put("sun_spirit_spawn_egg", new int[]{0xFEF500, 0xFF6D01});
        m.put("zephyr_spawn_egg", new int[]{0xDFDFDF, 0x99CFE8});
        return Map.copyOf(m);
    }

    private static volatile ArchiveSnapshot cachedClient;
    private static volatile ArchiveSnapshot cachedServer;

    private AetherArchivePack() {}

    public static void onAddPackFinders(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        try {
            if (type == PackType.CLIENT_RESOURCES) {
                ArchiveSnapshot snap = loadSnapshot(true);
                Map<String, Map<String, byte[]>> mainClient = buildClientResources(snap);
                LocalPack.install(
                        event,
                        MOD_ID + "_local_client",
                        Component.literal("The Aether Modern Compatibility (Local Assets)"),
                        mainClient,
                        Map.of(),
                        true,
                        Pack.Position.BOTTOM,
                        true
                );
                installBuiltinClientPacks(event, snap);
                LOGGER.info("aether_modern_compat mounted local client assets: namespaces={}, builtinPacks={}, nitrogen={}, cumulus={}",
                        mainClient.keySet(), snap.builtinPacks().keySet(),
                        snap.nitrogenAssets().size(), snap.cumulusAssets().size());
            } else if (type == PackType.SERVER_DATA) {
                ArchiveSnapshot snap = loadSnapshot(false);
                Map<String, Map<String, byte[]>> mainServer = buildServerData(snap);
                LocalPack.install(
                        event,
                        MOD_ID + "_local_server",
                        Component.literal("The Aether Modern Compatibility (Local Data)"),
                        mainServer,
                        Map.of(),
                        true,
                        Pack.Position.BOTTOM,
                        true
                );
                installBuiltinServerPacks(event, snap);
                LOGGER.info("aether_modern_compat mounted local server data: namespaces={}, builtinPacks={}",
                        mainServer.keySet(), snap.builtinPacks().keySet());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to mount original Aether archive resources: " + e.getMessage(), e);
        }
    }

    public static ArchiveSnapshot loadSnapshot(boolean clientSide) throws IOException {
        if (clientSide) {
            ArchiveSnapshot snap = cachedClient;
            if (snap == null) {
                snap = openSnapshot(true);
                cachedClient = snap;
            }
            return snap;
        }
        ArchiveSnapshot snap = cachedServer;
        if (snap == null) {
            snap = openSnapshot(false);
            cachedServer = snap;
        }
        return snap;
    }

    // 通过 HPSlib 公开只读接口加载原包顶层资产、内嵌 jarjar 美术资产及 packs/ 内置包。
    private static ArchiveSnapshot openSnapshot(boolean clientSide) throws IOException {
        try (OriginalArchive archive = OriginalArchive.open(MOD_ID, ORIGINAL_MOD_ID)) {
            Map<String, byte[]> mainEntries = new HashMap<>();
            Map<String, Map<String, byte[]>> builtinPacks = new HashMap<>();
            Map<String, byte[]> nitrogenAssets = new HashMap<>();
            Map<String, byte[]> cumulusAssets = new HashMap<>();
            long total = 0L;

            String mainPrefix = clientSide ? "assets/" : "data/";
            for (String name : archive.list(mainPrefix)) {
                boolean keepMain = clientSide ? isAllowedClientPath(name) : isAllowedServerPath(name);
                if (!keepMain) {
                    continue;
                }
                byte[] bytes = archive.read(name);
                if (bytes.length > MAX_ENTRY_BYTES) {
                    throw new IOException("Oversized archive entry: " + name);
                }
                total += bytes.length;
                if (total > MAX_TOTAL_BYTES) {
                    throw new IOException("Archive resource total exceeded limit");
                }
                if (mainEntries.put(name, bytes) != null) {
                    throw new IOException("Duplicate resource entry: " + name);
                }
            }

            // 原包内置资源包与数据包位于顶层 packs/ 目录，复用经 HPSlib 校验的原包只读路径按白名单读取。
            try (ZipFile zip = new ZipFile(archive.verifiedPath().toFile())) {
                var entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String name = entry.getName();
                    if (!name.startsWith("packs/")) {
                        continue;
                    }
                    String rest = name.substring("packs/".length());
                    int slash = rest.indexOf('/');
                    if (slash <= 0 || slash >= rest.length() - 1) {
                        continue;
                    }
                    String packName = rest.substring(0, slash);
                    String inner = rest.substring(slash + 1);
                    boolean keep = clientSide
                            ? ALLOWED_CLIENT_PACKS.contains(packName) && isSafeClientPackEntry(inner)
                            : ALLOWED_SERVER_PACKS.contains(packName) && isSafeServerPackEntry(inner);
                    if (!keep) {
                        continue;
                    }
                    byte[] bytes;
                    try (var in = zip.getInputStream(entry)) {
                        bytes = in.readNBytes(MAX_ENTRY_BYTES + 1);
                    }
                    if (bytes.length > MAX_ENTRY_BYTES) {
                        throw new IOException("Oversized archive entry: " + name);
                    }
                    total += bytes.length;
                    if (total > MAX_TOTAL_BYTES) {
                        throw new IOException("Archive resource total exceeded limit");
                    }
                    builtinPacks.computeIfAbsent(packName, ignored -> new HashMap<>()).put(inner, bytes);
                }
            }

            if (clientSide) {
                extractNestedAssets(archive, EMBEDDED_NITROGEN, "assets/nitrogen_internals/", nitrogenAssets);
                extractNestedAssets(archive, EMBEDDED_CUMULUS, "assets/cumulus_menus/", cumulusAssets);
            }

            return new ArchiveSnapshot(
                    Map.copyOf(mainEntries),
                    builtinPacks,
                    Map.copyOf(nitrogenAssets),
                    Map.copyOf(cumulusAssets)
            );
        }
    }

    private static void extractNestedAssets(OriginalArchive archive, String nestedJarPath, String prefix, Map<String, byte[]> out) throws IOException {
        Map<String, byte[]> raw = archive.readNestedAssets(nestedJarPath, prefix);
        for (var entry : raw.entrySet()) {
            String name = entry.getKey();
            String rel = name.substring(prefix.length());
            if (!isSafeRelativePath(rel) || !rel.matches("[a-z0-9_./-]+\\.(json|png|mcmeta)")) {
                continue;
            }
            if (out.put(rel, entry.getValue()) != null) {
                throw new IOException("Duplicate embedded asset: " + name);
            }
        }
    }

    private static boolean isAllowedClientPath(String name) {
        if (!isSafeRelativePath(name)) {
            return false;
        }
        if (name.startsWith("assets/aether/")) {
            return name.matches("assets/aether/[a-z0-9_./-]+\\.(json|png|mcmeta|ogg|ttf|otf)");
        }
        return name.startsWith("assets/minecraft/atlases/") && name.endsWith(".json");
    }

    private static boolean isAllowedServerPath(String name) {
        if (!isSafeRelativePath(name)) {
            return false;
        }
        if (name.startsWith("data/aether/")) {
            return name.matches("data/aether/[a-z0-9_./-]+\\.(json|nbt|mcfunction)");
        }
        if (name.startsWith("data/minecraft/tags/") || name.startsWith("data/c/tags/")
                || name.startsWith("data/neoforge/data_maps/")) {
            return name.endsWith(".json");
        }
        return false;
    }

    private static boolean isSafeClientPackEntry(String inner) {
        if (!isSafeRelativePath(inner)) {
            return false;
        }
        if ("pack.png".equals(inner) || "pack.mcmeta".equals(inner)) {
            return true;
        }
        return inner.startsWith("assets/") && inner.matches("assets/[a-z0-9_./-]+\\.(json|png|mcmeta|ogg)");
    }

    private static boolean isSafeServerPackEntry(String inner) {
        if (!isSafeRelativePath(inner)) {
            return false;
        }
        if ("pack.png".equals(inner) || "pack.mcmeta".equals(inner)) {
            return true;
        }
        return inner.startsWith("data/") && inner.matches("data/[a-z0-9_./-]+\\.(json|nbt|mcfunction)");
    }

    private static boolean isSafeRelativePath(String path) {
        return !path.isEmpty() && !path.startsWith("/") && !path.contains("..") && !path.contains("\\");
    }

    public static Map<String, Map<String, byte[]>> buildClientResources(ArchiveSnapshot snap) {
        Map<String, Map<String, byte[]>> out = new HashMap<>();
        Map<String, byte[]> aether = out.computeIfAbsent("aether", ignored -> new HashMap<>());
        Map<String, byte[]> minecraft = out.computeIfAbsent("minecraft", ignored -> new HashMap<>());
        Map<String, byte[]> nitrogen = out.computeIfAbsent("nitrogen_internals", ignored -> new HashMap<>());
        Map<String, byte[]> cumulus = out.computeIfAbsent("cumulus_menus", ignored -> new HashMap<>());

        // 1. 挂载原包主客户端资源并适配 26.1.2 图集、护甲/箱子/床贴图、地牢模型与音效。
        for (var entry : snap.mainEntries().entrySet()) {
            String full = entry.getKey();
            byte[] bytes = entry.getValue();
            if (full.startsWith("assets/aether/")) {
                String rel = full.substring("assets/aether/".length());
                if ("sounds.json".equals(rel)) {
                    bytes = upgradeSoundsJson(bytes);
                } else if (rel.startsWith("models/item/") && rel.endsWith(".json")) {
                    bytes = upgradeItemModelJson(rel, bytes);
                } else if (rel.startsWith("models/block/boss_doorway_") && rel.endsWith(".json")) {
                    bytes = upgradeBossDoorwayBlockModel(rel, bytes);
                }
                aether.put(rel, bytes);
                // 将 1.21.1 旧护甲贴图路径实时映射为 26.1.2 EquipmentAssets 贴图路径。
                if (rel.startsWith("textures/models/armor/") && rel.endsWith(".png")) {
                    mapArmorTexture(aether, rel, bytes);
                } else if (rel.startsWith("textures/entity/tiles/chest/") && rel.endsWith(".png") && !rel.contains("/lootr/")) {
                    // 将天境宝藏箱贴图镜像至 26.1.2 Sheets.CHEST_MAPPER 期望路径。
                    String file = rel.substring("textures/entity/tiles/chest/".length());
                    aether.put("textures/entity/chest/" + file, bytes);
                } else if ("textures/entity/tiles/bed/skyroot_bed.png".equals(rel)) {
                    // 将天根木床贴图镜像至 26.1.2 Sheets.BED_MAPPER 期望路径。
                    aether.put("textures/entity/bed/skyroot_bed.png", bytes);
                }
            } else if (full.startsWith("assets/minecraft/")) {
                String rel = full.substring("assets/minecraft/".length());
                if ("atlases/blocks.json".equals(rel)) {
                    // 26.1.2 已将槽位与物品纹饰拆至 gui/items 图集，跳过旧 blocks.json 以消除重复精灵警告，并转为 items.json。
                    minecraft.put("atlases/items.json", buildItemsAtlasJson(bytes));
                } else if (rel.startsWith("atlases/") && rel.endsWith(".json")) {
                    minecraft.put(rel, upgradeAtlasJson(rel, bytes));
                } else {
                    minecraft.put(rel, bytes);
                }
            }
        }

        // 1.5 程序化生成 20 种刷怪蛋 16x16 贴图（替代 26.1.2 移除的 minecraft:item/template_spawn_egg）。
        for (var eggEntry : SPAWN_EGG_COLORS.entrySet()) {
            String eggName = eggEntry.getKey();
            int[] colors = eggEntry.getValue();
            aether.put("textures/item/spawn_egg/" + eggName + ".png", generateSpawnEggPng(colors[0], colors[1]));
            JsonObject eggModel = new JsonObject();
            eggModel.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", "aether:item/spawn_egg/" + eggName);
            eggModel.add("textures", textures);
            aether.put("models/item/" + eggName + ".json", encode(eggModel));
        }

        // 2. 挂载从原包内嵌 JAR 读取的 Nitrogen（18 项）与 Cumulus（33 项）客户端资产。
        nitrogen.putAll(snap.nitrogenAssets());
        cumulus.putAll(snap.cumulusAssets());

        // 3. 为全部已存在物品模型生成 26.1.2 必需的 assets/aether/items/<id>.json 客户端物品定义。
        for (String rel : List.copyOf(aether.keySet())) {
            if (!rel.startsWith("models/item/") || !rel.endsWith(".json")) {
                continue;
            }
            String itemName = rel.substring("models/item/".length(), rel.length() - ".json".length());
            if (itemName.contains("/")) {
                continue;
            }
            // 跳过拉弓分帧子模型与手套纹饰子模型，主物品定义统一通过 range_dispatch / select 引用。
            if (itemName.endsWith("_pulling_0") || itemName.endsWith("_pulling_1") || itemName.endsWith("_pulling_2")
                    || itemName.endsWith("_trim")) {
                continue;
            }
            String itemDefPath = "items/" + itemName + ".json";
            if (!aether.containsKey(itemDefPath)) {
                aether.put(itemDefPath, encode(buildClientItemDef(itemName)));
            }
        }

        // 4. 生成 26.1.2 护甲装备资产定义 assets/aether/equipment/<suit>.json。
        for (String suit : ARMOR_SUITS) {
            aether.put("equipment/" + suit + ".json", encode(buildEquipmentDef(suit, aether)));
        }

        return out;
    }

    public static Map<String, Map<String, byte[]>> buildServerData(ArchiveSnapshot snap) {
        Map<String, Map<String, byte[]>> out = new HashMap<>();
        for (var entry : snap.mainEntries().entrySet()) {
            String full = entry.getKey();
            if (!full.startsWith("data/")) {
                continue;
            }
            String rest = full.substring("data/".length());
            int slash = rest.indexOf('/');
            if (slash <= 0) {
                continue;
            }
            String ns = rest.substring(0, slash);
            String rel = rest.substring(slash + 1);
            byte[] bytes = entry.getValue();

            if ("aether".equals(ns)) {
                if (rel.startsWith("recipe/") && rel.endsWith(".json")) {
                    bytes = upgradeRecipeJson(bytes);
                } else if (rel.startsWith("loot_table/") && rel.endsWith(".json")) {
                    bytes = upgradeLootTableJson(bytes);
                } else if (rel.startsWith("advancement/") && rel.endsWith(".json")) {
                    bytes = upgradeComponentsInJson(bytes);
                } else if (rel.startsWith("trim_material/") && rel.endsWith(".json")) {
                    bytes = upgradeTrimMaterialJson(bytes);
                } else if ("dimension_type/the_aether.json".equals(rel)) {
                    bytes = upgradeDimensionTypeJson(bytes);
                } else if (rel.startsWith("worldgen/biome/") && rel.endsWith(".json")) {
                    bytes = upgradeBiomeJson(bytes);
                } else if (rel.startsWith("worldgen/structure/") && rel.endsWith(".json")) {
                    bytes = upgradeStructureJson(bytes);
                } else if (rel.startsWith("worldgen/noise_settings/") && rel.endsWith(".json")) {
                    bytes = upgradeNoiseSettingsJson(bytes);
                } else if (rel.startsWith("worldgen/configured_feature/") && rel.endsWith(".json")) {
                    bytes = upgradeConfiguredFeatureJson(bytes);
                } else if (rel.startsWith("worldgen/placed_feature/") && rel.endsWith(".json")) {
                    bytes = upgradePlacedFeatureJson(bytes);
                }
            }
            out.computeIfAbsent(ns, ignored -> new HashMap<>()).put(rel, bytes);
        }
        return out;
    }

    private static void installBuiltinClientPacks(AddPackFindersEvent event, ArchiveSnapshot snap) {
        for (var packEntry : snap.builtinPacks().entrySet()) {
            String packName = packEntry.getKey();
            Map<String, Map<String, byte[]>> nsMap = new HashMap<>();
            Map<String, byte[]> roots = new HashMap<>();
            for (var fileEntry : packEntry.getValue().entrySet()) {
                String inner = fileEntry.getKey();
                byte[] bytes = fileEntry.getValue();
                if (!inner.startsWith("assets/")) {
                    roots.put(inner, bytes);
                    continue;
                }
                String rest = inner.substring("assets/".length());
                int slash = rest.indexOf('/');
                if (slash <= 0) {
                    continue;
                }
                String ns = rest.substring(0, slash);
                String rel = rest.substring(slash + 1);
                Map<String, byte[]> nsFiles = nsMap.computeIfAbsent(ns, ignored -> new HashMap<>());
                nsFiles.put(rel, bytes);
                if ("aether".equals(ns) && rel.startsWith("textures/models/armor/") && rel.endsWith(".png")) {
                    mapArmorTexture(nsFiles, rel, bytes);
                } else if ("aether".equals(ns) && rel.startsWith("textures/entity/tiles/chest/") && rel.endsWith(".png") && !rel.contains("/lootr/")) {
                    String file = rel.substring("textures/entity/tiles/chest/".length());
                    nsFiles.put("textures/entity/chest/" + file, bytes);
                } else if ("aether".equals(ns) && "textures/entity/tiles/bed/skyroot_bed.png".equals(rel)) {
                    nsFiles.put("textures/entity/bed/skyroot_bed.png", bytes);
                }
            }
            if (!nsMap.isEmpty()) {
                LocalPack.install(
                        event,
                        MOD_ID + "_pack_" + packName,
                        Component.literal("The Aether Built-in Pack: " + packName),
                        nsMap,
                        roots,
                        false,
                        Pack.Position.TOP,
                        false
                );
            }
        }
    }

    private static void installBuiltinServerPacks(AddPackFindersEvent event, ArchiveSnapshot snap) {
        for (var packEntry : snap.builtinPacks().entrySet()) {
            String packName = packEntry.getKey();
            Map<String, Map<String, byte[]>> nsMap = new HashMap<>();
            Map<String, byte[]> roots = new HashMap<>();
            for (var fileEntry : packEntry.getValue().entrySet()) {
                String inner = fileEntry.getKey();
                byte[] bytes = fileEntry.getValue();
                if (!inner.startsWith("data/")) {
                    roots.put(inner, bytes);
                    continue;
                }
                String rest = inner.substring("data/".length());
                int slash = rest.indexOf('/');
                if (slash <= 0) {
                    continue;
                }
                String ns = rest.substring(0, slash);
                String rel = rest.substring(slash + 1);
                if (rel.startsWith("recipe/") && rel.endsWith(".json")) {
                    bytes = upgradeRecipeJson(bytes);
                }
                nsMap.computeIfAbsent(ns, ignored -> new HashMap<>()).put(rel, bytes);
            }
            if (!nsMap.isEmpty()) {
                LocalPack.install(
                        event,
                        MOD_ID + "_datapack_" + packName,
                        Component.literal("The Aether Built-in Datapack: " + packName),
                        nsMap,
                        roots,
                        false,
                        Pack.Position.TOP,
                        false
                );
            }
        }
    }

    private static void mapArmorTexture(Map<String, byte[]> aether, String rel, byte[] bytes) {
        String file = rel.substring("textures/models/armor/".length());
        if (file.endsWith("_layer_1.png")) {
            String suit = file.substring(0, file.length() - "_layer_1.png".length());
            aether.put("textures/entity/equipment/humanoid/" + suit + ".png", bytes);
            aether.put("textures/entity/equipment/humanoid_baby/" + suit + ".png", bytes);
        } else if (file.endsWith("_layer_2.png")) {
            String suit = file.substring(0, file.length() - "_layer_2.png".length());
            aether.put("textures/entity/equipment/humanoid_leggings/" + suit + ".png", bytes);
        }
    }

    private static JsonObject buildEquipmentDef(String suit, Map<String, byte[]> aether) {
        JsonObject root = new JsonObject();
        JsonObject layers = new JsonObject();
        JsonArray humanoid = new JsonArray();
        JsonObject hLayer = new JsonObject();
        hLayer.addProperty("texture", "aether:" + suit);
        humanoid.add(hLayer);
        layers.add("humanoid", humanoid);
        if (aether.containsKey("textures/entity/equipment/humanoid_leggings/" + suit + ".png")) {
            JsonArray leggings = new JsonArray();
            JsonObject lLayer = new JsonObject();
            lLayer.addProperty("texture", "aether:" + suit);
            leggings.add(lLayer);
            layers.add("humanoid_leggings", leggings);
        }
        root.add("layers", layers);
        return root;
    }

    private static JsonObject buildClientItemDef(String itemName) {
        JsonObject root = new JsonObject();
        if ("treasure_chest".equals(itemName)) {
            JsonObject special = new JsonObject();
            special.addProperty("type", "minecraft:special");
            special.addProperty("base", "minecraft:item/chest");
            JsonObject model = new JsonObject();
            model.addProperty("type", "minecraft:chest");
            model.addProperty("texture", "aether:treasure_chest");
            special.add("model", model);
            root.add("model", special);
            return root;
        }
        if ("chest_mimic".equals(itemName)) {
            JsonObject special = new JsonObject();
            special.addProperty("type", "minecraft:special");
            special.addProperty("base", "minecraft:item/chest");
            JsonObject model = new JsonObject();
            model.addProperty("type", "minecraft:chest");
            model.addProperty("texture", "minecraft:normal");
            special.add("model", model);
            root.add("model", special);
            return root;
        }
        if ("skyroot_bed".equals(itemName)) {
            root.add("model", buildSkyrootBedItemModel());
            return root;
        }
        if (BOW_ITEMS.contains(itemName)) {
            JsonObject cond = new JsonObject();
            cond.addProperty("type", "minecraft:condition");
            cond.addProperty("property", "minecraft:using_item");

            JsonObject range = new JsonObject();
            range.addProperty("type", "minecraft:range_dispatch");
            range.addProperty("property", "minecraft:use_duration");
            range.addProperty("scale", 0.05);
            range.add("fallback", simpleModel("aether:item/" + itemName + "_pulling_0"));

            JsonArray entries = new JsonArray();
            JsonObject e1 = new JsonObject();
            e1.addProperty("threshold", 0.65);
            e1.add("model", simpleModel("aether:item/" + itemName + "_pulling_1"));
            entries.add(e1);
            JsonObject e2 = new JsonObject();
            e2.addProperty("threshold", 0.9);
            e2.add("model", simpleModel("aether:item/" + itemName + "_pulling_2"));
            entries.add(e2);
            range.add("entries", entries);

            cond.add("on_true", range);
            cond.add("on_false", simpleModel("aether:item/" + itemName));
            root.add("model", cond);
            return root;
        }
        if (TRIMMABLE_GLOVES.contains(itemName)) {
            boolean dyeable = "leather_gloves".equals(itemName);
            JsonObject select = new JsonObject();
            select.addProperty("type", "minecraft:select");
            select.addProperty("property", "minecraft:trim_material");
            JsonArray cases = new JsonArray();
            for (String mat : GLOVE_TRIM_MATERIALS) {
                JsonObject c = new JsonObject();
                c.addProperty("when", "minecraft:" + mat);
                c.add("model", gloveModel("aether:item/" + itemName + "_" + mat + "_trim", dyeable));
                cases.add(c);
            }
            select.add("cases", cases);
            select.add("fallback", gloveModel("aether:item/" + itemName, dyeable));
            root.add("model", select);
            return root;
        }
        JsonObject model = simpleModel("aether:item/" + itemName);
        root.add("model", model);
        return root;
    }

    private static JsonObject gloveModel(String modelId, boolean dyeable) {
        JsonObject model = simpleModel(modelId);
        if (dyeable) {
            JsonArray tints = new JsonArray();
            JsonObject dye = new JsonObject();
            dye.addProperty("type", "minecraft:dye");
            dye.addProperty("default", -6265536);
            tints.add(dye);
            model.add("tints", tints);
        }
        return model;
    }

    private static JsonObject buildSkyrootBedItemModel() {
        JsonObject composite = new JsonObject();
        composite.addProperty("type", "minecraft:composite");
        JsonArray models = new JsonArray();
        models.add(buildBedHalf("head", 0.99999994));
        models.add(buildBedHalf("foot", -5.9604645E-8));
        composite.add("models", models);
        return composite;
    }

    private static JsonObject buildBedHalf(String part, double transZ) {
        JsonObject special = new JsonObject();
        special.addProperty("type", "minecraft:special");
        special.addProperty("base", "minecraft:item/white_bed");
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:bed");
        model.addProperty("part", part);
        model.addProperty("texture", "aether:skyroot_bed");
        special.add("model", model);
        JsonObject tf = new JsonObject();
        JsonArray lr = new JsonArray();
        lr.add(0.0);
        lr.add(-0.70710677);
        lr.add(0.70710677);
        lr.add(0.0);
        tf.add("left_rotation", lr);
        JsonArray rr = new JsonArray();
        rr.add(0.0);
        rr.add(0.0);
        rr.add(0.0);
        rr.add(1.0);
        tf.add("right_rotation", rr);
        JsonArray sc = new JsonArray();
        sc.add(0.99999994);
        sc.add(0.9999999);
        sc.add(0.9999999);
        tf.add("scale", sc);
        JsonArray tr = new JsonArray();
        tr.add(0.99999994);
        tr.add(0.5625);
        tr.add(transZ);
        tf.add("translation", tr);
        special.add("transformation", tf);
        return special;
    }

    private static JsonObject simpleModel(String modelId) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelId);
        return model;
    }

    private static byte[] upgradeSoundsJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (!obj.has("entity.sentry.ambient")) {
            JsonObject empty = new JsonObject();
            empty.add("sounds", new JsonArray());
            obj.add("entity.sentry.ambient", empty);
            return encode(obj);
        }
        return bytes;
    }

    private static byte[] upgradeItemModelJson(String rel, byte[] bytes) {
        if ("models/item/skyroot_bed.json".equals(rel)) {
            JsonObject obj = new JsonObject();
            obj.addProperty("parent", "minecraft:item/white_bed");
            return encode(obj);
        }
        String file = rel.substring("models/item/".length());
        if (file.startsWith("boss_doorway_") || file.startsWith("treasure_doorway_")
                || file.startsWith("locked_") || file.startsWith("trapped_")) {
            JsonObject obj = parse(bytes);
            boolean changed = false;
            if (obj.has("parent") && "minecraft:block/cube".equals(obj.get("parent").getAsString())) {
                obj.addProperty("parent", "minecraft:block/block");
                changed = true;
            }
            if (obj.has("textures") && obj.get("textures").isJsonObject()) {
                JsonObject textures = obj.getAsJsonObject("textures");
                if (textures.has("face") && !textures.has("particle")) {
                    textures.addProperty("particle", "#face");
                    changed = true;
                }
            }
            return changed ? encode(obj) : bytes;
        }
        return bytes;
    }

    private static byte[] upgradeBossDoorwayBlockModel(String rel, byte[] bytes) {
        String stone = rel.substring("models/block/boss_doorway_".length(), rel.length() - ".json".length());
        JsonObject obj = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", "aether:block/dungeon/" + stone);
        obj.add("textures", textures);
        return encode(obj);
    }

    private static byte[] buildItemsAtlasJson(byte[] oldBlocksAtlasBytes) {
        JsonObject oldObj = parse(oldBlocksAtlasBytes);
        JsonObject out = new JsonObject();
        JsonArray sources = new JsonArray();
        if (oldObj.has("sources") && oldObj.get("sources").isJsonArray()) {
            for (JsonElement el : oldObj.getAsJsonArray("sources")) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject src = el.getAsJsonObject();
                String type = src.has("type") ? src.get("type").getAsString() : "";
                if ("paletted_permutations".equals(type) || "minecraft:paletted_permutations".equals(type)) {
                    src.addProperty("type", "minecraft:paletted_permutations");
                    if (src.has("palette_key") && !src.get("palette_key").getAsString().contains(":")) {
                        src.addProperty("palette_key", "minecraft:" + src.get("palette_key").getAsString());
                    }
                    if (src.has("permutations") && src.get("permutations").isJsonObject()) {
                        JsonObject perms = src.getAsJsonObject("permutations");
                        for (String key : List.copyOf(perms.keySet())) {
                            String val = perms.get(key).getAsString();
                            if (!val.contains(":")) {
                                perms.addProperty(key, "minecraft:" + val);
                            }
                        }
                        perms.addProperty("zanite", "aether:trims/color_palettes/zanite");
                        perms.addProperty("gravitite", "aether:trims/color_palettes/gravitite");
                        perms.addProperty("golden_amber", "aether:trims/color_palettes/golden_amber");
                    }
                    sources.add(src);
                }
            }
        }
        out.add("sources", sources);
        return encode(out);
    }

    private static byte[] upgradeAtlasJson(String rel, byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (obj.has("sources") && obj.get("sources").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("sources")) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject src = el.getAsJsonObject();
                if (src.has("type")) {
                    String type = src.get("type").getAsString();
                    if ("single".equals(type)) {
                        src.addProperty("type", "minecraft:single");
                    } else if ("directory".equals(type)) {
                        src.addProperty("type", "minecraft:directory");
                    } else if ("paletted_permutations".equals(type)) {
                        src.addProperty("type", "minecraft:paletted_permutations");
                    }
                }
                if ("atlases/armor_trims.json".equals(rel)) {
                    if (src.has("palette_key") && !src.get("palette_key").getAsString().contains(":")) {
                        src.addProperty("palette_key", "minecraft:" + src.get("palette_key").getAsString());
                    }
                    if (src.has("textures") && src.get("textures").isJsonArray()) {
                        JsonArray remapped = new JsonArray();
                        for (JsonElement texEl : src.getAsJsonArray("textures")) {
                            String tex = texEl.getAsString();
                            if (tex.startsWith("trims/models/armor/")) {
                                String pattern = tex.substring("trims/models/armor/".length());
                                if (pattern.endsWith("_leggings")) {
                                    String base = pattern.substring(0, pattern.length() - "_leggings".length());
                                    remapped.add("minecraft:trims/entity/humanoid_leggings/" + base);
                                } else {
                                    remapped.add("minecraft:trims/entity/humanoid/" + pattern);
                                }
                            } else {
                                remapped.add(tex);
                            }
                        }
                        src.add("textures", remapped);
                    }
                }
            }
        }
        return encode(obj);
    }

    // 轻量纯 Java PNG 编码器：按主色与斑点色程序化生成 16x16 经典刷怪蛋纹理。
    private static byte[] generateSpawnEggPng(int primaryRgb, int secondaryRgb) {
        int w = 16;
        int h = 16;
        int outline = scaleColor(primaryRgb, 0.55F);
        int highlight = brightenColor(primaryRgb, 0.22F);
        int spotHighlight = brightenColor(secondaryRgb, 0.18F);
        byte[] raw = new byte[h * (1 + w * 4)];
        int idx = 0;
        for (int y = 0; y < h; y++) {
            raw[idx++] = 0;
            String row = SPAWN_EGG_MASK[y];
            for (int x = 0; x < w; x++) {
                char c = row.charAt(x);
                int argb = switch (c) {
                    case '1' -> 0xFF000000 | outline;
                    case '2' -> 0xFF000000 | primaryRgb;
                    case '3' -> 0xFF000000 | highlight;
                    case '4' -> 0xFF000000 | secondaryRgb;
                    case '5' -> 0xFF000000 | spotHighlight;
                    default -> 0x00000000;
                };
                raw[idx++] = (byte) ((argb >>> 16) & 0xFF);
                raw[idx++] = (byte) ((argb >>> 8) & 0xFF);
                raw[idx++] = (byte) (argb & 0xFF);
                raw[idx++] = (byte) ((argb >>> 24) & 0xFF);
            }
        }
        try {
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            png.write(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
            ByteArrayOutputStream ihdr = new ByteArrayOutputStream();
            DataOutputStream ihdrOut = new DataOutputStream(ihdr);
            ihdrOut.writeInt(w);
            ihdrOut.writeInt(h);
            ihdrOut.writeByte(8);
            ihdrOut.writeByte(6);
            ihdrOut.writeByte(0);
            ihdrOut.writeByte(0);
            ihdrOut.writeByte(0);
            writePngChunk(png, "IHDR", ihdr.toByteArray());

            ByteArrayOutputStream idat = new ByteArrayOutputStream();
            try (DeflaterOutputStream def = new DeflaterOutputStream(idat)) {
                def.write(raw);
            }
            writePngChunk(png, "IDAT", idat.toByteArray());
            writePngChunk(png, "IEND", new byte[0]);
            return png.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate procedural spawn egg PNG", e);
        }
    }

    private static void writePngChunk(ByteArrayOutputStream out, String type, byte[] data) throws IOException {
        DataOutputStream dos = new DataOutputStream(out);
        dos.writeInt(data.length);
        byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
        dos.write(typeBytes);
        dos.write(data);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        dos.writeInt((int) crc.getValue());
    }

    private static int scaleColor(int rgb, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(((rgb >>> 16) & 0xFF) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(((rgb >>> 8) & 0xFF) * factor)));
        int b = Math.min(255, Math.max(0, Math.round((rgb & 0xFF) * factor)));
        return (r << 16) | (g << 8) | b;
    }

    private static int brightenColor(int rgb, float amount) {
        int r = Math.min(255, Math.round(((rgb >>> 16) & 0xFF) + (255 - ((rgb >>> 16) & 0xFF)) * amount));
        int g = Math.min(255, Math.round(((rgb >>> 8) & 0xFF) + (255 - ((rgb >>> 8) & 0xFF)) * amount));
        int b = Math.min(255, Math.round((rgb & 0xFF) + (255 - (rgb & 0xFF)) * amount));
        return (r << 16) | (g << 8) | b;
    }

    // 将 1.21.1 配方中 {"item":"..."} / {"tag":"..."} 包装原料转换为 26.1.2 纯字符串格式，
    // 同时保留 BlockStateRecipe 的 BlockStateIngredient 对象格式，并升级 1.21.1 物品组件格式。
    public static byte[] upgradeRecipeJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        String recipeType = obj.has("type") && obj.get("type").isJsonPrimitive() ? obj.get("type").getAsString() : "";
        boolean isBlockStateRecipe = BLOCK_STATE_RECIPE_TYPES.contains(recipeType);
        if (!isBlockStateRecipe && obj.has("ingredient")) {
            obj.add("ingredient", convertIngredientElement(obj.get("ingredient")));
        }
        if (obj.has("ingredients") && obj.get("ingredients").isJsonArray()) {
            JsonArray arr = new JsonArray();
            for (JsonElement el : obj.getAsJsonArray("ingredients")) {
                arr.add(convertIngredientElement(el));
            }
            obj.add("ingredients", arr);
        }
        if (obj.has("key") && obj.get("key").isJsonObject()) {
            JsonObject newKey = new JsonObject();
            for (var entry : obj.getAsJsonObject("key").entrySet()) {
                newKey.add(entry.getKey(), convertIngredientElement(entry.getValue()));
            }
            obj.add("key", newKey);
        }
        for (String smithKey : List.of("template", "base", "addition")) {
            if (obj.has(smithKey)) {
                obj.add(smithKey, convertIngredientElement(obj.get(smithKey)));
            }
        }
        upgradeComponentsRecursive(obj);
        return encode(obj);
    }

    public static byte[] upgradeComponentsInJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (upgradeComponentsRecursive(obj)) {
            return encode(obj);
        }
        return bytes;
    }

    private static boolean upgradeComponentsRecursive(JsonElement el) {
        boolean changed = false;
        if (el == null || el.isJsonNull() || el.isJsonPrimitive()) {
            return false;
        }
        if (el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                if (upgradeComponentsRecursive(child)) {
                    changed = true;
                }
            }
            return changed;
        }
        JsonObject obj = el.getAsJsonObject();
        if (obj.has("components") && obj.get("components").isJsonObject()) {
            JsonObject comps = obj.getAsJsonObject("components");
            if (comps.has("minecraft:attribute_modifiers") && comps.get("minecraft:attribute_modifiers").isJsonObject()) {
                JsonObject attrObj = comps.getAsJsonObject("minecraft:attribute_modifiers");
                if (attrObj.has("modifiers") && attrObj.get("modifiers").isJsonArray()) {
                    comps.add("minecraft:attribute_modifiers", attrObj.get("modifiers"));
                    changed = true;
                }
            }
            if (comps.has("minecraft:enchantments") && comps.get("minecraft:enchantments").isJsonObject()) {
                JsonObject enchObj = comps.getAsJsonObject("minecraft:enchantments");
                if (enchObj.has("levels") && enchObj.get("levels").isJsonObject()) {
                    comps.add("minecraft:enchantments", enchObj.get("levels"));
                    changed = true;
                }
            }
            if (comps.has("minecraft:hide_additional_tooltip")) {
                comps.remove("minecraft:hide_additional_tooltip");
                JsonObject display = comps.has("minecraft:tooltip_display") && comps.get("minecraft:tooltip_display").isJsonObject()
                        ? comps.getAsJsonObject("minecraft:tooltip_display")
                        : new JsonObject();
                JsonArray hidden = display.has("hidden_components") && display.get("hidden_components").isJsonArray()
                        ? display.getAsJsonArray("hidden_components")
                        : new JsonArray();
                if (comps.has("minecraft:banner_patterns")) {
                    hidden.add("minecraft:banner_patterns");
                }
                display.add("hidden_components", hidden);
                comps.add("minecraft:tooltip_display", display);
                changed = true;
            }
            for (String textComp : List.of("minecraft:item_name", "minecraft:custom_name")) {
                if (comps.has(textComp) && comps.get(textComp).isJsonPrimitive() && comps.get(textComp).getAsJsonPrimitive().isString()) {
                    String raw = comps.get(textComp).getAsString();
                    if (raw.startsWith("{") && raw.endsWith("}")) {
                        comps.add(textComp, JsonParser.parseString(raw));
                        changed = true;
                    }
                }
            }
        }
        for (var entry : List.copyOf(obj.entrySet())) {
            if (upgradeComponentsRecursive(entry.getValue())) {
                changed = true;
            }
        }
        return changed;
    }

    // 升级 1.21.1 战利品表：26.1.2 禁止 LootItem 使用 minecraft:air；
    // 若条目挂接了函数（如 spawn_tnt / spawn_xp / whirlwind_spawn_entity），改用占位物品并由函数返回 ItemStack.EMPTY，否则改为 minecraft:empty。
    public static byte[] upgradeLootTableJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (upgradeLootEntriesRecursive(obj)) {
            return encode(obj);
        }
        return bytes;
    }

    private static boolean upgradeLootEntriesRecursive(JsonElement el) {
        boolean changed = false;
        if (el == null || el.isJsonNull() || el.isJsonPrimitive()) {
            return false;
        }
        if (el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                if (upgradeLootEntriesRecursive(child)) {
                    changed = true;
                }
            }
            return changed;
        }
        JsonObject obj = el.getAsJsonObject();
        if (obj.has("type") && obj.get("type").isJsonPrimitive()
                && "minecraft:item".equals(obj.get("type").getAsString())
                && obj.has("name") && obj.get("name").isJsonPrimitive()
                && "minecraft:air".equals(obj.get("name").getAsString())) {
            boolean hasFunctions = obj.has("functions") && obj.get("functions").isJsonArray()
                    && !obj.getAsJsonArray("functions").isEmpty();
            if (hasFunctions) {
                obj.addProperty("name", "aether:present");
            } else {
                obj.addProperty("type", "minecraft:empty");
                obj.remove("name");
            }
            changed = true;
        }
        for (var entry : List.copyOf(obj.entrySet())) {
            if (upgradeLootEntriesRecursive(entry.getValue())) {
                changed = true;
            }
        }
        return changed;
    }

    public static byte[] upgradeTrimMaterialJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        obj.remove("ingredient");
        obj.remove("item_model_index");
        return encode(obj);
    }

    private static JsonElement convertIngredientElement(JsonElement el) {
        if (el == null || el.isJsonNull()) {
            return el;
        }
        if (el.isJsonPrimitive()) {
            if (el.getAsJsonPrimitive().isString() && "minecraft:chain".equals(el.getAsString())) {
                return new com.google.gson.JsonPrimitive("minecraft:iron_chain");
            }
            return el;
        }
        if (el.isJsonArray()) {
            JsonArray arr = new JsonArray();
            for (JsonElement child : el.getAsJsonArray()) {
                arr.add(convertIngredientElement(child));
            }
            return arr;
        }
        JsonObject obj = el.getAsJsonObject();
        if (obj.size() == 1 && obj.has("item")) {
            JsonElement itemEl = obj.get("item");
            if (itemEl.isJsonPrimitive() && "minecraft:chain".equals(itemEl.getAsString())) {
                return new com.google.gson.JsonPrimitive("minecraft:iron_chain");
            }
            return itemEl;
        }
        if (obj.size() == 1 && obj.has("tag")) {
            String tag = obj.get("tag").getAsString();
            return new com.google.gson.JsonPrimitive(tag.startsWith("#") ? tag : "#" + tag);
        }
        if (obj.has("type") && !obj.has("neoforge:ingredient_type")) {
            String type = obj.get("type").getAsString();
            if (type.startsWith("neoforge:")) {
                obj.addProperty("neoforge:ingredient_type", type);
                obj.remove("type");
            }
        }
        return obj;
    }

    // 升级 1.21.1 dimension_type/the_aether.json 为 26.1.2 DimensionType.DIRECT_CODEC 格式。
    public static byte[] upgradeDimensionTypeJson(byte[] bytes) {
        JsonObject src = parse(bytes);
        JsonObject dst = new JsonObject();
        copyIfPresent(src, dst, "ambient_light");
        copyIfPresent(src, dst, "coordinate_scale");
        copyIfPresent(src, dst, "has_ceiling");
        copyIfPresent(src, dst, "has_skylight");
        copyIfPresent(src, dst, "height");
        copyIfPresent(src, dst, "infiniburn");
        copyIfPresent(src, dst, "logical_height");
        copyIfPresent(src, dst, "min_y");
        copyIfPresent(src, dst, "monster_spawn_block_light_limit");
        copyIfPresent(src, dst, "monster_spawn_light_level");

        dst.addProperty("has_fixed_time", false);
        dst.addProperty("has_ender_dragon_fight", false);
        dst.addProperty("cardinal_light", "default");
        dst.addProperty("skybox", "overworld");
        dst.addProperty("default_clock", "minecraft:overworld");
        dst.addProperty("timelines", "#minecraft:in_overworld");

        JsonObject attrs = new JsonObject();
        attrs.addProperty("neoforge:custom_skybox", "aether:the_aether");
        JsonObject bedRule = new JsonObject();
        bedRule.addProperty("can_set_spawn", "always");
        bedRule.addProperty("can_sleep", "when_dark");
        JsonObject bedErr = new JsonObject();
        bedErr.addProperty("translate", "block.minecraft.bed.no_sleep");
        bedRule.add("error_message", bedErr);
        attrs.add("minecraft:gameplay/bed_rule", bedRule);
        attrs.addProperty("minecraft:gameplay/respawn_anchor_works", false);
        attrs.addProperty("minecraft:gameplay/can_start_raid", false);
        attrs.addProperty("minecraft:visual/cloud_color", "#ccffffff");
        attrs.addProperty("minecraft:visual/cloud_height", 8.0);
        dst.add("attributes", attrs);
        return encode(dst);
    }

    // 升级 1.21.1 biome JSON 为 26.1.2 effects + attributes 格式。
    public static byte[] upgradeBiomeJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (obj.has("carvers") && obj.get("carvers").isJsonObject()) {
            JsonArray list = new JsonArray();
            for (var entry : obj.getAsJsonObject("carvers").entrySet()) {
                JsonElement val = entry.getValue();
                if (val.isJsonArray()) {
                    for (JsonElement item : val.getAsJsonArray()) {
                        list.add(item);
                    }
                } else if (val.isJsonPrimitive()) {
                    list.add(val);
                }
            }
            obj.add("carvers", list);
        }
        if (obj.has("effects") && obj.get("effects").isJsonObject()) {
            JsonObject oldEffects = obj.getAsJsonObject("effects");
            JsonObject newEffects = new JsonObject();
            JsonObject attrs = obj.has("attributes") && obj.get("attributes").isJsonObject()
                    ? obj.getAsJsonObject("attributes")
                    : new JsonObject();

            copyColor(oldEffects, newEffects, "water_color", "water_color");
            copyColor(oldEffects, newEffects, "foliage_color", "foliage_color");
            copyColor(oldEffects, newEffects, "grass_color", "grass_color");
            copyColor(oldEffects, attrs, "fog_color", "minecraft:visual/fog_color");
            copyColor(oldEffects, attrs, "sky_color", "minecraft:visual/sky_color");
            copyColor(oldEffects, attrs, "water_fog_color", "minecraft:visual/water_fog_color");

            if (oldEffects.has("music")) {
                JsonObject bgMusic = new JsonObject();
                bgMusic.add("default", oldEffects.get("music"));
                attrs.add("minecraft:audio/background_music", bgMusic);
            }
            obj.add("effects", newEffects);
            if (attrs.size() > 0) {
                obj.add("attributes", attrs);
            }
        }
        if (obj.has("spawners") && obj.get("spawners").isJsonObject()) {
            remapMobCategoryKeys(obj.getAsJsonObject("spawners"));
        }
        return encode(obj);
    }

    // 升级 1.21.1 structure JSON 中的扩展 MobCategory 键名。
    public static byte[] upgradeStructureJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (obj.has("spawn_overrides") && obj.get("spawn_overrides").isJsonObject()) {
            if (remapMobCategoryKeys(obj.getAsJsonObject("spawn_overrides"))) {
                return encode(obj);
            }
        }
        return bytes;
    }

    private static boolean remapMobCategoryKeys(JsonObject mapObj) {
        boolean changed = false;
        for (var entry : MOB_CATEGORY_REMAP.entrySet()) {
            if (mapObj.has(entry.getKey())) {
                JsonElement val = mapObj.remove(entry.getKey());
                mapObj.add(entry.getValue(), val);
                changed = true;
            }
        }
        return changed;
    }

    // 升级 1.21.1 noise_settings 中的 initial_density_without_jaggedness -> preliminary_surface_level。
    public static byte[] upgradeNoiseSettingsJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (obj.has("noise_router") && obj.get("noise_router").isJsonObject()) {
            JsonObject router = obj.getAsJsonObject("noise_router");
            if (router.has("initial_density_without_jaggedness") && !router.has("preliminary_surface_level")) {
                router.add("preliminary_surface_level", router.remove("initial_density_without_jaggedness"));
            }
        }
        return encode(obj);
    }

    // 升级 1.21.1 configured_feature：将已移除的 minecraft:random_patch / minecraft:flower 重定向到内置 aether:random_patch，
    // 并将树木配置的 dirt_provider 兼容映射为 26.1.2 的 below_trunk_provider。
    public static byte[] upgradeConfiguredFeatureJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        boolean changed = false;
        if (obj.has("type") && obj.get("type").isJsonPrimitive()) {
            String type = obj.get("type").getAsString();
            if ("minecraft:random_patch".equals(type) || "minecraft:flower".equals(type) || "minecraft:no_bonemeal_flower".equals(type)) {
                obj.addProperty("type", "aether:random_patch");
                changed = true;
            } else if ("minecraft:tree".equals(type) && obj.has("config") && obj.get("config").isJsonObject()) {
                JsonObject cfg = obj.getAsJsonObject("config");
                if (cfg.has("dirt_provider") && !cfg.has("below_trunk_provider")) {
                    cfg.add("below_trunk_provider", cfg.remove("dirt_provider"));
                    cfg.remove("force_dirt");
                    changed = true;
                }
            }
        }
        return changed ? encode(obj) : bytes;
    }

    // 升级 1.21.1 placed_feature：将已更名的 minecraft:single_piece_of_grass 重映射为 26.1.2 原版 minecraft:grass。
    public static byte[] upgradePlacedFeatureJson(byte[] bytes) {
        JsonObject obj = parse(bytes);
        if (obj.has("feature") && obj.get("feature").isJsonPrimitive()
                && "minecraft:single_piece_of_grass".equals(obj.get("feature").getAsString())) {
            obj.addProperty("feature", "minecraft:grass");
            return encode(obj);
        }
        return bytes;
    }

    private static void copyColor(JsonObject from, JsonObject to, String fromKey, String toKey) {
        if (!from.has(fromKey)) {
            return;
        }
        JsonElement el = from.get(fromKey);
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
            int rgb = el.getAsInt() & 0xFFFFFF;
            to.addProperty(toKey, String.format(Locale.ROOT, "#%06x", rgb));
        } else {
            to.add(toKey, el);
        }
    }

    private static void copyIfPresent(JsonObject src, JsonObject dst, String key) {
        if (src.has(key)) {
            dst.add(key, src.get(key));
        }
    }

    private static JsonObject parse(byte[] bytes) {
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static byte[] encode(JsonObject obj) {
        return obj.toString().getBytes(StandardCharsets.UTF_8);
    }
}
