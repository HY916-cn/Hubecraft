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
        doors(); fairy(); for (int[] s : new int[][]{{-11, 142, 180}, {79, -60, 90}, {56, 44, 90}, {178, -129, 180}}) snowman(s[0], s[1], s[2]); minis(); System.err.printf("  冬日装饰：花门 %d，大雪人 %d，小雪人 %d，门前小树 %d%n", arch, men, small, sapling);
    }
    static Plan.Road road(String id) { for (Plan.Road r : Plan.ROADS) if (r.id.equals(id)) return r; throw new IllegalArgumentException(id); }
    static boolean solid(int x, int y, int z) { return g.get(x, y, z).isSolidRender(); }

    // ---------- 拐杖糖花门 ----------
    /** 沿路每隔一段寻找两侧立柱与上空都空着的位置搭花门。单位为半格采样点。 */
    static void gates(String id, int from, int gap) {
        Plan.Road r = road(id); Spline s = r.sp; double h = Math.floor(r.w / 2) + 1; int last = -gap; for (int k = from; k < s.n - 16; k += 2) { if (k - last < gap) continue; int y = 0; boolean ok = true; int[][] f = new int[2][]; for (int i = 0; i < 2 && ok; i++) { double q = (i == 0 ? -1 : 1) * h; int x = (int) Math.floor(s.x[k] - s.dz[k] * q), z = (int) Math.floor(s.z[k] + s.dx[k] * q), gy = ground(x, z, (int) Math.round(s.y[k])); f[i] = new int[]{x, gy, z}; ok = gy > 0 && (g.occ(x, z) & G.RAIL) == 0; y = Math.max(y, gy); for (int v = 1; ok && v <= 9; v++) ok = clear(x, gy + v, z); }
            if (!ok || Math.abs(f[0][1] - f[1][1]) > 1) continue; for (double q = -h; q <= h && ok; q += .5) for (int v = 5; v <= 9; v++) ok &= clear((int) Math.floor(s.x[k] - s.dz[k] * q), y + v, (int) Math.floor(s.z[k] + s.dx[k] * q)); if (!ok) continue; last = k; arch++; gate(s, k, h, y, f); }
    }
    static boolean clear(int x, int y, int z) { String n = G.name(g.get(x, y, z)); return n.equals("air") || n.equals("snow"); }
    static int ground(int x, int z, int y) { for (int v = y + 2; v >= y - 2; v--) if (solid(x, v, z) && !solid(x, v + 1, z)) return v; return -1; }
    static void gate(Spline s, int k, double h, int y, int[][] f) {
        for (int[] q : f) for (int v = q[1] + 1; v <= y + 6; v++) put(q[0], v, q[2], (v - y & 3) < 2 ? "red_concrete" : "white_concrete"); double span = h; for (double q = -h; q <= h; q += .34) { int x = (int) Math.floor(s.x[k] - s.dz[k] * q), z = (int) Math.floor(s.z[k] + s.dx[k] * q); double e = Math.abs(q) / span; int top = y + 6 + (int) Math.round(2.2 * Math.sqrt(Math.max(0, 1 - e * e))); if (g.air(x, top, z) || clear(x, top, z)) put(x, top, z, e > .62 ? ((int) (e * 20) & 1) == 0 ? "red_concrete" : "white_concrete" : WinterHall.bough(x, top, z)); }
        int x = (int) Math.floor(s.x[k]), z = (int) Math.floor(s.z[k]); put(x, y + 8, z, "red_wool"); put(x, y + 7, z, "gold_block"); put(x, y + 6, z, "lantern[hanging=true]");
    }
    static void put(int x, int y, int z, String b) { g.set(x, y, z, b); }

    // ---------- 门前小树 ----------
    static void doors() {
        List<int[]> l = new ArrayList<>(); for (int i = 0; i < g.v.length; i++) { BlockState b = G.STATES[g.v[i]]; if (!(b.getBlock() instanceof DoorBlock) || !"lower".equals(G.prop(b, "half"))) continue; int c = i % (G.SX * G.SZ); l.add(new int[]{c % G.SX + G.X0, i / (G.SX * G.SZ) + G.Y0, c / G.SX + G.Z0}); }
        for (int[] d : l) { String f = G.prop(g.get(d[0], d[1], d[2]), "facing"); int ox = f.equals("east") ? -1 : f.equals("west") ? 1 : 0, oz = f.equals("south") ? -1 : f.equals("north") ? 1 : 0; if (d[1] < 64 || g.top(d[0] + 4 * ox, d[2] + 4 * oz) > d[1] + 1 && g.top(d[0] + 5 * ox, d[2] + 5 * oz) > d[1] + 1) continue; for (int s = -1; s <= 1; s += 2) for (int m = 2; m <= 2; m++) { int x = d[0] + ox + s * m * Math.abs(oz), z = d[2] + oz + s * m * Math.abs(ox), y = d[1]; if (!solid(x, y - 1, z) || !solid(x - ox, y, z - oz) || !clear(x + ox, y, z + oz) || !clear(x + 2 * ox, y, z + 2 * oz)) continue; boolean free = true; for (int v = 0; v < 3; v++) free &= clear(x, y + v, z); if (!free) continue; sapling++; put(x, y, z, "red_glazed_terracotta"); put(x, y + 1, z, "spruce_leaves"); put(x, y + 2, z, "spruce_leaves"); if (clear(x, y + 3, z)) put(x, y + 3, z, "end_rod"); } }
    }

    // ---------- 行道树彩灯 ----------
    static void fairy() {
        Set<Integer> near = new HashSet<>(); for (int i = 0; i < G.SX * G.SZ; i++) if ((g.occ[i] & (G.ROAD | G.PLAZA)) != 0) { int x = i % G.SX, z = i / G.SX; for (int a = -4; a <= 4; a += 2) for (int b = -4; b <= 4; b += 2) if (x + a >= 0 && x + a < G.SX && z + b >= 0 && z + b < G.SZ) near.add((z + b) * G.SX + x + a); }
        for (int i : near) { int x = i % G.SX + G.X0, z = i / G.SX + G.Z0; for (int y = g.hi(x, z) + 4; y < g.hi(x, z) + 16 && y < G.Y1; y++) { String n = G.name(g.get(x, y, z)); if ((n.equals("spruce_leaves") || n.equals("pale_oak_leaves")) && G.rnd(x, y, z, 553) < .10 && (g.air(x + 1, y, z) || g.air(x - 1, y, z) || g.air(x, y, z + 1) || g.air(x, y, z - 1) || g.air(x, y - 1, z))) put(x, y, z, "ochre_froglight"); } }
    }

    // ---------- 雪人 ----------
    /** 大雪人：三段雪球、围巾、礼帽与胡萝卜鼻。yaw 为面朝方位（0 南、90 西、180 北）。 */
    static void snowman(int cx, int cz, int yaw) {
        int y = g.hi(cx, cz); double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int v = 1; v <= 13; v++) { double r = Math.hypot(x, z); String n = G.name(g.get(cx + x, y + v, cz + z)); if (r > 3.2 || v > 5 && r > 2.6 || clear(cx + x, y + v, cz + z) || n.endsWith("leaves") || v == 1 && n.equals("snow_block")) continue; System.err.printf("  大雪人 (%d,%d) 无法完成：y%d 有 %s%n", cx, cz, y + v, n); return; }
        men++; double[][] b = {{2.2, 2.9}, {5.9, 2.15}, {8.7, 1.65}}; for (double[] q : b) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int v = 1; v <= 11; v++) if (Math.sqrt(x * x + z * z + (v - q[0]) * (v - q[0])) <= q[1]) put(cx + x, y + v, cz + z, "snow_block");
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x, z); if (r <= 2.2 && r > .8) put(cx + x, y + 7, cz + z, (x + z & 1) == 0 ? "red_wool" : "red_concrete"); if (r <= 2.3) put(cx + x, y + 11, cz + z, "black_concrete"); if (r <= 1.5) for (int v = 12; v <= 13; v++) put(cx + x, y + v, cz + z, v == 12 ? "red_wool" : "black_concrete"); }
        int nx = (int) Math.round(fx), nz = (int) Math.round(fz), sx = -nz, sz = nx; if (nx != 0 && nz != 0) { sx = nx; sz = 0; } int e = nx != 0 && nz != 0 ? 1 : 2; put(cx + nx * e, y + 9, cz + nz * e, "orange_wool"); for (int s = -1; s <= 1; s += 2) { int ex = cx + nx * e + sx * s, ez = cz + nz * e + sz * s; if (nx != 0 && nz != 0) { ex = s < 0 ? cx + 2 * nx : cx; ez = s < 0 ? cz : cz + 2 * nz; } if (G.name(g.get(ex, y + 10, ez)).equals("air")) { ex -= nx; ez -= nz; } put(ex, y + 10, ez, "polished_blackstone"); }
        for (int v = 2; v <= 5; v++) for (int q = 3; q > 0; q--) { int x = cx + (int) Math.round(fx * q), z = cz + (int) Math.round(fz * q); if (solid(x, y + v, z)) { if (v % 2 == 1) put(x, y + v, z, "polished_blackstone"); break; } } g.mark(cx, cz, G.KEEP);
    }
    /** 路边的小雪人。 */
    static void minis() {
        List<int[]> at = new ArrayList<>(); for (int x = -210; x <= 220; x++) for (int z = -150; z <= 150; z++) { if (G.rnd(x, 3, z, 554) > .02) continue; int o = g.occ(x, z), y = g.hi(x, z); if ((o & ~(G.SOFT | G.SAND)) != 0 || !G.name(g.get(x, y, z)).matches("grass_block|snow_block|sand") || !clear(x, y + 1, z) || !g.air(x, y + 2, z) || !g.air(x, y + 3, z)) continue; int face = -1; for (int d = 2; d <= 4 && face < 0; d++) for (int k = 0; k < 4; k++) { int a = x + (k == 1 ? d : k == 3 ? -d : 0), b = z + (k == 0 ? -d : k == 2 ? d : 0); if ((g.occ(a, b) & G.ROAD) != 0 && Math.abs(g.hi(a, b) - y) <= 1) { face = k; break; } } if (face < 0) continue; boolean far = true; for (int[] q : at) far &= Math.hypot(q[0] - x, q[1] - z) > 38; if (!far) continue; at.add(new int[]{x, z}); small++; put(x, y + 1, z, "snow_block"); put(x, y + 2, z, "snow_block"); put(x, y + 3, z, "carved_pumpkin[facing=" + new String[]{"north", "east", "south", "west"}[face] + "]"); g.mark(x, z, G.KEEP); }
    }
}
