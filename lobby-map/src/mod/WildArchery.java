package mod;

import lobby.*;

/** 射箭场：茅草长棚后向南放箭，五条射道由近及远。 */
final class WildArchery {
    static final int Y = 86, X0 = -211; static final int[] AT = {54, 58, 62, 65, 68}; static final String[] NO = {"一道", "二道", "三道", "四道", "五道"}, STEP = {"十步", "十四步", "十八步", "廿一步", "廿四步"};

    static void build(G g, Terrain t) {
        new WildLand(g, t, -226, 14, -176, 84).level(WildLand.rect(-213, 27, -190, 71, 2), Y, .8, .7).apply(); WildKit.path(g, t, 3, WildKit.LANE, new double[]{-189.5, 34.5, 86.4}, new double[]{-193, 33.3, 86}, new double[]{-199, 33.8, 86}, new double[]{-205, 34, 86}); Pen w = WildKit.world(g);
        for (int x = -213; x <= -190; x++) for (int z = 27; z <= 71; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; w.clear(x, Y + 1, z, x, Y + 9, z); w.mark(x, z, G.KEEP); int q = x - X0; boolean lane = z >= 45 && z <= 69 && q >= 0 && q <= 20; w.set(x, Y, z, lane ? q % 4 == 0 ? "~coarse_dirt*2|rooted_dirt|gravel" : (z - 45) % 5 == 0 && z > 45 ? "calcite" : ((z - 45) / 5) % 2 == 0 ? "grass_block" : "moss_block" : z >= 39 && z <= 44 && q >= 0 && q <= 20 ? "~spruce_planks*4|stripped_spruce_wood" : "~grass_block*4|moss_block*2|coarse_dirt"); }
        shed(w); for (int i = 0; i < 5; i++) target(w, X0 + 2 + 4 * i, AT[i], i); bounds(w); court(g, t, w); Meta.add("game", "射箭场", X0 + 10 + .5, Y + 1, 42.5, 0, "五条射道，靶距十至廿四步");
    }
    static void shed(Pen w) {
        for (int i = 0; i <= 5; i++) { int x = X0 + 4 * i; w.set(x, Y + 1, 44, "mossy_cobblestone"); w.fill(x, Y + 2, 44, x, Y + 5, 44, "stripped_spruce_log"); w.set(x, Y + 1, 39, "mossy_cobblestone"); w.fill(x, Y + 2, 39, x, Y + 3, 39, "stripped_spruce_log"); for (int k : new int[]{-1, 1}) if (x + k >= X0 && x + k <= X0 + 20) w.set(x + k, Y + 5, 44, "spruce_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]"); for (int z = 40; z <= 43; z++) w.set(x, Y + (z < 42 ? 4 : 5), z, "stripped_dark_oak_log[axis=z]"); }
        for (int x = X0 - 1; x <= X0 + 21; x++) { w.set(x, Y + 6, 44, "stripped_dark_oak_log[axis=x]"); w.set(x, Y + 4, 39, "stripped_dark_oak_log[axis=x]"); for (int z = 38; z <= 46; z++) { int h = 2 * Y + 18 - (46 - z), y = h / 2; if ((h & 1) == 0) { w.set(x, y - 1, z, WildKit.STRAW.full()); continue; } w.set(x, y, z, WildKit.STRAW.slab("bottom")); if (w.air(x, y - 1, z)) w.set(x, y - 1, z, WildKit.STRAW.slab("top")); } }
        for (int i = 0; i < 5; i++) { int c = X0 + 2 + 4 * i; for (int x = c - 1; x <= c + 1; x++) w.set(x, Y + 1, 44, "spruce_slab[type=top]"); Txt.hang(w, c, Y + 5, 44, "north", "spruce", "white", true, "", NO[i], STEP[i]); if (i % 2 == 1) continue;
            for (int x = c - 1; x <= c + 1; x++) { w.fill(x, Y + 1, 39, x, Y + 3, 39, "spruce_planks*3|stripped_spruce_wood"); Txt.shelf(w, x, Y + 3, 40, "south", "spruce", i == 2 ? "crossbow" : "bow", "arrow", i == 2 ? "crossbow" : "bow"); } w.set(c - 1, Y + 1, 40, "barrel[facing=up]"); w.set(c, Y + 1, 40, "fletching_table"); w.set(c + 1, Y + 1, 40, "hay_block[axis=x]"); Txt.shelf(w, c - 1, Y + 2, 40, "south", "spruce", "spectral_arrow", "arrow", "spectral_arrow"); }
        for (int i : new int[]{1, 3}) { int c = X0 + 2 + 4 * i; w.set(c, Y + 4, 41, "stripped_dark_oak_log[axis=x]"); w.set(c - 1, Y + 4, 41, "stripped_dark_oak_log[axis=x]"); w.set(c + 1, Y + 4, 41, "stripped_dark_oak_log[axis=x]"); w.set(c, Y + 3, 41, "lantern[hanging=true]"); } for (int x : new int[]{X0 - 1, X0 + 21}) w.set(x, Y + 5, 44, "lantern[hanging=true]");
    }
    /** 箭靶：草捆靶身、靶心方块、斜撑木架与小檐；最远一道为独立小靶。 */
    static void target(Pen w, int x, int z, int i) {
        if (i == 4) { w.fill(x, Y + 1, z, x, Y + 2, z, "stripped_spruce_log"); w.set(x, Y + 3, z, "target"); w.set(x, Y + 4, z, "spruce_slab"); w.set(x - 1, Y + 1, z, "hay_block[axis=x]"); w.set(x + 1, Y + 1, z, "hay_block"); return; }
        for (int k : new int[]{-1, 1}) { w.set(x + k, Y + 1, z, "stripped_spruce_log"); w.fill(x + k, Y + 1, z + 1, x + k, Y + 4, z + 1, "spruce_fence"); w.set(x + k, Y + 1, z + 2, "spruce_stairs[facing=north]"); } w.set(x, Y + 1, z, "spruce_fence"); for (int a = -1; a <= 1; a++) for (int y = 2; y <= 4; y++) w.set(x + a, Y + y, z, a == 0 && y == 3 ? "target" : i == 3 && a != 0 && y != 3 ? "spruce_trapdoor[facing=south,open=true]" : "hay_block[axis=z]"); for (int a = -2; a <= 2; a++) { w.set(x + a, Y + 5, z, "spruce_slab"); w.set(x + a, Y + 5, z + 1, "spruce_slab"); } w.set(x, Y + 4, z + 1, "spruce_fence");
    }
    /** 挡箭木栅与两侧护栏。 */
    static void bounds(Pen w) {
        for (int x = X0 - 1; x <= X0 + 21; x++) { int h = 4 + (int) (2.4 * G.rnd(x, 1, 70, 481)); w.fill(x, Y - 1, 70, x, Y + h, 70, G.rnd(x, 2, 70, 481) < .3 ? "stripped_spruce_log" : "spruce_log"); int s = (int) (3.2 * G.noise(x * .33, 5, 482) + 1.6); for (int k = 0; k < s; k++) if (w.air(x, Y + 1 + k, 69)) w.set(x, Y + 1 + k, 69, "hay_block[axis=" + (G.rnd(x, k, 69, 483) < .5 ? "x" : "z") + "]"); }
        for (int x : new int[]{X0 - 1, X0 + 21}) for (int z = 45; z <= 69; z++) { boolean post = z % 6 == 3; w.set(x, Y + 1, z, post ? "stripped_spruce_log" : "spruce_fence"); if (post) { w.set(x, Y + 2, z, z % 12 == 3 ? "lantern" : "spruce_slab"); } w.set(x, Y, z, "~moss_block|coarse_dirt"); }
    }
    static void court(G g, Terrain t, Pen w) {
        for (int c : new int[]{X0 + 6, X0 + 14}) for (int x = c - 1; x <= c + 1; x++) for (int z = 35; z <= 38; z++) if ((g.occ(x, z) & G.ROAD) == 0) { w.set(x, Y, z, "~gravel*2|andesite|cobblestone|coarse_dirt"); w.mark(x, z, G.KEEP); }
        WildKit.arch(Pen.site(g, -193, Y, 33, "east"), -2, 2, WildKit.CLAY, "射箭场"); Txt.stand(w, -194, Y + 1, 36, "east", "spruce", "white", true, "射箭场", "在木台后放箭", "请勿走入射道"); w.mark(-194, 36, G.KEEP);
        for (int x : new int[]{-209, -199}) Kit.bench(w, x, Y + 1, 30, 3, "south", "spruce"); WildKit.haystack(w, -211, Y + 1, 34); Pen d = w.at(-203, Y, 29); WildKit.scarecrow(d, 0, 1, 0, "south"); d.set(0, 2, 0, "target"); WildKit.logs(w, -197, Y + 1, 27, 3, 2); WildKit.post(w, -205, Y + 1, 31, 4, "south"); WildKit.post(w, -197, Y + 1, 30, 4, "south"); Flora.oak(g, -212, Y, 28, 1.1); Flora.birch(g, -195, Y, 28, 8); Flora.bush(g, -206, Y + 1, 28, 1.3, Mix.of("azalea_leaves*2|flowering_azalea_leaves")); Flora.boulder(g, -213, Y, 38, 1.4);
    }
}
