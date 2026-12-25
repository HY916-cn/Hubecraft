package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 3 号站：山丘站。木石小屋嵌在坡脚，宽大的木瓦屋顶一直伸到站台上方；南端路口立站名门架，北端石阶通山丘盘道。 */
final class TransitHill {
    static final int Y = 81; static final String ROCK = "~cobblestone*3|stone*2|andesite*2|mossy_cobblestone", LOG = "stripped_dark_oak_log", POST = "stripped_spruce_log", PATH = "~stone_bricks*3|andesite*2|polished_andesite";
    static Line l; static Pen p; // 局部：面向轨道（西），x −7..7 自北向南，z −8..0 向山

    static void build(Terrain t) {
        l = new Line(t, 158.7, -48, 1); p = Pen.site(g, 167, Y, -49, "west"); platform(); chalet(); porch(); inside(); links(); signs();
        l.meta(2, 6.7, Y + 1, "站台在行进方向右侧，台面 y=81，长 26 格，轨面自南向北由 79.5 升至 80.5");
    }

    /** 线路图所在的后退一格处，中心 z。 */
    static final int MZ = -39;
    static void platform() {
        for (int x = 160; x <= 169; x++) for (int z = -61; z <= -36; z++) { double s = l.s(x, z), o = l.o(x, z); int back = Math.abs(z - MZ) <= 2 ? 169 : 168; if (o <= 3.6 || s > 12.6 || x > back) continue; if (!l.clear(x, z)) { flush(l, x, z); continue; } boolean ramp = z == -36; if (x == back) { int h = g.hi(x, z); if (h > Y && !ramp) { for (int y = Y; y <= h; y++) g.set(x, y, z, ROCK); g.mark(x, z, G.BUILD); } continue; }
            if (ramp) { grade(x, z, 80, "stone_bricks"); g.set(x, 81, z, "stone_brick_slab"); continue; } grade(x, z, Y, pave(l, x, z, tiles(x, z, "stone_bricks", "polished_andesite"))); }
    }

    // ---------- 小屋 ----------
    /** 局部格是否在列车净空之外。 */
    static boolean free(int x, int z) { return l.clear(p.wx(x, z), p.wz(x, z)); }
    static int roof(int x) { return 6 + (9 - Math.abs(x)) / 2; }
    static void chalet() {
        for (int x = -10; x <= 10; x++) for (int z = -8; z <= 0; z++) { int wx = p.wx(x, z), wz = p.wz(x, z), h = g.hi(wx, wz); boolean rim = Math.abs(x) == 10; if (rim) { for (int y = Y + 4; y < h; y++) g.set(wx, y, wz, ROCK); continue; } if (Math.abs(x) > 7) { if (h > Y + 5) grade(wx, wz, Y + 5, "grass_block"); else g.mark(wx, wz, G.BUILD); } else grade(wx, wz, Y, "stone_bricks"); }
        p.clear(-9, 6, -8, 9, 14, 4); p.fill(-6, 0, -7, 6, 0, -1, "~spruce_planks*3|stripped_spruce_wood"); p.walls(-7, 1, -8, 7, 2, 0, ROCK); p.walls(-7, 3, -8, 7, 6, 0, "spruce_planks");
        for (int z = -8; z <= 0; z += 8) for (int x = -7; x <= 7; x++) for (int y = 6; y <= roof(x); y++) p.set(x, y, z, "spruce_planks");
        for (int z = -8; z <= 0; z += 4) for (int x = -7; x <= 7; x += 14) p.fill(x, 1, z, x, 6, z, POST); for (int z = -8; z <= 0; z += 8) { p.fill(-6, 3, z, 6, 3, z, LOG + "[axis=x]"); p.fill(-6, 6, z, 6, 6, z, LOG + "[axis=x]"); for (int x = -4; x <= 4; x += 4) if (x != 0 || z < 0) p.fill(x, 1, z, x, roof(x) - 1, z, POST); }
        // 正立面：门洞、花箱窗、山花玻璃
        p.fill(-1, 1, 0, 1, 3, 0, "air"); p.fill(-2, 1, 0, -2, 4, 0, POST); p.fill(2, 1, 0, 2, 4, 0, POST); p.fill(-1, 4, 0, 1, 4, 0, LOG + "[axis=x]"); p.fill(-3, 1, 0, -3, 5, 0, "spruce_planks"); p.fill(3, 1, 0, 3, 5, 0, "spruce_planks");
        for (int s = -1; s <= 1; s += 2) { int a = s < 0 ? -6 : 5; p.fill(a, 2, 0, a + 1, 4, 0, "glass_pane"); } for (int x = -3; x <= 3; x++) if (x != 0) for (int y = 7; y < roof(x) - (Math.abs(x) % 2 == 1 ? 1 : 0); y++) p.set(x, y, 0, "yellow_stained_glass_pane"); p.fill(0, 5, 0, 0, 9, 0, POST);
        for (int q = 1; q <= 3; q += 2) { Pen f = q == 1 ? p.at(-7, 0, -4).turn(1) : p.at(7, 0, -4).turn(3); for (int c = -2; c <= 2; c += 4) { f.fill(c, 3, 0, c, 4, 0, "glass_pane"); f.set(c, 2, 1, "spruce_trapdoor[facing=south,half=top]"); } }
        lowGable(p, -9, 9, -8, 4, 6, Kit.THATCH); Kit.chimney(p, 0, 11, -7, 3, "cobblestone"); for (int z = -8; z <= 4; z += 12) for (int s = -1; s <= 1; s += 2) if (free(9 * s, z)) p.set(9 * s, 5, z, "spruce_trapdoor[facing=" + (s < 0 ? "west" : "east") + ",half=top]");
    }
    /** 伸到站台上方的屋檐：木托架自墙柱挑出，站台上不立柱；正中横梁挂站名牌。 */
    static void porch() {
        for (int x : new int[]{-8, -4, 4, 8}) for (int z = 1; z <= 4; z++) if (free(x, z) && p.air(x, roof(x) - 1, z)) p.set(x, roof(x) - 1, z, LOG + "[axis=z]");
        for (int s = -1; s <= 1; s += 2) { p.fill(4 * s, 5, 2, 7 * s, 5, 2, LOG + "[axis=x]"); p.fill(4 * s, 6, 2, 4 * s, 6, 2, LOG); p.set(3 * s, 7, 2, LOG); for (int x : new int[]{4, 7}) { p.fill(x * s, 4, 1, x * s, 4, 2, LOG + "[axis=z]"); p.set(x * s, 3, 1, "spruce_stairs[half=top,facing=north]"); } p.set(5 * s, 4, 2, LAMP + "[hanging=true]"); Kit.bench(p, s < 0 ? -6 : 5, 1, 1, 2, "south", "spruce"); }
        sign(p, 0, 5, 3, 2);
    }
    static void inside() {
        // 壁炉与围坐
        p.fill(-1, 1, -7, 1, 7, -7, "cobblestone*3|andesite"); p.fill(0, 8, -7, 0, 10, -7, "cobblestone"); p.set(0, 1, -7, "campfire[facing=south,lit=true,signal_fire=false]"); p.set(0, 2, -7, "air"); p.fill(-1, 3, -6, 1, 3, -6, "spruce_slab[type=top]"); p.set(-1, 4, -6, "candle[candles=3,lit=true]"); p.set(1, 4, -6, "potted_fern"); p.fill(-1, 0, -6, 1, 0, -6, "stone_bricks");
        Kit.rug(p, -2, -5, 2, -2, 1, "brown", "red"); for (int s = -1; s <= 1; s += 2) { Kit.bench(p, s < 0 ? -5 : 3, 1, -7, 3, "south", "spruce"); Kit.plant(p, 6 * s, 1, -1, 1); }
        // 两侧窗间各一排徒步用品
        Txt.shelf(p, -6, 3, -4, "east", "spruce", "map", "compass", "spyglass"); Txt.shelf(p, 6, 3, -4, "west", "spruce", "leather_boots", "lead", "leather_helmet");
        for (int s = -1; s <= 1; s += 2) p.fill(4 * s, 7, -7, 4 * s, 7, -1, LOG + "[axis=z]"); p.fill(-6, 6, -4, 6, 6, -4, LOG + "[axis=x]"); p.fill(0, 7, -4, 0, 9, -4, POST); Kit.chandelier(p, 0, 5, -4, 0, "spruce", 2); for (int s = -1; s <= 1; s += 2) p.set(5 * s, 5, -4, LAMP + "[hanging=true]");
    }

    // ---------- 连接道路 ----------
    static void links() {
        // 北端石阶：站台 → 山丘盘道
        for (int x = 168; x <= 175; x++) for (int z = -60; z <= -58; z++) { int y = x - 86; grade(x, z, y, "stone_bricks"); g.set(x, y, z, "stone_brick_stairs[facing=east]"); g.mark(x, z, G.ROAD); for (int q = y + 1; q <= y + 4; q++) g.set(x, q, z, G.AIR); }
        for (int x = 176; x <= 178; x++) for (int z = -65; z <= -58; z++) { if (road(x, z)) continue; grade(x, z, z == -65 ? 91 : z < -62 ? 90 : 89, PATH); g.mark(x, z, G.ROAD); if (z == -62 || z == -64) g.set(x, z == -62 ? 90 : 91, z, "stone_brick_slab"); }
        for (int z = -60; z <= -58; z++) { grade(167, z, Y, "stone_bricks"); g.mark(167, z, G.ROAD); }
        for (int x = 168; x <= 178; x++) for (int z = -61; z <= -57; z += 4) { if (road(x, z)) continue; int y = Math.min(90, x - 86), h = g.hi(x, z); if (z == -61 && x >= 176) continue; for (int q = Math.min(h, y); q <= Math.max(h, y); q++) g.set(x, q, z, ROCK); if (x % 4 == 0) { g.set(x, Math.max(h, y) + 1, z, "cobblestone_wall"); g.set(x, Math.max(h, y) + 2, z, LAMP); } }
        // 南端过轨步道：轨旁步道 → 站台
        for (int z = -35; z <= -33; z++) { for (int x = 152; x <= 157; x++) { if (Math.abs(l.o(x, z)) <= 3.6) continue; if (l.clear(x, z)) grade(x, z, x <= 153 ? 81 : 80, PATH); else flush(l, x, z); if (x == 152) g.set(x, 82, z, "stone_brick_slab"); if (x == 154) g.set(x, 81, z, "stone_brick_slab"); g.mark(x, z, G.ROAD); } }
        for (int z = -35; z <= -33; z++) for (int x = 163; x <= 168; x++) if (l.o(x, z) > 3.6) { if (l.clear(x, z)) grade(x, z, 80, PATH); else flush(l, x, z); g.mark(x, z, G.ROAD); }
    }
    static void signs() {
        panel(168, Y, MZ, "west", 2, true, "酒庄|集市小镇", null); panel(165, Y, -60, "south", 2, false, "热气球|森林营地", null); g.set(168, g.hi(168, -36) + 1, -36, "cobblestone_wall"); g.set(168, g.hi(168, -36) + 2, -36, LAMP);
        // 进站口：站名门架横跨轨旁步道，过门右转即过轨；门前沿途留空，不长树
        portal(Pen.site(g, 150, 0, -32, "south"), 0, 82, 1, 2); for (int z : new int[]{-28, -22, -16}) g.mark(153, z, G.KEEP);
        // 门架自带灯，撤去紧挨着门架与道口标志的三盏街灯，来路上一眼看见站名
        for (int[] q : new int[][]{{149, -21}, {146, -30}, {152, -40}}) for (int x = q[0] - 1; x <= q[0] + 1; x++) for (int z = q[1] - 1; z <= q[1] + 1; z++) for (int y = 82; y <= 89; y++) if (G.name(g.get(x, y, z)).matches("dark_oak_fence|lantern|chiseled_stone_bricks")) g.set(x, y, z, G.AIR);
        // 轨道西侧花箱，与站屋对称
        for (int z = -57; z <= -41; z++) { int x = 153, q = Math.abs(z + 49); if (q == 4 || q == 8) { grade(x, z, 81, ROCK); g.set(x, 82, z, "cobblestone_wall"); g.set(x, 83, z, LAMP); continue; } grade(x, z, 81, "grass_block"); g.set(x, 82, z, "~azalea_leaves*3|flowering_azalea_leaves*3"); g.set(x + 1, 81, z, "spruce_trapdoor[facing=east,open=true]"); g.mark(x + 1, z, G.BUILD); }
    }
}
