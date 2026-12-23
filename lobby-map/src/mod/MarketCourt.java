package mod;

import lobby.*;

/** 泉庭与台阶巷：巷口拱门、晾衣绳、花架、壁泉、橄榄树与棋盘桌。除壁泉外均以世界坐标书写。 */
final class MarketCourt {
    static final String PAVE = "~stone_bricks*3|polished_andesite*2|andesite*2|mossy_stone_bricks", CS = "cut_sandstone", SS = "smooth_sandstone", HEDGE = "~azalea_leaves*4|flowering_azalea_leaves*2|oak_leaves*2", OAK = "stripped_oak_log", LT = "light_blue_glazed_terracotta";
    static final String STREET = "~polished_andesite*4|andesite*3|stone_bricks*3|cracked_stone_bricks*.4", STREET_SLAB = "~polished_andesite_slab*4|andesite_slab*3|stone_brick_slab*3", LANE = "~mossy_stone_bricks|stone_bricks*3|andesite*2|polished_andesite*2", LANE_SLAB = "~stone_brick_slab*3|andesite_slab*2|polished_andesite_slab*2";

    static void build(G g, Terrain t) {
        Pen w = new Pen(g, 0, 0, 0); pave(g, w); fountain(Pen.site(g, 103, 80, 2, "west")); olive(g, w); chess(w); arbour(w); beds(w); gate(w, 91, 96, 10, 81); mouth(g, t); lane(g, w);
        Meta.add("poi", "泉庭", 97.5, 81, 2.5, -90, "台阶巷中段的小院，有壁泉、花架和棋盘桌");
    }

    /** 院内铺地与四缘绿篱。 */
    static void pave(G g, Pen w) {
        for (int x = 87; x <= 104; x++) for (int z = -5; z <= 10; z++) { int o = g.occ(x, z); if ((o & G.PAD) == 0 || (o & G.ROAD) != 0 || g.hi(x, z) != 80) continue; double d = Math.hypot(x - 95.5, z - 2.5); w.set(x, 80, z, Math.abs(d - 6.4) < .5 ? CS : PAVE); g.mark(x, z, G.KEEP);
            boolean edge = false; for (int[] q : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g.hi(x + q[0], z + q[1]) == 79 && (g.occ(x + q[0], z + q[1]) & (G.PAD | G.ROAD)) == 0) edge = true; if (edge) { w.set(x, 80, z, "grass_block"); w.fill(x, 81, z, x, x < 90 ? 83 : 82, z, HEDGE); } }
    }

    /** 靠台地挡墙的三孔壁泉与半圆水池，水面与院子铺地齐平，进院就能看见三股泉水落入池中。局部坐标：z=0 为泉墙，水池在 z 1..4。 */
    static void fountain(Pen p) {
        for (int x = -4; x <= 4; x++) for (int z = 1; z <= 4; z++) { double o = (x * x + z * z) / 19.4, i = (x * x + z * z) / 11.6; if (o > 1) continue; if (i <= 1) p.set(x, -1, z, "prismarine_bricks"); p.set(x, 0, z, i <= 1 ? "water" : CS); p.fill(x, 1, z, x, 4, z, "air"); }
        p.fill(-4, 0, -1, 4, 5, -1, LT); p.fill(-4, -1, 0, 4, 5, 0, CS); for (int x : new int[]{-4, -2, 2, 4}) { p.fill(x, 1, 0, x, 3, 0, SS); p.set(x, 4, 0, "chiseled_sandstone"); } for (int x : new int[]{-3, -1, 0, 1, 3}) p.set(x, 4, 0, LT);
        // 孔洞与出水
        p.clear(-1, 1, 0, 1, 3, 0); p.set(-1, 3, 0, SS + "_stairs[facing=west,half=top]"); p.set(1, 3, 0, SS + "_stairs[facing=east,half=top]"); for (int x : new int[]{-3, 3}) p.clear(x, 1, 0, x, 2, 0); for (int x : new int[]{-3, -1, 0, 1, 3}) { p.set(x, -1, 0, "prismarine_bricks"); p.set(x, 0, 0, "water"); }
        p.set(0, 3, -1, "water"); p.set(0, 3, 0, "water[level=1]"); p.fill(0, 1, 0, 0, 2, 0, "water[level=8]"); for (int x : new int[]{-3, 3}) { p.set(x, 2, -1, "water"); p.set(x, 2, 0, "water[level=1]"); p.set(x, 1, 0, "water[level=8]"); } for (int[] c : new int[][]{{-2, 1}, {2, 1}, {0, 2}}) p.set(c[0], -1, c[1], "sea_lantern"); p.set(-1, 1, 2, "lily_pad"); p.set(2, 1, 2, "lily_pad");
        // 压顶、花瓶与花球
        for (int x = -4; x <= 4; x++) { p.set(x, 5, 1, SS + "_stairs[facing=north,half=top]"); p.set(x, 5, 0, SS); } for (int x : new int[]{-4, 4}) p.set(x, 6, 0, "flowering_azalea_leaves"); for (int x : new int[]{-2, 2}) p.set(x, 6, 0, "potted_flowering_azalea_bush"); p.set(0, 6, 0, "decorated_pot");
    }

    /** 老橄榄树与环形石座。 */
    static void olive(G g, Pen w) {
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { int m = Math.max(Math.abs(a), Math.abs(b)), x = 92 + a, z = -2 + b; if (Math.abs(a) + Math.abs(b) == 4) continue; if (m == 2) w.set(x, 81, z, "stone_brick_stairs[facing=" + (Math.abs(a) == 2 ? a > 0 ? "west" : "east" : b > 0 ? "north" : "south") + "]"); else { w.set(x, 81, z, "grass_block"); if (m == 1) w.set(x, 82, z, MarketKit.pick(w, x, 82, z, "azure_bluet", "oxeye_daisy", "lily_of_the_valley", "short_grass", "white_tulip")); } }
        Flora.olive(g, 92, 81, -2);
    }

    /** 大棋盘桌：黑白石板为格，蜡烛为子。 */
    static void chess(Pen w) {
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) { String m = (i + j & 1) == 0 ? "smooth_quartz" : "polished_blackstone"; boolean c = (i == 0 || i == 3) && (j == 0 || j == 3); w.set(89 + i, 81, 3 + j, c ? m + "_stairs[facing=" + (j == 0 ? "north" : "south") + ",half=top]" : m + "_slab[type=top]"); }
        int[][] q = {{0, 0, 3, 1}, {2, 0, 1, 1}, {3, 1, 2, 1}, {1, 1, 1, 1}, {0, 3, 2, 0}, {1, 3, 3, 0}, {3, 3, 1, 0}, {2, 2, 1, 0}}; for (int[] c : q) w.set(89 + c[0], 82, 3 + c[1], (c[3] == 1 ? "black" : "white") + "_candle[candles=" + c[2] + "]");
        for (int x = 90; x <= 91; x++) { Kit.chair(w, x, 81, 2, "south", "spruce"); Kit.chair(w, x, 81, 7, "north", "spruce"); }
    }

    /** 跨在巷路上的花架，净高四格。 */
    static void arbour(Pen w) {
        for (int z : new int[]{-5, -3, -1}) { for (int x : new int[]{95, 100}) { w.set(x, 81, z, CS); w.fill(x, 82, z, x, 84, z, "stripped_oak_wood"); } w.fill(94, 85, z, 101, 85, z, OAK + "[axis=x]"); }
        for (int x : new int[]{95, 100}) w.fill(x, 86, -6, x, 86, 0, OAK + "[axis=z]"); for (int x = 93; x <= 102; x++) for (int z = -7; z <= 1; z++) { boolean side = x <= 94 || x >= 101, end = z < -6 || z > 0; double r = MarketKit.rnd(w, x, 86, z, 91); String m = "~cherry_leaves*5|flowering_azalea_leaves*2|azalea_leaves*1.5"; if (!end && r < .86) w.setIfAir(x, 86, z, m); if (!side && !end && r > .3 && r < .8) w.setIfAir(x, 87, z, m); if (side && !end && r < .6 && x > 93 && x < 102) { w.setIfAir(x, 85, z, m); if (r < .3) w.setIfAir(x, 84, z, m); } }
        for (int[] c : new int[][]{{98, -5}, {97, -3}, {98, -1}}) MarketKit.lantern(w, c[0], 84, c[1]);
    }

    /** 花圃、长椅与庭院灯。 */
    static void beds(Pen w) {
        for (int x = 97; x <= 104; x++) for (int z = 7; z <= 10; z++) { boolean bed = z >= 9 && x >= 98 || x >= 102; if (!bed || w.g.hi(x, z) != 80 || !w.air(x, 81, z)) continue; w.set(x, 80, z, "grass_block"); w.set(x, 81, z, MarketKit.pick(w, x, 81, z, "pink_tulip", "white_tulip", "allium", "azure_bluet", "cornflower", "lily_of_the_valley")); }
        for (int x = 101; x <= 104; x++) for (int z = -4; z <= -3; z++) if (w.g.hi(x, z) == 80 && w.air(x, 81, z)) { w.set(x, 80, z, "grass_block"); w.set(x, 81, z, MarketKit.pick(w, x, 81, z, "allium", "cornflower", "white_tulip")); }
        w.fill(102, 81, 9, 102, 83, 9, "oak_wood"); MarketKit.leaves(w, 102, 84.6, 9, 2.3, 1.7, 2.3, "~flowering_azalea_leaves*3|azalea_leaves*2"); Kit.bench(w, 98, 81, 8, 3, "north", "spruce"); for (int[] c : new int[][]{{97, 7}, {88, 2}, {101, -2}}) Kit.lamp(w, c[0], 81, c[1], 2);
        for (int z = 7; z <= 8; z++) for (int y = 81; y <= 84; y++) if (w.g.hi(105, z) == 84 && w.air(104, y, z) && MarketKit.rnd(w, 104, y, z, 92) < .7) w.set(104, y, z, "vine[east=true]");
        for (int x = 87; x <= 88; x++) for (int z = -1; z <= 1; z++) if (x == 88) w.set(x, 81, z, "spruce_stairs[facing=west]");
    }

    /** 跨路石拱：立柱在 xl、xr，路面脚底高 y，拱下正中一对灯。 */
    static void gate(Pen w, int xl, int xr, int z, int y) {
        for (int x : new int[]{xl, xr}) { w.fill(x, y - 3, z, x, y, z, "chiseled_stone_bricks"); w.fill(x, y + 1, z, x, y + 3, z, "stone_bricks*3|mossy_stone_bricks"); w.set(x, y + 4, z, CS); w.set(x, y + 5, z, "flowering_azalea_leaves"); w.mark(x, z, G.KEEP); }
        for (int x = xl + 1; x < xr; x++) { w.set(x, y + 4, z, "stone_bricks*3|mossy_stone_bricks"); w.set(x, y + 5, z, SS + "_slab"); } w.set(xl + 1, y + 3, z, "stone_brick_stairs[facing=west,half=top]"); w.set(xr - 1, y + 3, z, "stone_brick_stairs[facing=east,half=top]");
        int m = (xl + xr) / 2; for (int x = m; x <= m + 1; x++) MarketKit.lantern(w, x, y + 3, z);
    }

    /** 巷口：街面沿用集市弯街的坡度与铺面，街边以内先接一段平台，再每两格升半级直到石拱；两侧各低半级收边。 */
    static void mouth(G g, Terrain t) {
        int r = 0; while (!Plan.ROADS[r].id.equals("market")) r++; Plan.Road road = Plan.ROADS[r]; Spline.Field f = t.roadF[r]; double half = road.w / 2.0;
        for (int x = 86; x <= 93; x++) for (int z = 22; z <= 34; z++) { int c = G.col(x, z); if ((g.occ[c] & G.ROAD) == 0) continue;
            if (f.dist[c] <= half) { boolean e = f.dist[c] > half - 1; lay(g, x, z, road.sp.y[f.i[c]], e ? CS : STREET, e ? CS + "_slab" : STREET_SLAB); }
            else if (x >= 88 && z <= 30) lay(g, x, z, Math.max(76, 78 - (z - 21) / 2 * .5 - (x == 88 || x == 93 ? .5 : 0)), LANE, LANE_SLAB); }
    }
    /** 铺一格路面：h 为设计高度，带半格时上覆半砖。 */
    static void lay(G g, int x, int z, double h, String full, String slab) { int y = (int) Math.floor(h + 1e-4); for (int k = y + 1; k <= y + 4; k++) g.set(x, k, z, "air"); g.set(x, y - 1, z, "stone"); g.set(x, y, z, full); if (h - y > .25) g.set(x, y + 1, z, slab); g.h[G.col(x, z)] = (float) h; }

    /** 台阶巷下段：填平洼地、巷口拱门、墙边盆栽与晾衣绳；上段点缀花丛与路灯。 */
    static void lane(G g, Pen w) {
        for (int x = 94; x <= 99; x++) for (int z = 18; z <= 21; z++) if (g.hi(x, z) < 79 || z == 21) { MarketKit.ground(g, x, z, 79, x == 94 || z == 21 ? CS : "grass_block"); if (z == 21) { w.fill(x, 74, z, x, 78, z, "~stone_bricks*3|andesite*2|mossy_stone_bricks"); w.set(x, 80, z, x == 94 || x == 97 ? CS : "sandstone_wall"); } else if (x == 94) w.fill(x, 76, z, x, 78, z, "stone_bricks"); }
        for (int[] c : new int[][]{{97, 19}, {98, 20}, {99, 20}}) if (!w.air(c[0], 80, c[1])) w.set(c[0], 80, c[1], "air"); w.set(94, 81, 21, "lantern");
        gate(w, 88, 93, 21, 79);
        // 墙边盆栽
        w.set(89, 80, 13, "composter[level=8]"); w.set(89, 81, 13, "flowering_azalea_leaves"); w.set(89, 80, 14, "potted_red_tulip"); w.set(89, 80, 16, "decorated_pot"); w.set(89, 80, 17, "potted_fern"); w.set(90, 80, 12, "potted_pink_tulip"); w.set(94, 80, 15, "composter[level=8]"); w.set(94, 81, 15, "azalea_leaves");
        // 晾衣绳
        String[][] cloth = {{"white", "stripe_top:light_blue"}, {"light_blue", "stripe_bottom:white"}, {"white", null}, {"yellow", "stripe_middle:white"}, {"pink", "stripe_top:white"}, {"white", "stripe_center:red"}, {"lime", "stripe_bottom:white"}}; int n = 0;
        for (int z : new int[]{12, 15}) { for (int x : new int[]{96, 103}) { w.fill(x, 80, z, x, 82, z, "spruce_fence"); g.mark(x, z, G.KEEP); } for (int x = 97; x <= 102; x++) { w.set(x, 82, z, "iron_chain[axis=x]"); g.mark(x, z + 1, G.KEEP); g.mark(x, z, G.KEEP); if ((x + z) % 5 == 3) continue; String[] c = cloth[n++ % cloth.length]; if (c[1] == null) Txt.banner(w, x, 82, z + 1, "south", c[0]); else Txt.banner(w, x, 82, z + 1, "south", c[0], c[1]); } }
        w.set(98, 80, 17, "water_cauldron[level=3]"); w.set(97, 80, 17, "barrel[facing=up]"); w.set(97, 81, 17, "white_carpet"); for (int x = 97; x <= 98; x++) g.mark(x, 17, G.KEEP);
        // 上段右侧
        for (int[] c : new int[][]{{101, -8}, {102, -17}}) { int h = g.hi(c[0], c[1]); w.set(c[0], h, c[1], "stone_bricks"); Kit.lamp(w, c[0], h + 1, c[1], 2); g.mark(c[0], c[1], G.KEEP); } for (int[] c : new int[][]{{103, -11}, {103, -15}, {103, -6}}) { Flora.bush(g, c[0], g.hi(c[0], c[1]), c[1], 1.5, Mix.of("flowering_azalea_leaves*3|azalea_leaves*3|cherry_leaves*2")); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) g.mark(c[0] + a, c[1] + b, G.KEEP); }
    }
}
