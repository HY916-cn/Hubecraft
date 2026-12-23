package mod;

import lobby.*;

/** 集市共用的小构件：地基、花箱、盆花、陈列架、桌椅与灯具。局部坐标见 Pen。 */
final class MarketKit {
    static final String[] POT = {"potted_red_tulip", "potted_pink_tulip", "potted_azure_bluet", "potted_cornflower", "potted_allium", "potted_poppy", "potted_oxeye_daisy", "potted_flowering_azalea_bush", "potted_fern", "potted_orange_tulip", "potted_white_tulip", "potted_lily_of_the_valley", "potted_dandelion", "potted_blue_orchid"};
    static final String[] LOW = {"poppy", "pink_tulip", "white_tulip", "allium", "azure_bluet", "oxeye_daisy", "cornflower", "red_tulip", "orange_tulip", "lily_of_the_valley", "dandelion"};
    static final String[] TALL = {"peony", "lilac", "rose_bush", "peony"};
    static final String BLOOM = "~flowering_azalea_leaves*3|azalea_leaves*2|cherry_leaves*2", GREEN = "~azalea_leaves*3|flowering_azalea_leaves|oak_leaves*2";
    static int hash(Pen p, int x, int y, int z, int k) { return G.hash(p.wx(x, z), p.wy(y), p.wz(x, z), k); }
    static double rnd(Pen p, int x, int y, int z, int k) { return hash(p, x, y, z, k) / 2147483648.0; }
    static String pick(Pen p, int x, int y, int z, String... s) { return s[hash(p, x, y, z, 61) % s.length]; }

    /** 地块基础：下部勒脚石、室内地面，清空上方并标记占用。 */
    static void lot(Pen p, int x0, int z0, int x1, int z1, int top, String base, String floor) { p.clear(x0, 1, z0, x1, top, z1); p.fill(x0, -5, z0, x1, 0, z1, base); if (floor != null) p.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, floor); p.markRect(x0, z0, x1, z1, G.BUILD); }
    /** 把一格室外地面整平到世界高度 y，顶面用 top。 */
    static void ground(G g, int x, int z, int y, String top) { int h = g.hi(x, z); for (int q = Math.min(h, y); q < y; q++) g.set(x, q, z, "dirt"); for (int q = y + 1; q <= Math.max(h, y) + 3; q++) g.set(x, q, z, "air"); g.set(x, y, z, top); g.h[G.col(x, z)] = y; g.mark(x, z, G.KEEP); }
    /** 双格高花卉。 */
    static void tall(Pen p, int x, int y, int z, String f) { p.set(x, y, z, f + "[half=lower]"); p.set(x, y + 1, z, f + "[half=upper]"); }
    static void lantern(Pen p, int x, int y, int z) { p.set(x, y, z, "lantern[hanging=true]"); }
    /** 自天花板垂下的灯：chain 节链条接灯笼。 */
    static void pendant(Pen p, int x, int y, int z, int chain, String chainOf, String lamp) { for (int i = 0; i < chain; i++) p.set(x, y - i, z, chainOf); p.set(x, y - chain, z, lamp + "[hanging=true]"); }
    /** 三开间门洞：两侧门扇贴边敞开，中间通行。 */
    static void openDoors(Pen p, int xl, int xr, int y, int z, String wood) { for (int j = 0; j < 2; j++) { String h = j == 0 ? "lower" : "upper"; p.set(xl, y + j, z, wood + "_door[facing=north,half=" + h + ",hinge=left,open=true]"); p.set(xr, y + j, z, wood + "_door[facing=north,half=" + h + ",hinge=right,open=true]"); } }
    /** 盆花：在已铺好的架板上按密度摆放。 */
    static void pots(Pen p, int x1, int x2, int y, int z1, int z2, double dens, String... of) { String[] s = of.length > 0 ? of : POT; for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) if (rnd(p, x, y, z, 62) < dens) p.set(x, y, z, pick(p, x, y, z, s)); }
    /** 种植箱：苔土一格，可在 face 所示方向加木挡板；花由调用者种。 */
    static void soil(Pen p, int x, int y, int z) { p.set(x, y, z, "moss_block"); }
    /** 花束：在苔土上种一株，tall 为高花比例。 */
    static void bloom(Pen p, int x, int y, int z, double tall) { if (rnd(p, x, y, z, 63) < tall && p.air(x, y + 1, z)) tall(p, x, y, z, pick(p, x, y, z, TALL)); else p.set(x, y, z, pick(p, x, y, z, LOW)); }
    /** 只在空气处补叶团。 */
    static void leaves(Pen p, double cx, double cy, double cz, double rx, double ry, double rz, String mat) { for (int x = (int) Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) for (int y = (int) Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) for (int z = (int) Math.floor(cz - rz); z <= Math.ceil(cz + rz); z++) { double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz; if (a * a + b * b + c * c <= 1.02 - .35 * rnd(p, x, y, z, 64)) p.setIfAir(x, y, z, mat); } }
}
