package mod;

import java.util.*;
import lobby.*;
import net.minecraft.world.level.block.*;
import static mod.TransitKit.*;

/** 沿线设施：平交道口标志、信号灯与里程牌。均立在列车净空与路缘之外。 */
final class TransitLine {
    static Terrain t; static Spline r; static final List<int[]> used = new ArrayList<>();
    /** 各站停车中心的轨道序号。 */
    static final int[] STOP = new int[6];

    static void build(Terrain tt) {
        t = tt; r = Plan.rail(); used.clear(); double[][] c = {{33, 57.4}, {109.6, 91.9}, {158.7, -48}, {40, -131.1}, {-159.1, -14}, {-124.7, 98.9}}; for (int i = 0; i < 6; i++) STOP[i] = r.nearest(c[i][0], c[i][1]); crossings(); signals(); mileposts();
    }
    /** 某方向向量对应的正面朝向。 */
    static String face(double dx, double dz) { return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? "east" : "west" : dz > 0 ? "south" : "north"; }
    /** 可立设施的空地：不占道路、建筑与净空，地面与轨面相近。 */
    static boolean free(int x, int z, double deck) { if (Math.abs(x) <= 15 && z >= 44 && z <= 72) return false; /* 中轴台阶 */ int c = G.col(x, z); if ((g.occ(x, z) & (G.ROAD | G.BUILD | G.WATER | G.BRIDGE | G.TUNNEL | G.KEEP | G.PLAZA)) != 0 || t.railF.i[c] >= 0 && t.railF.dist[c] < 5 || t.walk[c] > 0) return false; int h = g.hi(x, z); if (h < deck - 2.2 || h > deck + 1.6) return false; for (int y = h + 1; y <= h + 6; y++) if (!g.air(x, y, z)) return false; for (int[] u : used) if (Math.abs(u[0] - x) + Math.abs(u[1] - z) < 8) return false; return !g.air(x, h, z); }

    // ---------- 平交道口 ----------
    static void crossings() {
        for (Plan.Road q : Plan.ROADS) { int last = -99; for (int k = 0; k < q.sp.n; k++) { int x = (int) Math.floor(q.sp.x[k]), z = (int) Math.floor(q.sp.z[k]), c = G.col(x, z), i = t.railF.i[c]; if (i < 0 || t.railF.dist[c] > .8 || Math.abs(q.sp.y[k] - r.y[i]) > 2 || k - last < 20) continue; last = k; cross(q.sp.x[k], q.sp.z[k], q.sp.dx[k], q.sp.dz[k], q.w / 2, r.y[i]); } }
        cross(0, r.z[r.nearest(0, 58)], 0, 1, 13, 75); cross(160.3, -33.5, 1, 0, 1.5, 80); // 中轴台阶与山丘站过轨步道
    }
    /** 道路两个来向各立一座标志，优先放在行人右手边路缘外。 */
    static void cross(double cx, double cz, double dx, double dz, double hw, double deck) {
        for (int s = -1; s <= 1; s += 2) { double ux = dx * s, uz = dz * s, best = 1e9; int[] at = null; for (int lr = 1; lr >= -1 && at == null; lr -= 2) for (int x = (int) cx - 24; x <= cx + 24; x++) for (int z = (int) cz - 14; z <= cz + 14; z++) { if (!free(x, z, deck)) continue; double a = (x + .5 - cx) * ux + (z + .5 - cz) * uz, b = lr * (-(x + .5 - cx) * uz + (z + .5 - cz) * ux); if (a > -4.2 || a < -10 || b < hw + .4 || b > hw + 6) continue; double v = Math.abs(a + 5.5) + 1.4 * (b - hw); if (v < best) { best = v; at = new int[]{x, z}; } }
            if (at != null) post(at[0], at[1], face(-ux, -uz)); }
    }
    static void post(int x, int z, String f) {
        int h = g.hi(x, z); used.add(new int[]{x, z}); g.mark(x, z, G.BUILD); Pen p = Pen.site(g, x, h, z, f); p.set(0, 0, 0, "polished_andesite"); p.set(0, 1, 0, "polished_blackstone"); p.set(0, 2, 0, WHITE); p.set(0, 3, 0, "red_concrete"); p.set(0, 4, 0, WHITE); p.set(0, 5, 0, "red_stained_glass"); p.set(0, 6, 0, INK + "_slab[type=bottom]");
        for (Pen q : new Pen[]{p, p.turn(2)}) { if (q.air(0, 5, 1)) Txt.banner(q, 0, 5, 1, "south", "white", "cross:red", "border:white"); if (q.air(0, 2, 1)) plate(q, 0, 2, 1, "平交道口", "小心列车", "请左右观望"); } for (int s = -1; s <= 1; s += 2) if (p.air(s, 5, 0) && p.air(s, 4, 0)) { p.set(s, 5, 0, "dark_oak_fence"); p.set(s, 4, 0, LAMP + "[hanging=true]"); }
    }

    // ---------- 信号灯与里程牌 ----------
    static int[] find(int k, int side, int span) { for (int a = 0; a <= span; a++) for (int s = -1; s <= 1; s += 2) { int i = Math.floorMod(k + a * s * 2, r.n); if (t.railKind[i] == 1 || t.railKind[i] == 2) continue; for (double o = 5.4; o <= 6.6; o += .6) { int x = (int) Math.floor(r.x[i] - r.dz[i] * side * o), z = (int) Math.floor(r.z[i] + r.dx[i] * side * o); if (free(x, z, r.y[i])) return new int[]{x, z, i}; } } return null; }
    /** 每站进站方向前方一座色灯信号机，显示绿灯。 */
    static void signals() {
        for (int n = 0; n < 6; n++) { int[] q = find(STOP[n] - 70, 1, 22); if (q == null) q = find(STOP[n] - 70, -1, 22); if (q == null) continue; used.add(q); int h = g.hi(q[0], q[1]); g.mark(q[0], q[1], G.BUILD); Pen p = Pen.site(g, q[0], h, q[1], face(-r.dx[q[2]], -r.dz[q[2]])); p.set(0, 0, 0, "polished_andesite"); p.set(0, 1, 0, INK); p.set(0, 2, 0, INK + "_wall"); p.set(0, 3, 0, INK + "_wall"); p.set(0, 4, 0, "verdant_froglight"); p.set(0, 5, 0, "red_stained_glass"); p.set(0, 6, 0, INK + "_slab[type=bottom]"); for (int s = -1; s <= 1; s += 2) for (int y = 4; y <= 5; y++) p.setIfAir(s, y, 0, "dark_oak_trapdoor[facing=" + (s < 0 ? "west" : "east") + ",open=true]"); }
    }
    static int nextStop(int k) { int b = 0, m = 1 << 30; for (int i = 0; i < 6; i++) { int d = Math.floorMod(STOP[i] - k, r.n); if (d < m) { m = d; b = i; } } return b; }
    static void mileposts() {
        for (int m = 100; m < 1000; m += 180) { int[] q = find(STOP[0] + m * 2, -1, 40); if (q == null) q = find(STOP[0] + m * 2, 1, 40); if (q == null) continue; used.add(q); int h = g.hi(q[0], q[1]), km = Math.floorMod(q[2] - STOP[0], r.n) / 2, n = nextStop(q[2]); g.mark(q[0], q[1], G.BUILD); double tx = r.x[q[2]] - q[0] - .5, tz = r.z[q[2]] - q[1] - .5; Pen p = Pen.site(g, q[0], h, q[1], face(tx, tz)); p.set(0, 0, 0, "polished_andesite"); p.set(0, 1, 0, WHITE); p.set(0, 2, 0, WHITE); p.set(0, 3, 0, BLUE); p.set(0, 4, 0, CU + "_slab[type=bottom]"); plate(p, 0, 2, 1, "环线里程", km + " 米", "下一站", NAME[n]); plate(p.turn(2), 0, 2, 1, "环线里程", km + " 米", "下一站", NAME[n]); }
    }
    /** 修去列车净空（中心线两侧 3.6 格、轨面以上 6 格）内的枝叶与花草。 */
    static void trim(G g, Terrain t) {
        Line l = new Line(t, 33, 57.4, 1); for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) { int c = G.col(x, z); if (t.railF.i[c] < 0 || t.railF.dist[c] > 4.4 || l.clear(x, z)) continue; double k = l.deck(x, z); int y = (int) Math.floor(k) + 1; for (int q = y; q < k + 7; q++) { Block b = g.get(x, q, z).getBlock(); if (!(b instanceof LeavesBlock || b instanceof VegetationBlock)) continue; g.set(x, q, z, G.AIR); if (q == y && b instanceof DoublePlantBlock && g.get(x, q - 1, z).getBlock() == b) g.set(x, q - 1, z, G.AIR); } }
    }
}
