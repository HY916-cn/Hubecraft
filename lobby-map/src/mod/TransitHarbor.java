package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 2 号站：港湾站。红砖钟楼站房立在石拱上，铜顶雨棚沿弧线展开，跨街门拱下为集市弯街。 */
final class TransitHarbor {
    static final int Y = 76; static final String ST = "~stone_bricks*5|tuff_bricks*1.5|andesite*1.2|polished_andesite", TC = "cut_sandstone", TR = "smooth_sandstone";
    static Line l; static Deck d;

    static void build(Terrain t) {
        l = new Line(t, 109.6, 91.9, 1); d = new Deck(Y); openSide(l, -14.4, 12.7, Y); house(); deck(); stairs(); canopy(l, -11, 11.5, 7.4, 8.7, Y, Kit.TEAL, "polished_deepslate", "deepslate_tile_wall", CU, new int[]{97, 91}, new int[]{104, 96}, new int[]{109, 100}, new int[]{117, 103}); signs(); d.rail("iron_bars", TC, 5);
        l.meta(1, 6.9, Y + 1, "站台在行进方向右侧，台面 y=76，长 25 格");
    }

    // ---------- 站台与门拱 ----------
    /** 北梯上方的开口；梯脚两格净高足够，仍铺台面。 */
    static boolean stairB(int x, int z) { return x >= 98 && x <= 103 && z >= 97; }
    static void deck() {
        for (int x = 92; x <= 122; x++) for (int z = 82; z <= 103; z++) { double s = l.s(x, z), o = l.o(x, z); if (o <= 3.2 || s < -14.4 || s > 12.7 || x <= 94 && z >= 91) continue;
            boolean gate = x >= 106 && x <= 119, land = x >= 95 && x <= 105 && z <= (x <= 97 || x >= 104 ? 100 : 96), ramp = s < -12.4; if (!(gate || land || o <= 8.4) || stairB(x, z) || ramp && o > 6.2) continue;
            mass(x, z); g.set(x, 74, z, "stone_bricks"); g.set(x, 75, z, "stone_bricks"); if (!road(x, z)) g.mark(x, z, G.BUILD); if (o <= 3.6) continue; for (int y = 76; y <= 84; y++) g.set(x, y, z, G.AIR); if (!l.clear(x, z)) continue;
            if (ramp) { g.set(x, 76, z, "smooth_stone_slab"); if (o > 5) { g.set(x, 76, z, TC); g.set(x, 77, z, "iron_bars"); } continue; } d.add(x, z); g.set(x, 76, z, pave(l.near(x, z), tiles(x, z, "smooth_stone", "polished_andesite"))); }
        // 南立面：拱圈、蓝色站名带
        for (int x = 106; x <= 119; x++) { g.set(x, 75, 103, x >= 110 && x <= 117 ? BLUE : TC); g.set(x, 76, 103, TR); g.set(x, 74, 103, TR); } title(Pen.site(g, 113, 0, 103, "south"), .5, 75.5, 0, 4, "white", NAME[1]);
    }
    /** 台面以下：街道上方为筒拱，其余为实心石墩，朝外一面作盲拱。 */
    static void mass(int x, int z) {
        double e = Math.abs(x + .5 - 113.5); boolean side = x >= 106 && x <= 108 && z >= 97 && z <= 99;
        for (int y = 66; y <= 73; y++) { boolean open = x >= 106 && (y <= 69.7 ? e < 4.6 : Math.hypot(e / 4.6, (y - 69.7) / 4.1) < 1) || side && y >= 68 && y <= (z == 98 ? 72 : 71); if (open) { if (y >= 69) g.set(x, y, z, G.AIR); continue; }
            double rho = y <= 69.7 ? e / 4.6 : Math.hypot(e / 4.6, (y - 69.7) / 4.1); g.set(x, y, z, x >= 106 && z == 103 && rho < 1.27 ? TC : y <= 68 ? "polished_andesite" : ST); }
        if (side) { g.set(x, 67, z, "stone_bricks"); g.set(x, 68, z, "smooth_stone_slab"); for (int y = 69; y <= 71; y++) g.set(x, y, z, G.AIR); if (x == 107 && z == 98) g.set(x, 72, z, LAMP + "[hanging=true]"); }
    }
    static void stairs() {
        // 北梯：自集市弯街向西登上站房前平台
        for (int x = 98; x <= 105; x++) { int y = 173 - x; for (int z = 97; z <= 100; z++) { g.mark(x, z, G.BUILD); for (int q = 66; q < y; q++) g.set(x, q, z, ST); for (int q = y; q <= (y > 71 ? 84 : 73); q++) g.set(x, q, z, G.AIR); g.set(x, y, z, z == 100 ? "stone_bricks" : "stone_brick_stairs[facing=west]"); } g.set(x, y + 1, 100, x % 4 == 2 ? TC : "stone_brick_wall"); if (x % 4 == 2) g.set(x, y + 2, 100, LAMP); }
        for (int z = 97; z <= 99; z++) g.set(97, Y, z, "stone_brick_stairs[facing=west]"); for (int x = 107; x <= 108; x++) g.set(x, Y, 103, "stone_brick_stairs[facing=north]");
        // 南梯：自滨海大道向北登上街道上方的观景台
        for (int z = 104; z <= 111; z++) { int y = 179 - z; for (int x = 106; x <= 109; x++) { g.mark(x, z, G.BUILD); for (int q = 65; q < y; q++) g.set(x, q, z, ST); for (int q = y; q <= 84; q++) g.set(x, q, z, G.AIR); boolean w = x == 106 || x == 109; g.set(x, y, z, w ? "stone_bricks" : "stone_brick_stairs[facing=north]"); if (w) { g.set(x, y + 1, z, z % 4 == 3 ? TC : "stone_brick_wall"); if (z % 4 == 3) g.set(x, y + 2, z, LAMP); } } }
        for (int z = 108; z <= 111; z++) for (int x = 117; x <= 119; x++) if (g.hi(x, z) == 66) { g.set(x, 67, z, "grass_block"); g.h[G.col(x, z)] = 67; }
    }

    // ---------- 站房 ----------
    static void house() {
        Pen p = Pen.site(g, 90, 67, 99, "south"); p.markRect(-5, -9, 5, 1, G.BUILD); p.clear(-4, 1, -8, 4, 34, 0); // 局部 x −4..4、z −8..0；二层楼面 y=9
        p.fill(-4, -1, -8, 4, 0, 0, "stone_bricks"); p.fill(-3, 0, -7, 3, 0, -1, "~smooth_stone*3|polished_andesite*2|andesite"); p.walls(-4, 1, -8, 4, 8, 0, ST); p.fill(-3, 8, -7, 3, 8, -1, "stripped_spruce_log[axis=x]"); p.fill(-4, 9, -8, 4, 9, 0, TR); p.fill(-3, 9, -7, 3, 9, -1, "spruce_planks"); p.walls(-4, 10, -8, 4, 14, 0, "bricks"); Kit.quoins(p, -4, -8, 4, 0, 1, 14, TC); p.fill(-4, 15, -8, 4, 15, 0, TR); p.fill(-3, 15, -7, 3, 15, -1, "stripped_birch_log[axis=x]"); Kit.cornice(p, -4, -8, 4, 0, 15, TR);
        Pen[] f = {p.at(0, 0, 0), p.at(-4, 0, -4).turn(1), p.at(0, 0, -8).turn(2), p.at(4, 0, -4).turn(3)};
        for (int i = 0; i < 4; i++) { Pen q = f[i]; if (i < 3) for (int c = -2; c <= 2; c += 4) arch(q, c, 1, 0, 1, 4, "air", TC); q.fill(-4, 9, 0, 4, 9, 0, TR); if (i == 3) { arch(q, 0, 10, 0, 1, 2, "air", TC); chart(q, 2, 11, 1); }
            for (int c = -2; c <= 2; c += 2) { if (i == 3) { if (c == 0) continue; } int x = i == 3 ? c / 2 * 3 : c; if (i != 3) { q.fill(x - 1, 10, 0, x + 1, 14, 0, c == 0 ? "bricks" : TC); if (c == 0) { q.set(0, 12, 0, TC); q.set(0, 13, 0, TC); continue; } } q.fill(x, 11, 0, x, 13, 0, "white_stained_glass_pane"); q.set(x, 10, 1, TR + "_slab[type=top]"); q.set(x, 14, 0, TR); } }
        Kit.hip(p, -4, -8, 4, 0, 16, Kit.TEAL, 1, 2);
        // 钟楼
        p.walls(-2, 17, -6, 2, 25, -2, "bricks"); Kit.quoins(p, -2, -6, 2, -2, 17, 25, TC); p.ring(-2, 18, -6, 2, -2, TR); p.ring(-2, 25, -6, 2, -2, TR); Kit.cornice(p, -2, -6, 2, -2, 25, TR); p.fill(-1, 25, -5, 1, 25, -3, TR); for (Pen q : new Pen[]{p.at(0, 0, -2), p.at(-2, 0, -4).turn(1), p.at(0, 0, -6).turn(2), p.at(2, 0, -4).turn(3)}) { clock(q, 0, 22, 0); for (int a = -2; a <= 2; a += 4) for (int b = 20; b <= 24; b += 4) q.set(a, b, 0, TC); } Kit.spire(p, 0, -4, 3.3, 26, 6, Kit.TEAL, null); p.set(0, 33, -4, ROD);
        // 候车室
        Kit.rug(p, -2, -6, 1, -2, 10, "blue", "white"); Kit.bench(p, -2, 10, -7, 5, "south", "spruce"); Kit.bench(p, -2, 10, -1, 5, "north", "spruce"); for (int z = -5; z <= -3; z++) { p.set(-2, 10, z, z == -4 ? "barrel[facing=east]" : "spruce_slab[type=top]"); } p.set(-3, 10, -4, "lectern[facing=west]"); p.set(-2, 11, -5, "potted_cornflower"); Txt.shelf(p, -3, 12, -4, "east", "spruce", "map", "clock", "compass"); plate(p.at(-3, 13, -4).turn(3), 0, 0, 0, "", "问询售票"); Kit.chandelier(p, 0, 14, -4, 0, "dark_oak", 1);
        Kit.plant(p, 3, 10, -7, 1); Kit.plant(p, 3, 10, -1, 1); plate(p, 0, 12, -7, "本站景点", "港湾广场", "集市弯街", "滨海大道"); plate(p.at(0, 12, -1).turn(2), 0, 0, 0, "港湾站", "高架站台", "请勿越过黄线");
        // 底层拱廊
        p.set(0, 7, -4, LAMP + "[hanging=true]"); for (int s = -1; s <= 1; s += 2) { p.set(3 * s, 1, -4, "barrel[facing=up]"); p.set(3 * s, 1, -5, "barrel[facing=south]"); p.set(3 * s, 2, -4, s < 0 ? "lantern" : "potted_fern"); } p.set(3, 1, -3, "composter[level=8]"); p.set(3, 2, -3, "flowering_azalea_leaves"); for (Pen q : new Pen[]{f[0], f[1], f[2]}) Kit.sconce(q, 0, 6, 0, "lantern");
    }
    static void signs() {
        // 观景台站名大牌与西段站名牌
        Pen a = Pen.site(g, 113, 0, 102, "north"); for (int s = -3; s <= 3; s += 6) a.set(s, 77, 0, "polished_deepslate"); board(a, 0, 78, 0, 3, 1, -1, 0); Kit.bench(a, -1, 77, 0, 3, "south", "spruce");
        Pen b = Pen.site(g, 101, 0, 95, "north"); for (int s = -2; s <= 2; s += 4) b.set(s, 77, 0, "polished_deepslate"); board(b, 0, 78, 0, 2, 1, -1, 0); Kit.bench(b, -1, 77, 0, 3, "south", "spruce");
        totem(new Pen(g, 0, 0, 0), 109, 69, 111, 1); g.set(109, 68, 111, "stone_bricks");
        guide(Pen.site(g, 95, 77, 99, "north"), 0, 0, 0, new String[]{"", "↓ 集市弯街", "书店 · 花店"}, new String[]{"", "↓ 钟楼游戏厅", "迎宾广场"}); guide(Pen.site(g, 109, 77, 102, "north"), 0, 0, 0, new String[]{"", "↓ 滨海大道", "海鲜餐厅"}, new String[]{"", "↓ 港湾广场", "灯塔岬角"});
        Pen e = Pen.site(g, 108, 0, 100, "east"); plate(e, 0, 71, 1, "环线 2 号站", NAME[1], "← 楼梯上站台"); plate(e, 0, 70, 1, "", "开往", NAME[2]);
    }
}
