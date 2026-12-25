package mod;

import lobby.*;

/** 射箭场：茅草长棚正中开门，进门即是通长射击台；向南五条射道，圆靶左右对称、由近及远。 */
final class WildArchery {
    static final int Y = 86, X0 = -211; static final int[] AT = {56, 62, 68, 62, 56};

    static void build(G g, Terrain t) {
        new WildLand(g, t, -226, 14, -176, 84).level(WildLand.rect(-213, 27, -190, 71, 2), Y, .8, .7).apply(); WildKit.path(g, t, 3, WildKit.LANE, new double[]{-189.5, 34.5, 86.4}, new double[]{-193, 33.5, 86}, new double[]{-197, 33.5, 86}, new double[]{-200.5, 33.5, 86}); Pen w = WildKit.world(g);
        for (int x = -213; x <= -190; x++) for (int z = 27; z <= 71; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; w.clear(x, Y + 1, z, x, Y + 9, z); w.mark(x, z, G.KEEP); int q = x - X0; boolean lane = z >= 45 && z <= 69 && q >= 0 && q <= 20; w.set(x, Y, z, lane ? q % 4 == 0 ? "~coarse_dirt*2|rooted_dirt|gravel" : (z - 45) % 5 == 0 && z > 45 ? "calcite" : ((z - 45) / 5) % 2 == 0 ? "grass_block" : "moss_block" : z >= 39 && z <= 44 && q >= 0 && q <= 20 ? "~spruce_planks*4|stripped_spruce_wood" : "~grass_block*3|moss_block"); }
        shed(w); for (int i = 0; i < 5; i++) target(w, X0 + 2 + 4 * i, AT[i]); bounds(w); court(g, w); Meta.add("game", "射箭场", X0 + 10 + .5, Y + 1, 42.5, 0, "五条射道，靶距十二至廿四步");
    }
    /** 长棚：前檐正中一大跨、两侧各一小跨，通长大梁承檐；后墙正中一间敞开作门，两侧挂弓架，下置箭桶。 */
    static void shed(Pen w) {
        for (int q : new int[]{0, 4, 16, 20}) { int x = X0 + q; w.set(x, Y + 1, 44, "mossy_cobblestone"); w.fill(x, Y + 2, 44, x, Y + 5, 44, "stripped_spruce_log"); for (int k : new int[]{-1, 1}) if (q + k > 0 && q + k < 20) w.set(x + k, Y + 5, 44, "spruce_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]"); if (q % 20 == 0) for (int z = 40; z <= 43; z++) w.set(x, Y + (z < 42 ? 4 : 5), z, "stripped_dark_oak_log[axis=z]"); }
        for (int q = 0; q <= 20; q += 4) { w.set(X0 + q, Y + 1, 39, "mossy_cobblestone"); w.fill(X0 + q, Y + 2, 39, X0 + q, Y + 3, 39, "stripped_spruce_log"); }
        for (int x = X0 - 1; x <= X0 + 21; x++) { w.set(x, Y + 6, 44, "stripped_dark_oak_log[axis=x]"); w.set(x, Y + 4, 39, "stripped_dark_oak_log[axis=x]"); for (int z = 38; z <= 46; z++) { int h = 2 * Y + 18 - (46 - z), y = h / 2; if ((h & 1) == 0) { w.set(x, y - 1, z, WildKit.STRAW.full()); continue; } w.set(x, y, z, WildKit.STRAW.slab("bottom")); if (w.air(x, y - 1, z)) w.set(x, y - 1, z, WildKit.STRAW.slab("top")); } }
        for (int q = 1; q < 20; q++) if (w.air(X0 + q, Y + 1, 44)) w.set(X0 + q, Y + 1, 44, "spruce_slab[type=top]");
        for (int i : new int[]{0, 1, 3, 4}) { int c = X0 + 2 + 4 * i; w.fill(c - 1, Y + 1, 39, c + 1, Y + 3, 39, "spruce_planks*3|stripped_spruce_wood"); if (i % 4 == 0) { for (int x = c - 1; x <= c + 1; x++) w.set(x, Y + 1, 40, "spruce_stairs[facing=north]"); continue; } for (int x = c - 1; x <= c + 1; x++) Txt.shelf(w, x, Y + 3, 40, "south", "spruce", "bow", "arrow", "bow"); w.set(c, Y + 1, 40, "barrel[facing=up]"); }
        for (int q = 4; q <= 16; q += 4) w.set(X0 + q, Y + 5, 42, "lantern[hanging=true]"); for (int x : new int[]{X0 - 1, X0 + 21}) w.set(x, Y + 5, 44, "lantern[hanging=true]");
    }
    /** 圆靶：五格见方去四角，外红内白，正中为靶心方块，背衬草捆。 */
    static void target(Pen w, int x, int z) {
        for (int a = -2; a <= 2; a++) for (int y = -2; y <= 2; y++) { int m = Math.max(Math.abs(a), Math.abs(y)); if (Math.abs(a) + Math.abs(y) == 4) continue; w.set(x + a, Y + 3 + y, z, m == 2 ? "red_wool" : m == 1 ? "white_wool" : "target"); w.set(x + a, Y + 3 + y, z + 1, "hay_block[axis=z]"); }
    }
    /** 挡箭木栅、栅前草捆与两侧护栏。 */
    static void bounds(Pen w) {
        for (int x = X0 - 1; x <= X0 + 21; x++) { boolean post = (x - X0) % 4 == 0; w.fill(x, Y - 1, 70, x, Y + (post ? 7 : 6), 70, post ? "stripped_spruce_log" : "spruce_log"); w.fill(x, Y + 1, 69, x, Y + 2, 69, "hay_block[axis=x]"); }
        for (int x : new int[]{X0 - 1, X0 + 21}) for (int z = 45; z <= 69; z++) { boolean post = z % 6 == 3; w.set(x, Y + 1, z, post ? "stripped_spruce_log" : "spruce_fence"); if (post) { w.set(x, Y + 2, z, z % 12 == 3 ? "lantern" : "spruce_slab"); } w.set(x, Y, z, "~moss_block|coarse_dirt"); }
    }
    /** 前庭：小径自东口引入，正中铺道直通棚门，两侧各一根灯柱；地名牌立在来路西侧的坡口，朝向北来的人。 */
    static void court(G g, Pen w) {
        for (int x = X0 + 9; x <= X0 + 11; x++) for (int z = 35; z <= 38; z++) if ((g.occ(x, z) & G.ROAD) == 0) { w.set(x, Y, z, WildKit.LANE.full()); w.mark(x, z, G.KEEP); }
        for (int k : new int[]{-1, 1}) WildKit.post(w, X0 + 10 + 3 * k, Y + 1, 30, 4, "south"); Board.medal(g, -194, 24, "north", "山林", 1, "射箭场"); for (int z : new int[]{9, 17}) WildKit.post(w, -189, g.hi(-189, z) + 1, z, 3, "west"); w.markRect(-197, 8, -195, 22, G.KEEP); // 路灯都在东侧，西侧牌前留空
        Flora.oak(g, -212, Y, 28, 1.1); Flora.birch(g, X0 + 10, Y, 27, 8); Flora.boulder(g, -213, Y, 38, 1.4);
    }
}
