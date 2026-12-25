package mod;

import lobby.*;

/** 灯塔岬角：红白灯塔、守塔小屋、环塔铺地，以及崖边跳台、崖壁石阶与望海石墙。 */
public final class Lighthouse {
    static final int CX = 213, CZ = 180, Y = 80, TOP = 100;
    static final String Q = "smooth_quartz", CU = "waxed_oxidized_cut_copper", RAIL = "pale_oak_fence", PAVE = "~smooth_sandstone*5|cut_sandstone*2|sandstone";

    public static void build(G g, Terrain t) {
        paths(g); tower(g); cottage(g); SeaCape.build(g, t);
        Meta.add("poi", "灯塔", CX + .5, Y + 1, CZ - 7.5, 0, "塔内回旋楼梯通往观景廊"); Meta.add("view", "灯塔观景廊", CX - 5.5, TOP + 1, CZ + .5, 90, "绕塔一周，海湾与群岛尽收眼底");
    }
    public static void after(G g, Terrain t) { SeaCape.reef(g); }

    /** 铺地：环塔一圈，另有小径通往大道、塔门、跳台、望海石墙、石阶与守塔小屋。 */
    static final double[][] WAY = {{203, 172, 208, 176, 2.6}, {205, 170, 213, 171.5, 1.7}, {207, 184, 207, 190, 2}, {206, 181, 199, 181, 1.7}, {216, 186, 217, 191, 1.7}, {216, 173, 219, 171, 1.7}};
    static double way(int x, int z) { double v = Math.hypot(x - CX, z - CZ) - 8.4; for (double[] s : WAY) v = Math.min(v, SeaWheel.seg(x, z, s[0], s[1], s[2], s[3]) - s[4]); return v; }
    static void paths(G g) {
        for (int x = 194; x <= 226; x++) for (int z = 164; z <= 194; z++) { if ((g.occ(x, z) & G.ROAD) != 0 || g.hi(x, z) < Y - 3) continue; double v = way(x, z), d = Math.hypot(x - CX, z - CZ); if (v > 0 && !(x >= 215 && z <= 172 && x <= 225)) continue; SeaKit.ground(g, x, z, Y, v > 0 ? "grass_block" : v > -.9 || d > 6.2 && d < 7 ? "polished_andesite" : PAVE, "smooth_sandstone_slab", "stone"); if (v <= 0) g.mark(x, z, G.BUILD); }
        Pen w = SeaKit.world(g); for (int[] q : new int[][]{{200, 188}, {221, 186}, {225, 173}, {203, 178}}) { w.set(q[0], Y, q[1], "smooth_sandstone"); SeaPier.lamp(w, q[0], Y + 1, q[1], true); w.mark(q[0], q[1], G.BUILD); }
    }

    // ---------- 塔身 ----------
    /** 塔身半径：每四格一条色带，逐带收分。 */
    static double rad(int y) { return new double[]{5.7, 5.4, 5.1, 4.5, 4.13}[(int) G.clamp((y - Y - 1) / 4, 0, 4)]; }
    static double inner(int y) { return Math.max(2.95, rad(y) - 1.15); }
    static void tower(G g) {
        Pen w = SeaKit.world(g).at(CX, 0, CZ); w.cyl(0, Y, Y, 0, 5.75, Q); w.cyl(0, Y, Y, 0, 4.4, "polished_diorite"); w.cyl(0, Y, Y, 0, 2.3, CU);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double d = Math.hypot(x, z); for (int y = Y + 1; y <= TOP; y++) if (d <= rad(y)) w.set(x, y, z, d > inner(y) ? (y - Y - 1) / 4 % 2 == 0 ? "red_concrete" : "white_concrete" : "air"); if (d > 5.75 && d <= 6.5) { w.set(x, Y + 1, z, "polished_andesite"); w.set(x, Y + 2, z, "polished_andesite_slab"); } }
        SeaKit.spiral(w, Y + 1, TOP + 1, Lighthouse::inner, 4, 270, 1, "pale_oak", "stripped_pale_oak_wood", Q); windows(w); head(w); door(w);
    }
    /** 沿楼梯盘旋而上的小窗。 */
    static void windows(Pen w) {
        for (int i = 1; i < 5; i++) for (int k = 0; k < 3; k++) { int bin = 2 + k * 2, y = Y + 1 + (i - 1) * 4 + bin / 2 + 1, dx = k == 0 ? 1 : k == 2 ? -1 : 0, dz = k == 1 ? 1 : 0; for (int j = 0; j < 2; j++) { int lo = (int) Math.floor(inner(y + j)) + 1, hi = (int) Math.floor(rad(y + j)); for (int r = lo; r <= hi; r++) w.set(dx * r, y + j, dz * r, r == hi ? "glass_pane" : "air"); if (j == 1) w.set(dx * (hi + 1), y + 2, dz * (hi + 1), Q + "_slab[type=bottom]"); if (j == 0) w.set(dx * (hi + 1), y - 1, dz * (hi + 1), Q + "_slab[type=top]"); } }
    }
    /** 观景廊、值守室、灯室与铜顶：廊道两格宽，外沿一圈栏杆，灯嵌在檐下。 */
    static void head(Pen w) {
        int y = TOP; for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { double d = Math.hypot(x, z); int bin = Math.floorMod((int) Math.floor((Math.toDegrees(Math.atan2(z, x)) - 270 + 22.5) / 45), 8);
            if (d > 2.95 && d <= 7.4) { w.set(x, y, z, d > 6.4 || d <= 4.05 ? Q : "polished_diorite"); if (d > 4.05 && d <= 6.4) w.set(x, y - 1, z, d <= 5.3 ? Q : Q + "_slab[type=top]"); } else if (d <= 2.95 && bin < 2 && d > .5) w.set(x, y, z, "pale_oak_planks");
            if (d > 6.4 && d <= 7.4) w.set(x, y + 1, z, RAIL); if (d > 2.95 && d <= 4.05) w.fill(x, y + 1, z, x, y + 3, z, "white_concrete"); else if (d <= 2.95 && d > .5) w.clear(x, y + 1, z, x, y + 3, z);
            if (d <= 4.9) w.set(x, y + 4, z, d <= 4.05 ? Q : Math.abs(x * z) == 9 ? "ochre_froglight" : CU); if (d > 4.05 && d <= 4.9) w.set(x, y + 5, z, "iron_bars"); if (d <= 3.4) for (int j = 5; j <= 7; j++) w.set(x, y + j, z, d > 2.45 ? Math.abs(x * z) == 4 ? "white_concrete" : "glass" : d <= 1.5 ? "ochre_froglight" : "air"); }
        w.fill(0, y + 1, 0, 0, y + 3, 0, "stripped_pale_oak_wood"); w.clear(-1, y + 1, -4, 1, y + 3, -3); Kit.dome(w, 0, y + 8, 0, 4.1, 3.6, CU, null, 8, 0); w.tube(0, y + 8, y + 8, 0, 0, 3.4, CU); w.set(0, y + 12, 0, CU); w.fill(0, y + 13, 0, 0, y + 14, 0, "waxed_oxidized_lightning_rod");
        w.set(-2, y + 3, 0, "lantern[hanging=true]"); w.set(2, y + 3, -1, "lantern[hanging=true]");
    }
    /** 塔门：三格宽高的门洞，上方一整面白石门楣挂灯塔圆章，两侧壁灯。 */
    static void door(Pen w) {
        w.clear(-1, Y + 1, -6, 1, Y + 3, -5); for (int s : new int[]{-1, 1}) { w.fill(s * 2, Y + 1, -6, s * 2, Y + 3, -6, "quartz_pillar"); w.set(s * 2, Y + 4, -7, RAIL); w.set(s * 2, Y + 3, -7, "lantern[hanging=true]"); } w.fill(-2, Y + 4, -6, 2, Y + 6, -6, Q); w.fill(-1, Y, -7, 1, Y, -5, "polished_andesite");
        Board.at(w.g, 214, 84, 173, "north", "圆章", "灯塔", 3, 3);
    }

    /** 守塔小屋：门扇紧闭，两扇亮灯的大窗里是海图桌、书架与床铺。 */
    static void cottage(G g) {
        Pen p = Pen.site(g, 220, Y, 170, "south"); p.markRect(-5, -7, 5, 2, G.BUILD); p.fill(-4, 0, -5, 4, 0, 0, "stone_bricks"); p.fill(-3, 0, -4, 3, 0, -1, "spruce_planks"); p.clear(-5, 1, -6, 5, 9, 1); p.walls(-4, 1, -5, 4, 4, 0, "white_concrete"); Kit.quoins(p, -4, -5, 4, 0, 1, 4, Q); p.ring(-4, 1, -5, 4, 0, "stone_bricks"); Kit.gable(p, -4, -5, 4, 0, 5, Kit.TEAL, true, 1, "white_concrete"); p.fill(-3, 5, -4, 3, 5, -1, "spruce_slab[type=top]");
        Kit.door(p, 0, 1, 0, 1, "spruce", false); p.set(0, 0, 0, "polished_andesite"); for (int s : new int[]{-1, 1}) { p.fill(s * 2, 2, 0, s * 3, 3, 0, "glass_pane"); p.fill(s * 4, 3, -3, s * 4, 3, -2, "glass_pane"); p.set(s, 3, 1, "lantern[hanging=true]"); p.set(s * 2, 4, -2, "lantern[hanging=true]"); }
        Kit.bookcase(p, -3, -1, 1, 3, -4); p.set(-3, 1, -2, "cartography_table"); p.set(-3, 2, -2, "lantern"); Kit.chair(p, -2, 1, -2, "west", "spruce"); Txt.shelf(p, 2, 3, -4, "south", "spruce", "spyglass", "compass", "clock"); p.set(3, 1, -4, "red_bed[facing=east,part=head]"); p.set(2, 1, -4, "red_bed[facing=east,part=foot]"); p.set(1, 1, -4, "chest[facing=south]"); Kit.rug(p, 1, -3, 3, -2, 1, "red", "white");
        for (int s : new int[]{-1, 1}) for (int x = 2; x <= 4; x++) { p.set(s * x, 0, 1, "grass_block"); p.set(s * x, 1, 1, x == 3 ? "allium" : "azalea_leaves*2|flowering_azalea_leaves"); } Kit.chimney(p, 3, 6, -4, 3, "stone_bricks"); Meta.add("poi", "守塔小屋", 220.5, Y + 1, 173.5, 180, "亮着灯的窗里是海图桌与书架");
    }
}
