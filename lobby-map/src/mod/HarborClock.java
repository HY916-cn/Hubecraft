package mod;

import lobby.*;

/** 钟楼游戏厅：正中方塔兼作门厅，塔后是通高大厅；左侧楼梯接塔内旋梯，直上敞廊。 */
final class HarborClock {
    static final int F = 5, C = 15, R = 19; // 塔内二层楼面、钟盘中心、敞廊楼面
    static final String W = "white_terracotta", TW = "smooth_quartz", TR = "smooth_sandstone", TC = "cut_sandstone", CU = "waxed_oxidized_cut_copper";
    static void build(G g) {
        Pen p = Pen.site(g, 119, 70, 80, "west"); p.clear(-6, 1, -12, 6, 34, 0); p.fill(-6, -4, -12, 6, 0, 0, "stone_bricks*3|andesite"); p.markRect(-8, -13, 9, 0, G.BUILD);
        body(p); tower(p); marquee(p); belfry(p); spiral(p); hall(p); booth(p); around(p);
        Meta.add("game", "钟楼游戏厅", p.wx(0, -2) + .5, p.wy(1), p.wz(0, -2) + .5, 270, "街机、抓娃娃机、气垫球桌与奖品柜台");
        Meta.add("view", "钟楼敞廊", p.wx(3, -3) + .5, p.wy(R + 1), p.wz(3, -3) + .5, 0, "沿大厅左侧楼梯与塔内旋梯登顶，可俯瞰港湾与上街");
        // 门前人行道：双臂灯与长椅
        Pen w = new Pen(g, 0, 0, 0); for (int[] q : new int[][]{{112, 77}, {113, 85}}) { Kit.lamp(new Pen(g, q[0], g.hi(q[0], q[1]) + 1, q[1], 1, false), 0, 0, 0, 1); g.mark(q[0], q[1], G.KEEP); } Kit.bench(w, 117, g.hi(117, 86) + 1, 86, 2, "west", "spruce"); Kit.bench(w, 117, g.hi(117, 75) + 1, 75, 2, "west", "spruce");
    }

    // ---------- 主体 ----------
    static void body(Pen p) {
        p.walls(-6, 1, -12, 6, 9, -1, W); p.walls(-6, 1, -12, 6, 1, -1, "polished_andesite"); p.walls(-6, 5, -12, 6, 5, -1, TR); Kit.quoins(p, -6, -12, 6, -1, 1, 9, TC); p.fill(-5, 4, -12, 5, 9, -12, "pink_terracotta"); p.fill(-5, 4, -12, 5, 4, -12, TR);
        for (int x = -5; x <= 5; x++) for (int z = -11; z <= -1; z++) p.set(x, 0, z, (x + z & 1) == 0 ? "smooth_quartz" : "dark_prismarine");
        p.fill(-5, 10, -11, 5, 10, -2, TW); Kit.cornice(p, -6, -12, 6, -1, 8, TR); Kit.hip(p, -6, -12, 6, -1, 10, Kit.TEAL, 1, 2);
        // 屋脊铜栏
        for (int x = -3; x <= 3; x++) p.set(x, 12, -10, "waxed_oxidized_copper_bars"); for (int z = -10; z <= -7; z++) for (int s : new int[]{-4, 4}) p.set(s, 12, z, z == -10 ? "waxed_oxidized_lightning_rod" : "waxed_oxidized_copper_bars");
        // 正面两翼：橱窗与彩窗
        for (int s : new int[]{-1, 1}) { p.fill(s * 4, 2, -1, s * 5, 3, -1, "glass_pane"); p.fill(s * 4, 4, -1, s * 5, 4, -1, s < 0 ? "pink_stained_glass_pane" : "light_blue_stained_glass_pane"); p.fill(s * 4, 6, -1, s * 5, 7, -1, s < 0 ? "light_blue_stained_glass_pane" : "pink_stained_glass_pane"); for (int x = 4; x <= 5; x++) { p.set(s * x, 1, 0, TR + "_slab[type=top]"); p.set(s * x, 5, 0, TR + "_stairs[facing=north,half=top]"); } }
        // 侧墙：壁柱、海报龛、高窗
        for (int s : new int[]{-1, 1}) for (int z : new int[]{-4, -8}) { p.fill(s * 6, 1, z, s * 6, 9, z, TC); }
        for (int s : new int[]{-1, 1}) for (int[] w : new int[][]{{-3, -2}, {-7, -5}, {-11, -9}}) for (int z = w[0]; z <= w[1]; z++) p.fill(s * 6, 6, z, s * 6, 7, z, (z & 1) == 0 ? "light_blue_stained_glass_pane" : "yellow_stained_glass_pane");
        // 侧墙壁灯与活动旗
        Pen a = p.at(6, 0, 0).turn(3), b = p.at(-6, 0, 0).turn(1); for (int z : new int[]{4, 8}) { Kit.sconce(a, z, 4, 0, "lantern"); Kit.sconce(b, -z, 5, 0, "lantern"); } String[][] fl = {{"magenta", "creeper"}, {"light_blue", "globe"}, {"orange", "flow"}}; int[] at = {2, 6, 10}; for (int i = 0; i < 3; i++) { Txt.banner(a, at[i], 4, 1, "south", fl[i][0], fl[i][1] + ":white", "border:white"); Txt.banner(b, -at[i], 5, 1, "south", fl[i][0], fl[i][1] + ":white", "border:white"); }
    }

    // ---------- 塔身 ----------
    static void tower(Pen p) {
        // 塔基：四角墩与拱券，内部与大厅连通
        p.clear(-2, 1, -5, 2, R, -1);
        for (int x : new int[]{-3, 3}) for (int z : new int[]{0, -6}) { p.fill(x, 1, z, x, 4, z, TC); p.set(x, 1, z, "polished_andesite"); } p.fill(-3, 1, -1, -3, 4, -1, TC); p.fill(3, 1, -1, 3, 4, -1, TC);
        p.fill(-3, F, -6, 3, F, 0, TR); p.fill(-2, F, -5, 2, F, -1, "stripped_birch_wood"); for (int x : new int[]{-2, 2}) { p.set(x, 4, -6, TR + "_stairs[facing=" + (x < 0 ? "west" : "east") + ",half=top]"); } for (int x : new int[]{-3, 3}) { p.set(x, 4, -2, TR + "_stairs[facing=south,half=top]"); p.set(x, 4, -5, TR + "_stairs[facing=north,half=top]"); }
        for (int x : new int[]{-1, 1}) for (int z : new int[]{-2, -4}) p.set(x, F, z, "ochre_froglight");
        // 正门拱
        for (int s : new int[]{-1, 1}) { p.fill(s * 2, 1, 0, s * 2, 4, 0, CU); p.set(s, 4, 0, CU + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]"); } p.set(0, 0, 0, TR); p.set(-1, 0, 0, TR); p.set(1, 0, 0, TR);
        // 筒身
        p.walls(-3, F + 1, -6, 3, R, 0, TW); Kit.quoins(p, -3, -6, 3, 0, F + 1, R - 1, TC); for (int y : new int[]{11, R - 1}) p.walls(-3, y, -6, 3, y, 0, TR); p.ring(-3, 12, -6, 3, 0, CU);
        // 正面高拱窗与两侧窄窗
        p.fill(-1, 7, 0, 1, 9, 0, "light_blue_stained_glass_pane"); p.fill(0, 7, 0, 0, 10, 0, "yellow_stained_glass_pane"); for (int s : new int[]{-1, 1}) p.set(s, 10, 0, TR + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]"); for (int x = -2; x <= 2; x++) p.set(x, 11, 1, TR + "_slab[type=top]");
        for (Pen f : new Pen[]{p.at(0, 0, 0), p.at(-3, 0, -3).turn(1), p.at(0, 0, -6).turn(2), p.at(3, 0, -3).turn(3)}) dial(f);
    }
    /** 钟盘：f 的 z=0 为塔面。 */
    static void dial(Pen f) {
        for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) f.set(x, C + y, 0, Math.abs(x) + Math.abs(y) == 4 ? CU : "ochre_froglight");
        for (int x = -2; x <= 2; x++) { f.set(x, C + 3, 1, CU + "_slab[type=bottom]"); f.set(x, C - 3, 1, CU + "_slab[type=top]"); } for (int s : new int[]{-3, 3}) for (int y = -2; y <= 2; y++) f.set(s, C + y, 1, Math.abs(y) == 2 ? CU : "waxed_oxidized_copper_trapdoor[facing=south,open=true]"); for (int s : new int[]{-3, 3}) for (int y : new int[]{-3, 3}) f.set(s, C + y, 1, "gold_block");
        f.set(0, C, 1, "waxed_lightning_rod[facing=south]"); f.set(0, C + 1, 1, "waxed_lightning_rod[facing=up]"); f.set(0, C + 2, 1, "waxed_lightning_rod[facing=up]"); f.set(1, C, 1, "waxed_lightning_rod[facing=east]"); f.set(2, C, 1, "polished_blackstone_button[facing=south]"); f.set(-2, C, 1, "polished_blackstone_button[facing=south]"); f.set(0, C - 2, 1, "polished_blackstone_button[facing=south]");
    }

    // ---------- 门头灯牌 ----------
    static void marquee(Pen p) {
        for (int x = -3; x <= 3; x++) { p.set(x, 5, 1, x % 2 == 0 ? "ochre_froglight" : TW); p.set(x, 5, 2, (x & 1) == 0 ? "waxed_copper_bulb[lit=true]" : "pink_concrete"); p.set(x, 6, 2, "cyan_concrete"); p.set(x, 6, 1, "cyan_concrete"); p.set(x, 7, 2, (x & 1) == 0 ? "waxed_copper_bulb[lit=true]" : "pink_concrete"); p.set(x, 7, 1, Kit.TEAL.slab("bottom")); }
        for (int s : new int[]{-1, 1}) { p.set(s * 3, 4, 1, TR + "_stairs[facing=north,half=top]"); p.set(s * 4, 6, 2, "cyan_concrete_stairs[facing=" + (s < 0 ? "east" : "west") + "]"); }
        HarborKit.title(p, 0, 6.5, 2, 3.4, "white", "钟楼游戏厅");
        Txt.wall(p, -2, 2, 1, "south", "warped", "yellow", true, "营业中", "欢迎光临"); Txt.wall(p, 2, 2, 1, "south", "warped", "yellow", true, "登塔观景", "厅内左侧楼梯");
    }

    // ---------- 敞廊与尖顶 ----------
    static void belfry(Pen p) {
        p.stairRing(-4, R - 1, -7, 4, 1, TR, "top"); p.fill(-4, R, -7, 4, R, 1, TR); p.ring(-3, R, -6, 3, 0, TC); p.ring(-4, R + 1, -7, 4, 1, "sandstone_wall"); for (int x : new int[]{-4, 4}) for (int z : new int[]{-7, 1}) { p.set(x, R + 1, z, TC); p.set(x, R + 2, z, "lantern"); }
        for (int x : new int[]{-3, 3}) for (int z : new int[]{0, -6}) p.fill(x, R + 1, z, x, R + 4, z, TC); p.walls(-3, R + 4, -6, 3, R + 4, 0, TR); for (Pen f : new Pen[]{p.at(0, 0, 0), p.at(-3, 0, -3).turn(1), p.at(0, 0, -6).turn(2), p.at(3, 0, -3).turn(3)}) for (int s : new int[]{-1, 1}) f.set(s * 2, R + 3, 0, TR + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]");
        int y = R + 5; p.stairRing(-4, y, -7, 4, 1, CU, "bottom"); p.stairRing(-3, y + 1, -6, 3, 0, CU, "bottom"); p.walls(-2, y + 2, -5, 2, y + 2, -1, CU); p.stairRing(-2, y + 3, -5, 2, -1, CU, "bottom"); p.walls(-1, y + 4, -4, 1, y + 4, -2, CU); p.stairRing(-1, y + 5, -4, 1, -2, CU, "bottom"); p.set(0, y + 5, -3, CU); p.set(0, y + 6, -3, CU); p.set(0, y + 7, -3, "gold_block"); p.set(0, y + 8, -3, "waxed_lightning_rod"); p.set(0, y + 9, -3, "waxed_lightning_rod");
        for (int[] d : new int[][]{{0, -1}, {0, -5}, {-2, -3}, {2, -3}}) p.set(d[0], y + 2, d[1], "ochre_froglight");
        // 铜钟
        p.fill(-2, y, -3, 2, y, -3, "stripped_dark_oak_log[axis=x]"); p.stairRing(-1, y - 1, -4, 1, -2, "waxed_cut_copper", "bottom"); p.set(0, y - 1, -3, "waxed_copper_block"); p.ring(-1, y - 2, -4, 1, -2, "waxed_cut_copper"); p.set(0, y - 2, -3, "bell[attachment=ceiling]");
    }

    // ---------- 旋梯 ----------
    static final int[][] TURN = {{2, -1}, {2, -2}, {1, -2}, {0, -2}, {-1, -2}, {-2, -2}, {-2, -1}, {-2, 0}, {-2, 1}, {-2, 2}, {-1, 2}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}};
    static void spiral(Pen p) {
        // 敞廊楼面开口
        p.fill(-2, R, -5, -1, R, -1, "air"); p.fill(0, F + 1, -3, 0, R + 1, -3, "stripped_dark_oak_log"); p.set(0, R + 2, -3, "lantern");
        for (int k = 0; k < 27; k++) { int t = 2 * (F + 1) + k + 1, y = (t - 1) / 2; int[] o = TURN[k % 16]; String s = "birch_slab[type=" + (t % 2 == 0 ? "top" : "bottom") + "]"; p.set(o[0], y, o[1] - 3, s); if (k % 2 == 1) p.set(Integer.signum(o[0]), y, Integer.signum(o[1]) - 3, s); }
        for (int z = -5; z <= -2; z++) { if (z != -3) p.set(0, R + 1, z, "dark_oak_fence"); p.set(-3, R + 1, z, "dark_oak_fence"); }
        // 入口、壁灯
        p.clear(-3, F + 1, -3, -3, F + 3, -2); p.set(-3, F + 3, -2, TR + "_stairs[facing=south,half=top]"); p.set(-3, F + 3, -3, TR + "_stairs[facing=north,half=top]");
    }

    // ---------- 大厅 ----------
    static final String[] HUE = {"red", "orange", "yellow", "lime", "light_blue", "blue", "purple", "magenta"};
    /** 街机：m 朝 +Z，机身在 z=0、操作台在 z=1。 */
    static void cabinet(Pen m, int x, int i) {
        String k = HUE[i % 8]; m.set(x, 1, 0, k + "_concrete"); m.set(x, 1, 1, k + "_concrete_stairs[facing=north,half=top]"); m.set(x, 2, 1, i % 2 == 0 ? "lever[face=floor,facing=north]" : "stone_button[face=floor,facing=north]"); m.set(x, 2, 0, i % 2 == 0 ? k + "_glazed_terracotta[facing=" + new String[]{"south", "west", "north", "east"}[i / 2 % 4] + "]" : new String[]{"pearlescent_froglight", "verdant_froglight", "ochre_froglight", "pearlescent_froglight"}[i / 2 % 4]); m.set(x, 3, 0, k + "_concrete"); m.set(x, 3, 1, k + "_concrete_slab[type=bottom]");
    }
    /** 抓娃娃机：宽 2，玻璃柜里堆着毛绒玩具。 */
    static void claw(Pen m, int x, String c, String toyA, String toyB) {
        p2(m, x, 1, 0, c + "_concrete"); p2(m, x, 1, 1, c + "_concrete"); p2(m, x, 2, 1, "glass_pane"); p2(m, x, 3, 1, "glass_pane"); m.set(x, 2, 0, toyA); m.set(x + 1, 2, 0, toyB); m.set(x, 3, 0, "air"); m.set(x + 1, 3, 0, "grindstone[face=ceiling,facing=north]"); p2(m, x, 4, 0, "ochre_froglight"); p2(m, x, 4, 1, c + "_concrete"); m.set(x + 1, 1, 2, "stone_button[facing=south]"); m.set(x, 1, 2, "waxed_copper_trapdoor[facing=south,half=bottom,open=true]");
    }
    static void p2(Pen m, int x, int y, int z, String s) { m.set(x, y, z, s); m.set(x + 1, y, z, s); }

    static void hall(Pen p) {
        // 右墙街机排与像素螃蟹
        Pen r = p.at(5, 0, 0).turn(1); for (int i = 0; i < 8; i++) cabinet(r, -9 + i, i); // 局部 x 自内向外
        for (int z = -9; z <= -2; z++) p.fill(5, 5, z, 5, 8, z, "black_concrete"); for (int z = -9; z <= -2; z++) { p.set(5, 4, z, TR); p.set(5, 9, z, TR); }
        HarborKit.pixels(r, -9, 5, 0, c -> c == 'o' ? "orange_concrete" : c == 'r' ? "red_concrete" : "black_concrete", "o......o", "oo.oo.oo", ".okrrko.", "o.orro.o");
        // 左侧：抓娃娃机、楼梯与平台
        Pen l = p.at(-5, 0, 0).turn(3); claw(l, 2, "pink", "yellow_wool", "white_wool"); claw(l, 4, "light_blue", "lime_wool", "pink_wool");
        p.fill(-5, F, -4, -4, F, -2, "stripped_birch_wood"); for (int i = 0; i < 5; i++) for (int x = -5; x <= -4; x++) { int z = -9 + i; p.set(x, 1 + i, z, "birch_stairs[facing=south]"); if (z <= -6 && i > 0) p.fill(x, 1, z, x, i, z, TR); }
        p.set(-3, 3, -8, "waxed_oxidized_copper_bars"); p.fill(-3, 3, -7, -3, 4, -7, "waxed_oxidized_copper_bars");
        // 气垫球桌
        for (int x = -1; x <= 1; x++) for (int z = -5; z <= -3; z++) p.set(x, 1, z, x == 0 ? "white_concrete" : "light_blue_concrete"); for (int z = -5; z <= -3; z++) { p.set(-2, 1, z, "dark_oak_trapdoor[facing=west,open=true]"); p.set(2, 1, z, "dark_oak_trapdoor[facing=east,open=true]"); } p.set(0, 2, -3, "red_candle"); p.set(0, 2, -5, "blue_candle"); p.set(1, 2, -4, "polished_blackstone_button[face=floor]");
        // 灯
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-8, -10}) p.set(x, 10, z, "ochre_froglight"); Kit.chandelier(p, 0, 9, -8, 2, "dark_oak", 1);
    }
    /** 奖品柜台：红白条纹摊台、展示架与守摊的大玩偶熊。 */
    static void booth(Pen p) {
        for (int x = -2; x <= 2; x++) { String c = (x & 1) == 0 ? "red" : "white"; p.set(x, 1, -9, c + "_concrete"); p.set(x, 1, -11, "stripped_dark_oak_wood"); p.set(x, 4, -9, c + "_wool_slab[type=top]"); p.set(x, 4, -8, c + "_wool_slab[type=bottom]"); p.set(x, 4, -10, c + "_wool"); p.set(x, 4, -11, "stripped_dark_oak_wood"); }
        String[][] it = {{"clock", "spyglass", "compass"}, {"music_disc_cat", "goat_horn", "music_disc_pigstep"}, {"cake", "cookie", "golden_apple"}, {"nautilus_shell", "heart_of_the_sea", "amethyst_shard"}, {"firework_rocket", "slime_ball", "ender_pearl"}, {"red_dye", "name_tag", "lead"}, {"totem_of_undying", "diamond", "emerald"}, {"bundle", "painting", "book"}, {"turtle_helmet", "elytra", "trident"}, {"egg", "honey_bottle", "sweet_berries"}};
        for (int x = -2; x <= 2; x++) for (int j = 0; j < 2; j++) Txt.shelf(p, x, 2 + j, -11, "south", "cherry", it[(x + 2) * 2 + j]);
        for (int x : new int[]{-2, 2}) p.fill(x, 2, -9, x, 3, -9, "dark_oak_fence"); p.set(-2, 1, -10, "red_concrete"); p.set(-1, 2, -9, "cake"); p.set(1, 2, -9, "lantern"); p.set(0, 3, -10, "lantern[hanging=true]"); p.set(2, 1, -10, "dark_oak_fence_gate[facing=east]");
        // 玩偶熊
        Pen b = p.at(0, 4, -11); String w = "brown_wool", s = "brown_wool_stairs"; b.fill(-1, 1, 0, 1, 4, 0, w); b.set(-1, 5, 0, "brown_wool_slab[type=bottom]"); b.set(1, 5, 0, "brown_wool_slab[type=bottom]"); b.set(-2, 2, 0, s + "[facing=east,half=top]"); b.set(2, 2, 0, s + "[facing=west,half=top]"); b.set(-1, 1, 1, w); b.set(1, 1, 1, w); b.set(0, 1, 1, "white_wool_stairs[facing=north]"); b.set(0, 2, 1, "red_wool_stairs[facing=north,half=top]"); b.set(-1, 1, 2, "white_wool_slab[type=bottom]"); b.set(1, 1, 2, "white_wool_slab[type=bottom]"); b.set(0, 3, 1, "white_wool_slab[type=bottom]"); b.set(-1, 4, 1, "polished_blackstone_button[facing=south]"); b.set(1, 4, 1, "polished_blackstone_button[facing=south]");
        Txt.wall(p, 0, 1, -8, "south", "cherry", "white", true, "", "奖品兑换处");
        // 右后角：点唱机与绿植
        p.set(5, 1, -11, "jukebox"); p.set(5, 2, -11, "note_block"); p.set(4, 1, -11, "decorated_pot"); p.set(4, 2, -11, "azalea_leaves");
    }

    /** 楼外：花池、夹道绿篱与路灯。 */
    static void around(Pen p) {
        for (int x = -6; x <= -4; x++) { p.set(x, 1, 0, "grass_block"); p.set(x, 2, 0, x == -5 ? "flowering_azalea_leaves" : "azalea_leaves"); } for (int x = 4; x <= 6; x++) { p.set(x, 0, 0, "grass_block"); p.set(x, 1, 0, x == 5 ? "flowering_azalea_leaves" : "azalea_leaves"); }
        for (int z = -13; z <= -1; z++) { p.set(-7, 0, z, "dirt"); p.set(-7, 1, z, "grass_block"); p.set(-7, 2, z, "~azalea_leaves*5|flowering_azalea_leaves*2|oak_leaves*3"); }
    }
}
