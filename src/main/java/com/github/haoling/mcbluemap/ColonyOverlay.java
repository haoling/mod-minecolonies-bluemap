package com.github.haoling.mcbluemap;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.core.MineColonies;
import de.bluecolored.bluemap.api.BlueMapAPI;
import de.bluecolored.bluemap.api.BlueMapMap;
import de.bluecolored.bluemap.api.BlueMapWorld;
import de.bluecolored.bluemap.api.markers.MarkerSet;
import de.bluecolored.bluemap.api.markers.ShapeMarker;
import de.bluecolored.bluemap.api.math.Color;
import de.bluecolored.bluemap.api.math.Shape;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.ChunkPos;

/** MineColonies の建物の枠・占有チャンク・限界の円を、BlueMap のマーカーに作り直す。 */
final class ColonyOverlay {
    private static final String SET_BUILDINGS = "mc-buildings";
    private static final String SET_CLAIMS = "mc-claims";
    private static final String SET_LIMIT = "mc-limit";
    private static final String TRANSLATION_PREFIX = "com.minecolonies.building.";

    /** 1 つのコロニーぶんの、描くべきマーカー（ワールドごとに使い回す）。 */
    private record Built(ServerLevel level, List<Item> buildings, List<Item> claims, List<Item> limits) {}

    private record Item(String id, ShapeMarker marker) {}

    static void update(BlueMapAPI api, MinecraftServer server) {
        List<Built> all = new ArrayList<>();
        for (IColony colony : IColonyManager.getInstance().getAllColonies()) {
            if (!(colony.getWorld() instanceof ServerLevel level)) continue;
            all.add(build(colony, level));
        }
        for (BlueMapMap map : api.getMaps()) {
            MarkerSet buildings = set(map, SET_BUILDINGS, "村の建物");
            MarkerSet claims = set(map, SET_CLAIMS, "村の領地");
            MarkerSet limit = set(map, SET_LIMIT, "村の限界範囲");
            buildings.getMarkers().clear();
            claims.getMarkers().clear();
            limit.getMarkers().clear();
            for (Built b : all) {
                BlueMapWorld world = api.getWorld(b.level()).orElse(null);
                if (world == null || !world.equals(map.getWorld())) continue;
                if (Config.SHOW_BUILDINGS.get()) b.buildings().forEach(i -> buildings.put(i.id(), i.marker()));
                if (Config.SHOW_CLAIMS.get()) b.claims().forEach(i -> claims.put(i.id(), i.marker()));
                if (Config.SHOW_LIMIT.get()) b.limits().forEach(i -> limit.put(i.id(), i.marker()));
            }
        }
    }

    private static Built build(IColony colony, ServerLevel level) {
        int cid = colony.getID();
        List<Item> buildings = new ArrayList<>();
        List<Item> claims = new ArrayList<>();
        List<Item> limits = new ArrayList<>();

        for (IBuilding b : colony.getServerBuildingManager().getBuildings().values()) {
            Item item = buildingMarker(cid, b);
            if (item != null) buildings.add(item);
        }
        claimMarkers(cid, colony, claims);
        limits.add(limitMarker(cid, colony));
        return new Built(level, buildings, claims, limits);
    }

    // ---- 建物 ----

    private static Item buildingMarker(int cid, IBuilding b) {
        Tuple<BlockPos, BlockPos> c = b.getCorners();
        BlockPos lo = c.getA();
        BlockPos hi = c.getB();
        int minX = Math.min(lo.getX(), hi.getX());
        int maxX = Math.max(lo.getX(), hi.getX()) + 1;
        int minZ = Math.min(lo.getZ(), hi.getZ());
        int maxZ = Math.max(lo.getZ(), hi.getZ()) + 1;
        int y = Math.max(lo.getY(), hi.getY()) + 1;

        String path = b.getBuildingType().getRegistryName().getPath();
        BuildingStyle.Style style = BuildingStyle.of(path);
        int level = b.getBuildingLevel();
        String custom = b.getBuildingDisplayName();
        boolean hasCustom = custom != null && !custom.isEmpty() && !custom.startsWith(TRANSLATION_PREFIX);

        String label = style.name() + " Lv" + level;
        StringBuilder detail = new StringBuilder("<b>").append(esc(style.name())).append("</b>");
        if (hasCustom) detail.append("（").append(esc(custom)).append("）");
        detail.append("<br>レベル: ").append(level);
        if (level == 0) detail.append("（建設待ち）");
        detail.append("<br>").append(String.format("X %d / Y %d / Z %d", b.getPosition().getX(), b.getPosition().getY(),
                b.getPosition().getZ()));
        List<String> names = new ArrayList<>();
        int count = 0;
        for (ICitizenData d : b.getAllAssignedCitizen()) {
            count++;
            names.add(d.getName());
        }
        String who = path.equals("residence") || path.equals("townhall") || path.equals("tavern") ? "住人" : "従業員";
        detail.append("<br>").append(who).append(": ").append(count).append("人");
        if (Config.SHOW_CITIZEN_NAMES.get() && !names.isEmpty()) {
            detail.append("<br>").append(esc(String.join("、", names)));
        }

        float alpha = level == 0 ? 0.25f : 0.5f;
        ShapeMarker m = ShapeMarker.builder()
                .label(label)
                .detail(detail.toString())
                .shape(Shape.createRect(minX, minZ, maxX, maxZ), y)
                .fillColor(color(style.rgb(), alpha))
                .lineColor(color(style.rgb(), 1f))
                .lineWidth(2)
                .depthTestEnabled(false)
                .build();
        return new Item("b" + cid + "|" + b.getPosition().getX() + "," + b.getPosition().getY() + ","
                + b.getPosition().getZ(), m);
    }

    // ---- 領地（占有チャンク） ----

    private static void claimMarkers(int cid, IColony colony, List<Item> out) {
        if (!(colony instanceof com.minecolonies.core.colony.Colony core)) return;
        Set<Long> chunks = new HashSet<>(core.getClaimData().keySet());
        if (chunks.isEmpty()) return;
        float y = colony.getCenter().getY() + 1;
        int n = 0;

        // 塗り: 同じ行（z）で、東西に続くチャンクを 1 つの四角にまとめる。
        TreeSet<Long> sorted = new TreeSet<>((p, q) -> {
            ChunkPos a = new ChunkPos(p);
            ChunkPos b = new ChunkPos(q);
            return a.z != b.z ? Integer.compare(a.z, b.z) : Integer.compare(a.x, b.x);
        });
        sorted.addAll(chunks);
        ChunkPos runStart = null;
        ChunkPos prev = null;
        for (long key : sorted) {
            ChunkPos p = new ChunkPos(key);
            if (runStart != null && p.z == prev.z && p.x == prev.x + 1) {
                prev = p;
                continue;
            }
            if (runStart != null) out.add(fill(cid, n++, runStart, prev, y));
            runStart = p;
            prev = p;
        }
        if (runStart != null) out.add(fill(cid, n++, runStart, prev, y));

        // 縁: 隣に領地が無い辺だけを、細い帯で描く。
        double w = 0.4;
        for (long key : sorted) {
            ChunkPos p = new ChunkPos(key);
            double x0 = p.getMinBlockX();
            double z0 = p.getMinBlockZ();
            double x1 = x0 + 16;
            double z1 = z0 + 16;
            if (!chunks.contains(ChunkPos.asLong(p.x, p.z - 1))) out.add(edge(cid, n++, x0, z0 - w, x1, z0 + w, y));
            if (!chunks.contains(ChunkPos.asLong(p.x, p.z + 1))) out.add(edge(cid, n++, x0, z1 - w, x1, z1 + w, y));
            if (!chunks.contains(ChunkPos.asLong(p.x - 1, p.z))) out.add(edge(cid, n++, x0 - w, z0, x0 + w, z1, y));
            if (!chunks.contains(ChunkPos.asLong(p.x + 1, p.z))) out.add(edge(cid, n++, x1 - w, z0, x1 + w, z1, y));
        }
    }

    private static Item fill(int cid, int n, ChunkPos a, ChunkPos b, float y) {
        ShapeMarker m = ShapeMarker.builder()
                .label("村の領地")
                .detail("<b>村の領地</b><br>いま建物を置ける範囲です。")
                .shape(Shape.createRect(a.getMinBlockX(), a.getMinBlockZ(), b.getMinBlockX() + 16, b.getMinBlockZ() + 16),
                        y)
                .fillColor(color(0x40B0FF, 0.12f))
                .lineColor(color(0x40B0FF, 0f))
                .lineWidth(0)
                .depthTestEnabled(false)
                .build();
        return new Item("c" + cid + "|f" + n, m);
    }

    private static Item edge(int cid, int n, double x0, double z0, double x1, double z1, float y) {
        ShapeMarker m = ShapeMarker.builder()
                .label("村の領地")
                .shape(Shape.createRect(x0, z0, x1, z1), y)
                .fillColor(color(0x1070E0, 0.9f))
                .lineColor(color(0x1070E0, 0f))
                .lineWidth(0)
                .depthTestEnabled(false)
                .build();
        return new Item("c" + cid + "|e" + n, m);
    }

    // ---- 限界の円 ----

    private static Item limitMarker(int cid, IColony colony) {
        int max = MineColonies.getConfig().getServer().maxColonySize.get();
        BlockPos center = colony.getCenter();
        double radius = max * 16.0;
        String detail = "<b>村の限界範囲</b><br>市庁舎から " + max + " チャンク（" + (int) radius
                + " ブロック）まで。これより外には、建物を置けません。";
        ShapeMarker m = ShapeMarker.builder()
                .label("村の限界範囲")
                .detail(detail)
                .shape(Shape.createCircle(center.getX() + 0.5, center.getZ() + 0.5, radius, 96), center.getY() + 1f)
                .fillColor(color(0xE04040, 0.03f))
                .lineColor(color(0xE04040, 0.9f))
                .lineWidth(3)
                .depthTestEnabled(false)
                .build();
        return new Item("l" + cid, m);
    }

    // ---- 共通 ----

    private static MarkerSet set(BlueMapMap map, String id, String label) {
        return map.getMarkerSets().computeIfAbsent(id,
                k -> MarkerSet.builder().label(label).toggleable(true).defaultHidden(false).build());
    }

    private static Color color(int rgb, float alpha) {
        return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, alpha);
    }

    private static String esc(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private ColonyOverlay() {}
}
