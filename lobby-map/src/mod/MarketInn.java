package mod;

import lobby.*;

/** M8 旅人客栈：石砌底层、外挑的木构二层与深色大坡顶；厅堂后半两层通高，石壁炉居中，楼梯通向回廊与两间小客房。局部坐标：x -6..5，z -11..0（二层外挑到 z=1），地面 y=0。 */
final class MarketInn {
    static final String BR = "stone_bricks*5|cracked_stone_bricks", ST = "~stone_bricks*3|cobblestone*2|andesite*2|mossy_stone_bricks*.7", PL = "white_terracotta", LG = "stripped_dark_oak_log", IL = "stripped_spruce_log", D = "dark_oak", SP = "spruce";
    static final Kit.Tile ROOF = Kit.THATCH;

    static void build(G g, Pen p) {
        MarketKit.lot(p, -6, -11, 5, 0, 22, ST, "~oak_planks*3|stripped_oak_log[axis=x]");
        shell(p); roof(p); front(p); hearth(p); hall(p); stairs(p); rooms(p);
        Meta.add("shop", "旅人客栈", p.wx(-1, -3) + 0.0, p.wy(1), p.wz(0, -3) + .5, 0, "木梁大堂与石壁炉，楼上有两间小客房");
    }

    static void post(Pen p, int x, int z) { p.fill(x, 6, z, x, 9, z, LG); }
    static void shell(Pen p) {
        p.walls(-6, 1, -11, 5, 5, 0, ST); p.walls(-6, 6, -11, 5, 9, 1, PL); p.fill(-5, 6, 0, 4, 9, 0, "air");
        // 二层木构：四角与开间立柱、上下横梁
        for (int x : new int[]{-6, -3, 2, 5}) { post(p, x, 1); post(p, x, -11); } for (int x : new int[]{-6, 5}) for (int z : new int[]{-3, -7}) post(p, x, z);
        for (int y : new int[]{5, 9}) { p.fill(-6, y, 1, 5, y, 1, LG + "[axis=x]"); p.fill(-6, y, -11, 5, y, -11, LG + "[axis=x]"); for (int x : new int[]{-6, 5}) p.fill(x, y, -10, x, y, 0, LG + "[axis=z]"); }
        for (int x = -6; x <= 5; x++) p.mark(x, 1, G.BUILD); for (int x : new int[]{-6, -3, 2, 5}) { p.set(x, 4, 1, D + "_stairs[facing=north,half=top]"); p.set(x, 5, 2, LG + "[axis=z]"); }
        // 楼板：厅堂前半与回廊
        p.fill(-5, 5, -6, 4, 5, 0, "oak_planks"); p.fill(3, 5, -6, 4, 5, -5, "air"); for (int z : new int[]{-6, -3}) p.fill(-5, 4, z, 2, 4, z, IL + "[axis=x]"); p.fill(3, 4, -3, 4, 4, -3, IL + "[axis=x]"); p.fill(-5, 5, -6, 2, 5, -6, IL + "[axis=x]"); for (int x : new int[]{-3, 2}) p.fill(x, 1, -6, x, 3, -6, IL);
        // 临坡两侧墙脚的花篱
        p.clear(6, 2, -12, 6, 2, -1); p.clear(-6, 2, -12, 6, 2, -12); for (int z = -11; z <= -1; z++) p.set(6, 1, z, MarketKit.BLOOM); for (int x = -6; x <= 6; x++) p.set(x, 1, -12, MarketKit.BLOOM);
        // 侧窗与后窗
        Pen e = p.at(5, 0, 0).turn(3), w = p.at(-6, 0, 0).turn(1), n = p.at(0, 0, -11).turn(2);
        for (int y : new int[]{2, 7}) { w.fill(-9, y, 0, -8, y + 1, 0, "glass_pane"); Kit.sill(w, -9, y, 0, 2, SP, y); for (int x : new int[]{-3, 3}) { n.fill(x, y, 0, x + 1, y + 1, 0, "glass_pane"); Kit.sill(n, x, y, 0, 2, SP, y + 1); } }
        e.fill(8, 7, 0, 9, 8, 0, "glass_pane"); Kit.sill(e, 8, 7, 0, 2, SP, 3); e.fill(2, 2, 0, 3, 3, 0, "glass_pane"); Kit.sill(e, 2, 2, 0, 2, SP, 5); for (Pen q : new Pen[]{e, w}) { int z = q == e ? 1 : -1; q.fill(z, 7, 0, z, 8, 0, "glass_pane"); Kit.sill(q, z, 7, 0, 1, SP, 6); }
    }

    static void roof(Pen p) {
        Kit.gable(p, -6, -11, 5, 1, 10, ROOF, true, 1, PL); for (int x : new int[]{-6, 5}) { p.fill(x, 10, -5, x, 15, -5, LG); p.fill(x, 12, -8, x, 12, -2, LG + "[axis=z]"); }
        // 临街山墙与主屋面相交
        Kit.gable(p, -3, -4, 2, 1, 10, ROOF, false, 1, null); for (int i = 0; i < 3; i++) p.fill(-2 + i, 10 + i, 1, 1 - i, 10 + i, 1, i == 2 ? LG + "[axis=x]" : PL); p.fill(-2, 9, 1, 1, 9, 1, LG + "[axis=x]"); p.set(-2, 10, 1, D + "_stairs[facing=east,half=top]"); p.set(1, 10, 1, D + "_stairs[facing=west,half=top]"); p.fill(-1, 10, 1, 0, 11, 1, "glass_pane"); p.fill(-1, 10, 0, 0, 11, 0, "ochre_froglight");
        // 屋架
        for (int x : new int[]{-3, 2}) p.fill(x, 9, -10, x, 9, -4, IL + "[axis=z]"); p.fill(-5, 9, -3, 4, 9, 0, "spruce_planks");
    }

    static void front(Pen p) {
        // 门洞与两侧窗
        for (int x : new int[]{-2, 1}) p.fill(x, 1, 0, x, 4, 0, LG); p.fill(-2, 4, 0, 1, 4, 0, LG + "[axis=x]"); p.clear(-1, 1, 0, 0, 3, 0); p.fill(-1, 3, 0, 0, 3, 0, "glass_pane"); MarketKit.openDoors(p, -1, 0, 1, 0, D); p.fill(-1, 0, 0, 0, 0, 0, "polished_andesite");
        p.fill(-5, 2, 0, -4, 3, 0, "glass_pane"); p.fill(3, 2, 0, 4, 3, 0, "glass_pane"); for (int x : new int[]{-5, 3}) { for (int s : new int[]{-1, 2}) if (x + s > -6 && x + s < 5) p.fill(x + s, 2, 1, x + s, 3, 1, SP + "_trapdoor[facing=south,open=true]"); Kit.sill(p, x, 2, 0, 2, SP, 7); }
        // 二层窗与花箱
        for (int x : new int[]{-5, 3}) { p.fill(x, 7, 1, x + 1, 8, 1, "glass_pane"); Kit.sill(p, x, 7, 1, 2, SP, 8); } p.fill(-1, 7, 1, 0, 8, 1, "glass_pane"); p.fill(-1, 6, 0, 0, 8, 0, "spruce_planks"); p.fill(-1, 7, 0, 0, 8, 0, "ochre_froglight"); Kit.sill(p, -1, 7, 1, 2, SP, 9);
        // 挑檐下的灯与悬挂店招
        for (int x : new int[]{-3, 2}) { p.set(x, 5, 3, LG + "[axis=z]"); MarketKit.lantern(p, x, 4, 3); } Txt.wall(p, -1, 5, 2, "south", D, "yellow", true, "", "旅人客栈"); Txt.wall(p, 0, 5, 2, "south", D, "yellow", true, "", "落脚歇歇"); p.set(5, 5, 3, LG + "[axis=z]"); Txt.hang(p, 5, 4, 3, "east", D, "yellow", true, "", "旅人客栈");
        // 门边行李与长凳
        p.set(-3, 1, 1, "barrel[facing=up]"); p.set(-3, 2, 1, "potted_fern"); p.set(-4, 1, 1, "azalea_leaves"); p.set(-5, 1, 1, "flowering_azalea_leaves"); Kit.bench(p, 3, 1, 1, 2, "south", SP); p.set(2, 1, 1, "decorated_pot"); p.set(5, 1, 1, "barrel[facing=south]"); p.set(5, 2, 1, "potted_red_tulip");
    }

    /** 两层高的石壁炉。 */
    static void hearth(Pen p) {
        p.fill(-3, 1, -10, 2, 4, -10, BR); p.fill(-2, 5, -10, 1, 9, -10, BR); p.fill(-1, 10, -10, 0, 17, -10, BR); for (int x = -1; x <= 0; x++) p.set(x, 18, -10, "campfire"); p.fill(-1, 1, -10, 0, 2, -10, "air"); p.fill(-1, 1, -10, 0, 1, -10, "campfire"); p.set(-1, 3, -10, "stone_brick_stairs[facing=west,half=top]"); p.set(0, 3, -10, "stone_brick_stairs[facing=east,half=top]"); p.fill(-2, 0, -9, 1, 0, -9, "polished_andesite");
        for (int x = -3; x <= 2; x++) p.set(x, 4, -9, D + "_slab[type=top]"); for (int s : new int[]{0, 1}) { p.set(s == 0 ? -3 : 2, 5, -9, "candle[candles=3,lit=true]"); p.set(s == 0 ? -3 : 2, 5, -10, s == 0 ? "potted_fern" : "decorated_pot"); p.set(s == 0 ? -2 : 1, 3, -9, D + "_stairs[facing=north,half=top]"); } Txt.shelf(p, -1, 6, -9, "south", D, "compass", "filled_map", "spyglass"); Txt.shelf(p, 0, 6, -9, "south", D, "saddle", "lead", "recovery_compass"); for (int x : new int[]{-2, 1}) Txt.banner(p, x, 8, -9, "south", "red", "border:yellow", "globe:yellow");
        // 炉前坐处
        Kit.rug(p, -2, -9, 1, -7, 1, "red", "brown"); for (int x = -2; x <= 1; x++) p.set(x, 1, -9, "air"); p.set(-4, 1, -8, "red_wool_stairs[facing=west]"); p.set(-4, 1, -9, D + "_planks"); p.set(-4, 2, -9, "lantern"); p.set(-5, 1, -10, "bookshelf"); p.set(-5, 2, -10, "bookshelf"); p.set(-4, 1, -10, "barrel[facing=south]"); p.set(-4, 2, -10, "potted_azure_bluet"); p.set(-5, 1, -7, "composter[level=8]"); p.set(-5, 2, -7, "flowering_azalea_leaves"); p.set(2, 1, -7, "red_wool_stairs[facing=east]");
        MarketKit.pendant(p, -1, 13, -7, 4, "iron_chain", "lantern"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int x = -1 + d[0], z = -7 + d[1]; p.set(x, 9, z, D + "_fence"); MarketKit.lantern(p, x, 8, z); p.set(x, 10, z, "candle[candles=3,lit=true]"); } p.set(-1, 9, -7, D + "_fence"); p.set(-1, 8, -7, "air");
    }

    static void hall(Pen p) {
        // 吧台
        for (int z = -5; z <= -2; z++) { p.set(-3, 1, z, "stripped_spruce_wood"); p.flap(-2, 1, z, SP, "east"); p.set(-5, 1, z, "barrel[facing=east]"); p.set(-5, 2, z, z % 2 == 0 ? "barrel[facing=east]" : "bookshelf"); Txt.shelf(p, -5, 3, z, "east", SP, new String[][]{{"honey_bottle", "glass_bottle", "honey_bottle"}, {"bread", "cooked_beef", "apple"}, {"trial_key", "ominous_trial_key", "trial_key"}, {"potion", "honey_bottle", "potion"}}[z + 5]); }
        p.set(-3, 2, -5, "brewing_stand[has_bottle_0=true,has_bottle_2=true]"); p.nbt(-3, 2, -5, "{id:\"minecraft:brewing_stand\",Items:[{Slot:0b,id:\"minecraft:potion\",count:1},{Slot:2b,id:\"minecraft:potion\",count:1}]}"); p.set(-3, 2, -4, "potted_dandelion"); p.set(-3, 2, -2, "candle[candles=4,lit=true]"); p.set(-5, 1, -1, "water_cauldron[level=3]"); for (int z : new int[]{-5, -2}) MarketKit.lantern(p, -3, 4, z);
        // 长桌与长凳
        for (int z = -4; z <= -2; z++) { for (int x = 2; x <= 3; x++) p.set(x, 1, z, z == -3 ? SP + "_slab[type=top]" : SP + "_stairs[facing=" + (z == -4 ? "north" : "south") + ",half=top]"); p.set(1, 1, z, SP + "_stairs[facing=west]"); p.set(4, 1, z, SP + "_stairs[facing=east]"); } p.set(2, 2, -3, "candle[candles=4,lit=true]"); p.set(3, 2, -4, "cake"); p.set(3, 2, -2, "potted_red_tulip"); MarketKit.lantern(p, 3, 4, -2); MarketKit.lantern(p, -1, 4, -4); p.set(4, 1, -1, "decorated_pot"); Txt.wall(p, -1, 4, -5, "south", SP, "white", true, "", "楼上客房");
    }

    static void stairs(Pen p) {
        for (int i = 0; i < 5; i++) for (int x = 3; x <= 4; x++) { int z = -8 + i; p.set(x, 1 + i, z, "oak_stairs[facing=south]"); for (int y = 1; y <= i && i < 4; y++) p.set(x, y, z, x == 3 ? "barrel[facing=west]" : "spruce_planks"); }
        for (int x = -5; x <= 2; x++) p.set(x, 6, -6, D + "_fence"); p.set(2, 7, -6, "lantern"); p.set(-5, 7, -6, "lantern");
    }

    static void rooms(Pen p) {
        p.fill(-5, 6, -3, 4, 8, -3, PL); for (int x : new int[]{-5, -2, 1, 4}) p.fill(x, 6, -3, x, 8, -3, LG); p.fill(-1, 6, -2, 0, 8, -1, "spruce_planks");
        for (int s : new int[]{0, 1}) { int d = s == 0 ? -3 : 2, bed = s == 0 ? -5 : 4, in = s == 0 ? 1 : -1; String c = s == 0 ? "red" : "blue"; for (int j = 0; j < 2; j++) p.set(d, 6 + j, -3, SP + "_door[facing=south,half=" + (j == 0 ? "lower" : "upper") + ",hinge=" + (s == 0 ? "right" : "left") + ",open=true]"); p.set(d, 8, -3, LG + "[axis=x]");
            p.set(bed, 6, -1, c + "_bed[facing=north,part=foot]"); p.set(bed, 6, -2, c + "_bed[facing=north,part=head]"); p.set(bed + in, 6, -2, "barrel[facing=up]"); p.set(bed + in, 7, -2, "candle[candles=2,lit=true]"); p.set(bed, 6, 0, s == 0 ? "barrel[facing=up]" : "bookshelf"); p.set(bed, 7, 0, s == 0 ? "potted_pink_tulip" : "potted_cornflower"); p.fill(bed + in, 6, -1, bed + 2 * in, 6, 0, c + "_carpet"); p.set(bed + 3 * in, 6, 0, s == 0 ? SP + "_stairs[facing=" + "east" + "]" : "cartography_table"); p.set(bed + 3 * in, 6, -1, "bookshelf"); p.set(bed + 3 * in, 7, -1, s == 0 ? "potted_fern" : "lantern"); MarketKit.lantern(p, bed + 2 * in, 8, -1);
            Txt.wall(p, s == 0 ? -4 : 3, 7, -4, "north", SP, "yellow", true, "", s == 0 ? "一号房" : "二号房"); }
        p.set(-5, 6, -4, "composter[level=8]"); p.set(-5, 7, -4, "azalea_leaves"); p.set(-1, 6, -4, "barrel[facing=north]"); p.set(-1, 7, -4, "potted_allium"); p.set(0, 6, -4, "bookshelf"); p.set(0, 7, -4, "candle[candles=3,lit=true]"); for (int x : new int[]{-4, 3}) p.set(x, 9, -4, LG + "[axis=x]");
    }
}
