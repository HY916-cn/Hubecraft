package mod;

import lobby.*;

/** 集市弯街的街景：门架、灯串、街心灯柱、四个摊位、花坛、树座与路灯。世界坐标书写，摊位用各自的局部坐标。 */
final class MarketStreet {
    static final String PAVE = "~stone_bricks*3|polished_andesite*2|smooth_stone*2|andesite", LOG = "stripped_dark_oak_log", BASE = "chiseled_stone_bricks";
    static final String[] PAPER = {"ochre_froglight", "pearlescent_froglight", "ochre_froglight", "verdant_froglight"}, FLAG = {"red", "yellow", "light_blue", "orange", "lime", "pink"};

    static void build(G g) {
        Pen w = new Pen(g, 0, 0, 0); sconces(w); entry(w); beds(w); hub(w); masts(w);
        rope(w, 55, 87, 5, false, 11, 0); rope(w, 67, 86, 12, false, 8, 1); rope(w, 80, 85, 17, false, 15, 3); rope(w, 81, 85, 32, true, 14, 1); rope(w, 78, 85, 32, true, 2, 1); rope(w, 85, 83, 42, true, 15, 0); rope(w, 101, 79, 66, true, 7, 0);
        fruit(Pen.site(g, 85, 77, 21, "west")); cloth(Pen.site(g, 73, 78, 26, "east")); spice(Pen.site(g, 62, 79, 19, "east")); lights(Pen.site(g, 96, 75, 36, "west"));
        tree(w, 58, 79, 6, "cherry_log", 4, 2.4, "~cherry_leaves*6|flowering_azalea_leaves"); tree(w, 91, 74, 50, "oak_log", 4, 2.7, "~oak_leaves*3|azalea_leaves*2|flowering_azalea_leaves"); tree(w, 107, 72, 58, "birch_log", 5, 2.2, "~birch_leaves*5|azalea_leaves");
        Kit.lamp(w.at(87, 76, 40).turn(3), 0, 0, 0, 0); Kit.lamp(w.at(100, 75, 44).turn(1), 0, 0, 0, 0); w.set(96, 73, 56, "stone_bricks"); Kit.lamp(w.at(96, 74, 56).turn(3), 0, 0, 0, 0); g.mark(96, 56, G.KEEP); Kit.bench(w, 101, 75, 44, 3, "south", "spruce"); rail(w);
    }

    /** 民居门灯改挂在完整方块下。 */
    static void sconces(Pen w) { for (int[] c : new int[][]{{64, 80, 21}, {64, 81, 5}, {85, 79, 17}, {99, 77, 42}, {109, 74, 64}}) { String s = G.name(w.g.get(c[0], c[1] + 1, c[2])); if (G.name(w.g.get(c[0], c[1], c[2])).equals("lantern") && s.endsWith("_stairs")) w.set(c[0], c[1] + 1, c[2], s.startsWith("quartz") ? "quartz_block" : s.substring(0, s.length() - 7)); } }

    /** 街口门架，横梁离地六格。 */
    static void entry(Pen w) {
        MarketKit.ground(w.g, 45, 13, 79, PAVE); for (int z : new int[]{5, 13}) { w.set(45, 80, z, BASE); w.fill(45, 81, z, 45, 85, z, LOG); w.set(45, 87, z, "lantern"); w.mark(45, z, G.KEEP); } w.fill(45, 86, 4, 45, 86, 14, LOG + "[axis=z]"); w.set(45, 85, 6, "dark_oak_stairs[facing=north,half=top]"); w.set(45, 85, 12, "dark_oak_stairs[facing=south,half=top]");
        w.fill(45, 87, 8, 45, 87, 10, "dark_oak_planks"); w.set(45, 87, 7, "dark_oak_stairs[facing=south]"); w.set(45, 87, 11, "dark_oak_stairs[facing=north]"); for (int z = 8; z <= 10; z++) w.set(45, 88, z, "dark_oak_slab"); for (int z : new int[]{7, 11}) MarketKit.lantern(w, 45, 85, z); for (int s = -1; s <= 1; s += 2) { String f = s < 0 ? "west" : "east"; Txt.wall(w, 45 + s, 87, 9, f, "dark_oak", "yellow", true, "", s < 0 ? "集市弯街" : "往出生广场"); int n = 0; for (int z : new int[]{6, 7, 11, 12}) Txt.banner(w, 45 + s, 86, z, f, FLAG[n], "triangle_bottom:" + FLAG[(n++ + 3) % 6]); }
        MarketKit.leaves(w, 45, 86.8, 4.6, 1.5, 1.3, 1.7, MarketKit.BLOOM);
    }

    /** 灯串：自起点沿 x 或 z 方向 n 格，纸灯与彩旗相间；两端由调用者保证接在实心方块上。 */
    static void rope(Pen w, int x, int y, int z, boolean ax, int n, int k0) {
        for (int i = 0; i < n; i++) { int px = ax ? x + i : x, pz = ax ? z : z + i, k = (i + k0) % 4; w.set(px, y, pz, k == 2 ? PAPER[(i + k0) / 4 % 4] : "iron_chain[axis=" + (ax ? "x" : "z") + "]"); if (k != 0) continue; int f = Math.floorMod((i + k0) / 4 + x + z, 6); if (ax) Txt.banner(w, px, y, pz + 1, "south", FLAG[f], "triangle_bottom:white"); else Txt.banner(w, px + 1, y, pz, "east", FLAG[f], "triangle_bottom:white"); }
    }

    /** 灯串立柱：双臂路灯，柱头换成实木以承链。 */
    static void masts(Pen w) {
        int[][] m = {{67, 80, 11, 0, 79}, {67, 80, 20, 0, 79}, {100, 73, 66, 1, 72}, {108, 73, 66, 1, 72}}; for (int[] c : m) { MarketKit.ground(w.g, c[0], c[2], c[4], PAVE); w.set(c[0], c[1], c[2], "stone_bricks"); Pen p = w.at(c[0], c[1] + 1, c[2]).turn(c[3]); Kit.lamp(p, 0, 0, 0, 1); p.set(0, 5, 0, LOG); }
    }

    /** 街心灯柱：三向灯串在此汇合，柱脚一圈木座。 */
    static void hub(Pen w) {
        for (int x = 79; x <= 81; x++) for (int z = 31; z <= 33; z++) MarketKit.ground(w.g, x, z, 76, PAVE); seat(w, 80, 77, 32); w.set(80, 77, 32, BASE); w.fill(80, 78, 32, 80, 85, 32, LOG); w.set(80, 86, 32, "dark_oak_fence"); w.set(80, 87, 32, "lantern");
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { w.set(80 + d[0], 83, 32 + d[1], "dark_oak_fence"); MarketKit.lantern(w, 80 + d[0], 82, 32 + d[1]); }
        Txt.wall(w, 80, 80, 31, "north", "spruce", "white", true, "← 拾页书店", "↑ 陶艺坊", "↑ 玩具铺", "裁缝铺 →"); Txt.wall(w, 81, 80, 32, "east", "spruce", "white", true, "↑ 旅人客栈", "咖啡馆 →", "泉庭 →", "← 陶艺坊"); Txt.wall(w, 80, 80, 33, "south", "spruce", "white", true, "↑ 咖啡馆", "↑ 泉庭", "← 花店", "书店 →");
    }
    /** 围柱（树）一周的木座。 */
    static void seat(Pen w, int x, int y, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a != 0 || b != 0) w.set(x + a, y, z + b, "spruce_stairs[facing=" + (b < 0 ? "south" : b > 0 ? "north" : a < 0 ? "east" : "west") + "]"); }
    /** 树座：3×3 木座围一棵小树，y 为地面高。 */
    static void tree(Pen w, int x, int y, int z, String log, int h, double r, String leaf) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) MarketKit.ground(w.g, x + a, z + b, y, PAVE); w.set(x, y, z, "grass_block"); seat(w, x, y + 1, z); w.fill(x, y + 1, z, x, y + h + 2, z, log); MarketKit.leaves(w, x, y + h + 2, z, r, r * .8, r, leaf); MarketKit.leaves(w, x + .6, y + h + 3, z - .5, r * .7, r * .7, r * .7, leaf); }

    /** 路口三角花坛。 */
    static void beds(Pen w) {
        for (int[] c : new int[][]{{75, 16, 78}, {76, 16, 78}, {77, 16, 78}, {86, 26, 76}, {87, 26, 76}, {87, 27, 76}, {79, 29, 76}, {79, 30, 76}, {80, 30, 76}}) { MarketKit.ground(w.g, c[0], c[1], c[2], "grass_block"); MarketKit.bloom(w, c[0], c[2] + 1, c[1], .25); }
        for (int[] c : new int[][]{{77, 17}, {78, 16}, {78, 17}, {78, 18}}) MarketKit.ground(w.g, c[0], c[1], 78, "smooth_sandstone"); w.set(78, 79, 16, "azalea_leaves"); w.set(78, 79, 17, "flowering_azalea_leaves"); w.set(78, 79, 18, "potted_white_tulip"); w.set(77, 79, 17, "potted_allium");
        Kit.lamp(w, 77, 79, 16, 0); Kit.lamp(w, 87, 77, 26, 0);
    }
    /** 陶艺坊前平台的临空护栏。 */
    static void rail(Pen w) { for (int x = 89; x <= 94; x++) { MarketKit.ground(w.g, x, 52, 74, PAVE); w.set(x, 75, 52, x == 91 || x == 94 ? "cut_sandstone" : "sandstone_wall"); } w.set(94, 76, 52, "lantern"); w.set(91, 76, 52, "potted_flowering_azalea_bush"); }

    // ---------- 摊位 ----------
    /** 摊位骨架：五格宽、双坡条纹篷，正面朝 +Z；z 0 与 -1 两排货架由各摊布置。 */
    static void booth(Pen p, String a, String b, String wood, String name) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 1; z++) if (z < 1 || Math.abs(x) < 2) MarketKit.ground(p.g, p.wx(x, z), p.wz(x, z), p.wy(0), PAVE); for (int x : new int[]{-2, 2}) for (int z : new int[]{0, -2}) p.fill(x, 1, z, x, 3, z, wood + "_fence");
        for (int x = -2; x <= 2; x++) { String c = ((x & 1) == 0 ? a : b) + "_wool_"; p.setIfAir(x, 4, 1, c + "slab"); p.set(x, 4, 0, c + "stairs[facing=north]"); p.set(x, 4, -1, "stripped_" + wood + "_log[axis=x]"); p.set(x, 5, -1, c + "slab"); p.set(x, 4, -2, c + "stairs[facing=south]"); p.setIfAir(x, 4, -3, c + "slab"); }
        MarketKit.lantern(p, 0, 3, -1); Txt.hang(p, -2, 3, 1, "south", wood, "white", true, "", name);
    }
    /** 前低后高两排货箱，s 依次为前排三箱、后排三箱。 */
    static void crates(Pen p, String wood, String... s) { for (int i = 0; i < 3; i++) { p.set(i - 1, 1, 0, s[i]); p.flap(i - 1, 1, 1, wood, "south"); p.set(i - 1, 1, -1, "barrel[facing=up]"); p.set(i - 1, 2, -1, s[i + 3]); } }

    static void fruit(Pen p) {
        booth(p, "lime", "white", "spruce", "鲜果"); crates(p, "spruce", "pumpkin", "melon", "nether_wart_block", "shroomlight", "moss_block", "orange_wool"); for (int x : new int[]{-1, 1}) MarketKit.lantern(p, x, 3, -1); p.set(0, 3, -1, "sea_pickle[pickles=4,waterlogged=false]");
        Txt.shelf(p, -1, 1, -2, "north", "spruce", "apple", "carrot", "beetroot"); Txt.shelf(p, 1, 1, -2, "north", "spruce", "sweet_berries", "glow_berries", "melon_slice"); p.set(2, 1, 1, "hay_block"); p.set(2, 2, 1, "potted_red_tulip");
    }
    static void cloth(Pen p) {
        booth(p, "light_blue", "white", "birch", "花布"); crates(p, "birch", "pink_wool", "white_wool", "yellow_wool", "magenta_wool", "cyan_wool", "orange_wool"); p.set(-1, 2, 0, "light_blue_carpet"); p.set(1, 2, 0, "red_carpet");
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) p.set(x, y, -2, new String[]{"purple", "white", "lime"}[x + 1] + "_wool"); p.set(-2, 1, 1, "barrel[facing=up]");
    }
    static void spice(Pen p) {
        booth(p, "orange", "yellow", "spruce", "香料"); crates(p, "spruce", "orange_concrete_powder", "red_concrete_powder", "yellow_concrete_powder", "brown_concrete_powder", "lime_concrete_powder", "white_concrete_powder"); for (int x : new int[]{-1, 1}) p.set(x, 3, -1, "hanging_roots[waterlogged=false]"); p.set(-2, 1, 1, "decorated_pot");
    }
    static void lights(Pen p) {
        booth(p, "yellow", "white", "spruce", "灯笼"); for (int x = -1; x <= 1; x++) { p.set(x, 1, 0, "spruce_slab[type=top]"); p.set(x, 1, -1, "barrel[facing=south]"); p.set(x, 2, -1, new String[]{"pearlescent_froglight", "ochre_froglight", "verdant_froglight"}[x + 1]); MarketKit.lantern(p, x, 3, x == 0 ? -1 : 1); } p.set(-1, 2, 0, "lantern"); p.set(0, 2, 0, "white_candle[candles=3,lit=true]"); p.set(1, 2, 0, "soul_lantern"); for (int x : new int[]{-1, 1}) MarketKit.lantern(p, x, 3, -1);
    }
}
