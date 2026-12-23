package mod;

import lobby.*;

/** M4 书店「拾页」：红砖墙、青绿木门脸、双凸窗；室内是两层通高书墙、悬吊地球仪与阁楼阅读角。局部坐标：x -5..5，z -11..0，地面 y=0。 */
final class MarketBooks {
    static final String W = "bricks*8|granite", V = "warped", VP = "stripped_warped_hyphae", D = "dark_oak", T = "smooth_sandstone", BASE = "stone_bricks*3|andesite", LOG = "stripped_dark_oak_log", WD = "stripped_dark_oak_wood";
    static final Kit.Tile ROOF = Kit.SLATE;

    static void build(G g, Pen p) {
        MarketKit.lot(p, -5, -11, 5, 0, 20, BASE, "spruce_planks*3|stripped_spruce_log[axis=x]");
        shell(p); front(p); shelves(p); globe(p); loft(p); hall(p);
        Meta.add("shop", "拾页书店", p.wx(0, -5) + .5, p.wy(1), p.wz(0, -5) + .5, 90 + 180, "两层通高的书墙，头顶悬着一只大地球仪");
        Meta.add("treasure", "会翻页的旧书", p.wx(1, -10) + .5, p.wy(9), p.wz(1, -10) + .5, 0, "沿滑轨书梯爬上书墙顶，有人走近它就会翻开");
    }

    static void shell(Pen p) {
        p.walls(-5, 1, -11, 5, 1, 0, BASE); p.walls(-5, 2, -11, 5, 8, 0, W); p.ring(-5, 5, -11, 5, 0, T); for (int[] c : new int[][]{{-5, -11}, {5, -11}, {-5, 0}, {5, 0}}) p.fill(c[0], 1, c[1], c[0], 8, c[1], T); Kit.cornice(p, -5, -11, 5, 0, 8, T);
        Kit.gable(p, -5, -11, 5, 0, 9, ROOF, false, 1, W); p.set(0, 15, 1, "lightning_rod"); p.set(0, 15, -12, "lightning_rod");
        // 两侧高窗与后墙圆窗
        for (int s : new int[]{-1, 1}) { Pen q = p.at(s * 5, 0, 0).turn(s < 0 ? 1 : 3); for (int z : new int[]{3, 6, 9}) { int x = s < 0 ? -z : z; if (s > 0 && z > 3) continue; q.fill(x, 7, 0, x, 8, 0, "glass_pane"); q.set(x, 9, 0, W); q.set(x, 6, 1, "spruce_trapdoor[facing=south,half=top]"); q.set(x, 7, 1, MarketKit.pick(q, x, 7, 1, MarketKit.POT)); } }
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a == 0 || b == 0) p.set(a, 11 + b, -11, (a + b & 1) == 0 ? "orange_stained_glass" : "yellow_stained_glass");
    }

    static void front(Pen p) {
        // 凸窗：外挑一格，深绿木作
        for (int s : new int[]{-1, 1}) { for (int i = 2; i <= 5; i++) { int x = s * i; boolean post = i == 2 || i == 5; p.fill(x, -3, 1, x, 0, 1, BASE); p.mark(x, 1, G.BUILD); p.fill(x, 1, 1, x, 4, 1, post ? VP : V + "_planks"); p.fill(x, 1, 0, x, 4, 0, post ? VP : "air"); if (!post) { p.fill(x, 2, 1, x, 3, 1, "glass_pane"); p.set(x, 1, 0, WD); p.set(x, 4, 0, V + "_planks"); p.set(x, 4, 1, V + "_stairs[facing=north,half=top]"); } p.set(x, 5, 1, V + "_stairs[facing=north]"); p.set(x, 5, 0, V + "_planks"); }
            Txt.books(p, s * 3, 2, 0, "south"); p.set(s * 4, 2, 0, "lectern[facing=south,has_book=true]"); p.nbt(s * 4, 2, 0, "{id:\"minecraft:lectern\",Book:{id:\"minecraft:book\",count:1},Page:0}"); p.set(s * 3, 3, 0, "candle[candles=3,lit=true]"); }
        // 门洞与招牌带
        p.clear(-1, 1, 0, 1, 3, 0); p.fill(-1, 4, 0, 1, 4, 0, "glass_pane"); p.fill(-1, 5, 0, 1, 5, 0, V + "_planks"); p.fill(-1, 5, 1, 1, 5, 1, V + "_slab[type=top]"); MarketKit.openDoors(p, -1, 1, 1, 0, V); p.fill(-1, 0, 0, 1, 0, 0, "polished_andesite"); p.set(0, 5, 1, V + "_planks"); MarketKit.lantern(p, 0, 4, 1);
        Txt.wall(p, 0, 6, 1, "south", D, "yellow", true, "", "拾页书店"); Txt.wallHang(p, 5, 6, 1, "east", D, "yellow", true, "", "拾页", "旧书新书");
        // 贯通阁楼的拱窗
        p.fill(-2, 8, 1, 2, 8, 1, "air"); p.fill(-1, 7, 0, 1, 10, 0, "glass_pane"); p.set(0, 11, 0, "glass_pane"); for (int y = 6; y <= 10; y++) for (int x : new int[]{-2, 2}) p.set(x, y, 0, T); p.fill(-1, 6, 0, 1, 6, 0, T); p.set(-1, 11, 0, T); p.set(1, 11, 0, T); p.set(0, 12, 0, T); for (int x : new int[]{-4, 4}) { p.set(x, 7, 0, "glass_pane"); p.set(x, 8, 0, T); Kit.sill(p, x, 7, 0, 1, "spruce", 3); }
    }

    /** 书架一格：书、雕纹书架与零星陈设混排。 */
    static void book(Pen p, int x, int y, int z, String f) { double r = MarketKit.rnd(p, x, y, z, 71); if (r < .72) p.set(x, y, z, "bookshelf"); else Txt.books(p, x, y, z, f); }
    static void shelves(Pen p) {
        for (int x = -3; x <= 3; x++) for (int y = 1; y <= 8; y++) { if (Math.abs(x) == 3) p.set(x, y, -10, LOG); else book(p, x, y, -10, "south"); } for (int x = -2; x <= 2; x++) p.set(x, 5, -10, WD + "[axis=x]");
        for (int z = -10; z <= -5; z++) for (int y = 1; y <= 8; y++) if (z == -10 || z == -5) p.set(4, y, z, LOG); else if (y == 5) p.set(4, y, z, WD + "[axis=z]"); else book(p, 4, y, z, "west");
        for (int y = 1; y <= 8; y++) { p.set(2, y, -9, "ladder[facing=south]"); p.set(3, y, -7, y <= 7 ? "ladder[facing=west]" : "air"); } for (int x = -2; x <= 1; x++) p.set(x, 5, -9, "iron_chain[axis=x]"); for (int z : new int[]{-9, -8, -6, -5}) p.set(3, 7, z, "iron_chain[axis=z]");
        for (int x = -2; x <= 1; x++) if (x != 0) p.set(x, 9, -9, D + "_trapdoor[facing=south,open=true]"); p.set(-1, 9, -10, "enchanting_table"); p.set(-2, 9, -10, "candle[candles=4,lit=true]");
    }

    /** 悬吊地球仪：直径五格，两片大陆与白色两极。 */
    static void globe(Pen p) {
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int c = -2; c <= 2; c++) { if (a * a + b * b + c * c > 5) continue; double n = G.noise(a * .42 + 3.3, b * .42 + 1.7, c * .42 + 9.2, 8); boolean pole = Math.abs(b) == 2 && a == 0 && c == 0; p.set(a, 8 + b, -7 + c, pole ? "white_concrete" : n > .1 ? n > .34 ? "smooth_sandstone" : (a + b + c & 1) == 0 ? "moss_block" : "lime_terracotta" : n < -.28 ? "blue_concrete" : "light_blue_concrete"); }
        p.set(0, 11, -7, "waxed_copper_block"); p.fill(0, 12, -7, 0, 13, -7, "iron_chain"); p.set(0, 5, -7, "waxed_lightning_rod[facing=down]"); for (int x : new int[]{-3, 3}) MarketKit.pendant(p, x, 10, -9, 2, "iron_chain", "lantern");
    }

    static void loft(Pen p) {
        p.fill(-4, 5, -4, 4, 5, -1, "spruce_planks"); p.fill(-4, 5, -4, 4, 5, -4, LOG + "[axis=x]"); for (int x : new int[]{-3, 3}) p.fill(x, 1, -4, x, 4, -4, LOG); for (int x = -3; x <= 4; x++) p.set(x, 6, -4, D + "_fence"); p.set(3, 7, -4, "lantern"); p.set(-3, 7, -4, "lantern");
        // 楼梯贴西墙而上，下方填书
        for (int i = 0; i < 5; i++) { p.set(-4, 1 + i, -8 + i, "spruce_stairs[facing=south]"); for (int y = 1; y <= i; y++) book(p, -4, y, -8 + i, "east"); if (i > 0 && i < 4) p.set(-3, 2 + i, -8 + i, D + "_trapdoor[facing=east,open=true]"); }
        // 阁楼：靠窗的两把扶手椅、矮柜与世界图旗
        Kit.rug(p, -2, -3, 2, -1, 6, "green", "light_gray"); for (int s : new int[]{-1, 1}) { p.set(s * 2, 6, -2, "green_wool_stairs[facing=" + (s < 0 ? "west" : "east") + "]"); p.set(s * 4, 6, -1, "bookshelf"); p.set(s * 4, 7, -1, s < 0 ? "potted_fern" : "candle[candles=3,lit=true]"); p.set(s * 4, 6, -2, "bookshelf"); } p.set(0, 6, -2, D + "_fence"); p.set(0, 7, -2, D + "_pressure_plate"); p.set(4, 6, -3, "cartography_table"); p.set(4, 7, -2, "potted_azure_bluet");
        Txt.banner(p, 4, 8, -3, "west", "light_blue", "globe:green", "border:brown"); Txt.banner(p, -4, 8, -4, "east", "light_blue", "globe:green", "border:brown"); p.fill(-4, 9, -4, 4, 9, -4, LOG + "[axis=x]"); MarketKit.pendant(p, 0, 13, -2, 3, "iron_chain", "lantern"); for (int x : new int[]{-3, 3}) MarketKit.pendant(p, x, 8, -4, 0, "iron_chain", "lantern");
    }

    static void hall(Pen p) {
        // 讲台与听众席
        p.fill(-1, 1, -9, 1, 1, -9, D + "_slab[type=bottom]"); p.set(0, 1, -8, "lectern[facing=north,has_book=true]"); p.nbt(0, 1, -8, "{id:\"minecraft:lectern\",Book:{id:\"minecraft:book\",count:1},Page:0}"); Kit.rug(p, -2, -7, 2, -5, 1, "green", "light_gray"); for (int[] c : new int[][]{{-2, -7}, {2, -7}, {-2, -5}, {2, -5}, {0, -6}}) p.set(c[0], 0, c[1], "ochre_froglight"); for (int x : new int[]{-2, 2}) MarketKit.lantern(p, x, 4, -4); for (int x : new int[]{-2, -1, 1, 2}) p.set(x, 1, -6, "spruce_stairs[facing=south]");
        // 门内右侧：窗边阅读角
        p.set(4, 1, -3, "green_wool_stairs[facing=east]"); p.set(4, 1, -2, "green_wool_stairs[facing=east]"); p.set(4, 1, -1, "bookshelf"); p.set(4, 2, -1, "lantern"); p.set(3, 1, -1, D + "_trapdoor[half=bottom]"); p.set(4, 1, -4, "bookshelf"); p.set(4, 2, -4, "potted_fern"); p.set(3, 1, -4, LOG);
        // 门内左侧：柜台与新书堆
        for (int z = -3; z <= -2; z++) { p.set(-3, 1, z, WD); p.flap(-2, 1, z, D, "east"); } p.set(-3, 2, -3, "candle[candles=2,lit=true]"); p.set(-3, 2, -2, "potted_white_tulip"); Txt.shelf(p, -4, 3, -2, "east", D, "book", "writable_book", "map"); Txt.shelf(p, -4, 3, -3, "east", D, "feather", "ink_sac", "compass"); p.set(-4, 1, -1, "bookshelf"); p.set(-4, 2, -1, "bookshelf"); MarketKit.lantern(p, 0, 4, -2); MarketKit.lantern(p, 3, 4, -2); MarketKit.lantern(p, -3, 4, -2);
    }
}
