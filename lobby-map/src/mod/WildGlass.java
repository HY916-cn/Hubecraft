package mod;

import lobby.*;

/** 植物温室：砖基铜骨的维多利亚玻璃屋，中央八角穹顶下是睡莲池，两翼为蕨园。 */
final class WildGlass {
    static final int CX = -108, CZ = -86, Y = 84; static final String CU = "waxed_oxidized_cut_copper", WH = "smooth_quartz", FLOOR = "~stone_bricks*3|polished_andesite*2|mossy_stone_bricks", SOIL = "~moss_block*4|rooted_dirt|podzol";
    static int arc(int z) { return new int[]{4, 4, 4, 3, 2}[Math.min(4, Math.abs(z))]; }

    static void build(G g, Terrain t) {
        new WildLand(g, t, CX - 24, CZ - 20, CX + 22, CZ + 20).level(WildLand.rect(CX - 11, CZ - 8, CX + 11, CZ + 8, 4), Y, .8, .8).apply();
        WildKit.path(g, t, 3.4, WildKit.LANE, new double[]{-122.5, -85.5, 85.5}, new double[]{-121.2, -85.5, 85.2}, new double[]{-120.4, -85.5, 85}, new double[]{-118.6, -85.5, 85}); for (int x = -121; x <= -119; x++) for (int z = -88; z <= -85; z++) { double h = z == -88 || x == -121 && z <= -86 ? 85.5 : 85; if ((g.occ(x, z) & G.ROAD) != 0 && g.h(x, z) > h) WildKit.lay(g, x, z, h, WildKit.LANE.full(), WildKit.LANE.slab()); } Pen p = WildKit.world(g).at(CX, Y, CZ); for (int x = -10; x <= 10; x++) for (int z = -7; z <= 7; z++) if (body(x, z) || (g.occ(p.wx(x, z), p.wz(x, z)) & G.ROAD) == 0) p.clear(x, 1, z, x, 18, z); shell(p); inside(p); outside(g, p); bank(g);
        Meta.add("poi", "植物温室", CX - 6 + .5, Y + 1, CZ + .5, -90, "穹顶睡莲池与蕨园");
    }
    static boolean body(int x, int z) { return WildWind.oct(x, z, 6, 8) || Math.abs(x) <= 10 && Math.abs(z) <= 4; }
    static void shell(Pen p) {
        for (int x = -10; x <= 10; x++) for (int z = -6; z <= 6; z++) { if (!body(x, z)) continue; boolean oct = WildWind.oct(x, z, 6, 8), e = !body(x + 1, z) || !body(x - 1, z) || !body(x, z + 1) || !body(x, z - 1); p.fill(x, -2, z, x, -1, z, "stone_bricks"); p.set(x, 0, z, FLOOR); p.mark(x, z, G.BUILD); int m = Math.abs(x), n = Math.abs(z); boolean col = m == 6 && n == 4 || m == 10 && n == 4 || n == 4 && m == 8 || m == 2 && n == 6 || m == 4 && n == 5 || m == 10 && n == 2;
            if (e) { int top = oct || m == 6 && n == 4 ? 6 : 3; p.set(x, 1, z, col ? "chiseled_stone_bricks" : "bricks*4|granite"); for (int y = 2; y <= top; y++) p.set(x, y, z, col ? WH : "glass_pane"); if (oct || m == 6) p.set(x, 7, z, WH); }
        }
        // 两翼拱顶
        for (int s : new int[]{-1, 1}) for (int m = 6; m <= 10; m++) for (int z = -4; z <= 4; z++) { int x = m * s, hy = 3 + arc(z) + 1, lo = Math.abs(z) == 4 ? 4 : 3 + arc(Math.abs(z) + 1) + 1; if (WildWind.oct(x, z, 5, 7)) continue; for (int y = Math.min(lo + (Math.abs(z) == 4 ? 0 : 1), hy); y <= hy; y++) if (m > 6 || y <= 6) p.set(x, y, z, m == 10 || z == 0 && y == hy ? WH : "glass"); if (m == 10) for (int y = 4; y < hy; y++) p.set(x, y, z, y == 4 || Math.abs(z) == 2 ? WH : "glass_pane"); }
        for (int s : new int[]{-1, 1}) { p.set(10 * s, 9, 0, "waxed_oxidized_lightning_rod"); if (s > 0) for (int z = -4; z <= 4; z++) p.setIfAir(11, 4, z, CU + "_stairs[facing=west,half=top]"); }
        // 中央八角厅：檐圈、穹顶与采光亭
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { boolean in = WildWind.oct(x, z, 6, 8); if (!in && WildWind.oct(x, z, 7, 9) && p.air(x, 7, z)) p.set(x, 7, z, "waxed_oxidized_cut_copper_slab[type=top]"); if (WildWind.edge(x, z, 6, 8)) p.set(x, 8, z, CU + "_slab"); }
        Kit.dome(p, 0, 7, 0, 5.6, 6.2, "glass", WH, 4, 1.4); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { boolean c = x * z != 0; if (x == 0 && z == 0) continue; p.set(x, 13, z, CU); p.fill(x, 14, z, x, 15, z, c ? "waxed_oxidized_copper_bars" : "glass_pane"); p.set(x, 16, z, CU + (c ? "_slab" : "_stairs[facing=" + (x > 0 ? "west" : x < 0 ? "east" : z > 0 ? "north" : "south") + "]")); } p.set(0, 16, 0, CU); p.set(0, 17, 0, "waxed_oxidized_cut_copper_slab"); p.set(0, 18, 0, "waxed_oxidized_lightning_rod"); p.set(0, 15, 0, "waxed_oxidized_copper_lantern[hanging=true]"); p.set(0, 17, 0, CU);
        // 西门：三格拱门，门槛与路面相平，门内一级半阶落到室内地坪；门上为整块山墙
        p.clear(-10, 1, -1, -9, 4, 1); for (int z : new int[]{-2, 2}) { p.fill(-10, 1, z, -10, 3, z, WH); p.set(-10, 4, z, "ochre_froglight"); } for (int z = -1; z <= 1; z++) { p.set(-10, 1, z, "polished_andesite"); p.set(-9, 1, z, "polished_andesite_slab"); } p.fill(-10, 5, -3, -10, 7, 3, WH); Board.at(p.g, -119, 89, -87, "west", "圆章", "植物温室", 3, 3); p.set(-10, 4, -1, CU + "_stairs[facing=north,half=top]"); p.set(-10, 4, 1, CU + "_stairs[facing=south,half=top]");
    }
    static void inside(Pen p) {
        // 睡莲池与小岛
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double d = Math.hypot(x, z); if (d < 2.9) { p.set(x, 0, z, "water"); p.set(x, -1, z, d < 1.2 ? "moss_block" : "~gravel|clay|sand"); p.set(x, -2, z, "stone_bricks"); if (d > 1.2 && G.rnd(x, 1, z, 461) < .42) p.set(x, 1, z, "lily_pad"); } else if (d < 3.7) p.set(x, 0, z, "bricks"); } p.set(0, 0, 0, "moss_block"); for (int[] d : WildKit.D4) p.set(d[0], 0, d[1], "mossy_cobblestone"); p.set(1, 1, 0, "fern"); p.set(1, 0, 0, "moss_block"); p.set(-1, 0, 0, "moss_block"); p.set(-1, 1, 0, "azalea"); p.set(0, 0, 1, "moss_block"); p.set(0, 1, 1, "big_dripleaf[facing=south]"); p.set(0, 0, -1, "moss_block"); p.set(0, 1, -1, "fern"); p.set(2, 1, 1, "lily_pad"); p.set(-2, 1, -1, "lily_pad");
        for (int y = 1; y <= 7; y++) p.set(0, y, 0, y % 2 == 0 ? "stripped_jungle_wood" : "jungle_wood"); p.set(0, 8, 0, "jungle_leaves"); p.set(0, 9, 0, "jungle_leaves"); for (int[] d : WildKit.D4) { p.set(d[0], 8, d[1], "jungle_leaves"); p.set(2 * d[0], 8, 2 * d[1], "jungle_leaves"); p.set(3 * d[0], 7, 3 * d[1], "jungle_leaves"); } for (int x : new int[]{-1, 1}) for (int z : new int[]{-1, 1}) { p.set(x, 8, z, "jungle_leaves"); p.set(2 * x, 7, 2 * z, "jungle_leaves"); }
        // 八角厅花坛
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { int m = Math.abs(x), n = Math.abs(z); if (!WildWind.oct(x, z, 5, 7) || n < 3 || Math.hypot(x, z) < 4.6) continue; boolean front = Math.hypot(x, z - Integer.signum(z)) < 4.6; p.set(x, 0, z, SOIL); p.set(x, 1, z, front ? "mossy_stone_brick_slab|brick_slab" : "moss_block"); if (!front) plant(p, x, 2, z); }
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) { int s = Integer.signum(x), k = Integer.signum(z); p.fill(x, 9, z, x, 10, z, "iron_chain"); p.set(x, 8, z, "moss_block"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) p.setIfAir(x + d[0], 8, z + d[1], "spruce_trapdoor[facing=" + (d[0] > 0 ? "east" : d[0] < 0 ? "west" : d[1] > 0 ? "south" : "north") + ",open=true]"); int len = 2 + G.hash(x, 3, z, 462) % 2; for (int i = 1; i <= len; i++) p.set(x, 8 - i, z, (i == len ? "cave_vines" : "cave_vines_plant") + "[berries=" + (i % 2 == 1) + "]"); }
        // 两翼：中央步道与两侧种植床
        for (int s : new int[]{-1, 1}) for (int m = 6; m <= 9; m++) for (int n = 2; n <= 3; n++) for (int k : new int[]{-1, 1}) { int x = m * s, z = n * k; p.set(x, 0, z, n == 2 && m % 3 == 0 ? "mossy_stone_bricks" : SOIL); if (n == 3 || m % 3 != 0) plant(p, x, 1, z); } for (int s : new int[]{-1, 1}) { p.set(8 * s, 6, 0, "iron_chain"); p.set(8 * s, 5, 0, "waxed_oxidized_copper_lantern[hanging=true]"); for (int z : new int[]{-3, 3}) { p.set(8 * s, 5, z, "vine[" + (z < 0 ? "north" : "south") + "=true]"); p.set(8 * s, 4, z, "vine[" + (z < 0 ? "north" : "south") + "=true]"); p.set(8 * s, 3, z, "vine[" + (z < 0 ? "north" : "south") + "=true]"); } }
        for (int z = -1; z <= 1; z++) p.set(9, 1, z, "jungle_stairs[facing=east]"); p.set(9, 1, -2, "decorated_pot"); p.set(9, 1, 2, "decorated_pot"); p.set(9, 2, -2, "air"); p.set(9, 2, 2, "air");
    }
    static void plant(Pen p, int x, int y, int z) {
        int k = G.hash(p.wx(x, z), 7, p.wz(x, z), 463) % 12; if (!p.air(x, y, z)) return;
        switch (k) { case 0, 1 -> { p.set(x, y, z, "large_fern"); p.set(x, y + 1, z, "large_fern[half=upper]"); } case 2, 3 -> p.set(x, y, z, "fern"); case 4 -> p.set(x, y, z, "flowering_azalea"); case 5 -> p.set(x, y, z, "azalea"); case 6 -> { p.set(x, y, z, "big_dripleaf_stem[facing=" + (z > 0 ? "north" : "south") + "]"); p.set(x, y + 1, z, "big_dripleaf[facing=" + (z > 0 ? "north" : "south") + "]"); } case 7 -> { p.set(x, y, z, "jungle_leaves"); p.set(x, y + 1, z, "jungle_leaves"); } case 8 -> p.set(x, y, z, "flowering_azalea_leaves"); case 9 -> p.set(x, y, z, "blue_orchid"); case 10 -> p.set(x, y, z, "pink_tulip"); default -> p.set(x, y, z, "firefly_bush"); }
    }
    static void outside(G g, Pen p) {
        for (int x = -10; x <= 10; x++) for (int z = -8; z <= 8; z++) { if (body(x, z) || (p.g.occ(p.wx(x, z), p.wz(x, z)) & G.ROAD) != 0) continue; int n = Math.abs(z), m = Math.abs(x); boolean hedge = n == 8 || m == 10 && n > 5; if (m >= 6 && n >= 5 || hedge) { p.set(x, 0, z, "grass_block"); p.mark(x, z, G.KEEP); if (hedge) p.set(x, 1, z, "~azalea_leaves*4|flowering_azalea_leaves*2|oak_leaves"); else { int k = G.hash(x, 1, z, 464) % 6; if (k < 2) { String f = k == 0 ? "peony" : "lilac"; p.set(x, 1, z, f); p.set(x, 2, z, f + "[half=upper]"); } else p.set(x, 1, z, new String[]{"allium", "oxeye_daisy", "pink_tulip", "azure_bluet"}[k - 2]); } } else { p.set(x, 0, z, "~gravel*2|andesite|cobblestone"); p.mark(x, z, G.KEEP); } }
    }
    /** 路缘与庭院的高差：石砌挡墙砌到路面，墙头种绿篱兼作护栏。 */
    static void bank(G g) {
        for (int x = -122; x <= -108; x++) for (int z = -100; z <= -82; z++) { if ((g.occ(x, z) & (G.ROAD | G.BUILD | G.RAIL)) != 0) continue; double top = -1; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if ((g.occ(x + a, z + b) & (G.ROAD | G.BUILD)) == G.ROAD) top = Math.max(top, g.h(x + a, z + b)); int hy = g.hi(x, z), y = (int) Math.ceil(top - .01); if (top < 0 || top - hy < 1) continue; for (int k = hy + 1; k <= y + 4; k++) g.set(x, k, z, G.AIR); for (int k = hy - 1; k <= y; k++) g.set(x, k, z, Mix.of("~stone_bricks*4|mossy_stone_bricks*2|andesite").at(x, k, z)); g.set(x, y + 1, z, Mix.of("~azalea_leaves*4|flowering_azalea_leaves*2|oak_leaves").at(x, y + 1, z)); g.h[G.col(x, z)] = y; g.mark(x, z, G.KEEP); }
    }
}
