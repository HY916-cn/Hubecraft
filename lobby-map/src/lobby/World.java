package lobby;

import com.mojang.serialization.Lifecycle;
import java.io.*;
import java.net.Proxy;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import net.minecraft.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.notifications.*;
import net.minecraft.server.packs.repository.*;
import net.minecraft.server.permissions.*;
import net.minecraft.server.players.*;
import net.minecraft.util.*;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.debugchart.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.*;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.flat.*;
import net.minecraft.world.level.levelgen.presets.*;
import net.minecraft.world.level.saveddata.maps.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.AABB;

/** 存档写出：把方块网格写成 26.3 原版存档，并用官方服务器类加载、计算光照、放置实体后回存。 */
public final class World {
    static { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }
    // ---------- 网格文件 ----------
    static final class Data { char[] v = new char[G.SX * G.SY * G.SZ]; byte[] biome = new byte[G.SX * G.SZ]; Map<Long, String> be = new HashMap<>(); List<String> ents = new ArrayList<>(); Map<Integer, byte[]> maps = new TreeMap<>(); BlockState at(int x, int y, int z) { return G.in(x, y, z) ? G.STATES[v[G.idx(x, y, z)]] : G.AIR; } }
    static void dump(G g, String file) throws IOException {
        Path p = Path.of(file); Files.createDirectories(p.getParent()); try (FileChannel c = FileChannel.open(p, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            ByteBuffer b = ByteBuffer.allocate(G.SX * G.SZ * 2); for (int y = 0; y < G.SY; y++) { b.clear(); b.asCharBuffer().put(g.v, y * G.SX * G.SZ, G.SX * G.SZ); b.limit(G.SX * G.SZ * 2).position(0); while (b.hasRemaining()) c.write(b); } c.write(ByteBuffer.wrap(g.biome));
            ByteArrayOutputStream bo = new ByteArrayOutputStream(); DataOutputStream o = new DataOutputStream(bo); o.writeInt(g.be.size()); for (var e : g.be.entrySet()) { o.writeLong(e.getKey()); str(o, e.getValue()); } o.writeInt(g.ents.size()); for (String s : g.ents) str(o, s); o.writeInt(MapArt.MAPS.size()); for (var e : MapArt.MAPS.entrySet()) { o.writeInt(e.getKey()); o.write(e.getValue()); } c.write(ByteBuffer.wrap(bo.toByteArray())); }
        StringBuilder m = new StringBuilder(); for (Meta.Spot s : Meta.ALL) m.append(String.join("\t", s.kind(), s.name(), "" + s.x(), "" + s.y(), "" + s.z(), "" + s.yaw(), s.note() == null ? "" : s.note())).append("\n"); Files.writeString(Path.of(file + ".meta.tsv"), m);
    }
    static void str(DataOutputStream o, String s) throws IOException { byte[] b = s.getBytes(StandardCharsets.UTF_8); o.writeInt(b.length); o.write(b); }
    static Data load(String file) throws IOException {
        Data d = new Data(); try (FileChannel c = FileChannel.open(Path.of(file))) { ByteBuffer b = ByteBuffer.allocate(G.SX * G.SZ * 2); for (int y = 0; y < G.SY; y++) { b.clear(); while (b.hasRemaining()) c.read(b); b.flip(); b.asCharBuffer().get(d.v, y * G.SX * G.SZ, G.SX * G.SZ); } ByteBuffer bb = ByteBuffer.wrap(d.biome); while (bb.hasRemaining()) c.read(bb);
            DataInputStream i = new DataInputStream(new BufferedInputStream(java.nio.channels.Channels.newInputStream(c))); int n = i.readInt(); for (int k = 0; k < n; k++) { long q = i.readLong(); d.be.put(q, new String(i.readNBytes(i.readInt()), StandardCharsets.UTF_8)); } n = i.readInt(); for (int k = 0; k < n; k++) d.ents.add(new String(i.readNBytes(i.readInt()), StandardCharsets.UTF_8)); n = i.readInt(); for (int k = 0; k < n; k++) d.maps.put(i.readInt(), i.readNBytes(16384)); }
        return d;
    }

    // ---------- 主流程 ----------
    static long t0 = System.currentTimeMillis(); static void log(String s) { System.out.printf("[%6.1fs] %s%n", (System.currentTimeMillis() - t0) / 1000.0, s); }
    static final BlockPos SPAWN = new BlockPos(0, 81, 4);
    /** write 网格 目录 文件夹 名称 server|single [图标] [时刻]；check 网格 目录 文件夹 */
    public static void main(String[] a) throws Exception {
        Data d = load(a[1]); log("读取网格"); Path root = Path.of(a[2]); int bad;
        if (a[0].equals("write")) { boolean single = a[5].equals("single"); try (var acc = LevelStorageSource.createDefault(root).createAccess(a[3])) { bad = write(acc, d, a[4], single, a.length > 7 ? Long.parseLong(a[7]) : 2000, a.length > 8 && a[8].equals("snow")); if (a.length > 6 && !a[6].isEmpty()) Files.copy(Path.of(a[6]), acc.getLevelPath(LevelResource.ICON_FILE), StandardCopyOption.REPLACE_EXISTING); } Files.deleteIfExists(root.resolve(a[3]).resolve("session.lock")); }
        else try (var acc = LevelStorageSource.createDefault(root).createAccess(a[3])) { bad = check(acc, d); }
        log(bad == 0 ? "完成，无异常" : "完成，异常 " + bad + " 处"); System.out.flush(); Runtime.getRuntime().halt(bad == 0 ? 0 : 2);
    }

    static WorldStem stem(LevelStorageSource.LevelStorageAccess acc, PackRepository packs, String name, boolean single, Data d) throws Exception {
        packs.reload(); WorldDataConfiguration cfg = new WorldDataConfiguration(new DataPackConfig(List.of("vanilla"), List.of()), FeatureFlags.DEFAULT_FLAGS);
        LevelSettings set = new LevelSettings(name, single ? GameType.CREATIVE : GameType.ADVENTURE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), single, cfg);
        WorldLoader.InitConfig init = new WorldLoader.InitConfig(new WorldLoader.PackConfig(packs, cfg, false, true), Commands.CommandSelection.DEDICATED, LevelBasedPermissionSet.OWNER);
        return Util.<WorldStem>blockUntilDone(ex -> WorldLoader.load(init, ctx -> {
            Registry<LevelStem> none = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze(); HolderLookup.Provider reg = ctx.datapackWorldRegistries(); WorldDimensions dims = reg.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions().replaceOverworldGenerator(reg, new FlatLevelSource(sea(reg, d))); WorldDimensions.Complete c = dims.bake(none);
            PrimaryLevelData data = new PrimaryLevelData(set, c.specialWorldProperty(), c.lifecycle()); data.setSpawn(LevelData.RespawnData.of(Level.OVERWORLD, SPAWN, 180, 0)); data.setInitialized(true);
            return new WorldLoader.DataLoadOutput<>(new LevelDataAndDimensions.WorldDataAndGenSettings(data, new WorldGenSettings(new WorldOptions(20261223L, false, false), dims)), c.dimensionsRegistryAccess());
        }, WorldStem::new, Util.backgroundExecutor(), ex)).get();
    }
    /** 岛外为平坦海床与无边海面，海床高度与群系（决定水色与降水）都和网格边缘一致。 */
    static FlatLevelGeneratorSettings sea(HolderLookup.Provider reg, Data d) {
        int[] n = new int[256]; for (int k = G.X0; k <= G.X1; k++) for (int s = 0; s < 4; s++) { int x = s < 2 ? k : s == 2 ? G.X0 : G.X1, z = s < 2 ? s == 0 ? G.Z0 : G.Z1 : k, y = G.SEA; while (y > 32 && !d.at(x, y, z).isSolidRender()) y--; n[y]++; } int bed = 32; for (int y = 32; y < G.SEA; y++) if (n[y] > n[bed]) bed = y; log("海床高度 " + bed);
        Holder<Biome> b = reg.lookupOrThrow(Registries.BIOME).getOrThrow(ResourceKey.create(Registries.BIOME, net.minecraft.resources.Identifier.parse(G.BIOMES.get(d.biome[G.col(G.X0, G.Z0)])))); Optional<HolderSet<net.minecraft.world.level.levelgen.structure.StructureSet>> ns = Optional.of(HolderSet.direct(List.of())); return new FlatLevelGeneratorSettings(ns, b, List.of()).withBiomeAndLayers(List.of(new FlatLayerInfo(1, Blocks.BEDROCK), new FlatLayerInfo(63, Blocks.DEEPSLATE), new FlatLayerInfo(bed - 2, Blocks.STONE), new FlatLayerInfo(3, Blocks.SAND), new FlatLayerInfo(G.SEA - bed, Blocks.WATER)), ns, b);
    }
    static GameRules rules() {
        GameRules r = new GameRules(FeatureFlags.DEFAULT_FLAGS); for (GameRule<Boolean> q : List.of(GameRules.ADVANCE_TIME, GameRules.ADVANCE_WEATHER, GameRules.SPAWN_MOBS, GameRules.SPAWN_MONSTERS, GameRules.SPAWN_PATROLS, GameRules.SPAWN_PHANTOMS, GameRules.SPAWN_WANDERING_TRADERS, GameRules.SPAWN_WARDENS, GameRules.MOB_GRIEFING, GameRules.RAIDS, GameRules.PVP, GameRules.FALL_DAMAGE, GameRules.FIRE_DAMAGE, GameRules.FREEZE_DAMAGE, GameRules.DROWNING_DAMAGE, GameRules.TNT_EXPLODES, GameRules.BLOCK_DROPS, GameRules.SPREAD_VINES, GameRules.SHOW_ADVANCEMENT_MESSAGES, GameRules.LOCATOR_BAR, GameRules.PROJECTILES_CAN_BREAK_BLOCKS, GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS)) r.set(q, false, null);
        r.set(GameRules.KEEP_INVENTORY, true, null); r.set(GameRules.IMMEDIATE_RESPAWN, true, null); r.set(GameRules.RANDOM_TICK_SPEED, 0, null); r.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0, null); r.set(GameRules.RESPAWN_RADIUS, 0, null); r.set(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT, 0, null); return r;
    }

    // ---------- 区块 ----------
    static LevelChunkSection section(Data d, PalettedContainerFactory pf, List<Holder<Biome>> hb, int cx, int cz, int sy) {
        int x0 = cx * 16, z0 = cz * 16, y0 = sy * 16; PalettedContainer<BlockState> c; BlockState f = first(d, x0, y0, z0); boolean uni = true; for (int i = 1; uni && i < 4096; i++) uni = cell(d, x0 + (i & 15), y0 + (i >> 8), z0 + (i >> 4 & 15)) == f;
        c = new PalettedContainer<>(f, pf.blockStatesStrategy()); if (!uni) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) c.getAndSetUnchecked(x, y, z, cell(d, x0 + x, y0 + y, z0 + z));
        PalettedContainer<Holder<Biome>> b = new PalettedContainer<>(hb.get(d.biome[G.col(x0 + 2, z0 + 2)]), pf.biomeStrategy()); for (int z = 0; z < 4; z++) for (int x = 0; x < 4; x++) { Holder<Biome> h = hb.get(d.biome[G.col(x0 + x * 4 + 2, z0 + z * 4 + 2)]); for (int y = 0; y < 4; y++) b.getAndSetUnchecked(x, y, z, h); } LevelChunkSection s = new LevelChunkSection(c, b); s.recalcBlockCounts(); return s;
    }
    static BlockState first(Data d, int x, int y, int z) { return cell(d, x, y, z); }
    static BlockState cell(Data d, int x, int y, int z) { if (y >= G.Y0) return y > G.Y1 ? G.AIR : G.STATES[d.v[G.idx(x, y, z)]]; return y == -64 ? BEDROCK : y < 0 ? DEEP : STONE; }
    static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState(), DEEP = Blocks.DEEPSLATE.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState();

    static List<CompoundTag> blockEntities(Data d, int cx, int cz) {
        List<CompoundTag> l = new ArrayList<>(); for (int y = G.Y0; y <= G.Y1; y++) for (int z = cz * 16; z < cz * 16 + 16; z++) for (int x = cx * 16; x < cx * 16 + 16; x++) {
            BlockState s = G.STATES[d.v[G.idx(x, y, z)]]; if (!s.hasBlockEntity()) continue; String q = d.be.get(G.pack(x, y, z)); CompoundTag t; try { t = q == null ? new CompoundTag() : TagParser.parseCompoundFully(q); } catch (Exception e) { throw new RuntimeException("方块实体数据有误 " + x + "," + y + "," + z + " " + q, e); }
            BlockEntity e = ((EntityBlock) s.getBlock()).newBlockEntity(new BlockPos(x, y, z), s); if (e == null) continue; t.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(e.getType()).toString()); t.putInt("x", x); t.putInt("y", y); t.putInt("z", z); l.add(t); } return l;
    }
    static int write(LevelStorageSource.LevelStorageAccess acc, Data d, String name, boolean single, long time, boolean snow) throws Exception {
        PackRepository packs = ServerPacksSource.createPackRepository(acc); WorldStem stem = stem(acc, packs, name, single, d); log("加载数据包"); RegistryAccess ra = stem.registries().compositeAccess(); PalettedContainerFactory pf = PalettedContainerFactory.create(ra); Registry<Biome> br = ra.lookupOrThrow(Registries.BIOME); List<Holder<Biome>> hb = new ArrayList<>(); for (String b : G.BIOMES) hb.add(br.getOrThrow(ResourceKey.create(Registries.BIOME, net.minecraft.resources.Identifier.parse(b))));
        Path dir = acc.getDimensionPath(Level.OVERWORLD).resolve("region"); Files.createDirectories(dir); int c0 = G.X0 >> 4, c1 = G.X1 >> 4; List<Callable<Integer>> jobs = new ArrayList<>(); for (int rx = c0 >> 5; rx <= c1 >> 5; rx++) for (int rz = c0 >> 5; rz <= c1 >> 5; rz++) { int fx = rx, fz = rz; jobs.add(() -> { int n = 0; try (RegionFileStorage rs = new RegionFileStorage(new RegionStorageInfo(acc.getLevelId(), Level.OVERWORLD, "chunk"), dir, false)) { for (int cz = Math.max(c0, fz * 32); cz <= Math.min(c1, fz * 32 + 31); cz++) for (int cx = Math.max(c0, fx * 32); cx <= Math.min(c1, fx * 32 + 31); cx++) {
            List<SerializableChunkData.SectionData> sec = new ArrayList<>(); for (int sy = -4; sy < 20; sy++) sec.add(new SerializableChunkData.SectionData(sy, section(d, pf, hb, cx, cz, sy), null, null)); ChunkPos cp = new ChunkPos(cx, cz);
            CompoundTag tag = new SerializableChunkData(pf, cp, -4, 0, 0, ChunkStatus.FULL, null, null, UpgradeData.EMPTY, Map.of(), new ChunkAccess.PackedTicks(List.of(), List.of()), new it.unimi.dsi.fastutil.shorts.ShortList[24], false, sec, List.of(), blockEntities(d, cx, cz), new CompoundTag()).write(); rs.write(cp, tag); n++; } } return n; }); }
        ExecutorService ex = Executors.newFixedThreadPool(4); int n = 0; for (Future<Integer> f : ex.invokeAll(jobs)) n += f.get(); ex.shutdown(); log("写出区块 " + n);
        Srv s = new Srv(acc, packs, stem, Optional.of(rules())); s.initServer(); log("启动世界"); ServerLevel l = s.overworld(); l.getWorldBorder().setCenter(0, 0); l.getWorldBorder().setSize(G.SX - 2); l.getWorldBorder().setWarningBlocks(0); l.setChunkForced(SPAWN.getX() >> 4, SPAWN.getZ() >> 4, true); s.clockManager().setTotalTicks(ra.lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), time); if (snow) s.setWeatherParameters(0, 6000000, true, false);
        s.loadAll(l); log("加载全部区块并计算光照"); int bad = compare(l, d, true); bad += entities(s, l, d);
        for (var e : d.maps.entrySet()) { MapId id = l.getFreeMapId(); if (id.id() != e.getKey()) throw new IllegalStateException("地图编号不连续 " + id); CompoundTag t = new CompoundTag(); t.putByteArray("colors", e.getValue()); t.putString("dimension", "minecraft:overworld"); t.putBoolean("locked", true); t.putByte("scale", (byte) 2); t.putBoolean("trackingPosition", false); t.putBoolean("unlimitedTracking", false); t.putInt("xCenter", 0); t.putInt("zCenter", 0); MapItemSavedData m = MapItemSavedData.CODEC.parse(ra.createSerializationContext(NbtOps.INSTANCE), t).getOrThrow(); m.setDirty(); l.setMapData(id, m); } if (!d.maps.isEmpty()) log("写入导览地图 " + d.maps.size() + " 张");
        s.settle(40); s.saveEverything(false, true, true); log("回存"); s.stopServer(); return bad;
    }
    static int entities(Srv s, ServerLevel l, Data d) throws Exception {
        int bad = 0, n = 0; for (String q : d.ents) { CompoundTag t = TagParser.parseCompoundFully(q); ProblemReporter.Collector pr = new ProblemReporter.Collector(); Entity e = EntityType.loadEntityRecursive(TagValueInput.create(pr, l.registryAccess(), t), l, EntitySpawnReason.COMMAND, EntityProcessor.NOP); if (e == null || !pr.isEmpty()) { bad++; if (bad < 12) log("实体数据有误 " + q.substring(0, Math.min(200, q.length())) + " " + pr.getReport()); if (e == null) continue; } if (!l.addFreshEntity(e)) { bad++; log("实体未能加入 " + q.substring(0, Math.min(160, q.length()))); } else n++; } log("放置实体 " + n + "/" + d.ents.size()); return bad;
    }

    // ---------- 校验 ----------
    static int compare(ServerLevel l, Data d, boolean data) {
        int bad = 0, be = 0; Map<String, Integer> why = new TreeMap<>(); for (int cz = G.Z0 >> 4; cz <= G.Z1 >> 4; cz++) for (int cx = G.X0 >> 4; cx <= G.X1 >> 4; cx++) {
            LevelChunk c = l.getChunk(cx, cz); if (!c.isLightCorrect()) why.merge("光照未就绪", 1, Integer::sum); for (int sy = 0; sy < c.getSectionsCount(); sy++) { LevelChunkSection s = c.getSection(sy); int y0 = c.getSectionYFromSectionIndex(sy) * 16; for (int i = 0; i < 4096; i++) { int x = cx * 16 + (i & 15), y = y0 + (i >> 8), z = cz * 16 + (i >> 4 & 15); BlockState w = cell(d, x, y, z), h = s.getBlockState(i & 15, i >> 8, i >> 4 & 15); if (w != h) { bad++; why.merge(G.name(w) + "→" + G.name(h) + " 如 " + (bad < 40 ? x + "," + y + "," + z : ""), 1, Integer::sum); } } }
            be += c.getBlockEntities().size(); for (BlockEntity e : c.getBlockEntities().values()) { String q = d.be.get(G.pack(e.getBlockPos().getX(), e.getBlockPos().getY(), e.getBlockPos().getZ())); if (q == null || !data) continue; try { ProblemReporter.Collector pr = new ProblemReporter.Collector(); BlockEntity f = ((EntityBlock) e.getBlockState().getBlock()).newBlockEntity(e.getBlockPos(), e.getBlockState()); f.loadWithComponents(TagValueInput.create(pr, l.registryAccess(), TagParser.parseCompoundFully(q))); if (!pr.isEmpty()) { bad++; why.merge("方块实体 " + e.getBlockPos().toShortString() + " " + pr.getReport(), 1, Integer::sum); } } catch (Exception x) { throw new RuntimeException(x); } } }
        for (long k : d.be.keySet()) { int[] p = G.unpack(k); if (!d.at(p[0], p[1], p[2]).hasBlockEntity()) { bad++; why.merge("数据无对应方块 " + p[0] + "," + p[1] + "," + p[2] + " " + G.name(d.at(p[0], p[1], p[2])), 1, Integer::sum); } }
        log("核对方块：不一致 " + bad + "，方块实体 " + be); int n = 0; for (var e : why.entrySet()) if (n++ < 40) System.out.println("      " + e.getValue() + "× " + e.getKey()); return bad;
    }
    /** 直接读取实体区域文件，逐个核对类型与坐标。 */
    static int disk(LevelStorageSource.LevelStorageAccess acc, Data d) throws Exception {
        Map<String, Integer> want = wanted(d), got = new TreeMap<>(); try (RegionFileStorage rs = new RegionFileStorage(new RegionStorageInfo("check", Level.OVERWORLD, "entities"), acc.getDimensionPath(Level.OVERWORLD).resolve("entities"), false)) { for (int cz = G.Z0 >> 4; cz <= G.Z1 >> 4; cz++) for (int cx = G.X0 >> 4; cx <= G.X1 >> 4; cx++) { CompoundTag t = rs.read(new ChunkPos(cx, cz)); if (t != null) for (Tag e : t.getListOrEmpty("Entities")) got.merge(where((CompoundTag) e), 1, Integer::sum); } }
        int bad = 0; for (String k : want.keySet()) if (!want.get(k).equals(got.get(k))) { bad++; if (bad < 12) log("存档缺少实体 " + k); } log("存档实体 " + got.values().stream().mapToInt(i -> i).sum() + "，应为 " + d.ents.size()); return bad;
    }
    static int count(ServerLevel l) { int n = 0; for (Entity e : l.getAllEntities()) n++; return n; }
    static Map<String, Integer> wanted(Data d) throws Exception { Map<String, Integer> m = new TreeMap<>(); for (String q : d.ents) m.merge(where(TagParser.parseCompoundFully(q)), 1, Integer::sum); return m; }
    static String where(CompoundTag t) { ListTag p = t.getListOrEmpty("Pos"); return where(t.getStringOr("id", "?"), p.getDoubleOr(0, 0), p.getDoubleOr(1, 0), p.getDoubleOr(2, 0)); }
    /** 展示框按所在方块比较，游动的热带鱼只比数量，其余实体精确到 0.1 格。 */
    static String where(String id, double x, double y, double z) { return id.endsWith("item_frame") ? String.format("%s@%d,%d,%d", id, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)) : id.endsWith("tropical_fish") ? id : String.format(Locale.ROOT, "%s@%.1f,%.1f,%.1f", id, x, y, z); }
    /** 加载成品存档：核对方块与实体，检查邻接稳定性，并让流体自行演算以发现渗漏；不回存。 */
    static int check(LevelStorageSource.LevelStorageAccess acc, Data d) throws Exception {
        PackRepository packs = ServerPacksSource.createPackRepository(acc); WorldStem stem = stem(acc, packs, "check", false, d); Srv s = new Srv(acc, packs, stem, Optional.of(rules())); s.initServer(); ServerLevel l = s.overworld();
        // 冒险模式下，服务器不等区块加载就从出生点向下找地面；出生点区块不常驻时，第一位玩家会落到世界底部
        net.minecraft.world.phys.Vec3 v = net.minecraft.server.level.PlayerSpawnFinder.findSpawn(l, SPAWN).join(); int bad = v.y == SPAWN.getY() ? 0 : 1; log("第一位玩家的落点 " + v);
        s.loadAll(l); log("加载存档"); bad += compare(l, d, false);
        bad += disk(acc, d); int lag = s.ready(l); bad += lag; log("已载入实体 " + count(l) + "，未就绪区块 " + lag);
        // 邻接稳定性
        Map<String, List<String>> un = new TreeMap<>(); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(); for (int y = G.Y0; y <= G.Y1; y++) for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { BlockState a = G.STATES[d.v[G.idx(x, y, z)]]; if (a.isAir() || a.is(Blocks.WATER) || a.is(Blocks.STONE) || a.is(Blocks.DIRT) || a.is(Blocks.SAND)) continue; p.set(x, y, z); BlockState b = Block.updateFromNeighbourShapes(a, l, p); if (!a.canSurvive(l, p)) b = Blocks.AIR.defaultBlockState(); if (a == b || a.getBlock() instanceof LeavesBlock && b.is(a.getBlock())) continue; un.computeIfAbsent(G.name(a) + "→" + (b.is(a.getBlock()) ? "连接变化" : G.name(b)), k -> new ArrayList<>()).add(x + "," + y + "," + z); }
        int u = 0; for (var e : un.entrySet()) { u += e.getValue().size(); System.out.println("      不稳定 " + e.getKey() + " ×" + e.getValue().size() + "：" + String.join(" ", e.getValue().subList(0, Math.min(200, e.getValue().size())))); } log("邻接检查：不稳定 " + u); bad += u;
        // 流体演算
        int f = 0; for (int y = G.Y0; y <= G.Y1; y++) for (int z = G.Z0 + 2; z < G.Z1 - 1; z++) for (int x = G.X0 + 2; x < G.X1 - 1; x++) { BlockState a = G.STATES[d.v[G.idx(x, y, z)]]; if (a.getFluidState().isEmpty()) continue; boolean edge = false; for (Direction q : Direction.values()) { BlockState n = d.at(x + q.getStepX(), y + q.getStepY(), z + q.getStepZ()); if (q != Direction.UP && !n.isSolidRender() && !n.is(Blocks.WATER)) edge = true; } if (edge || !a.getFluidState().isSource()) { l.scheduleTick(new BlockPos(x, y, z), a.getFluidState().getType(), 1 + f % 5); f++; } }
        s.settle(400); Map<String, List<String>> fl = new TreeMap<>(); for (int y = G.Y0; y <= G.Y1; y++) for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) { BlockState a = G.STATES[d.v[G.idx(x, y, z)]], b = l.getBlockState(p.set(x, y, z)); if (a != b && !(a.getBlock() instanceof LeavesBlock)) fl.computeIfAbsent(G.name(a) + "→" + G.name(b), k -> new ArrayList<>()).add(x + "," + y + "," + z); } int w = 0; for (var e : fl.entrySet()) { w += e.getValue().size(); System.out.println("      流动后 " + e.getKey() + " ×" + e.getValue().size() + "：" + String.join(" ", e.getValue().subList(0, Math.min(8, e.getValue().size())))); } log("流体演算 " + f + " 处，变化 " + w + "，尚未执行 " + l.getFluidTicks().count()); bad += w;
        Map<String, Integer> now = new TreeMap<>(); int mv = 0, n = 0; for (Entity e : l.getAllEntities()) { now.merge(where(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), e.getX(), e.getY(), e.getZ()), 1, Integer::sum); if (e instanceof net.minecraft.world.entity.animal.fish.TropicalFish && !e.isInWater()) { mv++; log("鱼离开了水 " + e.blockPosition().toShortString()); } } for (var e : wanted(d).entrySet()) { n += now.getOrDefault(e.getKey(), 0); if (!e.getValue().equals(now.get(e.getKey()))) { mv++; if (mv < 20) log("运行后缺少实体 " + e.getKey()); } } log("运行 400 刻后仍在的实体 " + n + "/" + d.ents.size()); return bad + mv;
    }

    // ---------- 无界面服务器 ----------
    static final class Srv extends MinecraftServer {
        static final Services NONE; static { Services v = null; try { var f = net.minecraft.gametest.framework.GameTestServer.class.getDeclaredField("NO_SERVICES"); f.setAccessible(true); v = (Services) f.get(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } NONE = v; }
        final LocalSampleLogger ticks = new LocalSampleLogger(4); static final TicketType KEEP = new TicketType(0L, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION);
        Srv(LevelStorageSource.LevelStorageAccess acc, PackRepository packs, WorldStem stem, Optional<GameRules> rules) { super(Thread.currentThread(), acc, packs, stem, rules, Proxy.NO_PROXY, DataFixers.getDataFixer(), NONE, LoggingLevelLoadListener.forDedicatedServer(), false, new NotificationManager()); }
        @Override protected boolean initServer() { setPlayerList(new PlayerList(this, registries(), playerDataStorage, new EmptyNotificationService()) {}); net.minecraft.gizmos.Gizmos.withCollector(net.minecraft.gizmos.GizmoCollector.NOOP); loadLevel(); return true; }
        void loadAll(ServerLevel l) { ServerChunkCache c = l.getChunkSource(); int c0 = G.X0 >> 4, c1 = G.X1 >> 4; for (int z = c0; z <= c1; z++) for (int x = c0; x <= c1; x++) c.addTicketWithRadius(KEEP, new ChunkPos(x, z), 2); for (int z = c0; z <= c1; z++) for (int x = c0; x <= c1; x++) c.getChunk(x, z, ChunkStatus.FULL, true); runAllTasks(); }
        /** 推进若干刻，使光照与实体加载收尾。 */
        void settle(int n) { for (int i = 0; i < n; i++) { tickServer(() -> true); drain(); } }
        void drain() { boolean any = true; while (any) { any = false; for (ServerLevel l : getAllLevels()) while (l.getChunkSource().pollTask()) any = true; managedBlock(() -> getPendingTasksCount() == 0); } }
        /** 等到全部区块的实体读取完毕；此后计划刻（流体等）才会在所有区块执行。 */
        int ready(ServerLevel l) throws Exception { long t0 = System.currentTimeMillis(); int left = 1; while (left > 0 && System.currentTimeMillis() - t0 < 40000) { settle(1); left = 0; for (int z = G.Z0 >> 4; z <= G.Z1 >> 4; z++) for (int x = G.X0 >> 4; x <= G.X1 >> 4; x++) if (!l.areEntitiesLoaded(ChunkPos.pack(x, z))) left++; if (left > 0) Thread.sleep(5); } return left; }
        @Override protected void waitUntilNextTick() { runAllTasks(); }
        @Override public void stopServer() { super.stopServer(); }
        @Override protected SampleLogger getTickTimeLogger() { return ticks; } @Override public boolean isTickTimeLoggingEnabled() { return false; }
        @Override public SystemReport fillServerSystemReport(SystemReport r) { return r; } @Override public LevelBasedPermissionSet operatorUserPermissions() { return LevelBasedPermissionSet.OWNER; } @Override public PermissionSet getFunctionCompilationPermissions() { return LevelBasedPermissionSet.OWNER; }
        @Override public boolean shouldRconBroadcast() { return false; } @Override public boolean isDedicatedServer() { return true; } @Override public int getRateLimitPacketsPerSecond() { return 0; } @Override public int getCommandSpamThresholdSeconds() { return 0; } @Override public int getChatSpamThresholdSeconds() { return 0; }
        @Override public int getMaxPlayers() { return 1; } @Override public boolean useNativeTransport() { return false; } @Override public boolean isPublished() { return false; } @Override public boolean shouldInformAdmins() { return false; } @Override public boolean isSingleplayerOwner(NameAndId n) { return false; }
    }
}
