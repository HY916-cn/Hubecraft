package mod;

import java.util.*;
import lobby.*;
import net.minecraft.core.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 冬日主题转换：以原版地图成品为底，换季植被、铺设积雪、冻结水面，再加节日布置。 */
public final class Winter {
    static G g; static final int L = G.SX * G.SZ;
    static final int AIR = 0, LEAF = 1, LOG = 2, PLANT = 3, WATER = 4, FULL = 5, STAIR = 6, SLAB = 7, LIGHT = 8, OTHER = 9;
    static final byte[] KIND = new byte[G.STATES.length];
    static { for (int i = 0; i < KIND.length; i++) KIND[i] = (byte) kind(G.STATES[i]); }
    static int kind(BlockState s) {
        if (s.isAir()) return AIR; Block b = s.getBlock(); String n = G.name(s); if (b instanceof LeavesBlock) return LEAF; if (s.is(Blocks.WATER) || s.is(Blocks.BUBBLE_COLUMN)) return WATER;
        if (b instanceof VegetationBlock || b instanceof SugarCaneBlock || n.endsWith("moss_carpet") || n.equals("leaf_litter") || n.equals("bamboo") || n.equals("hanging_roots")) return PLANT;
        if ((n.endsWith("_log") || n.endsWith("_wood")) && !n.startsWith("stripped")) return LOG; if (s.getLightEmission() > 3) return LIGHT;
        if (b instanceof StairBlock) return "bottom".equals(G.prop(s, "half")) && "false".equals(G.prop(s, "waterlogged")) ? STAIR : FULL; if (b instanceof SlabBlock && "bottom".equals(G.prop(s, "type"))) return "false".equals(G.prop(s, "waterlogged")) ? SLAB : OTHER;
        try { return Block.isFaceFull(s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), Direction.UP) ? FULL : OTHER; } catch (RuntimeException e) { return OTHER; }
    }
    static int k(int x, int y, int z) { return G.in(x, y, z) ? KIND[g.v[G.idx(x, y, z)]] : AIR; }

    public static void build(G gg, Terrain t) {
        g = gg; WinterGuide.scan(g); SceneSea.winter(g); biomes(); trees(); int[] wy = new int[L]; float[] s = mantle(); for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) column(x, z, s, wy); freeze(wy); sweep(); WinterFest.build(g); WinterGames.build(g); WinterHall.build(g); WinterTown.build(g); WinterSea.build(g); WinterGuide.build(g); tidy(); white();
    }
    /** 被雪盖住的苔藓：多数换成雪块，其余换成带雪的草方块，台阶侧面一并变白；上面开着花的保留土层。土层侧面露出的苔藓换成积雪与岩石。 */
    static void white() {
        for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) for (int y = g.top(x, z); y > G.SEA; y--) { if (!g.get(x, y, z).is(Blocks.MOSS_BLOCK) || Grotto.inside(x, y, z)) continue; int k = k(x, y + 1, z); boolean snow = g.get(x, y + 1, z).is(Blocks.SNOW); if (snow || k == PLANT) g.set(x, y, z, snow && G.rnd(x, y, z, 512) < .8 ? "snow_block" : "grass_block[snowy=true]"); else if (bare(x, y, z)) g.set(x, y, z, G.rnd(x, y, z, 513) < .6 ? "snow_block" : rock(x, y, z)); }
    }
    /** 压在土层里、侧面朝外的苔藓：山坡的陡坎与滑道切开的断面。 */
    static boolean bare(int x, int y, int z) { if (g.air(x, y + 1, z) || warm(x, y, z)) return false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (G.in(x + d[0], z + d[1]) && g.air(x + d[0], y, z + d[1])) return true; return false; }
    /** 这一列土层下面的岩石。 */
    static String rock(int x, int y, int z) { while (y > G.SEA && g.get(x, y, z).is(Blocks.MOSS_BLOCK)) y--; String n = G.name(g.get(x, y, z)); return n.matches("stone|andesite|tuff|cobblestone|mossy_cobblestone|gravel|calcite|diorite") ? n : "stone"; }
    /** 跑酷落脚点与起步营地只留一层薄雪，保持原有跳跃高度。 */
    static void sweep() {
        if (Parkour.ST.isEmpty()) Parkour.route(); for (Parkour.Step q : Parkour.ST) for (int x = q.x1() - 1; x <= q.x2() + 1; x++) for (int z = q.z1() - 1; z <= q.z2() + 1; z++) for (int y = q.y(); y <= q.y() + 1; y++) thin(x, y, z); for (int x = -92; x <= -74; x++) for (int z = -158; z <= -143; z++) if ((g.occ(x, z) & (G.KEEP | G.ROAD)) != 0) for (int y = 80; y <= 83; y++) thin(x, y, z);
    }
    static void thin(int x, int y, int z) { if (g.get(x, y, z).is(Blocks.SNOW)) g.set(x, y, z, "snow[layers=1]"); }
    static void biomes() { int plains = G.BIOMES.indexOf("snowy_plains"), shore = G.BIOMES.indexOf("snowy_beach"); for (int i = 0; i < L; i++) { String b = G.BIOMES.get(g.biome[i]); g.biome[i] = (byte) (b.contains("ocean") || b.equals("beach") ? shore : plains); } }

    // ---------- 换季 ----------
    /** 樱花与部分阔叶树成为雾凇，杜鹃绿篱换成常青针叶。 */
    static void trees() {
        Map<Integer, Integer> leaf = new HashMap<>(); for (int i = 0; i < G.STATES.length; i++) { BlockState b = G.STATES[i]; if (!(b.getBlock() instanceof LeavesBlock)) continue; String n = G.name(b), to = n.equals("cherry_leaves") ? "pale_oak_leaves" : n.contains("azalea") ? "spruce_leaves" : null; if (to != null) leaf.put(i, G.id(G.with(G.with(G.b(to), "distance", G.prop(b, "distance")), "waterlogged", G.prop(b, "waterlogged")))); }
        for (int i = 0; i < g.v.length; i++) { if (KIND[g.v[i]] != LEAF) continue; int c0 = i % L, y0 = i / L + G.Y0; if (warm(c0 % G.SX + G.X0, y0, c0 / G.SX + G.Z0)) continue; Integer to = leaf.get((int) g.v[i]); if (to != null) { g.v[i] = (char) (int) to; if (G.name(G.STATES[to]).startsWith("pale")) rime(i, c0 % G.SX + G.X0, y0, c0 / G.SX + G.Z0, .62); continue; } String n = G.name(G.STATES[g.v[i]]); if (n.equals("oak_leaves") || n.equals("birch_leaves")) { int c = i % L, x = c % G.SX + G.X0, z = c / G.SX + G.Z0; if (G.noise(x * .045, z * .045, 501) > .05) { g.v[i] = (char) G.id(G.b("pale_oak_leaves")); rime(i, x, y0, z, .34); } } }
    }

    /** 花店与玻璃花房室内保温，铁路隧道的洞窟四季如春，花木照常开放。 */
    static boolean warm(int x, int y, int z) { return x >= 47 && x <= 57 && z >= -7 && z <= 4 && y >= 80 && y <= 87 || Grotto.inside(x, y, z); }
    /** 雾凇：树冠外层一部分叶块换成雪块，内部保持叶片通透。 */
    static void rime(int i, int x, int y, int z, double p) { if (G.rnd(x, y, z, 511) < p && (g.air(x, y + 1, z) || g.air(x + 1, y, z) || g.air(x - 1, y, z) || g.air(x, y, z + 1) || g.air(x, y, z - 1))) g.v[i] = SNOW; }
    static final char SNOW = (char) G.id(Blocks.SNOW_BLOCK.defaultBlockState());

    // ---------- 积雪 ----------
    /** 雪面高度：地表高度平滑后加厚度起伏，使台阶状地形被雪抹平。 */
    static float[] mantle() {
        float[] s = new float[L]; for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) { int h = g.hi(x, z); double a = 0, w = 0; for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { int q = g.hi(x + dx, z + dz); if (Math.abs(q - h) > 2) continue; double k = 1 / (1.0 + dx * dx + dz * dz); a += q * k; w += k; } s[G.col(x, z)] = (float) (a / w + 1 + .20 + .13 * G.noise(x * .06, z * .06, 502) + .08 * G.noise(x * .22, z * .22, 503)); } return s;
    }
    static void snow(int x, int y, int z, int layers) { if (layers < 1 || !g.air(x, y, z) || WinterGuide.KEEP.contains(G.pack(x, y, z))) return; g.set(x, y, z, "snow[layers=" + Math.min(8, layers) + "]"); BlockState b = g.get(x, y - 1, z); if (G.has(b, "snowy")) g.set(x, y - 1, z, G.with(b, "snowy", "true")); }
    static boolean guide(BlockState b) { String n = G.name(b); return n.endsWith("_concrete") && !n.startsWith("white") && !n.startsWith("light_gray") || n.contains("glazed") || n.equals("gold_block") || n.equals("polished_sulfur") || n.endsWith("_wool") || n.contains("rail"); }

    static final String PAVED = "(polished_|smooth_|cut_|chiseled_|stripped_).*|.*(_planks|_bricks|bricks|sandstone|_tiles|packed_mud|bookshelf|_terracotta)";
    static boolean paved(int x, int y, int z) { int o = g.occ(x, z); BlockState b = g.get(x, y, z); String n = G.name(b); if (b.is(Blocks.GRASS_BLOCK) || b.is(Blocks.SNOW_BLOCK) || n.endsWith("sand") || n.startsWith("moss_")) return false; return (o & (G.ROAD | G.PLAZA | G.BRIDGE | G.RAIL)) != 0 || (o & (G.KEEP | G.PAD | G.BUILD)) != 0 && (n.matches(PAVED) || n.equals("andesite") || n.equals("gravel")); }
    /** 宽阔处：铺面沿横、纵都有 m 格以上，两条对角略短。小径、环道与栈桥不足七格宽，整条扫净。 */
    static boolean wide(int x, int z, int m) { for (int[] d : new int[][]{{1, 0, m}, {0, 1, m}, {1, 1, m - 2}, {1, -1, m - 2}}) { int len = 1; for (int s = -1; s <= 1; s += 2) for (int i = 1; i < d[2]; i++) { int a = x + s * i * d[0], b = z + s * i * d[1]; if (!paved(a, g.hi(a, b), b)) break; len++; } if (len < d[2]) return false; } return true; }
    /** 开阔处：铺面横纵都在十三格以上，两格内同高、头顶无遮挡、没有立柱。台阶、轴线步道和摊位过道保持干净。 */
    static boolean spread(int x, int z) { if (!wide(x, z, 13)) return false; int h = g.hi(x, z); for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { if (g.hi(x + a, z + b) != h) return false; for (int y = h + 1; y <= h + 5; y++) { int k = k(x + a, y, z + b); if (k != AIR && k != PLANT && k != LEAF && !g.get(x + a, y, z + b).is(Blocks.SNOW)) return false; } } return true; }
    /** 三格内有道路：广场与院落的薄雪避开这里，路口铺装保持连续。 */
    static boolean mouth(int x, int z) { for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) if ((g.occ(x + a, z + b) & G.ROAD) != 0) return true; return false; }
    /** 水上木栈道的桥面：三格内的下方是海水。中间扫净，薄雪只留在栏杆脚下。 */
    static boolean deck(int x, int y, int z) { if (y > G.SEA + 6 || !G.name(g.get(x, y, z)).matches(".*_planks|stripped_.*_wood")) return false; for (int a = -3; a <= 3; a += 3) for (int b = -3; b <= 3; b += 3) if (G.in(x + a, G.SEA, z + b) && g.get(x + a, G.SEA, z + b).is(Blocks.WATER)) return true; return false; }
    /** 逐列积雪：宽路与桥面中间扫净，薄雪只留在两侧路缘；小径整条扫净；广场与院落另有零星薄雪。 */
    static void column(int x, int z, float[] s, int[] wy) {
        if (x >= 22 && x <= 47 && z >= 79 && z <= 104) { for (int q = g.top(x, z); q > 71; q--) if (k(x, q, z) == PLANT) g.set(x, q, z, "air"); return; }
        int y = g.top(x, z), o = g.occ(x, z), gh = g.hi(x, z); boolean under = false, bed = false; double r = G.rnd(x, 7, z, 504), n = G.noise(x * .17, z * .17, 505);
        for (; y >= G.Y0; y--) { int k = k(x, y, z); if (k == AIR) continue; if (k == PLANT) { bed |= G.name(g.get(x, y, z)).matches(".*(tulip|poppy|rose|peony|dandelion|daisy|allium|cornflower|orchid|bluet|lilac|sunflower).*"); g.set(x, y, z, "air"); continue; } if (k == LEAF || g.v[G.idx(x, y, z)] == SNOW) { if (g.air(x, y + 1, z) && !under && r < .86) snow(x, y + 1, z, r < .3 ? 2 : 1); else if (g.air(x, y + 1, z) && under && r < .4) snow(x, y + 1, z, 1); under = true; continue; } if (k == LOG && (under || (o & G.BUILD) == 0)) { if (!under && g.air(x, y + 1, z)) snow(x, y + 1, z, 1); under = true; continue; } break; }
        if (y < G.Y0) return; int k = k(x, y, z), k1 = y + 1; BlockState b = g.get(x, y, z); if (k == WATER) { wy[G.col(x, z)] = y; return; } if (k == LIGHT || k == OTHER || guide(b)) return; boolean roof = (o & G.BUILD) != 0 && y > gh + 2 || y > gh + 4;
        if (k == STAIR || k == SLAB) { if (!roof) { if (k == SLAB && (o & (G.ROAD | G.BRIDGE)) == 0 && n > .12) g.set(x, y, z, "white_wool_slab"); return; } if (n + .25 * G.noise(x * .5, z * .5, 506) > -.22) { BlockState w = G.b(k == STAIR ? "white_wool_stairs" : "white_wool_slab"); for (String p : new String[]{"facing", "half", "shape", "type"}) if (G.has(b, p)) w = G.with(w, p, G.prop(b, p)); g.set(x, y, z, w); } return; }
        if (roof && deck(x, y, z)) { if (n > -.05 && r < .85 && !(deck(x - 1, y, z) && deck(x + 1, y, z) && deck(x, y, z - 1) && deck(x, y, z + 1))) snow(x, k1, z, 1); return; }
        if (roof) { if (n > -.35) { if (n > -.12 && !g.air(x, y - 1, z) && Math.abs(g.top(x + 1, z) - y) <= 2 && Math.abs(g.top(x, z + 1) - y) <= 2 && !G.name(b).contains("glass")) g.set(x, y, z, "snow_block"); snow(x, k1, z, n > .15 ? 2 : 1); } return; } String m = G.name(b);
        if (paved(x, y, z)) { boolean edge = false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) edge |= !paved(x + d[0], g.hi(x + d[0], z + d[1]), z + d[1]); if (edge ? r < .6 && wide(x, z, 7) : (o & (G.ROAD | G.BRIDGE)) == 0 && n > .24 && r < .8 && !mouth(x, z) && spread(x, z)) snow(x, k1, z, 1); return; }
        if (m.equals("farmland")) { g.set(x, y, z, "dirt"); snow(x, k1, z, 1 + (int) (r * 2)); return; } if (m.contains("sand") && !m.contains("sandstone") && y <= G.SEA + 1) { if (n > -.1) snow(x, k1, z, 1); return; }
        if (bed && r < .22) { g.set(x, k1, z, r < .11 ? "poppy" : "red_tulip"); return; } int l = y == gh ? (int) Math.round((s[G.col(x, z)] - (y + 1)) * 8) : 1 + (int) (r * 2); if (under) l -= 1; if (under && r > .72) return; snow(x, k1, z, Math.max(under ? 0 : 1, Math.min(7, l)));
    }
    /** 铺面上的薄雪只留成片的：广场上四邻有雪不足两格的边角扫去，四邻都有雪的空格补上；不接路外积雪、又不足十二格的小块整片扫去。 */
    static void tidy() {
        List<int[]> l = new ArrayList<>(); do { l.clear(); for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { if ((g.occ(x, z) & G.PLAZA) == 0) continue; int y = g.hi(x, z) + 1, m = 0; if (!g.get(x, y, z).is(Blocks.SNOW) || !paved(x, y - 1, z)) continue; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g.get(x + d[0], y, z + d[1]).is(Blocks.SNOW)) m++; if (m < 2) l.add(new int[]{x, y, z}); }
            for (int[] q : l) g.set(q[0], q[1], q[2], "air"); } while (!l.isEmpty());
        for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { if ((g.occ(x, z) & G.PLAZA) == 0) continue; int y = g.hi(x, z) + 1; if (g.air(x, y, z) && paved(x, y - 1, z) && g.get(x + 1, y, z).is(Blocks.SNOW) && g.get(x - 1, y, z).is(Blocks.SNOW) && g.get(x, y, z + 1).is(Blocks.SNOW) && g.get(x, y, z - 1).is(Blocks.SNOW)) snow(x, y, z, 1); }
        boolean[] seen = new boolean[L]; for (int i = 0; i < L; i++) { int x0 = i % G.SX + G.X0, z0 = i / G.SX + G.Z0, y = g.hi(x0, z0) + 1; if (seen[i] || !dusted(x0, y, z0)) continue; seen[i] = true; List<int[]> p = new ArrayList<>(List.of(new int[]{x0, z0})); boolean joined = false;
            for (int j = 0; j < p.size(); j++) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int x = p.get(j)[0] + d[0], z = p.get(j)[1] + d[1]; if (!G.in(x, y, z) || g.hi(x, z) + 1 != y || !g.get(x, y, z).is(Blocks.SNOW)) continue; if (!dusted(x, y, z)) joined = true; else if (!seen[G.col(x, z)]) { seen[G.col(x, z)] = true; p.add(new int[]{x, z}); } }
            if (!joined && p.size() < 12) for (int[] q : p) g.set(q[0], y, q[1], "air"); }
    }
    /** 铺面上的薄雪。 */
    static boolean dusted(int x, int y, int z) { return G.in(x, y, z) && g.get(x, y, z).is(Blocks.SNOW) && paved(x, y - 1, z); }

    // ---------- 冰 ----------
    /** 各水面按离岸距离结冰：静水全冻，河道留出中央水流，海面为岸冰与浮冰。流动水及其邻格保持原状。 */
    static void freeze(int[] wy) {
        int[] d = new int[L]; Arrays.fill(d, -1); ArrayDeque<Integer> q = new ArrayDeque<>(); int[] nb = {1, -1, G.SX, -G.SX}; for (int i = 0; i < L; i++) { if (wy[i] == 0) continue; int x = i % G.SX, z = i / G.SX; for (int e = 0; e < 4; e++) { int nx = x + (e == 0 ? 1 : e == 1 ? -1 : 0), nz = z + (e == 2 ? 1 : e == 3 ? -1 : 0); if (nx < 0 || nz < 0 || nx >= G.SX || nz >= G.SZ) continue; if (wy[nz * G.SX + nx] != wy[i]) { d[i] = 0; q.add(i); break; } } }
        while (!q.isEmpty()) { int i = q.poll(), x = i % G.SX, z = i / G.SX; for (int e = 0; e < 4; e++) { int nx = x + (e == 0 ? 1 : e == 1 ? -1 : 0), nz = z + (e == 2 ? 1 : e == 3 ? -1 : 0); if (nx < 0 || nz < 0 || nx >= G.SX || nz >= G.SZ) continue; int j = nz * G.SX + nx; if (wy[j] == wy[i] && d[j] < 0) { d[j] = d[i] + 1; q.add(j); } } }
        Spline rv = Plan.river(), ck = Plan.creek(); for (int i = 0; i < L; i++) { if (wy[i] == 0) continue; int x = i % G.SX + G.X0, z = i / G.SX + G.Z0, y = wy[i]; if (!still(x, y, z) || open(x, z)) continue; boolean ice; double n = G.noise(x * .11, z * .11, 508); if (y == G.SEA) { int e = d[i] < 0 ? 999 : d[i]; ice = e < 2.5 + 2.5 * n || floe(x, z, e); } else { int a = rv.nearest(x, z), b = ck.nearest(x, z); boolean run = Math.hypot(rv.x[a] - x, rv.z[a] - z) < 15 || Math.hypot(ck.x[b] - x, ck.z[b] - z) < 9; ice = !run || d[i] < 1.4 + 1.6 * n; } if (!ice) continue; g.set(x, y, z, y == G.SEA && G.noise(x * .19, z * .19, 510) > .12 ? "snow_block" : n > .2 ? "packed_ice" : "ice"); }
    }
    /** 保留开阔水面的地方：温泉泳池、水上滑梯落水区、跳水湾。 */
    static boolean open(int x, int z) { return x >= -169 && x <= -134 && z >= 138 && z <= 155 || Math.hypot((x - 81.5) / 9, (z - 155) / 10) < 1 || Math.hypot((x - 207) / 11, (z - 206) / 12) < 1; }
    static boolean still(int x, int y, int z) { for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 1; dy++) { BlockState b = g.get(x + dx, y + dy, z + dz); if (b.is(Blocks.WATER) ? !b.getFluidState().isSource() : b.is(Blocks.BUBBLE_COLUMN)) return false; } return g.get(x, y, z).is(Blocks.WATER); }
    /** 浮冰：沃罗诺伊碎块，离岸越远越稀。 */
    static boolean floe(int x, int z, int e) {
        double c = 8.5; int cx = (int) Math.floor(x / c), cz = (int) Math.floor(z / c); double b1 = 1e9, b2 = 1e9; int hx = 0, hz = 0; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { double px = (cx + i + G.rnd(cx + i, 1, cz + j, 509)) * c, pz = (cz + j + G.rnd(cx + i, 2, cz + j, 509)) * c, q = Math.hypot(px - x, pz - z); if (q < b1) { b2 = b1; b1 = q; hx = cx + i; hz = cz + j; } else if (q < b2) b2 = q; } return b2 - b1 > 1.3 && G.rnd(hx, 3, hz, 509) < .82 - e / 34.0;
    }
}
