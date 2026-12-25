package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 道路、挡土墙、栏杆、铁路、桥梁、跌水。 */
public final class Infra {
    final G g; final Terrain t; static final int N = G.SX * G.SZ;
    public final byte[] road = new byte[N]; final float[] rd = new float[N]; final int[] rk = new int[N];
    Infra(G g, Terrain t) { this.g = g; this.t = t; Arrays.fill(road, (byte) -1);
        for (int i = 0; i < Plan.ROADS.length; i++) { double hw = Plan.ROADS[i].w / 2; for (int c = 0; c < N; c++) { float d = t.roadF[i].dist[c]; if (d > hw) continue; float q = (float) (d / hw); if (road[c] < 0 || q < rd[c]) { road[c] = (byte) i; rd[c] = q; rk[c] = t.roadF[i].i[c]; } } } }

    /** 铺装风格：full, slab, edgeFull, edgeSlab。 */
    record Pave(String full, String slab, String edge, String edgeSlab) {}
    static final Pave TOWN = new Pave("~polished_andesite*4|andesite*3|stone_bricks*3|cracked_stone_bricks*.4", "~polished_andesite_slab*4|andesite_slab*3|stone_brick_slab*3", "cut_sandstone", "cut_sandstone_slab");
    static final Map<String, Pave> PAVE = new HashMap<>();
    static { PAVE.put("market", TOWN); PAVE.put("upper", TOWN);
        PAVE.put("promenade", new Pave("~smooth_sandstone*5|cut_sandstone*2|sandstone*.6", "smooth_sandstone_slab*5|cut_sandstone_slab*2", "polished_andesite", "polished_andesite_slab"));
        PAVE.put("west", new Pave("~stone_bricks*3|polished_andesite*2|andesite*3|mossy_stone_bricks*1.4|mossy_cobblestone", "~stone_brick_slab*3|andesite_slab*3|mossy_stone_brick_slab*1.5", "cobblestone|mossy_cobblestone", "cobblestone_slab|mossy_cobblestone_slab")); PAVE.put("westS", PAVE.get("west"));
        PAVE.put("river", new Pave("~stone_bricks*3|andesite*2|mossy_stone_bricks*2|tuff_bricks", "~stone_brick_slab*3|andesite_slab*2|mossy_stone_brick_slab*2", "tuff_bricks", "tuff_brick_slab"));
        PAVE.put("garden", new Pave("~polished_diorite*2|calcite|polished_andesite*2|andesite", "~polished_diorite_slab*2|polished_andesite_slab*2|andesite_slab", "stone_bricks", "stone_brick_slab")); PAVE.put("backE", PAVE.get("garden"));
        PAVE.put("hill", new Pave("~cobblestone*2|andesite*4|stone*1.5", "~cobblestone_slab*2|andesite_slab*4|stone_slab*1.5", "mossy_cobblestone|cobblestone*2", "mossy_cobblestone_slab|cobblestone_slab*2"));
        PAVE.put("alley", new Pave("~mossy_stone_bricks|stone_bricks*3|andesite*2|polished_andesite*2", "~stone_brick_slab*3|andesite_slab*2|polished_andesite_slab*2", "stone_bricks", "stone_brick_slab")); PAVE.put("eastlink", new Pave(TOWN.full, TOWN.slab, "stone_bricks", "stone_brick_slab")); PAVE.put("camp", new Pave("~cobblestone*3|andesite*3|mossy_cobblestone", "~cobblestone_slab*3|andesite_slab*3|mossy_cobblestone_slab", "mossy_cobblestone*2|cobblestone", "mossy_cobblestone_slab*2|cobblestone_slab")); }

    void column(int x, int z, float h, String full, String slab) {
        int y = (int) Math.floor(h + 1e-4); boolean half = h - y > .25; for (int k = y + 1; k <= y + 4; k++) if (!g.air(x, k, z)) g.set(x, k, z, G.AIR);
        g.set(x, y, z, Mix.of(full).at(x, y, z)); g.set(x, y - 1, z, G.b("stone")); if (half) g.set(x, y + 1, z, Mix.of(slab).at(x, y + 1, z));
    }
    void roads() {
        for (int c = 0; c < N; c++) if (t.walk[c] > 0 && road[c] < 0) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; column(x, z, g.h[c], "~stone_bricks*3|polished_andesite*2|smooth_stone*2|andesite", "~stone_brick_slab*3|polished_andesite_slab*2|smooth_stone_slab*2|andesite_slab"); }
        for (int c = 0; c < N; c++) { if (road[c] < 0 || (g.occ[c] & (G.WATER)) != 0) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; Plan.Road r = Plan.ROADS[road[c]]; if ((g.occ[c] & G.RAIL) != 0 && t.railF.dist[c] <= 3.6) { double df = r.sp.y[rk[c]] - Plan.rail().y[t.railF.i[c]]; if (df > 2) continue; } // 上跨铁路的路面由 overpass 铺设
            Pave p = PAVE.get(r.id); boolean edge = rd[c] * r.w / 2 > r.w / 2 - 1.0; String wave = edge || !r.id.equals("promenade") ? null : wave(r.sp, rk[c], x + .5, z + .5); column(x, z, g.h[c], wave != null ? wave : edge ? p.edge : p.full, edge ? p.edgeSlab : p.slab); }
    }
    /** 滨海大道的海浪铺地：靠海一侧浅青，中间一道白沫，靠陆一侧沙色；浪线在两端退回海边。不在纹样上时返回 null。 */
    static String wave(Spline s, int k, double x, double z) {
        if (x < -79 || x > 147) return null; double e = Math.max(0, 1 - Math.min(x + 79, 147 - x) / 12), q = (z - s.z[k]) * s.dx[k] - (x - s.x[k]) * s.dz[k] - 1.6 * Math.sin(s.s[k] * Math.PI / 7) - 5.5 * e * e;
        return Math.abs(q) < .62 ? "smooth_quartz" : q > 0 ? "prismarine_bricks" : null;
    }

    // ---------- 挡土墙与栏杆 ----------
    static final Mix WALL = Mix.of("~stone_bricks*6|andesite*2|polished_andesite*1.5|tuff_bricks*1.5|mossy_stone_bricks*.8");
    /** 需要砌筑挡墙的位置：城区、硬质场地与建筑基座。 */
    boolean masonry(int c) { return t.wild[c] < .5 && t.region[c] != 2 || (g.occ[c] & G.PAD) != 0 && (g.occ[c] & G.SOFT) == 0; }
    void walls() {
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { int c = G.col(x, z); if (t.coast[c] < -1 || (g.occ[c] & (G.WATER | G.TUNNEL)) != 0) continue; int hy = g.hi(x, z), low = hy; boolean city = masonry(c); for (int[] d : D) low = Math.min(low, g.hi(x + d[0], z + d[1]));
            int drop = hy - low; boolean paved = (g.occ[c] & (G.ROAD | G.RAIL)) != 0; if (drop < 2) continue; boolean post = Math.floorMod(x * 3 + z * 5, 7) == 0; int foot = (int) Math.ceil(g.h[c] - .01) + 1; paved &= road[c] < 0 || (g.occ[c] & G.RAIL) != 0;
            if (road[c] >= 0 && (g.occ[c] & G.RAIL) == 0) { if (city) for (int y = low; y < hy; y++) g.set(x, y, z, WALL.at(x, y, z)); continue; }
            if (!city) { if (paved && drop >= 3 && (g.occ[c] & G.RAIL) == 0 && !lowRoad(x, z)) fence(x, foot, z, post); continue; }
            for (int y = low; y < hy; y++) g.set(x, y, z, post && drop > 2 ? CREAM.at(x, y, z) : WALL.at(x, y, z)); if ((g.occ[c] & G.BUILD) != 0) continue;
            if (!paved) { g.set(x, hy, z, CREAM.at(x, hy, z)); if (drop >= 3) balustrade(x, hy + 1, z, post); } else if (drop >= 3 && (g.occ[c] & G.RAIL) == 0 && !lowRoad(x, z)) balustrade(x, foot, z, post);
        }
    }
    static final Mix CREAM = Mix.of("cut_sandstone*3|smooth_sandstone*2");
    boolean lowRoad(int x, int z) { int hy = g.hi(x, z); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (hy - g.hi(x + d[0], z + d[1]) >= 3 && (g.occ(x + d[0], z + d[1]) & (G.ROAD | G.BRIDGE)) != 0) return true; return false; }
    /** 路缘外护栏的厚度：随走向取值，使相邻栏杆始终正交相接。 */
    static double lip(Spline sp, int k) { return Math.abs(sp.dx[k]) + Math.abs(sp.dz[k]) + .02; }
    /** 临空路段的护栏：立在路缘外一格，下部补砌挡墙，路面保持全宽；一段之内最深处落差满三格才立。 */
    void rails() {
        float[] top = new float[N]; int bad = G.ROAD | G.BUILD | G.RAIL | G.WATER | G.BRIDGE | G.TUNNEL | G.PLAZA, m = 2 * G.SX + 2;
        for (int i = 0; i < Plan.ROADS.length; i++) { double hw = Plan.ROADS[i].w / 2; Spline sp = Plan.ROADS[i].sp; Spline.Field f = t.roadF[i]; for (int c = m; c < N - m; c++) { if (f.i[c] < 0 || f.dist[c] <= hw || f.dist[c] > hw + lip(sp, f.i[c]) || road[c] >= 0 || t.walk[c] > 0 || (g.occ[c] & bad) != 0) continue; float y = -1; double near = 9; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { int e = c + a + b * G.SX; if (road[e] == i && (g.occ[e] & (G.ROAD | G.BRIDGE)) == G.ROAD && Math.hypot(a, b) < near) { near = Math.hypot(a, b); y = g.h[e]; } } if (y - g.h[c] >= 2) top[c] = -y * (rustic(i) ? 1 : -1); } }
        BitSet done = new BitSet(N); for (int c = 0; c < N; c++) { if (top[c] == 0 || done.get(c)) continue; List<Integer> run = new ArrayList<>(List.of(c)); done.set(c); float deep = 0; for (int q = 0; q < run.size(); q++) { int e = run.get(q); deep = Math.max(deep, Math.abs(top[e]) - g.h[e]); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int n = e + a + b * G.SX; if (top[n] != 0 && !done.get(n)) { done.set(n); run.add(n); } } } if (run.size() < 4 || deep < 3) for (int e : run) top[e] = 0; }
        for (int c = 0; c < N; c++) { if (top[c] == 0) continue; float v = Math.abs(top[c]); int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, lo = g.hi(x, z), hy = (int) Math.ceil(v - .01); BlockState[] was = new BlockState[hy - lo + 2]; for (int y = 0; y < was.length; y++) was[y] = g.get(x, lo + y, z); BASE.put(c, new Object[]{lo, was, g.h[c]}); for (int y = lo; y <= hy; y++) g.set(x, y, z, (top[c] < 0 ? RUBBLE : WALL).at(x, y, z)); g.h[c] = hy; boolean post = Math.floorMod(x * 3 + z * 5, 7) == 0; if (top[c] < 0) fence(x, hy + 1, z, post); else { g.set(x, hy, z, CREAM.at(x, hy, z)); balustrade(x, hy + 1, z, post); } }
    }
    /** 护栏底座砌筑前的原貌，撤栏时一并还原。 */
    static final Map<Integer, Object[]> BASE = new HashMap<>();
    static final Mix RUBBLE = Mix.of("~cobblestone*3|mossy_cobblestone*2|andesite*2|stone");
    /** 山林道路用木栏，其余用砂岩栏杆。 */
    static boolean rustic(int i) { String s = Plan.ROADS[i].id; return s.equals("hill") || s.equals("camp"); }
    /** 河口桥上的镂空铜绿栏杆。 */
    static final String BARS = "waxed_oxidized_copper_bars";
    /** 已立的栏杆，供收尾时清理。 */
    static final List<int[]> RAILS = new ArrayList<>();
    /** 场景完成后清理栏杆：撤去悬空的与不足四格的零散段。 */
    public static void tidy(G g) {
        Map<Long, int[]> m = new HashMap<>(); for (int[] r : RAILS) { boolean up = post(g, r), ok = up && g.get(r[0], r[1] - 1, r[2]).isSolidRender(); if (ok) m.put(G.pack(r[0], 0, r[2]), r); else if (up) lift(g, r); } int n = 0;
        while (!m.isEmpty()) { List<int[]> c = new ArrayList<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(m.remove(m.keySet().iterator().next())); while (!q.isEmpty()) { int[] r = q.poll(); c.add(r); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int[] s = m.get(G.pack(r[0] + a, 0, r[2] + b)); if (s != null && Math.abs(s[1] - r[1]) <= 1) { m.remove(G.pack(r[0] + a, 0, r[2] + b)); q.add(s); } } } if (c.size() < 4) for (int[] r : c) { lift(g, r); n++; } else cap(g, c); } if (n > 0) System.err.println("  撤去零散栏杆 " + n + " 格");
    }
    /** 每段砂岩栏杆的两端以望柱收口，长段再加灯；端柱旁三格以内不另立柱。 */
    static void cap(G g, List<int[]> c) {
        Map<Long, int[]> at = new HashMap<>(); for (int[] r : c) at.put(G.pack(r[0], 0, r[2]), r); List<int[]> end = new ArrayList<>();
        for (int[] r : c) { if (G.name(g.get(r[0], r[1], r[2])).equals("spruce_fence")) continue; List<int[]> near = beside(at, r); int side = 0; boolean mid = false; for (int[] p : near) { if (p[0] == r[0] || p[2] == r[2]) side++; for (int[] q : near) mid |= Math.abs(p[0] - q[0]) > 1 || Math.abs(p[2] - q[2]) > 1; } if (side < 2 && !mid) end.add(r); }
        for (int[] r : end) { Set<int[]> seen = new LinkedHashSet<>(List.of(r)); for (int k = 0; k < 3; k++) for (int[] s : List.copyOf(seen)) seen.addAll(beside(at, s)); for (int[] s : seen) if (!end.contains(s) && G.name(g.get(s[0], s[1], s[2])).equals("cut_sandstone")) { g.set(s[0], s[1], s[2], like(g, beside(at, s))); g.set(s[0], s[1] + 1, s[2], G.AIR); }
            g.set(r[0], r[1], r[2], "cut_sandstone"); if (g.air(r[0], r[1] + 1, r[2]) || G.name(g.get(r[0], r[1] + 1, r[2])).matches("lantern|smooth_sandstone_slab")) g.set(r[0], r[1] + 1, r[2], Board.cells().stream().anyMatch(b -> b[0] == r[0] && b[1] == r[1] + 1 && b[2] == r[2]) ? "air" : c.size() < 10 || Board.faces(r[0], r[1] + 1, r[2]) ? "smooth_sandstone_slab" : "lantern"); }
    }
    static List<int[]> beside(Map<Long, int[]> at, int[] r) { List<int[]> l = new ArrayList<>(); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int[] s = at.get(G.pack(r[0] + a, 0, r[2] + b)); if (s != null && s != r && Math.abs(s[1] - r[1]) <= 1) l.add(s); } return l; }
    /** 车行与步行路面上方三格保持通畅：修去低垂的枝叶。 */
    public static void canopy(G g, Terrain t) {
        int n = 0; for (int i = 0; i < Plan.ROADS.length; i++) for (int c = 0; c < N; c++) { if (t.roadF[i].dist[c] > Plan.ROADS[i].w / 2 || (g.occ[c] & (G.ROAD | G.BRIDGE)) == 0) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = (int) Math.ceil(g.h[c] - .01); for (int q = y + 1; q <= y + 3; q++) if (G.name(g.get(x, q, z)).matches(".*_(leaves|wood)")) { g.set(x, q, z, G.AIR); n++; } } System.err.println("  修去路面上方枝叶 " + n + " 格");
    }
    /** 斜向错开的砂岩栏杆在转角补一格，使栏杆连成一线；优先补在路外侧。 */
    public static void joint(G g) {
        int n = 0, bad = G.BUILD | G.RAIL | G.WATER | G.PLAZA; for (int[] r : List.copyOf(RAILS)) for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e++) {
            int x = r[0] + s, z = r[2] + 1, lo = Math.min(r[1], r[1] + e); if (!wall(g, r[0], r[1], r[2]) || !wall(g, x, r[1] + e, z)) continue; int[][] two = {{x, r[2]}, {r[0], z}}; int[] at = null; double best = 1e9; boolean ok = true;
            for (int[] k : two) { for (int q = lo; q <= lo + 1; q++) ok &= g.get(k[0], q, k[1]).getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).isEmpty() || !G.name(g.get(k[0], q, k[1])).matches("sandstone_wall|cut_sandstone|.*bricks|smooth_sandstone|" + BARS); int o = g.occ(k[0], k[1]), d = lo; while (d > lo - 9 && !g.get(k[0], d - 1, k[1]).isSolidRender()) d--; double v = lo - d + ((o & (G.ROAD | G.BRIDGE)) != 0 ? 6 : 0); if ((o & bad) == 0 && d > lo - 9 && v < best) { best = v; at = new int[]{k[0], d, k[1]}; } }
            if (!ok || at == null) continue; if (g.get(at[0], lo, at[2]).isSolidRender()) at[1] = ++lo; for (int y = at[1]; y < lo; y++) g.set(at[0], y, at[2], (y == lo - 1 ? CREAM : WALL).at(at[0], y, at[2])); g.set(at[0], lo, at[2], like(g, List.of(r))); if (!g.get(at[0], lo + 1, at[2]).isSolidRender() && !G.name(g.get(at[0], lo + 1, at[2])).contains("wall")) g.set(at[0], lo + 1, at[2], G.AIR); g.h[G.col(at[0], at[2])] = lo - 1; RAILS.add(new int[]{at[0], lo, at[2]}); n++; }
        System.err.println("  栏杆转角补接 " + n + " 格");
    }
    /** 路缘与台地边角临空处的护栏：x、栏杆高度、z、是否以望柱收口。 */
    static final int[][] ENDS = {{-174, 80, 117, 1}, {-173, 80, 117, 0}, {-172, 79, 117, 0}, {-59, 83, -49, 0}, {-21, 80, 43, 1}, {-20, 80, 43, 0}, {-19, 80, 43, 0}, {18, 80, 43, 0}, {19, 80, 43, 0}, {20, 80, 43, 1}};
    /** 山坡街屋前与人行道之间的一角，铺到与两侧齐平。 */
    static final int[][] FRONT = {{112, -23}, {113, -23}, {114, -23}, {115, -23}, {112, -22}, {113, -22}, {114, -22}, {114, -21}};
    public static void ends(G g) {
        for (int[] e : ENDS) end(g, e[0], e[1], e[2], e[3] == 1); for (int z = 120; z <= 132; z++) end(g, -178, g.hi(-178, z) + 1, z, z == 132);
        for (int[] c : FRONT) { g.h[G.col(c[0], c[1])] = 84; g.set(c[0], 83, c[1], "stone"); g.set(c[0], 84, c[1], "~stone_bricks*3|andesite|polished_andesite"); g.set(c[0], 85, c[1], "air"); }
    }
    static void end(G g, int x, int y, int z, boolean post) { for (int q = y - 1; q > y - 4 && !g.get(x, q, z).isSolidRender(); q--) g.set(x, q, z, "cut_sandstone"); g.set(x, y, z, post ? "cut_sandstone" : "sandstone_wall"); g.set(x, y + 1, z, post ? "smooth_sandstone_slab" : "air"); }
    static boolean wall(G g, int x, int y, int z) { return G.name(g.get(x, y, z)).matches("sandstone_wall|" + BARS); }
    /** 与相邻栏杆同一种材料。 */
    static String like(G g, Collection<int[]> near) { return near.stream().anyMatch(s -> G.name(g.get(s[0], s[1], s[2])).equals(BARS)) ? BARS : "sandstone_wall"; }
    /** 填平路面与路缘的小坑：四周都高出半格至一格、不超过八格的低处，按坑沿补到齐平。 */
    public static void level(G g, Terrain t) {
        double[] top = new double[N]; Arrays.fill(top, 1e9); boolean[] in = new boolean[N]; for (int i = 0; i < Plan.ROADS.length; i++) for (int c = 0; c < N; c++) in[c] |= t.roadF[i].dist[c] <= Plan.ROADS[i].w / 2 + 2; for (int c = 0; c < N; c++) if (in[c]) top[c] = stand(g, c);
        boolean[] done = new boolean[N]; int[] near = {1, -1, G.SX, -G.SX}; int n = 0; for (int c = G.SX; c < N - G.SX; c++) {
            if (!in[c] || done[c] || top[c] > 1e8 || top[c] < 0) continue; List<Integer> q = new ArrayList<>(List.of(c)); double rim = 1e9; int from = -1; boolean ok = true, road = false; for (int i = 0; i < q.size() && ok; i++) { ok = (g.occ[q.get(i)] & (G.BUILD | G.PLAZA | G.RAIL | G.WATER)) == 0; for (int e : near) { int k = q.get(i) + e; if (q.contains(k)) continue; if (!in[k] || top[k] < top[c] - .3 || top[k] <= top[c] + .3 && q.size() == 8) { ok = false; break; } if (top[k] <= top[c] + .3) { q.add(k); continue; } boolean r = (g.occ[k] & (G.ROAD | G.BRIDGE)) != 0; road |= r && top[k] < 1e8; if (top[k] < rim - .1 || r && top[k] < rim + .1) { rim = Math.min(rim, top[k]); from = k; } } }
            if (!ok || !road || rim > top[c] + 1.1) continue; int kx = from % G.SX + G.X0, kz = from / G.SX + G.Z0, hi = (int) Math.floor(rim - .01); for (int k : q) { int x = k % G.SX + G.X0, z = k / G.SX + G.Z0, lo = (int) Math.floor(top[k] - .01); if (g.get(x, lo, z).isSolidRender()) { if (G.name(g.get(x, lo, z)).equals("grass_block")) g.set(x, lo, z, "dirt"); lo++; } for (int y = lo; y <= hi; y++) g.set(x, y, z, g.get(kx, y, kz)); for (int y = hi + 1; y <= hi + 2; y++) if (g.get(x, y, z).getBlock() instanceof net.minecraft.world.level.block.VegetationBlock || G.name(g.get(x, y, z)).matches("leaf_litter|wildflowers|pink_petals")) g.set(x, y, z, G.AIR); g.h[k] = g.h[from]; g.occ[k] |= g.occ[from] & G.ROAD; done[k] = true; n++; } }
        System.err.println("  填平路面小坑 " + n + " 格");
    }
    /** 该列在设计地面附近的站立高度；有墙挡住时为极大值，水面为负。 */
    static double stand(G g, int c) {
        int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y0 = (int) Math.ceil(g.h[c] - .01) + 1; for (int y = y0; y >= y0 - 6; y--) { BlockState b = g.get(x, y, z); if (!b.getFluidState().isEmpty()) return -1; var s = b.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO); if (!s.isEmpty()) return y == y0 && !G.name(b).matches(".*_(stairs|slab)") ? 1e9 : y + s.max(net.minecraft.core.Direction.Axis.Y); } return -1;
    }
    /** 该处是否仍是栏杆或带顶饰的望柱。 */
    static boolean post(G g, int[] r) { String n = G.name(g.get(r[0], r[1], r[2])); return n.equals("spruce_fence") || n.equals("sandstone_wall") || n.equals(BARS) || n.equals("cut_sandstone") && G.name(g.get(r[0], r[1] + 1, r[2])).matches("lantern|smooth_sandstone_slab"); }
    static void lift(G g, int[] r) { for (int k = 0; k < 2; k++) { String n = G.name(g.get(r[0], r[1] + k, r[2])); if (n.matches("spruce_fence|sandstone_wall|cut_sandstone|smooth_sandstone_slab|lantern|" + BARS)) g.set(r[0], r[1] + k, r[2], G.AIR); }
        int c = G.col(r[0], r[2]); Object[] b = BASE.remove(c); if (b == null || (g.occ[c] & (G.ROAD | G.BUILD | G.PLAZA)) != 0 || g.h[c] != r[1] - 1) return; int lo = (int) b[0]; BlockState[] was = (BlockState[]) b[1]; for (int y = 0; y < was.length; y++) if (y < was.length - 1 || g.air(r[0], lo + y, r[2])) g.set(r[0], lo + y, r[2], was[y]); g.h[c] = (float) b[2]; }
    void balustrade(int x, int y, int z, boolean post) { RAILS.add(new int[]{x, y, z}); if (!g.air(x, y, z)) return; g.set(x, y, z, post ? "cut_sandstone" : "sandstone_wall"); if (post) g.set(x, y + 1, z, G.rnd(x, 0, z, 71) < .4 ? "lantern" : "smooth_sandstone_slab"); }
    void fence(int x, int y, int z, boolean post) { RAILS.add(new int[]{x, y, z}); if (!g.air(x, y, z)) return; g.set(x, y, z, "spruce_fence"); if (post && G.rnd(x, 0, z, 72) < .5) g.set(x, y + 1, z, "lantern"); }

    // ---------- 铁路 ----------
    static double deck(double y) { return Math.round(y * 2) / 2.0; }
    void railway() {
        Spline r = Plan.rail(); double[] pier = piers(r);
        // 桥拱与隧道先行
        for (int c = 0; c < N; c++) { int k = t.railF.i[c]; if (k < 0) continue; double d = t.railF.dist[c]; if (d > 5.2) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; int kd = t.railKind[k]; int y = (int) Math.floor(deck(r.y[k]) + 1e-4); boolean half = deck(r.y[k]) - y > .25;
            if (kd == 2) { tunnel(x, z, d, y, k); if (d > 3.6) continue; }
            if (d > 3.6) continue; double side = r.side(k, x + .5, z + .5); double o = side < 0 ? -d : d; if (kd == 1) arch(x, z, d, y, k, pier, r);
            for (int q = y + 1; q <= y + 6; q++) if (!g.air(x, q, z)) g.set(x, q, z, G.AIR);
            boolean crossing = road[c] >= 0 && Math.abs(Plan.ROADS[road[c]].sp.y[rk[c]] - r.y[k]) < 2 || Math.abs(x) <= 16 && z > 45 && z < 70 || Plan.crossing(x + .5, z + .5);
            String top, sl; double ad = d; int s = k / 2; boolean tie = s % 2 == 0;
            if (ad < .55) { top = tie ? "spruce_planks" : "~gravel*2|andesite"; sl = tie ? "spruce_slab" : "andesite_slab"; } else if (ad < 1.55) { top = "polished_deepslate"; sl = "polished_deepslate_slab"; } else if (ad < 2.5) { top = tie ? "spruce_planks" : "~gravel*2|andesite"; sl = tie ? "spruce_slab" : "andesite_slab"; } else { top = "stone_bricks"; sl = "stone_brick_slab"; }
            if (crossing && !(ad >= .55 && ad < 1.55)) { top = "polished_andesite"; sl = "polished_andesite_slab"; }
            g.set(x, y, z, Mix.of(top).at(x, y, z)); g.set(x, y - 1, z, "stone_bricks"); if (half) g.set(x, y + 1, z, Mix.of(sl).at(x, y + 1, z));
            if (kd == 1 && d > 2.75) { int py = y + (half ? 2 : 1); if (half) g.set(x, y + 1, z, "stone_bricks"); g.set(x, py, z, "stone_brick_wall"); if (Math.abs(pier[k]) < .6 && d > 3.1) g.set(x, py + 1, z, "lantern"); }
            if (kd != 2) g.h[c] = (float) deck(r.y[k]);
        }
        portals(r);
    }
    /** 每个采样点到最近桥墩中心的距离（格）；spanAt 为所在桥孔的半跨。非高架为大值。桥墩避开下方道路。 */
    double[] spanAt;
    double[] piers(Spline r) {
        int n = r.n; double[] p = new double[n]; spanAt = new double[n]; Arrays.fill(p, 999); boolean[] under = new boolean[n]; for (int c = 0; c < N; c++) { int k = t.railF.i[c]; if (k >= 0 && t.railF.dist[c] < 3.6 && (road[c] >= 0 || t.walk[c] > 0)) under[k] = true; }
        int i0 = 0; while (i0 < n && t.railKind[i0] == 1) i0++;
        for (int a = i0; a < i0 + n; ) { if (t.railKind[a % n] != 1) { a++; continue; } int b = a; while (t.railKind[b % n] == 1) b++; double len = (b - a) / 2.0; List<Double> at = new ArrayList<>(List.of(0.0));
            for (int q = a; q < b; q++) if (under[q % n]) { int e = q; for (int m = q; m < Math.min(b, e + 8); m++) if (under[m % n]) e = m; double u1 = (q - a) / 2.0 - 2.6, u2 = (e - a) / 2.0 + 2.6; if (u1 > at.get(at.size() - 1) + 3) at.add(u1); if (u2 < len - 3) at.add(u2); q = e; } at.add(len);
            List<Double> all = new ArrayList<>(); for (int i = 0; i + 1 < at.size(); i++) { double u = at.get(i), w = at.get(i + 1) - u; int m = Math.max(1, (int) Math.round(w / 15)); for (int j = 0; j < m; j++) all.add(u + w * j / m); } all.add(len);
            for (int q = a; q < b; q++) { double u = (q - a) / 2.0; int i = 0; while (i + 2 < all.size() && all.get(i + 1) < u) i++; double u0 = all.get(i), u1 = all.get(i + 1); p[q % n] = u - u0 < u1 - u ? u - u0 : u - u1; spanAt[q % n] = (u1 - u0) / 2; } a = b; } return p;
    }
    static final Mix PIER = Mix.of("~stone_bricks*5|tuff_bricks*1.5|andesite*1.2|mossy_stone_bricks*.8|polished_andesite"), RING = Mix.of("cut_sandstone*3|smooth_sandstone");
    void arch(int x, int z, double d, int y, int k, double[] pier, Spline r) {
        int gy = g.hi(x, z); double u = Math.abs(pier[k]), half = spanAt[k], pw = 1.7; int top = y - 2; if (d > 3.2) { g.set(x, y - 1, z, "stone_brick_stairs[half=top,facing=" + inward(r, k, x, z) + "]"); return; }
        int hgt = top - gy; if (hgt <= 0) return; double a = half - pw, rise = Math.min(a, Math.max(1.2, Math.min(hgt - .5, a))), cy = top - .2 - rise; double e = half - u; boolean face = d > 2.2;
        int foot = gy + 1; while (foot <= top && Math.hypot(e / a, Math.max(0, foot - cy) / rise) < 1) foot++; if (foot > gy + (road[G.col(x, z)] >= 0 || t.walk[G.col(x, z)] > 0 ? 2 : 3) || e / a < .7) foot = 0; // 拱脚离地不足三格处砌实到地面，路上只补一格的缝
        for (int q = gy - 1; q <= top; q++) { double v = q - cy; double rho = v <= 0 ? e / a : Math.hypot(e / a, v / rise); if (rho < 1 && (q <= gy || q >= foot)) continue; boolean ring = face && (v > 0 ? rho < 1 + 1.25 / Math.min(a, rise) : e < a + 1.1 && v > -1); boolean base = q <= gy + 1; g.set(x, q, z, ring ? RING.at(x, q, z) : base ? G.b("polished_andesite") : PIER.at(x, q, z)); }
    }
    static String inward(Spline r, int k, int x, int z) { double ax = r.x[k] - x - .5, az = r.z[k] - z - .5; return Math.abs(ax) > Math.abs(az) ? (ax > 0 ? "east" : "west") : (az > 0 ? "south" : "north"); }
    static final Mix LINING = Mix.of("~stone_bricks*4|deepslate_bricks*1.5|tuff_bricks*2|andesite");
    void tunnel(int x, int z, double d, int y, int k) {
        double top = d < 3.6 ? 4.2 + 2.2 * Math.sqrt(1 - (d / 3.9) * (d / 3.9)) : 0; for (int q = y; q <= y + 8; q++) { double v = q - y; if (d <= 3.6 && v >= 1 && v <= top) g.set(x, q, z, G.AIR); else if (v <= (d < 3.6 ? top + 1.3 : 5.2 - (d - 3.6)) + .01) if (!g.air(x, q, z)) g.set(x, q, z, LINING.at(x, q, z)); }
        int s = k / 2; if (d > 3.6 && d < 4.7 && s % 9 < 2) for (int q = y + 1; q <= y + 4; q++) g.set(x, q, z, q == y + 3 ? "waxed_copper_bulb[lit=true]" : "polished_andesite");
    }
    void portals(Spline r) {
        int n = r.n; for (int k = 0; k < n; k++) { int a = t.railKind[k], b = t.railKind[(k + 1) % n]; if ((a == 2) == (b == 2)) continue; int y = (int) Math.floor(deck(r.y[k]) + 1e-4); boolean in = b == 2; // 从隧道外沿切线方向向外两格立门洞
            for (int st = -1; st <= 2; st++) { int kk = Math.floorMod(k + (in ? -st : st), n); double px = r.x[kk], pz = r.z[kk], nx = -r.dz[kk], nz = r.dx[kk]; for (double o = -7.5; o <= 7.5; o += .4) { int x = (int) Math.floor(px + nx * o), z = (int) Math.floor(pz + nz * o); double d = Math.abs(o); double top = d < 3.6 ? 4.2 + 2.2 * Math.sqrt(1 - (d / 3.9) * (d / 3.9)) : 0; int cap = 9 - (int) Math.max(0, (d - 4.5) * 1.2); if (G.in(x, z) && road[G.col(x, z)] >= 0 && g.hi(x, z) > y + 4) cap = Math.min(cap, g.hi(x, z) - y - 1); for (int q = 0; q <= cap; q++) { boolean open = d <= 3.6 && q >= 1 && q <= top; if (open) { g.set(x, y + q, z, G.AIR); continue; } if (q == 0 && d <= 3.6) continue; boolean ring = d <= 4.7 && q <= top + 1.6 || d > 3.6 && d < 4.7 && q <= 5; String m = q == cap && cap == 9 - (int) Math.max(0, (d - 4.5) * 1.2) ? "smooth_stone_slab" : ring ? "cut_sandstone" : d > 5.6 && d < 6.8 ? "polished_andesite" : "~stone_bricks*4|tuff_bricks|mossy_stone_bricks"; g.set(x, y + q, z, Mix.of(m).at(x, y + q, z)); } } } }
    }

    // ---------- 跨河桥 ----------
    void bridges() {
        for (int i = 0; i < Plan.ROADS.length; i++) { Plan.Road r = Plan.ROADS[i]; Spline.Field f = r.sp.field(r.w / 2 + 1.6); for (int k = 0; k < r.sp.n; k++) if (t.span[i][k]) { int b = k; while (b + 1 < r.sp.n && t.span[i][b + 1]) b++; bridge(r, f, k - 5, b + 5); k = b; } }
        overpass();
    }
    /** 石拱桥：按跨度分孔，桥面微拱，桥墩落到河床或谷坡。 */
    void bridge(Plan.Road r, Spline.Field f, int a, int b) {
        Pave p = PAVE.get(r.id); double mid = (a + b) / 2.0, L = (b - a) / 4.0; int spans = Math.max(1, (int) Math.round(L * 2 / 13)); double bay = L * 2 / spans;
        for (int c = 0; c < N; c++) { int k = f.i[c]; if (k < a || k > b) continue; double d = f.dist[c]; if (d > r.w / 2 + lip(r.sp, k)) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; double u = (k - mid) / 2 / L, y = Math.round((r.sp.y[k] + Math.min(1, L / 24) * (1 - u * u)) * 2) / 2.0; int fy = (int) Math.floor(y), bed = Math.min(g.hi(x, z), t.water[c] > 0 ? t.water[c] - 1 : 999); boolean para = d > r.w / 2;
            double s = (k - a) / 2.0, q = s / bay - Math.floor(s / bay), e = Math.abs(q - .5) * bay, hw = bay / 2 - 1.1, rise = Math.min(hw, Math.max(1.5, fy - 1.6 - Math.max(bed, t.water[c]))), cy = fy - 1.4 - rise;
            for (int v = bed - 1; v < fy; v++) { double up = v - cy, rho = up <= 0 ? e / hw : Math.hypot(e / hw, up / rise); if (rho < 1) continue; boolean ring = d > r.w / 2 - .6 && (up > 0 ? rho < 1 + 1.2 / Math.min(hw, rise) : e < hw + 1 && up > -1); g.set(x, v, z, (ring ? RING : PIER).at(x, v, z)); }
            g.h[c] = (float) y; g.occ[c] |= G.ROAD | G.BRIDGE; boolean edge = d > r.w / 2 - 1; column(x, z, (float) y, edge ? p.edge : p.full, edge ? p.edgeSlab : p.slab); g.set(x, fy - 1, z, "stone_bricks");
            if (para) { if (y - fy > .25) g.set(x, fy + 1, z, "stone_bricks"); int py = (int) Math.ceil(y - .01) + 1; boolean post = Math.floorMod((int) Math.round((k - mid) / 2), 7) == 0; g.set(x, py, z, post ? "cut_sandstone" : r.id.equals("promenade") ? BARS : "sandstone_wall"); if (post) g.set(x, py + 1, z, "lantern"); RAILS.add(new int[]{x, py, z}); } } // 滨海大道的桥用镂空栏杆，走在桥上能望见海
    }
    /** 道路跨越铁路的桥。 */
    void overpass() {
        Spline rl = Plan.rail(); for (int i = 0; i < Plan.ROADS.length; i++) { Plan.Road r = Plan.ROADS[i]; Spline.Field f = r.sp.field(r.w / 2 + 1.6); for (int c = 0; c < N; c++) { int k = f.i[c]; if (k < 0 || t.railF.i[c] < 0 || t.railF.dist[c] > 6.5) continue; double ry = rl.y[t.railF.i[c]], y = Math.round(r.sp.y[k] * 2) / 2.0; if (y - ry < 5) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; double d = f.dist[c]; if (d > r.w / 2 + lip(r.sp, k)) continue; int fy = (int) Math.floor(y); Pave p = PAVE.get(r.id); boolean para = d > r.w / 2; double rdist = t.railF.dist[c]; int un = (int) Math.round(ry + 5.4 + (rdist > 3.6 ? -(rdist - 3.6) * 1.5 : 0)); for (int q = Math.min(un, fy - 1); q < fy; q++) g.set(x, q, z, PIER.at(x, q, z)); if (rdist > 4.2) for (int q = (int) ry; q < fy; q++) { if (q == (int) ry + 4 && rdist < 5.4 && t.railF.i[c] / 2 % 7 < 2) g.set(x, q, z, "waxed_copper_bulb[lit=true]"); else g.set(x, q, z, PIER.at(x, q, z)); } column(x, z, (float) y, p.full, p.slab); g.set(x, fy - 1, z, "stone_bricks"); g.h[c] = (float) y; if (para) { if (y - fy > .25) g.set(x, fy + 1, z, "stone_bricks"); int py = (int) Math.ceil(y - .01) + 1; boolean post = Math.floorMod(x * 3 + z * 5, 7) == 0; g.set(x, py, z, G.AIR); if (rustic(i)) fence(x, py, z, post); else balustrade(x, py, z, post); } } }
    }
    // ---------- 收尾：消除路面上超过半格的台阶 ----------
    static String slabOf(String n) { for (String q : new String[]{n + "_slab", n.replaceAll("s$", "") + "_slab", n.replace("_block", "") + "_slab"}) if (G.exists(q)) return q; return "andesite_slab"; }
    /** 与轨面同高的平交口。 */
    boolean track(int c) { return (g.occ[c] & G.RAIL) != 0 && t.railF.dist[c] < 3.7 && Math.abs(g.h[c] - Plan.rail().y[t.railF.i[c]]) < 1.6; }
    void ease() {
        for (int c = 0; c < N; c++) if (road[c] >= 0 && rd[c] * Plan.ROADS[road[c]].w / 2 < Plan.ROADS[road[c]].w / 2 - 1.05 && (g.occ[c] & (G.ROAD | G.BRIDGE)) != 0) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = (int) Math.ceil(g.h[c] - .01); for (int q = y + 1; q <= y + 2; q++) if (!g.air(x, q, z)) { String m = G.name(g.get(x, q, z)); if (m.endsWith("_fence") || m.endsWith("_wall") || m.equals("lantern") || m.equals("cut_sandstone") || m.endsWith("slab")) g.set(x, q, z, G.AIR); } } // 路心不留栏杆
        BitSet path = new BitSet(N); float[] s = g.h.clone(); int[] D = {1, -1, G.SX, -G.SX};
        for (int c = 0; c < N; c++) { if ((g.occ[c] & (G.ROAD | G.BRIDGE)) == 0) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = (int) Math.ceil(g.h[c] - .01); if (g.air(x, y + 1, z) && g.air(x, y + 2, z)) path.set(c); }
        for (int it = 0; it < 16; it++) { boolean any = false; for (int c = path.nextSetBit(0); c >= 0; c = path.nextSetBit(c + 1)) for (int o : D) { int n = c + o; if (!path.get(n)) continue; float df = s[n] - s[c]; if (df <= .5f || df > 2.6f) continue; if (!track(c)) s[c] += .5f; else if (!track(n)) s[n] -= .5f; else continue; any = true; } if (!any) break; }
        for (int c = path.nextSetBit(0); c >= 0; c = path.nextSetBit(c + 1)) { if (s[c] == g.h[c]) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y0 = (int) Math.floor(g.h[c] + 1e-4), y = (int) Math.floor(s[c] + 1e-4); BlockState m = g.get(x, y0, z); if (m.isAir()) continue; for (int q = Math.min(y, y0); q <= y + 3; q++) g.set(x, q, z, q <= y ? m : G.AIR); if (s[c] - y > .25) g.set(x, y + 1, z, slabOf(G.name(m))); g.h[c] = s[c]; }
    }
    /** 高架桥洞里道路两旁的地面铺石料。 */
    void under() {
        Mix m = Mix.of("~stone_bricks*3|andesite*2|mossy_stone_bricks"); for (int i = 0; i < Plan.ROADS.length; i++) for (int c = 0; c < N; c++) { if (t.roadF[i].dist[c] > Plan.ROADS[i].w / 2 + 4 || t.railF.i[c] < 0 || t.railF.dist[c] > 6 || t.railKind[t.railF.i[c]] != 1) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, top = (int) Math.floor(Plan.rail().y[t.railF.i[c]]) - 1; boolean roof = false; for (int y = top + 1; y > top - 12; y--) { if (!g.air(x, y, z) && G.name(g.get(x, y, z)).matches("grass_block|moss_block|.*dirt|podzol")) { if (roof && g.air(x, y + 1, z)) g.set(x, y, z, m.at(x, y, z)); break; } roof |= !g.air(x, y, z); } }
    }
    public void build() { RAILS.clear(); BASE.clear(); roads(); walls(); rails(); railway(); bridges(); under(); ease(); }
}
