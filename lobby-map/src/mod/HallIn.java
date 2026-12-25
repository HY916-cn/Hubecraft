package mod;

import lobby.*;

/** 主楼内饰：中庭蓝鲸与珊瑚池、问讯台、水幕大楼梯、环廊、玩法大厅、荣誉馆、观景塔；西翼见 HallWest。坐标同 Hall。 */
final class HallIn {
    static G g; static Pen p; static final String W = Hall.W, TR = Hall.TR, TC = Hall.TC, CU = Hall.CU, QP = "quartz_pillar", CQ = "chiseled_quartz_block", GOLD = "gold_block"; static final int F2 = 7, SZ = Hall.SZ;
    static void build(G gg, Pen pp) {
        g = gg; p = pp; floors(); gallery(); lights(); pool(); whale(); desk(); stairs(); garden();
        east(); games(); honor(); spiral(p); HallWest.build(p.flip()); signs(); meta();
    }

    // ---------- 中庭 ----------
    /** 环廊立柱与栏杆灯位；拱门（z −28..−22）两侧各立一根，正前方留空。地坪分格与立柱对齐。 */
    static final int[] BAY = {-12, -21, -29, -38, -48};
    static boolean bay(int z) { for (int b : BAY) if (z == b) return true; return false; }
    static void floors() {
        for (int x = -16; x <= 16; x++) for (int z = -57; z <= -6; z++) { int a = Math.abs(x), k = 0; for (int b : BAY) if (z < b) k++; boolean grid = Math.floorMod(x + 30, 6) == 0 || bay(z); String m = a >= 15 ? "polished_deepslate" : a == 14 ? TC : grid ? "smooth_sandstone" : ((x + 60) / 6 + k) % 2 == 0 ? "calcite" : "polished_diorite"; double r = Math.hypot(x, z - SZ); if (r < 8.2) m = r > 7.2 ? TC : r > 6.2 ? "polished_deepslate" : Math.floorMod((int) Math.floor(Math.toDegrees(Math.atan2(x, z - SZ)) / 22.5), 2) == 0 ? "smooth_quartz" : "dark_prismarine"; p.set(x, 0, z, m); }
    }
    static void gallery() {
        for (int x = -16; x <= 16; x++) for (int z = -57; z <= -7; z++) { boolean side = Math.abs(x) >= 12, ends = z >= -11 || z <= -52; if (!side && !ends) continue; boolean edge = side && Math.abs(x) == 12 && !ends || !side && (z == -11 || z == -52); p.set(x, F2, z, edge ? TR : Math.floorMod(x + z, 2) == 0 ? "polished_diorite" : "smooth_quartz"); if (edge) { boolean post = side ? bay(z) : z == -11 && Math.floorMod(x - 3, 6) == 0; p.set(x, F2 + 1, z, post ? CQ : "waxed_oxidized_copper_bars"); if (post) p.set(x, F2 + 2, z, "lantern"); p.set(x, F2 - 1, z, "smooth_quartz_slab[type=top]"); } }
        for (int s = -1; s <= 1; s += 2) { for (int z : BAY) { p.fill(12 * s, 1, z, 12 * s, 6, z, QP); p.set(12 * s, 1, z, CQ); p.set(12 * s, 6, z, CQ); } for (int z : new int[]{-9, -17, -33, -43, -55}) { p.set(14 * s, 6, z, "iron_chain"); p.set(14 * s, 5, z, "lantern[hanging=true]"); } }
        // 侧廊与环廊的长椅，拱门两侧对称
        for (int s = -1; s <= 1; s += 2) for (int z : new int[]{-17, -33}) { for (int y : new int[]{1, F2 + 1}) Kit.bench(p, 16 * s, y, z - 1, 3, s > 0 ? "west" : "east", "birch"); for (int d = -3; d <= 3; d += 6) Kit.plant(p, 16 * s, 1, z + d, 1); }
        // 通往露台的门
        for (int s = -1; s <= 1; s += 2) { for (int x = 14; x <= 15; x++) p.fill(x * s, F2 + 1, -6, x * s, F2 + 3, -6, "air"); p.fill(13 * s, F2 + 1, -6, 13 * s, F2 + 4, -6, TC); p.fill(16 * s, F2 + 1, -6, 16 * s, F2 + 4, -6, TC); p.fill(14 * s, F2 + 4, -6, 15 * s, F2 + 4, -6, TC); }
    }
    /** 中央塔楼下的双层环形吊灯。 */
    static void lights() {
        int[][] rg = {{25, 4}, {29, 2}}; for (int[] a : rg) { p.tube(0, a[0], a[0], SZ, a[1] - .55, a[1] + .45, "waxed_cut_copper"); for (int k = 0; k < 8; k++) { double t = Math.toRadians(k * 45); int x = (int) Math.round(Math.sin(t) * a[1]), z = SZ + (int) Math.round(Math.cos(t) * a[1]); if (!p.air(x, a[0], z)) { p.set(x, a[0] - 1, z, "lantern[hanging=true]"); p.set(x, a[0] + 1, z, "candle[candles=3,lit=true]"); } } } for (int k = 0; k < 4; k++) { double t = Math.toRadians(k * 90); int x = (int) Math.round(Math.sin(t) * 4), z = SZ + (int) Math.round(Math.cos(t) * 4); p.fill(x, 26, z, x, 49, z, "iron_chain"); } p.fill(0, 30, SZ, 0, 59, SZ, "iron_chain"); p.disc(0, 29, SZ, 1.5, "waxed_cut_copper"); p.set(0, 28, SZ, "ochre_froglight");
        for (int k = 0; k < 8; k++) { double t = Math.toRadians(k * 45 + 22.5); int x = (int) Math.round(Math.sin(t) * 5.4), z = SZ + (int) Math.round(Math.cos(t) * 5.4); p.set(x, 38, z, "ochre_froglight"); }
    }
    /** 椭圆珊瑚池：池沿与地面齐平，水深两格，珊瑚礁长在池底。 */
    static void pool() {
        int cz = -17; String[] c = {"tube", "brain", "bubble", "fire", "horn"}; for (int x = -7; x <= 7; x++) for (int z = -22; z <= -12; z++) { if (Math.hypot(x / 6.6, (z - cz) / 4.6) > 1) continue; p.set(x, -3, z, "stone"); if (Math.hypot(x / 5.6, (z - cz) / 3.6) > 1) { p.fill(x, -2, z, x, 0, z, TR); continue; }
            double n = G.rnd(x, 1, z, 8); String k = c[(int) (G.noise(x * .3, z * .3, 5) * 6 + 12) % 5]; p.set(x, -2, z, n < .1 ? "sea_lantern" : "~sand*3|smooth_sandstone|prismarine");
            p.set(x, -1, z, n > .78 ? k + "_coral_block" : n > .62 ? k + "_coral[waterlogged=true]" : n > .52 ? k + "_coral_fan[waterlogged=true]" : n > .46 ? "sea_pickle[pickles=3,waterlogged=true]" : n > .34 ? "seagrass" : "water"); p.set(x, 0, z, n > .86 ? k + "_coral[waterlogged=true]" : "water"); }
    }
    /** 悬吊的蓝鲸，头朝入口。 */
    static void whale() {
        String back = "blue_concrete", side = "light_blue_concrete", fin = "blue_wool";
        for (int z = -32; z <= -9; z++) { double t = (WZ - z) / WL; if (t < 0 || t > 1) continue; double w = wide(t), h = w * (t < .3 ? .92 : .96), cy = cy(t); for (int x = -4; x <= 4; x++) for (int y = 10; y <= 27; y++) { double a = x / Math.max(.6, w), b = (y - cy) / Math.max(.6, h); if (a * a + b * b > 1.02) continue; boolean bl = b < -.3 + (t < .2 ? .12 : 0) && t < .8; p.set(x, y, z, bl ? W : b > .3 || t > .7 ? back : side); } }
        // 眼、胸鳍、背鳍、尾鳍
        for (int s = -1; s <= 1; s += 2) { int y = (int) Math.round(cy(.2)) - 1; for (int x = 4; x >= 1; x--) if (!p.air(x * s, y, -13)) { p.set(x * s, y, -13, "polished_blackstone"); break; } for (int i = 0; i < 5; i++) { int fy = (int) Math.round(cy(.36)) - 2 - i / 2; for (int k = 0; k < 3 - i / 2; k++) p.set((3 + i) * s, fy, -16 - i - k, i % 2 == 0 ? fin : fin + "_slab[type=top]"); } int ty = (int) Math.round(cy(.97)); for (int i = 0; i <= 5; i++) for (int k = 0; k < (i < 2 ? 4 : i < 4 ? 3 : 2); k++) p.set(i * s, ty + (i > 3 ? 1 : 0), -26 - i / 2 - k + (i == 0 ? 1 : 0), i > 3 ? fin + "_slab" : fin); }
        int fy = (int) Math.round(cy(.68)) + 2; p.set(0, fy, -22, fin); p.set(0, fy, -21, fin + "_stairs[facing=north]"); p.set(0, fy + 1, -22, fin + "_stairs[facing=north]");
        for (int z : new int[]{-14, -20}) for (int s = -1; s <= 1; s += 2) { int y = 27; while (y > 8 && p.air(2 * s, y, z)) y--; for (int k = y + 1; k < 31 && p.air(2 * s, k, z); k++) p.set(2 * s, k, z, "iron_chain"); }
    }
    /** 鲸头所在的 z 与身长；t 为自头至尾的位置 0~1，wide 是该处半宽，cy 是该处中心高度。 */
    static final double WZ = -9.5, WL = 17.5;
    static double wide(double t) { return t < .2 ? 3.35 * Math.sqrt(1 - Math.pow(1 - t / .2, 2)) : t < .42 ? 3.35 : G.lerp(Math.pow((t - .42) / .58, .9), 3.35, .55); }
    static double cy(double t) { return 17 - 1.3 * Math.sin(Math.min(1, t / .5) * Math.PI) * .6 + 1.2 * t * t; }
    /** 地球仪海陆：由北到南五个纬度带，每带自 0° 起向东 16 格；g 陆地，s 沙漠，点为海洋。 */
    static final String[] EARTH = {".............g..", ".gg..ss......gg.", ".gg..gg......gg.", "sss.gg......g...", "ggggggg....ggg.."};
    static String earth(int x, int y, int z) { if (Math.abs(y) == 3) return "white_concrete"; char c = EARTH[y + 2].charAt(Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(x, z)) / 22.5) + 1, 16)); return c == 'g' ? "lime_concrete" : c == 's' ? "smooth_sandstone" : "light_blue_concrete"; }
    /** 环形问讯台，中央是直径七格的地球仪，非洲与欧洲朝向大门。 */
    static void desk() {
        for (int x = -5; x <= 5; x++) for (int z = SZ - 5; z <= SZ + 5; z++) { double r = Math.hypot(x, z - SZ); if (r <= 4.7 && r > 3.6 && !(Math.abs(x) <= 1 && z < SZ)) { p.set(x, 1, z, "stripped_dark_oak_wood"); p.set(x, 2, z, "smooth_quartz_slab"); } if (r <= 3.6) p.set(x, 0, z, "smooth_quartz"); }
        p.disc(0, 1, SZ, 1.5, CQ); p.set(0, 2, SZ, QP); p.set(0, 3, SZ, GOLD); for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) for (int z = -3; z <= 3; z++) if (x * x + y * y + z * z <= 11) p.set(x, 7 + y, SZ + z, earth(x, y, z));
        for (int s = -1; s <= 1; s += 2) { p.set(4 * s, 2, SZ, W); p.set(4 * s, 3, SZ, "potted_pink_tulip"); p.set(2 * s, 2, SZ + 4, W); p.set(2 * s, 3, SZ + 4, "lantern"); }
    }
    static void stairs() {
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 7; i++) for (int a = 8; a <= 11; a++) { int z = -45 - i, y = 1 + i; p.fill(a * s, 1, z, a * s, y, z, W); p.set(a * s, y, z, "smooth_quartz_stairs[facing=north]"); if (a == 9 || a == 10) p.set(a * s, y, z, "waxed_oxidized_cut_copper_stairs[facing=north]"); } for (int i = 0; i < 7; i++) { int z = -45 - i; p.fill(7 * s, 1, z, 7 * s, 2 + i, z, i == 0 ? CQ : W); p.set(7 * s, 3 + i, z, i == 0 ? "lantern" : "smooth_quartz_slab"); } for (int a = 8; a <= 11; a++) p.set(a * s, F2 + 1, -52, "air"); p.set(7 * s, F2 + 1, -52, CQ); p.set(7 * s, F2 + 2, -52, "lantern"); }
        // 水幕：平台前缘落入两侧水池，中间留通道
        for (int s = -1; s <= 1; s += 2) { for (int a = 3; a <= 6; a++) { int x = a * s; p.set(x, F2, -51, "water"); for (int y = 1; y < F2; y++) p.set(x, y, -51, "water[level=8]"); for (int z = -51; z <= -48; z++) { p.set(x, -1, z, (a + z) % 3 == 0 ? "sea_lantern" : "~prismarine|dark_prismarine"); p.set(x, 0, z, z == -48 ? "prismarine_brick_slab[waterlogged=true]" : "water"); p.set(x, -2, z, "stone"); } p.set(x, 0, -47, TR); p.set(x, 1, -47, "smooth_quartz_slab"); p.fill(x, 1, -52, x, 6, -52, "dark_prismarine"); p.set(x, F2, -50, "smooth_quartz_slab[type=top]"); } for (int z = -51; z <= -47; z++) { p.set(2 * s, 0, z, TR); p.set(2 * s, 1, z, "smooth_quartz_slab"); } p.fill(2 * s, 1, -52, 2 * s, 6, -52, QP); p.set(2 * s, F2, -51, TR); p.set(2 * s, 6, -51, "smooth_quartz_stairs[half=top,facing=north]"); p.set(7 * s, 0, -51, W); }
        for (int x = -2; x <= 2; x += 4) p.set(x, F2 + 1, -52, CQ);
    }
    /** 平台下通道与后侧花厅：两片花圃各立一株棕榈，中间直通后门。 */
    static void garden() {
        for (int s = -1; s <= 1; s += 2) { p.set(5 * s, 6, -55, "iron_chain"); p.set(5 * s, 5, -55, "lantern[hanging=true]"); Kit.plant(p, 10 * s, 1, -57, 1); Kit.plant(p, 5 * s, 1, -57, 1);
            for (int x = 3; x <= 8; x++) for (int z = -66; z <= -60; z++) { double d = Math.hypot(x, z + 58); if (d > 8.3) continue; g.mark(p.wx(x * s, z), p.wz(x * s, z), G.KEEP); if (x == 3 || z == -60) { p.set(x * s, 0, z, TR); p.set(x * s, 1, z, "smooth_quartz_slab"); continue; } p.set(x * s, 0, z, "moss_block"); p.set(x * s, 1, z, G.rnd(x, s, z, 4) < .75 ? "~fern*2|large_fern|azalea|flowering_azalea|allium" : "moss_carpet"); if (G.name(p.get(x * s, 1, z)).equals("large_fern")) p.set(x * s, 2, z, "large_fern[half=upper]"); }
            palm(6 * s, -63); }
        p.set(0, 14, -63, "iron_chain"); p.set(0, 13, -63, "lantern[hanging=true]"); for (int y = 14; y < 24 && p.air(0, y, -63); y++) p.set(0, y, -63, "iron_chain");
    }
    /** 温室棕榈：树冠高过通道，收在玻璃穹顶以内。 */
    static void palm(int cx, int cz) { p.fill(cx, 1, cz, cx, 7, cz, "stripped_oak_wood"); p.set(cx, 8, cz, "jungle_leaves"); for (int k = 0; k < 8; k++) for (int i = 1; i <= 3; i++) { double a = Math.toRadians(k * 45); int x = cx + (int) Math.round(Math.sin(a) * i), z = cz + (int) Math.round(Math.cos(a) * i), y = i < 3 ? 8 : 7; if (Math.hypot(x, z + 58) < 8.4 && p.air(x, y, z)) p.set(x, y, z, "jungle_leaves"); } }

    // ---------- 东翼外壳 ----------
    /** 东翼：楼板、圆形采光井、门洞与灯；井口用玻璃栏板，四根灯柱立在斜角，正东正西留空。 */
    static void east() {
        p.fill(18, F2, -39, 47, F2, -11, "birch_planks"); p.fill(18, Hall.EAVE - 1, -39, 47, Hall.EAVE - 1, -11, W);
        int cx = 33, cz = -25; for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { double r = Math.hypot(x - cx, z - cz); boolean hole = r < 6.5, edge = !hole && r < 7.85; if (hole) p.set(x, F2, z, "air"); else if (edge) { p.set(x, F2, z, TR); boolean post = Math.abs(x - cx) == 5 && Math.abs(z - cz) == 5; p.set(x, F2 + 1, z, post ? CQ : "glass_pane"); if (post) p.set(x, F2 + 2, z, "lantern"); }
            if (Math.abs(x - cx) <= 4 && Math.abs(z - cz) <= 4) p.set(x, Hall.EAVE - 1, z, "air"); boolean beam = Math.floorMod(x - 21, 6) == 0 || Math.floorMod(-z - 13, 6) == 0, stage = x > 43 && Math.abs(z - cz) < 5; if (beam && !stage && !p.air(x, Hall.EAVE - 1, z)) p.set(x, Hall.EAVE - 2, z, "stripped_dark_oak_log[axis=" + (Math.floorMod(x - 21, 6) == 0 ? "z" : "x") + "]"); if (beam && !p.air(x, F2, z) && !edge) p.set(x, F2 - 1, z, "smooth_quartz_slab[type=top]"); }
        p.clear(cx - 4, Hall.EAVE, cz - 4, cx + 4, Hall.EAVE + 8, cz + 4);
        // 与中庭相通的两层门洞，洞口上方一整行石梁挂门牌
        for (int z = -29; z <= -21; z++) p.set(18, F2, z, TC); for (int y0 : new int[]{1, 8}) for (int z = -28; z <= -22; z++) for (int y = 0; y <= 5; y++) p.fill(17, y0 + y, z, 18, y0 + y, z, Math.abs(z + 25) < 3 && y < 5 ? "air" : TC);
        // 灯挂在天花格心，不在门前
        for (int z : new int[]{-16, -34}) { for (int x = 24; x <= 42; x += 6) { p.set(x, F2 - 1, z, "iron_chain"); p.set(x, F2 - 2, z, "lantern[hanging=true]"); } for (int x = 24; x <= 36; x += 12) { p.set(x, Hall.EAVE - 2, z, "iron_chain"); for (int[] d : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { p.set(x + d[0], Hall.EAVE - 3, z + d[1], "birch_fence"); p.set(x + d[0], Hall.EAVE - 4, z + d[1], "lantern[hanging=true]"); } } }
        // 塔楼门洞
        for (int y0 : new int[]{1, 8}) { p.fill(47, y0, -14, 50, y0 + 2, -12, "air"); for (int z : new int[]{-15, -11}) p.fill(48, y0, z, 48, y0 + 3, z, TC); p.fill(48, y0 + 3, -14, 48, y0 + 3, -12, TC); }
    }

    // ---------- 玩法大厅（东翼首层） ----------
    static final String[] GATE = {"red", "orange", "yellow", "lime", "cyan", "light_blue", "purple", "magenta"};
    static void games() {
        for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { double r = Math.hypot(x - 33, z + 25); boolean b = x == 19 || x == 47 || z == -39 || z == -11; p.set(x, 0, z, b ? "polished_deepslate" : r < 7.6 ? star(x - 33, z + 25) : Math.floorMod(x + z, 2) == 0 ? "polished_diorite" : "polished_andesite"); }
        int n = 0; for (int x = 21; x <= 45; x += 6) gate(p.at(x, 0, -39), n++); for (int z : new int[]{-31, -25, -19}) gate(p.at(47, 0, z).turn(3 - 2), n++);
        for (int x : new int[]{24, 30, 36, 42}) Kit.plant(p, x, 1, -11, 1); for (int z : new int[]{-34, -16}) Kit.bench(p, 19, 1, z - 1, 3, "east", "birch");
    }
    /** 采光井正下方的八角星地纹，四面对称。 */
    static String star(int x, int z) {
        int a = Math.abs(x), b = Math.abs(z), lo = Math.min(a, b), hi = Math.max(a, b); if (hi == 0) return GOLD; if (lo == 0 && hi <= 6 || lo == 1 && hi <= 3) return "dark_prismarine"; if (lo >= 2 && hi <= 3 || lo == 4 && hi == 4) return "polished_deepslate"; return Math.hypot(x, z) > 6.4 ? TC : "smooth_quartz";
    }
    /** 玩法门：彩色光幕与门楣上的数字。画笔原点为墙内侧第一格，正面朝室内。 */
    static void gate(Pen q, int i) {
        String c = GATE[i]; for (int x = -2; x <= 2; x++) for (int y = 1; y <= 6; y++) { boolean in = Math.abs(x) <= 1 && y <= 4; if (in) { q.set(x, y, 0, c + "_stained_glass"); q.set(x, y, 1, "air"); } else { q.set(x, y, 0, y == 6 ? TR : W); q.set(x, y, 1, y == 6 ? "smooth_quartz_slab[type=top]" : Math.abs(x) == 2 ? QP : W); } } q.set(-2, 1, 1, CQ); q.set(2, 1, 1, CQ); q.set(-2, 5, 1, CQ); q.set(2, 5, 1, CQ); q.set(-1, 5, 0, "sea_lantern"); q.set(0, 5, 0, "sea_lantern"); q.set(1, 5, 0, "sea_lantern"); q.set(-1, 4, 1, "smooth_quartz_stairs[half=top,facing=west]"); q.set(1, 4, 1, "smooth_quartz_stairs[half=top,facing=east]");
        for (int x = -1; x <= 1; x++) for (int z = 0; z <= 3; z++) q.set(x, 0, z, c + "_concrete"); Board.wall(q, 0, 2, 0, 2, 5, "south", "门号", "" + (i + 1), 1, 1); double yaw = switch (q.dir("south")) { case "south" -> 180; case "west" -> -90; case "north" -> 0; default -> 90; }; Meta.add("portal", "玩法入口 " + (i + 1), q.wx(0, 2) + .5, 83, q.wz(0, 2) + .5, yaw, "光幕为 3×4 " + c + "_stained_glass，可绑定传送");
    }

    // ---------- 荣誉馆（东翼二层） ----------
    /** 领奖台正对门口，两侧各一面榜墙；红毯自门口绕采光井两侧汇到台前，窗间挂八座玩法门的八色锦旗。 */
    static void honor() {
        int y = F2 + 1; for (int x = 19; x <= 44; x++) for (int z = -36; z <= -14; z++) { double r = Math.hypot(x - 33, z + 25); if (r >= 7.85 && (r < 9.9 || Math.abs(z + 25) < 2)) p.set(x, y, z, "red_carpet"); }
        // 三级领奖台：冠军居中，亚军在左，季军在右
        int[][] pod = {{-25, 3}, {-28, 2}, {-22, 1}}; String[] top = {GOLD, "iron_block", "waxed_copper_block"}, suit = {"golden", "iron", "copper"}; for (int i = 0; i < 3; i++) { int z = pod[i][0], h = pod[i][1]; p.fill(45, y, z - 1, 47, y + h - 1, z + 1, W); p.fill(45, y + h - 1, z - 1, 47, y + h - 1, z + 1, top[i]); Board.wall(p, 44, z, 44, z, y + h - 1, "west", "名次", "" + (i + 1), 1, 1);
            g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:armor_stand\",Pos:[%.1fd,%dd,%.1fd],Rotation:[90f,0f],Tags:[\"lobby_statue\"],Invulnerable:1b,NoGravity:1b,ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,equipment:{head:{id:\"minecraft:%4$s_helmet\",count:1},chest:{id:\"minecraft:%4$s_chestplate\",count:1},legs:{id:\"minecraft:%4$s_leggings\",count:1},feet:{id:\"minecraft:%4$s_boots\",count:1}}}", p.wx(46, z) + .5, 82 + y + h, p.wz(46, z) + .5, suit[i])); }
        for (int z = -29; z <= -21; z++) p.set(46, Hall.EAVE - 1, z, z % 3 == -1 ? "ochre_froglight" : W);
        // 榜墙：5×3 格深色底板，左侧自上而下为金、铁、铜三枚奖牌，右侧可贴排行文字
        for (int s = -1; s <= 1; s += 2) { int c = -25 + 7 * s; p.fill(47, y, c - 2, 47, y + 5, c + 2, W); p.fill(47, y + 1, c - 2, 47, y + 3, c + 2, "black_concrete"); p.fill(46, y, c - 2, 46, y, c + 2, "smooth_quartz_slab"); Board.wall(p, 46, c - 2, 46, c + 2, y + 4, "west", "厅室", s < 0 ? "跑酷榜" : "竞速榜", 5, 1); for (int i = 0; i < 3; i++) Txt.frame(p, 46, y + 3 - i, c - 2, "west", "{id:\"minecraft:" + new String[]{"gold", "iron", "copper"}[i] + "_ingot\",count:1}", true); for (int z : new int[]{c - 3, c + 3}) if (Math.abs(z + 25) == 10) { p.fill(47, y, z, 47, y + 5, z, QP); p.set(47, y, z, CQ); p.set(47, y + 5, z, CQ); } }
        for (int i = 0; i < 8; i++) Txt.banner(p, 24 + i % 4 * 6, y + 3, i < 4 ? -39 : -11, i < 4 ? "south" : "north", GATE[i], "stripe_center:white", "border:white"); for (int z : new int[]{-34, -16}) Kit.bench(p, 19, y, z - 1, 3, "east", "dark_oak"); for (int z : new int[]{-38, -12}) Kit.plant(p, 20, y, z, 1);
    }

    // ---------- 观景塔螺旋坡道 ----------
    static void spiral(Pen q) {
        int cx = Hall.TX, cz = Hall.TZ; double P = 8, r1 = 4.5; int y1 = 22; for (int y = 1; y <= y1 + 4; y++) q.set(cx, y, cz, y % 6 == 0 ? "ochre_froglight" : QP); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (Math.abs(x) + Math.abs(z) == 1) q.fill(cx + x, 1, cz + z, cx + x, y1, cz + z, W); for (int k = 0; k < 5; k++) q.set(cx + (k % 2 == 0 ? -1 : 1), 3 + k * 4 - (k > 1 ? 1 : 0), cz, "ochre_froglight"); // 坡道每半圈一盏壁灯
        double a0 = Math.toRadians(-90); // 自西侧门洞起步，逆时针上升
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r > r1 || Math.abs(x) + Math.abs(z) <= 1) continue; double t = (Math.atan2(x, z) - a0) / (2 * Math.PI); t -= Math.floor(t); for (int k = 0; k < 4; k++) { double h = 1 + (t + k) * P - .8; if (h < 1.01) continue; if (h > y1 + 1) continue; double hh = Math.floor(h * 2) / 2; int y = (int) Math.floor(hh); boolean half = hh - y > .25; if (y >= 1) { q.set(cx + x, y - 1, cz + z, r > 3.6 ? TC : "smooth_quartz"); if (half) q.set(cx + x, y, cz + z, (r > 3.6 ? "cut_sandstone" : "smooth_quartz") + "_slab"); } } }
        // 顶层楼面：坡道末段上方留口
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x, z); if (r > r1 || Math.abs(x) + Math.abs(z) <= 1) continue; double t = (Math.atan2(x, z) - a0) / (2 * Math.PI); t -= Math.floor(t); double h = 1 + (t + 2) * P - .8; boolean hole = h > 19.2 && h < 22.9; if (h >= 22.9 || h <= 19.2) { q.set(cx + x, 22, cz + z, "polished_diorite"); q.fill(cx + x, 23, cz + z, cx + x, 25, cz + z, "air"); } }
    }

    // ---------- 门牌 ----------
    /** 东翼两层的门牌，挂在中庭一侧的门洞上沿。 */
    static void signs() { Board.wall(p, 16, -27, 16, -23, F2 - 1, "west", "厅室", "玩法大厅", 5, 1); Board.wall(p, 16, -27, 16, -23, F2 + 6, "west", "厅室", "荣誉馆", 5, 1); }
    static void meta() {
        Meta.add("poi", "主楼", .5, 83, p.wz(0, -8) + .5, 180, "蓝鲸、珊瑚池与地球仪问讯台"); Meta.add("poi", "玩法大厅", p.wx(20, 0) + .5, 83, p.wz(0, -25) + .5, -90, "8 座编号玩法门"); Meta.add("poi", "荣誉馆", p.wx(21, 0) + .5, 90, p.wz(0, -25) + .5, -90, "三级领奖台与两面榜墙"); Meta.add("poi", "海岛沙盘", p.wx(-20, 0) + .5, 90, p.wz(0, -25) + .5, 90, "主楼二层西侧环廊，隔着玻璃护栏俯瞰全岛模型"); Meta.add("view", "西观景塔", p.wx(-Hall.TX - 6, 0) + .5, 105, p.wz(0, Hall.TZ) + .5, 60, "俯瞰河谷、森林与瀑布"); Meta.add("view", "东观景塔", p.wx(Hall.TX + 6, 0) + .5, 105, p.wz(0, Hall.TZ) + .5, -60, "俯瞰广场、小镇与海湾"); Meta.add("view", "主楼露台", .5, 90, p.wz(0, -3) + .5, 0, "正对出生圆亭与海湾");
    }
}
