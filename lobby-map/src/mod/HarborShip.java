package mod;

import lobby.*;

/** 双桅帆船“海风号”：铜底木身，船尾楼内为船长室，前桅带横帆。局部 x 指向船首，z 为船宽方向，y=0 为海面。 */
final class HarborShip {
    static final String HULL = "dark_oak_planks", BAND = "stripped_birch_wood", DECK = "oak_planks", SPAR = "stripped_spruce_log", GILT = "gold_block";
    static final int FORE = 6, MAIN = -4; // 前桅、主桅

    /** 甲板处半宽与各高度的收分。 */
    static double half(double u, int y) { double w = u >= 0 ? 4.4 * (1 - Math.pow(u / 16, 2.6)) : 4.4 - 1.3 * Math.pow(-u / 15, 2); double[] f = {.12, .4, .66, .84, .94}; double k = y >= 1 ? 1 : f[y + 4]; if (y < 0 && (u > 15 + y * 1.3 || u < -15 - y * .8)) return -1; return w * k; }
    static boolean in(int u, int y, int v) { return u >= -15 && u <= 15 && Math.abs(v) <= half(u, y) + .22; }
    static boolean shell(int u, int y, int v) { return !in(u, y, v - 1) || !in(u, y, v + 1) || !in(u - 1, y, v) || !in(u + 1, y, v); }

    static void build(G g) {
        Pen s = new Pen(g, 115, 62, 154, 0, true); hull(s); deck(s); stern(s); bow(s); rig(s); sails(s); cabin(s);
        Meta.add("poi", "双桅帆船海风号", s.wx(2, 0) + .5, s.wy(4), s.wz(2, 0) + .5, 0, "停泊在主栈桥尽头，可登船参观甲板与船长室");
        Meta.add("treasure", "船长室的旧木箱", s.wx(-12, 1) + .5, s.wy(4), s.wz(-12, 1) + .5, 270, "海风号船尾楼内，航海桌旁");
    }

    static void hull(Pen s) {
        for (int u = -15; u <= 15; u++) for (int y = -4; y <= 3; y++) for (int v = -5; v <= 5; v++) { if (!in(u, y, v)) continue; boolean e = shell(u, y, v); s.set(u, y, v, !e ? y == 3 ? DECK : "spruce_planks" : y < 0 ? "waxed_oxidized_cut_copper*3|waxed_weathered_cut_copper" : y == 0 ? "stripped_dark_oak_wood" : y == 2 ? BAND : HULL); }
        // 舷墙、扶手与舷窗
        for (int u = -7; u <= 15; u++) for (int v = -5; v <= 5; v++) if (in(u, 3, v) && shell(u, 3, v)) { boolean f = u >= 9; if (f) { s.set(u, 4, v, HULL); s.set(u, 5, v, HULL); s.set(u, 6, v, "spruce_slab[type=bottom]"); } else { s.set(u, 4, v, HULL); s.set(u, 5, v, "spruce_slab[type=bottom]"); } }
        for (int u = -13; u <= 10; u += 3) for (int k : new int[]{-1, 1}) { int v = 0; while (in(u, 2, v + k)) v += k; s.set(u, 2, v, "yellow_stained_glass"); s.set(u, 2, v - k, "ochre_froglight"); s.set(u, 3, v + k, "dark_oak_trapdoor[facing=" + (k < 0 ? "north" : "south") + ",half=bottom]"); }
    }

    static void deck(Pen s) {
        // 首楼甲板
        for (int u = 9; u <= 14; u++) for (int v = -4; v <= 4; v++) if (in(u, 3, v) && !shell(u, 3, v)) s.set(u, 4, v, DECK); for (int v = -2; v <= 2; v++) s.set(8, 4, v, "oak_slab[type=bottom]");
        // 舱口格栅、绞盘、缆桩与货物
        for (int u = 0; u <= 2; u++) for (int v = -1; v <= 1; v++) { s.set(u, 3, v, "ochre_froglight"); s.set(u, 4, v, "dark_oak_trapdoor[half=bottom]"); } s.set(4, 4, 0, "stripped_dark_oak_log"); s.set(4, 5, 0, "spruce_slab[type=bottom]");
        s.set(11, 5, 0, "stripped_dark_oak_log"); s.set(11, 6, 0, "dark_oak_pressure_plate"); s.set(-2, 4, 3, "barrel[facing=up]"); s.set(-1, 4, 3, "barrel[facing=up]"); s.set(-2, 5, 3, "lantern"); s.set(6, 4, 3, "stripped_bamboo_block"); s.set(7, 4, 3, "barrel[facing=south]"); s.set(-6, 4, 3, "barrel[facing=up]"); s.set(5, 4, -3, "barrel[facing=up]"); s.set(5, 5, -3, "lantern");
        // 登船口
        for (int u = 1; u <= 2; u++) for (int y = 4; y <= 5; y++) { int v = 0; while (in(u, 3, v - 1)) v--; s.set(u, y, v, "air"); }
    }

    static void stern(Pen s) {
        // 尾楼墙体与甲板
        for (int u = -15; u <= -8; u++) for (int v = -5; v <= 5; v++) if (in(u, 3, v)) { boolean e = shell(u, 3, v) || u == -8; for (int y = 4; y <= 6; y++) s.set(u, y, v, e ? y == 6 ? BAND : HULL : "air"); s.set(u, 7, v, e ? "dark_oak_planks" : DECK); if (shell(u, 3, v)) { s.set(u, 8, v, "dark_oak_fence"); } }
        for (int v = -5; v <= 5; v++) if (in(-15, 3, v)) { s.set(-16, 7, v, "dark_oak_stairs[facing=east,half=top]"); s.set(-16, 3, v, "dark_oak_stairs[facing=east,half=top]"); if (Math.abs(v) <= 2) { s.fill(-15, 4, v, -15, 5, v, v % 2 == 0 ? "yellow_stained_glass" : "stripped_birch_wood"); s.set(-15, 6, v, BAND); } } s.fill(-16, 6, -2, -16, 6, 2, "dark_oak_trapdoor[facing=west,open=true]");
        for (int k : new int[]{-1, 1}) { s.set(-15, 8, k * 3, "stripped_dark_oak_log"); s.set(-15, 9, k * 3, "lantern"); s.set(-15, 6, k * 3, GILT); for (int u : new int[]{-13, -10}) { int v = 0; while (in(u, 3, v + k)) v += k; s.set(u, 5, v, "yellow_stained_glass_pane"); } } s.set(-15, 8, 0, "stripped_dark_oak_log"); s.set(-15, 9, 0, "dark_oak_fence"); s.set(-15, 10, 0, "lantern");
        // 尾楼梯：左右两侧各四级
        for (int k : new int[]{-1, 1}) for (int i = 0; i < 4; i++) { int u = -4 - i; s.set(u, 4 + i, k * 3, "dark_oak_stairs[facing=west]"); s.set(u, 4 + i, k * 2, "dark_oak_stairs[facing=west]"); for (int y = 4; y < 4 + i; y++) { s.set(u, y, k * 3, HULL); s.set(u, y, k * 2, HULL); } }
        for (int v = -1; v <= 1; v++) s.set(-8, 8, v, "dark_oak_fence");
        // 舵轮与罗经柜
        s.set(-11, 8, 0, "grindstone[face=floor,facing=east]"); s.set(-10, 8, 0, "lodestone"); s.set(-10, 9, 0, "lantern"); Kit.bench(s, -13, 8, -1, 3, "east", "dark_oak");
        // 舵
        for (int y = -3; y <= 1; y++) s.set(-16, y, 0, y < 0 ? "waxed_weathered_cut_copper" : HULL);
        Txt.wall(s, -9, 5, -5, "north", "dark_oak", "yellow", true, "", "海风号");
    }

    static void bow(Pen s) {
        // 船首斜桅与金色船首像
        int[][] b = {{15, 5}, {16, 5}, {17, 6}, {18, 6}, {19, 7}, {20, 7}, {21, 8}, {22, 8}, {23, 9}}; for (int[] q : b) s.set(q[0], q[1], 0, SPAR + "[axis=x]"); for (int[] q : new int[][]{{17, 5}, {19, 6}, {21, 7}, {23, 8}}) s.set(q[0], q[1], 0, "spruce_slab[type=top]");
        s.set(16, 4, 0, GILT); s.set(16, 3, 0, "smooth_quartz"); s.set(17, 4, 0, "smooth_quartz_stairs[facing=west,half=top]"); s.set(16, 2, 0, "smooth_quartz_stairs[facing=west,half=top]"); for (int k : new int[]{-1, 1}) { s.set(14, 5, k * 2, "air"); s.set(12, 7, k * 3, "air"); } for (int y = -3; y <= 2; y++) s.set(14, y, -3, "iron_chain");
    }

    static void rig(Pen s) {
        for (int m : new int[]{FORE, MAIN}) { int top = m == FORE ? 29 : 27; s.fill(m, 4, 0, m, top, 0, SPAR); s.set(m, top + 1, 0, "spruce_fence"); s.set(m, top + 2, 0, "waxed_lightning_rod"); // 桅盘
            for (int a = -1; a <= 1; a++) for (int v = -1; v <= 1; v++) if (a != 0 || v != 0) { s.set(m + a, 17, v, "spruce_slab[type=top]"); if (a != 0 && v != 0) s.set(m + a, 18, v, "spruce_fence"); } s.set(m - 1, 18, 0, "lantern");
            // 侧支索
            for (int k : new int[]{-1, 1}) for (int a : new int[]{-1, 1}) { int[][] seg = {{4, 5, 8}, {3, 8, 11}, {2, 11, 14}, {1, 14, 16}}; for (int[] q : seg) for (int y = q[1]; y <= q[2]; y++) if (s.air(m + a, y, k * q[0])) s.set(m + a, y, k * q[0], "iron_chain"); }
            // 桅顶长旗
            for (int i = 0; i < 5; i++) s.set(m - 1 - i, top + 1 - (i > 2 ? 1 : 0), 0, i == 4 ? "red_wool_slab[type=top]" : "red_wool"); }
        // 横桁
        for (int[] y : new int[][]{{19, 5}, {24, 4}, {28, 3}}) for (int v = -y[1]; v <= y[1]; v++) s.set(FORE + 1, y[0], v, SPAR + "[axis=z]");
        // 帆桁与斜桁
        for (int u = -15; u <= MAIN - 1; u++) s.set(u, 9 + (u < -8 ? 1 : 0), 0, SPAR + "[axis=x]"); for (int u = -2; u <= FORE - 1; u++) s.set(u, 7, 0, SPAR + "[axis=x]");
    }

    /** 多边形帆面：poly 为 (u,y) 顶点，中部向 +v 鼓起。 */
    static void sail(Pen s, String mat, int bulge, double[]... poly) {
        for (int u = -18; u <= 24; u++) for (int y = 5; y <= 30; y++) { boolean in = false; double d = 99; int n = poly.length; for (int i = 0, j = n - 1; i < n; j = i++) { double x1 = poly[i][0], y1 = poly[i][1], x2 = poly[j][0], y2 = poly[j][1]; if ((y1 > y) != (y2 > y) && u < (x2 - x1) * (y - y1) / (y2 - y1) + x1) in = !in; double t = Math.max(0, Math.min(1, ((u - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / ((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1)))); d = Math.min(d, Math.hypot(u - x1 - t * (x2 - x1), y - y1 - t * (y2 - y1))); }
            if (!in) continue; int v = d > 1.7 ? bulge : 0; if (s.air(u, y, v)) s.set(u, y, v, mat); }
    }
    static void sails(Pen s) {
        String w = "white_wool*9|smooth_quartz"; // 主帆、前帆
        sail(s, w, 1, new double[]{-4.6, 10.4}, new double[]{-4.6, 18.5}, new double[]{-12.6, 23.4}, new double[]{-15.4, 11}); sail(s, w, 1, new double[]{5.4, 7.6}, new double[]{5.4, 17.5}, new double[]{-2.4, 21.6}, new double[]{-2.6, 7.6});
        for (int i = 0; i <= 8; i++) s.set(-5 - i, 19 + (int) Math.round(i * .6), 0, SPAR + "[axis=x]"); for (int i = 0; i <= 7; i++) s.set(5 - i, 18 + (int) Math.round(i * .55), 0, SPAR + "[axis=x]");
        // 主帆罗盘徽记
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (a == 0 || b == 0 || Math.abs(a) == 1 && Math.abs(b) == 1) for (int v = 0; v <= 1; v++) if (!s.air(-9 + a, 15 + b, v)) s.set(-9 + a, 15 + b, v, a == 0 && b == 0 ? "yellow_wool" : a == 0 || b == 0 ? "blue_wool" : "light_blue_wool");
        // 首三角帆
        sail(s, "white_wool", -1, new double[]{8, 7.4}, new double[]{8, 17}, new double[]{16.4, 6.8}); sail(s, "white_wool", -1, new double[]{12.8, 9}, new double[]{9.4, 22}, new double[]{23, 9.6});
        // 前桅横帆
        for (int[] q : new int[][]{{20, 23, 4}, {25, 27, 3}}) for (int y = q[0]; y <= q[1]; y++) for (int v = -q[2]; v <= q[2]; v++) { boolean mid = Math.abs(v) < q[2] && y < q[1]; s.set(FORE + (mid ? 3 : 2), y, v, "white_wool"); }
    }

    /** 船长室：航海桌、书架、吊床与旧木箱。 */
    static void cabin(Pen s) {
        s.set(-8, 4, 0, "air"); s.set(-8, 5, 0, "air"); s.set(-8, 6, 0, BAND); s.fill(-14, 3, -2, -9, 3, 2, "dark_oak_planks"); for (int u = -12; u <= -10; u++) for (int v = -1; v <= 1; v++) s.set(u, 4, v, "red_carpet");
        s.set(-13, 4, 0, "dark_oak_stairs[facing=west,half=top]"); s.set(-13, 4, -1, "dark_oak_slab[type=top]"); s.set(-13, 4, 1, "dark_oak_slab[type=top]"); s.set(-13, 5, -1, "candle[candles=3,lit=true]"); s.set(-13, 5, 1, "lectern[facing=east]"); s.set(-13, 5, 1, "air"); s.set(-14, 4, 0, "dark_oak_stairs[facing=west]"); s.set(-13, 5, 0, "light_blue_carpet");
        s.set(-14, 4, 2, "chest[facing=east]"); s.set(-14, 4, -2, "barrel[facing=up]"); s.set(-14, 5, -2, "decorated_pot"); for (int u : new int[]{-9, -10}) { s.fill(u, 4, 3, u, 5, 3, "bookshelf"); } s.set(-9, 4, -2, "barrel[facing=up]"); s.set(-9, 5, -2, "lantern"); s.set(-11, 6, 0, "lantern[hanging=true]");
        Txt.shelf(s, -11, 5, 3, "north", "dark_oak", "spyglass", "compass", "filled_map");
    }
}
