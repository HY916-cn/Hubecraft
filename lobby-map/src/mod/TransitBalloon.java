package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 热气球构件：球囊、吊篮、系留索、平铺充气中的球囊、风向袋与售票亭。 */
final class TransitBalloon {
    /** 球囊半径：v 为相对球心的高度，下半部收成锥口。 */
    static double radius(double v, double R, double low) { return v >= 0 ? v > R ? -9 : Math.sqrt(R * R - v * v) : v < -low ? -9 : R - (R - 2.6) * Math.pow(-v / low, 1.75); }
    /** 立式气球。吊篮底板位于 y（台面之上第一层），开口朝 open；band 为腰带与顶盖颜色；返回球心高度。 */
    static int balloon(int cx, int y, int cz, double R, double low, String open, String band, String... gore) {
        int cy = y + 7 + (int) low, n = gore.length, e = (int) Math.ceil(R); Pen p = new Pen(g, cx, cy, cz);
        for (int v = -(int) low; v <= e; v++) { double r = radius(v, R, low), up = radius(v + 1, R, low), dn = v == -(int) low ? r : radius(v - 1, R, low), in = Math.min(r - .95, Math.min(up, dn) - .3); for (int x = -e; x <= e; x++) for (int z = -e; z <= e; z++) { double d = Math.hypot(x, z); if (d > r + .3 || d <= in) continue; int k = Math.floorMod((int) Math.floor((Math.atan2(z, x) / Math.PI / 2 + 1) * n + .5), n);
                p.set(x, v, z, v == -(int) low ? "ochre_froglight" : v == 0 || v >= R - 1 && d < 2.6 ? band : v == 1 || v == -1 ? "white_wool" : gore[k]); } }
        for (int i = 0; i < 12; i++) { double a = Math.PI * i / 6; p.set((int) Math.round(8.1 * Math.cos(a)), 0, (int) Math.round(8.1 * Math.sin(a)), "ochre_froglight"); }
        // 吊篮：藤编篮壁、皮革包边、四角吊索与燃烧器
        Pen b = Pen.site(g, cx, y, cz, open); b.fill(-1, 0, -1, 1, 0, 1, "spruce_slab[type=bottom]"); b.walls(-2, 0, -2, 2, 0, 2, "bamboo_mosaic"); b.walls(-2, 1, -2, 2, 1, 2, "stripped_bamboo_block"); for (int a = -1; a <= 1; a++) for (int f = 0; f < 4; f++) b.turn(f).set(a, 1, 2, "bamboo_mosaic_slab[type=bottom]"); b.set(0, 0, 2, "spruce_slab[type=bottom]"); b.set(0, 1, 2, "air");
        int mouth = cy - (int) low; for (int a = -2; a <= 2; a += 4) for (int c = -2; c <= 2; c += 4) for (int q = y + 2; q < mouth; q++) g.set(cx + a, q, cz + c, q == y + 2 ? "dark_oak_fence" : "iron_chain"); b.walls(-2, 4, -2, 2, 4, 2, "dark_oak_fence"); for (int a = -1; a <= 1; a++) { b.set(a, 4, 0, "dark_oak_fence"); b.set(0, 4, a, "dark_oak_fence"); } b.set(0, 4, 0, "waxed_copper_block"); b.set(0, 5, 0, "shroomlight"); b.set(1, 3, 1, "air"); for (int s = -1; s <= 1; s += 2) { b.set(3 * s, 1, 0, "brown_wool"); b.set(3 * s, 0, 0, "brown_wool"); }
        return cy;
    }
    /** 系留索：自球囊腰部垂到台面四处系缆桩，分布在吊篮两侧与背面，open 一侧留作登篮通道。 */
    static void moor(int cx, int y, int cz, String open) { Pen b = Pen.site(g, cx, y, cz, open); for (int[] c : new int[][]{{-8, 0}, {8, 0}, {-4, -7}, {4, -7}}) { int x = b.wx(c[0], c[1]), z = b.wz(c[0], c[1]), q = y + 2; g.set(x, y, z, "stripped_spruce_log"); g.set(x, y + 1, z, "spruce_fence"); while (q < y + 40 && g.air(x, q, z)) g.set(x, q++, z, "iron_chain"); } }
    /** 横卧球囊的饱满度：x 沿囊身，囊口 −6，囊顶 5。 */
    static double swell(int x) { return x < 0 ? .62 + .38 * Math.sin((x + 6) / 6.0 * Math.PI / 2) : Math.sqrt(1 - x * x / 30.0); }
    /** 横卧球囊内外的判定，v 为离地高度。 */
    static boolean cloth(int x, int v, int z) { if (x < -6 || x > 5) return false; double f = swell(x), h = 3.6 * f; return Math.hypot(z / (4.7 * f), (v - h + 1.5) / h) <= 1.04; }
    /** 平铺充气中的球囊：沿 x 轴横卧，囊口朝西可走进，前方是放倒的吊篮与鼓风机。y 为地面之上第一层。 */
    static void lying(int cx, int y, int cz, String... gore) {
        // 坡边垫土成缓坡
        for (int x = -8; x <= 13; x++) for (int z = -13; z <= 13; z++) { double d = (Math.hypot((x + .5) / 6.6, z / 5.2) - 1) * 5.6; int wx = cx + x, wz = cz + z, q = y - 1 - (int) Math.max(0, Math.ceil(d - .6)); if (d > 8 || g.hi(wx, wz) >= q || (g.occ(wx, wz) & (G.ROAD | G.BUILD)) != 0) continue; for (int h = g.hi(wx, wz); h < q; h++) g.set(wx, h, wz, "dirt"); g.set(wx, q, wz, "grass_block"); g.h[G.col(wx, wz)] = q; }
        int n = gore.length; for (int x = -6; x <= 5; x++) for (int z = -5; z <= 5; z++) { if (cloth(x, 0, z) || cloth(x, -1, z)) grade(cx + x, cz + z, y - 1, "white_wool"); for (int v = 0; v <= 6; v++) { if (!cloth(x, v, z)) continue; boolean in = cloth(x + 1, v, z) && cloth(x, v, z + 1) && cloth(x, v, z - 1) && cloth(x, v + 1, z) && (cloth(x - 1, v, z) || x < -4 && Math.abs(z) < 2 && v < 2); if (in) { g.set(cx + x, y + v, cz + z, G.AIR); continue; } g.set(cx + x, y + v, cz + z, gore[Math.floorMod((int) Math.floor((Math.atan2(v - 3.6 * swell(x) + 1.5, z) / Math.PI / 2 + 1) * n + .5), n)]); } }
        for (int x = -7; x <= 6; x++) for (int z = -6; z <= 6; z++) g.mark(cx + x, cz + z, G.BUILD); for (int x = -3; x <= 3; x += 3) g.set(cx + x, y - 1, cz, "ochre_froglight");
        Pen b = new Pen(g, cx - 10, y, cz); for (int a = -1; a <= 1; a++) for (int c = 0; c <= 2; c++) { b.set(-1, c, a, "bamboo_mosaic"); if (Math.abs(a) == 1 || c != 1) { b.set(0, c, a, "bamboo_mosaic"); b.set(1, c, a, "stripped_bamboo_block[axis=z]"); } if (a != 0 && !road(cx - 12, cz + a)) b.set(-2, c, a, "spruce_trapdoor[facing=west,open=true]"); } for (int s = -1; s <= 1; s += 2) for (int x = 2; x <= 3; x++) b.set(x, 2, s, "iron_chain[axis=x]");
        b.set(1, 0, -3, "barrel[facing=east]"); b.set(2, 0, -3, "iron_trapdoor[facing=east,open=true]"); b.set(0, 0, -3, "barrel[facing=up]"); b.set(0, 1, -3, LAMP); for (int x = -2; x <= 3; x++) for (int z = -3; z <= 1; z++) if (!road(cx - 10 + x, cz + z)) b.mark(x, z, G.BUILD);
    }
    /** 风向袋：木杆顶端橙白相间的布袋，随风朝东。 */
    static void sock(int x, int y, int z) { g.set(x, y, z, "polished_andesite"); for (int q = 1; q <= 7; q++) g.set(x, y + q, z, "spruce_fence"); g.set(x, y + 8, z, ROD); g.set(x + 1, y + 7, z, "orange_wool"); g.set(x + 2, y + 7, z, "white_wool"); g.set(x + 3, y + 7, z, "orange_wool"); g.set(x + 4, y + 7, z, "white_wool_slab[type=bottom]"); g.set(x + 5, y + 7, z, "orange_wool_slab[type=bottom]"); g.set(x, y + 3, z + 1, "air"); }
    /** 售票亭：八角条纹布顶，正面柜台，四周一圈铺装 pave。 */
    static void kiosk(Pen p, String a, String b, String pave) {
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) p.set(x, 0, z, pave);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double d = Math.hypot(x, z); int k = Math.floorMod((int) Math.floor((Math.atan2(z, x) / Math.PI + 2) * 4 + .5), 2), ax = Math.abs(x), az = Math.abs(z); String c = k == 0 ? a : b; if (d > 3.7) continue; p.mark(x, z, G.BUILD); for (int y = 1; y <= 8; y++) p.set(x, y, z, "air"); if (Math.max(ax, az) <= 2) p.set(x, 0, z, "stripped_spruce_wood");
            if (ax == 2 && az == 2) p.fill(x, 1, z, x, 3, z, "stripped_birch_log"); else if (z == 2 && ax < 2) p.set(x, 1, z, "barrel[facing=south]"); else if (ax == 2 && az < 2 || z == -2 && ax < 2) { p.fill(x, 1, z, x, 3, z, "birch_planks"); if (ax == 2 && z == 0) p.set(x, 2, z, "glass_pane"); }
            p.set(x, 4, z, d > 2.9 ? c + "_wool_slab[type=bottom]" : c + "_wool"); if (d <= 2.3) p.set(x, 5, z, d > 1.6 ? c + "_wool_slab[type=bottom]" : c + "_wool"); if (d <= 1.1) p.set(x, 6, z, d > .5 ? c + "_wool_slab[type=bottom]" : c + "_wool"); }
        p.set(0, 7, 0, "gold_block"); p.set(0, 8, 0, ROD); p.set(0, 3, 0, LAMP + "[hanging=true]"); for (int s = -1; s <= 1; s += 2) { p.set(s, 1, -1, "barrel[facing=up]"); Txt.shelf(p, s, 2, -1, "south", "birch", s < 0 ? "map" : "spyglass", s < 0 ? "paper" : "compass", s < 0 ? "name_tag" : "leather_helmet"); } p.set(-1, 2, 2, "potted_red_tulip"); p.set(1, 2, 2, "bell[attachment=floor,facing=south]");
    }
    /** 圆形场地边缘的观景栏杆：仅在外侧有明显落差处设置。 */
    static void rim(int cx, int cz, double r, int y, double drop, String bar) {
        for (int x = (int) (cx - r - 1); x <= cx + r + 1; x++) for (int z = (int) (cz - r - 1); z <= cz + r + 1; z++) { double d = Math.hypot(x - cx, z - cz); if (d > r || d <= r - 1 || (g.occ(x, z) & (G.ROAD | G.BUILD)) != 0) continue; double f = (r + 4) / d; int ox = (int) Math.round(cx + (x - cx) * f), oz = (int) Math.round(cz + (z - cz) * f); if (g.hi(ox, oz) > y - drop || road(ox, oz) || !g.air(x, y + 1, z)) continue; int k = (int) Math.floor(Math.atan2(z - cz, x - cx) * r / 6 + 200), k2 = (int) Math.floor((Math.atan2(z - cz, x - cx) * r + 1.05) / 6 + 200); boolean post = k != k2; g.set(x, y, z, "cut_sandstone"); g.set(x, y + 1, z, post ? "cut_sandstone" : bar); if (post) g.set(x, y + 2, z, LAMP); g.mark(x, z, G.BUILD); }
    }
}
