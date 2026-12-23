package mod;

import java.util.*;
import lobby.*;
import net.minecraft.world.level.block.*;
import static mod.TransitKit.*;

/** 沿线设施：平交道口标志、信号灯与高架桥栏。标志与信号灯立在列车净空与路缘之外。 */
final class TransitLine {
    static Terrain t; static Spline r; static final List<int[]> used = new ArrayList<>();
    /** 各站停车中心的轨道序号。 */
    static final int[] STOP = new int[6];

    static void build(Terrain tt) {
        t = tt; r = Plan.rail(); used.clear(); double[][] c = {{33, 57.4}, {109.6, 91.9}, {158.7, -48}, {40, -131.1}, {-159.1, -14}, {-124.7, 98.9}}; for (int i = 0; i < 6; i++) STOP[i] = r.nearest(c[i][0], c[i][1]); crossings(); signals(); rails();
    }
    /** 某方向向量对应的正面朝向。 */
    static String face(double dx, double dz) { return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? "east" : "west" : dz > 0 ? "south" : "north"; }
    /** 可立设施的空地：不占道路、建筑与净空，地面与轨面相近。 */
    static boolean free(int x, int z, double deck) { if (Math.abs(x) <= 15 && z >= 44 && z <= 72) return false; /* 中轴台阶 */ int c = G.col(x, z); if ((g.occ(x, z) & (G.ROAD | G.BUILD | G.WATER | G.BRIDGE | G.TUNNEL | G.KEEP | G.PLAZA)) != 0 || t.railF.i[c] >= 0 && t.railF.dist[c] < 5 || t.walk[c] > 0) return false; int h = g.hi(x, z); if (h < deck - 2.2 || h > deck + 1.6) return false; for (int y = h + 1; y <= h + 6; y++) if (!g.air(x, y, z)) return false; for (int[] u : used) if (Math.abs(u[0] - x) + Math.abs(u[1] - z) < 8) return false; return !g.air(x, h, z); }

    // ---------- 平交道口 ----------
    /** 可立标志的空地，且四邻都不是路面。 */
    static boolean apart(int[] q, double deck) { for (int[] d : D4) if (road(q[0] + d[0], q[1] + d[1])) return false; return free(q[0], q[1], deck); }
    static void crossings() {
        for (Plan.Road q : Plan.ROADS) { int last = -99; for (int k = 0; k < q.sp.n; k++) { int x = (int) Math.floor(q.sp.x[k]), z = (int) Math.floor(q.sp.z[k]), c = G.col(x, z), i = t.railF.i[c]; if (i < 0 || t.railF.dist[c] > .8 || Math.abs(q.sp.y[k] - r.y[i]) > 2 || k - last < 20) continue; last = k; cross(q.sp.x[k], q.sp.z[k], q.sp.dx[k], q.sp.dz[k], q.w / 2, r.y[i]); } }
        cross(0, r.z[r.nearest(0, 58)], 0, 1, 13, 75); cross(160.3, -33.5, 1, 0, 1.5, 80); cross(168.5, -4.8, 1, 0, 1.4, 79); // 中轴台阶、山丘站与葡萄园过轨步道
    }
    /** 道路两个来向各立一座标志，优先放在行人右手边，两座关于道口中心对称；地形不许可时各自就近。 */
    static void cross(double cx, double cz, double dx, double dz, double hw, double deck) {
        double top = 1e9; int[][] two = null; for (int lr = 1; lr >= -1 && two == null; lr -= 2) for (double a = 4.6; a <= 9.6; a += .5) for (double b = hw + 1.2; b <= hw + 4.2; b += .5) { double v = Math.abs(a - 5.6) + 1.4 * (b - hw); if (v >= top) continue; int[][] q = new int[2][]; for (int k = 0; k < 2; k++) { double ux = k == 0 ? dx : -dx, uz = k == 0 ? dz : -dz; q[k] = new int[]{(int) Math.floor(cx - ux * a - uz * b * lr), (int) Math.floor(cz - uz * a + ux * b * lr)}; } if (apart(q[0], deck) && apart(q[1], deck)) { top = v; two = q; } }
        if (two != null) { post(two[0][0], two[0][1], face(-dx, -dz)); post(two[1][0], two[1][1], face(dx, dz)); return; }
        for (int s = -1; s <= 1; s += 2) { double ux = dx * s, uz = dz * s, best = 1e9; int[] at = null; for (int lr = 1; lr >= -1 && at == null; lr -= 2) for (int x = (int) cx - 24; x <= cx + 24; x++) for (int z = (int) cz - 14; z <= cz + 14; z++) { if (!apart(new int[]{x, z}, deck)) continue; double a = (x + .5 - cx) * ux + (z + .5 - cz) * uz, b = lr * (-(x + .5 - cx) * uz + (z + .5 - cz) * ux); if (a > -4.2 || a < -10 || b < hw + .4 || b > hw + 6) continue; double v = Math.abs(a + 5.5) + 1.4 * (b - hw); if (v < best) { best = v; at = new int[]{x, z}; } }
            if (at != null) post(at[0], at[1], face(-ux, -uz)); }
    }
    static void post(int x, int z, String f) {
        int h = g.hi(x, z); used.add(new int[]{x, z}); g.mark(x, z, G.BUILD); Pen p = Pen.site(g, x, h, z, f); p.set(0, 0, 0, "polished_andesite"); p.set(0, 1, 0, "polished_blackstone"); p.set(0, 2, 0, WHITE); p.set(0, 3, 0, "red_concrete"); p.set(0, 4, 0, WHITE); p.set(0, 5, 0, "red_stained_glass"); p.set(0, 6, 0, INK + "_slab[type=bottom]");
        for (Pen q : new Pen[]{p, p.turn(2)}) if (q.air(0, 5, 1)) Txt.banner(q, 0, 5, 1, "south", "white", "cross:red", "border:white"); for (int s = -1; s <= 1; s += 2) if (p.air(s, 5, 0) && p.air(s, 4, 0)) { p.set(s, 5, 0, "dark_oak_fence"); p.set(s, 4, 0, LAMP + "[hanging=true]"); }
    }

    // ---------- 信号灯 ----------
    static int[] find(int k, int side, int span) { for (int a = 0; a <= span; a++) for (int s = -1; s <= 1; s += 2) { int i = Math.floorMod(k + a * s * 2, r.n); if (t.railKind[i] == 1 || t.railKind[i] == 2) continue; for (double o = 5.4; o <= 6.6; o += .6) { int x = (int) Math.floor(r.x[i] - r.dz[i] * side * o), z = (int) Math.floor(r.z[i] + r.dx[i] * side * o); if (free(x, z, r.y[i])) return new int[]{x, z, i}; } } return null; }
    /** 每站进站方向前方一座色灯信号机：黑色灯箱镶白边，上红下绿，绿灯亮。 */
    static void signals() {
        for (int n = 0; n < 6; n++) { int[] q = find(STOP[n] - 70, 1, 22); if (q == null) q = find(STOP[n] - 70, -1, 22); if (q == null) continue; used.add(q); int h = g.hi(q[0], q[1]); g.mark(q[0], q[1], G.BUILD); Pen p = Pen.site(g, q[0], h, q[1], face(-r.dx[q[2]], -r.dz[q[2]])); p.set(0, 0, 0, "polished_andesite"); p.fill(0, 1, 0, 0, 3, 0, INK + "_wall"); p.fill(0, 4, 0, 0, 5, 0, "black_concrete"); lens(p, 5, .95, 1.95, WHITE, false); lens(p, 5, .85, 1.85, "black_concrete", false); lens(p, 4.5, .5, .5, "lime_concrete", true); lens(p, 5.5, .5, .5, "red_nether_bricks", false); }
    }
    /** 灯箱正面的一片：中心高 y、宽 w、高 h；方形的每隔 22.5° 叠一片成圆灯，lit 为亮灯。 */
    static void lens(Pen p, double y, double w, double h, String b, boolean lit) {
        int nx = p.wx(0, 1) - p.wx(0, 0), nz = p.wz(0, 1) - p.wz(0, 0); double out = w == h ? .55 : w > .9 ? .51 : .53, yaw = switch (p.dir("south")) { case "south" -> 0; case "west" -> -90; case "north" -> 180; default -> 90; };
        for (int k = 0; k < (w == h ? 4 : 1); k++) Txt.block(g, "lobby_signal", p.ox + .5 + nx * out, p.oy + y, p.oz + .5 + nz * out, w, h, .02 + k * .002, yaw, k * 22.5, b, lit ? "brightness:{sky:15,block:15}," : "");
    }

    // ---------- 桥栏 ----------
    /** 高架桥跨过道路的桥段两侧补齐桥栏；站台敞开的一侧与平交道口除外。 */
    static void rails() {
        for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) { int c = G.col(x, z), i = t.railF.i[c]; if (i < 0 || t.railKind[i] != 1 || t.railF.dist[c] <= 2.75 || t.railF.dist[c] > 3.6 || OPEN.contains(c)) continue; double k = Math.round(r.y[i] * 2) / 2.0; int y = (int) Math.floor(k), v = k > y ? y + 2 : y + 1; if (!g.air(x, v, z) || g.air(x, y, z) || level(x, z, r.y[i])) continue; if (k > y) g.set(x, y + 1, z, "stone_bricks"); g.set(x, v, z, "stone_brick_wall"); }
        link();
    }
    /** 桥栏在斜向处断开的地方补一到两格，使整条栏杆连成一线；取最贴近栏杆线、不侵入轨道一侧的走法。 */
    static void link() {
        List<int[]> l = new ArrayList<>(); int[][] step = {{1, 1}, {1, -1}, {2, 1}, {2, -1}, {1, 2}, {1, -2}};
        for (int x = G.X0 + 2; x < G.X1 - 1; x++) for (int z = G.Z0 + 2; z < G.Z1 - 1; z++) { int v = bar(x, z); if (v < 0) continue; for (int[] d : step) {
            int w = bar(x + d[0], z + d[1]), s = Integer.signum(d[1]), n = Math.abs(d[1]), m = d[0] + n; if (w < 0 || Math.abs(w - v) > 1) continue; boolean on = false; for (int a = 0; a <= d[0]; a++) for (int b = 0; b <= n; b++) on |= a + b > 0 && a + b < m && bar(x + a, z + b * s) >= 0; if (on) continue;
            double best = 1e9; int[][] way = null; for (int p = 0; p < m; p++) { int[][] q = new int[m - 1][]; double c = 0; for (int k = 1; k < m; k++) { int one = k > p ? 1 : 0, two = k - one, a = x + (n == 1 ? two : one), b = z + s * (n == 1 ? one : two); double o = t.railF.dist[G.col(a, b)]; c += o <= 2.75 ? 9 : Math.abs(o - 3.2); q[k - 1] = new int[]{a, b, Math.min(v, w), Math.max(v, w)}; } if (c < best) { best = c; way = q; } } l.addAll(List.of(way)); } }
        for (int[] q : l) { if (OPEN.contains(G.col(q[0], q[1])) || !g.air(q[0], q[3], q[1])) continue; for (int y = q[2] - 1; y < q[3]; y++) if (!g.get(q[0], y, q[1]).isSolidRender()) g.set(q[0], y, q[1], "stone_bricks"); g.set(q[0], q[3], q[1], "stone_brick_wall"); }
    }
    /** 该格桥栏所在的高度，没有桥栏时为 -1。 */
    static int bar(int x, int z) { int c = G.col(x, z), i = t.railF.i[c]; if (i < 0 || t.railKind[i] != 1 || t.railF.dist[c] <= 2.75 || t.railF.dist[c] > 3.6) return -1; double k = Math.round(r.y[i] * 2) / 2.0; int y = (int) Math.floor(k), v = k > y ? y + 2 : y + 1; return g.get(x, v, z).is(Blocks.STONE_BRICK_WALL) ? v : -1; }
    /** 该格是否有与轨面同高的道路。 */
    static boolean level(int x, int z, double deck) { int c = G.col(x, z); for (int q = 0; q < Plan.ROADS.length; q++) { Plan.Road w = Plan.ROADS[q]; int k = t.roadF[q].i[c]; if (k >= 0 && t.roadF[q].dist[c] < w.w / 2 + 1 && Math.abs(w.sp.y[k] - deck) < 2) return true; } return false; }
    /** 修去列车净空（中心线两侧 3.6 格、轨面以上 6 格）内的枝叶与花草。 */
    static void trim(G g, Terrain t) {
        Line l = new Line(t, 33, 57.4, 1); for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) { int c = G.col(x, z); if (t.railF.i[c] < 0 || t.railF.dist[c] > 4.4 || l.clear(x, z)) continue; double k = l.deck(x, z); int y = (int) Math.floor(k) + 1; for (int q = y; q < k + 7; q++) { Block b = g.get(x, q, z).getBlock(); if (!(b instanceof LeavesBlock || b instanceof VegetationBlock)) continue; g.set(x, q, z, G.AIR); if (q == y && b instanceof DoublePlantBlock && g.get(x, q - 1, z).getBlock() == b) g.set(x, q - 1, z, G.AIR); } }
    }
}
