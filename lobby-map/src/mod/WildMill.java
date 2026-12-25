package mod;

import lobby.*;

/** 水磨坊：山泉经木槽越过村道，冲转临河大水车；磨坊首层可进，东墙大敞口正对水车轮面。 */
final class WildMill {
    static final String STONE = "~cobblestone*3|stone_bricks*2|mossy_cobblestone*1.5|andesite*2|mossy_stone_bricks"; static final int CY = 76, CZ = 23, FZ = 29, FY = 83; // 水车轴心、木槽中线与水面

    static void build(G g, Terrain t) { Pen w = WildKit.world(g); race(g, t, w); wheel(w); house(g, Pen.site(g, -98, 75, 26, "south")); flume(g, t, w); yard(g, t, w); }

    /** 车坑与导流墙：坑内水面与下游河面相平。 */
    static void race(G g, Terrain t, Pen w) {
        for (int x = -93; x <= -86; x++) for (int z = 16; z <= 31; z++) { int c = G.col(x, z), old = g.hi(x, z); boolean pit = x >= -92 && x <= -88 && z >= 17, wall = x >= -87 && z <= 28; if (pit) { if (t.water[c] > 0 && z > 28) continue; for (int y = 72; y <= Math.max(old, 78); y++) g.set(x, y, z, G.AIR); g.set(x, 71, z, "water"); g.set(x, 70, z, "water"); g.set(x, 69, z, Mix.of("~gravel*3|cobblestone|stone").at(x, 69, z)); g.set(x, 68, z, "stone"); g.h[c] = 69; t.water[c] = 71; g.occ[c] |= G.WATER; } else if (x >= -87) { if (!wall) continue; for (int y = 66; y <= 72; y++) g.set(x, y, z, Mix.of(STONE).at(x, y, z)); for (int y = 73; y <= Math.max(old, 76); y++) g.set(x, y, z, G.AIR); g.h[c] = 72; g.occ[c] = (short) (g.occ[c] & ~G.WATER | G.BUILD); } else { int top = Math.min(75, old); for (int y = 67; y <= (z == 16 ? old - 1 : 75); y++) g.set(x, y, z, Mix.of(STONE).at(x, y, z)); if (z >= 27) { g.h[c] = 75; } } }
        for (int z = 27; z <= 32; z++) { w.set(-93, 75, z, "stone_bricks"); w.set(-93, 76, z, z == 27 || z == 32 ? "stone_bricks" : "cobblestone_wall|mossy_cobblestone_wall"); w.mark(-93, z, G.BUILD); g.h[G.col(-93, z)] = 75; } w.set(-93, 77, 32, "lantern");
    }
    /** 直径 11 的木水车：双侧轮辋、十字辐条与十二片水斗，轴贯入磨坊东墙。 */
    static void wheel(Pen w) {
        for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { double d = Math.hypot(a, b); int m = Math.abs(a), n = Math.abs(b); boolean rim = d > 3.55 && d < 4.2, pad = m + n == 5 && m * n == 0 || m == 4 && n == 2 || m == 2 && n == 4, spoke = d < 3.55 && m * n == 0; for (int x = -91; x <= -89; x++) { if (pad) w.set(x, CY + a, CZ + b, "spruce_planks"); else if (x != -90 && rim) w.set(x, CY + a, CZ + b, "~stripped_oak_wood*3|oak_planks*2"); else if (x != -90 && spoke) w.set(x, CY + a, CZ + b, d < 1.2 ? "dark_oak_planks" : b == 0 ? "stripped_oak_log[axis=y]" : "stripped_oak_log[axis=z]"); } }
        for (int x = -93; x <= -86; x++) w.set(x, CY, CZ, "stripped_dark_oak_log[axis=x]"); w.set(-88, CY, CZ, "dark_oak_planks");
        for (int y = 73; y <= 75; y++) w.set(-86, y, CZ, "stone_bricks"); for (int k : new int[]{-1, 1}) { w.set(-86, 73, CZ + k, "stone_bricks"); w.set(-86, 74, CZ + k, "stone_brick_stairs[facing=" + (k < 0 ? "south" : "north") + "]"); } w.set(-86, CY + 1, CZ, "lantern"); for (int z : new int[]{18, 27}) w.set(-86, 73, z, "lantern");
    }
    /** 引水木槽：自山泉小潭起，高架越过村道，末端落水冲轮。 */
    static void flume(G g, Terrain t, Pen w) {
        // 泉潭
        for (int x = -137; x <= -130; x++) for (int z = 25; z <= 33; z++) { double d = Math.hypot(x + 133.5, (z - FZ) * 1.05) + .6 * G.noise(x * .5, z * .5, 431); int c = G.col(x, z); if (d < 2.7) { for (int y = FY + 1; y <= g.hi(x, z) + 1; y++) g.set(x, y, z, G.AIR); g.set(x, FY, z, "water"); int bed = d < 1.6 ? FY - 2 : FY - 1; for (int y = bed + 1; y < FY; y++) g.set(x, y, z, "water"); for (int y = bed - 1; y <= bed; y++) g.set(x, y, z, Mix.of("~gravel*2|mossy_cobblestone|stone").at(x, y, z)); g.h[c] = bed; t.water[c] = (short) FY; g.occ[c] |= G.WATER; } else if (d < 4) { int old = g.hi(x, z), hy = Math.max(FY, Math.min(old, FY + 1)); for (int y = hy + 1; y <= old; y++) g.set(x, y, z, G.AIR); for (int y = Math.min(old, hy) - 1; y <= hy; y++) g.set(x, y, z, Mix.of(y < hy ? "~moss_block*2|stone" : "~moss_block*3|mossy_cobblestone*2|stone|grass_block").at(x, y, z)); g.h[c] = hy; } }
        for (int x = -131; x <= -91; x++) { int hy = g.hi(x, FZ); boolean raised = hy < FY - 1; for (int y = FY + 1; y <= FY + 2; y++) w.set(x, y, FZ, "air"); w.set(x, FY - 1, FZ, raised ? "spruce_slab[type=top]" : "spruce_planks"); w.set(x, FY, FZ, "water"); for (int k : new int[]{-1, 1}) { int sy = g.hi(x, FZ + k); if (sy >= FY) continue; w.set(x, FY, FZ + k, "spruce_trapdoor[facing=" + (k < 0 ? "north" : "south") + ",open=true]"); } if (!raised) { g.h[G.col(x, FZ)] = FY - 1; g.mark(x, FZ, G.KEEP); } else if (g.occ(x, FZ) == 0) g.mark(x, FZ, G.PAD); }
        for (int x : new int[]{-126, -119, -107}) { int y0 = g.hi(x, FZ) + 1; if (y0 > FY - 2) continue; w.fill(x, y0, FZ, x, FY - 2, FZ, "stripped_spruce_log"); w.set(x, y0, FZ, "mossy_cobblestone"); for (int k : new int[]{-1, 1}) { w.setIfAir(x + k, FY - 2, FZ, "spruce_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]"); w.setIfAir(x, FY - 2, FZ + k, "spruce_stairs[facing=" + (k > 0 ? "north" : "south") + ",half=top]"); w.setIfAir(x, y0, FZ + k, "cobblestone_stairs[facing=" + (k > 0 ? "north" : "south") + "]"); } g.mark(x, FZ, G.KEEP); }
        w.fill(-93, 76, FZ, -93, FY - 2, FZ, "stripped_spruce_log"); w.set(-92, FY - 2, FZ, "spruce_stairs[facing=west,half=top]");
        for (int k : new int[]{-1, 1}) w.set(-90, FY, FZ + k, "spruce_trapdoor[facing=" + (k < 0 ? "north" : "south") + ",open=true]"); w.set(-90, FY, FZ, "water[level=1]"); for (int y = 72; y < FY; y++) w.set(-90, y, FZ, "water[level=8]");
        for (int[] q : new int[][]{{-136, 26}, {-131, 32}, {-137, 31}}) Flora.boulder(g, q[0], g.hi(q[0], q[1]), q[1], 1.3); for (int[] q : new int[][]{{-134, 32}, {-131, 26}, {-136, 28}, {-133, 25}}) if (g.air(q[0], g.hi(q[0], q[1]) + 1, q[1])) { g.set(q[0], g.hi(q[0], q[1]), q[1], "moss_block"); g.set(q[0], g.hi(q[0], q[1]) + 1, q[1], "fern"); }
    }

    static void house(G g, Pen p) {
        String R = WildKit.RUBBLE, PL = WildKit.PLASTER, B = WildKit.BEAM; p.clear(-7, 1, -9, 5, 14, 1); p.fill(-6, -6, -8, 5, 0, 0, STONE); p.markRect(-6, -8, 5, 0, G.BUILD); p.fill(-5, 0, -7, 4, 0, -1, "spruce_planks*3|stripped_spruce_log[axis=x]");
        p.walls(-6, 1, -8, 5, 3, 0, R); for (int x : new int[]{-6, 5}) for (int z : new int[]{-8, 0}) for (int y = 1; y <= 3; y++) p.set(x, y, z, y % 2 == 0 ? "stone_bricks" : "polished_andesite"); WildKit.frame(p, -6, -8, 5, 0, 4, 6, PL, B, 11); for (int x : new int[]{-3, 2}) for (int z : new int[]{-8, 0}) p.fill(x, 4, z, x, 6, z, B); for (int x : new int[]{-6, 5}) p.fill(x, 4, -4, x, 6, -4, B);
        WildKit.thatch(p, -6, -8, 5, 0, 7, WildKit.STRAW, true, 1, 2, PL, "spruce"); for (int x : new int[]{-6, 5}) { p.fill(x, 7, -4, x, 8, -4, B); p.fill(x, 8, -6, x, 8, -2, B + "[axis=z]"); }
        // 南立面：双开门、门上横梁挂门牌、两侧壁灯与格窗
        p.clear(-1, 1, 0, 0, 3, 0); Kit.door(p, -1, 1, 0, 2, "spruce", true); p.fill(-1, 3, 0, 0, 3, 0, "spruce_trapdoor[facing=south,open=true]"); p.fill(-2, 1, 0, -2, 3, 0, "stripped_dark_oak_log"); p.fill(1, 1, 0, 1, 3, 0, "stripped_dark_oak_log"); for (int x : new int[]{-2, 1}) Kit.sconce(p, x, 3, 0, "lantern"); Board.at(p.g, -101, 79, 27, "south", "招牌", "水磨坊", 6, 1);
        for (int x : new int[]{-5, 3}) { p.fill(x, 2, 0, x + 1, 3, 0, "glass_pane"); p.set(x - 1 < -5 ? x + 2 : x - 1, 2, 1, "air"); Kit.sill(p, x, 2, 0, 2, "spruce", x); } for (int x : new int[]{-5, -1, 0, 4}) p.set(x, 5, 0, "glass_pane");
        // 西山墙：吊臂与阁楼门；北、东面开窗
        Pen a = p.at(-6, 0, -4).turn(1); a.set(0, 5, 0, "spruce_planks"); a.set(-1, 5, 0, "spruce_planks"); a.set(1, 5, 0, "spruce_planks"); for (int x = -1; x <= 1; x++) { a.set(x, 5, 1, "spruce_trapdoor[facing=south,open=true]"); } a.set(0, 9, 1, "stripped_dark_oak_log[axis=z]"); a.set(0, 9, 2, "stripped_dark_oak_log[axis=z]"); a.set(0, 8, 2, "iron_chain"); a.set(0, 7, 2, "iron_chain"); a.set(0, 6, 2, "hay_block"); for (int x : new int[]{-3, 3}) { a.set(x, 2, 0, "glass_pane"); a.set(x, 3, 0, "glass_pane"); }
        Pen e = p.at(5, 0, -4).turn(3); for (int x : new int[]{-3, 3}) { e.set(x, 2, 0, "glass_pane"); e.set(x, 5, 0, "glass_pane"); } e.set(-2, 5, 0, "glass_pane"); e.set(2, 5, 0, "glass_pane"); for (int x : new int[]{-4, 3}) { p.set(x, 2, -8, "glass_pane"); p.set(x, 3, -8, "glass_pane"); }
        // 东墙：五格宽敞口，以水车轮轴为中线，矮栏护边
        p.clear(5, 2, -5, 5, 3, -1); p.fill(5, 1, -5, 5, 1, -1, "spruce_fence"); p.set(5, 1, -3, "stripped_dark_oak_log[axis=x]");
        interior(p);
    }
    static void interior(Pen p) {
        for (int x : new int[]{-3, 2}) { p.fill(x, 6, -7, x, 6, -1, "stripped_dark_oak_log[axis=z]"); } p.fill(-5, 6, -4, 4, 6, -4, "stripped_dark_oak_log[axis=x]");
        // 正对门靠墙一垛麦捆，西墙长椅隔屋对着敞口，两盏吊灯分列门轴两侧
        p.fill(-2, 1, -7, 1, 1, -7, "hay_block[axis=x]"); p.fill(-1, 2, -7, 0, 2, -7, "hay_block[axis=x]"); for (int z = -4; z <= -2; z++) p.set(-5, 1, z, "spruce_stairs[facing=west]"); for (int x : new int[]{-3, 2}) { p.set(x, 5, -2, "iron_chain"); p.set(x, 4, -2, "lantern[hanging=true]"); }
        Meta.add("poi", "水磨坊", p.wx(2, -3) + .5, 76, p.wz(2, -3) + .5, -90, "进屋近看大水车");
    }
    /** 场院：引道与石铺地。 */
    static void yard(G g, Terrain t, Pen w) {
        WildKit.path(g, t, 3.4, WildKit.LANE, new double[]{-111, 32, 76.5}, new double[]{-107, 32, 76}, new double[]{-103.5, 31.5, 75}, new double[]{-98.5, 30.5, 75});
        for (int x = -105; x <= -94; x++) for (int z = 27; z <= 32; z++) { if ((g.occ(x, z) & (G.BUILD | G.ROAD)) != 0 || g.hi(x, z) != 75) continue; g.set(x, 75, z, Mix.of(WildKit.LANE.full()).at(x, 75, z)); g.mark(x, z, G.KEEP); }
    }
}
