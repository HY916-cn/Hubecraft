package mod;

import lobby.*;

/** 主楼内饰：中庭铜鲸与珊瑚池、问讯台、水幕大楼梯、环廊、玩法大厅、荣誉馆、游客中心、休息廊、观景塔。坐标同 Hall。 */
final class HallIn {
    static G g; static Pen p; static final String W = Hall.W, TR = Hall.TR, TC = Hall.TC, CU = Hall.CU, QP = "quartz_pillar", CQ = "chiseled_quartz_block", GOLD = "gold_block"; static final int F2 = 7, SZ = Hall.SZ;
    static void build(G gg, Pen pp) {
        g = gg; p = pp; floors(); gallery(); piers(); pool(); whale(); desk(); stairs(); garden();
        shell(p); shell(p.flip()); games(); honor(); visitor(); lounge(); spiral(p); spiral(p.flip()); signs(); meta();
    }

    // ---------- 中庭 ----------
    static void floors() {
        for (int x = -16; x <= 16; x++) for (int z = -57; z <= -6; z++) { int a = Math.abs(x); boolean grid = Math.floorMod(x + 30, 6) == 0 || Math.floorMod(-z - 6, 6) == 0; String m = a >= 15 ? "polished_deepslate" : a == 14 ? TC : grid ? "smooth_sandstone" : ((x + 60) / 6 + (-z) / 6) % 2 == 0 ? "~calcite*3|polished_diorite" : "~polished_diorite*3|smooth_quartz"; double r = Math.hypot(x, z - SZ); if (r < 8.2) m = r > 7.2 ? TC : r > 6.2 ? "polished_deepslate" : Math.floorMod((int) Math.floor(Math.toDegrees(Math.atan2(x, z - SZ)) / 22.5), 2) == 0 ? "smooth_quartz" : "dark_prismarine"; p.set(x, 0, z, m); }
        for (int z = -12; z <= -7; z++) line(0, z, GOLD); for (int s = -1; s <= 1; s += 2) { String c = s > 0 ? "purple_concrete" : "blue_concrete"; for (int x = 1; x <= 9; x++) line(x * s, -12, x == 9 ? c : GOLD); for (int z = -25; z <= -13; z++) line(9 * s, z, c); for (int x = 10; x <= 17; x++) line(x * s, -25, c); for (int z = -26; z >= -44; z--) line(10 * s, z, "pink_concrete"); for (int x = 9; x >= 0; x--) line(x * s, -44, "pink_concrete"); } for (int z = -45; z >= -68; z--) line(0, z, "pink_concrete");
    }
    static void line(int x, int z, String c) { p.set(x, 0, z, c); }
    static void gallery() {
        for (int x = -16; x <= 16; x++) for (int z = -57; z <= -7; z++) { boolean side = Math.abs(x) >= 12, ends = z >= -11 || z <= -52; if (!side && !ends) continue; boolean edge = side && Math.abs(x) == 12 && !ends || !side && (z == -11 || z == -52); p.set(x, F2, z, edge ? TR : "~smooth_sandstone*2|cut_sandstone"); if (!edge) p.set(x, F2, z, Math.floorMod(x + z, 2) == 0 ? "polished_diorite" : "smooth_quartz"); if (edge) { boolean post = side ? Math.floorMod(-z - 12, 6) == 0 : Math.floorMod(x, 6) == 0; p.set(x, F2 + 1, z, post ? CQ : "waxed_oxidized_copper_bars"); if (post) p.set(x, F2 + 2, z, "lantern"); p.set(x, F2 - 1, z, "smooth_quartz_slab[type=top]"); } }
        for (int s = -1; s <= 1; s += 2) for (int z = -12; z >= -54; z -= 6) { p.fill(12 * s, 1, z, 12 * s, 6, z, QP); p.set(12 * s, 1, z, CQ); p.set(12 * s, 6, z, CQ); if (z != -24) { p.set(14 * s, 6, z + 3, "iron_chain"); p.set(14 * s, 5, z + 3, "lantern[hanging=true]"); } }
        // 环廊长椅、植物与陈列架；中庭首层侧廊
        for (int s = -1; s <= 1; s += 2) { for (int z : new int[]{-15, -33, -45}) { Kit.bench(p, 16 * s, F2 + 1, z - 1, 3, s > 0 ? "west" : "east", "birch"); Kit.plant(p, 16 * s, F2 + 1, z + 3, 1); } for (int z : new int[]{-15, -35}) { Kit.bench(p, 16 * s, 1, z - 1, 3, s > 0 ? "west" : "east", "birch"); Kit.plant(p, 16 * s, 1, z + 3, 3); Kit.plant(p, 16 * s, 1, z - 3, 1); } Txt.shelf(p, 16 * s, F2 + 3, -19, s > 0 ? "west" : "east", "birch", "nautilus_shell", "heart_of_the_sea", "spyglass"); Txt.shelf(p, 16 * s, F2 + 3, -37, s > 0 ? "west" : "east", "birch", "clock", "compass", "oak_boat"); }
        // 通往露台的门
        for (int s = -1; s <= 1; s += 2) { for (int x = 14; x <= 15; x++) p.fill(x * s, F2 + 1, -6, x * s, F2 + 3, -6, "air"); p.fill(13 * s, F2 + 1, -6, 13 * s, F2 + 4, -6, TC); p.fill(16 * s, F2 + 1, -6, 16 * s, F2 + 4, -6, TC); p.fill(14 * s, F2 + 4, -6, 15 * s, F2 + 4, -6, TC); }
    }
    /** 中央塔楼下的四根束柱与拱。 */
    static void piers() {
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) { int x = 8 * sx, z = SZ + 8 * sz; p.fill(x, 1, z, x, 28, z, QP); p.fill(x + sx, 1, z, x + sx, 26, z, QP); p.fill(x, 1, z + sz, x, 28, z + sz, QP); p.fill(x + sx, 1, z + sz, x + sx, 26, z + sz, QP); for (int y : new int[]{1, F2, 20}) { p.fill(x, y, z, x + sx, y, z + sz, y == F2 ? TC : CQ); } p.fill(x, 2, z, x + sx, 2, z + sz, TC); }
        for (int k = 0; k < 4; k++) { Pen q = p.at(0, 0, SZ).turn(k); for (int u = -8; u <= 8; u++) { int lo = (int) Math.round(27 - Math.pow(Math.abs(u) / 8.0, 3) * 7); for (int y = lo; y <= 28; y++) { if (q.air(u, y, 8)) q.set(u, y, 8, y == lo ? TR : W); } } }
        // 三层环形吊灯
        int[][] rg = {{21, 5}, {25, 4}, {29, 2}}; for (int[] a : rg) { p.tube(0, a[0], a[0], SZ, a[1] - .55, a[1] + .45, "waxed_cut_copper"); for (int k = 0; k < 8; k++) { double t = Math.toRadians(k * 45); int x = (int) Math.round(Math.sin(t) * a[1]), z = SZ + (int) Math.round(Math.cos(t) * a[1]); if (!p.air(x, a[0], z)) { p.set(x, a[0] - 1, z, "lantern[hanging=true]"); p.set(x, a[0] + 1, z, "candle[candles=3,lit=true]"); } } } for (int k = 0; k < 4; k++) { double t = Math.toRadians(k * 90); int x = (int) Math.round(Math.sin(t) * 5), z = SZ + (int) Math.round(Math.cos(t) * 5); p.fill(x, 22, z, x, 49, z, "iron_chain"); } p.fill(0, 30, SZ, 0, 59, SZ, "iron_chain"); p.disc(0, 29, SZ, 1.5, "waxed_cut_copper"); p.set(0, 28, SZ, "ochre_froglight");
        for (int k = 0; k < 8; k++) { double t = Math.toRadians(k * 45 + 22.5); int x = (int) Math.round(Math.sin(t) * 5.4), z = SZ + (int) Math.round(Math.cos(t) * 5.4); p.set(x, 38, z, "ochre_froglight"); }
    }
    static void pool() {
        double cz = -19.5; for (int x = -9; x <= 9; x++) for (int z = -28; z <= -12; z++) { double q = Math.sqrt(x * x / 46.0 + (z - cz) * (z - cz) / 42.0); if (q > 1.16) continue; if (q > 1.0) { p.set(x, 0, z, TR); p.set(x, 1, z, "smooth_quartz_slab"); continue; } double n = G.rnd(x, 1, z, 8); p.set(x, -2, z, "stone"); p.set(x, -1, z, n < .1 ? "sea_lantern" : "~sand*3|smooth_sandstone|prismarine"); String[] c = {"tube", "brain", "bubble", "fire", "horn"}; String k = c[(int) (G.noise(x * .3, z * .3, 5) * 6 + 12) % 5]; if (q > .8) { p.set(x, 0, z, "prismarine_brick_slab[waterlogged=true]"); continue; } p.set(x, 0, z, n > .84 ? k + "_coral_fan" : n > .7 ? k + "_coral" : n > .64 ? "sea_pickle[pickles=3]" : n > .5 ? "seagrass" : "water"); if (n > .84 || n > .7 || n > .64 && n <= .7) p.set(x, 0, z, G.with(p.get(x, 0, z), "waterlogged", "true")); if (n < .06 && q < .8) p.set(x, 1, z, "lily_pad"); }
        for (int[] c : new int[][]{{-4, -17}, {3, -22}, {4, -16}, {-3, -23}}) { String k = new String[]{"brain", "fire", "tube", "horn"}[Math.abs(c[0] + c[1]) % 4]; p.set(c[0], 0, c[1], k + "_coral_block"); p.set(c[0], 1, c[1], "air"); p.set(c[0] + 1, 0, c[1], k + "_coral_block"); }
    }
    /** 悬吊的铜鲸，头朝入口。 */
    static void whale() {
        double z0 = -9.5, L = 21; String top = "~waxed_oxidized_copper*3|waxed_oxidized_cut_copper*2|waxed_weathered_copper", belly = "smooth_quartz*3|quartz_bricks";
        for (int z = -32; z <= -9; z++) { double t = (z0 - z) / L; if (t < 0 || t > 1) continue; double w = t < .2 ? 3.35 * Math.sqrt(1 - Math.pow(1 - t / .2, 2)) : t < .42 ? 3.35 : G.lerp(Math.pow((t - .42) / .58, .9), 3.35, .55), h = w * (t < .3 ? .92 : .96), cy = cy(t); for (int x = -4; x <= 4; x++) for (int y = 10; y <= 27; y++) { double a = x / Math.max(.6, w), b = (y - cy) / Math.max(.6, h); if (a * a + b * b > 1.02) continue; boolean bl = b < -.3 + (t < .2 ? .12 : 0) && t < .8; p.set(x, y, z, bl ? belly : top); } }
        // 眼、胸鳍、背鳍、尾鳍
        for (int s = -1; s <= 1; s += 2) { int y = (int) Math.round(cy(.2)) - 1; for (int x = 4; x >= 1; x--) if (!p.air(x * s, y, -14)) { p.set(x * s, y, -14, "polished_blackstone"); break; } for (int i = 0; i < 5; i++) { int fy = (int) Math.round(cy(.36)) - 2 - i / 2; for (int k = 0; k < 3 - i / 2; k++) p.set((3 + i) * s, fy, -17 - i - k, i % 2 == 0 ? CU : "waxed_oxidized_cut_copper_slab[type=top]"); } int ty = (int) Math.round(cy(.97)); for (int i = 0; i <= 5; i++) for (int k = 0; k < (i < 2 ? 4 : i < 4 ? 3 : 2); k++) p.set(i * s, ty + (i > 3 ? 1 : 0), -29 - i / 2 - k + (i == 0 ? 1 : 0), i > 3 ? "waxed_oxidized_cut_copper_slab" : CU); }
        int fy = (int) Math.round(cy(.68)) + 2; p.set(0, fy, -24, CU); p.set(0, fy, -23, CU + "_stairs[facing=north]"); p.set(0, fy + 1, -24, CU + "_stairs[facing=north]");
        for (int z : new int[]{-14, -20}) for (int s = -1; s <= 1; s += 2) { int y = 27; while (y > 8 && p.air(2 * s, y, z)) y--; for (int k = y + 1; k < 31 && p.air(2 * s, k, z); k++) p.set(2 * s, k, z, "iron_chain"); }
    }
    static double cy(double t) { return 17 - 1.3 * Math.sin(Math.min(1, t / .5) * Math.PI) * .6 + 3.4 * t * t; }
    /** 地球仪的陆地轮廓：几块大陆的球面近似。 */
    static boolean land(int x, int y, int z) { double r = Math.sqrt(x * x + y * y + z * z), a = x / r, b = y / r, c = z / r; double[][] k = {{-.35, .35, .87, .86}, {.55, -.25, .8, .9}, {.9, .3, -.3, .88}, {-.9, -.2, -.35, .87}, {.1, .5, -.86, .84}, {0, -1, 0, .93}}; for (double[] q : k) { double l = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2]); if ((a * q[0] + b * q[1] + c * q[2]) / l > q[3]) return true; } return false; }
    static void desk() {
        for (int x = -5; x <= 5; x++) for (int z = SZ - 5; z <= SZ + 5; z++) { double r = Math.hypot(x, z - SZ); if (r <= 4.7 && r > 3.6 && !(Math.abs(x) <= 1 && z < SZ)) { p.set(x, 1, z, "stripped_dark_oak_wood"); p.set(x, 2, z, "smooth_quartz_slab"); } if (r <= 3.6) p.set(x, 0, z, "smooth_quartz"); }
        p.disc(0, 1, SZ, 1.5, CQ); p.set(0, 2, SZ, QP); p.set(0, 3, SZ, GOLD); for (int x = -3; x <= 3; x++) for (int y = 4; y <= 10; y++) for (int z = SZ - 3; z <= SZ + 3; z++) { double r = Math.sqrt(x * x + (y - 7) * (y - 7) + (z - SZ) * (z - SZ)); if (r > 2.95) continue; p.set(x, y, z, r < 1.9 ? "sea_lantern" : land(x, y - 7, z - SZ) ? "~moss_block*4|green_concrete_powder|green_terracotta" : "light_blue_concrete"); }
        for (int i = 0; i < 20; i++) { double a = Math.toRadians(i * 18); p.set((int) Math.round(Math.cos(a) * 4), 7 + (int) Math.round(Math.sin(a) * 1.4), SZ + (int) Math.round(Math.sin(a) * 4), "waxed_cut_copper"); }
        for (int[] q : new int[][]{{-4, SZ}, {4, SZ}, {2, SZ + 4}, {-2, SZ + 4}}) p.set(q[0], 2, q[1], "smooth_quartz"); p.set(-4, 3, SZ, "potted_azure_bluet"); p.set(4, 3, SZ, "potted_pink_tulip"); p.set(2, 3, SZ + 4, "bell[attachment=floor,facing=south]"); p.set(-2, 3, SZ + 4, "lantern"); Txt.wall(p, 0, 1, SZ + 5, "south", "birch", "black", true, "问讯台", "岛屿指南", "在游客中心"); 
    }
    static void stairs() {
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 7; i++) for (int a = 8; a <= 11; a++) { int z = -45 - i, y = 1 + i; p.fill(a * s, 1, z, a * s, y, z, W); p.set(a * s, y, z, "smooth_quartz_stairs[facing=north]"); if (a == 9 || a == 10) p.set(a * s, y, z, "waxed_oxidized_cut_copper_stairs[facing=north]"); } for (int i = 0; i < 7; i++) { int z = -45 - i; p.fill(7 * s, 1, z, 7 * s, 2 + i, z, i % 3 == 0 ? CQ : W); if (i % 3 == 0) p.set(7 * s, 3 + i, z, "lantern"); else p.set(7 * s, 3 + i, z, "smooth_quartz_slab"); } for (int a = 8; a <= 11; a++) { p.set(a * s, F2 + 1, -52, "air"); p.set(a * s, F2 + 2, -52, "air"); } p.set(7 * s, F2 + 1, -52, CQ); p.set(7 * s, F2 + 2, -52, "lantern"); for (int z = -51; z <= -46; z++) { p.set(12 * s, F2 + 1, z, Math.floorMod(-z - 12, 6) == 0 ? CQ : "waxed_oxidized_copper_bars"); } }
        // 水幕：平台前缘落入两侧水池，中间留通道
        for (int s = -1; s <= 1; s += 2) { for (int a = 3; a <= 6; a++) { int x = a * s; p.set(x, F2, -51, "water"); for (int y = 1; y < F2; y++) p.set(x, y, -51, "water[level=8]"); for (int z = -51; z <= -48; z++) { p.set(x, -1, z, (a + z) % 3 == 0 ? "sea_lantern" : "~prismarine|dark_prismarine"); p.set(x, 0, z, z == -48 ? "prismarine_brick_slab[waterlogged=true]" : "water"); p.set(x, -2, z, "stone"); } p.set(x, 0, -47, TR); p.set(x, 1, -47, "smooth_quartz_slab"); p.fill(x, 1, -52, x, 6, -52, "~dark_prismarine*2|prismarine_bricks"); p.set(x, F2 + 1, -52, "waxed_oxidized_copper_bars"); p.set(x, F2, -50, "smooth_quartz_slab[type=top]"); } for (int z = -51; z <= -47; z++) { p.set(2 * s, 0, z, TR); p.set(2 * s, 1, z, "smooth_quartz_slab"); } p.fill(2 * s, 1, -52, 2 * s, 6, -52, QP); p.set(2 * s, F2, -51, TR); p.set(2 * s, 6, -51, "smooth_quartz_stairs[half=top,facing=north]"); p.set(7 * s, 0, -51, W); }
        for (int x = -2; x <= 2; x++) p.set(x, F2 + 1, -52, Math.abs(x) == 2 ? CQ : "waxed_oxidized_copper_bars");
    }
    /** 平台下通道与后侧花厅。 */
    static void garden() {
        for (int s = -1; s <= 1; s += 2) { for (int z : new int[]{-54, -56}) { p.set(5 * s, 6, z, "iron_chain"); p.set(5 * s, 5, z, "lantern[hanging=true]"); } Kit.plant(p, 6 * s, 1, -56, 3); Kit.plant(p, 10 * s, 1, -56, 1); Kit.bench(p, 7 * s + (s > 0 ? 0 : -1), 1, -54, 2, "south", "birch");
            for (int x = 3; x <= 8; x++) for (int z = -66; z <= -60; z++) { double d = Math.hypot(x, z + 58); if (d > 8.3) continue; g.mark(p.wx(x * s, z), p.wz(x * s, z), G.KEEP); if (x == 3 || z == -60) { p.set(x * s, 0, z, TR); p.set(x * s, 1, z, "smooth_quartz_slab"); continue; } p.set(x * s, 0, z, "moss_block"); p.set(x * s, 1, z, G.rnd(x, s, z, 4) < .75 ? "~fern*2|large_fern|azalea|flowering_azalea|allium" : "moss_carpet"); if (G.name(p.get(x * s, 1, z)).equals("large_fern")) p.set(x * s, 2, z, "large_fern[half=upper]"); }
            Flora.palm(g, p.wx(6 * s, -63), 82, p.wz(6 * s, -63), 5); }
        p.set(0, 14, -63, "iron_chain"); p.set(0, 13, -63, "lantern[hanging=true]"); for (int y = 14; y < 24 && p.air(0, y, -63); y++) p.set(0, y, -63, "iron_chain");
    }

    // ---------- 两翼通用：楼板、采光井、门洞、灯 ----------
    static void shell(Pen q) {
        boolean east = !q.m; q.fill(19, F2, -39, 47, F2, -11, "~stripped_birch_log[axis=x]*2|birch_planks*5"); q.fill(19, Hall.EAVE - 1, -39, 47, Hall.EAVE - 1, -11, W); q.fill(19, 0, -39, 47, 0, -11, "smooth_stone");
        int cx = 33, cz = -25; for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { double r = Math.hypot(x - cx, z - cz); boolean hole = east ? r < 6.5 : Math.abs(x - cx) <= 9 && Math.abs(z - cz) <= 8; boolean edge = !hole && (east ? r < 7.6 : Math.abs(x - cx) <= 10 && Math.abs(z - cz) <= 9); if (hole) { q.set(x, F2, z, "air"); } else if (edge) { q.set(x, F2, z, TR); boolean post = east ? Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(x - cx, z - cz)) / 15), 3) == 0 : Math.floorMod(x - cx, 5) == 0 && Math.floorMod(z - cz, 9) == 0 || Math.floorMod(z - cz, 4) == 0 && Math.abs(x - cx) == 10; q.set(x, F2 + 1, z, post ? CQ : "waxed_oxidized_copper_bars"); if (post) q.set(x, F2 + 2, z, "lantern"); }
            if (Math.abs(x - cx) <= 4 && Math.abs(z - cz) <= 4) q.set(x, Hall.EAVE - 1, z, "air"); boolean beam = Math.floorMod(x - 21, 6) == 0 || Math.floorMod(-z - 13, 6) == 0; if (beam && !q.air(x, Hall.EAVE - 1, z)) q.set(x, Hall.EAVE - 2, z, "stripped_dark_oak_log[axis=" + (Math.floorMod(x - 21, 6) == 0 ? "z" : "x") + "]"); if (beam && !q.air(x, F2, z) && !edge) q.set(x, F2 - 1, z, "smooth_quartz_slab[type=top]"); }
        for (int y = Hall.EAVE; y < Hall.EAVE + 9; y++) q.clear(cx - 4, y, cz - 4, cx + 4, y, cz + 4);
        for (int z = -29; z <= -21; z++) q.set(18, F2, z, TC); for (int y0 : new int[]{1, 8}) for (int z = -28; z <= -22; z++) for (int y = 0; y <= 5; y++) for (int x = 17; x <= 18; x++) { double d = y < 3 ? Math.abs(z + 25) : Math.hypot(z + 25, (y - 3) * 1.2); if (y0 + y == F2) continue; if (d <= 2.4) q.set(x, y0 + y, z, "air"); else if (d <= 3.5 && y <= 5) q.set(x, y0 + y, z, TC); }
        for (int x = 23; x <= 43; x += 10) for (int z = -13; z >= -37; z -= 12) { if (x == 33 && z == -25) continue; q.set(x, F2 - 1, z, "iron_chain"); q.set(x, F2 - 2, z, "lantern[hanging=true]"); Kit.chandelier(q, x, Hall.EAVE - 3, z, 1, "birch", 1); }
        // 塔楼门洞
        for (int y0 : new int[]{1, 8}) { q.fill(48, y0, -14, 48, y0 + 2, -12, "air"); q.fill(47, y0, -14, 47, y0 + 2, -12, "air"); for (int z : new int[]{-15, -11}) q.fill(48, y0, z, 48, y0 + 3, z, TC); q.fill(48, y0 + 3, -14, 48, y0 + 3, -12, TC); for (int x = 49; x <= 50; x++) q.fill(x, y0, -14, x, y0 + 2, -12, "air"); }
    }

    // ---------- 玩法大厅（东翼首层） ----------
    static final String[] GATE = {"red", "orange", "yellow", "lime", "cyan", "light_blue", "purple", "magenta"};
    static void games() {
        for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { double r = Math.hypot(x - 33, z + 25); boolean b = x == 19 || x == 47 || z == -39 || z == -11; p.set(x, 0, z, b ? "polished_deepslate" : r < 7.6 && r > 6.4 ? TC : r <= 6.4 ? "smooth_quartz" : Math.floorMod(x + z, 2) == 0 ? "~polished_diorite*3|calcite" : "~polished_andesite*2|smooth_stone"); }
        int n = 0; for (int x = 21; x <= 45; x += 6) gate(p.at(x, 0, -39), n++); for (int z : new int[]{-31, -25, -19}) gate(p.at(47, 0, z).turn(3 - 2), n++);
        // 光井下的樱花树与环形座椅
        for (int x = 28; x <= 38; x++) for (int z = -30; z <= -20; z++) { double r = Math.hypot(x - 33, z + 25); if (r <= 2.6) { p.set(x, 0, z, "grass_block"); p.set(x, 1, z, r < 1 ? "grass_block" : "~pink_petals[flower_amount=4]*2|white_tulip|pink_tulip|azalea"); } else if (r <= 3.6) { p.set(x, 1, z, "smooth_quartz"); } else if (r <= 4.7) { double a = Math.toDegrees(Math.atan2(x - 33, z + 25)); String f = Math.abs(a) < 45 ? "north" : Math.abs(a) > 135 ? "south" : a > 0 ? "west" : "east"; p.set(x, 1, z, "birch_stairs[facing=" + f + "]"); } }
        Flora.cherry(g, p.wx(33, -25), 83, p.wz(33, -25), .72);
        for (int x : new int[]{22, 28, 38, 44}) Kit.plant(p, x, 1, -12, x % 2 == 0 ? 1 : 3); 
    }
    /** 玩法门：彩色光幕与编号。画笔原点为墙内侧第一格，正面朝室内。 */
    static void gate(Pen q, int i) {
        String c = GATE[i]; for (int x = -2; x <= 2; x++) for (int y = 1; y <= 6; y++) { boolean in = Math.abs(x) <= 1 && y <= 4; if (in) { q.set(x, y, 0, c + "_stained_glass"); q.set(x, y, 1, "air"); } else { q.set(x, y, 0, y == 6 ? TR : W); q.set(x, y, 1, y == 6 ? "smooth_quartz_slab[type=top]" : Math.abs(x) == 2 ? QP : W); } } q.set(-2, 1, 1, CQ); q.set(2, 1, 1, CQ); q.set(-2, 5, 1, CQ); q.set(2, 5, 1, CQ); q.set(0, 5, 1, c + "_concrete"); q.set(-1, 5, 0, "sea_lantern"); q.set(0, 5, 0, "sea_lantern"); q.set(1, 5, 0, "sea_lantern"); q.set(-1, 5, 1, W); q.set(1, 5, 1, W); q.set(-1, 4, 1, "smooth_quartz_stairs[half=top,facing=west]"); q.set(1, 4, 1, "smooth_quartz_stairs[half=top,facing=east]");
        for (int x = -1; x <= 1; x++) { q.set(x, 0, 0, c + "_concrete"); q.set(x, 0, 1, c + "_concrete"); q.set(x, 0, 2, Math.abs(x) == 1 ? TC : c + "_concrete"); q.set(x, 0, 3, x == 0 ? c + "_concrete" : TC); } Txt.wall(q, 0, 5, 2, "south", "birch", "black", true, "", "玩法入口 " + (i + 1)); double yaw = switch (q.dir("south")) { case "south" -> 180; case "west" -> -90; case "north" -> 0; default -> 90; }; Meta.add("portal", "玩法入口 " + (i + 1), q.wx(0, 2) + .5, 83, q.wz(0, 2) + .5, yaw, "光幕为 3×4 " + c + "_stained_glass，可绑定传送");
    }

    // ---------- 荣誉馆（东翼二层） ----------
    static void honor() {
        int y = F2 + 1; Kit.rug(p, 27, -37, 39, -35, y, "red", "red"); int[][] pod = {{33, 3}, {30, 2}, {36, 1}}; String[] bl = {"gold_block", "iron_block", "waxed_copper_block"}; for (int i = 0; i < 3; i++) { int x = pod[i][0], h = pod[i][1]; for (int a = x - 1; a <= x + 1; a++) for (int z = -39; z <= -38; z++) p.fill(a, y, z, a, y + h - 1, z, a == x ? CQ : W); p.set(x, y + h - 1, -38, bl[i]); p.g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:armor_stand\",Pos:[%.1fd,%dd,%.1fd],Rotation:[0f,0f],Tags:[\"lobby_statue\"],Invulnerable:1b,NoGravity:1b,ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,equipment:{head:{id:\"minecraft:%s_helmet\",count:1},chest:{id:\"minecraft:%s_chestplate\",count:1},legs:{id:\"minecraft:%s_leggings\",count:1},feet:{id:\"minecraft:%s_boots\",count:1}}}", p.wx(x, -38) + .5, 82 + y + h, p.wz(x, -38) + .5, a(i), a(i), a(i), a(i))); Txt.wall(p, x, y, -37, "south", "birch", "yellow", true, "", new String[]{"冠军", "亚军", "季军"}[i]); }
        for (int k = 0; k < 2; k++) { int z = k == 0 ? -16 : -35; for (int dz = 0; dz <= 5; dz++) for (int dy = 0; dy <= 4; dy++) { boolean e = dz == 0 || dz == 5 || dy == 0 || dy == 4; p.set(19, y + dy, z + dz, e ? "stripped_dark_oak_wood" : "black_concrete"); } p.set(20, y + 4, z + 2, "lantern[hanging=true]"); p.set(20, y + 5, z + 2, "dark_oak_fence"); Txt.wall(p, 20, y + 3, z + 3, "east", "dark_oak", "yellow", true, "", k == 0 ? "跑酷排行榜" : "竞速排行榜"); }
        String[][] it = {{"golden_apple", "diamond", "emerald"}, {"trident", "crossbow", "bow"}, {"music_disc_cat", "goat_horn", "music_disc_wait"}, {"elytra", "firework_rocket", "wind_charge"}}; for (int k = 0; k < 4; k++) { int x = 24 + k * 6; showcase(p, x, y, -12, k); Txt.shelf(p, 47, y + 2, -22 - k * 4 - (k > 1 ? 1 : 0), "west", "dark_oak", it[k]); } for (int z : new int[]{-20, -30}) Kit.bench(p, 45, y, z - 1, 3, "west", "dark_oak"); Kit.plant(p, 46, y, -38, 1); Kit.plant(p, 20, y, -38, 1); Kit.plant(p, 20, y, -12, 1);
    }
    static String a(int i) { return new String[]{"golden", "iron", "copper"}[i]; }
    static void showcase(Pen q, int x, int y, int z, int k) { q.set(x, y, z, "stripped_dark_oak_wood"); q.set(x + 1, y, z, "stripped_dark_oak_wood"); String[] top = {"amethyst_cluster", "dragon_head", "conduit", "lodestone"}; q.set(x, y + 1, z, k == 0 ? "amethyst_cluster[facing=up]" : k == 1 ? "heavy_core" : k == 2 ? "turtle_egg[eggs=3]" : "lantern"); q.set(x + 1, y + 1, z, k == 0 ? "large_amethyst_bud[facing=up]" : k == 1 ? "candle[candles=4,lit=true]" : k == 2 ? "sea_pickle[pickles=4,waterlogged=false]" : "brain_coral_block"); if (k == 3) { q.set(x, y + 1, z, "horn_coral_block"); } q.set(x, y + 2, z, "glass"); q.set(x + 1, y + 2, z, "glass"); }

    // ---------- 游客中心（西翼首层）与休息廊 ----------
    static void visitor() {
        Pen q = p.flip(); for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { boolean b = x == 19 || x == 47 || z == -39 || z == -11, in = Math.abs(x - 33) <= 13 - 3 && Math.abs(z + 25) <= 9 + 1; q.set(x, 0, z, b ? "polished_deepslate" : in ? "dark_prismarine" : "~stripped_oak_log[axis=x]*2|oak_planks*4"); }
        // 沙盘台座（模型由 Model 模块按成图生成）
        for (int x = 21; x <= 45; x++) for (int z = -37; z <= -13; z++) { boolean e = Math.abs(x - 33) == 12 || Math.abs(z + 25) == 12; if (Math.abs(x - 33) > 12) continue; if (e) { q.set(x, 1, z, "stripped_dark_oak_wood"); q.set(x, 2, z, "smooth_quartz_slab"); } else { q.set(x, 1, z, "light_blue_concrete"); } }
        // 书墙与指南讲台（靠中庭一侧）
        for (int z : new int[]{-38, -37, -36, -35, -34, -33, -17, -16, -15, -14, -13, -12}) { for (int y = 1; y <= 5; y++) { if (y == 1 || y == 5) q.set(19, y, z, "stripped_dark_oak_wood"); else if (Math.floorMod(z, 6) == 0) q.set(19, y, z, "stripped_dark_oak_log"); else if ((y + z) % 3 == 0) Txt.books(q, 19, y, z, "east"); else q.set(19, y, z, "bookshelf"); } }
        for (int z : new int[]{-31, -19}) { q.set(19, 1, z, "lectern[facing=" + "east" + ",has_book=true]"); q.nbt(19, 1, z, Guidebook.lectern()); q.set(19, 3, z, "lantern[hanging=true]"); q.set(19, 4, z, "dark_oak_fence"); }
    }
    static void lounge() {
        Pen q = p.flip(); int y = F2 + 1; for (int z = -37; z <= -13; z += 6) { if (z == -25) continue; Kit.sofa(q, 21, 22, y, z, "south", "light_blue", "birch"); Kit.table(q, 21, y, z + 2, "birch"); }
        for (int x = 25; x <= 41; x += 4) { Kit.table(q, x, y, -13, "birch"); Kit.chair(q, x - 1, y, -13, "east", "birch"); Kit.chair(q, x + 1, y, -13, "west", "birch"); q.set(x, y + 1, -13, "potted_" + new String[]{"oxeye_daisy", "cornflower", "allium", "pink_tulip", "dandelion"}[(x - 25) / 4]); }
        // 咖啡吧台
        for (int x = 27; x <= 39; x++) { q.set(x, y, -37, "stripped_dark_oak_wood"); q.set(x, y + 1, -37, "smooth_quartz_slab"); if (x % 3 == 0) q.set(x, y, -36, "birch_fence"); if (x % 3 == 0) q.set(x, y + 1, -36, "brown_carpet"); } for (int x = 28; x <= 38; x++) if (x % 2 == 0) { q.set(x, y + 2, -39, "smooth_quartz_slab[type=top]"); } q.set(29, y + 2, -37, "brewing_stand"); q.set(33, y + 2, -37, "cake"); q.set(36, y + 2, -37, "lantern"); q.set(30, y, -39, "smoker[facing=south]"); q.set(31, y, -39, "barrel[facing=south]"); q.set(32, y, -39, "water_cauldron[level=3]"); q.set(35, y, -39, "crafting_table"); q.set(36, y, -39, "barrel[facing=up]"); Txt.wall(q, 33, y, -36, "south", "dark_oak", "yellow", true, "", "云边咖啡");
        for (int z = -34; z <= -16; z += 6) { Kit.table(q, 46, y, z, "birch"); Kit.chair(q, 46, y, z - 1, "south", "birch"); Kit.chair(q, 46, y, z + 1, "north", "birch"); } Kit.plant(q, 46, y, -38, 1); Kit.plant(q, 20, y, -38, 1); Kit.plant(q, 20, y, -12, 1);
    }

    // ---------- 观景塔螺旋坡道 ----------
    static void spiral(Pen q) {
        int cx = Hall.TX, cz = Hall.TZ; double P = 8, r1 = 4.5; int y1 = 22; for (int y = 1; y <= y1 + 4; y++) q.set(cx, y, cz, y % 6 == 0 ? "ochre_froglight" : QP); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (Math.abs(x) + Math.abs(z) == 1) q.fill(cx + x, 1, cz + z, cx + x, y1, cz + z, W);
        double a0 = Math.toRadians(-90); // 自西侧门洞起步，逆时针上升
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r > r1 || Math.abs(x) + Math.abs(z) <= 1) continue; double t = (Math.atan2(x, z) - a0) / (2 * Math.PI); t -= Math.floor(t); for (int k = 0; k < 4; k++) { double h = 1 + (t + k) * P - .8; if (h < 1.01) continue; if (h > y1 + 1) continue; double hh = Math.floor(h * 2) / 2; int y = (int) Math.floor(hh); boolean half = hh - y > .25; if (y >= 1) { q.set(cx + x, y - 1, cz + z, r > 3.6 ? TC : "smooth_quartz"); if (half) q.set(cx + x, y, cz + z, (r > 3.6 ? "cut_sandstone" : "smooth_quartz") + "_slab"); } } }
        // 顶层楼面：坡道末段上方留口
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x, z); if (r > r1 || Math.abs(x) + Math.abs(z) <= 1) continue; double t = (Math.atan2(x, z) - a0) / (2 * Math.PI); t -= Math.floor(t); double h = 1 + (t + 2) * P - .8; boolean hole = h > 19.2 && h < 22.9; if (h >= 22.9 || h <= 19.2) { q.set(cx + x, 22, cz + z, "polished_diorite"); q.fill(cx + x, 23, cz + z, cx + x, 25, cz + z, "air"); } }
    }

    // ---------- 标识 ----------
    static void signs() {
        Txt.hang(p, 0, 6, -11, "south", "birch", "black", true, "问讯台", "后花园", "后花园站", "↑ 直行"); Txt.hang(p, 9, 6, -11, "south", "birch", "black", true, "玩法大厅", "荣誉馆", "观景塔", "右侧 →"); Txt.hang(p, -9, 6, -11, "south", "birch", "black", true, "游客中心", "休息廊", "海岛沙盘", "← 左侧");
        for (int s = -1; s <= 1; s += 2) { Txt.hang(p, 10 * s, 6, -56, "south", "birch", "black", true, "后花园", "瀑布跑酷", "后花园站", "↑ 出门"); }
        int c = 0x66000000; for (int s = -1; s <= 1; s += 2) { double x = p.wx(16 * s, 0) + .5 - s * .6, z = p.wz(0, -25) + .5, yaw = s > 0 ? 90 : -90; Txt.label(g, x, 82 + 6.1, z, yaw, 2.2, "white", c, s > 0 ? "玩法大厅" : "游客中心"); Txt.label(g, x, 82 + 13.2, z, yaw, 2.2, "white", c, s > 0 ? "荣誉馆 · 观景塔" : "休息廊"); }
    }
    static void meta() {
        Meta.add("poi", "主楼大厅", .5, 83, p.wz(0, -8) + .5, 180, "铜鲸、珊瑚池与问讯台"); Meta.add("poi", "玩法大厅", p.wx(20, 0) + .5, 83, p.wz(0, -25) + .5, -90, "8 座编号玩法门"); Meta.add("poi", "游客中心", p.wx(-20, 0) + .5, 83, p.wz(0, -25) + .5, 90, "海岛沙盘与岛屿指南"); Meta.add("poi", "荣誉馆", p.wx(21, 0) + .5, 90, p.wz(0, -25) + .5, -90, "领奖台与两块排行榜底板"); Meta.add("poi", "休息廊", p.wx(-21, 0) + .5, 90, p.wz(0, -25) + .5, 90, "俯瞰沙盘的咖啡廊"); Meta.add("view", "西观景塔", p.wx(-Hall.TX - 6, 0) + .5, 105, p.wz(0, Hall.TZ) + .5, 60, "俯瞰河谷、森林与瀑布"); Meta.add("view", "东观景塔", p.wx(Hall.TX + 6, 0) + .5, 105, p.wz(0, Hall.TZ) + .5, -60, "俯瞰广场、小镇与海湾"); Meta.add("view", "主楼露台", .5, 90, p.wz(0, -3) + .5, 0, "正对出生圆亭与海湾");
    }
}
