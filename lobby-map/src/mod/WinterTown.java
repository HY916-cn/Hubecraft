package mod;

import java.util.*;
import lobby.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 小镇冬季布置：拐杖糖花门、门前小树、雪人、行道树彩灯。 */
final class WinterTown {
    static G g; static Pen w; static int arch, men, small, sapling;
    static void build(G gg) {
        g = gg; w = new Pen(g, 0, 0, 0); for (Object[] r : new Object[][]{{"market", 24, 56}, {"upper", 30, 60}, {"promenade", 60, 84}, {"river", 40, 80}, {"garden", 104, 100}, {"west", 30, 90}}) gates((String) r[0], (int) r[1], (int) r[2]);
        doors(); fairy(); for (int[] s : new int[][]{{72, -62, 45}, {56, 44, 0}}) snowman(s[0], s[1], s[2]); minis(); System.err.printf("  冬日装饰：花门 %d，大雪人 %d，小雪人 %d，门前小树 %d%n", arch, men, small, sapling);
    }
    static Plan.Road road(String id) { for (Plan.Road r : Plan.ROADS) if (r.id.equals(id)) return r; throw new IllegalArgumentException(id); }
    static boolean solid(int x, int y, int z) { return g.get(x, y, z).isSolidRender(); }

    // ---------- 拐杖糖花门 ----------
    /** 沿路每隔一段搭一座花门：立柱落在路缘以外，外侧三格内没有岔路与台阶口，上空留空；桥上、导视牌前、灯柱旁以及建筑与摆设的位置不搭。单位为半格采样点。 */
    static void gates(String id, int from, int gap) {
        Plan.Road r = road(id); Spline s = r.sp; double h = Math.floor(r.w / 2) + 1; int last = -gap; for (int k = from; k < s.n - 16; k += 2) { if (k - last < gap || on(s, k, 0, G.BRIDGE) || WinterGuide.near((int) s.x[k], (int) s.z[k], 14)) continue; int y = (int) Math.floor(s.y[k]); boolean ok = true; double[] w = {-h, h}; int[][] f = new int[2][]; for (int i = 0; i < 2 && ok; i++) { int e = 2 * i - 1; for (int m = 0; m < 2 && on(s, k, w[i], G.ROAD | G.PLAZA); m++) w[i] += e; for (int m = 0; m <= 3 && ok; m++) ok = !on(s, k, w[i] + e * m, G.ROAD | G.PLAZA); int x = px(s, k, w[i]), z = pz(s, k, w[i]), gy = ground(x, z, (int) Math.round(s.y[k])); f[i] = new int[]{x, gy, z}; ok &= gy > 0 && (g.occ(x, z) & (G.RAIL | G.BUILD | G.KEEP)) == 0 && !lamps(x, gy, z); y = Math.max(y, gy); for (int v = 1; ok && v <= 9; v++) ok = clear(x, gy + v, z) && !WinterGuide.sight(x, gy + v, z); }
            if (!ok || Math.abs(f[0][1] - f[1][1]) > 1) continue; for (double q = w[0]; q <= w[1] && ok; q += .5) for (int v = 5; v <= 9; v++) ok &= clear(px(s, k, q), y + v, pz(s, k, q)); if (!ok) continue; last = k; arch++; gate(s, k, w, y, f); }
    }
    /** 采样点 k 处横向偏移 q 的方块坐标，以及该处是否带有某种占用标记。 */
    static int px(Spline s, int k, double q) { return (int) Math.floor(s.x[k] - s.dz[k] * q); }
    static int pz(Spline s, int k, double q) { return (int) Math.floor(s.z[k] + s.dx[k] * q); }
    static boolean on(Spline s, int k, double q, int bits) { return (g.occ(px(s, k, q), pz(s, k, q)) & bits) != 0; }
    static boolean clear(int x, int y, int z) { String n = G.name(g.get(x, y, z)); return n.equals("air") || n.equals("snow"); }
    /** 紧邻的八格里是否有灯杆或灯柱。 */
    static boolean lamps(int x, int y, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int v = 2; v <= 5; v++) if (G.name(g.get(x + a, y + v, z + b)).matches(".*(fence|lantern|wall).*")) return true; return false; }
    static int ground(int x, int z, int y) { for (int v = y + 2; v >= y - 2; v--) if (solid(x, v, z) && !solid(x, v + 1, z)) return v; return -1; }
    static void gate(Spline s, int k, double[] w, int y, int[][] f) {
        for (int[] q : f) for (int v = q[1] + 1; v <= y + 6; v++) put(q[0], v, q[2], (v - y & 3) < 2 ? "red_concrete" : "white_concrete"); for (double t = w[0]; t < w[1] + .34; t += .34) { double q = Math.min(t, w[1]), e = q / (q < 0 ? w[0] : w[1]); int x = px(s, k, q), z = pz(s, k, q); int top = y + 6 + (int) Math.round(2.2 * Math.sqrt(Math.max(0, 1 - e * e))); if (g.air(x, top, z) || clear(x, top, z)) put(x, top, z, e > .62 ? ((int) (e * 20) & 1) == 0 ? "red_concrete" : "white_concrete" : WinterHall.bough((int) Math.round(Math.abs(q)))); }
        int x = (int) Math.floor(s.x[k]), z = (int) Math.floor(s.z[k]); put(x, y + 8, z, "red_wool"); put(x, y + 7, z, "gold_block"); put(x, y + 6, z, "lantern[hanging=true]");
    }
    static void put(int x, int y, int z, String b) { g.set(x, y, z, b); }

    // ---------- 门前小树 ----------
    /** 临街的门两侧各摆一棵盆栽小树；两侧都放得下、又不挨着导视牌才摆。双扇门按一处算。 */
    static void doors() {
        List<int[]> l = new ArrayList<>(); for (int i = 0; i < g.v.length; i++) { BlockState b = G.STATES[g.v[i]]; if (!(b.getBlock() instanceof DoorBlock) || !"lower".equals(G.prop(b, "half"))) continue; int c = i % (G.SX * G.SZ); l.add(new int[]{c % G.SX + G.X0, i / (G.SX * G.SZ) + G.Y0, c / G.SX + G.Z0}); }
        for (int[] d : l) { String f = G.prop(g.get(d[0], d[1], d[2]), "facing"); int ox = f.equals("east") ? -1 : f.equals("west") ? 1 : 0, oz = f.equals("south") ? -1 : f.equals("north") ? 1 : 0, ux = Math.abs(oz), uz = Math.abs(ox); if (d[1] < 64 || door(d, -ux, -uz) || g.top(d[0] + 4 * ox, d[2] + 4 * oz) > d[1] + 1 && g.top(d[0] + 5 * ox, d[2] + 5 * oz) > d[1] + 1) continue;
            int[][] at = new int[2][]; boolean free = true; for (int i = 0; i < 2; i++) { int s = 2 * i - 1, m = i == 0 ? -2 : door(d, ux, uz) ? 3 : 2, x = d[0] + ox + m * ux, z = d[2] + oz + m * uz, y = d[1]; at[i] = new int[]{x, y, z}; free &= solid(x, y - 1, z) && solid(x - ox, y, z - oz) && solid(x - ox + s * ux, y, z - oz + s * uz) && clear(x + ox, y, z + oz) && clear(x + 2 * ox, y, z + 2 * oz); for (int v = 0; v < 3; v++) free &= clear(x, y + v, z) && !WinterGuide.sight(x, y + v, z); }
            if (free) for (int[] q : at) { sapling++; put(q[0], q[1], q[2], "red_glazed_terracotta"); put(q[0], q[1] + 1, q[2], "spruce_leaves"); put(q[0], q[1] + 2, q[2], "spruce_leaves"); } }
    }
    static boolean door(int[] d, int dx, int dz) { return g.get(d[0] + dx, d[1], d[2] + dz).getBlock() instanceof DoorBlock; }

    // ---------- 行道树彩灯 ----------
    static void fairy() {
        Set<Integer> near = new HashSet<>(); for (int i = 0; i < G.SX * G.SZ; i++) if ((g.occ[i] & (G.ROAD | G.PLAZA)) != 0) { int x = i % G.SX, z = i / G.SX; for (int a = -4; a <= 4; a += 2) for (int b = -4; b <= 4; b += 2) if (x + a >= 0 && x + a < G.SX && z + b >= 0 && z + b < G.SZ) near.add((z + b) * G.SX + x + a); }
        for (int i : near) { int x = i % G.SX + G.X0, z = i / G.SX + G.Z0; for (int y = g.hi(x, z) + 4; y < g.hi(x, z) + 16 && y < G.Y1; y++) { String n = G.name(g.get(x, y, z)); if ((n.equals("spruce_leaves") || n.equals("pale_oak_leaves")) && G.rnd(x, y, z, 553) < .05 && (g.air(x + 1, y, z) || g.air(x - 1, y, z) || g.air(x, y, z + 1) || g.air(x, y, z - 1) || g.air(x, y - 1, z))) put(x, y, z, "ochre_froglight"); } }
    }

    // ---------- 雪人 ----------
    /** 大雪人：三段雪球、围巾、礼帽与胡萝卜鼻。yaw 为面朝方位（0 南、90 西、180 北）。 */
    static void snowman(int cx, int cz, int yaw) {
        int y = g.hi(cx, cz); double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int v = 1; v <= 13; v++) { double r = Math.hypot(x, z); String n = G.name(g.get(cx + x, y + v, cz + z)); if (r > 3.2 || v > 5 && r > 2.6 || clear(cx + x, y + v, cz + z) && !WinterGuide.sight(cx + x, y + v, cz + z) || n.endsWith("leaves") || v == 1 && n.matches("snow_block|poppy|red_tulip")) continue; System.err.printf("  大雪人 (%d,%d) 无法完成：y%d 有 %s%n", cx, cz, y + v, n); return; }
        men++; double[][] b = {{2.2, 2.9}, {5.9, 2.15}, {8.7, 1.65}}; for (double[] q : b) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int v = 1; v <= 11; v++) if (Math.sqrt(x * x + z * z + (v - q[0]) * (v - q[0])) <= q[1]) put(cx + x, y + v, cz + z, "snow_block");
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x, z); if (r <= 2.2 && r > .8) put(cx + x, y + 7, cz + z, (x + z & 1) == 0 ? "red_wool" : "red_concrete"); if (r <= 2.3) put(cx + x, y + 11, cz + z, "black_concrete"); if (r <= 1.5) for (int v = 12; v <= 13; v++) put(cx + x, y + v, cz + z, v == 12 ? "red_wool" : "black_concrete"); }
        int nx = (int) Math.round(fx), nz = (int) Math.round(fz), sx = -nz, sz = nx; if (nx != 0 && nz != 0) { sx = nx; sz = 0; } int e = nx != 0 && nz != 0 ? 1 : 2; put(cx + nx * e, y + 9, cz + nz * e, "orange_wool"); for (int s = -1; s <= 1; s += 2) { int ex = cx + nx * e + sx * s, ez = cz + nz * e + sz * s; if (nx != 0 && nz != 0) { ex = s < 0 ? cx + 2 * nx : cx; ez = s < 0 ? cz : cz + 2 * nz; } if (G.name(g.get(ex, y + 10, ez)).equals("air")) { ex -= nx; ez -= nz; } put(ex, y + 10, ez, "polished_blackstone"); }
        for (int v = 2; v <= 5; v++) for (int q = 3; q > 0; q--) { int x = cx + (int) Math.round(fx * q), z = cz + (int) Math.round(fz * q); if (solid(x, y + v, z)) { if (v % 2 == 1) put(x, y + v, z, "polished_blackstone"); break; } } g.mark(cx, cz, G.KEEP);
    }
    /** 路边的小雪人，立在路缘两格以外。 */
    static void minis() {
        List<int[]> at = new ArrayList<>(); for (int x = -210; x <= 220; x++) for (int z = -150; z <= 150; z++) { if (G.rnd(x, 3, z, 554) > .02) continue; int o = g.occ(x, z), y = g.hi(x, z); if ((o & ~(G.SOFT | G.SAND)) != 0 || !G.name(g.get(x, y, z)).matches("grass_block|snow_block|sand") || !clear(x, y + 1, z) || !g.air(x, y + 2, z) || !g.air(x, y + 3, z) || WinterGuide.sight(x, y + 1, z) || WinterGuide.sight(x, y + 3, z)) continue; boolean near = false; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) near |= (g.occ(x + a, z + b) & (G.ROAD | G.PLAZA | G.BUILD | G.RAIL)) != 0; if (near) continue; int face = -1; for (int d = 3; d <= 5 && face < 0; d++) for (int k = 0; k < 4; k++) { int a = x + (k == 1 ? d : k == 3 ? -d : 0), b = z + (k == 0 ? -d : k == 2 ? d : 0); if ((g.occ(a, b) & G.ROAD) != 0 && Math.abs(g.hi(a, b) - y) <= 1) { face = k; break; } } if (face < 0) continue; boolean far = true; for (int[] q : at) far &= Math.hypot(q[0] - x, q[1] - z) > 38; if (!far) continue; at.add(new int[]{x, z}); small++; put(x, y + 1, z, "snow_block"); put(x, y + 2, z, "snow_block"); put(x, y + 3, z, "carved_pumpkin[facing=" + new String[]{"north", "east", "south", "west"}[face] + "]"); g.mark(x, z, G.KEEP); }
    }
}
