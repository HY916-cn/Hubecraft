package mod;

import lobby.*;

/** 东坡梯田：五级弧形葡萄台、山顶薰衣草田与小酒庄，由山坡街经平交道口步行可达。 */
public final class Terraces {
    static final int Z0 = 6, Z1 = 50, D = 5, AX = 45; static final int[] LV = {80, 83, 86, 89, 91}; // 梯田南北界、每级进深、中轴石阶与各级地面
    static final String WALL = "~cobblestone*3|andesite*2|stone_bricks|mossy_cobblestone*2|granite*.6", WAY = WildKit.TRAIL.full();
    /** 首级外缘的弧线。 */
    static int foot(int z) { double q = (G.clamp(z, Z0, Z1) - 36) / 36.0; return (int) Math.round(181.4 - 6 * q * q); }

    public static void build(G g, Terrain t) { Pen w = WildKit.world(g); shape(g, t); access(g, t, w); vines(g, w); steps(g, w); winery(g, Pen.site(g, 210, 91, AX - 2, "west")); path(g, t, w); lavender(g, t); }

    static void shape(G g, Terrain t) {
        WildLand l = new WildLand(g, t, 170, -8, 232, 66); int n = D * LV.length;
        for (int z = l.z0; z <= l.z1; z++) for (int x = l.x0; x <= l.x1; x++) { int u = x - foot(z); double side = Math.max(0, Math.max(Z0 - z, z - Z1)), e = Math.hypot(side, Math.max(0, -u)), y = LV[(int) G.clamp(u / D, 0, LV.length - 1)], a = l.get(x, z); if (u >= n) e = Math.hypot(side, u < 40 && z > 34 && z < 53 ? 0 : (u < 40 ? u - n : 99)); if (e > 14) continue; double q = Math.max(0, e - .6 + .7 * G.noise(x * .2, z * .2, 511)), v = e <= 0 ? y : G.clamp(a, y - q, y + q); if (Math.abs(v - a) > .3) l.set(x, z, v); }
        l.apply();
    }
    /** 自轨旁步道下坡，路口两侧放宽；平地穿过铁路，再接首级台地。西侧坡脚立一盏灯。 */
    static void access(G g, Terrain t, Pen w) {
        WildKit.path(g, t, 3.4, WildKit.LANE, new double[]{146.4, -18.6, 83}, new double[]{149.8, -14.2, 81.6}, new double[]{153.4, -10.2, 80}, new double[]{158, -7.2, 79}, new double[]{164.4, -5, 79});
        WildKit.path(g, t, 3, WildKit.LANE, new double[]{144.4, -14, 83}, new double[]{148, -14, 82.2}, new double[]{151.4, -12.4, 80.9});
        WildKit.path(g, t, 3.4, WildKit.LANE, new double[]{172.4, -4.4, 79}, new double[]{175.4, -1.8, 79.6}, new double[]{178, 2, 80}, new double[]{179.5, 7, 80});
        int x = 162, z = -9, y = g.hi(x, z) + 1; w.set(x, y, z, "cut_sandstone"); w.set(x, y + 1, z, "sandstone_wall"); w.set(x, y + 2, z, "lantern"); w.mark(x, z, G.KEEP);
    }
    /** 各级台地：外缘矮墙、走道、藤架、草带；中轴三格为石铺，与石阶连成一线。观景台前方的第四级种矮丛，视线越过叶顶看到海湾。 */
    static void vines(G g, Pen w) {
        for (int z = Z0; z <= Z1; z++) for (int i = 0; i < LV.length; i++) for (int k = 0; k < D; k++) {
            int x = foot(z) + i * D + k, y = LV[i]; if ((g.occ(x, z) & G.ROAD) != 0) continue; boolean axis = Math.abs(z - AX) <= 1; g.mark(x, z, axis || k <= 2 && (k > 0 || i == 0) ? G.ROAD : G.KEEP); if (!g.air(x, y + 1, z)) w.set(x, y + 1, z, "air");
            if (k == 0 && i > 0) { int lo = LV[i - 1], back = foot(z - 1) != foot(z) || foot(z + 1) != foot(z) ? 1 : 0; for (int b = 0; b <= back; b++) w.fill(x + b, lo, z, x + b, y - (b > 0 ? 1 : 0), z, WALL); if (!axis) { w.set(x, y + 1, z, z % 11 == 0 ? "stone_bricks" : "mossy_cobblestone_wall*2|cobblestone_wall"); if (z % 11 == 0) w.set(x, y + 2, z, "lantern"); if (G.rnd(x, 1, z, 512) < .3 && g.air(x - 1, y, z)) for (int d = 0; d < 2; d++) w.set(x - 1, y - d, z, "vine[east=true]"); } }
            else if (axis) w.set(x, y, z, z == AX ? "stone_bricks" : "mossy_stone_bricks"); else if (k <= 2) w.set(x, y, z, k == 0 ? WildKit.TRAIL.edge() : WAY); else if (k == 3) { w.set(x, y, z, "~coarse_dirt*2|rooted_dirt"); if (i == 3 && z > 28) { if (Math.abs(z - AX) > 2 && G.rnd(x, 3, z, 516) < .8) w.set(x, y + 1, z, "~oak_leaves*2|azalea_leaves*3|flowering_azalea_leaves"); } else if (z > Z0 && z < Z1) trellis(w, x, y, z, foot(z - 1) != foot(z)); } else { w.set(x, y, z, "~grass_block*3|moss_block"); double r = G.rnd(x, 2, z, 513); if (r < .5) w.set(x, y + 1, z, r < .2 ? "short_grass" : r < .3 ? "fern" : r < .4 ? "poppy" : "oxeye_daisy"); } }
    }
    /** 藤架：木柱横梁，梁上覆叶，梁下垂挂葡萄。 */
    static void trellis(Pen w, int x, int y, int z, boolean bend) {
        boolean post = z % 4 == 0 || Math.abs(z - AX) == 2, pass = z % 4 == 2, near = Math.abs(z - AX) <= 4; w.set(x, y + 3, z, "stripped_spruce_log[axis=z]"); if (post) w.fill(x, y + 1, z, x, y + 2, z, "spruce_fence"); if (bend) w.set(x, y + 3, z - 1, "stripped_spruce_log[axis=z]");
        double r = G.rnd(x, y, z, 514), q = G.rnd(x, y + 1, z, 515); if (near) return; if (r < .78) w.set(x, y + 4, z, "~oak_leaves*3|azalea_leaves*3|flowering_azalea_leaves*.7"); if (q < .55) w.set(x + 1, y + 3, z, "~oak_leaves*2|azalea_leaves*2"); if (q > .45 && r < .78) w.set(x - 1, y + 4, z, "~azalea_leaves*3|oak_leaves*2"); if (post) { if (r < .6) w.set(x, y + 1, z + 1, "~azalea_leaves|oak_leaves"); } else if (r > .22 && !pass) w.set(x, y + 2, z, (r < .5 ? "large" : "medium") + "_amethyst_bud[facing=down]");
    }
    /** 中轴石阶：每级三踏，直上酒庄前庭。 */
    static void steps(G g, Pen w) {
        for (int i = 0; i + 1 < LV.length; i++) { int rise = LV[i + 1] - LV[i]; for (int z = AX - 1; z <= AX + 1; z++) { int x1 = foot(z) + (i + 1) * D; for (int s = 0; s < rise; s++) { int x = x1 - s, y = LV[i + 1] - s; w.clear(x, y + 1, z, x, y + 4, z); w.fill(x, LV[i] - 1, z, x, y - 1, z, WALL); w.set(x, y, z, z == AX ? "stone_brick_stairs[facing=east]" : "mossy_stone_brick_stairs[facing=east]"); w.mark(x, z, G.ROAD); } } for (int k : new int[]{-2, 2}) { int x = foot(AX + k) + (i + 1) * D, y = LV[i + 1]; w.set(x, y + 1, AX + k, "stone_bricks"); w.set(x, y + 2, AX + k, "lantern"); for (int s = 1; s < rise; s++) w.fill(x - s, LV[i] + 1, AX + k, x - s, y - s, AX + k, WALL); } }
        int v = AX - 7; for (int z = v - 1; z <= v + 1; z++) Kit.chair(w, foot(z) + 4 * D + 3, LV[4] + 1, z, "west", "spruce"); Meta.add("view", "葡萄园观景台", foot(v) + 4 * D + 1 + .5, LV[4] + 1, v + .5, 90, "俯瞰梯田、小镇与海湾");
    }

    /** 酒庄：暖色石墙、陶瓦坡顶，左侧方塔，门前三跨敞廊，正中一跨檐上立石墙挂地名牌，廊内为通高展示窗，窗内陈列酒桶。 */
    static void winery(G g, Pen p) {
        String st = "~sandstone*3|smooth_sandstone*3|cut_sandstone", dk = "stripped_dark_oak_log"; Kit.Tile T = Kit.TERRA; p.clear(-11, 1, -11, 10, 18, 3); for (int x = -11; x <= 10; x++) for (int z = -10; z <= 5; z++) { int c = G.col(p.wx(x, z), p.wz(x, z)); if ((g.occ[c] & (G.KEEP | G.ROAD)) != 0) continue; p.fill(x, -3, z, x, -1, z, "stone"); p.set(x, 0, z, z >= 0 || x < -9 || x > 9 ? "~smooth_sandstone*2|cut_sandstone|sandstone" : "stone_bricks"); g.h[c] = 91; g.mark(p.wx(x, z), p.wz(x, z), z >= 0 ? G.KEEP : G.BUILD); }
        p.walls(-4, 1, -9, 8, 5, -3, st); p.fill(-4, 0, -9, 8, 0, -3, "spruce_planks"); Kit.quoins(p, -4, -9, 8, -3, 1, 5, "cut_sandstone|smooth_sandstone"); for (int x = -4; x <= 8; x++) for (int z : new int[]{-9, -3}) p.set(x, 1, z, "stone_bricks|cobblestone|andesite"); Kit.gable(p, -4, -9, 8, -3, 6, T, true, 1, st); Kit.chimney(p, 6, 8, -7, 4, "bricks");
        // 敞廊
        for (int x = -4; x <= 8; x += 4) { p.set(x, 1, 1, "stone_bricks"); p.fill(x, 2, 1, x, 3, 1, dk); p.set(x, 4, 1, dk + "[axis=x]"); for (int k : new int[]{-1, 1}) if (x + k >= -4 && x + k <= 8) p.set(x + k, 3, 1, "dark_oak_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]"); p.set(x, 4, 0, dk + "[axis=z]"); p.set(x, 4, -1, dk + "[axis=z]"); p.set(x, 4, -2, dk + "[axis=z]"); } for (int x = -4; x <= 8; x++) if (p.air(x, 4, 1)) p.set(x, 4, 1, dk + "[axis=x]"); for (int x = -5; x <= 9; x++) { p.set(x, 6, -2, T.slab("bottom")); p.set(x, 5, -1, T.full()); p.set(x, 5, 0, T.full()); p.set(x, 5, 1, T.slab("bottom")); if (x < 0 || x > 4) p.set(x, 4, 2, T.slab("top")); p.set(x, 5, -2, T.full()); }
        p.fill(0, 1, -5, 4, 4, -3, "smooth_sandstone"); p.fill(1, 1, -6, 3, 3, -6, "dark_oak_planks"); p.fill(1, 1, -4, 3, 3, -4, "air"); p.fill(1, 1, -5, 3, 2, -5, "barrel[facing=south]"); p.fill(1, 3, -5, 3, 3, -5, "air"); p.set(2, 3, -4, "lantern[hanging=true]"); p.fill(1, 1, -3, 3, 3, -3, "glass_pane"); Kit.window(p, -2, 2, -3, 1, 2, "dark_oak", true, "smooth_sandstone"); Kit.window(p, 6, 2, -3, 1, 2, "dark_oak", true, "smooth_sandstone"); p.fill(0, 5, 1, 4, 6, 1, "smooth_sandstone"); for (int x = 0; x <= 4; x++) p.set(x, 7, 1, T.slab("bottom")); Board.at(p.g, 208, 96, 43, "west", "招牌", "酒庄", 5, 2); for (int x : new int[]{-2, 6}) { p.set(x, 4, 0, "dark_oak_fence"); p.set(x, 3, 0, "lantern[hanging=true]"); }
        // 塔楼
        p.walls(-9, 1, -8, -5, 11, -4, st); p.fill(-8, 0, -7, -6, 0, -5, "stone_bricks"); Kit.quoins(p, -9, -8, -5, -4, 1, 11, "cut_sandstone|smooth_sandstone"); p.stairRing(-10, 8, -9, -4, -3, "smooth_sandstone", "top"); for (int x = -4; x <= 8; x++) if (x == -4) p.set(x, 8, -3, "smooth_sandstone_stairs[facing=west,half=top]"); for (int x : new int[]{-8, -7, -6}) for (int z : new int[]{-8, -4}) p.fill(x, 9, z, x, 10, z, "air"); for (int z : new int[]{-7, -6, -5}) for (int x : new int[]{-9, -5}) p.fill(x, 9, z, x, 10, z, "air"); p.fill(-8, 8, -7, -6, 8, -5, "spruce_planks"); for (int x : new int[]{-8, -7, -6}) for (int z : new int[]{-8, -4}) p.set(x, 9, z, "sandstone_wall"); for (int z : new int[]{-7, -6, -5}) for (int x : new int[]{-9, -5}) p.set(x, 9, z, "sandstone_wall"); Kit.hip(p, -9, -8, -5, -4, 12, T, 1, 9); p.set(-7, 11, -6, "iron_chain"); p.set(-7, 10, -6, "bell[attachment=ceiling]"); p.fill(-8, 12, -7, -6, 12, -5, "spruce_planks"); Kit.window(p, -7, 2, -4, 1, 2, "dark_oak", false, st); Kit.window(p, -7, 5, -4, 1, 2, null, true, st); Kit.ivy(p, -9, 7, -3, 6, "north"); Kit.ivy(p, -5, 6, -3, 4, "north");
        for (int q : new int[]{1, 3}) { Pen s = q == 1 ? p.at(-9, 0, -6).turn(1) : p.at(8, 0, -6).turn(3); Kit.window(s, 0, 2, 0, 1, 2, "dark_oak", true, st); if (q == 1) Kit.window(s, 0, 5, 0, 1, 2, null, false, st); }
        // 前庭：酒桶、长桌、果筐、丝柏
        for (int x = 5; x <= 7; x++) p.set(x, 1, -2, "barrel[facing=south]"); for (int x = -3; x <= -1; x++) p.set(x, 1, -2, "spruce_stairs[facing=north]"); for (int x = -10; x <= -8; x++) p.set(x, 1, 1, x == -9 ? "spruce_fence" : "spruce_stairs[facing=" + (x < -9 ? "west" : "east") + "]"); p.set(-9, 2, 1, "brown_carpet"); p.set(-9, 1, 0, "spruce_stairs[facing=north]"); p.set(-7, 1, 3, "barrel[facing=up]"); p.set(-7, 2, 3, "purple_carpet"); p.set(-6, 1, 3, "barrel[facing=up]"); p.set(-6, 2, 3, "purple_carpet"); Kit.lamp(p, 9, 1, 4, 0); Kit.lamp(p, -10, 1, 4, 0);
        for (int[] c : new int[][]{{10, -1}, {10, -5}, {-11, -4}, {-11, -9}, {10, -10}}) { p.set(c[0], 0, c[1], "grass_block"); Flora.cypress(g, p.wx(c[0], c[1]), 91, p.wz(c[0], c[1]), 9 + G.hash(c[0], 1, c[1], 516) % 4); } Meta.add("poi", "酒庄", p.wx(2, 3) + .5, 92, p.wz(2, 3) + .5, -90, "葡萄梯田顶端，敞廊可歇脚");
    }
    static double reach(int x, int z) { return 1 - Math.hypot((x - 206) / (20 + 2 * G.noise(x * .09, z * .09, 517)), (z - 64.5) / (10.5 + 1.5 * G.noise(x * .09, z * .09, 518))); }
    /** 薰衣草田：抚平缓坡，双行花垄与窄土埂相间；田边木椅正前方只种矮花，坐下可望到海。 */
    static void lavender(G g, Terrain t) {
        WildLand l = new WildLand(g, t, 180, 46, 232, 82); float[] src = l.h.clone(); for (int z = l.z0 + 3; z <= l.z1 - 3; z++) for (int x = l.x0 + 3; x <= l.x1 - 3; x++) { if (reach(x, z) < -.12 || (g.occ(x, z) & G.KEEP) != 0) continue; double s = 0; int n = 0; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { s += src[l.i(x + a, z + b)]; n++; } if (Math.abs(s / n - src[l.i(x, z)]) < 2) l.set(x, z, s / n); } l.apply();
        for (int z = l.z0; z <= l.z1; z++) for (int x = l.x0; x <= l.x1; x++) { if (reach(x, z) < 0 || (g.occ(x, z) & ~G.SOFT & ~G.PAD) != 0) continue; int y = g.hi(x, z), k = Math.floorMod((int) Math.floor(x + .22 * (z - 60) + 2.2 * Math.sin((z - 54) * .13)), 4); double st = 0; for (int[] d : WildKit.D4) st = Math.max(st, Math.abs(g.h(x + d[0], z + d[1]) - y)); if (st > 1.2) continue; g.mark(x, z, G.KEEP); if (!g.air(x, y + 1, z)) g.set(x, y + 1, z, G.AIR); if (k == 3) { g.set(x, y, z, Mix.of("~coarse_dirt*3|rooted_dirt|gravel").at(x, y, z)); continue; } g.set(x, y, z, "grass_block"); double r = G.rnd(x, 1, z, 519); if (k == 1 && r < .16 && (Math.abs(x - 209) > 5 || z < 66 || z > 77)) { g.set(x, y + 1, z, "lilac"); g.set(x, y + 2, z, "lilac[half=upper]"); } else if (r < .97) g.set(x, y + 1, z, r > .9 ? "cornflower" : "allium"); }
    }
    /** 花田小径：自酒庄前庭南缘穿过花垄，下到首级走道；岔出一小段通往田边木椅。 */
    static void path(G g, Terrain t, Pen w) {
        WildKit.path(g, t, 3, WildKit.TRAIL, new double[]{208, 53.4, 91}, new double[]{207.2, 57, 89.3}, new double[]{203, 61, 87.5}, new double[]{196, 64, 85.8}, new double[]{189, 63.5, 83.9}, new double[]{184.4, 60, 82.4}, new double[]{182.4, 55.5, 80.9}, new double[]{181.4, 51, 80});
        int y = g.hi(208, 66) + 1; WildKit.path(g, t, 2.4, WildKit.TRAIL, new double[]{203.4, 61.4, 87.5}, new double[]{204.6, 65, y - 1.4}, new double[]{207.4, 67.2, y - 1});
        for (int x = 207; x <= 211; x++) for (int z = 66; z <= 67; z++) { w.clear(x, y, z, x, y + 2, z); w.fill(x, Math.min(g.hi(x, z), y - 1), z, x, y - 1, z, WAY); g.h[G.col(x, z)] = y - 1; w.mark(x, z, G.KEEP); } Kit.bench(w, 208, y, 66, 3, "south", "spruce"); for (int[] c : new int[][]{{199, 60}, {187, 59}, {209, 60}}) if ((g.occ(c[0], c[1]) & G.ROAD) == 0) WildKit.post(w, c[0], g.hi(c[0], c[1]) + 1, c[1], 4, "south"); Meta.add("view", "东坡薰衣草田", 200.5, g.hi(200, 63) + 1.5, 63.5, 30, "花垄小径，连接酒庄与首级台地");
    }
}
