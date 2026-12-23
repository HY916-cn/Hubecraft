package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 6 号站：沙滩站。白色木栈台架在立柱上，蓝白条纹帆布棚随弧线展开，救生塔样式的钟楼立在站台中段。 */
final class TransitBeach {
    static final int Y = 77; static final String Q = "smooth_quartz", TS = "smooth_sandstone", DECK = "~birch_planks*4|stripped_birch_wood*2", RAIL = "pale_oak_fence";
    static final int TX = -132, TZ = 104; // 钟楼中心
    static Line l; static Deck d;

    static void build(Terrain t) {
        l = new Line(t, -124.7, 98.9, 1); d = new Deck(Y); openSide(l, -14.4, 12.6, Y); deck(); piles(); awning(); tower(); stairs(); furnish(); d.rail(RAIL, Q, 5);
        l.meta(5, 7, Y + 1, "站台在行进方向右侧，台面 y=77，长 25 格，轨面自西北向东南由 76.5 降至 75.5");
    }

    /** 东南梯上段的开口。 */
    static boolean well(int x, int z) { return x >= -128 && x <= -125 && z >= 107; }
    static void deck() {
        for (int x = -146; x <= -108; x++) for (int z = 84; z <= 109; z++) { double s = l.s(x, z), o = l.o(x, z); if (o <= 2.6 || s < -13.6 || s > 12.6) continue; boolean strip = o <= 8.4 && s >= -12.6, land = x >= -136 && x <= -127 && z >= 99 && z <= 108 && s > -9, west = s <= -9.5 && x >= -140 && z >= 92 && z <= 96; if (!(strip || land || west)) continue;
            if (o <= 3.6) { if (o > 3.1) g.set(x, 75, z, "stone_bricks"); continue; } if (well(x, z)) continue; if (!l.clear(x, z)) { double k = l.deck(x, z); int v = (int) Math.floor(k); for (int y = 75; y <= 88; y++) g.set(x, y, z, y <= v ? "stone_bricks" : y == v + 1 && k > v ? "stone_brick_slab" : "air"); g.mark(x, z, G.BUILD); continue; } for (int y = 77; y <= 88; y++) g.set(x, y, z, G.AIR); if (!road(x, z)) g.mark(x, z, G.BUILD); if (!(x >= -124 && z >= 107)) g.set(x, 75, z, "stripped_birch_log[axis=x]"); g.set(x, 76, z, Q); d.add(x, z); g.set(x, Y, z, z == 109 ? Q : strip ? pave(l.near(x, z), DECK) : DECK); }
    }
    /** 白色立柱与斜撑，避开道路。 */
    static void piles() {
        for (double s = -11; s <= 12; s += 4.6) for (double o : new double[]{4.6, 7.8}) { int[] c = l.at(s, o); pile(c[0], c[1]); } for (int[] c : new int[][]{{-134, 105}, {-130, 107}, {-127, 108}, {-131, 105}, {-135, 102}, {-140, 95}, {-140, 92}}) pile(c[0], c[1]);
        for (double s = -8.7; s <= 9; s += 4.6) { int[] c = l.at(s, 6.2); if (!g.air(c[0], 75, c[1]) && g.air(c[0], 74, c[1])) g.set(c[0], 74, c[1], LAMP + "[hanging=true]"); }
    }
    static void pile(int x, int z) { if (road(x, z) || g.air(x, 75, z)) return; int y = g.hi(x, z); g.set(x, y + 1, z, TS); for (int q = y + 2; q <= 74; q++) g.set(x, q, z, Q); for (int[] e : D4) if (!g.air(x + e[0], 75, z + e[1]) && g.air(x + e[0], 74, z + e[1])) g.set(x + e[0], 74, z + e[1], "smooth_quartz_stairs[half=top,facing=" + (e[0] > 0 ? "west" : e[0] < 0 ? "east" : e[1] > 0 ? "north" : "south") + "]"); }

    /** 蓝白条纹帆布棚，纵向每两格换色。 */
    static void awning() {
        strip(l, -11.5, 11.5, 4.1, 8.8, (x, z, s, o) -> { if (Math.abs(x - TX) <= 3 && Math.abs(z - TZ) <= 3 || z > 109 || !l.clear(x, z)) return; String c = Math.floorMod((int) Math.floor((s + 100) / 2), 2) == 0 ? "white" : "light_blue"; double q = Math.abs(o - 6.4); g.set(x, q < .7 ? 82 : q < 1.6 ? 82 : 81, z, c + (q < .7 ? "_wool" : q < 1.6 ? "_wool_slab[type=bottom]" : "_wool_slab[type=top]")); });
        for (double s = -10.5; s <= 11; s += 4.3) { int[] c = l.at(s, 7.4); if (Math.abs(c[0] - TX) <= 3 && Math.abs(c[1] - TZ) <= 3 || c[0] == -135 || !d.has(c[0], c[1])) continue; g.set(c[0], 78, c[1], Q); for (int y = 79; y <= 81; y++) g.set(c[0], y, c[1], "birch_fence"); int[] b = l.at(s + 2.1, 6.4); if (g.air(b[0], 81, b[1]) && !g.air(b[0], 82, b[1])) g.set(b[0], 81, b[1], LAMP + "[hanging=true]"); }
    }

    // ---------- 救生塔钟楼 ----------
    static void tower() {
        Pen p = Pen.site(g, TX, Y, TZ, "south"); // 5×5，塔脚立在栈台上，屋内地面 y=5
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (!d.has(TX + a, TZ + b)) { d.add(TX + a, TZ + b); p.set(a, -2, b, "stripped_birch_log[axis=x]"); p.set(a, -1, b, Q); p.set(a, 0, b, DECK); }
        p.clear(-3, 1, -3, 3, 14, 3); for (int a = -2; a <= 2; a += 4) for (int b = -2; b <= 2; b += 4) { p.set(a, 1, b, Q); p.fill(a, 2, b, a, 4, b, "stripped_birch_log"); }
        p.fill(-3, 5, -3, 3, 5, 3, "birch_slab[type=top]"); p.fill(-2, 5, -2, 2, 5, 2, "birch_planks"); p.ring(-3, 6, -3, 3, 3, RAIL); p.walls(-2, 6, -2, 2, 10, 2, "white_concrete"); for (int y = 7; y <= 9; y += 2) p.ring(-2, y, -2, 2, 2, "light_blue_concrete"); p.fill(-2, 11, -2, 2, 11, 2, Q); p.stairRing(-3, 11, -3, 3, 3, "smooth_quartz", "top");
        for (int f = 0; f < 4; f++) { Pen q = p.turn(f); if (f % 2 == 0) { q.fill(-2, 6, 3, 2, 6, 3, "air"); q.fill(-2, 5, 3, 2, 5, 3, "air"); q.fill(-2, 5, 2, 2, 5, 2, BLUE); clock(q, 0, 8, 2); if (f == 0) title(q, 0, 5.5, 2, 3.4, "white", NAME[5]); } else { Kit.door(q, -1, 6, 2, 1, "birch", false); q.set(1, 7, 2, "glass_pane"); q.set(1, 7, 1, "ochre_froglight"); q.set(0, 9, 2, "white_concrete"); q.set(2, 6, 3, RAIL); q.set(1, 6, 3, "red_wool"); } }
        p.set(0, Kit.hip(p, -2, -2, 2, 2, 12, Kit.TEAL, 1, 9) + 1, 0, ROD); p.set(0, 4, 0, LAMP + "[hanging=true]");
        for (int s = -1; s <= 1; s += 2) { Txt.banner(p, 3, 8, s, "east", "white", "stripe_center:light_blue", "circle:red"); }
    }

    // ---------- 楼梯与陈设 ----------
    static void stairs() {
        // 东南梯：滨海大道与西岸南路口 → 站台，中途设休息平台
        for (int x = -128; x <= -118; x++) { boolean rest = x == -123 || x == -124; int y = x >= -122 ? -50 - x : rest ? 72 : -52 - x; for (int z = 107; z <= 109; z++) { g.mark(x, z, G.BUILD); for (int q = g.hi(x, z) - 1; q < y; q++) g.set(x, q, z, z == 109 && q % 3 == 0 ? "cut_sandstone" : TS); for (int q = y + 1; q <= (x <= -125 ? 81 : 75); q++) g.set(x, q, z, G.AIR); g.set(x, y, z, z == 109 || rest ? Q : "smooth_quartz_stairs[facing=west]"); } boolean post = Math.floorMod(x, 5) == 2; g.set(x, y + 1, 109, post ? Q : RAIL); if (post) g.set(x, y + 2, 109, LAMP); }
        for (int z = 107; z <= 109; z++) if (!road(-117, z)) grade(-117, z, 67, "stone_bricks"); for (int z = 107; z <= 108; z++) g.set(-129, Y, z, "smooth_quartz_stairs[facing=west]"); for (int z = 93; z <= 94; z++) g.set(-140, Y, z, "smooth_quartz_stairs[facing=east]");
        // 西梯：营地路 → 站台西端
        for (int x = -145; x <= -141; x++) for (int z = 92; z <= 95; z++) { int y = 217 + x; boolean side = z == 92 || z == 95; g.mark(x, z, G.BUILD); for (int q = Math.min(g.hi(x, z), y) - 1; q < y; q++) g.set(x, q, z, TS); for (int q = y + 1; q <= y + 6; q++) g.set(x, q, z, G.AIR); g.set(x, y, z, side ? Q : "smooth_quartz_stairs[facing=east]"); if (side) { boolean post = x == -145 || x == -141; g.set(x, y + 1, z, post ? Q : RAIL); if (post) g.set(x, y + 2, z, LAMP); } }
        for (int x = -147; x <= -146; x++) for (int z = 93; z <= 97; z++) if (!road(x, z)) { grade(x, z, 71, "~smooth_sandstone*3|cut_sandstone|stone_bricks"); g.mark(x, z, G.ROAD); }
    }
    static void furnish() {
        Pen a = Pen.site(g, -136, 0, 99, "east"); for (int s = -2; s <= 2; s += 4) a.set(s, 78, 0, Q); board(a, 0, 79, 0, 2, 5, -1, 0); chart(a, -1, 79, 1); Kit.bench(a, -1, 78, 0, 3, "south", "birch");
        Pen b = Pen.site(g, -121, 0, 109, "north"); for (int s = -2; s <= 2; s += 4) b.set(s, 78, 0, Q); board(b, 0, 79, 0, 2, 5, -1, 0); Kit.bench(b, -1, 78, 0, 3, "south", "birch");
        totem(new Pen(g, 0, 0, 0), -120, 68, 110, 5); guide(Pen.site(g, -134, Y, 107, "north"), 0, 1, 0, new String[]{"", "海湾酒店", "滨海大道"}, new String[]{"", "西岸南路", "河岸步道"}); guide(Pen.site(g, -147, 71, 92, "west"), 0, 1, 0, new String[]{"", "沙滩站", "环线 6 号站"}, new String[]{"", "森林营地路", "风车 · 射箭场"});
        for (int[] c : new int[][]{{-129, 106}, {-116, 108}}) if (d.has(c[0], c[1]) && g.air(c[0], 78, c[1])) { g.set(c[0], 78, c[1], "decorated_pot"); g.set(c[0], 79, c[1], "flowering_azalea_leaves"); }
    }
}
