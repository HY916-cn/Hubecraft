package mod;

import lobby.*;
import java.util.*;

/** 西岸与自然景点共用构件：小径、篱笆、菜畦、茅草顶、乡野陈设。Pen 约定同 Kit（正面朝 +Z）。 */
final class WildKit {
    static final String RUBBLE = "~cobblestone*4|stone*1.6|andesite*2.4|mossy_cobblestone*1.6|tuff*.8", PLASTER = "calcite*3|mushroom_stem*2|smooth_quartz*2", BEAM = "stripped_dark_oak_log", CLOD = "~coarse_dirt*3|rooted_dirt*2|dirt*2|packed_mud";
    static final Kit.Tile STRAW = new Kit.Tile("oak*5|birch*4"), CLAY = new Kit.Tile("brick*3|granite*2|mangrove|acacia");
    static final int[][] D4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    /** 世界坐标画笔。 */
    static Pen world(G g) { return new Pen(g, 0, 0, 0); }
    static boolean chance(int x, int z, int k, double p) { return G.rnd(x, k, z, 5200 + k) < p; }

    // ---------- 小径 ----------
    /** 铺装：整块、半砖、边缘整块、边缘半砖。 */
    record Pave(String full, String slab, String edge, String edgeSlab) {}
    static final Pave LANE = new Pave("~cobblestone*2|andesite*3|gravel*2|mossy_cobblestone|coarse_dirt*1.5", "~cobblestone_slab*2|andesite_slab*3|mossy_cobblestone_slab", "~coarse_dirt*2|mossy_cobblestone*2|cobblestone|moss_block*1.5", "mossy_cobblestone_slab|cobblestone_slab"),
        TRAIL = new Pave("~dirt_path*4|coarse_dirt*2|gravel*1.4|mossy_cobblestone*.8", "~mossy_cobblestone_slab*2|andesite_slab*2|cobblestone_slab", "~moss_block*2|coarse_dirt*2|rooted_dirt|podzol", "mossy_cobblestone_slab*2|andesite_slab"),
        SAND = new Pave("~smooth_sandstone*3|sandstone*2|cut_sandstone|gravel*.5", "~smooth_sandstone_slab*3|sandstone_slab*2|cut_sandstone_slab", "~cobblestone|mossy_cobblestone|andesite*2", "cobblestone_slab|andesite_slab");

    /** 沿控制点 {x, z, y} 铺小径：每格落差不超过半砖，路肩以缓坡接回原地形。返回各列路面高度。 */
    static Map<Long, Float> path(G g, Terrain t, double w, Pave p, double[]... pts) {
        Spline s = new Spline(pts, false); double hw = w / 2, m = 9; int ax = 999, bx = -999, az = 999, bz = -999; for (int k = 0; k < s.n; k++) { ax = Math.min(ax, (int) s.x[k]); bx = Math.max(bx, (int) s.x[k]); az = Math.min(az, (int) s.z[k]); bz = Math.max(bz, (int) s.z[k]); } int q = (int) (hw + m) + 1;
        WildLand l = new WildLand(g, t, ax - q, az - q, bx + q, bz + q); Map<Long, Float> y = new HashMap<>(); Map<Long, Double> dist = new HashMap<>();
        for (int z = l.z0; z <= l.z1; z++) for (int x = l.x0; x <= l.x1; x++) { if (l.lock[l.i(x, z)]) continue; int k = 0; double d = 1e9; for (int i = 0; i < s.n; i++) { double e = Math.hypot(x + .5 - s.x[i], z + .5 - s.z[i]); if (e < d) { d = e; k = i; } }
            if (d <= hw + .35 * G.noise(x * .4, z * .4, 421)) { y.put(G.pack(x, 0, z), Math.round(s.y[k] * 2) / 2f); dist.put(G.pack(x, 0, z), d); continue; }
            double e = d - hw, a = l.get(x, z), n = .7 * G.noise(x * .2, z * .2, 422), v = G.clamp(a, s.y[k] - .4 - Math.max(0, e - .6 + n) * 1.05, s.y[k] + .4 + Math.max(0, e - .6 + n) * 1.15); if (e < m && Math.abs(v - a) > .3) l.set(x, z, v); }
        for (int it = 0; it < 40; it++) { boolean any = false; for (var e : y.entrySet()) { int[] c = G.unpack(e.getKey()); float a = e.getValue(); for (int[] d : D4) { int nx = c[0] + d[0], nz = c[2] + d[1]; Float b = y.get(G.pack(nx, 0, nz)); if (b != null) { if (b - a > .5f) { a += .5f; any = true; } } else if ((g.occ(nx, nz) & (G.ROAD | G.BRIDGE)) != 0) { float r = g.h(nx, nz); if (r - a > .5f && r - a < 2.6) { a += .5f; any = true; } else if (a - r > .5f && a - r < 2.6) { a -= .5f; any = true; } } } e.setValue(a); } if (!any) break; }
        for (var e : y.entrySet()) { int[] c = G.unpack(e.getKey()); l.set(c[0], c[2], Math.floor(e.getValue() + 1e-3)); } l.apply();
        for (var e : y.entrySet()) { int[] c = G.unpack(e.getKey()); boolean edge = dist.get(e.getKey()) > hw - .8; lay(g, c[0], c[2], e.getValue(), edge ? p.edge : p.full, edge ? p.edgeSlab : p.slab); g.mark(c[0], c[2], G.ROAD); }
        return y;
    }
    /** 写一列路面，h 可为半格。 */
    static void lay(G g, int x, int z, double h, String full, String slab) { int y = (int) Math.floor(h + 1e-3); for (int k = y + 1; k <= y + 3; k++) if (!g.air(x, k, z)) g.set(x, k, z, G.AIR); g.set(x, y, z, Mix.of(full).at(x, y, z)); if (h - y > .25) { g.set(x, y, z, Mix.of(full.contains("dirt_path") ? "coarse_dirt" : full).at(x, y, z)); g.set(x, y + 1, z, Mix.of(slab).at(x, y + 1, z)); } g.h[G.col(x, z)] = (float) h; }

    // ---------- 屋顶与墙 ----------
    static void put(Pen p, boolean ax, int b, int y, int a, String s) { if (ax) p.set(b, y, a, s); else p.set(a, y, b, s); }
    /** 茅草双坡顶，cut 层为歇山小坡（0 为直山墙）。墙外轮廓 x1..x2,z1..z2，y 为墙顶上一层，ov 檐口出挑，山面出挑 1。 */
    static int thatch(Pen p, int x1, int z1, int x2, int z2, int y, Kit.Tile t, boolean ax, int ov, int cut, String wall, String ridge) {
        int a1 = ax ? z1 : x1, a2 = ax ? z2 : x2, b1 = ax ? x1 : z1, b2 = ax ? x2 : z2, n = (a2 - a1) / 2;
        for (int i = -ov; a1 + i <= a2 - i; i++) { int lo = a1 + i, hi = a2 - i, s = Math.max(0, i - (n - cut)), u1 = b1 - 1 + s, u2 = b2 + 1 - s;
            for (int b = u1; b <= u2; b++) { if (lo == hi) { put(p, ax, b, y + i - 1, lo, t.full()); put(p, ax, b, y + i, lo, ridge != null ? ridge + "_slab" : t.slab("bottom")); } else { put(p, ax, b, y + i, lo, t.stair(ax ? "south" : "east", false)); put(p, ax, b, y + i, hi, t.stair(ax ? "north" : "west", false)); if (s > 0 && (b == u1 || b == u2)) for (int a = lo + 1; a < hi; a++) put(p, ax, b, y + i, a, t.stair(ax ? b == u1 ? "east" : "west" : b == u1 ? "south" : "north", false)); } }
            if (i == -ov) for (int b = u1; b <= u2; b++) { if (ov > 1) { put(p, ax, b, y + i, lo + 1, t.stair(ax ? "north" : "west", true)); put(p, ax, b, y + i, hi - 1, t.stair(ax ? "south" : "east", true)); } }
            if (wall != null && i >= 0 && s == 0) for (int b : new int[]{b1, b2}) for (int a = lo + 1; a < hi; a++) put(p, ax, b, y + i, a, wall); }
        return y + n;
    }
    /** 木构架墙面：四面填充，角柱与每 every 格立柱，上下横梁。 */
    static void frame(Pen p, int x1, int z1, int x2, int z2, int y1, int y2, String fill, String log, int every) {
        p.walls(x1, y1, z1, x2, y2, z2, fill); for (int x = x1; x <= x2; x++) for (int z : new int[]{z1, z2}) { p.set(x, y1, z, log + "[axis=x]"); p.set(x, y2, z, log + "[axis=x]"); } for (int z = z1; z <= z2; z++) for (int x : new int[]{x1, x2}) { p.set(x, y1, z, log + "[axis=z]"); p.set(x, y2, z, log + "[axis=z]"); }
        for (int x = x1; x <= x2; x += every) for (int z : new int[]{z1, z2}) p.fill(x, y1, z, x, y2, z, log); for (int z = z1; z <= z2; z += every) for (int x : new int[]{x1, x2}) p.fill(x, y1, z, x, y2, z, log); for (int x : new int[]{x1, x2}) for (int z : new int[]{z1, z2}) p.fill(x, y1, z, x, y2, z, log);
    }

    // ---------- 篱笆与灯 ----------
    /** 沿折线随地起伏立篱笆；gap 内的格子留空。点为 {x, z}。 */
    static void fence(G g, String kind, Set<Long> gap, int[]... pts) {
        for (int i = 0; i + 1 < pts.length; i++) { int x = pts[i][0], z = pts[i][1], dx = Math.abs(pts[i + 1][0] - x), dz = Math.abs(pts[i + 1][1] - z), sx = Integer.signum(pts[i + 1][0] - x), sz = Integer.signum(pts[i + 1][1] - z);
            for (int u = 0, v = 0; ; ) { if ((gap == null || !gap.contains(G.pack(x, 0, z))) && (g.occ(x, z) & (G.ROAD | G.WATER | G.RAIL)) == 0) { int y = g.hi(x, z) + 1; if (g.air(x, y, z)) g.set(x, y, z, Mix.of(kind).at(x, y, z)); g.mark(x, z, G.KEEP); } if (u == dx && v == dz) break; if ((1 + 2 * u) * dz < (1 + 2 * v) * dx) { u++; x += sx; } else { v++; z += sz; } } }
    }
    static Set<Long> gaps(int... xz) { Set<Long> s = new HashSet<>(); for (int i = 0; i < xz.length; i += 2) s.add(G.pack(xz[i], 0, xz[i + 1])); return s; }
    /** 木柱挂灯：y 为柱脚，灯悬于 dir 侧。 */
    static void post(Pen p, int x, int y, int z, int h, String dir) { int dx = dir.equals("east") ? 1 : dir.equals("west") ? -1 : 0, dz = dir.equals("south") ? 1 : dir.equals("north") ? -1 : 0; p.set(x, y, z, "mossy_cobblestone_wall"); p.fill(x, y + 1, z, x, y + h - 1, z, "spruce_fence"); p.set(x, y + h, z, "stripped_spruce_log[axis=" + (dx != 0 ? "x" : "z") + "]"); p.set(x + dx, y + h, z + dz, "spruce_fence"); p.set(x + dx, y + h - 1, z + dz, "lantern[hanging=true]"); p.mark(x, z, G.KEEP); }

    // ---------- 农家陈设 ----------
    /** 柴堆：沿 x 码放，长 n，高 h。 */
    static void logs(Pen p, int x, int y, int z, int n, int h) { for (int i = 0; i < n; i++) for (int k = 0; k < h; k++) p.set(x + i, y + k, z, (chance(p.wx(x + i, z), p.wz(x + i, z), 1 + k, .5) ? "spruce_log" : chance(p.wx(x + i, z), p.wz(x + i, z), 9 + k, .5) ? "oak_log" : "stripped_spruce_log") + "[axis=z]"); }
    /** 粮袋：亚麻布色块与半砖错落。 */
    static void sack(Pen p, int x, int y, int z, int n) { for (int i = 0; i < n; i++) p.set(x, y + i, z, "mushroom_stem"); p.set(x, y + n, z, "light_gray_carpet"); }
    /** 菜畦：四周木边，内为耕地与作物行。crops 按行循环。 */
    static void bed(Pen p, int x1, int z1, int x2, int z2, int y, String... crops) {
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { String c = crops[Math.floorMod(z - z1, crops.length)]; if (c.equals("water")) { p.set(x, y, z, "water"); p.set(x, y - 1, z, "dirt"); } else if (c.equals("path")) p.set(x, y, z, CLOD); else if (c.equals("pumpkin") || c.equals("melon")) { p.set(x, y, z, CLOD); if (chance(p.wx(x, z), p.wz(x, z), 3, .55)) p.set(x, y + 1, z, c); else if (chance(p.wx(x, z), p.wz(x, z), 4, .5)) p.set(x, y + 1, z, "moss_carpet"); } else { p.set(x, y, z, "farmland[moisture=7]"); p.set(x, y + 1, z, c); } p.mark(x, z, G.KEEP); }
    }
    /** 稻草人。 */
    static void scarecrow(Pen p, int x, int y, int z, String face) { p.set(x, y, z, "oak_fence"); p.set(x, y + 1, z, "hay_block"); String ax = face.equals("south") || face.equals("north") ? "x" : "z"; int dx = ax.equals("x") ? 1 : 0, dz = 1 - dx; p.set(x + dx, y + 1, z + dz, "oak_fence"); p.set(x - dx, y + 1, z - dz, "oak_fence"); p.set(x, y + 2, z, "carved_pumpkin[facing=" + face + "]"); p.set(x, y + 3, z, "brown_carpet"); }
    /** 圆草垛。 */
    static void haystack(Pen p, int x, int y, int z) { p.fill(x - 1, y, z - 1, x + 1, y + 1, z + 1, "hay_block"); for (int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) { p.set(x + c[0], y + 1, z + c[1], "bamboo_mosaic_slab"); } p.set(x, y + 2, z, "hay_block"); for (int[] d : D4) p.set(x + d[0], y + 2, z + d[1], "bamboo_mosaic_slab"); p.set(x, y + 3, z, "spruce_fence"); }
    /** 带瓦顶水井，3×3。 */
    static void well(Pen p, int x, int y, int z, Kit.Tile t) { p.fill(x - 1, y - 1, z - 1, x + 1, y - 1, z + 1, "cobblestone"); p.ring(x - 1, y, z - 1, x + 1, z + 1, "cobblestone_wall|mossy_cobblestone_wall"); p.set(x, y - 1, z, "water"); p.set(x, y - 2, z, "stone"); p.set(x, y, z, "air"); for (int k : new int[]{-1, 1}) p.fill(x + k, y + 1, z, x + k, y + 2, z, "spruce_fence"); p.set(x, y + 2, z, "stripped_spruce_log[axis=x]"); p.set(x, y + 1, z, "iron_chain"); for (int k = -2; k <= 2; k++) { p.set(x + k, y + 3, z - 1, t.stair("south", false)); p.set(x + k, y + 3, z + 1, t.stair("north", false)); p.set(x + k, y + 3, z, t.full()); p.set(x + k, y + 4, z, t.slab("bottom")); } }
    /** 双轮手推车，车把朝 +X。 */
    static void cart(Pen p, int x, int y, int z, String... load) { for (int i = 0; i < 3; i++) { p.set(x + i, y, z, "spruce_slab[type=top]"); p.set(x + i, y, z - 1, "spruce_trapdoor[facing=north,open=true]"); p.set(x + i, y, z + 1, "spruce_trapdoor[facing=south,open=true]"); if (load.length > 0) p.set(x + i, y + 1, z, load[i % load.length]); } p.set(x + 1, y, z - 1, "dark_oak_trapdoor[facing=north,open=true]"); p.set(x + 1, y, z + 1, "dark_oak_trapdoor[facing=south,open=true]"); p.set(x + 3, y, z, "spruce_fence_gate[facing=south]"); }
    /** 蜂箱架。 */
    static void hives(Pen p, int x, int y, int z, int n) { for (int i = 0; i < n; i++) { p.set(x + i, y, z, "spruce_fence"); p.set(x + i, y + 1, z, i % 2 == 0 ? "beehive[facing=south,honey_level=5]" : "beehive[facing=south]"); p.set(x + i, y + 2, z, "spruce_slab"); } }
    /** 牌坊：两柱立于 x1、x2，毛石柱脚、额枋与小瓦顶，檐下悬匾。p 朝 +Z，y=0 为地面。 */
    static void arch(Pen p, int x1, int x2, Kit.Tile t, String title) {
        for (int x : new int[]{x1, x2}) { p.fill(x, 0, 0, x, 1, 0, "stone_bricks*2|mossy_stone_bricks"); p.fill(x, 2, 0, x, 5, 0, "stripped_dark_oak_log"); p.mark(x, 0, G.BUILD); for (int k : new int[]{-1, 1}) if (p.air(x, 1, k) && (p.g.occ(p.wx(x, k), p.wz(x, k)) & G.ROAD) == 0) { p.set(x, 1, k, "stone_brick_stairs[facing=" + (k > 0 ? "north" : "south") + "]"); p.mark(x, k, G.KEEP); } }
        for (int x = x1 - 1; x <= x2 + 1; x++) p.set(x, 5, 0, "stripped_dark_oak_log[axis=x]"); for (int x = x1 + 1; x < x2; x++) p.set(x, 5, 0, "stripped_spruce_log[axis=x]"); p.set(x1 + 1, 4, 0, "dark_oak_stairs[facing=west,half=top]"); p.set(x2 - 1, 4, 0, "dark_oak_stairs[facing=east,half=top]");
        for (int x = x1 - 2; x <= x2 + 2; x++) { p.set(x, 6, 1, t.stair("north", false)); p.set(x, 6, -1, t.stair("south", false)); p.set(x, 6, 0, t.full()); p.set(x, 7, 0, t.slab("bottom")); } for (int x : new int[]{x1 - 2, x2 + 2}) p.set(x, 7, 0, t.full()); int c = (x1 + x2) / 2; for (int x : new int[]{x1 - 1, x2 + 1}) p.set(x, 4, 0, "lantern[hanging=true]"); if ((x2 - x1) % 2 == 0) Txt.hang(p, c, 4, 0, "south", "dark_oak", "white", true, "", title); else for (int k : new int[]{-1, 1}) { p.set(c, 5, k, "stripped_spruce_log[axis=x]"); p.set(c + 1, 5, k, "stripped_spruce_log[axis=x]"); Txt.wall(p, c, 5, 2 * k, k > 0 ? "south" : "north", "dark_oak", "white", true, "", title); p.set(c + 1, 5, 2 * k, "air"); }
    }
}
