package mod;

import lobby.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 城区绿化：台地花园（野餐草坪、草地棋盘、薰衣草坡）、庭荫树与花带、墙根花草，以及道路照明补点。 */
public final class Green {
    static G g; static Terrain t; static Pen w; static final int N = G.SX * G.SZ;
    static float[] road, build, rail, keep;

    public static void build(G gg, Terrain tt) {
        g = gg; t = tt; w = new Pen(g, 0, 0, 0); picnic(); chess(); lavender();
        road = dist(G.ROAD | G.PLAZA); build = dist(G.BUILD); rail = dist(G.RAIL); keep = dist(G.KEEP); trees(); cover(); light();
    }
    /** 到最近一格指定占用的距离（倒角近似）。 */
    static float[] dist(int bits) {
        float[] d = new float[N]; for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) d[G.col(x, z)] = (g.occ(x, z) & bits) != 0 ? 0 : 99; for (int s = 0; s < 2; s++) for (int i = 0; i < G.SZ; i++) for (int j = 0; j < G.SX; j++) { int q = s == 0 ? 1 : -1, x = s == 0 ? G.X0 + j : G.X1 - j, z = s == 0 ? G.Z0 + i : G.Z1 - i, c = G.col(x, z); float v = d[c]; if (G.in(x - q, z)) v = Math.min(v, d[G.col(x - q, z)] + 1); if (G.in(x, z - q)) v = Math.min(v, d[G.col(x, z - q)] + 1); if (G.in(x - q, z - q)) v = Math.min(v, d[G.col(x - q, z - q)] + 1.41f); if (G.in(x + q, z - q)) v = Math.min(v, d[G.col(x + q, z - q)] + 1.41f); d[c] = v; } return d;
    }
    static boolean soil(int x, int z) { int y = g.hi(x, z); String n = G.name(g.get(x, y, z)); return (n.equals("grass_block") || n.equals("moss_block") || n.equals("dirt")) && open(x, y + 1, z); }
    static boolean open(int x, int y, int z) { if (g.air(x, y, z)) return true; String n = G.name(g.get(x, y, z)); return n.equals("short_grass") || n.equals("tall_grass") || n.equals("fern"); }
    static boolean city(int x, int z) { return G.in(x, z) && t.wild[G.col(x, z)] < .5 && t.coast[G.col(x, z)] > 3; }
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }

    // ---------- 台地花园 ----------
    /** 西台地：四周花木、中央留空的野餐草坪，园路连接中轴与河岸步道。 */
    static void picnic() {
        int Y = 71; Trail.lay(g, 3.4, Trail.TOWN, null, new double[][]{{-13, 95.5, Y}, {-24, 97.5, Y}, {-36, 99, Y}, {-47, 98.5, Y}, {-54, 97.5, 71}, {-62, 97, 71.5}});
        int[][] tr = {{-48, 80, 0}, {-39, 78, 1}, {-22, 80, 0}, {-49, 89, 2}, {-20, 103, 1}, {-31, 104, 3}, {-44, 104, 2}}; for (int[] q : tr) { int y = g.hi(q[0], q[1]); switch (q[2]) { case 0 -> Flora.cherry(g, q[0], y, q[1], 1); case 1 -> Flora.olive(g, q[0], y, q[1]); case 2 -> Flora.umbrella(g, q[0], y, q[1], 9); default -> Flora.oak(g, q[0], y, q[1], .95); } }
        rug(-42, 84, "red_carpet", "white_carpet"); rug(-28, 81, "blue_carpet", "white_carpet"); rug(-23, 91, "green_carpet", "yellow_carpet"); Kit.parasol(w, -40, Y + 1, 86, 3, 2, "red", "white"); Kit.parasol(w, -26, Y + 1, 83, 3, 2, "light_blue", "white");
        for (int x = -52; x <= -17; x++) for (int z = 77; z <= 104; z++) g.mark(x, z, (x < -46 || z < 80) ? 0 : G.KEEP); Kit.bench(w, -36, Y + 1, 102, 3, "north", "spruce"); Kit.bench(w, -26, Y + 1, 101, 3, "north", "spruce"); for (int[] q : new int[][]{{-18, 98}, {-31, 101}, {-42, 101}, {-50, 100}, {-45, 83}, {-30, 78}}) if (g.air(q[0], Y + 1, q[1])) Kit.lamp(w, q[0], Y + 1, q[1], 2);
        Txt.stand(w, -16, Y + 1, 98, "east", "spruce", "yellow", true, "野餐草坪", "← 河岸步道"); Meta.add("poi", "野餐草坪", -34.5, Y + 1, 90.5, 180, "中央约 26×16 格空草坪，可作节庆副场地");
    }
    static void rug(int x, int z, String a, String b) { for (int i = 0; i < 4; i++) for (int k = 0; k < 3; k++) if (g.air(x + i, 72, z + k)) put(x + i, 72, z + k, (i + k) % 2 == 0 ? a : b); put(x + 1, 72, z + 1, "cake"); put(x + 3, 72, z - 1, "barrel[facing=up]"); }

    /** 东台地：草石相间的大棋盘。 */
    static void chess() {
        int Y = 71, X = 23, Z = 80; Trail.lay(g, 3.4, Trail.TOWN, null, new double[][]{{13, 91.5, Y}, {18, 91.5, Y}, {21.5, 91.5, Y}});
        for (int x = X - 1; x <= X + 24; x++) for (int z = Z - 1; z <= Z + 24; z++) { boolean e = x < X || z < Z || x > X + 23 || z > Z + 23; for (int y = Y + 1; y < Y + 7; y++) if (!g.air(x, y, z)) put(x, y, z, "air"); int a = Math.floorDiv(x - X, 3), b = Math.floorDiv(z - Z, 3); put(x, Y, z, e ? "cut_sandstone" : (a + b) % 2 == 0 ? "~smooth_sandstone*3|calcite" : "moss_block"); g.h[G.col(x, z)] = Y; g.mark(x, z, G.KEEP); }
        // 残局布置：白子居南、黑子居北
        String[] n = {"..k..r..", "pp...p.p", "..n..q..", "...p....", "..P.P...", ".B...N..", "PP...P.P", "..R..RK."}; for (int b = 0; b < 8; b++) for (int a = 0; a < 8; a++) { char c = n[b].charAt(a); if (c != '.') piece(X + a * 3 + 1, Y + 1, Z + b * 3 + 1, Character.toUpperCase(c), Character.isUpperCase(c)); }
        for (int[] q : new int[][]{{20, 88}, {20, 95}, {50, 79}, {50, 104}, {21, 105}, {21, 78}}) if (g.air(q[0], g.hi(q[0], q[1]) + 1, q[1])) Kit.lamp(w, q[0], g.hi(q[0], q[1]) + 1, q[1], 2); Kit.bench(w, 32, Y + 1, 105, 3, "north", "spruce"); Kit.bench(w, 50, Y + 1, 90, 3, "west", "spruce"); Txt.stand(w, 19, Y + 1, 94, "west", "spruce", "yellow", true, "草地棋盘", "站上格子", "当一枚棋子"); Meta.add("game", "草地棋盘", 21.5, Y + 1, 91.5, -90, "8×8 格，每格 3×3 方块");
    }
    static void piece(int x, int y, int z, char c, boolean white) {
        String m = white ? "smooth_quartz" : "polished_blackstone", s = white ? "smooth_quartz_stairs" : "polished_blackstone_stairs", l = white ? "diorite_wall" : "polished_blackstone_wall", b = white ? "smooth_quartz_slab" : "polished_blackstone_slab", o = white ? "chiseled_quartz_block" : "chiseled_polished_blackstone", f = white ? "north" : "south", r = white ? "south" : "north";
        String[] q = switch (c) { case 'P' -> new String[]{l, m}; case 'R' -> new String[]{m, l, o, b}; case 'N' -> new String[]{m, s + "[facing=" + r + "]", s + "[facing=" + r + ",half=top]"}; case 'B' -> new String[]{m, l, l, m, "end_rod[facing=up]"}; case 'Q' -> new String[]{o, l, l, m, "gold_block"}; default -> new String[]{o, m, l, l, o, "gold_block", "lightning_rod[facing=up]"}; }; for (int i = 0; i < q.length; i++) put(x, y + i, z, q[i]);
    }

    /** 东侧低台地：成行的薰衣草与橄榄。 */
    static void lavender() {
        int Y = 67; Trail.lay(g, 2, Trail.WILD, null, new double[][]{{82, 109.5, Y}, {82, 105, Y}, {82, 101, Y}}); Spline p = Trail.lay(g, 3, Trail.WILD, null, new double[][]{{82, 102, Y}, {78, 98, Y}, {71, 95, Y}, {69.5, 89, Y}, {74, 84, Y}, {82, 83, Y}, {87.5, 85.5, Y}, {88.5, 90, Y}}); Spline.Field f = p.field(40);
        for (int x = 55; x <= 93; x++) for (int z = 77; z <= 107; z++) { int c = G.col(x, z); if (g.hi(x, z) != Y || g.occ(x, z) != 0 && (g.occ(x, z) & ~(G.PAD | G.SOFT)) != 0 || !soil(x, z) || f.i[c] < 0) continue; boolean edge = false; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(g.hi(x + a, z + b) - Y) > 1 || (g.occ(x + a, z + b) & (G.BUILD | G.RAIL)) != 0) edge = true; g.mark(x, z, G.KEEP); if (edge) continue; int k = (int) Math.floor((f.dist[c] - 2) % 4); if (k == 3 || f.dist[c] < 2.6) { if (f.dist[c] >= 2.6) put(x, Y, z, "~coarse_dirt*2|packed_mud*2|rooted_dirt"); continue; } put(x, Y, z, "moss_block"); put(x, Y + 1, z, G.rnd(x, 1, z, 71) < .94 ? "allium" : "short_grass"); }
        for (int[] q : new int[][]{{58, 80}, {72, 102}, {76, 91}, {58, 94}}) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { put(q[0] + a, Y + 1, q[1] + b, "air"); put(q[0] + a, Y, q[1] + b, "grass_block"); } Flora.olive(g, q[0], Y, q[1]); } Trail.lamps(g, p, 2.2, 10, 2); Txt.stand(w, 84, Y + 1, 102, "south", "spruce", "yellow", true, "薰衣草坡", "小径通往", "港湾站"); Meta.add("poi", "薰衣草坡", 71.5, Y + 1, 95.5, -120, "拍照点");
    }

    // ---------- 庭荫树 ----------
    static void trees() {
        List<int[]> p = new ArrayList<>(); for (int z = -140; z <= 125; z++) for (int x = -175; x <= 205; x++) { if (!city(x, z)) continue; int c = G.col(x, z); if (road[c] < 3 || build[c] < 4 || rail[c] < 6.5 || keep[c] < 3 || !soil(x, z)) continue; p.add(new int[]{x, z, G.hash(x, 11, z, 72)}); } p.sort(Comparator.comparingInt(a -> a[2])); List<int[]> put = new ArrayList<>();
        for (int[] q : p) { int x = q[0], z = q[1], c = G.col(x, z), y = g.hi(x, z); double grove = G.noise(x * .035, z * .035, 73), gap = grove > .12 ? 6.2 : grove > -.15 ? 9 : 15; boolean ok = true; for (int[] o : put) if (Math.hypot(o[0] - x, o[1] - z) < gap) { ok = false; break; } for (int k = 1; ok && k < 9; k++) if (!open(x, y + k, z)) ok = false; if (!ok) continue; for (int a = -1; a <= 1 && ok; a++) for (int b = -1; b <= 1; b++) if (Math.abs(g.hi(x + a, z + b) - y) > 1) ok = false; if (!ok) continue;
            put.add(q); double r = G.rnd(x, 12, z, 74); double near = Math.min(build[c], road[c] + 1); boolean river = t.riverF.dist[c] < 22, coast = z > 104; if (near < 5) { if (r < .45) Flora.cypress(g, x, y, z, 8 + (int) (r * 10)); else Flora.olive(g, x, y, z); } else if (coast) Flora.palm(g, x, y, z, 8 + (int) (r * 4)); else if (river && r < .5) Flora.birch(g, x, y, z, 7 + (int) (r * 5)); else if (r < .24) Flora.cherry(g, x, y, z, .85 + r); else if (r < .5) Flora.olive(g, x, y, z); else if (r < .74) Flora.oak(g, x, y, z, .75 + r * .35); else if (r < .88) Flora.umbrella(g, x, y, z, 8 + (int) (r * 3)); else Flora.cypress(g, x, y, z, 10); }
        System.err.println("  城区新植树木 " + put.size());
    }
    // ---------- 花草 ----------
    static final String[] DRIFT = {"~poppy*2|oxeye_daisy*2|short_grass*2", "~cornflower*3|azure_bluet*2|short_grass*2", "~allium*2|pink_tulip*2|short_grass*2", "~white_tulip*2|oxeye_daisy|lily_of_the_valley*2|short_grass*2", "~orange_tulip*2|dandelion|short_grass*2"};
    static void cover() {
        for (int z = -150; z <= 125; z++) for (int x = -175; x <= 210; x++) { if (!city(x, z)) continue; int c = G.col(x, z), y = g.hi(x, z) + 1; if (g.occ(x, z) != 0 && (g.occ(x, z) & ~(G.PAD | G.SOFT)) != 0 || !soil(x, z) || !g.air(x, y, z)) continue; double r = G.rnd(x, 13, z, 75), dr = G.noise(x * .075, z * .075, 76), b = build[c]; int k = Math.floorMod((int) Math.floor((G.noise(x * .021, z * .021, 77) + 1) * 5.5), DRIFT.length);
            if (b >= 1 && b < 1.5 && r < .42) put(x, y, z, r < .12 ? "azalea" : r < .2 ? "flowering_azalea" : DRIFT[k]); else if (dr > .3 && r < .62) put(x, y, z, DRIFT[k]); else if (dr < -.34 && r < .5) put(x, y, z, "~pink_petals[flower_amount=3]|wildflowers[flower_amount=4]*2"); else if (r < .12) put(x, y, z, "short_grass"); else if (r < .128 && road[c] > 3 && b > 3 && keep[c] > 2) Flora.bush(g, x, y - 1, z, 1.3 + r * 4, Mix.of("~azalea_leaves*3|flowering_azalea_leaves*2")); }
    }

    // ---------- 照明补点 ----------
    /** 逐段检查道路亮度，在暗处路缘外补庭院灯。 */
    static void light() {
        Map<Long, List<int[]>> cell = new HashMap<>(); int n = 0, dark = 0; for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) { if (road[G.col(x, z)] > 14) continue; int h = g.hi(x, z); for (int y = h - 2; y < h + 14; y++) { BlockState s = g.get(x, y, z); int e = s.getLightEmission(); if (e >= 10) cell.computeIfAbsent(key(x, z), q -> new ArrayList<>()).add(new int[]{x, y, z, e}); } }
        List<int[]> p = new ArrayList<>(); for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) if ((g.occ(x, z) & G.ROAD) != 0) p.add(new int[]{x, z, G.hash(x, 14, z, 78)}); p.sort(Comparator.comparingInt(a -> a[2]));
        for (int[] q : p) { int x = q[0], z = q[1], y = g.hi(x, z) + 1; if (lit(cell, x, y, z) >= 4) continue; int[] best = null; double bd = 1e9; for (int a = -7; a <= 7; a++) for (int b = -7; b <= 7; b++) { int u = x + a, v = z + b; if (!G.in(u, v)) continue; float rd = road[G.col(u, v)]; if (rd < 1 || rd > 2.5 || (g.occ(u, v) & (G.ROAD | G.BUILD | G.RAIL | G.WATER | G.PLAZA | G.BRIDGE | G.TUNNEL)) != 0 || build[G.col(u, v)] < 2) continue; int hy = g.hi(u, v); if (Math.abs(hy + 1 - y) > 2) continue; boolean ok = true; for (int k = 1; k <= 4 && ok; k++) ok = open(u, hy + k, v); if (!ok) continue; double d = Math.hypot(a, b) + Math.abs(rd - 1.4); if (d < bd) { bd = d; best = new int[]{u, hy + 1, v}; } }
            if (best == null) { dark++; continue; } for (int k = 0; k < 4; k++) if (!g.air(best[0], best[1] + k, best[2])) put(best[0], best[1] + k, best[2], "air"); Kit.lamp(w, best[0], best[1], best[2], 2); g.mark(best[0], best[2], G.KEEP); cell.computeIfAbsent(key(best[0], best[2]), k -> new ArrayList<>()).add(new int[]{best[0], best[1] + 2, best[2], 15}); n++; }
        System.err.println("  道路补灯 " + n + " 盏，仍偏暗且无处立灯的路面 " + dark + " 格");
    }
    static long key(int x, int z) { return (long) (x >> 4) << 32 | (z >> 4) & 0xffffffffL; }
    static int lit(Map<Long, List<int[]>> c, int x, int y, int z) { int b = 0; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { List<int[]> l = c.get(key(x + i * 16, z + j * 16)); if (l != null) for (int[] e : l) b = Math.max(b, e[3] - Math.abs(e[0] - x) - Math.abs(e[1] - y) - Math.abs(e[2] - z)); } return b; }
}
