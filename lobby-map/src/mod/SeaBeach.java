package mod;

import lobby.*;

/** 主沙滩：缓坡沙面、海堤脚沙丘草，以及沿岸休闲设施。 */
final class SeaBeach {
    static final Mix HEDGE = Mix.of("~azalea_leaves*4|flowering_azalea_leaves*2|oak_leaves*2");
    /** 需要平整的场地 {x1, z1, x2, z2, 高度}。 */
    static final double[][] FLAT = {{-68, 128, -48, 141, 63}, {-45, 124, -31, 135, 64}, {-29, 135, -12, 145, 63}, {10, 126, 20, 131, 64}, {12, 134, 20, 142, 63}, {20, 140, 30, 146, 63}, {29, 123, 53, 130, 63}, {33, 135, 51, 142, 63}, {70, 124, 87, 143, 63}, {60, 123, 70, 132, 64}, {-12, 124, 12, 134, 63}, {-9, 134, 9, 148, 63}};

    /** 沙面高度：近堤 64.5，向海缓降至水线。 */
    static double level(int x, int z, double d) {
        double s = d + G.fbm(x * .045, z * .045, 2, 401) * 7, h = 62 + G.clamp((s - 1) * .105, 0, 2.6) + G.noise(x * .13, z * .13, 402) * .22;
        for (double[] f : FLAT) { double e = Math.max(Math.max(f[0] - x, x - f[2]), Math.max(f[1] - z, z - f[3])); if (e < 5) h = G.lerp(G.smooth(0, 5, e), f[4], h); } return d < 1.5 ? 62 : Math.max(62, h);
    }
    static void shape(G g, Terrain t) {
        for (int z = 121; z <= 156; z++) for (int x = -136; x <= 90; x++) { if (x > -101 && x < -80) continue; int c = G.col(x, z); double d = t.coast[c]; if (d <= -.4 || (g.occ[c] & (G.ROAD | G.WATER | G.BRIDGE)) != 0 || x > 86 && z < 126 + (x - 86) * 2) continue;
            double h = level(x, z, d), k = x < -100 ? Math.min(G.smooth(-136, -128, x), 1 - G.smooth(-108, -101, x)) : G.smooth(-80, -72, x); h = Math.round((g.h[c] + (h - g.h[c]) * k) * 2) / 2.0; if (k < .5 && h - Math.floor(h) > .25) h = Math.floor(h); SeaKit.ground(g, x, z, h, "sand", "sandstone_slab", "sand"); g.set(x, (int) Math.floor(h) - 3, z, "sandstone"); t.region[c] = 2; }
    }

    static void build(G g, Terrain t) {
        Pen w = SeaKit.world(g); bar(g); cabins(g); guard(g); surf(g); castle(g);
        lounge(w, -26, 138, "pink", "white"); lounge(w, -19, 141, "pink", "white"); lounge(w, -14, 137, "pink", "white"); lounge(w, 36, 138, "light_blue", "white"); lounge(w, 43, 136, "light_blue", "white"); lounge(w, 49, 139, "light_blue", "white"); lounge(w, 60, 137, "yellow", "white"); lounge(w, 57, 141, "yellow", "white");
        towel(w, -23, 143, "light_blue"); towel(w, 40, 142, "orange"); towel(w, 53, 143, "lime"); palms(g); dune(g, t);
        Meta.add("poi", "金沙海滩", 24.5, g.hi(24, 134) + 1, 134.5, 0, "躺椅、沙堡与冲浪板架");
    }

    /** 一把遮阳伞与两张躺椅，面海。 */
    static void lounge(Pen w, int x, int z, String a, String b) {
        int y = w.g.hi(x, z) + 1; for (int i = -1; i <= 1; i++) for (int k = 0; k <= 2; k++) level(w, x + i, z + k, y - 1); Kit.parasol(w, x, y, z, 3, 2, a, b); SeaKit.lounger(w, x - 1, y, z, "south", a); SeaKit.lounger(w, x + 1, y, z, "south", a); w.set(x, y, z + 1, "spruce_trapdoor[facing=north,half=top]"); w.set(x, y + 1, z + 1, "lantern"); w.markRect(x - 2, z - 2, x + 2, z + 3, G.KEEP);
    }
    static void level(Pen w, int x, int z, int y) { SeaKit.ground(w.g, x, z, y, "sand", "sandstone_slab", "sand"); }
    static void towel(Pen w, int x, int z, String c) { int y = w.g.hi(x, z); for (int k = 0; k < 2; k++) { level(w, x, z + k, y); w.set(x, y + 1, z + k, (k == 0 ? "white" : c) + "_carpet"); } }

    /** 更衣小屋：六间粉彩木屋一字排开，立在木栈板上。 */
    static void cabins(G g) {
        String[][] C = {{"cherry_planks", "smooth_quartz"}, {"light_blue_wool", "white_concrete"}, {"bamboo_planks", "smooth_quartz"}, {"waxed_oxidized_cut_copper", "white_concrete"}, {"white_terracotta", "smooth_quartz"}, {"purpur_block", "white_concrete"}};
        Pen w = SeaKit.world(g); for (int x = 28; x <= 54; x++) for (int z = 124; z <= 130; z++) { boolean e = z == 130 || x == 28 || x == 54; w.set(x, 63, z, e ? "stripped_spruce_wood[axis=" + (z == 130 ? "x" : "z") + "]" : "spruce_planks"); w.clear(x, 64, z, x, 66, z); g.h[G.col(x, z)] = 63; w.mark(x, z, G.BUILD); }
        for (int i = 0; i < 6; i++) { Pen p = Pen.site(g, 31 + i * 4, 63, 127, "south"); String a = C[i][0], b = C[i][1], s = b.equals("smooth_quartz") ? "smooth_quartz" : "white_concrete";
            p.fill(-1, 1, -2, 1, 3, 0, a); for (int x : new int[]{-1, 1}) { p.fill(x, 1, -1, x, 3, -1, b); p.set(x, 3, 0, b); } p.set(0, 3, 0, b); p.set(0, 4, 0, a); p.set(0, 4, -1, a); p.set(0, 4, -2, a);
            Kit.door(p, 0, 1, 0, 1, i % 2 == 0 ? "pale_oak" : "birch", false);
            for (int z = -2; z <= 1; z++) { p.set(-1, 4, z, s + "_stairs[facing=east]"); p.set(1, 4, z, s + "_stairs[facing=west]"); p.set(0, 5, z, s + "_slab[type=bottom]"); if (z == 1) p.set(0, 4, z, Kit.full(s)); } }
        for (int x : new int[]{29, 33, 37, 41, 45, 49, 53}) if (x % 8 == 5) { w.set(x, 64, 127, "pale_oak_fence"); w.set(x, 65, 127, "pale_oak_fence"); w.set(x, 66, 127, "lantern"); }
        Kit.bench(w, 33, 64, 129, 2, "south", "pale_oak"); Kit.bench(w, 45, 64, 129, 2, "south", "pale_oak"); Txt.stand(w, 29, 64, 129, "south", "pale_oak", "black", true, "更衣小屋"); w.set(53, 64, 129, "composter[level=8]"); w.set(53, 65, 129, "flowering_azalea_leaves");
    }

    /** 救生员瞭望塔：高脚平台、红白小屋，背面木梯可上。 */
    static void guard(G g) {
        Pen p = Pen.site(g, 16, 63, 140, "south"); p.markRect(-3, -8, 3, 1, G.BUILD);
        for (int x : new int[]{-2, 2}) for (int z : new int[]{0, -4}) p.fill(x, 0, z, x, 2, z, "stripped_pale_oak_log"); for (int x : new int[]{-2, 2}) p.fill(x, 2, -3, x, 2, -1, "pale_oak_fence"); p.fill(-1, 2, 0, 1, 2, 0, "pale_oak_fence");
        p.fill(-2, 3, -4, 2, 3, 0, "spruce_planks"); p.ring(-2, 4, -1, 2, 0, "pale_oak_fence"); p.clear(-1, 4, -1, 1, 4, -1); p.fill(-2, 4, -4, -2, 6, -2, "red_concrete"); p.fill(2, 4, -4, 2, 6, -2, "red_concrete"); p.fill(-2, 5, -3, -2, 5, -3, "white_stained_glass_pane"); p.fill(2, 5, -3, 2, 5, -3, "white_stained_glass_pane"); p.fill(-2, 4, -4, 2, 6, -4, "white_concrete"); p.fill(-1, 4, -2, 1, 6, -2, "white_concrete"); p.clear(0, 4, -2, 0, 5, -2); p.clear(0, 4, -4, 0, 5, -4);
        for (int x = -3; x <= 3; x++) for (int z = -5; z <= 1; z++) p.set(x, 7, z, z == 1 || z == -5 || Math.abs(x) == 3 ? "red_concrete_slab[type=bottom]" : "white_concrete"); p.fill(-1, 8, -3, 1, 8, -1, "red_concrete_slab[type=bottom]"); p.set(0, 6, -3, "lantern[hanging=true]");
        p.set(-1, 4, -3, "spruce_stairs[facing=west]"); p.set(1, 4, -3, "barrel[facing=up]"); for (int i = 0; i < 3; i++) for (int x : new int[]{0}) { p.set(x, 3 - i, -5 - i, "spruce_stairs[facing=south]"); if (i < 2) p.fill(x, 1, -5 - i, x, 2 - i, -5 - i, "spruce_planks"); for (int s : new int[]{-1, 1}) { p.fill(s, 1, -5 - i, s, 3 - i, -5 - i, "pale_oak_fence"); p.set(s, 4 - i, -5 - i, "pale_oak_fence"); } }
        Txt.banner(p, -1, 6, -1, "south", "yellow", "half_horizontal:red"); Txt.banner(p, 1, 6, -1, "south", "yellow", "half_horizontal:red"); Meta.add("view", "救生员瞭望塔", 16.5, 67, 139.5, 0, "登上木梯俯瞰整片沙滩");
    }

    /** 冲浪板架与沙地上的长板。 */
    static void surf(G g) {
        Pen w = SeaKit.world(g); int y = 65; String[] c = {"light_blue", "yellow", "pink", "lime", "orange"}; for (int i = 0; i < 5; i++) { int x = 13 + i; String s = c[i]; level(w, x, 127, 64); level(w, x, 128, 64); w.set(x, y, 128, s + "_concrete"); w.set(x, y + 1, 128, i % 2 == 0 ? "white_concrete" : s + "_concrete"); w.set(x, y + 2, 128, s + "_concrete_stairs[facing=" + (i % 2 == 0 ? "east" : "west") + "]"); }
        for (int x : new int[]{12, 18}) { level(w, x, 128, 64); w.fill(x, y, 128, x, y + 2, 128, "stripped_oak_wood"); w.set(x, y + 3, 128, "lantern"); } w.fill(12, y + 1, 127, 18, y + 1, 127, "stripped_oak_wood[axis=x]"); w.fill(12, y, 127, 12, y, 127, "stripped_oak_wood"); w.fill(18, y, 127, 18, y, 127, "stripped_oak_wood"); w.markRect(11, 126, 19, 129, G.KEEP);
        for (int i = 0; i < 3; i++) { int z = 135 + i; level(w, 24, z, 63); w.set(24, 64, z, (i == 1 ? "white" : "red") + "_concrete_slab[type=bottom]"); }
        Txt.stand(w, 19, y, 129, "south", "pale_oak", "black", false, "冲浪板架");
    }

    /** 沙堡：护城河、角楼与主塔。 */
    static void castle(G g) {
        int cx = 25, cz = 142, y = 63; Pen w = SeaKit.world(g), p = w.at(cx, y, cz); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { level(w, cx + x, cz + z, y); int m = Math.max(Math.abs(x), Math.abs(z)); if (m == 4 && !(x == 0 && z == -4)) { p.set(x, 0, z, "water"); p.set(x, -1, z, "sandstone"); } p.mark(x, z, G.KEEP); }
        p.ring(-3, 1, -3, 3, 3, "sandstone"); for (int i = -2; i <= 2; i += 2) { p.set(i, 2, 3, "sandstone_slab"); p.set(i, 2, -3, "sandstone_slab"); p.set(3, 2, i, "sandstone_slab"); p.set(-3, 2, i, "sandstone_slab"); } p.set(0, 1, -3, "air"); p.set(0, 2, -3, "sandstone_slab"); for (int x : new int[]{-1, 1}) p.set(x, 2, -3, "sandstone_slab");
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) { p.fill(x, 1, z, x, 3, z, "cut_sandstone"); p.set(x, 4, z, "sandstone_wall"); }
        p.fill(-1, 1, -1, 1, 3, 1, "sandstone"); p.stairRing(-1, 4, -1, 1, 1, "sandstone", "bottom"); p.set(0, 4, 0, "cut_sandstone"); p.set(0, 5, 0, "chiseled_sandstone"); p.set(0, 6, 0, "sandstone_wall"); p.set(0, 7, 0, "end_rod"); p.set(0, 1, -1, "air"); p.set(0, 2, -1, "sandstone_stairs[facing=south,half=top]");
    }

    /** 茅草顶海滩酒吧。 */
    static void bar(G g) {
        Pen p = Pen.site(g, -38, 64, 131, "south"); p.markRect(-7, -7, 7, 6, G.BUILD); for (int x = -6; x <= 6; x++) for (int z = -7; z <= 1; z++) { p.set(x, 0, z, Math.abs(x) == 6 || z == 1 || z == -7 ? "stripped_oak_wood[axis=" + (Math.abs(x) == 6 ? "z" : "x") + "]" : "spruce_planks"); p.clear(x, 1, z, x, 9, z); }
        for (int x : new int[]{-5, 0, 5}) for (int z : new int[]{0, -6}) { if (x == 0 && z == 0) continue; p.fill(x, 1, z, x, 3, z, "stripped_jungle_log"); } for (int x = -5; x <= 5; x++) for (int z : new int[]{0, -6}) p.set(x, 4, z, "stripped_jungle_log[axis=x]"); for (int z = -5; z <= -1; z++) for (int x : new int[]{-5, 5}) p.set(x, 4, z, "stripped_jungle_log[axis=z]");
        int top = Kit.hip(p, -5, -6, 5, 0, 5, SeaKit.STRAW, 2, 99); for (int x = -7; x <= 7; x++) for (int z : new int[]{-8, 2}) p.setIfAir(x, 2, z, "air"); p.fill(-1, top, -3, 1, top, -3, "hay_block[axis=x]");
        // 吧台、酒架与高脚凳
        p.fill(-4, 1, -6, 4, 2, -6, "bamboo_mosaic"); p.set(0, 1, -6, "bamboo_mosaic"); String[][] it = {{"honey_bottle", "potion", "glass_bottle"}, {"melon_slice", "sweet_berries", "glow_berries"}, {"honey_bottle", "apple", "potion"}, {"cocoa_beans", "milk_bucket", "sugar_cane"}}; for (int i = 0; i < 4; i++) Txt.shelf(p, new int[]{-3, -1, 1, 3}[i], 2, -5, "south", "jungle", it[i]); for (int x : new int[]{-3, -1, 1, 3}) p.set(x, 1, -5, "barrel[facing=south]"); p.set(-2, 1, -5, "smoker[facing=south]"); p.set(2, 1, -5, "water_cauldron[level=3]");
        for (int x = -4; x <= 4; x++) p.set(x, 1, -2, x % 2 == 0 ? "bamboo_block[axis=y]" : "bamboo_mosaic"); p.set(-4, 1, -3, "bamboo_mosaic"); p.set(4, 1, -3, "air"); for (int x = -3; x <= 3; x += 2) { p.set(x, 1, 0, "spruce_fence"); p.set(x, 2, 0, "white_carpet"); } p.set(-4, 2, -2, "potted_flowering_azalea_bush"); p.set(-1, 2, -2, "candle[candles=3,lit=true]"); p.set(3, 2, -2, "melon");
        for (int x : new int[]{-3, 0, 3}) { p.set(x, 4, -3, "stripped_jungle_log[axis=z]"); for (int z = -5; z <= -1; z++) p.set(x, 4, z, "stripped_jungle_log[axis=z]"); p.set(x, 3, -3, "lantern[hanging=true]"); } p.set(-5, 3, 1, "lantern[hanging=true]"); p.set(5, 3, 1, "lantern[hanging=true]"); p.set(-5, 4, 1, "jungle_fence"); p.set(5, 4, 1, "jungle_fence");
        Txt.hang(p, 0, 3, 0, "south", "jungle", "white", true, "椰影酒吧");
        // 门前座位与灯串
        for (int x : new int[]{-4, 0, 4}) { int z = x == 0 ? 5 : 4; Kit.table(p, x, 1, z, "spruce"); Kit.chair(p, x - 1, 1, z, "east", "spruce"); Kit.chair(p, x + 1, 1, z, "west", "spruce"); }
        for (int s : new int[]{-1, 1}) { p.fill(s * 7, 1, 6, s * 7, 4, 6, "jungle_fence"); p.set(s * 7, 5, 6, "lantern"); for (int z = 1; z <= 5; z++) p.set(s * 7, 4, z, "iron_chain[axis=z]"); p.set(s * 7, 4, 1, "jungle_fence"); p.set(s * 6, 4, 1, "jungle_fence"); p.set(s * 6, 4, 6, "jungle_fence"); p.set(s * 6, 3, 6, "lantern[hanging=true]"); }
        Meta.add("shop", "椰影酒吧", -37.5, 65, 131.5, 180, "茅草顶海滩酒吧，吧台前有高脚凳");
    }

    static void palms(G g) { for (int[] q : new int[][]{{-72, 130, 9}, {-76, 135, 7}, {-46, 129, 8}, {-30, 126, 9}, {-28, 129, 6}, {-13, 129, 8}, {27, 132, 8}, {55, 129, 7}, {59, 131, 9}, {72, 126, 8}, {-68, 143, 7}, {86, 130, 8}}) { int y = g.hi(q[0], q[1]); if (g.occ(q[0], q[1]) != 0) continue; g.set(q[0], y, q[1], "sand"); g.set(q[0], y + 1, q[1], "air"); g.h[G.col(q[0], q[1])] = y; SeaKit.palm(g, q[0], y, q[1], q[2]); } }
    /** 堤脚沙丘草与零星贝壳。 */
    static void dune(G g, Terrain t) {
        for (int z = 123; z <= 150; z++) for (int x = -135; x <= 90; x++) { int c = G.col(x, z), y = g.hi(x, z); if (t.region[c] != 2 || g.occ[c] != 0 || !g.air(x, y + 1, z) || !G.name(g.get(x, y, z)).equals("sand")) continue; double q = G.rnd(x, 1, z, 410), n = G.noise(x * .16, z * .16, 411), near = z - (x < -100 ? 121 : SeaProm.line(x));
            if (near < 7 && n > .12 && q < .5 - near * .05) { if (q < .1) { g.set(x, y + 1, z, "tall_dry_grass"); } else g.set(x, y + 1, z, q < .3 ? "short_dry_grass" : "tall_dry_grass"); } else if (q > .9965 && near > 8) g.set(x, y + 1, z, G.b((q > .998 ? "dead_brain" : "dead_horn") + "_coral_fan[waterlogged=false]")); }
    }
}
