package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 5 号站：林谷站。原木垒成的护林小屋，深色石瓦上生着青苔，北侧立着可攀登的防火瞭望塔。 */
final class TransitForest {
    static final int Y = 82; static final String LOG = "spruce_log", ST = "stripped_spruce_log", MOSS = "~mossy_cobblestone*3|cobblestone*2|mossy_stone_bricks";
    static final Kit.Tile ROOF = new Kit.Tile("deepslate_tile*5|polished_deepslate*1.5|mossy_cobblestone*1.3");
    static Line l; static Pen p; // 局部：面向轨道（西），x −6..6 自北向南，z −8..0 向林中

    static void build(Terrain t) {
        l = new Line(t, -159.1, -14, -1); p = Pen.site(g, -148, Y, -14, "west"); platform(); cabin(); inside(); tower(); signs();
        l.meta(4, 7, Y + 1, "站台在行进方向左侧，台面 y=82，长 26 格");
    }

    static void platform() {
        for (int x = -157; x <= -138; x++) for (int z = -33; z <= 1; z++) { double s = l.s(x, z), o = l.o(x, z); if (o <= 3.6 || road(x, z)) continue; boolean plat = s >= -13 && s <= 13 && x <= -149, ramp = x <= -150 && Math.abs(s) > 13 && Math.abs(s) <= 14, yard = x >= -148 && z >= -29 && z <= -4;
            if (!l.clear(x, z) && Math.abs(s) <= 14) { flush(l, x, z); continue; } if (plat) grade(x, z, Y, l.near(x, z) < 5.6 ? pave(l.near(x, z), "") : x == -149 ? "stripped_spruce_wood" : "~stone_bricks*3|mossy_stone_bricks*2|andesite"); else if (ramp) { grade(x, z, 81, "stone_bricks"); g.set(x, Y, z, "stone_brick_slab"); } else if (x >= -155 && x <= -150 && s < -14) { grade(x, z, 81, "~stone_bricks*3|mossy_cobblestone*2|andesite*2|coarse_dirt"); g.mark(x, z, G.ROAD); } else if (yard) grade(x, z, Y, "grass_block"); }
    }

    // ---------- 护林小屋 ----------
    static void cabin() {
        p.fill(-7, 0, -9, 7, 0, 1, MOSS); p.fill(-5, 0, -7, 5, 0, -1, "~spruce_planks*4|stripped_spruce_wood"); p.clear(-8, 1, -10, 8, 14, 3);
        for (int y = 1; y <= 5; y++) { int e = y % 2; for (int z = -8; z <= 0; z += 8) p.fill(-6 - e, y, z, 6 + e, y, z, LOG + "[axis=x]"); for (int x = -6; x <= 6; x += 12) p.fill(x, y, -7 - (1 - e) * 2, x, y, -1 + (1 - e) * 2, LOG + "[axis=z]"); if (e == 1) for (int x = -6; x <= 6; x += 12) for (int z = -8; z <= 0; z += 8) p.set(x, y, z, LOG + "[axis=x]"); }
        p.fill(-6, 6, -8, 6, 6, 0, ST + "[axis=x]"); p.fill(-5, 6, -7, 5, 6, -1, "air"); Kit.gable(p, -6, -8, 6, 0, 6, ROOF, true, 1, LOG);
        for (int x = -6; x <= 6; x += 6) p.fill(x, 6, -7, x, 6, -1, ST + "[axis=z]");
        // 门窗
        p.fill(-1, 1, 0, 1, 3, 0, "air"); for (int s = -1; s <= 1; s += 2) p.fill(2 * s, 1, 0, 2 * s, 3, 0, ST); p.fill(-2, 4, 0, 2, 4, 0, ST + "[axis=x]");
        for (int s = -1; s <= 1; s += 2) window(p.at(4 * s, 0, 0)); window(p.at(-6, 0, -4).turn(1)); window(p.at(6, 0, -4).turn(3)); window(p.at(-3, 0, -8).turn(2)); window(p.at(3, 0, -8).turn(2));
        // 门廊
        for (int x = -7; x <= 7; x++) { p.set(x, 4, 2, ROOF.slab("top")); p.set(x, 4, 3, ROOF.slab("bottom")); } for (int x : new int[]{-7, -3, 3, 7}) { p.set(x, 1, 3, MOSS); p.fill(x, 2, 3, x, 3, 3, ST); } for (int s = -1; s <= 1; s += 2) { p.set(5 * s, 3, 3, LAMP + "[hanging=true]"); p.set(6 * s, 1, 1, LOG + "[axis=x]"); p.set(6 * s, 2, 1, "potted_fern"); Kit.bench(p, s < 0 ? -5 : 3, 1, 1, 2, "south", "spruce"); }
        p.set(4, 11, -6, "cobblestone"); Kit.chimney(p, 4, 6, -6, 6, "cobblestone");
    }
    /** 两格宽木窗：原木窗台与双开木板窗。 */
    static void window(Pen q) { q.fill(-1, 1, 0, 1, 1, 0, LOG + "[axis=x]"); for (int x = -1; x <= 1; x++) for (int y = 2; y <= 3; y++) q.set(x, y, 0, "glass_pane"); q.fill(-1, 4, 0, 1, 4, 0, ST + "[axis=x]"); for (int s = -1; s <= 1; s++) q.set(s, 1, 1, "spruce_trapdoor[facing=south,half=top]"); }
    static void inside() {
        // 铸铁炉与围炉长椅
        p.fill(3, 0, -7, 5, 0, -5, "stone_bricks"); p.set(4, 1, -6, "smoker[facing=south,lit=true]"); p.fill(4, 2, -6, 4, 5, -6, "cobblestone_wall"); p.set(3, 1, -7, LOG + "[axis=x]"); p.set(5, 1, -7, LOG + "[axis=x]"); p.set(5, 2, -7, LOG + "[axis=x]"); p.set(4, 1, -7, LOG + "[axis=x]");
        Kit.rug(p, 1, -5, 4, -3, 1, "green", "lime"); p.set(3, 1, -5, "air"); p.set(4, 1, -5, "air"); Kit.bench(p, 2, 1, -2, 3, "north", "spruce");
        // 值班台：地图、标本与树苗
        p.fill(-3, 1, -5, -3, 1, -3, "barrel[facing=up]"); p.set(-3, 1, -4, "cartography_table"); p.set(-3, 2, -5, LAMP); p.set(-5, 1, -4, "lectern[facing=west]"); Txt.shelf(p, -5, 3, -6, "east", "spruce", "oak_sapling", "spruce_sapling", "birch_sapling"); p.set(-5, 1, -6, "barrel[facing=east]"); p.set(-5, 1, -7, "barrel[facing=up]"); p.set(-5, 2, -7, "potted_spruce_sapling"); p.fill(-3, 1, -7, -1, 3, -7, "bookshelf*4|chiseled_bookshelf[facing=south,slot_0_occupied=true,slot_2_occupied=true,slot_3_occupied=true]"); Txt.shelf(p, 0, 3, -7, "south", "spruce", "spyglass", "compass", "map"); Txt.shelf(p, 0, 2, -7, "south", "spruce", "sweet_berries", "honeycomb", "red_mushroom");
        plate(p.at(-3, 1, -4).turn(3), 0, 0, 1, "", "护林值班台"); plate(p, 0, 4, -7, "护林须知", "慢行 · 轻声", "请带走垃圾"); Kit.plant(p, 5, 1, -1, 1); Kit.plant(p, -5, 1, -1, 1);
        for (int s = -1; s <= 1; s += 2) { p.set(3 * s, 6, -4, ST + "[axis=x]"); } p.fill(-5, 6, -4, 5, 6, -4, ST + "[axis=x]"); for (int s = -1; s <= 1; s += 2) { p.set(3 * s, 5, -4, "iron_chain"); p.set(3 * s, 4, -4, LAMP + "[hanging=true]"); }
    }

    // ---------- 瞭望塔 ----------
    static void tower() {
        Pen q = Pen.site(g, -145, Y, -25, "west"); q.fill(-2, 0, -2, 2, 0, 2, MOSS); // 5×5，塔心为原点，平台面 y=12
        for (int a = -2; a <= 2; a += 4) for (int b = -2; b <= 2; b += 4) { q.fill(a, 1, b, a, 2, b, "mossy_cobblestone"); q.fill(a, 3, b, a, 15, b, LOG); }
        for (int f = 0; f < 4; f++) { Pen e = q.turn(f); for (int y : new int[]{4, 11}) e.fill(-1, y, 2, 1, y, 2, LOG + "[axis=x]"); if (f != 0) { e.set(-1, 5, 2, "spruce_fence"); e.set(0, 6, 2, "spruce_fence"); e.set(1, 7, 2, "spruce_fence"); e.set(0, 7, 2, "spruce_fence"); e.set(-1, 6, 2, "spruce_fence"); e.set(1, 8, 2, "spruce_fence"); } e.fill(-3, 13, 3, 3, 13, 3, "spruce_fence"); for (int s = -1; s <= 1; s += 2) e.set(2 * s, 11, 3, "spruce_stairs[half=top,facing=north]"); }
        q.fill(-3, 12, -3, 3, 12, 3, "spruce_planks"); q.ring(-3, 12, -3, 3, 3, ST + "[axis=x]"); clock(q, 0, 7, 2); q.fill(0, 1, -2, 0, 11, -2, LOG); for (int y = 1; y <= 12; y++) q.set(0, y, -1, "ladder[facing=south]"); q.set(0, 13, -2, "spruce_fence");
        Kit.hip(q, -2, -2, 2, 2, 16, ROOF, 1, 9); q.fill(-2, 15, -2, 2, 15, -2, ST + "[axis=x]"); q.fill(-2, 15, 2, 2, 15, 2, ST + "[axis=x]"); q.fill(0, 16, -1, 0, 16, 1, ST + "[axis=z]"); q.set(0, 15, 0, LAMP + "[hanging=true]"); q.set(2, 13, 0, "barrel[facing=up]"); q.set(2, 14, 0, "potted_fern"); plate(q, 0, 3, 2, "防火瞭望塔", "扶梯登塔"); q.set(0, 3, 1, LOG + "[axis=x]"); q.set(-1, 3, 1, LOG + "[axis=x]"); q.set(1, 3, 1, LOG + "[axis=x]");
        for (int s = -1; s <= 1; s += 2) q.set(s, 10, 1, "air");
    }
    static void signs() {
        for (int z : new int[]{-24, -4}) { Pen b = Pen.site(g, -149, Y, z, "west"); for (int s = -2; s <= 2; s += 4) b.set(s, 1, 0, ST); board(b, 0, 2, 0, 2, 4, 1, z == -4 ? 1 : 0); if (z == -4) chart(b, 1, 2, 1); Kit.bench(b, -1, 1, 0, 3, "south", "spruce"); }
        totem(new Pen(g, 0, 0, 0), -149, g.hi(-149, -29) + 1, -29, 4); guide(Pen.site(g, -149, g.hi(-149, -32), -32, "west"), 0, 1, 0, new String[]{"", "森林营地", "射箭场", "过铁路向西"}, new String[]{"", "树篱迷宫", "植物温室", "沿河谷路向北"});
        for (int[] q : new int[][]{{-150, -27}, {-150, -9}, {-150, -1}}) { if (g.air(q[0], Y + 1, q[1])) { g.set(q[0], Y + 1, q[1], "mossy_cobblestone_wall"); g.set(q[0], Y + 2, q[1], LAMP); } }
        for (int[] q : new int[][]{{-137, -20}, {-139, -26}, {-141, -3}, {-147, -2}}) if ((g.occ(q[0], q[1]) & (G.ROAD | G.RAIL)) == 0) Flora.pine(g, q[0], g.hi(q[0], q[1]), q[1], 12 + G.hash(q[0], 1, q[1], 82) % 5);
    }
}
