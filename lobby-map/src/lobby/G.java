package lobby;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.*;

/** 体素网格 + 地表信息层。所有坐标均为 Minecraft 世界坐标（X 东、Z 南、Y 上）。 */
public final class G {
    public static final int X0 = -384, Z0 = -384, Y0 = 32, SX = 768, SZ = 768, SY = 176; // y 32..207
    public static final int X1 = X0 + SX - 1, Z1 = Z0 + SZ - 1, Y1 = Y0 + SY - 1;
    public static final int SEA = 62;

    public final char[] v = new char[SX * SY * SZ];
    /** 设计地面高度（最高实体方块 y），浮点用于半砖过渡。 */
    public final float[] h = new float[SX * SZ];
    /** 占用标记，见 OCC_*。 */
    public final short[] occ = new short[SX * SZ];
    /** 生物群系索引（每列），见 BIOMES。 */
    public final byte[] biome = new byte[SX * SZ];
    /** 方块实体 NBT（SNBT 字符串），键为 pack(x,y,z)。 */
    public final Map<Long, String> be = new LinkedHashMap<>();
    /** 实体（SNBT 字符串，含 Pos）。 */
    public final List<String> ents = new ArrayList<>();

    public static final int ROAD = 1, BUILD = 2, RAIL = 4, WATER = 8, PLAZA = 16, KEEP = 32, PAD = 64, BRIDGE = 128, TUNNEL = 256, SAND = 512, ROCK = 1024, SOFT = 2048;
    public static final List<String> BIOMES = List.of("warm_ocean", "beach", "forest", "meadow", "plains", "lukewarm_ocean", "snowy_plains", "frozen_ocean", "snowy_beach", "grove", "frozen_river", "cherry_grove");

    // ---------- 方块解析 ----------
    private static final Map<String, BlockState> CACHE = new HashMap<>();
    public static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public static BlockState b(String s) {
        BlockState r = CACHE.get(s);
        if (r != null) return r;
        int i = s.indexOf('[');
        String name = i < 0 ? s : s.substring(0, i);
        Identifier id = Identifier.parse(name);
        if (!BuiltInRegistries.BLOCK.containsKey(id)) throw new IllegalArgumentException("未知方块: " + s);
        Block b = BuiltInRegistries.BLOCK.getValue(id);
        BlockState st = b.defaultBlockState();
        if (b instanceof LeavesBlock) st = with(st, "persistent", "true");
        if (i >= 0) for (String kv : s.substring(i + 1, s.length() - 1).split(",")) {
            if (kv.isBlank()) continue;
            String[] p = kv.split("=");
            st = with(st, p[0].trim(), p[1].trim());
        }
        CACHE.put(s, st);
        return st;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static BlockState with(BlockState st, String k, String val) {
        Property p = st.getBlock().getStateDefinition().getProperty(k);
        if (p == null) throw new IllegalArgumentException("方块 " + st + " 没有属性 " + k);
        Optional o = p.getValue(val);
        if (o.isEmpty()) throw new IllegalArgumentException("方块 " + st + " 属性 " + k + " 没有取值 " + val);
        return (BlockState) st.setValue(p, (Comparable) o.get());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String prop(BlockState st, String k) {
        Property p = st.getBlock().getStateDefinition().getProperty(k);
        return p == null ? null : p.getName(st.getValue(p));
    }

    public static boolean has(BlockState st, String k) { return st.getBlock().getStateDefinition().getProperty(k) != null; }
    public static String name(BlockState st) { return BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath(); }
    public static boolean exists(String n) { return BuiltInRegistries.BLOCK.containsKey(Identifier.parse(n)); }

    // ---------- 读写 ----------
    public static boolean in(int x, int y, int z) { return x >= X0 && x <= X1 && z >= Z0 && z <= Z1 && y >= Y0 && y <= Y1; }
    public static boolean in(int x, int z) { return x >= X0 && x <= X1 && z >= Z0 && z <= Z1; }
    public static int idx(int x, int y, int z) { return ((y - Y0) * SZ + (z - Z0)) * SX + (x - X0); }
    public static int col(int x, int z) { return (z - Z0) * SX + (x - X0); }
    public static long pack(int x, int y, int z) { return ((long) (x + 4096) << 40) | ((long) (z + 4096) << 16) | (y + 1024); }
    public static int[] unpack(long k) { return new int[]{(int) (k >> 40) - 4096, (int) (k & 0xffff) - 1024, (int) ((k >> 16) & 0xffffff) - 4096}; }

    public static final BlockState[] STATES;
    static {
        STATES = new BlockState[Block.BLOCK_STATE_REGISTRY.size()];
        for (int i = 0; i < STATES.length; i++) STATES[i] = Block.BLOCK_STATE_REGISTRY.byId(i);
    }
    public static int id(BlockState s) { return Block.BLOCK_STATE_REGISTRY.getId(s); }

    public BlockState get(int x, int y, int z) { return in(x, y, z) ? STATES[v[idx(x, y, z)]] : AIR; }
    public void set(int x, int y, int z, BlockState s) {
        if (!in(x, y, z)) return;
        v[idx(x, y, z)] = (char) id(s);
        if (!be.isEmpty()) be.remove(pack(x, y, z));
    }
    public void set(int x, int y, int z, String s) { set(x, y, z, s.indexOf('|') >= 0 ? Mix.of(s).at(x, y, z) : b(s)); }
    public boolean air(int x, int y, int z) { return !in(x, y, z) || STATES[v[idx(x, y, z)]].isAir(); }
    public void nbt(int x, int y, int z, String snbt) { be.put(pack(x, y, z), snbt); }

    public float h(int x, int z) { return in(x, z) ? h[col(x, z)] : 50; }
    public int hi(int x, int z) { return (int) Math.floor(h(x, z) + 1e-4); }
    public int occ(int x, int z) { return in(x, z) ? occ[col(x, z)] : 0; }
    public void mark(int x, int z, int bit) { if (in(x, z)) occ[col(x, z)] |= (short) bit; }
    public boolean free(int x, int z) { return occ(x, z) == 0; }

    /** 自上而下第一个非空气方块。 */
    public int top(int x, int z) {
        if (!in(x, z)) return Y0 - 1;
        for (int y = Y1; y >= Y0; y--) if (!STATES[v[idx(x, y, z)]].isAir()) return y;
        return Y0 - 1;
    }

    // ---------- 噪声与散列 ----------
    public static int hash(int x, int y, int z, int seed) {
        int n = x * 374761393 + y * 668265263 + z * 1274126177 + seed * 1103515245;
        n = (n ^ (n >>> 13)) * 1274126177;
        n ^= n >>> 16;
        n *= 0x5bd1e995;
        return (n ^ (n >>> 15)) & 0x7fffffff;
    }
    public static double rnd(int x, int y, int z, int seed) { return hash(x, y, z, seed) / 2147483648.0; }

    private static double fade(double t) { return t * t * t * (t * (t * 6 - 15) + 10); }
    private static double grad(int h, double x, double y, double z) {
        int k = h & 15; double u = k < 8 ? x : y, w = k < 4 ? y : (k == 12 || k == 14 ? x : z);
        return ((k & 1) == 0 ? u : -u) + ((k & 2) == 0 ? w : -w);
    }
    /** 柏林噪声，约 [-1,1]。 */
    public static double noise(double x, double y, double z, int seed) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
        x -= xi; y -= yi; z -= zi;
        double u = fade(x), w = fade(y), t = fade(z);
        double a = lerp(u, grad(hash(xi, yi, zi, seed), x, y, z), grad(hash(xi + 1, yi, zi, seed), x - 1, y, z));
        double b = lerp(u, grad(hash(xi, yi + 1, zi, seed), x, y - 1, z), grad(hash(xi + 1, yi + 1, zi, seed), x - 1, y - 1, z));
        double c = lerp(u, grad(hash(xi, yi, zi + 1, seed), x, y, z - 1), grad(hash(xi + 1, yi, zi + 1, seed), x - 1, y, z - 1));
        double d = lerp(u, grad(hash(xi, yi + 1, zi + 1, seed), x, y - 1, z - 1), grad(hash(xi + 1, yi + 1, zi + 1, seed), x - 1, y - 1, z - 1));
        return lerp(t, lerp(w, a, b), lerp(w, c, d));
    }
    public static double noise(double x, double z, int seed) { return noise(x, 0.37, z, seed); }
    public static double fbm(double x, double z, int oct, int seed) {
        double s = 0, a = 1, n = 0;
        for (int i = 0; i < oct; i++) { s += a * noise(x, z, seed + i * 31); n += a; a *= .5; x *= 2.03; z *= 2.03; }
        return s / n;
    }
    public static double lerp(double t, double a, double b) { return a + t * (b - a); }
    public static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }
    public static double smooth(double a, double b, double v) { double t = clamp((v - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }
}
