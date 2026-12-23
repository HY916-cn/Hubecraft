package mod;

import lobby.*;

/** 海鲜餐厅：白船板与海军蓝，开放厨房、转角水族箱，西侧木平台露天座。 */
final class HarborDiner {
    static final String BOARD = "pale_oak_planks", POST = "stripped_pale_oak_log", NAVY = "blue_concrete", CU = "waxed_oxidized_cut_copper";
    static void build(G g) {
        Pen p = Pen.site(g, 62, 67, 111, "south"); p.clear(-5, 1, -9, 5, 16, 0); p.fill(-5, -3, -9, 5, 0, 0, "stone_bricks*3|andesite"); p.markRect(-6, -10, 6, 0, G.BUILD);
        shell(p); front(p); kitchen(p); tank(p); dining(p); deck(p);
        Meta.add("shop", "海鲜餐厅", p.wx(-1, -3) + .5, p.wy(1), p.wz(-1, -3) + .5, 180, "开放厨房与转角水族箱，西侧有临海木平台");
    }

    static void shell(Pen p) {
        p.walls(-5, 1, -9, 5, 5, 0, BOARD); p.walls(-5, 1, -9, 5, 1, 0, "polished_andesite"); p.walls(-5, 5, -9, 5, 5, 0, NAVY); Kit.quoins(p, -5, -9, 5, 0, 1, 5, POST); for (int z = -6; z <= -3; z += 3) p.fill(-5, 1, z, -5, 4, z, POST);
        p.fill(-4, 0, -8, 4, 0, -1, "spruce_planks"); for (int x = -4; x <= 2; x++) for (int z = -8; z <= -7; z++) p.set(x, 0, z, (x + z & 1) == 0 ? "polished_diorite" : "polished_andesite");
        p.fill(-4, 6, -8, 4, 6, -1, "birch_planks"); for (int x : new int[]{-3, 0, 3}) p.fill(x, 6, -8, x, 6, -1, "stripped_spruce_log[axis=z]"); Kit.cornice(p, -5, -9, 5, 0, 5, "smooth_quartz"); Kit.lowHip(p, -5, -9, 5, 0, 6, Kit.TEAL, 1); p.fill(-4, 6, -8, 4, 6, -1, "birch_planks"); for (int x : new int[]{-3, 0, 3}) p.fill(x, 6, -8, x, 6, -1, "stripped_spruce_log[axis=z]");
        // 厨房烟囱与后窗
        Kit.chimney(p, -1, 8, -7, 3, "bricks"); p.fill(-4, 3, -9, -3, 3, -9, "glass_pane"); p.fill(1, 3, -9, 2, 3, -9, "glass_pane");
        // 屋顶大鱼
        p.fill(-3, 7, 0, -3, 8, 0, "spruce_fence"); p.fill(1, 7, 0, 1, 8, 0, "spruce_fence");
        HarborKit.pixels(p, -6, 8, 0, c -> switch (c) { case 'c' -> "light_blue_concrete"; case 'b' -> "cyan_concrete"; case 'w' -> "white_concrete"; case 'k' -> "black_concrete"; default -> "orange_concrete"; }, "....ccc......", "..cccbccc..cc", ".ckccbcccccc.", ".wwccbccwccc.", "..wwwwwww..cc", "....ooo......");
    }

    static void front(Pen p) {
        // 左窗、对开门、右窗与水族箱橱窗
        p.fill(-4, 2, 0, -2, 3, 0, "glass_pane"); p.fill(1, 2, 0, 1, 3, 0, "glass_pane"); p.fill(2, 1, 0, 2, 4, 0, POST); p.fill(3, 2, 0, 4, 4, 0, "glass"); p.fill(3, 1, 0, 4, 1, 0, "dark_prismarine");
        p.clear(-1, 1, 0, 0, 3, 0); Kit.door(p, -1, 1, 0, 2, "spruce", true); p.fill(-1, 3, 0, 0, 3, 0, "spruce_slab[type=top]");
        for (int x = -5; x <= 5; x++) { String c = (x & 1) == 0 ? "blue" : "white"; p.set(x, 5, 1, c + "_wool_slab[type=top]"); p.set(x, 5, 2, c + "_wool_slab[type=bottom]"); } p.fill(-5, 6, 1, 5, 6, 1, Kit.TEAL.slab("bottom")); HarborKit.title(p, 0, 5.5, 2, 2.4, "white", "渔火海鲜餐厅");
        for (int x : new int[]{-2, 1}) Kit.sconce(p, x, 4, 0, "lantern"); p.set(-4, 1, 1, "decorated_pot"); p.set(-4, 2, 1, "azalea_leaves"); p.set(-3, 1, 1, "flowering_azalea_leaves");
        Txt.wall(p, 2, 3, 1, "south", "spruce", "white", true, "今日鲜货", "炭烤海鲈", "奶油蛤蜊汤", "香煎鳕鱼");
    }

    static void kitchen(Pen p) {
        // 灶台与铜烟罩
        String[] row = {"water_cauldron[level=3]", "smooth_quartz", "campfire[lit=true]", "smoker[facing=south,lit=true]", "campfire[lit=true]", "smooth_quartz", "barrel[facing=up]"}; for (int i = 0; i < 7; i++) p.set(-4 + i, 1, -8, row[i]); p.set(-3, 2, -8, "tripwire_hook[facing=south]"); p.set(-3, 2, -8, "potted_fern"); p.set(1, 2, -8, "decorated_pot"); p.set(-4, 2, -8, "air");
        for (int x : new int[]{-2, 0}) p.set(x, 2, -8, "iron_trapdoor[half=bottom]"); p.set(-1, 2, -8, "waxed_copper_block"); p.fill(-2, 4, -8, 0, 4, -8, "waxed_cut_copper"); p.set(-3, 4, -8, "waxed_cut_copper_stairs[facing=east,half=top]"); p.set(1, 4, -8, "waxed_cut_copper_stairs[facing=west,half=top]"); for (int x = -2; x <= 0; x++) p.set(x, 4, -7, "waxed_cut_copper_stairs[facing=north,half=top]"); p.set(-1, 5, -8, "bricks"); p.set(-1, 6, -8, "bricks");
        Txt.shelf(p, -4, 4, -8, "south", "spruce", "cod", "salmon", "tropical_fish"); Txt.shelf(p, 2, 4, -8, "south", "spruce", "bread", "baked_potato", "honey_bottle"); p.set(2, 2, -8, "candle[candles=3,lit=true]");
        // 吧台与高凳
        for (int x = -4; x <= 1; x++) { p.set(x, 1, -6, CU); } p.set(2, 1, -6, "spruce_fence_gate[facing=south]"); p.set(-4, 2, -6, "flower_pot"); p.set(-3, 2, -6, "heavy_weighted_pressure_plate"); p.set(-1, 2, -6, "heavy_weighted_pressure_plate"); p.set(1, 2, -6, "lantern"); for (int x = -3; x <= 1; x += 2) p.set(x, 1, -5, "spruce_stairs[facing=south]");
        for (int x : new int[]{-3, -1, 1}) p.lantern(x, 5, -6, 1);
    }

    /** 转角水族箱：两面玻璃，沙底珊瑚与海泡菜，顶部海晶灯。 */
    static void tank(Pen p) {
        p.fill(3, 1, -6, 4, 5, -1, "dark_prismarine"); p.fill(5, 1, -6, 5, 5, -1, "dark_prismarine"); p.fill(5, 2, -5, 5, 4, -1, "light_blue_concrete"); p.fill(3, 2, -5, 3, 4, -1, "glass"); p.fill(4, 2, -5, 4, 4, -1, "water"); p.fill(4, 1, -5, 4, 1, -1, "smooth_sandstone"); p.fill(4, 5, -5, 4, 5, -1, "sea_lantern"); p.fill(3, 2, 0, 4, 4, 0, "glass"); p.set(3, 2, 0, "dark_prismarine"); p.set(3, 3, 0, "dark_prismarine"); p.set(3, 4, 0, "dark_prismarine");
        p.set(4, 2, -1, "tube_coral_block"); p.set(4, 3, -1, "sea_pickle[pickles=3,waterlogged=true]"); p.set(4, 2, -2, "brain_coral[waterlogged=true]"); p.set(4, 2, -3, "horn_coral_block"); p.set(4, 3, -3, "horn_coral_fan[waterlogged=true]"); p.set(4, 2, -4, "kelp_plant"); p.set(4, 3, -4, "kelp"); p.set(4, 2, -5, "fire_coral_block"); p.set(4, 3, -5, "bubble_coral[waterlogged=true]");
        String[] fish = {"tropical_fish", "pufferfish", "cod"}; int[][] at = {{4, -2}, {3, -4}, {4, -4}}; for (int i = 0; i < 3; i++) Txt.frame(p, 4, at[i][0], at[i][1], "west", "{id:\"minecraft:" + fish[i] + "\",count:1}", true);
    }

    static void dining(Pen p) {
        // 左窗四人卡座、右窗双人桌
        for (int z : new int[]{-2, -1}) { p.set(-4, 1, z, "blue_wool_stairs[facing=west]"); p.set(-3, 1, z, "spruce_slab[type=top]"); p.set(-2, 1, z, "blue_wool_stairs[facing=east]"); } p.set(-3, 2, -1, "candle[candles=2,lit=true]"); p.set(-3, 2, -2, "heavy_weighted_pressure_plate");
        p.set(2, 1, -1, "spruce_fence"); p.set(2, 2, -1, "spruce_pressure_plate"); Kit.chair(p, 1, 1, -1, "east", "spruce"); Kit.chair(p, 2, 1, -2, "south", "spruce");
        p.lantern(-3, 5, -2, 1); p.lantern(1, 5, -3, 1); p.lantern(-3, 5, -4, 0); p.fill(-1, 1, -3, 0, 1, -1, "blue_carpet");
        // 通往木平台的侧门
        p.clear(-5, 1, -5, -5, 3, -4); for (int z = -5; z <= -4; z++) p.set(-5, 0, z, "stripped_spruce_wood"); p.set(-5, 4, -4, POST); p.set(-5, 4, -5, POST); p.fill(-5, 2, -2, -5, 3, -1, "glass_pane"); p.fill(-5, 2, -8, -5, 3, -7, "glass_pane");
    }

    /** 木平台：缆绳栏、三组遮阳座与灯柱。 */
    static void deck(Pen p) {
        G g = p.g; for (int x = -13; x <= -6; x++) for (int z = -8; z <= 1; z++) { int wx = p.wx(x, z), wz = p.wz(x, z); if ((g.occ(wx, wz) & (G.ROAD | G.RAIL)) != 0) continue; boolean e = x == -13 || z == -8 || z == 1 || x == -6; p.fill(x, -2, z, x, -1, z, "stripped_spruce_wood"); p.set(x, 0, z, e ? "stripped_spruce_log[axis=" + (z == -8 || z == 1 ? "x" : "z") + "]" : "spruce_planks"); p.clear(x, 1, z, x, 6, z); g.h[G.col(wx, wz)] = 67; p.mark(x, z, G.BUILD); }
        for (int x = -13; x <= -7; x++) p.set(x, 1, -8, "spruce_fence"); for (int z = -8; z <= 1; z++) p.set(-13, 1, z, "spruce_fence"); for (int x = -13; x <= -11; x++) p.set(x, 1, 1, "spruce_fence"); for (int[] c : new int[][]{{-13, -8}, {-13, 1}, {-7, -8}}) { p.fill(c[0], 1, c[1], c[0], 3, c[1], "stripped_spruce_log"); p.set(c[0], 4, c[1], "lantern"); }
        for (int[] c : new int[][]{{-11, -6}, {-11, -2}, {-8, -6}}) { Kit.parasol(p, c[0], 1, c[1], 3, 1, "blue", "white"); Kit.chair(p, c[0] - 1, 1, c[1], "east", "spruce"); Kit.chair(p, c[0] + 1, 1, c[1], "west", "spruce"); }
        p.set(-6, 1, -8, "barrel[facing=up]"); p.set(-6, 2, -8, "potted_oxeye_daisy"); p.set(-6, 1, 0, "composter[level=8]"); p.set(-6, 2, 0, "flowering_azalea_leaves"); p.set(-6, 1, -1, "composter[level=8]"); p.set(-6, 2, -1, "azalea_leaves");
    }
}
