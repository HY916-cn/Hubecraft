package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 4 号站：后花园站。白色玻璃穹顶凉亭居中，两翼藤架爬满花枝，轨道对面是沿坡脚铺开的玫瑰花台。 */
final class TransitGarden {
    static final int Y = 83, CX = 40, CZ = -121; static final String Q = "smooth_quartz", BEAM = "stripped_pale_oak_log[axis=x]", BLOOM = "~flowering_azalea_leaves*3|cherry_leaves*3|azalea_leaves*2", BED = "rose_bush|rose_bush|rose_bush|peony|peony|lilac";
    static Line l; static Pen w;

    static void build(Terrain t) {
        l = new Line(t, 40, -131.1, -1); w = new Pen(g, 0, 0, 0); ground(); rotunda(); for (int s = -1; s <= 1; s += 2) wing(s); beds(); slope(); signs();
        l.meta(3, 6.6, Y + 1, "站台在行进方向左侧，台面 y=83，长 29 格");
    }

    static void ground() {
        for (int x = 25; x <= 55; x++) for (int z = -128; z <= -117; z++) { double o = l.o(x, z); if (o <= 3.6 && z < -128) continue; for (int y = Y; y <= Y + 14; y++) if (o > 3.6 || y < Y + 7) g.set(x, y, z, G.AIR); if (z == -128) { g.set(x, 82, z, "stone_bricks"); continue; } g.mark(x, z, G.BUILD);
            if (z <= -122 || z == -121 && (x == 25 || x == 55)) { g.set(x, 82, z, "stone_bricks"); g.h[G.col(x, z)] = Y; g.set(x, Y, z, x == 25 || x == 55 ? "smooth_quartz_slab" : z == -127 ? Q : z == -126 ? LINE : tiles(x, z, "polished_diorite", "smooth_stone")); } else { g.set(x, 82, z, "grass_block"); g.mark(x, z, G.PLAZA); } }
    }

    // ---------- 穹顶凉亭 ----------
    static void rotunda() {
        for (int x = -5; x <= 5; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x, z); if (d > 4.7 || z < -4) continue; g.set(CX + x, 82, CZ + z, "stone_bricks"); if (z >= 0 || d < 4.4 && z > -4) g.set(CX + x, Y, CZ + z, d > 3.6 ? Q : d < 1.5 ? "polished_granite" : d < 2.4 ? Q : tiles(x + 20, z + 20, "polished_diorite", "smooth_stone")); }
        Pen p = new Pen(g, CX, Y, CZ); for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { boolean col = Math.abs(a * b) == 8; double d = Math.hypot(a, b); if (col) { p.set(a, 1, b, "chiseled_quartz_block"); p.fill(a, 2, b, a, 4, b, "quartz_pillar"); } if (d >= 3.5 && d <= 4.9) { p.set(a, 5, b, Q); if (!col) p.set(a, 4, b, Math.abs(a) == 3 && Math.abs(b) == 3 ? "pale_oak_fence" : "iron_bars"); } }
        p.stairRing(-5, 6, -5, 5, 5, "smooth_quartz", "top"); for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { double d = Math.hypot(a, b); p.set(a, 6, b, d > 5.35 ? "air" : d > 4.35 ? "smooth_quartz_slab[type=bottom]" : d > 3.4 ? Q : "air"); }
        Kit.dome(p, 0, 7, 0, 4.3, 4, "glass", CU, 4, 0); p.tube(0, 7, 7, 0, 3.4, 4.45, Q); p.set(0, 11, 0, Q); p.set(0, 12, 0, "gold_block"); p.set(0, 13, 0, ROD); Kit.chandelier(p, 0, 10, 0, 4, "pale_oak", 2);
        for (int s = -1; s <= 1; s += 2) { p.fill(3 * s, 1, 3, 3 * s, 1, 3, "grass_block"); p.set(3 * s, 2, 3, "flowering_azalea_leaves"); }
        for (int x = -2; x <= 2; x++) { g.set(CX + x, Y, CZ + 4, Q); } for (int x = -3; x <= 3; x++) for (int z = CZ + 5; z <= -116; z++) g.set(CX + x, 82, z, "smooth_stone"); for (int x = -2; x <= 2; x++) g.set(CX + x, Y, CZ + 5, "smooth_quartz_slab"); for (int s = -1; s <= 1; s += 2) { g.set(CX + 3 * s, Y, CZ + 5, Q); g.set(CX + 3 * s, Y + 1, CZ + 5, LAMP); }
    }

    // ---------- 藤架 ----------
    static void wing(int s) {
        for (int i = 5; i <= 12; i++) { int x = CX + s * i; for (int z : new int[]{-124, -121}) { g.set(x, 87, z, BEAM); if (i % 5 == 1 || i == 12) { g.set(x, Y + 1, z, Q); for (int y = 85; y <= 86; y++) g.set(x, y, z, "pale_oak_fence"); } } if (i % 2 == 0) for (int z = -125; z <= -120; z++) g.set(x, 88, z, "pale_oak_slab[type=bottom]"); for (int z = -124; z <= -120; z++) if (g.air(x, 88, z) && G.rnd(x, 88, z, 71) < .62) g.set(x, 88, z, BLOOM); if (G.rnd(x, 87, -120, 72) < .55) g.set(x, 87, -120, BLOOM); if (G.rnd(x, 86, -120, 73) < .25) g.set(x, 86, -120, BLOOM); }
        for (int i : new int[]{6, 11}) { int x = CX + s * i; g.set(x, Y, -121, "stone_bricks"); g.set(x, Y + 1, -121, Q); g.set(x, 86, -123, LAMP + "[hanging=true]"); g.set(x, 87, -123, "pale_oak_slab[type=bottom]"); }
        g.set(CX + s * 12, 87, -122, "stripped_pale_oak_log[axis=z]"); g.set(CX + s * 12, 87, -123, "stripped_pale_oak_log[axis=z]");
        // 藤架下：站名牌与长椅，台面补到花台边
        for (int i = 5; i <= 14; i++) { g.set(CX + s * i, 82, -121, "stone_bricks"); g.set(CX + s * i, Y, -121, Q); } Pen b = Pen.site(g, CX + (s < 0 ? -9 : 8), 0, -121, "north"); board(b, 0, 85, 0, 2, 3, 1, s > 0 ? -1 : 0); if (s > 0) chart(b, 1, 85, 1); for (int a = -2; a <= 2; a++) b.set(a, 87, 0, BEAM); Kit.bench(b, -1, 84, 0, 3, "south", "pale_oak");
    }
    static void bed(int x, int z, String mix, double fill) { int h = g.hi(x, z); g.set(x, h, z, "grass_block"); g.mark(x, z, G.BUILD); if (G.rnd(x, 5, z, 74) > fill) { g.set(x, h + 1, z, "~pink_tulip|white_tulip|allium|oxeye_daisy"); return; } String[] k = mix.split("\\|"); String f = k[G.hash(x, h, z, 76) % k.length]; g.set(x, h + 1, z, f + "[half=lower]"); g.set(x, h + 2, z, f + "[half=upper]"); }
    static void beds() {
        for (int s = -1; s <= 1; s += 2) for (int i = 4; i <= 15; i++) { int x = CX + s * i; for (int z = -120; z <= -117; z++) { if (i == 4 && z > -119 || i == 5 && z == -120) { g.set(x, 82, z, "smooth_stone"); continue; } if (z == -117 || i == 15) { boolean post = z == -117 && i % 5 == 0 || z == -120; g.set(x, Y, z, post ? Q : "~azalea_leaves*3|flowering_azalea_leaves*2"); if (post) g.set(x, Y + 1, z, LAMP); continue; } bed(x, z, BED, .7); } }
    }
    /** 轨道北侧坡脚的玫瑰花台。 */
    static void slope() {
        for (int x = 27; x <= 53; x++) { boolean post = Math.floorMod(x - 40, 6) == 0; g.set(x, 82, -137, "stone_bricks"); g.set(x, 83, -137, post ? Q : "cut_sandstone"); g.set(x, 84, -137, post ? LAMP : "air"); g.mark(x, -137, G.BUILD); for (int z = -140; z <= -138; z++) { int y = z == -138 ? 83 : 84, h = g.hi(x, z); for (int q = y + 1; q <= h + 2; q++) g.set(x, q, z, G.AIR); for (int q = Math.min(h, 82); q < y; q++) g.set(x, q, z, "dirt"); g.h[G.col(x, z)] = y; bed(x, z, z == -138 ? "rose_bush|rose_bush|peony" : "rose_bush|lilac|lilac|peony", .85); } }
    }
    static void signs() {
        // 双面立钟与站号柱
        Pen c = Pen.site(g, 27, Y, -123, "east"); c.set(0, 1, 0, Q); c.set(0, 2, 0, "quartz_pillar"); c.set(0, 3, 0, "quartz_pillar"); clock(c, 0, 6, 0); clock(c.turn(2), 0, 6, 0); c.set(0, 9, 0, CU + "_slab[type=bottom]"); for (int s = -1; s <= 1; s += 2) c.set(s, 3, 0, "smooth_quartz_stairs[half=top,facing=" + (s < 0 ? "east" : "west") + "]");
        totem(w, 53, Y + 1, -123, 3); guide(Pen.site(g, 45, Y, -122, "north"), 0, 1, 0, new String[]{"", "主楼后院", "玫瑰园"}, new String[]{"", "静水园", "节庆草坪"});
    }
}
