package mod;

import lobby.*;

/** M4 书店「拾页」：红砖墙、青绿木门脸、双凸窗；室内两层通高，正面书墙前悬着地球仪，门内两侧是阅读角。局部坐标：x -5..5，z -11..0，地面 y=0。 */
final class MarketBooks {
    static final String W = "bricks*8|granite", V = "warped", VP = "stripped_warped_hyphae", T = "smooth_sandstone", BASE = "stone_bricks*3|andesite", LOG = "stripped_dark_oak_log", WD = "stripped_dark_oak_wood";
    static final Kit.Tile ROOF = Kit.SLATE;

    static void build(G g, Pen p) {
        MarketKit.lot(p, -5, -11, 5, 0, 20, BASE, "spruce_planks*3|stripped_spruce_log[axis=x]");
        shell(p); front(p); shelves(p); globe(p); hall(p);
        Meta.add("shop", "书店", p.wx(0, -5) + .5, p.wy(1), p.wz(0, -5) + .5, 90 + 180, "两层通高的书墙，头顶悬着一只大地球仪");
        Meta.add("treasure", "会翻页的旧书", p.wx(0, -9) + .5, p.wy(1), p.wz(0, -9) + .5, 270, "书墙正中的壁龛里，有人走近它就会翻开");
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
        // 门洞、门楣与贯通两侧凸窗的檐口
        p.clear(-1, 1, 0, 1, 3, 0); p.fill(-1, 4, 0, 1, 5, 0, V + "_planks"); p.fill(-1, 5, 1, 1, 5, 1, V + "_stairs[facing=north]"); MarketKit.openDoors(p, -1, 1, 1, 0, V); p.fill(-1, 0, 0, 1, 0, 0, "polished_andesite");
        Board.at(p.g, 94, 80, 24, "west", "招牌", "书店", 9, 2);
        // 上层拱窗
        p.fill(-2, 8, 1, 2, 8, 1, "air"); p.fill(-1, 7, 0, 1, 10, 0, "glass_pane"); p.set(0, 11, 0, "glass_pane"); for (int y = 6; y <= 10; y++) for (int x : new int[]{-2, 2}) p.set(x, y, 0, T); p.fill(-1, 6, 0, 1, 6, 0, T); p.set(-1, 11, 0, T); p.set(1, 11, 0, T); p.set(0, 12, 0, T); for (int x : new int[]{-4, 4}) { p.set(x, 7, 0, "glass_pane"); p.set(x, 8, 0, T); Kit.sill(p, x, 7, 0, 1, "spruce", 3); }
    }

    /** 书架一格：书、雕纹书架与零星陈设混排。 */
    static void book(Pen p, int x, int y, int z, String f) { double r = MarketKit.rnd(p, x, y, z, 71); if (r < .72) p.set(x, y, z, "bookshelf"); else Txt.books(p, x, y, z, f); }
    /** 正面通高书墙，正中壁龛里是翻页的旧书；两侧书架一层高。 */
    static void shelves(Pen p) {
        for (int s : new int[]{-1, 1}) { p.fill(s * 4, 1, -10, s * 4, 8, -10, LOG); for (int z = -9; z <= -4; z++) { for (int y = 1; y <= 4; y++) book(p, s * 4, y, z, s < 0 ? "east" : "west"); p.set(s * 4, 5, z, WD + "[axis=z]"); } }
        for (int x = -3; x <= 3; x++) for (int y = 1; y <= 8; y++) if (y == 5) p.set(x, y, -10, WD + "[axis=x]"); else book(p, x, y, -10, "south");
        p.clear(-1, 2, -10, 1, 3, -10); p.set(0, 1, -10, "enchanting_table"); for (int x : new int[]{-1, 1}) { p.set(x, 1, -10, WD); p.set(x, 2, -10, "candle[candles=4,lit=true]"); }
    }

    /** 悬吊地球仪：直径五格，蓝色海洋、连片的绿色大陆，上下两极各一点白。 */
    static void globe(Pen p) {
        for (int z : new int[]{-3, -6, -9}) { p.fill(-3, 10, z, 3, 10, z, LOG + "[axis=x]"); if (z != -6) for (int x : new int[]{-2, 2}) MarketKit.pendant(p, x, 9, z, 2, "iron_chain", "lantern"); }
        String[][] land = {{"..#..", "..##.", ".....", ".#...", "..#.."}, {"..##.", "#...#", "....#", ".....", "..##."}, {".....", "...#.", "#....", "...#.", "....."}}; // 自上而下三层，行为 z、列为 x
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int c = -2; c <= 2; c++) if (a * a + b * b + c * c <= 5) p.set(a, 6 + b, -6 + c, Math.abs(b) == 2 ? a == 0 && c == 0 ? "white_concrete" : "light_blue_concrete" : land[1 - b][c + 2].charAt(a + 2) == '#' ? "lime_concrete" : "light_blue_concrete");
        p.set(0, 9, -6, "iron_chain");
    }

    /** 店堂：正中一条地毯通到壁龛，门内两侧各一组相对的扶手椅。 */
    static void hall(Pen p) {
        for (int z : new int[]{-3, -7}) p.set(0, 0, z, "ochre_froglight"); Kit.rug(p, -1, -9, 1, -1, 1, "green", "light_gray");
        for (int s : new int[]{-1, 1}) { p.set(s * 4, 1, -3, "green_wool_stairs[facing=north]"); p.set(s * 4, 1, -1, "green_wool_stairs[facing=south]"); p.set(s * 4, 1, -2, WD); p.set(s * 4, 2, -2, "lantern"); }
    }
}
