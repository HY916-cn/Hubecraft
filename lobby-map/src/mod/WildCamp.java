package mod;

import lobby.*;

/** 森林营地：三顶帐篷环绕营火，旁有木屋、吊床与崖上瞭望台。 */
final class WildCamp {
    static final int CX = -206, CZ = -26, Y = 91; static final String GROUND = "~podzol*3|grass_block*3|moss_block";

    static void build(G g, Terrain t) {
        Pen w = WildKit.world(g); new WildLand(g, t, -232, -50, -182, -2).level(WildLand.rect(-204, -39, -196, -32, 2), Y, .8, .8).apply();
        for (int x = -223; x <= -189; x++) for (int z = -43; z <= -9; z++) { double d = Math.hypot(x - CX, z - CZ) + .7 * G.noise(x * .3, z * .3, 451); if (g.hi(x, z) != Y || d > 17.5 || (g.occ(x, z) & G.ROAD) != 0) continue; boolean worn = d < RING; w.set(x, Y, z, worn ? "packed_mud" : GROUND); g.mark(x, z, G.PAD); double q = G.rnd(x, 1, z, 452); if (!worn && g.air(x, Y + 1, z) && d > 7.5) { if (q < .1) w.set(x, Y + 1, z, "fern"); else if (q < .2) w.set(x, Y + 1, z, "leaf_litter[segment_amount=" + (1 + G.hash(x, 2, z, 453) % 4) + "]"); else if (q < .25) w.set(x, Y + 1, z, "short_grass"); else if (q < .262) w.set(x, Y + 1, z, "brown_mushroom"); } }
        WildKit.path(g, t, 2.8, WildKit.TRAIL, new double[]{-185.2, -13.6, 87.1}, new double[]{-188.4, -15.8, 88.7}, new double[]{-192.4, -17.7, 90.6}, new double[]{-195, -18, 91}, new double[]{-201.6, -21.6, 91});
        lane(g, -208.5, -29, -210.5, -31, -214, -31.2, -217.5, -32.6, -221.4, -33); lane(g, -202, -28.6, -200, -30.6, -199, -32.4); lane(g, -211.6, -25.6, -215.4, -24.5); lane(g, -207.8, -20.4, -209.4, -17.6); // 通往瞭望台木阶、木屋与各帐
        for (int x = CX - 6; x <= CX + 6; x++) for (int z = CZ - 6; z <= CZ + 6; z++) if (Math.hypot(x - CX, z - CZ) < RING - .3 && g.hi(x, z) == Y && (g.occ(x, z) & G.BUILD) == 0) w.set(x, Y, z, "packed_mud");
        gate(w); fire(w); tent(Pen.site(g, -211, Y, -33, "south"), "orange", "white"); tent(Pen.site(g, -216, Y, -25, "east"), "light_blue", "white"); tent(Pen.site(g, -210, Y, -17, "north"), "yellow", "white"); cabin(Pen.site(g, -200, Y, -33, "south")); hammock(w); lookout(g, w); trees(g);
    }
    static final double RING = 6.4;
    /** 营火圈向外的平地小径：两三格宽，与营火圈同铺压实泥。 */
    static void lane(G g, double... p) {
        double[][] q = new double[p.length / 2][]; for (int i = 0; i < q.length; i++) q[i] = new double[]{p[2 * i], p[2 * i + 1]}; Spline s = new Spline(q, false);
        for (int x = -223; x <= -196; x++) for (int z = -36; z <= -16; z++) { double d = Falls.near(s, x, z); if (d > 1.3 || g.hi(x, z) != Y || Math.hypot(x - CX, z - CZ) < RING - .6 || (g.occ(x, z) & (G.BUILD | G.ROAD)) != 0) continue; WildKit.lay(g, x, z, Y, "packed_mud", ""); g.mark(x, z, G.ROAD); }
    }
    /** 营门：两根原木柱托一道横梁，正对小径，梁正中两面各挂一枚圆章，两端悬灯。 */
    static void gate(Pen w) {
        for (int z : new int[]{-21, -15}) { w.set(-195, Y + 1, z, "mossy_cobblestone"); w.fill(-195, Y + 2, z, -195, Y + 3, z, "stripped_spruce_log"); w.mark(-195, z, G.KEEP); } for (int z = -22; z <= -14; z++) w.set(-195, Y + 4, z, "stripped_spruce_log[axis=z]"); for (int z : new int[]{-22, -14}) w.set(-195, Y + 3, z, "lantern[hanging=true]"); Board.wall(w, -194, -20, -194, -16, Y + 3, "east", "圆章", "森林营地", 3, 3); Board.wall(w, -196, -20, -196, -16, Y + 3, "west", "圆章", "森林营地", 3, 3); WildKit.post(w, -189, w.g.hi(-189, -13) + 1, -13, 3, "north");
    }
    static void fire(Pen w) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double d = Math.hypot(x, z); if (d > 2.4) continue; w.set(CX + x, Y, CZ + z, "~cobblestone*3|andesite*2|mossy_cobblestone"); if (d > .9 && d < 1.6) w.set(CX + x, Y + 1, CZ + z, "cobblestone_slab*2|andesite_slab|mossy_cobblestone_slab"); } w.set(CX, Y, CZ, "hay_block"); w.set(CX, Y + 1, CZ, "campfire[lit=true,signal_fire=true]");
        for (int k : new int[]{-1, 1}) { for (int i = -1; i <= 1; i++) { w.set(CX + i, Y + 1, CZ + 4 * k, "stripped_spruce_log[axis=x]"); w.set(CX + 4 * k, Y + 1, CZ + i, "stripped_oak_log[axis=z]"); } w.set(CX + 2 * k, Y + 1, CZ - 4, "spruce_log"); w.set(CX + 2 * k, Y + 1, CZ + 4, "spruce_log"); } w.set(CX - 2, Y + 2, CZ - 4, "lantern"); w.set(CX + 2, Y + 2, CZ + 4, "lantern");
        WildKit.logs(w, CX + 7, Y + 1, CZ + 1, 3, 2); Meta.add("poi", "森林营地", CX + 2.5, Y + 1, CZ + 2.5, 135, "帐篷、营火与瞭望台");
    }
    /** A 形帐篷：宽 7 深 6，条纹布面，正面敞开。 */
    static void tent(Pen p, String a, String b) {
        p.markRect(-3, -5, 3, 0, G.BUILD); p.clear(-3, 1, -6, 3, 6, 1); for (int x = -2; x <= 2; x++) for (int z = -5; z <= 0; z++) p.set(x, 0, z, "spruce_planks");
        for (int z = 0; z >= -5; z--) { String c = z % 2 == 0 ? a : b; for (int i = 0; i < 3; i++) { p.set(-3 + i, 1 + i, z, c + "_wool_stairs[facing=east]"); p.set(3 - i, 1 + i, z, c + "_wool_stairs[facing=west]"); } if (z == -5) { p.fill(-2, 1, z, 2, 1, z, c + "_wool"); p.fill(-1, 2, z, 1, 2, z, c + "_wool"); p.set(0, 3, z, c + "_wool"); } } for (int z = -6; z <= 1; z++) p.set(0, 4, z, "stripped_spruce_log[axis=z]"); p.set(-2, 1, 0, a + "_wool"); p.set(2, 1, 0, a + "_wool");
        for (int k : new int[]{-1, 1}) { p.set(2 * k, 1, -4, "white_wool_slab"); p.set(2 * k, 1, -3, a + "_wool_slab"); p.set(2 * k, 1, -2, a + "_wool_slab"); p.set(k, 1, -3, a + "_carpet"); } p.set(0, 1, -4, "barrel[facing=up]"); p.set(0, 2, -4, "lantern"); p.set(0, 1, -2, b + "_carpet"); p.set(0, 1, -3, b + "_carpet"); p.set(0, 1, -1, b + "_carpet");
    }
    static void cabin(Pen p) {
        p.markRect(-5, -6, 4, 1, G.BUILD); p.clear(-6, 1, -7, 5, 9, 1); p.fill(-4, -1, -5, 3, -1, 0, WildKit.RUBBLE); p.fill(-4, 0, -5, 3, 0, 0, "spruce_planks"); p.walls(-4, 1, -5, 3, 1, 0, WildKit.RUBBLE); for (int y = 2; y <= 3; y++) { for (int x = -4; x <= 3; x++) for (int z : new int[]{-5, 0}) p.set(x, y, z, "spruce_log[axis=x]"); for (int z = -5; z <= 0; z++) for (int x : new int[]{-4, 3}) p.set(x, y, z, "spruce_log[axis=z]"); } for (int x : new int[]{-4, 3}) for (int z : new int[]{-5, 0}) p.fill(x, 1, z, x, 3, z, "stripped_spruce_log");
        WildKit.thatch(p, -4, -5, 3, 0, 4, new Kit.Tile("dark_oak*3|spruce*2"), true, 1, 0, "stripped_spruce_wood", null); Kit.door(p, -1, 1, 0, 2, "spruce", false); for (int x : new int[]{-3, 2}) { p.set(x, 2, 0, "glass_pane"); p.set(x, 1, -1, "barrel[facing=up]"); p.set(x, 2, -1, "lantern"); } p.fill(-4, 2, -3, -4, 2, -2, "glass_pane"); // 双开门居中常闭，两侧窗内各一盏灯
        // 屋内：西窗里看得见的上下铺，以及壁炉烟囱
        p.set(-3, 1, -4, "white_wool_slab"); p.set(-3, 1, -3, "green_wool_slab"); p.set(-3, 3, -4, "white_wool_slab"); p.set(-3, 3, -3, "green_wool_slab"); p.set(-3, 2, -4, "spruce_trapdoor[half=top,facing=south]"); p.set(-3, 2, -3, "spruce_trapdoor[half=top,facing=south]"); p.fill(2, 1, -4, 2, 6, -4, "cobblestone*2|mossy_cobblestone|andesite"); Kit.chimney(p, 2, 7, -4, 1, "cobblestone"); WildKit.logs(p, 4, 1, -4, 1, 2); WildKit.logs(p, 4, 1, -3, 1, 2); p.set(4, 1, -2, "oak_log[axis=z]");
    }
    static void hammock(Pen w) { int z = -14; for (int x : new int[]{-203, -198}) { w.fill(x, Y + 1, z, x, Y + 4, z, "spruce_log"); w.mark(x, z, G.KEEP); } w.set(-203, Y + 5, z, "lantern"); String[] c = {"red", "white", "white", "red"}; for (int i = 0; i < 4; i++) { w.set(-202 + i, Y + 2, z, c[i] + "_wool_slab[type=" + (i == 0 || i == 3 ? "top" : "bottom") + "]"); w.mark(-202 + i, z, G.KEEP); } }
    /** 崖上瞭望台：木阶登上西侧山脊，台面挑出崖外；台口两侧各一条长椅，正西海面不留遮挡。 */
    static void lookout(G g, Pen w) {
        for (int i = 0; i <= 8; i++) for (int z = -35; z <= -32; z++) { int x = -222 - i, y = Y + 1 + i; boolean step = z == -34 || z == -33; w.clear(x, y + (step ? 1 : 0), z, x, y + 4, z); if (step) { w.set(x, y, z, "spruce_stairs[facing=west]"); w.fill(x, Math.min(g.hi(x, z), y - 1) - 1, z, x, y - 1, z, "cobblestone*2|mossy_cobblestone|coarse_dirt"); } else { int gy = g.hi(x, z); if (gy > y) for (int k = y + 1; k <= gy; k++) w.set(x, k, z, "air"); w.fill(x, Math.min(gy, y) - 1, z, x, Math.min(gy, y), z, "~moss_block*2|mossy_cobblestone|stone"); w.fill(x, Math.min(gy, y) + 1, z, x, y, z, "~mossy_cobblestone*2|cobblestone|stone"); if (i % 2 == 0) w.set(x, y + 1, z, "spruce_fence"); if (i % 4 == 0) w.set(x, y + 2, z, "lantern"); } w.mark(x, z, step ? G.ROAD : G.KEEP); g.h[G.col(x, z)] = y; }
        int y = Y + 9; for (int x = -238; x <= -231; x++) for (int z = -38; z <= -29; z++) { boolean e = x == -238 || z == -38 || z == -29 || x == -231; w.clear(x, y + 1, z, x, y + 5, z); w.set(x, y, z, e ? "stripped_dark_oak_wood" : "~spruce_planks*4|stripped_spruce_wood"); if (e && !(x == -231 && (z == -34 || z == -33))) w.set(x, y + 1, z, "spruce_fence"); g.mark(x, z, G.BUILD); for (int k = y - 1; k > g.hi(x, z) && k > y - 12; k--) if ((x == -238 || x == -234) && (z == -38 || z == -29 || z == -34)) w.set(x, k, z, "stripped_spruce_log"); if (g.hi(x, z) >= y) w.set(x, y - 1, z, "cobblestone"); }
        for (int x : new int[]{-238, -231}) for (int z : new int[]{-38, -29}) w.fill(x, y + 1, z, x, y + 4, z, "stripped_spruce_log"); for (int x = -239; x <= -230; x++) for (int z : new int[]{-38, -29}) w.set(x, y + 5, z, "stripped_dark_oak_log[axis=x]"); Pen r = w.at(0, 0, 0); r.clear(-239, y + 6, -40, -229, y + 12, -27); WildKit.thatch(r, -238, -38, -231, -29, y + 6, WildKit.STRAW, true, 1, 2, null, "spruce"); for (int z = -37; z <= -30; z++) for (int x : new int[]{-238, -231}) w.set(x, y + 5, z, "stripped_dark_oak_log[axis=z]"); for (int x : new int[]{-238, -231}) for (int z : new int[]{-36, -31}) w.set(x, y + 4, z, "lantern[hanging=true]");
        for (int i = 0; i < 3; i++) for (int z : new int[]{-37 + i, -32 + i}) w.set(-232, y + 1, z, "spruce_stairs[facing=east]"); for (int x = -242; x >= -266; x -= 6) for (int z = -33 - (-x - 230); z <= -33 - x - 230; z += 6) w.mark(x, z, G.KEEP); /* 台前向海的扇面不长树 */ Meta.add("view", "海崖瞭望台", -235.5, y + 1, -32.5, 90, "营地西脊，望西海");
    }
    static void trees(G g) {
        for (int[] c : new int[][]{{-222, -17, 13}, {-219, -41, 15}, {-190, -26, 14}, {-191, -39, 12}, {-203, -7, 13}, {-216, -10, 11}, {-224, -26, 12}}) if (g.occ(c[0], c[1]) == 0 || (g.occ(c[0], c[1]) & (G.ROAD | G.BUILD | G.KEEP)) == 0) { Flora.pine(g, c[0], g.hi(c[0], c[1]), c[1], c[2]); g.mark(c[0], c[1], G.KEEP); }
        for (int[] c : new int[][]{{-194, -29}, {-221, -20}, {-206, -10}, {-206, -39}}) Flora.boulder(g, c[0], g.hi(c[0], c[1]), c[1], 1.5); for (int[] c : new int[][]{{-206, -37}, {-222, -29}, {-215, -14}}) Flora.bush(g, c[0], g.hi(c[0], c[1]) + 1, c[1], 1.3, Mix.of("spruce_leaves*2|azalea_leaves"));
    }
}
