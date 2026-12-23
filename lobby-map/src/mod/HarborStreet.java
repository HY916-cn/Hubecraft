package mod;

import lobby.*;

/** 山坡街街景：沿路缘交错布灯，屋前空地设树池长椅与花坛，挡墙垂挂藤蔓。世界坐标。 */
final class HarborStreet {
    static final int BUSY = G.ROAD | G.BUILD | G.RAIL | G.WATER; static final String TR = "smooth_sandstone";
    static G g; static Pen w;

    static void build(G gg) {
        g = gg; w = new Pen(g, 0, 0, 0); SET.clear();
        ringSeat(108, -8, "cherry"); Kit.bench(w, 111, at(111, -12), -12, 2, "south", "spruce"); ringSeat(111, -28, "cherry"); ringSeat(125, -20, "olive"); ringSeat(135, -2, "cherry");
        // 画廊门前：两侧长椅相对而坐，椅后各一座花坛，关于门洞中轴对称
        for (int z = 22; z <= 24; z += 2) sill(129, 83, z, 1, 0); bed(129, 17, 131, 19, "cornflower"); bench(131, 20, "south"); bed(129, 27, 131, 30, "pink_tulip"); bench(131, 26, "north"); w.fill(127, at(127, 30), 30, 128, at(127, 30) + 1, 30, "~azalea_leaves*2|flowering_azalea_leaves"); bed(139, 53, 141, 55, "oxeye_daisy"); bed(65, -31, 67, -31, "oxeye_daisy");
        green(); lamps("upper", 5, 172, 10, 1); lamps("eastlink", 14, 62, 11, -1); lamps("alley", 34, 58, 9, 1); vines(54, -44, 152, 58);
        doorLamps(new int[][]{{109, 74, 64}, {130, 80, 45}, {134, 82, 36}, {144, 82, 41}, {144, 84, 30}, {68, 83, -29}, {81, 84, -27}, {98, 85, -33}, {122, 86, -22}, {113, 86, -4}, {138, 86, 3}});
        for (int[] q : new int[][]{{69, 82, -29, 0, -1}, {82, 83, -27, 0, -1}, {114, 85, -4, 0, -1}, {128, 84, 11, 1, 0}, {141, 79, 48, -1, 0}, {144, 83, 29, -1, 0}}) sill(q[0], q[1], q[2], q[3], q[4]);
    }
    static int at(int x, int z) { return g.hi(x, z) + 1; }
    static boolean free(int x, int z) { return (g.occ(x, z) & BUSY) == 0; }

    // ---------- 路灯 ----------
    /** 沿道路自 s1 至 s2 每 step 格左右交错立灯，灯臂伸向路面；屋前狭窄处改用矮灯，葡萄园小径口留空。 */
    static void lamps(String id, double s1, double s2, double step, int side) {
        Spline c = null; double half = 0; for (Plan.Road r : Plan.ROADS) if (r.id.equals(id)) { c = r.sp; half = r.w / 2; }
        for (double s = s1; s <= Math.min(s2, c.length - 2); s += step, side = -side) { boolean ok = false; for (int k = 0; k < 28 && !ok; k++) { boolean tall = k < 14; int sd = k / 7 % 2 == 0 ? side : -side, sh = (k % 7 + 1) / 2 * (k % 2 == 0 ? 1 : -1), i = Math.max(0, Math.min(c.n - 1, (int) Math.round((s + sh) * 2))); for (double d = half; d < half + 3.5 && !ok; d += .5) { int x = (int) Math.floor(c.x[i] - c.dz[i] * d * sd), z = (int) Math.floor(c.z[i] + c.dx[i] * d * sd); if ((g.occ(x, z) & G.ROAD) != 0) continue; if (!stand(x, z, c.y[i], tall)) break; double ax = c.x[i] - x - .5, az = c.z[i] - z - .5; int t = Math.abs(ax) > Math.abs(az) ? ax < 0 ? 1 : 3 : az > 0 ? 0 : 2; Kit.lamp(new Pen(g, x, at(x, z), z, t, false), 0, 0, 0, tall ? 0 : 2); g.mark(x, z, G.KEEP); SET.add(new int[]{x, z}); ok = true; } } }
    }
    static final java.util.List<int[]> SET = new java.util.ArrayList<>();
    static boolean stand(int x, int z, double ry, boolean tall) {
        if ((g.occ(x, z) & (BUSY | G.KEEP)) != 0 || Math.abs(g.hi(x, z) - ry) > 1.6 || Math.hypot(x - 149, z + 16) < 5) return false; for (int[] q : SET) if (Math.hypot(q[0] - x, q[1] - z) < 7) return false; int y = at(x, z), r = tall ? 1 : 0;
        for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) for (int q = y + (a == 0 && b == 0 ? 0 : 3); q <= y + (tall ? 6 : 3); q++) if (!g.get(x + a, q, z + b).isAir() && !(q == y && G.name(g.get(x, q, z)).endsWith("_slab"))) return false;
        if (!tall) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int k = 1; k <= 3; k++) if (G.name(g.get(x + d[0] * k, y, z + d[1] * k)).endsWith("_door") || G.name(g.get(x + d[0] * k, y + 1, z + d[1] * k)).endsWith("_door")) return false; return true;
    }
    /** 门檐灯挂到檐下正中的完整檐底上。 */
    static void doorLamps(int[][] at) {
        for (int[] q : at) { int x = q[0], y = q[1], z = q[2]; if (!G.name(g.get(x, y, z)).equals("lantern")) continue; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = x + d[0], b = z + d[1]; if (!G.name(g.get(x + 2 * d[0], y + 1, z + 2 * d[1])).endsWith("_stairs") || !G.name(g.get(a, y + 2, b)).endsWith("_stairs") || !g.get(a, y + 1, b).isAir()) continue; g.set(x, y, z, "air"); g.set(a, y + 1, b, "lantern[hanging=true]"); break; } }
    }
    /** 门前整平，(x, z) 为门前一格，y 为门脚层，(dx, dz) 朝街：三格宽、两格深落到与门槛齐平；低于门槛一整格处垫半级踏步。 */
    static void sill(int x, int y, int z, int dx, int dz) {
        for (int a = -1; a <= 1; a++) for (int b = 0; b < 2; b++) { int u = x + dx * b + dz * a, v = z + dz * b + dx * a, q = g.hi(u, v), c = G.col(u, v); float h = g.h(u, v); if (h > y - 1 && h < y) { g.set(u, q + 1, v, "air"); g.h[c] = q; } else if (b == 0 && h == y - 2) { g.set(u, q + 1, v, "stone_brick_slab"); g.h[c] = q + .5f; } }
    }

    // ---------- 屋前空地 ----------
    /** 树池环椅：正中一株树，四周木椅背树而坐。 */
    static void ringSeat(int x, int z, String tree) {
        int y = g.hi(x, z); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) level(x + a, z + b, y); ring(g, x, y, z); g.set(x, y, z, "grass_block"); g.set(x, y - 1, z, "dirt");
        // 椅前一圈路面上孤立的半砖一并抹平
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { int u = x + a, v = z + b, n = 0; if (Math.max(Math.abs(a), Math.abs(b)) < 2 || g.h(u, v) != y + .5f || (g.occ(u, v) & G.ROAD) == 0) continue; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g.h(u + d[0], v + d[1]) > y) n++; if (n == 0) { g.set(u, y + 1, v, "air"); g.h[G.col(u, v)] = y; } }
        if (tree.equals("cherry")) Flora.broad(g, x, y, z, .72, "cherry_wood", Mix.of("cherry_leaves"), 1.18); else Flora.olive(g, x, y, z);
    }
    static void ring(G g, int x, int y, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a != 0 || b != 0) g.set(x + a, y + 1, z + b, "spruce_stairs[facing=" + (b < 0 ? "south" : b > 0 ? "north" : a < 0 ? "east" : "west") + "]"); }
    /** 花坛：砂岩边、花草满植；不足三格宽时整块作砂岩花台，花叶与盆花相间。 */
    static void bed(int x1, int z1, int x2, int z2, String flower) {
        int y = 0; for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) y = Math.max(y, g.hi(x, z)); boolean slim = x2 - x1 < 2 || z2 - z1 < 2;
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { level(x, z, y); boolean e = !slim && (x == x1 || x == x2 || z == z1 || z == z2); g.set(x, y + 1, z, slim || e ? TR : "grass_block"); if (slim) w.set(x, y + 2, z, (x + z) % 2 == 0 ? "flowering_azalea_leaves" : "potted_" + flower); else w.set(x, y + 2, z, e ? (x == x1 || x == x2) && (z == z1 || z == z2) ? flower.equals("cornflower") ? "azalea_leaves" : "flowering_azalea_leaves" : "potted_" + flower : "azalea_leaves"); }
    }
    static void level(int x, int z, int y) { for (int q = g.hi(x, z) + 1; q <= y; q++) g.set(x, q, z, "stone_bricks"); for (int q = y + 1; q <= y + 3; q++) g.set(x, q, z, "air"); g.h[G.col(x, z)] = y; g.mark(x, z, G.BUILD); }
    static void bench(int x, int z, String look) { Kit.bench(w, x - 1, at(x, z), z, 3, look, "spruce"); for (int a = -2; a <= 2; a++) g.mark(x + a, z, G.KEEP); }
    /** 山坡街与轨旁步道之间的三角绿地：大树、花丛与长椅。 */
    static void green() {
        int x = 131, z = -14; Flora.oak(g, x, g.hi(x, z), z, 1.15); for (int a = -6; a <= 6; a++) for (int b = -4; b <= 6; b++) { int px = x + a, pz = z + b; if (!free(px, pz)) continue; g.mark(px, pz, G.KEEP); double n = G.rnd(px, 3, pz, 41); if (n < .42 && g.get(px, at(px, pz), pz).isAir() && G.name(g.get(px, g.hi(px, pz), pz)).equals("grass_block")) g.set(px, at(px, pz), pz, "short_grass*4|oxeye_daisy*2|cornflower*1.5|pink_tulip*1.5|allium"); }
        for (int i = -1; i <= 2; i++) g.set(130 + i, at(130 + i, -9), -9, "air"); Kit.bench(w, 130, at(130, -9), -9, 2, "south", "spruce");
    }

    // ---------- 垂挂植物 ----------
    static void vines(int x1, int z1, int x2, int z2) {
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; String[] f = {"east", "west", "south", "north"};
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { if (!free(x, z)) continue; for (int i = 0; i < 4; i++) { int a = x + d[i][0], b = z + d[i][1], top = g.hi(a, b); if (top < g.hi(x, z) + 3) continue; String n = G.name(g.get(a, top - 1, b)); if (!n.contains("stone_brick") && !n.contains("andesite") && !n.contains("cobble") && !n.contains("sandstone")) continue; vine(g, x, z, top, f[i], .45); break; } }
    }
    /** 自墙顶 y 起沿 face 侧墙面垂下：上部花叶成簇，下接藤蔓。 */
    static void vine(G g, int x, int z, int y, String face, double dens) {
        double n = G.noise(x * .23, y * .1, z * .23, 611) * .5 + .5, r = G.rnd(x, y, z, 612); if (n * .7 + r * .3 > dens) return; int lo = g.hi(x, z) + 1, len = (int) Math.round((y - lo) * (.35 + .6 * G.rnd(x, 1, z, 613))), leaf = y - lo >= 4 && r < .5 ? 1 + (r < .2 ? 1 : 0) : 0;
        for (int i = 0; i <= len; i++) { int q = y - i; if (q < lo) break; if (!g.get(x, q, z).isAir()) { if (i == 0) continue; break; } g.set(x, q, z, i < leaf ? "~azalea_leaves*3|flowering_azalea_leaves*2" : "vine[" + face + "=true]"); }
    }
}
