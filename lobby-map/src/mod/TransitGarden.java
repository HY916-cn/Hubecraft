package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 4 号站：后花园站。白色玻璃穹顶凉亭居中，两翼藤架爬满花枝，轨道对面是沿坡脚铺开的玫瑰花台。 */
final class TransitGarden {
    static final int Y = 83, CX = 40, CZ = -121; static final String Q = "smooth_quartz", BEAM = "stripped_pale_oak_log[axis=x]", BLOOM = "~flowering_azalea_leaves*3|cherry_leaves*3|azalea_leaves*2", BED = "rose_bush|rose_bush|rose_bush|peony|peony|lilac";
    static Line l; static Pen w;

    static void build(Terrain t) {
        l = new Line(t, 40.5, -131.1, -1); w = new Pen(g, 0, 0, 0); ground(); rotunda(); for (int s = -1; s <= 1; s += 2) wing(s); beds(); slope(); signs();
        l.meta(3, 6.6, Y + 1, "站台在行进方向左侧，台面 y=83，长 29 格");
    }

    static void ground() {
        for (int x = 25; x <= 55; x++) for (int z = -128; z <= -117; z++) { double o = l.o(x, z); if (o <= 3.6 && z < -128) continue; for (int y = Y; y <= Y + 14; y++) if (o > 3.6 || y < Y + 7) g.set(x, y, z, G.AIR); if (z == -128) { g.set(x, 82, z, "stone_bricks"); continue; } g.mark(x, z, G.BUILD);
            if (z <= -121 || z == -120 && (x == 25 || x == 55)) { g.set(x, 82, z, "stone_bricks"); g.h[G.col(x, z)] = Y; g.set(x, Y, z, x == 25 || x == 55 ? "smooth_quartz_slab" : z == -127 ? Q : z == -126 ? LINE : tiles(x, z, "polished_diorite", "smooth_stone")); } else { g.set(x, 82, z, "grass_block"); g.mark(x, z, G.PLAZA); } }
    }

    // ---------- 穹顶凉亭 ----------
    static void rotunda() {
        for (int x = -5; x <= 5; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x, z); if (d > 4.7 || z < -4) continue; g.set(CX + x, 82, CZ + z, "stone_bricks"); if (z >= 0 || d < 4.4 && z > -4) g.set(CX + x, Y, CZ + z, d > 3.6 ? Q : d < 1.5 ? "polished_granite" : d < 2.4 ? Q : tiles(x + 20, z + 20, "polished_diorite", "smooth_stone")); }
        Pen p = new Pen(g, CX, Y, CZ); for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { boolean col = Math.abs(a * b) == 8 && b > -4; double d = Math.hypot(a, b); if (col) { p.set(a, 1, b, "chiseled_quartz_block"); p.fill(a, 2, b, a, 4, b, "quartz_pillar"); } if (d >= 3.5 && d <= 4.9) { p.set(a, 5, b, Q); if (!col) p.set(a, 4, b, Math.abs(a) == 3 && Math.abs(b) == 3 ? "pale_oak_fence" : "iron_bars"); } }
        p.stairRing(-5, 6, -5, 5, 5, "smooth_quartz", "top"); for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { double d = Math.hypot(a, b); p.set(a, 6, b, d > 5.35 ? "air" : d > 4.35 ? "smooth_quartz_slab[type=bottom]" : d > 3.4 ? Q : "air"); }
        Kit.dome(p, 0, 7, 0, 4.3, 4, "glass", CU, 4, 0); p.tube(0, 7, 7, 0, 3.4, 4.45, Q); p.set(0, 11, 0, Q); p.set(0, 12, 0, "gold_block"); p.set(0, 13, 0, ROD); Kit.chandelier(p, 0, 10, 0, 4, "pale_oak", 2);
        for (int s = -1; s <= 1; s += 2) { p.fill(3 * s, 1, 3, 3 * s, 1, 3, "grass_block"); p.set(3 * s, 2, 3, "flowering_azalea_leaves"); }
        for (int x = -2; x <= 2; x++) { g.set(CX + x, Y, CZ + 4, Q); g.set(CX + x, Y, CZ + 5, Q); g.set(CX + x, Y, CZ + 6, "smooth_quartz_slab"); } for (int x = -3; x <= 3; x++) g.set(CX + x, 82, CZ + 5, "smooth_stone"); for (int s = -1; s <= 1; s += 2) { g.set(CX + 3 * s, Y, CZ + 5, Q); g.set(CX + 3 * s, Y + 1, CZ + 5, LAMP); }
        // 南北两面的平直横梁挂站名牌，北面两柱之间敞开朝向轨道
        sign(Pen.site(g, CX, 0, CZ + 4, "south"), 0, 88, 1, 3); sign(Pen.site(g, CX, 0, CZ - 4, "north"), 0, 88, 1, 3);
    }

    // ---------- 藤架 ----------
    static void wing(int s) {
        for (int i = 5; i <= 12; i++) { int x = CX + s * i; for (int z : new int[]{-124, -120}) { g.set(x, 87, z, BEAM); if (i == 6 || i == 12) { g.set(x, Y + 1, z, Q); for (int y = 85; y <= 86; y++) g.set(x, y, z, "pale_oak_fence"); } } if (i % 2 == 0) for (int z = -125; z <= -119; z++) g.set(x, 88, z, "pale_oak_slab[type=bottom]"); for (int z = -124; z <= -119; z++) if (g.air(x, 88, z) && G.rnd(x, 88, z, 71) < .62) g.set(x, 88, z, BLOOM); if (G.rnd(x, 87, -120, 72) < .55) g.set(x, 87, -119, BLOOM); if ((s < 0 || i > 10) && G.rnd(x, 86, -120, 73) < .25) g.set(x, 86, -119, BLOOM); }
        for (int i = 6; i <= 10; i += 4) g.set(CX + s * i, 87, -122, LAMP + "[hanging=true]"); for (int z = -123; z <= -121; z++) g.set(CX + s * 12, 87, z, "stripped_pale_oak_log[axis=z]");
        // 藤架南排：两柱之间以木板为底，西翼为线路图，东翼为海岛地图；台面补到花台边，北侧三格留给横路
        for (int i = 5; i <= 14; i++) { g.set(CX + s * i, 82, -120, "stone_bricks"); g.set(CX + s * i, Y, -120, Q); } for (int i = 7; i <= 11; i++) { int x = CX + s * i; for (int y = 84; y <= (s < 0 ? 86 : 87); y++) g.set(x, y, -120, "pale_oak_planks"); for (int y = 85; y <= 87; y++) g.set(x, y, -119, G.AIR); } Board.at(g, CX + 9 * s + 2, 84, -121, "north", s < 0 ? "线路图" : "海岛地图", NAME[3], 5, s < 0 ? 3 : 4); Kit.bench(Pen.site(g, CX + 14 * s, Y, -121, "north"), 0, 1, 0, 1, "south", "pale_oak");
    }
    static void bed(int x, int z, String mix, double fill) { int h = g.hi(x, z); g.set(x, h, z, "grass_block"); g.mark(x, z, G.BUILD); if (G.rnd(x, 5, z, 74) > fill) { g.set(x, h + 1, z, "~pink_tulip|white_tulip|allium|oxeye_daisy"); return; } String[] k = mix.split("\\|"); String f = k[G.hash(x, h, z, 76) % k.length]; g.set(x, h + 1, z, f + "[half=lower]"); g.set(x, h + 2, z, f + "[half=upper]"); }
    static void beds() {
        for (int s = -1; s <= 1; s += 2) for (int i = 4; i <= 15; i++) { int x = CX + s * i; for (int z = -119; z <= -117; z++) { if (i == 4) { if (z > -119) g.set(x, 82, z, "smooth_stone"); continue; } if (z == -117 || i == 15) { boolean post = z == -117 && i % 5 == 0 || z == -119; g.set(x, Y, z, post ? Q : "~azalea_leaves*3|flowering_azalea_leaves*2"); if (post) g.set(x, Y + 1, z, LAMP); continue; } bed(x, z, BED, .7); } }
    }
    /** 轨道北侧坡脚的玫瑰花台。 */
    static void slope() {
        for (int x = 27; x <= 53; x++) { boolean post = Math.floorMod(x - 40, 6) == 3; g.set(x, 82, -137, "stone_bricks"); g.set(x, 83, -137, post ? Q : "cut_sandstone"); g.set(x, 84, -137, post ? LAMP : "air"); g.mark(x, -137, G.BUILD); for (int z = -140; z <= -138; z++) { int y = z == -138 ? 83 : 84, h = g.hi(x, z); for (int q = y + 1; q <= h + 2; q++) g.set(x, q, z, G.AIR); for (int q = Math.min(h, 82); q < y; q++) g.set(x, q, z, "dirt"); g.h[G.col(x, z)] = y; bed(x, z, z == -138 ? "rose_bush|rose_bush|peony" : "rose_bush|lilac|lilac|peony", Math.abs(x - CX) < 2 ? 0 : .85); } }
    }
    /** 站钟立在轨道对面花台正中的低矮花丛后，正对凉亭。 */
    static void signs() {
        Pen c = Pen.site(g, CX, Y + 1, -140, "south"); c.set(0, 0, 0, Q); c.fill(0, 1, 0, 0, 2, 0, "quartz_pillar"); clock(c, 0, 5, 0); c.set(0, 8, 0, CU + "_slab[type=bottom]"); for (int s = -1; s <= 1; s += 2) c.set(s, 2, 0, "smooth_quartz_stairs[half=top,facing=" + (s < 0 ? "east" : "west") + "]");
    }
}
