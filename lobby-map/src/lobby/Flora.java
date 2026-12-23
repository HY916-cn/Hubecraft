package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 植被：树形构件、灌木花草、水下植物，以及自然区的散布。 */
public final class Flora {
    final G g; final Terrain t;
    public Flora(G g, Terrain t) { this.g = g; this.t = t; }

    // ---------- 基本笔触 ----------
    static boolean soft(BlockState s) { return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty(); }
    static void leaf(G g, int x, int y, int z, Mix m) { if (G.in(x, y, z) && soft(g.get(x, y, z))) g.set(x, y, z, m.at(x, y, z)); }
    static void wood(G g, int x, int y, int z, String w) { BlockState s = g.get(x, y, z); if (G.in(x, y, z) && (soft(s) || G.name(s).endsWith("leaves"))) g.set(x, y, z, w); }
    /** 不规则叶团。 */
    static void blob(G g, double cx, double cy, double cz, double rx, double ry, double rz, Mix m, int seed) {
        for (int x = (int) Math.floor(cx - rx - 1); x <= cx + rx + 1; x++) for (int y = (int) Math.floor(cy - ry - 1); y <= cy + ry + 1; y++) for (int z = (int) Math.floor(cz - rz - 1); z <= cz + rz + 1; z++) {
            double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz; if (Math.sqrt(a * a + b * b + c * c) + G.noise(x * .55, y * .55, z * .55, seed) * .42 <= .98) leaf(g, x, y, z, m); }
    }
    static void limb(G g, double x0, double y0, double z0, double x1, double y1, double z1, String w) { double l = Math.max(1, Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0)))); for (int i = 0; i <= l * 1.4; i++) { double f = i / (l * 1.4); wood(g, (int) Math.round(x0 + (x1 - x0) * f), (int) Math.round(y0 + (y1 - y0) * f), (int) Math.round(z0 + (z1 - z0) * f), w); } }
    static double r(int x, int z, int k) { return G.rnd(x, k, z, 9000 + k); }
    static final Mix OAK = Mix.of("~oak_leaves*7|azalea_leaves*2"), OAKF = Mix.of("~oak_leaves*4|flowering_azalea_leaves*2|azalea_leaves*2"), PINE = Mix.of("spruce_leaves"), BIRCH = Mix.of("birch_leaves"), CHERRY = Mix.of("cherry_leaves"), OLIVE = Mix.of("~oak_leaves*4|pale_oak_leaves*1.2|azalea_leaves*3"), JUNGLE = Mix.of("~jungle_leaves*4|oak_leaves"), UMB = Mix.of("~spruce_leaves*2|oak_leaves*3|dark_oak_leaves*2"), HEDGE = Mix.of("~azalea_leaves*4|flowering_azalea_leaves*2|oak_leaves*2"), GOLD = Mix.of("~yellow_poplar_leaves*4|orange_poplar_leaves");

    // ---------- 树形 ----------
    /** 阔叶树：主干带分枝，树冠由多个叶团组成。y 为地面方块。 */
    public static void oak(G g, int x, int y, int z, double size) { broad(g, x, y, z, size, "oak_wood", r(x, z, 1) < .3 ? OAKF : OAK, 1); }
    public static void broad(G g, int x, int y, int z, double size, String wood, Mix lv, double spread) {
        int sd = x * 31 + z * 17; double h = 5 * size + 2 + r(x, z, 2) * 2 * size, lx = (r(x, z, 3) - .5) * 1.6 * size, lz = (r(x, z, 4) - .5) * 1.6 * size; limb(g, x, y + 1, z, x + lx, y + h, z + lz, wood); if (size > 1.25) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (r(x + d[0], z + d[1], 5) < .75) limb(g, x + d[0], y + 1, z + d[1], x + d[0], y + 1 + r(x + d[0], z + d[1], 6) * 2.4 * size, z + d[1], wood);
        int n = size < .8 ? 2 : size < 1.3 ? 4 : 6; double a0 = r(x, z, 7) * 6.28; blob(g, x + lx, y + h + .6 * size, z + lz, 2.5 * size * spread, 1.9 * size, 2.5 * size * spread, lv, sd);
        for (int i = 0; i < n; i++) { double a = a0 + i * 6.283 / n + (r(x + i, z, 8) - .5) * .7, d = (1.9 + r(x, z + i, 9) * 1.3) * size * spread, hy = y + h * (.62 + .22 * r(x + i, z + i, 10)), bx = x + lx * .7 + Math.cos(a) * d, bz = z + lz * .7 + Math.sin(a) * d; limb(g, x + lx * .5, hy - 1.5 * size, z + lz * .5, bx, hy, bz, wood); blob(g, bx, hy + .5 * size, bz, 2.1 * size * spread, 1.5 * size, 2.1 * size * spread, lv, sd + i); }
    }
    /** 针叶树：分层下垂的塔形树冠。 */
    public static void pine(G g, int x, int y, int z, int h) {
        for (int i = 1; i < h - 1; i++) wood(g, x, y + i, z, "spruce_wood"); if (h > 15) for (int[] d : new int[][]{{1, 0}, {0, 1}}) for (int i = 1; i < h / 3; i++) wood(g, x + d[0], y + i, z + d[1], "spruce_wood"); double base = h * (.18 + .16 * r(x, z, 11)), rm = 1.7 + h * .13;
        for (int yy = (int) base; yy <= h + 2; yy++) { double f = (h + 2 - yy) / (h + 2 - base), saw = ((h + 2 - yy) % 3) / 2.0, rad = Math.max(yy > h ? 0 : 1, f * rm * (.62 + .45 * saw) + .25); for (int a = (int) -Math.ceil(rad); a <= Math.ceil(rad); a++) for (int b = (int) -Math.ceil(rad); b <= Math.ceil(rad); b++) { double d = Math.hypot(a, b); if (d <= rad + (G.rnd(x + a, yy, z + b, 12) - .5) * .8 - .1) leaf(g, x + a, y + yy, z + b, PINE); } } leaf(g, x, y + h, z, PINE); leaf(g, x, y + h + 1, z, PINE); leaf(g, x, y + h + 2, z, PINE);
    }
    /** 丝柏：细高柱形。 */
    public static void cypress(G g, int x, int y, int z, int h) {
        wood(g, x, y + 1, z, "spruce_wood"); wood(g, x, y + 2, z, "spruce_wood"); for (int i = 2; i <= h; i++) { double f = (double) i / h, rad = f < .22 ? .7 + f * 3 : 1.45 * Math.pow(1 - (f - .22) / .82, .55); if (i < h - 2) wood(g, x, y + i, z, "spruce_wood"); for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.hypot(a, b) <= rad + (G.rnd(x + a, i, z + b, 13) - .5) * .35) leaf(g, x + a, y + i, z + b, PINE); }
    }
    /** 伞松：高挑的弯干与扁平树冠。 */
    public static void umbrella(G g, int x, int y, int z, int h) {
        double a = r(x, z, 14) * 6.28, l = 1 + r(x, z, 15) * 2.4, tx = x + Math.cos(a) * l, tz = z + Math.sin(a) * l; int sd = x * 13 + z * 7; limb(g, x, y + 1, z, x + Math.cos(a) * l * .3, y + h * .5, z + Math.sin(a) * l * .3, "spruce_wood"); limb(g, x + Math.cos(a) * l * .3, y + h * .5, z + Math.sin(a) * l * .3, tx, y + h, tz, "spruce_wood"); double rr = 2.4 + h * .17;
        blob(g, tx, y + h + 1, tz, rr, 1.5, rr, UMB, sd); for (int i = 0; i < 4; i++) { double b = a + i * 1.57 + .5, d = rr * .72; limb(g, tx, y + h - 1.5, tz, tx + Math.cos(b) * d, y + h, tz + Math.sin(b) * d, "spruce_wood"); blob(g, tx + Math.cos(b) * d, y + h + .5 + r(x + i, z, 16) * .8, tz + Math.sin(b) * d, rr * .62, 1.15, rr * .62, UMB, sd + i); }
    }
    /** 棕榈：弯干与下垂羽叶。 */
    public static void palm(G g, int x, int y, int z, int h) {
        double a = r(x, z, 17) * 6.28, l = 1.2 + r(x, z, 18) * h * .32; double tx = x, tz = z; for (int i = 1; i <= h; i++) { double f = (double) i / h, o = l * f * f; int px = (int) Math.round(x + Math.cos(a) * o), pz = (int) Math.round(z + Math.sin(a) * o); if (px != tx || pz != tz) wood(g, (int) tx, y + i, (int) tz, "oak_wood"); wood(g, px, y + i, pz, i % 2 == 0 ? "stripped_oak_wood" : "oak_wood"); tx = px; tz = pz; }
        int cx = (int) tx, cz = (int) tz, cy = y + h; leaf(g, cx, cy + 1, cz, JUNGLE); int n = 8 + (int) (r(x, z, 19) * 2); double a0 = r(x, z, 20) * 6.28;
        for (int i = 0; i < n; i++) { double b = a0 + i * 6.283 / n, L = 3.6 + r(x + i, z, 21) * 2.2; for (double s = .6; s <= L; s += .45) { double dy = 1.35 - Math.pow(s / L, 2.2) * (2.6 + r(x, z + i, 22) * 1.4) - .25; int px = (int) Math.round(cx + Math.cos(b) * s), pz = (int) Math.round(cz + Math.sin(b) * s), py = (int) Math.round(cy + dy); leaf(g, px, py, pz, JUNGLE); if (s < L * .45) leaf(g, px, py - 1, pz, JUNGLE); } }
    }
    /** 垂柳。 */
    public static void willow(G g, int x, int y, int z, double size) {
        double h = 5 + 2.5 * size; int sd = x * 11 + z * 19; limb(g, x, y + 1, z, x, y + h, z, "oak_wood"); if (size > 1) { limb(g, x + 1, y + 1, z, x + 1, y + h * .5, z, "oak_wood"); limb(g, x, y + 1, z + 1, x, y + h * .4, z + 1, "oak_wood"); } double R = 3.2 + 1.2 * size; blob(g, x, y + h, z, R, 2.1 * size + .6, R, OAK, sd);
        for (int a = (int) -R - 1; a <= R + 1; a++) for (int b = (int) -R - 1; b <= R + 1; b++) { double d = Math.hypot(a, b); if (d < R * .55 || d > R + .7) continue; double q = G.rnd(x + a, 3, z + b, 23); if (q > .5) continue; int len = (int) (2 + q * 9 * size), top = (int) (y + h + (d < R * .85 ? 0 : -1)); for (int i = 0; i < len && top - i > y + 1; i++) leaf(g, x + a, top - i, z + b, OAK); }
    }
    public static void birch(G g, int x, int y, int z, int h) { for (int i = 1; i <= h; i++) wood(g, x, y + i, z, "birch_wood"); int sd = x + z * 5; blob(g, x, y + h - .5, z, 1.7, 2.6, 1.7, BIRCH, sd); blob(g, x + .6, y + h * .68, z - .4, 2.3, 2.3, 2.2, BIRCH, sd + 1); }
    public static void cherry(G g, int x, int y, int z, double size) { broad(g, x, y, z, size, "cherry_wood", CHERRY, 1.18); for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) if (Math.hypot(a, b) < 4.8 * size && G.rnd(x + a, 1, z + b, 24) < .42) petals(g, x + a, z + b, "pink_petals"); }
    public static void olive(G g, int x, int y, int z) {
        double a = r(x, z, 25) * 6.28; int sd = x * 3 + z * 29; limb(g, x, y + 1, z, x, y + 3, z, "oak_wood"); for (int i = 0; i < 3; i++) { double b = a + i * 2.1, d = 1.5 + r(x + i, z, 26); double bx = x + Math.cos(b) * d, bz = z + Math.sin(b) * d; limb(g, x, y + 2.4, z, bx, y + 4.4, bz, "oak_wood"); blob(g, bx, y + 5, bz, 1.9, 1.35, 1.9, OLIVE, sd + i); } blob(g, x, y + 5.6, z, 1.8, 1.3, 1.8, OLIVE, sd + 9);
    }
    public static void bush(G g, int x, int y, int z, double rad, Mix m) { blob(g, x, y + rad * .55, z, rad, rad * .85, rad, m, x * 7 + z); }
    static void petals(G g, int x, int z, String n) { if (!G.in(x, z)) return; int y = g.hi(x, z) + 1; if (g.air(x, y, z) && soil(g.get(x, y - 1, z))) g.set(x, y, z, n + "[flower_amount=" + (1 + G.hash(x, 5, z, 27) % 4) + ",facing=" + DIRS[G.hash(x, 6, z, 27) % 4] + "]"); }
    static final String[] DIRS = {"north", "south", "east", "west"};
    static boolean soil(BlockState s) { String n = G.name(s); return n.equals("grass_block") || n.equals("moss_block") || n.equals("podzol") || n.equals("coarse_dirt") || n.equals("rooted_dirt") || n.equals("dirt"); }
    static final Mix BOULDER = Mix.of("~stone*3|andesite*2|mossy_cobblestone*2|cobblestone|tuff");
    public static void boulder(G g, int x, int y, int z, double rad) { for (int a = (int) -rad - 1; a <= rad + 1; a++) for (int b = (int) -rad - 1; b <= rad + 1; b++) for (int c = -2; c <= rad; c++) if (Math.sqrt(a * a + b * b + c * c * 1.8) + G.noise((x + a) * .6, (y + c) * .6, (z + b) * .6, 28) * .9 <= rad && G.in(x + a, y + c, z + b) && (soft(g.get(x + a, y + c, z + b)) || c < 0)) g.set(x + a, y + c, z + b, BOULDER.at(x + a, y + c, z + b)); }

    // ---------- 花草 ----------
    static final String[][] PATCH = {{"poppy", "red_tulip", "dandelion"}, {"cornflower", "azure_bluet", "oxeye_daisy"}, {"allium", "pink_tulip", "white_tulip"}, {"dandelion", "orange_tulip", "oxeye_daisy"}, {"lily_of_the_valley", "azure_bluet", "cornflower"}};
    /** 在一格草地上按密度铺设花草。 */
    void cover(int x, int z, double dens, double flower) {
        int y = g.hi(x, z) + 1; if (!g.air(x, y, z) || !soil(g.get(x, y - 1, z))) return; double q = G.rnd(x, 2, z, 30), p = G.fbm(x * .05, z * .05, 2, 31), f = G.noise(x * .085, z * .085, 32);
        if (f > .22 && q < flower * (f - .1) * 1.6) { String[] s = PATCH[Math.floorMod((int) Math.floor(G.noise(x * .012, z * .012, 33) * 7 + 10), PATCH.length)]; if (G.rnd(x, 4, z, 34) < .3) petals(g, x, z, "wildflowers"); else g.set(x, y, z, s[G.hash(x, 7, z, 35) % s.length]); return; }
        double d = dens * (.55 + p * 1.3); if (q > 1 - d) { double w = G.rnd(x, 8, z, 36); if (w < .1 && g.air(x, y + 1, z)) { g.set(x, y, z, "tall_grass"); g.set(x, y + 1, z, "tall_grass[half=upper]"); } else g.set(x, y, z, w < .2 ? "bush" : w < .3 ? "fern" : "short_grass"); }
    }

    // ---------- 自然区散布 ----------
    boolean open(int x, int z, int rad, int mask) { for (int a = -rad; a <= rad; a++) for (int b = -rad; b <= rad; b++) if ((g.occ(x + a, z + b) & mask) != 0) return false; return true; }
    double slope(int x, int z) { double h = g.h(x, z), m = 0; for (int[] d : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) m = Math.max(m, Math.abs(g.h(x + d[0], z + d[1]) - h)); return m / 2; }
    static final int BLOCKED = G.ROAD | G.BUILD | G.RAIL | G.WATER | G.PLAZA | G.KEEP | G.PAD | G.BRIDGE;
    public void wild() {
        for (int j = G.Z0 / 5 + 2; j < G.Z1 / 5 - 2; j++) for (int i = G.X0 / 5 + 2; i < G.X1 / 5 - 2; i++) {
            int x = i * 5 + (int) (r(i, j, 40) * 5), z = j * 5 + (int) (r(i, j, 41) * 5), c = G.col(x, z), hy = g.hi(x, z); if (hy < 63 || t.wild[c] < .55 && t.region[c] != 5 || !open(x, z, 3, BLOCKED)) continue; int rg = t.region[c]; double q = r(i, j, 42), k = r(i, j, 43), sl = slope(x, z), d = t.coast[c], grove = G.fbm(x * .018, z * .018, 3, 44); String soil = G.name(g.get(x, hy, z)); boolean sandy = soil.equals("sand"), grass = soil(g.get(x, hy, z));
            if (rg == 5) { if (sandy) { if (q < .34 && sl < 1) palm(g, x, hy, z, 6 + (int) (k * 5)); } else if (grass && sl < 2.4) { if (q < .34) { if (k < .45) umbrella(g, x, hy, z, 6 + (int) (k * 9)); else if (k < .8) palm(g, x, hy, z, 6 + (int) (k * 5)); else olive(g, x, hy, z); } else if (q < .6) bush(g, x, hy, z, 1.2 + k, HEDGE); } else if (q < .1) bush(g, x, hy, z, 1.3, HEDGE); continue; }
            if (sandy) { if (d > 6 && q < .16) palm(g, x, hy, z, 7 + (int) (k * 5)); continue; } if (!grass) { if (sl < 3 && q < .16 && hy < 158) pine(g, x, hy, z, 5 + (int) (k * 6)); else if (q > .88) bush(g, x, hy, z, 1.2 + k * .6, HEDGE); continue; }
            boolean north = z < -132 || hy > 104, west = x < -60, south = z > 88; double dens = north ? .62 + grove * .9 : west ? .52 + grove * 1.5 : south ? .3 + grove : .2 + grove * 1.1; if (sl > 2.6) dens *= .5; boolean big = open(x, z, 6, BLOCKED);
            if (q < dens) {
                if (north) { if (k < .82 || sl > 1.6) pine(g, x, hy, z, 8 + (int) (r(i, j, 45) * (hy > 135 ? 5 : 12))); else if (k < .92) birch(g, x, hy, z, 8 + (int) (r(i, j, 45) * 4)); else if (big) oak(g, x, hy, z, .9 + r(i, j, 46) * .5); }
                else if (west) { if (k < .36 && big) oak(g, x, hy, z, .85 + r(i, j, 46) * .85); else if (k < .66) pine(g, x, hy, z, 9 + (int) (r(i, j, 45) * 11)); else if (k < .84) birch(g, x, hy, z, 7 + (int) (r(i, j, 45) * 5)); else if (k < .87 && big) cherry(g, x, hy, z, .9 + r(i, j, 46) * .4); else bush(g, x, hy, z, 1.5 + r(i, j, 46), HEDGE); }
                else if (south) { if (k < .5) umbrella(g, x, hy, z, 8 + (int) (r(i, j, 45) * 6)); else if (k < .68) olive(g, x, hy, z); else if (k < .8) cypress(g, x, hy, z, 9 + (int) (r(i, j, 45) * 5)); else bush(g, x, hy, z, 1.4 + r(i, j, 46), HEDGE); }
                else { if (k < .3) olive(g, x, hy, z); else if (k < .52) cypress(g, x, hy, z, 9 + (int) (r(i, j, 45) * 6)); else if (k < .72) umbrella(g, x, hy, z, 8 + (int) (r(i, j, 45) * 5)); else if (k < .84 && big) oak(g, x, hy, z, .8 + r(i, j, 46) * .6); else bush(g, x, hy, z, 1.4 + r(i, j, 46), HEDGE); }
            } else if (q > .955) boulder(g, x, hy, z, 1.2 + k * 1.7); else if (q > .87) bush(g, x, hy, z, 1.2 + k * .9, HEDGE);
        }
        for (int z = G.Z0 + 3; z < G.Z1 - 3; z++) for (int x = G.X0 + 3; x < G.X1 - 3; x++) { int c = G.col(x, z), hy = g.hi(x, z); if (hy < 63 || (g.occ[c] & (G.ROAD | G.RAIL | G.BUILD | G.WATER | G.PLAZA | G.KEEP | G.BRIDGE)) != 0) continue; if (t.wild[c] < .5 && t.region[c] != 5) continue; double n = G.fbm(x * .018, z * .018, 3, 44); boolean wood = n > .12 && x < -60 || z < -132; if (wood && G.noise(x * .11, z * .11, 47) > .18 && G.name(g.get(x, hy, z)).equals("grass_block") && !g.air(x, hy + 1, z) == false) { g.set(x, hy, z, "podzol"); if (G.rnd(x, 9, z, 48) < .5 && g.air(x, hy + 1, z)) { g.set(x, hy + 1, z, "leaf_litter[segment_amount=" + (1 + G.hash(x, 9, z, 48) % 4) + ",facing=" + DIRS[G.hash(x, 3, z, 48) % 4] + "]"); continue; } } cover(x, z, wood ? .34 : .5, wood ? .18 : .5); }
    }
    /** 河岸：垂柳、香蒲式草丛、睡莲。 */
    public void riverside() {
        for (int z = -175; z < 128; z++) for (int x = -140; x < -45; x++) { int c = G.col(x, z); if (t.water[c] > 0) { if (g.hi(x, z) >= t.water[c] - 2 && G.noise(x * .16, z * .16, 50) > .3 && G.rnd(x, 1, z, 51) < .4 && !rapid(x, z) && g.air(x, t.water[c] + 1, z) && G.name(g.get(x, t.water[c], z)).equals("water")) g.set(x, t.water[c] + 1, z, "lily_pad"); continue; }
            if (t.riverF.i[c] < 0 || t.riverF.dist[c] > 15 || (g.occ[c] & BLOCKED) != 0) continue; int hy = g.hi(x, z); double q = G.rnd(x, 2, z, 52); boolean shore = near(x, z); if (shore) { if (q < .16 && sugar(x, hy, z)) { int n = 1 + G.hash(x, 1, z, 53) % 3; for (int i = 1; i <= n; i++) g.set(x, hy + i, z, "sugar_cane"); } else if (q < .3) cover(x, z, 1, 0); } else if (q < .012 && open(x, z, 4, BLOCKED) && z < 108) willow(g, x, hy, z, .8 + G.rnd(x, 3, z, 54) * .6); else if (q > .985 && open(x, z, 2, BLOCKED)) bush(g, x, hy, z, 1.3 + G.rnd(x, 3, z, 55), HEDGE); }
    }
    boolean rapid(int x, int z) { int w = t.water[G.col(x, z)]; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { int o = t.water[G.col(x + a, z + b)]; if (o > 0 && o != w) return true; } return false; }
    boolean near(int x, int z) { for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (t.water[G.col(x + d[0], z + d[1])] > 0) return true; return false; }
    boolean sugar(int x, int hy, int z) { String n = G.name(g.get(x, hy, z)); if (!(n.equals("sand") || n.equals("grass_block") || n.equals("coarse_dirt") || n.equals("moss_block")) || !g.air(x, hy + 1, z)) return false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (G.name(g.get(x + d[0], hy, z + d[1])).equals("water")) return true; return false; }

    /** 海草、海带与珊瑚。 */
    public void undersea() {
        String[] C = {"tube", "brain", "bubble", "fire", "horn"};
        for (int z = G.Z0 + 4; z < G.Z1 - 4; z++) for (int x = G.X0 + 4; x < G.X1 - 4; x++) { int c = G.col(x, z), hy = g.hi(x, z), dep = 62 - hy; if (t.coast[c] > 0 || dep < 2 || !G.name(g.get(x, hy + 1, z)).equals("water")) continue; double q = G.rnd(x, 1, z, 60), m = G.fbm(x * .045, z * .045, 3, 61), reef = G.fbm(x * .03, z * .03, 3, 62);
            if (reef > .2 && dep < 12 && dep > 2 && z > 60) { double k = G.noise(x * .31, z * .31, 63); String s = C[Math.floorMod((int) Math.floor(G.noise(x * .06, z * .06, 64) * 9 + 20), 5)]; if (k > .28) { int n = 1 + (k > .45 && dep > 4 ? 1 : 0); for (int i = 1; i <= n; i++) g.set(x, hy + i, z, s + "_coral_block"); if (dep > n + 1 && q < .6) g.set(x, hy + n + 1, z, q < .3 ? s + "_coral" : s + "_coral_fan"); continue; } if (q < .16) { g.set(x, hy + 1, z, q < .05 ? "sea_pickle[pickles=" + (1 + G.hash(x, 1, z, 65) % 4) + "]" : q < .1 ? s + "_coral" : s + "_coral_fan"); continue; } }
            String soil = G.name(g.get(x, hy, z)); if (m > .02 && q < .14 + m * .7) { if (soil.equals("sand") || soil.equals("gravel")) { if (q < .1 && dep > 3) { g.set(x, hy + 1, z, "tall_seagrass"); g.set(x, hy + 2, z, "tall_seagrass[half=upper]"); } else g.set(x, hy + 1, z, "seagrass"); } }
            else if (dep > 7 && z < 60 && G.noise(x * .07, z * .07, 66) > .2 && q < .16) { int n = 2 + G.hash(x, 2, z, 67) % (dep - 4); for (int i = 1; i < n; i++) g.set(x, hy + i, z, "kelp_plant"); g.set(x, hy + n, z, "kelp[age=25]"); } }
    }
    public void build() { undersea(); wild(); riverside(); }
}
