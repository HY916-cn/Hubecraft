package mod;

import lobby.*;
import java.util.*;

/** 风车：八角石基、环形望台与四片斜翼，四周是条带状的郁金香花田。 */
final class WildWind {
    static final int CX = -178, CZ = 90, Y = 82;
    static boolean oct(int x, int z, int a, int b) { int m = Math.abs(x), n = Math.abs(z); return m <= a && n <= a && m + n <= b; }
    static boolean edge(int x, int z, int a, int b) { return oct(x, z, a, b) && !(oct(x + 1, z, a, b) && oct(x - 1, z, a, b) && oct(x, z + 1, a, b) && oct(x, z - 1, a, b)); }
    static boolean rib(int x, int z, int a, int b) { int m = Math.abs(x), n = Math.abs(z); return m == a && n == b - a || n == a && m == b - a; }

    static void build(G g, Terrain t) {
        new WildLand(g, t, CX - 34, CZ - 26, CX + 26, CZ + 26).level(WildLand.disc(CX + .5, CZ - .5, 11.4), Y, .55, .55).apply();
        WildKit.path(g, t, 2.8, WildKit.LANE, new double[]{-172.6, 63.5, 81.2}, new double[]{-173.6, 69, 81.5}, new double[]{-171.6, 75.5, 81.7}, new double[]{-169, 80.5, 82}, new double[]{-170.2, 86, 82}, new double[]{-171.5, 90.5, 82}); field(g, t);
        WildKit.fence(g, "spruce_fence", Set.of(), new int[]{-170, 72}, new int[]{-169, 77}, new int[]{-166, 80}, new int[]{-165, 84}, new int[]{-163, 88}); // 坡沿护栏，下临山路
        Pen p = WildKit.world(g).at(CX, Y, CZ);
        for (int x = -11; x <= 11; x++) for (int z = -12; z <= 11; z++) { double d = Math.hypot(x, z) + .8 * G.noise(x * .35, z * .35, 441); if (d > 9.6 || (p.g.occ(p.wx(x, z), p.wz(x, z)) & G.ROAD) != 0) continue; p.set(x, 0, z, d > 8.7 ? "~moss_block*2|coarse_dirt|gravel" : "~cobblestone*2|gravel*2.4|andesite*1.4|coarse_dirt*1.2|mossy_cobblestone"); p.mark(x, z, G.KEEP); }
        tower(p); sails(p); stairs(p); room(p);
        Meta.add("view", "风车望台", CX + .5, Y + 6, CZ + 6.5, 0, "望花田与海湾");
    }
    static void tower(Pen p) {
        String body = "calcite*3|mushroom_stem*2|smooth_quartz*2"; p.markRect(-5, -5, 5, 5, G.BUILD);
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            if (oct(x, z, 5, 7)) { p.fill(x, -2, z, x, -1, z, WildKit.RUBBLE); p.set(x, 0, z, edge(x, z, 5, 7) ? "stone_bricks" : "spruce_planks"); if (edge(x, z, 5, 7)) p.fill(x, 1, z, x, 4, z, rib(x, z, 5, 7) ? "stone_bricks*3|polished_andesite" : WildKit.RUBBLE); else p.clear(x, 1, z, x, 4, z); }
            if (oct(x, z, 8, 11)) { p.set(x, 5, z, edge(x, z, 8, 11) ? "stripped_dark_oak_wood" : "~spruce_planks*4|stripped_spruce_wood"); if (edge(x, z, 8, 11) && !(z == -8 && (x == 0 || x == 1))) p.set(x, 6, z, "spruce_fence"); }
            if (edge(x, z, 4, 6)) p.fill(x, 6, z, x, 9, z, rib(x, z, 4, 6) ? WildKit.BEAM : body); if (edge(x, z, 4, 5)) p.fill(x, 10, z, x, 13, z, rib(x, z, 4, 5) ? WildKit.BEAM : body); if (edge(x, z, 3, 4)) p.fill(x, 14, z, x, 17, z, rib(x, z, 3, 4) ? WildKit.BEAM : body);
            if (oct(x, z, 4, 6) && !oct(x, z, 4, 5)) p.set(x, 10, z, "dark_oak_slab"); if (oct(x, z, 4, 5) && !oct(x, z, 3, 4)) p.set(x, 14, z, "dark_oak_slab"); if (edge(x, z, 4, 6) || oct(x, z, 4, 6) && !oct(x, z, 3, 4)) p.set(x, 17, z, "dark_oak_slab[type=top]");
        }
        Kit.spire(p, 0, 0, 5, 18, 6, new Kit.Tile("dark_oak*3|spruce*2"), "spruce_fence");
        // 望台立柱与斜撑
        for (int s = -1; s <= 1; s += 2) for (int k = -1; k <= 1; k += 2) { post(p, 7 * s, 3 * k, s, 0); post(p, 3 * k, 7 * s, 0, s); }
        // 窗与望台门
        for (int[] d : WildKit.D4) { int x = d[0], z = d[1]; if (x != 1) for (int y = 7; y <= 8; y++) { p.set(4 * x, y, 4 * z, "glass_pane"); p.set(3 * x, y, 3 * z, "ochre_froglight"); } p.set(4 * x, 12, 4 * z, "glass_pane"); p.set(3 * x, 12, 3 * z, "ochre_froglight"); if (x != 1) { p.set(3 * x, 15, 3 * z, "glass_pane"); p.set(2 * x, 15, 2 * z, "ochre_froglight"); } if (x != 1) p.fill(5 * x, 2, 5 * z, 5 * x, 3, 5 * z, "glass_pane"); }
        Pen e = p.at(4, 0, 0).turn(3); e.door(0, 6, 0, "spruce", "south", false); e.set(0, 8, 0, WildKit.BEAM + "[axis=x]"); for (int[] c : new int[][]{{8, 3}, {8, -3}, {-8, 3}, {-8, -3}, {3, 8}, {-3, 8}, {3, -8}, {-3, -8}}) p.set(c[0], 7, c[1], "lantern"); for (int[] c : new int[][]{{0, 6}, {-6, 0}, {6, -1}}) p.set(c[0], 4, c[1], "lantern[hanging=true]");
        p.set(5, 6, -2, "barrel[facing=up]"); p.set(-2, 6, 6, "spruce_stairs[facing=north]"); p.set(-1, 6, 6, "spruce_stairs[facing=north]"); p.set(-3, 6, 6, "spruce_trapdoor[facing=west,open=true]"); p.set(0, 6, 5, "potted_red_tulip"); p.set(0, 6, 5, "air");
    }
    static void post(Pen p, int x, int z, int sx, int sz) { p.fill(x, 1, z, x, 4, z, "stripped_spruce_log"); p.set(x, 1, z, "mossy_cobblestone"); p.set(x - sx, 4, z - sz, "spruce_stairs[facing=" + (sx > 0 ? "east" : sx < 0 ? "west" : sz > 0 ? "south" : "north") + ",half=top]"); }
    /** 四片格栅翼，整体偏转约三十三度。 */
    static void sails(Pen p) {
        double th = .58; p.fill(4, 18, 0, 6, 18, 0, "stripped_dark_oak_log[axis=x]");
        for (int u = -11; u <= 11; u++) for (int v = -11; v <= 11; v++) for (int i = 0; i < 4; i++) { double c = Math.cos(th + i * Math.PI / 2), s = Math.sin(th + i * Math.PI / 2), a = u * c + v * s, b = -u * s + v * c; if (a < .3 || a > 10.6) continue; if (Math.abs(b) <= .56) p.set(6, 18 + v, u, "stripped_dark_oak_wood"); else if (a > 2.7 && b > .56 && b <= 2.75) { if (p.air(6, 18 + v, u)) p.set(6, 18 + v, u, Math.abs(a % 2.6 - 1.3) < .42 ? "spruce_planks" : "white_wool"); } }
        for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) if (u * v == 0) p.set(6, 18 + v, u, "dark_oak_planks"); p.set(7, 18, 0, "stripped_dark_oak_log[axis=x]");
    }
    /** 北侧外梯：木阶沿石基登上望台。 */
    static void stairs(Pen p) {
        for (int z = -10; z <= -9; z++) { p.clear(7, 0, z, 7, 3, z); p.set(7, -1, z, "mossy_cobblestone"); p.set(7, 0, z, "spruce_stairs[facing=west]"); } p.fill(6, -1, -11, 6, 0, -9, "cobblestone*2|mossy_cobblestone|andesite");
        for (int i = 0; i < 5; i++) { int x = 6 - i; for (int z = -11; z <= -9; z++) { p.clear(x, 1, z, x, i + 4, z); if (z == -11) { p.set(x, i + 1, z, "stripped_dark_oak_log[axis=x]"); p.set(x, i + 2, z, "spruce_fence"); } else { p.set(x, i + 1, z, "spruce_stairs[facing=west]"); if (i > 0) p.set(x, i, z, "spruce_stairs[facing=east,half=top]"); } p.mark(x, z, G.BUILD); } }
        for (int x = -1; x <= 1; x++) for (int z = -11; z <= -9; z++) { p.clear(x, 1, z, x, 8, z); p.set(x, 5, z, x == -1 || z == -11 ? "stripped_dark_oak_wood" : "spruce_planks"); if (x == -1 || z == -11) p.set(x, 6, z, "spruce_fence"); p.mark(x, z, G.BUILD); }
        for (int[] c : new int[][]{{-1, -11}, {2, -11}, {5, -11}, {-1, -9}}) { p.fill(c[0], 1, c[1], c[0], c[0] == 5 ? 1 : 4, c[1], "stripped_spruce_log"); p.set(c[0], 1, c[1], "mossy_cobblestone"); } p.set(-1, 7, -11, "lantern"); p.set(6, 1, -8, "mossy_cobblestone_wall"); p.set(6, 2, -8, "lantern"); for (int x = 4; x <= 5; x++) p.fill(x, 1, -8, x, x == 4 ? 4 : 2, -8, "spruce_fence");
    }
    static void room(Pen p) {
        Pen e = p.at(5, 0, 0).turn(3); Kit.door(e, 0, 1, 0, 1, "spruce", true); e.set(0, 3, 0, "stripped_dark_oak_log[axis=x]"); for (int x : new int[]{-1, 1}) e.fill(x, 1, 0, x, 3, 0, "stripped_dark_oak_log"); Txt.wall(e, 2, 2, 1, "south", "spruce", "white", true, "", "风车花田"); e.set(-2, 1, 1, "barrel[facing=up]"); e.set(-2, 2, 1, "potted_orange_tulip");
        p.fill(0, 1, 0, 0, 4, 0, "stripped_dark_oak_log"); p.set(0, 4, 0, "dark_oak_planks"); for (int[] d : WildKit.D4) p.set(d[0], 4, d[1], "dark_oak_stairs[facing=" + (d[0] > 0 ? "west" : d[0] < 0 ? "east" : d[1] > 0 ? "north" : "south") + ",half=top]");
        for (int[] c : new int[][]{{-4, 0}, {-3, -1}, {-2, -3}}) WildKit.sack(p, c[0], 1, c[1], c[0] == -3 ? 2 : 1); p.set(-3, 1, 2, "barrel[facing=up]"); p.set(-2, 1, 3, "barrel[facing=up]"); p.set(-2, 2, 3, "barrel[facing=south]"); p.set(2, 1, -4, "hay_block"); p.set(1, 1, -4, "hay_block[axis=x]"); p.set(2, 1, 4, "composter[level=8]"); p.set(1, 1, 4, "barrel[facing=up]"); p.set(1, 2, 4, "potted_white_tulip"); p.set(2, 4, 2, "lantern[hanging=true]"); p.set(-2, 4, -2, "lantern[hanging=true]");
    }
    /** 花田：先抚平起伏，再按斜向条带播种，条带之间留草径。 */
    static void field(G g, Terrain t) {
        String[] c = {"red_tulip", "white_tulip", "pink_tulip", "orange_tulip", "allium*3|cornflower", "dandelion"}; WildLand l = new WildLand(g, t, -210, 64, -152, 112); float[] src = l.h.clone();
        for (int z = l.z0 + 3; z <= l.z1 - 3; z++) for (int x = l.x0 + 3; x <= l.x1 - 3; x++) { double e = reach(x, z); if (e < -.5 || (g.occ(x, z) & (G.KEEP | G.PAD)) != 0 || Math.hypot(x - CX, z - CZ + 1) < 12) continue; double s = 0, n = 0; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) if (!l.lock[l.i(x + a, z + b)]) { s += src[l.i(x + a, z + b)]; n++; } if (n > 20 && Math.abs(s / n - src[l.i(x, z)]) < 1.6) l.set(x, z, s / n); }
        l.apply();
        for (int z = l.z0; z <= l.z1; z++) for (int x = l.x0; x <= l.x1; x++) { double e = reach(x, z); if (e < 0 || Math.hypot(x - CX, z - CZ + 1) < 12.6 || (g.occ(x, z) & ~G.SOFT & ~G.PAD) != 0) continue; int y = g.hi(x, z); double st = 0; for (int[] d : WildKit.D4) st = Math.max(st, Math.abs(g.h(x + d[0], z + d[1]) - y)); if (st > 1 || !g.air(x, y + 1, z) || y < 74) continue; int k = Math.floorMod((int) Math.floor(x * .42 + z * .907), 24); g.mark(x, z, G.KEEP); if (k % 4 == 3) { g.set(x, y, z, Mix.of("~moss_block*2|grass_block*2|coarse_dirt").at(x, y, z)); continue; } g.set(x, y, z, "grass_block"); if (G.rnd(x, 1, z, 442) < .93) g.set(x, y + 1, z, Mix.of(c[k / 4]).at(x, y + 1, z)); else g.set(x, y + 1, z, "short_grass"); }
    }
    /** 花田范围：以风车为心，东侧收窄以让出山路。 */
    static double reach(int x, int z) { double dx = x - CX, dz = z - CZ, r = 24 + 3 * G.noise(x * .08, z * .08, 443) - (dx > 0 ? dx * .35 : 0); return r - Math.hypot(dx, dz * 1.15); }
}
