package mod;

import lobby.*;

/** 冰淇淋店：粉白条纹小店，屋顶立着三球甜筒，奶油沿檐口淌下。 */
final class HarborGelato {
    static final String Q = "smooth_quartz", CH = "cherry_planks", CU = "waxed_oxidized_cut_copper";
    static void build(G g) {
        Pen p = Pen.site(g, 100, 67, 111, "south"); p.clear(-4, 1, -9, 4, 24, 0); p.fill(-4, -3, -9, 4, 0, 0, "stone_bricks*3|andesite"); p.markRect(-5, -10, 5, 0, G.BUILD);
        shell(p); shop(p); cone(p);
        Meta.add("shop", "冰淇淋店", p.wx(0, -2) + .5, p.wy(1), p.wz(0, -2) + .5, 180, "粉白条纹小店，屋顶有三球甜筒，露天座在大道对面");
    }

    static void shell(Pen p) {
        // 竖条纹墙面
        for (int y = 1; y <= 5; y++) { for (int x = -4; x <= 4; x++) for (int z : new int[]{-9, 0}) p.set(x, y, z, (x & 1) == 0 ? Q : CH); for (int z = -8; z < 0; z++) for (int x : new int[]{-4, 4}) p.set(x, y, z, (z & 1) == 0 ? CH : Q); } p.walls(-4, 1, -9, 4, 1, 0, "polished_granite"); Kit.quoins(p, -4, -9, 4, 0, 1, 5, "quartz_pillar");
        for (int x = -3; x <= 3; x++) for (int z = -8; z <= 0; z++) p.set(x, 0, z, (x + z & 1) == 0 ? Q : "pink_terracotta"); p.fill(-4, 6, -9, 4, 6, 0, Q); p.fill(-3, 6, -8, 3, 6, -1, CU);
        // 奶油檐口：长短不一的滴挂
        int[] f = {1, 2, 1, 1, 2, 1, 2, 1, 1, 2, 1}, sd = {1, 2, 1, 2, 1, 1, 2, 1, 2, 1}; for (int i = 0; i < 11; i++) for (int k = 0; k < f[i]; k++) { if (i % 10 == 0) p.set(-5 + i, 6 - k, 1, "white_wool"); p.set(-5 + i, 6 - k, -10, "white_wool"); } for (int i = 0; i < 10; i++) for (int k = 0; k < sd[i]; k++) for (int x : new int[]{-5, 5}) p.set(x, 6 - k, -9 + i, "white_wool"); p.ring(-5, 7, -10, 5, 1, "white_wool_slab[type=bottom]"); p.ring(-4, 7, -9, 4, 0, "cherry_slab[type=bottom]");
        // 正面：敞开的门洞与两侧橱窗
        p.clear(-1, 1, 0, 1, 3, 0); p.fill(-1, 4, 0, 1, 4, 0, Q); for (int s : new int[]{-1, 1}) { p.fill(s * 2, 2, 0, s * 3, 3, 0, "glass_pane"); }
        Board.at(p.g, 96, 73, 112, "south", "招牌", "冰淇淋店", 9, 2);
    }

    static void shop(Pen p) {
        // 冷柜：玻璃罩后一排五色冰桶
        String[] tub = {"pink_wool", "yellow_wool", "white_wool", "lime_wool", "brown_wool"}; for (int x = -3; x <= 3; x++) { boolean end = Math.abs(x) == 3; p.set(x, 1, -4, (x & 1) == 0 ? Q : CH); p.set(x, 2, -4, "glass_pane"); p.set(x, 1, -5, end ? Q : tub[x + 2]); if (!end) p.set(x, 0, -5, "ochre_froglight"); }
        // 后墙：拼出的大甜筒
        HarborKit.pixels(p, -3, 1, -8, c -> c == 'p' ? "pink_wool" : c == 'h' ? "honeycomb_block" : Q, "wwpppww", "wwhhhww", "wwwhwww", "wwwwwww");
        // 天花与灯
        p.fill(-3, 5, -8, 3, 5, -1, Q); for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, -6}, {2, -6}}) p.set(c[0], 5, c[1], "pearlescent_froglight"); for (int x : new int[]{-2, 0, 2}) { p.set(x, 5, -4, "ochre_froglight"); }
        // 靠窗小座
        for (int s : new int[]{-1, 1}) { p.set(s * 3, 1, -2, "cherry_fence"); p.set(s * 3, 2, -2, "cherry_pressure_plate"); Kit.chair(p, s * 3, 1, -1, "north", "cherry"); Kit.chair(p, s * 3, 1, -3, "south", "cherry"); }
        p.fill(-1, 1, -3, 1, 1, -1, "pink_carpet");
    }

    /** 屋顶甜筒：华夫筒插在圆座里，三球冰淇淋淋巧克力。 */
    static void cone(Pen p) {
        double cx = 0, cz = -4; p.tube(cx, 7, 7, cz, 0, 2.3, CU); p.tube(cx, 8, 8, cz, 1.2, 2.3, "waxed_oxidized_cut_copper_slab[type=bottom]");
        double[] r = {.6, 1, 1.5, 2.1, 2.3, 2.9}; for (int i = 0; i < r.length; i++) p.disc(cx, 8 + i, cz, r[i], i == r.length - 1 ? "waxed_cut_copper" : "honeycomb_block*3|waxed_cut_copper"); 
        ball(p, -1.6, 15.2, cz + .2, 2.45, "pink_wool", 1); ball(p, 1.7, 15.2, cz - .2, 2.45, "white_wool", 2); ball(p, 0, 18.4, cz, 2.45, "lime_wool", 3);
        for (int[] c : new int[][]{{0, -1}, {0, -7}, {3, -4}, {-3, -4}}) p.set(c[0], 13, c[1], "waxed_copper_bulb[lit=true]");
        // 巧克力淋面、樱桃与威化棒
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double d = Math.hypot(x, z); if (d > 2.4) continue; for (int y = 21; y >= (d < 1.2 ? 19 : (x + 2 * z & 1) == 0 ? 18 : 19); y--) if (!p.air(x, y, (int) cz + z)) p.set(x, y, (int) cz + z, "brown_concrete"); }
        p.set(0, 21, (int) cz, "red_concrete"); p.set(0, 22, (int) cz, "red_concrete_slab[type=bottom]"); for (int i = 0; i < 5; i++) p.set(3 + i / 3, 16 + i, (int) cz - 1, i % 2 == 0 ? "stripped_acacia_wood" : "brown_concrete");
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-7, -1}) p.set(x, 7, z, "ochre_froglight");
    }
    static void ball(Pen p, double cx, double cy, double cz, double r, String m, int seed) { for (int x = -4; x <= 5; x++) for (int y = (int) (cy - 3); y <= cy + 3; y++) for (int z = -8; z <= 0; z++) { double d = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz)); if (d <= r) p.set(x, y, z, d > r - .9 && G.rnd(x, y, z, 70 + seed) < .09 ? new String[]{"ochre_froglight", "pearlescent_froglight", "light_blue_concrete", "red_concrete"}[G.hash(x, y, z, seed) % 4] : m); } }
}
