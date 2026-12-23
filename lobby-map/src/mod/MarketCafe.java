package mod;

import lobby.*;

/** M2 面包咖啡馆「麦香」：街角大店，圆角楼里是旋梯，二层有壁炉茶座与临街露台。局部坐标：x -6..6，z -12..0，地面 y=0。 */
final class MarketCafe {
    static final String W = "yellow_terracotta", T = "smooth_quartz", BASE = "mud_bricks*3|packed_mud", D = "dark_oak", BK = "bricks*4|granite";
    static final Kit.Tile ROOF = Kit.RUST;
    static final int CX = -4, CZ = -2;

    static void build(G g, Pen p) {
        MarketKit.lot(p, -6, -12, 6, 0, 22, "stone_bricks*3|andesite", null);
        for (int x = -5; x <= 5; x++) for (int z = -11; z <= -1; z++) p.set(x, 0, z, (x + z & 1) == 0 ? "white_terracotta" : "terracotta");
        shell(p); turret(p); front(p); ground(p); upstairs(p); terrace(p); street(g, p);
        Meta.add("shop", "麦香面包咖啡馆", p.wx(1, -4) + .5, p.wy(1), p.wz(1, -4) + .5, 180, "现烤面包与咖啡，旋梯通往二层茶座和露台");
    }

    static void shell(Pen p) {
        p.walls(-6, 1, -12, 6, 1, 0, BASE); p.walls(-6, 2, -12, 6, 5, 0, W); p.walls(-6, 6, -12, 6, 9, -5, W); p.ring(-6, 5, -12, 6, 0, T);
        p.fill(-5, 5, -11, 5, 5, -1, "spruce_planks"); for (int z : new int[]{-9, -6, -3}) p.fill(-5, 5, z, 5, 5, z, "stripped_dark_oak_log[axis=x]");
        for (int[] c : new int[][]{{-6, -12}, {6, -12}, {-6, -5}, {6, -5}}) p.fill(c[0], 1, c[1], c[0], 9, c[1], T); p.fill(6, 1, 0, 6, 5, 0, T); Kit.cornice(p, -6, -12, 6, -5, 9, T); for (int x = -7; x <= 7; x++) if (x < -1) p.set(x, 9, -4, "air");
        Kit.gable(p, -6, -12, 6, -5, 10, ROOF, true, 1, W);
        // 后墙与东西两侧的窗
        Pen e = p.at(6, 0, 0).turn(3), w = p.at(-6, 0, 0).turn(1), n = p.at(0, 0, -12).turn(2);
        for (int z : new int[]{2, 3, 4}) p.fill(6, 2, -z, 6, 3, -z, "glass_pane"); p.fill(6, 4, -4, 6, 4, -2, D + "_planks"); Kit.awning(e, 2, 4, 4, 0, 1, "orange", "white"); Kit.sill(e, 2, 2, 0, 3, "spruce", 4);
        for (int y : new int[]{2, 7}) for (Pen q : new Pen[]{e, w}) { if (q == w && y == 2) continue; int z = q == e ? 8 : -9; q.fill(z, y, 0, z + 1, y + 1, 0, "glass_pane"); Kit.sill(q, z, y, 0, 2, "spruce", y); for (int s : new int[]{-1, 2}) q.fill(z + s, y, 1, z + s, y + 1, 1, D + "_trapdoor[facing=south,open=true]"); }
        for (int x : new int[]{-4, 3}) { n.fill(x, 7, 0, x + 1, 8, 0, "glass_pane"); n.fill(x, 2, 0, x + 1, 3, 0, "glass_pane"); }
    }

    /** 圆角楼：八角外墙、半砖旋梯、尖顶。 */
    static void turret(Pen p) {
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { int x = CX + a, z = CZ + b, m = Math.max(Math.abs(a), Math.abs(b)); boolean cut = Math.abs(a) + Math.abs(b) == 4;
            if (cut) { if (a < 0 && b > 0) p.clear(x, 0, z, x, 12, z); else p.fill(x, 1, z, x, b > 0 || a > 0 ? 5 : 9, z, T); if (a < 0 && b > 0) p.set(x, 0, z, "polished_andesite"); continue; }
            if (m == 2) { p.fill(x, 1, z, x, 1, z, BASE); p.fill(x, 2, z, x, 11, z, W); for (int y : new int[]{5, 11}) p.set(x, y, z, T); } else { p.fill(x, 1, z, x, 11, z, "air"); p.set(x, 0, z, "terracotta"); p.set(x, 11, z, "spruce_planks"); } }
        // 旋梯：每步半格，自东侧入口绕行一周多到北侧出口
        int[][] R = {{1, -1}, {0, -1}, {-1, -1}, {-1, 0}, {-1, 1}, {0, 1}, {1, 1}, {1, 0}, {1, -1}, {0, -1}};
        for (int i = 0; i < R.length; i++) { int y = 1 + (i + 1) / 2 - ((i + 1) % 2 == 0 ? 1 : 0), x = CX + R[i][0], z = CZ + R[i][1]; p.set(x, y, z, "spruce_slab[type=" + ((i + 1) % 2 == 0 ? "top" : "bottom") + "]"); }
        p.fill(CX, 1, CZ, CX, 9, CZ, "stripped_dark_oak_log"); p.set(CX, 10, CZ, "lantern"); p.set(CX - 1, 5, CZ - 1, "spruce_planks"); p.set(CX - 1, 6, CZ - 1, "dark_oak_fence"); p.set(CX - 1, 7, CZ - 1, "potted_fern"); p.set(CX, 5, CZ - 1, "spruce_planks");
        p.clear(CX + 2, 1, CZ, CX + 2, 3, CZ); Txt.wall(p, CX + 3, 4, CZ, "east", D, "yellow", true, "", "旋梯上二层", "茶座 · 露台"); p.clear(CX, 6, CZ - 2, CX, 8, CZ - 3); p.set(CX, 5, CZ - 2, "spruce_planks"); p.set(CX, 5, CZ - 3, "spruce_planks");
        // 窄窗、窗台与尖顶
        for (int y : new int[]{2, 7}) { p.fill(-5, y, 0, -4, y + 1, 0, "glass"); p.fill(-6, y, -2, -6, y + 1, -1, "glass"); for (int j = 0; j < 4; j++) { p.set(-3, y - 1 + j, 0, "stripped_dark_oak_log"); p.set(-6, y - 1 + j, -3, "stripped_dark_oak_log"); } p.fill(-5, y + 2, 0, -4, y + 2, 0, "stripped_dark_oak_log[axis=x]"); p.fill(-6, y + 2, -2, -6, y + 2, -1, "stripped_dark_oak_log[axis=z]"); } for (int x = -5; x <= -3; x++) p.set(x, 4, 1, (x & 1) == 0 ? "white_wool_stairs[facing=north]" : "orange_wool_stairs[facing=north]"); for (int z = -3; z <= -1; z++) p.set(-7, 4, z, (z & 1) == 0 ? "white_wool_stairs[facing=east]" : "orange_wool_stairs[facing=east]"); Txt.wall(p, -4, 5, 1, "south", D, "yellow", true, "", "麦香咖啡馆"); Txt.wall(p, -7, 5, -2, "west", D, "yellow", true, "", "麦香咖啡馆"); Kit.sill(p, -5, 7, 0, 2, "spruce", 1); Kit.sill(p.at(-6, 0, CZ).turn(1), 0, 7, 0, 2, "spruce", 2); p.fill(CX + 2, 7, CZ, CX + 2, 8, CZ, "glass_pane");
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { int m = Math.max(Math.abs(a), Math.abs(b)); if (m == 3 && Math.abs(a) + Math.abs(b) <= 4) { String f = Math.abs(a) == 3 ? a > 0 ? "west" : "east" : b > 0 ? "north" : "south"; p.set(CX + a, 11, CZ + b, T + "_stairs[facing=" + f + ",half=top]"); } if (m == 2 && Math.abs(a) + Math.abs(b) == 4) p.set(CX + a, 11, CZ + b, T); }
        Kit.spire(p, CX, CZ, 3.4, 12, 7, ROOF, null); p.set(CX, 20, CZ, "waxed_oxidized_lightning_rod");
    }

    static void front(Pen p) {
        for (int x : new int[]{-1, 3}) p.fill(x, 1, 0, x, 5, 0, T); p.clear(0, 1, 0, 2, 3, 0); p.fill(0, 4, 0, 2, 4, 0, "glass_pane"); MarketKit.openDoors(p, 0, 2, 1, 0, D); p.fill(0, 0, 0, 2, 0, 0, "polished_granite");
        p.fill(4, 2, 0, 5, 3, 0, "glass_pane"); p.fill(4, 4, 0, 5, 4, 0, D + "_planks"); Kit.awning(p, -1, 6, 4, 0, 2, "orange", "white"); p.set(4, 1, 1, "azalea_leaves"); p.set(5, 1, 1, "flowering_azalea_leaves");
        // 屋檐上的大咖啡杯：杯中篝火冒出热气
        for (int x = 0; x <= 2; x++) p.set(x, 5, 1, D + "_slab[type=top]"); for (int x = -1; x <= 3; x++) for (int z = -1; z <= 1; z++) p.set(x, 6, z, "smooth_quartz_slab");
        for (int x = 0; x <= 2; x++) for (int z = -1; z <= 1; z++) { if (x == 1 && z == 0) { p.set(x, 7, z, "waxed_oxidized_copper"); p.set(x, 8, z, "campfire"); p.set(x, 9, z, "brown_carpet"); continue; } String f = z == 1 ? "north" : z == -1 ? "south" : x == 0 ? "east" : "west"; p.set(x, 7, z, "waxed_oxidized_cut_copper_stairs[facing=" + f + ",half=top]"); p.set(x, 8, z, "smooth_quartz"); p.set(x, 9, z, "waxed_oxidized_copper"); }
        p.set(3, 9, 0, "waxed_oxidized_cut_copper_stairs[facing=east,half=top]"); p.set(3, 8, 0, "waxed_oxidized_cut_copper_stairs[facing=east]");
        Txt.wallHang(p, 6, 4, 1, "east", D, "yellow", true, "", "麦香", "面包咖啡");
    }

    static void ground(Pen p) {
        // 砖砌大烤炉：柜台后的视觉中心
        p.fill(-1, 1, -11, 3, 5, -10, BK); p.fill(0, 2, -10, 2, 3, -10, "air"); p.fill(0, 2, -11, 2, 3, -11, "air"); p.fill(0, 2, -12, 2, 3, -12, "blackstone"); for (int x = 0; x <= 2; x++) p.set(x, 2, -11, "campfire"); p.set(0, 3, -10, "brick_stairs[facing=west,half=top]"); p.set(2, 3, -10, "brick_stairs[facing=east,half=top]"); p.fill(0, 1, -10, 2, 1, -10, "polished_granite"); for (int x = -1; x <= 3; x++) p.set(x, 4, -9, D + "_slab[type=top]");
        // 面包架
        for (int x : new int[]{-5, -4, -3, -2, 4, 5}) { p.set(x, 1, -11, "barrel[facing=south]"); for (int y = 2; y <= 4; y++) { String[][] k = {{"bread", "bread", "bread"}, {"cookie", "bread", "cookie"}, {"pumpkin_pie", "cake", "pumpkin_pie"}, {"bread", "baked_potato", "bread"}, {"sweet_berries", "honey_bottle", "apple"}}; String[] it = k[MarketKit.hash(p, x, y, 0, 65) % k.length]; Txt.shelf(p, x, y, -11, "south", "spruce", it); } }
        // 柜台：前脸是一排点心格
        for (int x = -1; x <= 5; x++) { p.set(x, 1, -7, "stripped_birch_wood"); String[][] k = {{"cake", "cookie", "cake"}, {"pumpkin_pie", "bread", "cookie"}}; Txt.shelf(p, x, 1, -6, "south", "birch", k[(x & 1)]); } p.set(-1, 2, -7, "cake"); p.set(0, 2, -7, "potted_dandelion"); p.set(2, 2, -7, "candle_cake[lit=true]"); p.set(4, 2, -7, "brewing_stand[has_bottle_0=true,has_bottle_1=true]"); p.nbt(4, 2, -7, "{id:\"minecraft:brewing_stand\",Items:[{Slot:0b,id:\"minecraft:potion\",count:1},{Slot:1b,id:\"minecraft:potion\",count:1}]}"); p.set(5, 2, -7, "decorated_pot"); p.set(5, 1, -9, "smoker[facing=west,lit=true]"); p.set(5, 1, -8, "water_cauldron[level=3]"); p.set(5, 2, -9, "flower_pot");
        for (int x : new int[]{-1, 2, 5}) MarketKit.pendant(p, x, 4, -7, 1, "iron_chain", "lantern"); for (int[] c : new int[][]{{1, -3}, {4, -3}, {-4, -7}}) MarketKit.lantern(p, c[0], 4, c[1]);
        // 靠墙卡座
        for (int z = -9; z <= -6; z++) p.set(-5, 1, z, "brown_wool_stairs[facing=west]"); p.set(-5, 1, -10, D + "_planks"); p.set(-5, 2, -10, "potted_fern"); p.set(-5, 1, -5, D + "_planks"); p.set(-5, 2, -5, "potted_oxeye_daisy"); for (int z : new int[]{-9, -6}) { Kit.table(p, -4, 1, z, "spruce"); Kit.chair(p, -3, 1, z, "west", "spruce"); }
        // 临窗双人座
        Kit.table(p, 5, 1, -3, "spruce"); Kit.chair(p, 5, 1, -4, "south", "spruce"); Kit.chair(p, 5, 1, -2, "north", "spruce"); p.set(3, 1, -1, "composter[level=8]"); p.set(3, 2, -1, "azalea_leaves");
        for (int[] c : new int[][]{{-2, 3}, {3, 3}}) Txt.wall(p, c[0] == -2 ? -1 : 3, 4, -8, "south", D, "white", true, "", c[0] == -2 ? "今日出炉" : "手冲咖啡");
    }

    static void upstairs(Pen p) {
        // 壁炉茶座
        p.fill(0, 6, -11, 2, 9, -11, BK); p.fill(1, 10, -11, 1, 16, -11, BK); p.set(1, 17, -11, "campfire"); p.clear(1, 6, -11, 1, 7, -11); p.set(1, 6, -11, "campfire"); p.set(1, 6, -12, "blackstone"); p.set(1, 7, -12, "blackstone"); for (int x = 0; x <= 2; x++) p.set(x, 8, -10, D + "_slab[type=top]"); p.set(0, 9, -10, "potted_red_tulip"); p.set(2, 9, -10, "candle[candles=3,lit=true]");
        Kit.rug(p, -1, -9, 3, -7, 6, "brown", "white"); for (int x = 0; x <= 2; x++) p.set(x, 6, -7, "orange_wool_stairs[facing=south]"); p.set(-1, 6, -8, "brown_wool_stairs[facing=west]"); p.set(3, 6, -8, "brown_wool_stairs[facing=east]"); p.set(1, 6, -9, D + "_trapdoor[half=bottom]");
        for (int s : new int[]{-1, 1}) { int x = s < 0 ? -5 : 5; Kit.table(p, x, 6, -9, "spruce"); Kit.chair(p, x, 6, -10, "south", "spruce"); Kit.chair(p, x, 6, -8, "north", "spruce"); } p.set(-3, 6, -11, "bookshelf"); p.set(-4, 6, -11, "bookshelf"); p.set(-3, 7, -11, "potted_fern"); p.set(-4, 7, -11, "bookshelf"); p.set(5, 6, -6, "composter[level=8]"); p.set(5, 7, -6, "flowering_azalea_leaves"); p.set(4, 6, -11, "barrel[facing=south]"); p.set(4, 7, -11, "cake");
        for (int x : new int[]{-3, 1, 4}) p.fill(x, 9, -11, x, 9, -6, "stripped_dark_oak_log[axis=z]"); for (int[] c : new int[][]{{-3, -8}, {4, -8}, {1, -7}}) MarketKit.lantern(p, c[0], 8, c[1]);
        // 通往露台的门窗
        p.clear(2, 6, -5, 4, 8, -5); MarketKit.openDoors(p, 2, 4, 6, -5, D); p.fill(2, 8, -5, 4, 8, -5, "glass_pane"); p.fill(-1, 7, -5, 0, 8, -5, "glass_pane"); p.fill(2, 9, -5, 4, 9, -5, T);
    }

    static void terrace(Pen p) {
        for (int x = -1; x <= 5; x++) for (int z = -4; z <= -1; z++) p.set(x, 5, z, (x + z & 1) == 0 ? "polished_granite" : "smooth_sandstone");
        for (int x = -1; x <= 6; x++) if (x < 0 || x > 3) { p.set(x, 6, 0, x == -1 || x == 6 || x == 4 ? T : "sandstone_wall"); if (x == 6) p.set(x, 7, 0, "lantern"); } for (int z = -4; z <= -1; z++) p.set(6, 6, z, z == -4 ? T : "sandstone_wall"); p.set(4, 7, 0, "potted_orange_tulip"); p.set(-1, 7, 0, "potted_red_tulip"); p.set(6, 7, -4, "potted_dandelion");
        parasol(p, 4, 6, -2, "orange", "white"); p.set(-1, 6, -4, "composter[level=8]"); p.set(-1, 7, -4, "flowering_azalea_leaves"); p.set(-1, 8, -4, "azalea_leaves");
    }
    /** 伞下两张双人小桌，占 3x3。 */
    static void parasol(Pen p, int x, int y, int z, String a, String b) { Kit.parasol(p, x, y, z, 3, 2, a, b); for (int s : new int[]{-1, 1}) { Kit.table(p, x + s, y, z, "birch"); Kit.chair(p, x + s, y, z - 1, "south", "oak"); Kit.chair(p, x + s, y, z + 1, "north", "oak"); } }

    /** 门外露天座：整平一方铺地，三把伞，花箱围边。 */
    static void street(G g, Pen p) {
        for (int x = -6; x <= 4; x++) for (int z = 1; z <= 6; z++) { int a = p.wx(x, z), c = p.wz(x, z); if (g.occ(a, c) == 0) continue; boolean e = x == -6 || z == 6; g.h[G.col(a, c)] = 78; p.clear(x, 1, z, x, 3, z); p.set(x, 0, z, e ? "cut_sandstone" : "~bricks*2|polished_granite*2|granite"); }
        parasol(p, -4, 1, 4, "white", "orange"); Txt.stand(p, 3, 1, 2, "south", D, "white", true, "今日推荐", "海盐可颂", "榛果拿铁", "坐下歇歇吧");
    }
}
