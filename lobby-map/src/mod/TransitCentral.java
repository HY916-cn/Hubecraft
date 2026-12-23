package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 1 号站：中央广场站。白石门楼、双坡铜顶玻璃雨棚与候车厅；南侧为面海候车露台。 */
final class TransitCentral {
    static final int X0 = 18, X1 = 48, CZ = 57, HX0 = 26, HX1 = 40, HZ = 41; // 雨棚东西端、屋脊、候车厅
    static final String W = "smooth_quartz", TR = "smooth_sandstone", TC = "cut_sandstone", PL = "polished_andesite";
    static Pen w; static Line l;

    static void build(Terrain t) {
        w = new Pen(g, 0, 0, 0); l = new Line(t, 33, 57.4, 1); ground(); hall(); shed(); front(); eastGable(); furnish(); terrace();
        Meta.add("station", NAME[0], 33.5, 77, 50.5, 0, l.note() + "；南北两侧站台面 y=76，长 31 格");
    }

    static void ground() {
        for (int x = 17; x <= 49; x++) { int n = 53, s = 61; while (!l.clear(x, n)) n--; while (!l.clear(x, s)) s++; // 南北台沿所在行
            for (int z = 44; z <= 71; z++) { if (Math.abs(l.o(x, z)) <= 3.6) continue; g.mark(x, z, G.BUILD); for (int y = 76; y <= 94; y++) g.set(x, y, z, G.AIR); g.set(x, 75, z, "stone_bricks"); boolean plat = z >= 48 && z <= 66, end = x == 17; int e = z < CZ ? n - z : z - s; if (e < 0) continue; if (!plat) { g.set(x, 75, z, z > 66 ? "~smooth_stone*4|polished_andesite*4|andesite*1.5" : "grass_block"); continue; } g.set(x, 76, z, end ? "smooth_stone_slab" : pave(l, x, z, tiles(x, z, "smooth_stone", PL))); if (!end) g.h[G.col(x, z)] = 76; if (x == 49 && e > 0) rail(76, z, z == 48 || z == 66 || e == 1); } }
    }
    /** 站台与露台东端的石栏，y 为地面。 */
    static void rail(int y, int z, boolean post) { g.set(49, y + 1, z, post ? TC : "sandstone_wall"); if (post) g.set(49, y + 2, z, LAMP); }

    // ---------- 雨棚 ----------
    static boolean rib(int x) { return Math.floorMod(x - X0, 5) == 0; }
    static void shed() {
        for (int x = X0 + 1; x <= X1 + 1; x++) { boolean r = rib(x); for (int dz = 2; dz <= 11; dz++) for (int s = -1; s <= 1; s += 2) { int z = CZ + dz * s; if (s < 0 && x >= HX0 - 1 && x <= HX1 + 1 && dz > 9) continue; int i = 11 - dz, y = 82 + i / 2; boolean top = i % 2 == 1, gl = !r && dz >= 4 && dz <= 9 && x <= X1;
                    if (gl) { g.set(x, y, z, "glass"); continue; } if (r && x <= X1) { if (top) g.set(x, y, z, CU); else { g.set(x, y, z, CU + "_slab[type=bottom]"); g.set(x, y - 1, z, CU + "_slab[type=top]"); } } else g.set(x, y, z, Kit.TEAL.slab(top ? "top" : "bottom")); }
            // 屋脊气楼
            for (int s = -1; s <= 1; s += 2) { g.set(x, 87, CZ + 2 * s, r ? CU : "glass_pane"); g.set(x, 88, CZ + 2 * s, Kit.TEAL.slab("bottom")); g.set(x, 88, CZ + s, Kit.TEAL.slab("top")); } g.set(x, 89, CZ, Kit.TEAL.slab("bottom")); g.set(x, 88, CZ, Kit.TEAL.slab("top"));
            for (int s = -1; s <= 1; s += 2) if (x <= X1 && !(s < 0 && x >= HX0 - 1 && x <= HX1 + 1)) g.set(x, 82, CZ + 9 * s, r ? "waxed_oxidized_chiseled_copper" : CU);
            if (r && x < X1) { for (int dz = -8; dz <= 8; dz++) if (g.air(x, 83, CZ + dz)) g.set(x, 83, CZ + dz, "iron_chain[axis=z]"); for (int s = -1; s <= 1 && x != 33; s += 2) { int z = CZ + 7 * s; g.set(x, 83, z, CU + "_slab[type=top]"); g.set(x, 82, z, "iron_chain"); g.set(x, 81, z, "iron_chain"); g.set(x, 80, z, LAMP + "[hanging=true]"); } g.set(x, 86, CZ - 1, CU + "_slab[type=top]"); g.set(x, 86, CZ + 1, CU + "_slab[type=top]"); g.set(x, 86, CZ, "ochre_froglight"); } }
        for (int x : new int[]{28, 38, 48}) column(x, CZ + 9); column(48, CZ - 9);
    }
    static void column(int x, int z) { g.set(x, 76, z, PL); g.set(x, 77, z, "chiseled_quartz_block"); for (int y = 78; y <= 81; y++) g.set(x, y, z, CU); for (String[] d : new String[][]{{"1", "0", "west"}, {"-1", "0", "east"}, {"0", "1", "north"}, {"0", "-1", "south"}}) { int a = x + Integer.parseInt(d[0]), b = z + Integer.parseInt(d[1]); if (a <= X1) g.set(a, 81, b, CU + "_stairs[half=top,facing=" + d[2] + "]"); } }

    // ---------- 西端门楼 ----------
    /** 半圆扇窗门楼：横楣正中挂站名牌，扇窗正中为两面可见的站钟，两侧石墩。 */
    static void front() {
        for (int z = 46; z <= 68; z++) { int dz = Math.abs(z - CZ); if (dz >= 9) { for (int y = 75; y <= 86; y++) for (int x = 17; x <= 18; x++) g.set(x, y, z, y <= 77 ? PL : y == 78 || y == 86 ? TR : dz != 10 && (y & 1) == 0 ? TC : W); continue; }
            for (int y = 80; y <= 92; y++) { double r = Math.hypot(dz, y - 80); if (r > 11.4) continue; double an = Math.toDegrees(Math.atan2(y - 80, dz)); boolean in = r <= 8.6;
                if (y < 82) continue; if (y <= 83 && in) { g.set(17, y, z, W); g.set(18, y, z, y == 83 ? CU : TR); continue; }
                if (in) { g.set(18, y, z, Math.abs(an - 90) < 1 || Math.abs(an - 58) < 4.5 || Math.abs(an - 34) < 4.5 || r > 7.7 ? W : "light_blue_stained_glass"); continue; } g.set(18, y, z, W); if (r <= 9.75) g.set(17, y, z, TC); else if (r > 10.45) { g.set(17, y, z, TR); if (Math.hypot(dz, y - 79) > 11.4) for (int x = 17; x <= 18; x++) g.set(x, y + 1, z, CU + "_slab[type=bottom]"); } } }
        for (int s = -1; s <= 1; s += 2) { int z = CZ + 10 * s; for (int a = 17; a <= 19; a++) for (int b = -2; b <= 2; b++) g.set(a, 87, z + b, a == 19 || Math.abs(b) == 2 ? CU + "_slab[type=bottom]" : CU); for (int a = 17; a <= 18; a++) { g.set(a, 88, z, TC); g.set(a, 89, z, a == 17 ? LAMP : TC + "_slab"); } for (int y = 82; y <= 84; y++) { int zz = CZ + 9 * s; g.set(17, y, zz, W); } }
        clock(Pen.site(g, 18, 0, CZ, "west"), 0, 86, 0); clock(Pen.site(g, 18, 0, CZ, "east"), 0, 86, 0); for (int x = 17; x <= 18; x++) { g.set(x, 90, CZ, "gold_block"); g.set(x, 91, CZ, TC); g.set(x, 92, CZ, x == 17 ? ROD : CU + "_slab[type=bottom]"); }
        sign(Pen.site(g, 17, 0, CZ, "west"), 0, 82, 1, 0);
        // 北侧端墙接广场挡墙
        for (int z = 44; z <= 45; z++) for (int y = 75; y <= 82; y++) for (int x = 17; x <= 18; x++) g.set(x, y, z, y <= 77 ? PL : y == 82 ? TR : W);
        for (int s = -1; s <= 1; s += 2) { int z = CZ + 10 * s; for (int y = 79; y <= 80; y++) g.set(17, y, z, G.AIR); g.set(17, 79, z, LAMP); }
    }
    /** 东端玻璃山墙。 */
    static void eastGable() {
        for (int dz = -8; dz <= 8; dz++) { int z = CZ + dz, a = Math.abs(dz), top = a < 2 ? 87 : 82 + (11 - a) / 2 - 1; g.set(X1, 82, z, CU); for (int y = 83; y <= top; y++) if (g.air(X1, y, z) || a >= 2) g.set(X1, y, z, a % 3 == 0 ? CU : "glass"); }
        for (int s = -1; s <= 1; s += 2) g.set(X1, 86, CZ + s, "glass"); g.set(X1, 82, CZ - 9, "waxed_oxidized_chiseled_copper"); g.set(X1, 82, CZ + 9, "waxed_oxidized_chiseled_copper");
    }

    // ---------- 候车厅 ----------
    static void hall() {
        Pen p = Pen.site(g, 33, 76, 47, "south"); // 局部：x −7..7，z −6..0
        for (int x = HX0; x <= HX1; x++) for (int z = HZ; z <= 47; z++) { g.mark(x, z, G.BUILD); g.h[G.col(x, z)] = 76; for (int y = 76; y <= 94; y++) g.set(x, y, z, G.AIR); }
        p.fill(-7, -4, -6, 7, -1, 0, "stone_bricks"); p.fill(-6, 0, -5, 6, 0, 0, W); for (int x = -6; x <= 6; x++) for (int z = -5; z <= -1; z++) p.set(x, 0, z, (x + z & 1) == 0 ? "polished_diorite" : PL);
        p.walls(-7, 0, -6, 7, 0, 0, PL); p.fill(-6, 0, 0, 6, 0, 0, W); p.walls(-7, 1, -6, 7, 9, 0, W); p.walls(-7, -1, -6, 7, 0, -6, PL); Kit.quoins(p, -7, -6, 7, 0, 1, 9, TC); p.ring(-7, 6, -6, 7, 0, TR); p.ring(-7, 9, -6, 7, 0, TR); Kit.cornice(p, -7, -6, 7, 0, 9, "smooth_sandstone");
        // 三联门洞：两格高的门楣留给站名牌，其上为高窗
        p.fill(-6, 5, 0, 6, 6, 0, W); for (int x = -6; x <= 6; x += 4) p.fill(x, 1, 0, x, 4, 0, TC); for (int c = -4; c <= 4; c += 4) { p.fill(c - 1, 1, 0, c + 1, 4, 0, "air"); for (int s = -1; s <= 1; s += 2) p.set(c + s, 4, 0, TR + "_stairs[half=top,facing=" + (s < 0 ? "west" : "east") + "]"); p.fill(c - 1, 7, 0, c + 1, 8, 0, "light_blue_stained_glass"); }
        // 侧窗与背面壁龛
        for (int q = 1; q <= 3; q += 2) { Pen f = q == 1 ? p.at(-7, 0, -3).turn(1) : p.at(7, 0, -3).turn(3); arch(f, 0, 3, 0, 1, 2, "light_blue_stained_glass", TC); f.fill(-2, 2, 0, 2, 2, 0, TR); }
        Pen b = p.at(0, 0, -6).turn(2); for (int c = -4; c <= 4; c += 4) for (int x = -2; x <= 2; x++) for (int y = 3; y <= 9; y++) { double d = y < 7 ? Math.abs(x) : Math.hypot(x, y - 6.2); if (d <= 1.6) b.set(c + x, y, 1, "~azalea_leaves*3|flowering_azalea_leaves*2"); else if (d <= 2.75 && y < 9) b.set(c + x, y, 1, y == 3 || y == 6 ? TR : TC); }
        for (int x = -2; x <= 2; x += 4) b.set(x, 5, 2, "lantern[hanging=true]"); for (int x = -2; x <= 2; x += 4) b.set(x, 6, 2, TR + "_slab[type=bottom]");
        // 天花与屋顶
        p.fill(-6, 9, -5, 6, 9, -1, "stripped_birch_log[axis=z]"); for (int x = -4; x <= 4; x += 4) p.fill(x, 9, -5, x, 9, -1, "stripped_spruce_log[axis=z]"); Kit.lowHip(p, -7, -6, 7, 0, 10, Kit.TEAL, 1);
        p.fill(-2, 12, -3, 2, 12, -3, CU); p.set(-2, 13, -3, ROD); p.set(2, 13, -3, ROD);
        // 后墙三联拱窗，窗外是背面壁龛的花篱
        for (int c = -4; c <= 4; c += 4) arch(p, c, 3, -6, 1, 3, "light_blue_stained_glass", TC); p.fill(-6, 2, -6, 6, 2, -6, TR);
        // 窗下通长的候车长椅，门两侧各一盆花木，中间敞开
        for (int x = -6; x <= 6; x += 4) p.set(x, 9, -3, "ochre_froglight"); for (int x = -4; x <= 4; x += 4) { p.set(x, 8, -3, "iron_chain"); p.set(x, 7, -3, "lantern[hanging=true]"); }
        Kit.bench(p, -5, 1, -5, 11, "south", "spruce"); for (int s = -1; s <= 1; s += 2) Kit.plant(p, 6 * s, 1, -1, 1);
    }
    // ---------- 陈设 ----------
    static void furnish() {
        // 候车厅两侧花园，花前各一张长椅，东侧长椅上方为线路图
        for (int[] q : new int[][]{{19, 25}, {41, 47}}) { int a = q[0], b = q[1], c = (a + b) / 2; for (int x = a; x <= b; x++) { g.set(x, 76, 48, PL); g.set(x, 76, 47, TC); for (int z = 44; z <= 46; z++) { g.set(x, 76, z, "grass_block"); g.set(x, 77, z, z == 44 ? "~azalea_leaves*3|flowering_azalea_leaves*2" : G.rnd(x, 1, z, 7) < .8 ? "~pink_tulip|allium|oxeye_daisy|white_tulip" : "short_grass"); } g.set(x, 78, 44, G.rnd(x, 2, 44, 7) < .6 ? "~azalea_leaves*3|flowering_azalea_leaves*2" : "air"); }
            if (a > 33) map(c, 76, 47, "south", 0, "spruce", null); else Kit.bench(w, c - 1, 77, 47, 3, "south", "spruce"); }
        // 南站台：柱间长椅，两侧留出通往露台的踏步
        for (int c : new int[]{23, 33, 43}) Kit.bench(w, c - 1, 77, 66, 3, "north", "spruce");
        // 两侧站台正中的站名牌：北侧在候车厅门楣，南侧在两柱之间的横梁
        sign(Pen.site(g, 33, 0, 47, "south"), 0, 81, 1, 0); sign(Pen.site(g, 33, 0, 66, "north"), 0, 81, 1, 0);
    }
    /** 面海露台：正中留给海景，长椅与橄榄树相间。 */
    static void terrace() {
        for (int x = 17; x <= 49; x++) { if (x > 18) g.set(x, 76, 67, "smooth_stone_slab"); for (int z = 72; z <= 73; z++) { for (int y = 71; y <= 74; y++) g.set(x, y, z, "stone_bricks"); g.set(x, 75, z, TC); g.h[G.col(x, z)] = 75; g.mark(x, z, G.BUILD); for (int y = 76; y <= 79; y++) g.set(x, y, z, G.AIR); } boolean post = Math.floorMod(x - 17, 8) == 0; g.set(x, 76, 73, post ? TC : "sandstone_wall"); if (post) g.set(x, 77, 73, "lantern"); } for (int z = 67; z <= 72; z++) rail(75, z, false);
        for (int x : new int[]{21, 33, 45}) { Kit.bench(w, x - 1, 76, 70, 3, "south", "birch"); }
        for (int x : new int[]{27, 39}) { for (int a = -1; a <= 1; a++) for (int b = 0; b <= 2; b++) { boolean e = a != 0 || b != 1; g.set(x + a, 76, 69 + b, e ? "smooth_sandstone_stairs[facing=" + (b == 0 ? "south" : b == 2 ? "north" : a < 0 ? "east" : "west") + "]" : "grass_block"); } Flora.olive(g, x, 76, 70); }
    }
}
