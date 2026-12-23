package mod;

import lobby.*;

/** M6 玩具店「发条」：门脸由几块巨型积木搭成，条纹屋顶上插着发条钥匙；店里坐着一只大布熊，小火车绕墙而行。局部坐标：x -5..5，z -11..0，地面 y=0。 */
final class MarketToys {
    static final String WH = "white_concrete", BI = "birch"; static final String[] C = {"red", "yellow", "light_blue", "lime", "orange", "pink", "purple"};
    static String con(int i) { return C[Math.floorMod(i, C.length)] + "_concrete"; }

    static void build(G g, Pen p) {
        MarketKit.lot(p, -5, -11, 5, 0, 24, "stone_bricks*3|andesite", "birch_planks");
        shell(p); front(p); bear(p); for (int k = -1; k <= 1; k += 2) p.fill(2 * k, 1, -10, 3 * k, 3, -10, WH); railway(p); counter(p); balloons(p);
        Meta.add("shop", "发条玩具铺", p.wx(0, -2) + .5, p.wy(1), p.wz(0, -2) + .5, -90, "积木搭成的店面，里面坐着一只大布熊");
    }

    static void shell(Pen p) {
        p.walls(-5, 1, -11, 5, 9, 0, WH);
        // 波点墙与彩色角柱
        for (int y = 2; y <= 8; y += 2) { int o = y % 4 == 2 ? 0 : 2; for (int z = -10; z <= -1; z++) if (Math.floorMod(z + o, 4) == 1) for (int x : new int[]{-5, 5}) p.set(x, y, z, con(MarketKit.hash(p, x, y, z, 81) % 7)); for (int x = -4; x <= 4; x++) if (Math.floorMod(x + o, 4) == 0) p.set(x, y, -11, con(MarketKit.hash(p, x, y, -11, 81) % 7)); }
        for (int y = 1; y <= 9; y++) { int k = (y - 1) / 3; p.set(-5, y, -11, con(k)); p.set(5, y, -11, con(k + 1)); }
        for (int z = -11; z <= 0; z++) { p.set(-6, 8, z, "yellow_concrete_stairs[facing=east,half=top]"); p.set(6, 8, z, "yellow_concrete_stairs[facing=west,half=top]"); }
        // 红白条纹坡顶
        for (int z = -12; z <= 1; z++) { String c = Math.floorMod(z, 4) < 2 ? "red_concrete" : WH; for (int i = -1; i < 5; i++) { p.set(-5 + i, 10 + i, z, c + "_stairs[facing=east]"); p.set(5 - i, 10 + i, z, c + "_stairs[facing=west]"); } p.set(0, 14, z, c); p.set(0, 15, z, c + "_slab"); }
        for (int i = 0; i < 5; i++) for (int z : new int[]{-11, 0}) p.fill(-4 + i, 10 + i, z, 4 - i, 10 + i, z, WH);
        // 屋脊上的发条钥匙
        String[] k = {".GG.GG.", "G..G..G", "G..G..G", ".GGGGG.", "...G...", "...G..."}; for (int r = 0; r < k.length; r++) for (int i = 0; i < 7; i++) if (k[r].charAt(i) == 'G') p.set(i - 3, 20 - r, -2, "gold_block");
    }

    static void front(Pen p) {
        // 左红右蓝两块方积木，中间开窗
        for (int s : new int[]{-1, 1}) { String c = s < 0 ? "red_concrete" : "light_blue_concrete"; for (int i = 2; i <= 5; i++) { int x = s * i; p.fill(x, -4, 1, x, 0, 1, "stone_bricks*3|andesite"); p.mark(x, 1, G.BUILD); p.fill(x, 1, 0, x, 4, 1, c); if (i == 3 || i == 4) { p.fill(x, 2, 1, x, 3, 1, "glass_pane"); p.fill(x, 2, 0, x, 3, 0, "air"); p.set(x, 1, 0, WH); } p.set(x, 5, 1, i == 2 ? "air" : MarketKit.pick(p, x, 5, 1, "potted_red_tulip", "potted_dandelion", "potted_cornflower", "potted_orange_tulip")); } }
        p.set(-4, 2, 0, "waxed_copper_golem_statue[copper_golem_pose=running,facing=south]"); p.set(-3, 2, 0, "waxed_oxidized_copper_golem_statue[copper_golem_pose=star,facing=south]"); p.set(3, 2, 0, "lime_concrete"); p.set(3, 3, 0, "red_concrete_slab"); p.set(4, 2, 0, "orange_glazed_terracotta");
        // 黄色拱门
        p.clear(-1, 1, 0, 1, 3, 1); p.fill(-1, 4, 0, 1, 4, 1, "yellow_concrete"); p.fill(-2, 5, 0, 2, 5, 1, "yellow_concrete"); for (int z = 0; z <= 1; z++) { p.set(-1, 3, z, "yellow_concrete_stairs[facing=west,half=top]"); p.set(1, 3, z, "yellow_concrete_stairs[facing=east,half=top]"); } p.fill(-1, 0, 0, 1, 0, 0, "smooth_quartz"); MarketKit.openDoors(p, -1, 1, 1, 0, "bamboo");
        // 上层绿积木与圆窗、四色小窗、山墙星星
        p.fill(-2, 6, 0, 2, 10, 1, "lime_concrete"); p.fill(-1, 7, 1, 1, 9, 1, "glass_pane"); p.fill(-1, 7, 0, 1, 9, 0, "air"); for (int s : new int[]{-1, 1}) { String f = s < 0 ? "west" : "east"; p.set(s, 7, 1, "lime_concrete_stairs[facing=" + f + "]"); p.set(s, 9, 1, "lime_concrete_stairs[facing=" + f + ",half=top]"); String[] q = {"red", "yellow", "light_blue", "orange"}; for (int i = 0; i < 4; i++) p.set(s * (3 + i % 2), 7 + i / 2, 0, q[i] + "_stained_glass"); }
        for (int[] c : new int[][]{{0, 12}, {-1, 12}, {1, 12}, {0, 13}, {0, 11}}) p.set(c[0], c[1], 0, "yellow_concrete");
        Txt.wall(p, 0, 4, 2, "south", BI, "red", true, "", "发条玩具铺"); Txt.wallHang(p, 5, 6, 1, "east", BI, "red", true, "", "发条", "玩具铺");
        // 门边棒棒糖灯
        for (int s : new int[]{-1, 1}) { p.set(s * 2, 0, 2, "smooth_quartz"); for (int y = 1; y <= 3; y++) p.set(s * 2, y, 2, "end_rod[facing=up]"); p.set(s * 2, 4, 2, "pearlescent_froglight"); }
    }

    static void blob(Pen p, double cx, double cy, double cz, double rx, double ry, double rz, String m) { for (int x = (int) Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) for (int y = (int) Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) for (int z = (int) Math.floor(cz - rz); z <= Math.ceil(cz + rz); z++) { double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz; if (a * a + b * b + c * c <= 1) p.set(x, y, z, m); } }
    /** 坐着的大布熊，系红围脖。 */
    static void bear(Pen p) {
        String F = "brown_wool", L = "smooth_sandstone"; p.fill(-3, 1, -10, 3, 1, -5, "yellow_carpet"); blob(p, 0, 2, -8.6, 2.6, 2.4, 1.8, F);
        for (int x = -2; x <= 2; x++) for (int y = 5; y <= 8; y++) for (int z = -10; z <= -7; z++) if ((Math.abs(x) == 2 ? 1 : 0) + (y == 5 || y == 8 ? 1 : 0) + (z == -10 || z == -7 ? 1 : 0) < 3) p.set(x, y, z, F);
        for (int x = -2; x <= 2; x++) for (int z = -10; z <= -7; z++) if (Math.abs(x) < 2 || z > -10 && z < -7) p.set(x, 4, z, "red_wool");
        for (int s : new int[]{-1, 1}) { p.fill(s * 2, 9, -9, s * 2, 9, -8, F); p.fill(s * 3, 2, -9, s * 3, 3, -8, F); p.set(s * 3, 2, -7, F); p.fill(s * 2, 1, -7, s * 2, 1, -6, F); p.fill(s * 2, 1, -5, s * 2, 2, -5, F); p.set(s, 7, -7, "black_concrete"); p.set(s, 5, -6, L); }
        p.fill(-1, 1, -7, 1, 3, -7, L); p.set(0, 5, -6, "black_wool"); p.fill(-1, 5, -7, 1, 5, -7, L);
    }

    /** 沿墙高架轨道与左侧的火车沙盘。 */
    static void railway(Pen p) {
        for (int s : new int[]{-1, 1}) for (int z = -10; z <= -1; z++) { p.set(s * 4, 4, z, BI + "_slab[type=top]"); p.set(s * 4, 5, z, z == -1 ? "rail[shape=" + (s < 0 ? "north_east" : "north_west") + "]" : "rail[shape=north_south]"); } for (int x = -3; x <= 3; x++) { p.set(x, 4, -1, BI + "_slab[type=top]"); p.set(x, 5, -1, "rail[shape=east_west]"); }
        train(p, -4, 5, -7, 4); for (int s : new int[]{-1, 1}) p.set(s * 4, 5, -11, "black_concrete");
        // 沙盘
        for (int x = -4; x <= -2; x++) for (int z = -5; z <= -2; z++) { p.set(x, 1, z, "moss_block"); boolean n = z == -5, q = z == -2, w = x == -4, e = x == -2; if (x == -3 && !n && !q) continue; p.set(x, 2, z, "rail[shape=" + (n && w ? "south_east" : n && e ? "south_west" : q && w ? "north_east" : q && e ? "north_west" : n || q ? "east_west" : "north_south") + "]"); }
        for (int z = -5; z <= -2; z++) p.flap(-1, 1, z, BI, "east"); p.set(-3, 2, -4, "mossy_cobblestone"); p.set(-3, 3, -4, "potted_spruce_sapling"); p.set(-3, 2, -3, WH); p.set(-3, 3, -3, "red_concrete_slab"); train(p, -4, 2, -4, 1);
        for (int z = -5; z <= -2; z++) Txt.shelf(p, -4, 3, z, "east", BI, new String[][]{{"minecart", "chest_minecart", "furnace_minecart"}, {"slime_ball", "ender_pearl", "fire_charge"}, {"oak_boat", "birch_boat", "cherry_boat"}, {"music_disc_cat", "goat_horn", "music_disc_chirp"}}[z + 5]);
    }
    /** 小火车：车头朝 -Z，后接 n 节货厢。 */
    static void train(Pen p, int x, int y, int z, int n) {
        p.set(x, y, z, "black_concrete"); p.set(x, y + 1, z, "flower_pot"); String[] load = {"potted_dandelion", "cake", "potted_red_tulip", "red_candle[candles=4,lit=true]"}; if (n > 1) { p.set(x, y, ++z, "red_concrete"); p.set(x, y + 1, z, "red_concrete_slab"); n--; } for (int i = 1; i <= n; i++) { p.set(x, y, z + i, new String[]{"yellow", "light_blue", "lime", "orange"}[i % 4] + "_concrete"); if (n > 1) p.set(x, y + 1, z + i, load[i % 4]); }
    }

    static void counter(Pen p) {
        // 柜台、包好的礼物与墙上的小玩具
        for (int z = -5; z <= -2; z++) { p.set(3, 1, z, "stripped_birch_wood"); Txt.shelf(p, 2, 1, z, "west", BI, new String[][]{{"red_dye", "yellow_dye", "blue_dye"}, {"cookie", "honey_bottle", "cookie"}, {"clock", "compass", "spyglass"}, {"egg", "blue_egg", "brown_egg"}}[z + 5]); Txt.shelf(p, 4, 3, z, "west", BI, new String[][]{{"diamond", "emerald", "amethyst_shard"}, {"rabbit_foot", "feather", "bone"}, {"firework_rocket", "firework_star", "paper"}, {"wooden_sword", "bow", "shield"}}[z + 5]); }
        p.set(3, 2, -5, "pink_glazed_terracotta"); p.set(3, 2, -4, "decorated_pot"); p.set(3, 2, -2, "yellow_candle[candles=4,lit=true]");
        // 熊两侧的积木台阶
        int[] h = {3, 3, 2, 2, 1}; for (int s : new int[]{-1, 1}) for (int i = 0; i < 5; i++) for (int y = 1; y <= h[i]; y++) p.set(s * 4, y, -10 + i, con(MarketKit.hash(p, s * 4, y, -10 + i, 83) % 7));
        // 跳房子地砖
        int[][] sq = {{0, -1, 0}, {0, -2, 4}, {-1, -3, 1}, {1, -3, 3}, {0, -4, 2}, {-1, -5, 6}, {1, -5, 5}}; for (int[] c : sq) p.set(c[0], 0, c[1], con(c[2]));
    }

    static void balloons(Pen p) {
        String[] glow = {"pearlescent_froglight", "ochre_froglight", "verdant_froglight"}; for (int x = -3; x <= 3; x++) for (int z = -10; z <= -1; z++) { if (x > 0 && z >= -6 && z <= -2) continue; int y = 14 - Math.max(1, Math.abs(x)); double r = MarketKit.rnd(p, x, 9, z, 84); if (r > .5) continue; int k = MarketKit.hash(p, x, 8, z, 85); p.set(x, y, z, k % 9 == 0 ? glow[k / 9 % 3] : C[k % 7] + "_wool"); if (z > -7 || Math.abs(x) == 3) for (int i = 1; i <= 1 + k / 7 % 2; i++) p.setIfAir(x, y - i, z, "iron_chain"); }
        // 热气球
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int y = 8; y <= 10; y++) if (Math.abs(a) + Math.abs(b) + Math.abs(y - 9) < 3) p.set(2 + a, y, -4 + b, (a + b & 1) == 0 ? "light_blue_wool" : "white_wool"); p.fill(2, 11, -4, 2, 12, -4, "iron_chain"); p.set(2, 7, -4, "iron_chain"); p.set(2, 6, -4, "barrel[facing=up]");
        for (int s : new int[]{-1, 1}) { MarketKit.pendant(p, s * 2, 12, s < 0 ? -4 : -2, 5, "iron_chain", "lantern"); p.set(s * 4, 4, -1, BI + "_planks"); MarketKit.lantern(p, s * 4, 3, -1); }
    }
}
