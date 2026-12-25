package com.hp.compat.aether_modern_compat.pack;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class LocalPack extends AbstractPackResources {
    private final PackType type;
    private final Map<String, Map<String, byte[]>> files;
    private final Map<String, byte[]> rootResources;

    private LocalPack(PackLocationInfo info, PackType type, Map<String, Map<String, byte[]>> files, Map<String, byte[]> rootResources) {
        super(info);
        this.type = type;
        this.files = files;
        this.rootResources = rootResources;
    }

    public static void install(
            AddPackFindersEvent event,
            String id,
            Component title,
            Map<String, Map<String, byte[]>> files,
            Map<String, byte[]> rootResources,
            boolean required,
            Pack.Position position,
            boolean fixedPosition
    ) {
        PackType type = event.getPackType();
        var info = new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.empty());
        var supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo location) {
                return new LocalPack(location, type, files, rootResources);
            }

            @Override
            public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return openPrimary(location);
            }
        };
        var metadata = new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
        event.addRepositorySource(out -> out.accept(new Pack(
                info, supplier, metadata, new PackSelectionConfig(required, position, fixedPosition)
        )));
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... path) {
        String key = String.join("/", path);
        byte[] bytes = rootResources.get(key);
        return bytes == null ? null : () -> new ByteArrayInputStream(bytes);
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType requested, Identifier id) {
        if (type != requested) {
            return null;
        }
        byte[] bytes = files.getOrDefault(id.getNamespace(), Map.of()).get(id.getPath());
        return bytes == null ? null : () -> new ByteArrayInputStream(bytes);
    }

    @Override
    public void listResources(PackType requested, String namespace, String directory, ResourceOutput output) {
        if (type != requested || !files.containsKey(namespace)) {
            return;
        }
        String prefix = directory.isEmpty() ? "" : directory + "/";
        files.get(namespace).forEach((path, bytes) -> {
            if (path.startsWith(prefix)) {
                output.accept(Identifier.fromNamespaceAndPath(namespace, path), () -> new ByteArrayInputStream(bytes));
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType requested) {
        return type == requested ? files.keySet() : Set.of();
    }

    @Override
    public void close() {}
}
