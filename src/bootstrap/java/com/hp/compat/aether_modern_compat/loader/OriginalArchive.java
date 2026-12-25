package com.hp.compat.aether_modern_compat.loader;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class OriginalArchive {
    public static final String NAME = "aether-1.21.1-1.5.10-neoforge.jar";
    public static final int SIZE = 40223909;
    public static final String SHA256 = "a999a9265eb550a46a0f8eedfee7c3c75371d7f6cf34b7c09ff800e48633e9f8";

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

    private OriginalArchive() {}

    // 校验与读取使用同一份内存快照，不修改、不移动、不解压原包，不在运行期持有文件句柄。
    public static byte[] verify(Path mods) throws IOException {
        Path source = mods.resolve(NAME);
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS) || Files.size(source) != SIZE) {
            throw new IOException("Missing or incorrect original file in mods/" + NAME);
        }
        byte[] snapshot;
        try (var stream = Files.newInputStream(source, LinkOption.NOFOLLOW_LINKS)) {
            snapshot = stream.readNBytes(SIZE + 1);
        }
        if (snapshot.length != SIZE) {
            throw new IOException("Original file size mismatch: " + NAME);
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(snapshot);
            if (!SHA256.equals(HexFormat.of().formatHex(digest))) {
                throw new IOException("Original file checksum mismatch: " + NAME);
            }
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }

        // 检查改名后重复安装的同一原包，保留其他候选模组不受影响。
        try (var files = Files.newDirectoryStream(mods)) {
            for (Path file : files) {
                if (file.equals(source)
                        || !file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")
                        || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                        || Files.size(file) != SIZE) {
                    continue;
                }
                if (Files.mismatch(source, file) == -1L) {
                    throw new IOException("Duplicate original archive: " + file);
                }
            }
        }
        return snapshot;
    }

    // 客户端仅提取美术、音效、语言、图集与内置资源包，服务端仅提取玩法数据与内置数据包，绝不读取任何 class/服务/元数据。
    public static ArchiveSnapshot open(Path mods, boolean clientSide) throws IOException {
        byte[] snapshot = verify(mods);
        Map<String, byte[]> mainEntries = new HashMap<>();
        Map<String, Map<String, byte[]>> builtinPacks = new HashMap<>();
        Map<String, byte[]> nitrogenAssets = new HashMap<>();
        Map<String, byte[]> cumulusAssets = new HashMap<>();

        byte[] nitrogenJar = null;
        byte[] cumulusJar = null;
        long total = 0L;

        try (var zip = new ZipInputStream(new ByteArrayInputStream(snapshot))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null;) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName();
                if (clientSide && EMBEDDED_NITROGEN.equals(name)) {
                    nitrogenJar = readBounded(zip, MAX_ENTRY_BYTES, name);
                    continue;
                }
                if (clientSide && EMBEDDED_CUMULUS.equals(name)) {
                    cumulusJar = readBounded(zip, MAX_ENTRY_BYTES, name);
                    continue;
                }
                if (name.startsWith("packs/")) {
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
                    byte[] bytes = readBounded(zip, MAX_ENTRY_BYTES, name);
                    total += bytes.length;
                    if (total > MAX_TOTAL_BYTES) {
                        throw new IOException("Archive resource total exceeded limit");
                    }
                    builtinPacks.computeIfAbsent(packName, ignored -> new HashMap<>()).put(inner, bytes);
                    continue;
                }
                boolean keepMain = clientSide ? isAllowedClientPath(name) : isAllowedServerPath(name);
                if (!keepMain) {
                    continue;
                }
                byte[] bytes = readBounded(zip, MAX_ENTRY_BYTES, name);
                total += bytes.length;
                if (total > MAX_TOTAL_BYTES) {
                    throw new IOException("Archive resource total exceeded limit");
                }
                if (mainEntries.put(name, bytes) != null) {
                    throw new IOException("Duplicate resource entry: " + name);
                }
            }
        }

        if (clientSide) {
            if (nitrogenJar == null) {
                throw new IOException("Missing embedded nitrogen archive inside original JAR");
            }
            if (cumulusJar == null) {
                throw new IOException("Missing embedded cumulus archive inside original JAR");
            }
            extractEmbeddedAssets(nitrogenJar, "assets/nitrogen_internals/", nitrogenAssets);
            extractEmbeddedAssets(cumulusJar, "assets/cumulus_menus/", cumulusAssets);
        }

        return new ArchiveSnapshot(
                Map.copyOf(mainEntries),
                builtinPacks,
                Map.copyOf(nitrogenAssets),
                Map.copyOf(cumulusAssets)
        );
    }

    private static void extractEmbeddedAssets(byte[] nestedJar, String prefix, Map<String, byte[]> out) throws IOException {
        try (var zip = new ZipInputStream(new ByteArrayInputStream(nestedJar))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null;) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName();
                if (!name.startsWith(prefix)) {
                    continue;
                }
                String rel = name.substring(prefix.length());
                if (!isSafeRelativePath(rel) || !rel.matches("[a-z0-9_./-]+\\.(json|png|mcmeta)")) {
                    continue;
                }
                byte[] bytes = readBounded(zip, MAX_ENTRY_BYTES, name);
                if (out.put(rel, bytes) != null) {
                    throw new IOException("Duplicate embedded asset: " + name);
                }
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

    private static byte[] readBounded(ZipInputStream zip, int maxBytes, String name) throws IOException {
        byte[] bytes = zip.readNBytes(maxBytes + 1);
        if (bytes.length > maxBytes) {
            throw new IOException("Oversized archive entry: " + name);
        }
        return bytes;
    }
}
