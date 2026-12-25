package mod;

import lobby.*;

/** 节庆草坪：贝壳舞台、环形步道与大片空草坪；中央石盘供节日主景使用。中心 (102,-74)，地面 y=83。 */
public final class Festival {
    static final double CX = 102, CZ = -74, RX = 24, RZ = 20.5; static final int Y = 83; static G g; static Pen w;
    static double q(int x, int z) { return Math.hypot((x - CX) / RX, (z - CZ) / RZ); }
    static double d(int x, int z) { double e = q(x, z), a = Math.atan2((z - CZ) / RZ, (x - CX) / RX); return (e - 1) * Math.hypot(Math.cos(a) * RX, Math.sin(a) * RZ); }
    static final String PAVE = "~polished_andesite*4|andesite*2|smooth_stone*3";

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); ground(); links(); stage(Pen.site(g, 77, Y, -74, "east")); edge();
        Meta.add("festival", "节庆草坪", 102.5, 84, -73.5, 90, "环道内约 45×38 格空草坪，中央石盘半径 3"); Meta.add("festival", "草坪舞台", 74.5, 86, -73.5, -90, "台面 17×9，台口朝东");
    }
    static void ground() {
        for (int x = 66; x <= 128; x++) for (int z = -101; z <= -47; z++) { if (Plan.PADS[4].dist(x + .5, z + .5) > -.4 || (g.occ(x, z) & G.ROAD) != 0) continue; double d = d(x, z), r = Math.hypot(x - CX, z - CZ); g.mark(x, z, G.KEEP); if (Math.abs(d) <= 2.1) g.set(x, Y, z, Math.abs(d) > 1.35 ? "cut_sandstone" : PAVE); else if (r < 3.4) g.set(x, Y, z, r < 1.2 ? "chiseled_stone_bricks" : r > 2.5 ? "cut_sandstone" : "smooth_stone"); else g.set(x, Y, z, "grass_block"); }
    }
    static void links() {
        Trail.lay(g, 4.4, Trail.TOWN, new double[][]{{65, -38, 81}, {70, -47, 82}, {80, -54, 83}, {87, -57, 83}});
        Trail.lay(g, 4.4, Trail.TOWN, new double[][]{{59, -55, 82}, {67, -55, 83}, {78, -56, 83}, {85, -59, 83}}); Trail.lay(g, 4.2, Trail.TOWN, new double[][]{{92.5, -99, 83}, {95, -93, 83}});
        gate(70, -47, 82); arch(66, -55);
    }
    /** 主入口门楼：双柱分立小路两侧，横梁朝南正中挂地名牌，梁上覆花；(x, z) 为门洞正中，y 为路面方块高度。 */
    static void gate(int x, int z, int y) {
        for (int i = -4; i <= 4; i++) for (int d = 0; d <= 1; d++) { int xx = x + i, zz = z - d; boolean pier = Math.abs(i) == 4; for (int k = Math.min(g.hi(xx, zz), y); k <= y; k++) g.set(xx, k, zz, k < y ? "stone_bricks" : pier ? "cut_sandstone" : Trail.TOWN.full()); for (int k = y + 1; k <= y + 4; k++) g.set(xx, k, zz, !pier ? "air" : k == y + 1 ? "chiseled_quartz_block" : "quartz_pillar"); g.h[G.col(xx, zz)] = y; g.mark(xx, zz, pier ? G.KEEP : G.ROAD); }
        for (int i = -5; i <= 5; i++) for (int d = 0; d <= 1; d++) { boolean end = Math.abs(i) == 5; if (!end) g.set(x + i, y + 5, z - d, "smooth_sandstone"); g.set(x + i, y + 6, z - d, end ? "smooth_sandstone_slab[type=top]" : "smooth_sandstone"); g.set(x + i, y + 7, z - d, end ? "smooth_sandstone_slab" : "~flowering_azalea_leaves*3|azalea_leaves"); if (Math.abs(i) == 3) g.set(x + i, y + 4, z - d, d == 0 ? "lantern[hanging=true]" : "air"); }
        Board.wall(w, x - 3, z + 1, x + 3, z + 1, y + 5, "south", "街区", "节庆草坪", 7, 2);
        // 门内前庭：与门洞同宽的铺面直通北面园路，末排半砖接高一级的路面，西缘为砌石挡墙与矮篱
        for (int i = -3; i <= 3; i++) for (int d = 2; d <= 6; d++) { int u = x + i, v = z - d; for (int k = 1; k <= 4; k++) g.set(u, y + k, v, "air"); g.set(u, y, v, i == -3 || d == 6 ? "cut_sandstone" : Trail.TOWN.full()); if (d == 6) g.set(u, y + 1, v, "cut_sandstone_slab"); g.h[G.col(u, v)] = d == 6 ? y + .5f : y; g.mark(u, v, G.ROAD); }
        for (int d = 2; d <= 4; d++) { for (int k = y - 3; k <= y; k++) g.set(x - 4, k, z - d, k < y ? "stone_bricks" : "cut_sandstone"); g.set(x - 4, y + 1, z - d, "~azalea_leaves*3|flowering_azalea_leaves"); g.h[G.col(x - 4, z - d)] = y; g.mark(x - 4, z - d, G.KEEP); }
    }
    static void arch(int x, int z) { for (int s = -1; s <= 1; s += 2) { int zz = z + 3 * s, h = g.hi(x, zz); for (int k = h + 1; k <= Y; k++) g.set(x, k, zz, "cut_sandstone"); g.set(x, Y + 1, zz, "chiseled_quartz_block"); for (int k = 2; k <= 4; k++) g.set(x, Y + k, zz, "quartz_pillar"); g.mark(x, zz, G.KEEP); } for (int i = -4; i <= 4; i++) { g.set(x, Y + 5, z + i, Math.abs(i) == 4 ? "smooth_sandstone_slab[type=top]" : "smooth_sandstone"); g.set(x, Y + 6, z + i, Math.abs(i) < 4 ? "~flowering_azalea_leaves*3|azalea_leaves" : "smooth_sandstone_slab"); } g.set(x, Y + 4, z - 2, "lantern[hanging=true]"); g.set(x, Y + 4, z + 2, "lantern[hanging=true]"); }

    // ---------- 贝壳舞台 ----------
    static void stage(Pen p) {
        p.markRect(-10, -10, 10, 3, G.BUILD); for (int x = -9; x <= 9; x++) for (int z = -9; z <= 0; z++) { double r = Math.hypot(x, z + 0) ; if (z < -1 && r > 9.7) continue; p.set(x, 1, z, z == 0 || r > 8.7 ? "stone_bricks" : "stone"); p.set(x, 2, z, z == 0 ? Math.floorMod(x, 4) == 0 ? "chiseled_quartz_block" : "cut_sandstone" : r > 8.5 ? "cut_sandstone" : (x & 1) == 0 ? "stripped_dark_oak_log[axis=z]" : "dark_oak_planks"); }
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 0; z++) for (int y = 3; y <= 13; y++) { double r = Math.sqrt(x * x + z * z + (y - 3) * (y - 3) * .92); if (r < 8.6 || r > 9.75) continue; double a = Math.toDegrees(Math.atan2(y - 3, x)); boolean rim = z == 0, rib = Math.hypot(x, y - 3) < 4.2 || Math.floorMod((int) Math.floor((a + 7.5) / 15), 2) == 0; p.set(x, y, z, rim ? "smooth_sandstone" : rib ? "smooth_quartz" : "waxed_oxidized_cut_copper"); }
        for (int k = 0; k <= 12; k++) { double a = Math.PI * k / 12; int x = (int) Math.round(Math.cos(a) * 9.6), y = 3 + (int) Math.round(Math.sin(a) * 9.9); p.set(x, y, 1, k % 2 == 0 ? "ochre_froglight" : "gold_block"); } p.set(0, 14, 0, "gold_block"); p.set(0, 15, 0, "waxed_oxidized_lightning_rod");
        for (int s = -1; s <= 1; s += 2) { p.fill(8 * s, 3, -1, 8 * s, 4, -1, "note_block"); p.set(8 * s, 5, -1, "black_wool"); p.set(6 * s, 2, -5, "sea_lantern"); for (int i = 0; i < 2; i++) for (int x = 5; x <= 7; x++) p.set(x * s, 1 + i, 2 - i, "polished_andesite_stairs[facing=north]"); for (int x = 5; x <= 7; x++) p.set(x * s, 1, 1, "stone_bricks"); p.set(4 * s, 1, 1, "cut_sandstone"); p.set(4 * s, 2, 1, "lantern"); } for (int x = -3; x <= 3; x++) { p.set(x, 1, 2, "cut_sandstone"); p.set(x, 1, 1, "grass_block"); p.set(x, 2, 1, "~pink_tulip|white_tulip|oxeye_daisy"); }
        for (int x = -1; x <= 1; x += 2) Txt.banner(p, x * 3, 7, -7, "south", "cyan", "stripe_center:white", "circle:yellow", "border:white");
    }
    static void edge() {
        for (int k = 0; k < 14; k++) { double a = Math.PI * 2 * (k + .5) / 14; int x = (int) Math.round(CX + Math.cos(a) * (RX + 3)), z = (int) Math.round(CZ + Math.sin(a) * (RZ + 3)); if (x < 81 && Math.abs(z - CZ) < 12 || (g.occ(x, z) & G.ROAD) != 0 || Plan.PADS[4].dist(x + .5, z + .5) > -.5) continue; g.set(x, Y + 1, z, "chiseled_stone_bricks"); for (int y = 2; y <= 6; y++) g.set(x, Y + y, z, "dark_oak_fence"); g.set(x, Y + 7, z, "waxed_oxidized_lightning_rod"); boolean ew = Math.abs(Math.cos(a)) < .7; for (int s = -1; s <= 1; s += 2) { int xx = x + (ew ? s : 0), zz = z + (ew ? 0 : s); g.set(xx, Y + 6, zz, "dark_oak_fence"); g.set(xx, Y + 5, zz, "lantern[hanging=true]"); } }
        for (double a : new double[]{-60, -120, 60, 25, -25}) { double r = Math.toRadians(a); int x = (int) Math.round(CX + Math.cos(r) * (RX - 3)), z = (int) Math.round(CZ + Math.sin(r) * (RZ - 3)); x = (int) Math.round(CX + Math.cos(r) * (RX + 2.6)); z = (int) Math.round(CZ + Math.sin(r) * (RZ + 2.6)); boolean ns = Math.abs(Math.sin(r)) > .7; if ((g.occ(x, z) & G.ROAD) != 0) continue; Kit.bench(w, ns ? x - 1 : x, Y + 1, ns ? z : z - 1, 3, ns ? Math.sin(r) > 0 ? "north" : "south" : Math.cos(r) > 0 ? "west" : "east", "spruce"); }
        // 外缘花带与庭荫树
        for (int x = 66; x <= 128; x++) for (int z = -101; z <= -47; z++) { double e = Plan.PADS[4].dist(x + .5, z + .5), d = d(x, z); if (e > -1 || e < -3.4 || d < 4.6 || (g.occ(x, z) & G.ROAD) != 0 || !g.air(x, Y + 1, z) || near(x, z)) continue; g.set(x, Y + 1, z, e > -2 ? "~azalea_leaves*3|flowering_azalea_leaves*2" : "~oxeye_daisy*2|cornflower|allium|pink_tulip|white_tulip"); }
        int[][] tr = {{116, -96}, {120, -91}, {84, -97}, {117, -52}, {122, -57}, {107, -50}}; for (int i = 0; i < tr.length; i++) { int x = tr[i][0], z = tr[i][1]; if (i % 2 == 0) Flora.cherry(g, x, Y, z, .95); else Flora.olive(g, x, Y, z); }
    }
    static boolean near(int x, int z) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if ((g.occ(x + a, z + b) & G.ROAD) != 0) return true; return false; }
}
