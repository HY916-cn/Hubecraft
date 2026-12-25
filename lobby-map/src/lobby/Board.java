package lobby;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 全岛牌面的登记、安装与核对：画法见 Face，图标、颜色与字体见 Theme，这里只管位置与支架。
 * 贴墙用 wall（在两端之间居中）与 at（世界坐标）；立在路边用 way（方向牌）与 medal（景点圆章）；垂直于店面的小圆章用 blade；悬空的双面牌用 both；铺在地上用 ground。
 * 支架为方块展示实体（标签 lobby_board），按地段分为海滨、山林、城区三种。牌面在生成结束时统一绘制并挂出，节日主题可在此之前改名。
 */
public final class Board {
    /** 环岛铁路的六座车站，按行车顺序：名称、轨道中心坐标。 */
    static final Object[][] STATION = {{"中央广场站", 33, 57}, {"港湾站", 110, 92}, {"山丘站", 159, -48}, {"后花园站", 40, -131}, {"林谷站", -159, -14}, {"沙滩站", -125, 99}};
    /** 一块牌：(x,y,z) 为看牌者左下角的一格，铺在地上时为西北角；f 为朝向；on 为 w 贴墙、f 悬空或立式、g 地面。 */
    public record Placed(int x, int y, int z, String f, String kind, String name, int w, int h, char on) { /** 是否平铺在地面或顶棚。 */ public boolean flat() { return on == 'g' || on == 'c'; } }
    public static final List<Placed> PLACED = new ArrayList<>();
    /** 节日主题换过的名称，海岛地图与线路图一并更换。 */
    static final Map<String, String> RENAMED = new HashMap<>();
    /** 牌面以外需要看得清的陈设，如信号灯：前方视线同样清去草木。 */
    static final List<Placed> SIGHT = new ArrayList<>();
    public static void sight(int x, int y, int z, String f, int w, int h) { SIGHT.add(new Placed(x, y, z, f, "", "", w, h, 'f')); }
    static void reset() { PLACED.clear(); SIGHT.clear(); RENAMED.clear(); }

    // ---------- 方位 ----------
    /** 看牌者的右手方向与牌面前方。 */
    public static int[] right(String f) { return switch (f) { case "south" -> new int[]{1, 0}; case "north" -> new int[]{-1, 0}; case "east" -> new int[]{0, -1}; default -> new int[]{0, 1}; }; }
    public static int[] ahead(String f) { return switch (f) { case "south" -> new int[]{0, 1}; case "north" -> new int[]{0, -1}; case "east" -> new int[]{1, 0}; default -> new int[]{-1, 0}; }; }
    static String back(String f) { return switch (f) { case "south" -> "north"; case "north" -> "south"; case "east" -> "west"; default -> "east"; }; }
    static int yaw(String f) { return switch (f) { case "south" -> 0; case "west" -> 90; case "north" -> 180; case "east" -> 270; default -> 0; }; }

    // ---------- 登记 ----------
    static void add(G g, Placed b) { PLACED.add(b); if (b.on == 'c') return; int[] r = right(b.f); for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) { int x = b.x + (b.flat() ? i : r[0] * i), y = b.flat() ? b.y : b.y + j, z = b.z + (b.flat() ? j : r[1] * i); if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); } }
    /** 贴墙，世界坐标：(x,y,z) 为看牌者左下角、墙面之外的一格。 */
    public static void at(G g, int x, int y, int z, String f, String kind, String name, int w, int h) { add(g, new Placed(x, y, z, f, kind, name, w, h, 'w')); }
    /** 贴墙：两点为门洞或墙面的左右两端（画笔局部坐标，牌面所在的一层空格），y 为下沿，牌面与两端中线对齐。 */
    public static void wall(Pen p, int x1, int z1, int x2, int z2, int y, String facing, String kind, String name, int w, int h) {
        int ax = p.wx(x1, z1), az = p.wz(x1, z1), bx = p.wx(x2, z2), bz = p.wz(x2, z2); String f = p.dir(facing); int[] r = right(f); if ((bx - ax) * r[0] + (bz - az) * r[1] < 0) { int t = ax; ax = bx; bx = t; t = az; az = bz; bz = t; } int span = Math.abs(bx - ax) + Math.abs(bz - az) + 1, o = Math.floorDiv(span - w, 2); if ((span - w) % 2 != 0) System.err.println("  !! 牌面与墙面中线差半格 " + kind + " " + name); at(p.g, ax + r[0] * o, p.wy(y), az + r[1] * o, f, kind, name, w, h);
    }
    /** 悬空的双面牌：正面按 at 的规则，背面贴着同一条方块边线；背面的种类与名称可以不同。 */
    public static void both(G g, int x, int y, int z, String f, String kind, String name, String rear, String as, int w, int h) { int[] r = right(f), n = ahead(f); add(g, new Placed(x, y, z, f, kind, name, w, h, 'f')); add(g, new Placed(x + r[0] * (w - 1) - n[0], y, z + r[1] * (w - 1) - n[1], back(f), rear, as, w, h, 'f')); }
    /** 铺在地上：(x,z) 为西北角，y 为地面以上的一格，画面上方朝北。 */
    public static void ground(G g, int x, int y, int z, String kind, String name, int w, int h) { add(g, new Placed(x, y, z, "up", kind, name, w, h, 'g')); }

    /** 挂在顶棚：(x,z) 为西北角，y 为顶棚以下的一格，画面上方朝南；上方不是实心方块或本格已被占用的图块不挂。 */
    public static void ceiling(G g, int x, int y, int z, String kind, String name, int w, int h) { add(g, new Placed(x, y, z, "down", kind, name, w, h, 'c')); }

    // ---------- 支架 ----------
    public static int floor(G g, int x, int z) { int y = g.hi(x, z); while (g.get(x, y + 1, z).isSolidRender() && y < g.hi(x, z) + 3) y++; return y; }
    /** 展示实体：以 (x,y,z) 为原点，side 向看牌者右手、up 向上、out 向牌面前方。 */
    public record Frame(G g, double x, double y, double z, String f, String tag) {
        public Frame(G g, double x, double y, double z, String f) { this(g, x, y, z, f, "lobby_board"); }
        public Frame put(double side, double up, double out, double w, double h, double d, double roll, String block) { return lit(side, up, out, w, h, d, roll, block, false); }
        /** 同 put，on 为真时自发光。 */
        public Frame lit(double side, double up, double out, double w, double h, double d, double roll, String block, boolean on) { int[] r = right(f), n = ahead(f); Txt.block(g, tag, x + r[0] * side + n[0] * out, y + up, z + r[1] * side + n[1] * out, w, h, d, switch (f) { case "south" -> 0; case "west" -> -90; case "north" -> 180; default -> 90; }, roll, block, on ? "brightness:{sky:15,block:15}," : ""); return this; }
    }
    /** 立柱：自地面高 t，海滨为白木柱缠麻绳、铜绿帽，山林为原木柱、石墩与小木檐，城区为铜绿细柱与金球。返回柱半宽。 */
    static double post(Frame q, String style, double t) {
        switch (style) {
            case "海滨" -> { q.put(0, t / 2, 0, .2, t, .2, 0, "stripped_pale_oak_log").put(0, .1, 0, .42, .2, .42, 0, "smooth_sandstone").put(0, .62, 0, .245, .15, .245, 0, "stripped_oak_wood").put(0, t - .24, 0, .245, .15, .245, 0, "stripped_oak_wood").put(0, t + .035, 0, .32, .07, .32, 0, "waxed_oxidized_cut_copper").put(0, t + .12, 0, .16, .1, .16, 0, "waxed_oxidized_copper"); return .1; }
            case "山林" -> { q.put(0, t / 2, 0, .25, t, .25, 0, "stripped_spruce_log").put(0, .15, 0, .52, .3, .52, 0, "cobblestone").put(-.25, t + .02, 0, .64, .07, .62, 32, "dark_oak_planks").put(.25, t + .02, 0, .64, .07, .62, -32, "dark_oak_planks"); return .125; }
            default -> { q.put(0, t / 2, 0, .15, t, .15, 0, "waxed_oxidized_copper").put(0, .2, 0, .32, .4, .32, 0, "waxed_oxidized_cut_copper").put(0, .44, 0, .22, .08, .22, 0, "waxed_copper_block").put(0, t + .02, 0, .22, .05, .22, 0, "waxed_copper_block").put(0, t + .14, 0, .17, .17, .17, 45, "gold_block"); return .075; }
        }
    }
    /** 立在柱顶的海鸥，头朝 f 的右手方向，(x,y,z) 为脚下。 */
    static void gull(G g, double x, double y, double z, String f) { new Frame(g, x, y, z, f).put(0, .25, 0, .42, .22, .22, 10, "white_concrete").put(.2, .36, 0, .13, .26, .13, -14, "white_concrete").put(.26, .5, 0, .19, .17, .17, 0, "white_concrete").put(.4, .475, 0, .13, .06, .06, 0, "orange_concrete").put(.29, .52, 0, .04, .04, .18, 0, "black_concrete").put(-.06, .3, 0, .36, .13, .26, 10, "light_gray_concrete").put(-.29, .24, 0, .2, .06, .15, 14, "light_gray_concrete").put(-.39, .22, 0, .08, .05, .13, 14, "black_concrete").put(.02, .07, .055, .035, .14, .035, 0, "orange_concrete").put(.02, .07, -.055, .035, .14, .035, 0, "orange_concrete").put(.05, .01, .055, .1, .02, .07, 0, "orange_concrete").put(.05, .01, -.055, .1, .02, .07, 0, "orange_concrete"); }
    static void keep(G g, int x, int z, String f, int from, int to, int y, int y0, int y1) { int[] r = right(f), n = ahead(f); for (int i = from; i <= to; i++) for (int d = -1; d <= 2; d++) { int X = x + r[0] * i + d * n[0], Z = z + r[1] * i + d * n[1]; g.mark(X, Z, G.KEEP); if (d == 0 || d == 1) for (int v = y + 1; v <= y1; v++) if (!g.air(X, v, Z) && !g.get(X, v, Z).isSolidRender() && (v >= y0 || !G.name(g.get(X, v, Z)).matches("short_grass|fern|.*(button|carpet|slab|tulip|daisy|poppy|bluet|dandelion|petals)"))) g.set(X, v, Z, G.AIR); } }
    static void onroad(G g, double x, double z, String s) { int X = (int) Math.floor(x), Z = (int) Math.floor(z); if ((g.occ(X, Z) & (G.ROAD | G.RAIL | G.WATER)) != 0) System.err.println("  !! 立柱占路 " + s + " " + X + "," + Z); }

    /** 方向牌：一根立柱上自上而下钉着几块彩色箭头板。行首 ← 或行尾 → 定朝向，行首 ↑ 为直行；(x,z) 为立柱一排的中间格，bird 为真时柱顶停一只海鸥。 */
    public static void way(G g, int x, int z, String f, String style, boolean bird, String... line) {
        int[] r = right(f), n = ahead(f); int h = line.length, y = -999; for (int i = -1; i <= 2; i++) y = Math.max(y, floor(g, x + r[0] * i, z + r[1] * i)); int y0 = y + 3; keep(g, x, z, f, -1, 2, y, y0, y0 + h); for (int j = 0; j < h; j++) add(g, new Placed(x - r[0] + n[0], y0 + h - 1 - j, z - r[1] + n[1], f, "方向", line[j], 4, 1, 'f'));
        double cx = x + .5 + r[0] * .5 + n[0] * .5, cz = z + .5 + r[1] * .5 + n[1] * .5, back = style.equals("山林") ? .2 : .175; double px = cx - n[0] * back, pz = cz - n[1] * back; int b = floor(g, (int) Math.floor(px), (int) Math.floor(pz)) + 1; onroad(g, px, pz, String.join(" / ", line)); post(new Frame(g, px, b, pz, f), style, y0 + h + .22 - b); if (bird) gull(g, px, y0 + h + .22 + (style.equals("海滨") ? .17 : .1), pz, f);
    }
    /** 方向板的木背板，随牌面长短与箭头方向而定。 */
    static void plank(G g, Placed b) { int[] r = right(b.f), n = ahead(b.f); double u = 1 / 128.0; double[] s = Sign.span(text(b.name), side(b.name)); int d = side(b.name); double a = s[0] + (d < 0 ? Sign.TIP : 0) + 3, e = s[1] - (d > 0 ? Sign.TIP : 0) - 3; Frame q = new Frame(g, b.x + .5 + r[0] * 1.5 - n[0] * .5, b.y + .5, b.z + .5 + r[1] * 1.5 - n[1] * .5, b.f); q.put(((a + e) / 2 - 256) * u, 0, -.045, (e - a) * u, 100 * u, .05, 0, "stripped_spruce_wood"); if (d != 0) q.put(((d > 0 ? e : a) - 256) * u, 0, -.045, 70 * u, 70 * u, .046, 45, "stripped_spruce_wood"); }
    /** 景点圆章：立柱、横臂与斜撑，下悬一枚 2×2 的双面珐琅圆牌；(x,z) 为立柱所在格，side 为圆牌在柱的右侧（1）或左侧（-1）。 */
    public static void medal(G g, int x, int z, String f, String style, int side, String name) {
        int[] r = right(f), n = ahead(f); int k0 = side > 0 ? 1 : -2, y = -999; for (int i = Math.min(0, k0); i <= Math.max(0, k0 + 1); i++) for (int d = 0; d < 2; d++) y = Math.max(y, floor(g, x + r[0] * i + n[0] * d, z + r[1] * i + n[1] * d)); int y0 = y + 3; keep(g, x, z, f, Math.min(0, k0), Math.max(0, k0 + 1), y, y0, y0 + 2); both(g, x + r[0] * k0 + n[0], y0, z + r[1] * k0 + n[1], f, "圆章", name, "圆章", name, 2, 2);
        double px = x + .5 + n[0] * .5, pz = z + .5 + n[1] * .5; int b = Math.max(floor(g, x, z), floor(g, x + n[0], z + n[1])) + 1; onroad(g, x + .5, z + .5, name); double top = y0 + 2.26 - b; String iron = style.equals("山林") ? "stripped_spruce_log" : style.equals("海滨") ? "stripped_pale_oak_log" : "waxed_oxidized_copper", rod = style.equals("城区") ? "waxed_copper_block" : "stripped_oak_wood"; Frame q = new Frame(g, px, b, pz, f); post(q, style, top + .3);
        q.put(side * 1.28, top, 0, 2.56, .12, .12, 0, iron).put(side * .34, top - .3, 0, .09, .78, .09, side * -45, iron).put(side * 1.0, top - .24, 0, .05, .4, .05, 0, rod).put(side * 2.0, top - .24, 0, .05, .4, .05, 0, rod).put(side * 2.6, top, 0, .1, .2, .2, 0, rod);
    }
    /** 站台展板：象牙白细柱、海军蓝柱脚与横梁、金色柱头，双面。(x,z) 为看牌者左端的一格，y0 为牌面下沿，y 为台面以上一格。 */
    public static void stand(G g, int x, int y, int z, String f, int y0, String kind, String name, String rear, String as, int w, int h) {
        int[] r = right(f), n = ahead(f); both(g, x + n[0], y0, z + n[1], f, kind, name, rear, as, w, h); Frame q = new Frame(g, x + .5 + r[0] * (w - 1) / 2.0 + n[0] * .5, y, z + .5 + r[1] * (w - 1) / 2.0 + n[1] * .5, f); double t = y0 + h - y, m = w / 2.0 + .1; for (int s = -1; s <= 1; s += 2) q.put(s * m, t / 2, 0, .2, t, .2, 0, "smooth_quartz").put(s * m, .22, 0, .34, .44, .34, 0, "blue_concrete").put(s * m, .47, 0, .25, .06, .25, 0, "gold_block").put(s * m, t + .22, 0, .2, .2, .2, 45, "gold_block"); q.put(0, t + .06, 0, w + .42, .12, .16, 0, "blue_concrete").put(0, y0 - y - .05, 0, w, .1, .12, 0, "blue_concrete");
    }
    /** 平交道口标志：斜十字板立在海军蓝与白相间的柱上，双面；(x,z) 为立柱所在格。 */
    public static void cross(G g, int x, int z, String f) { int[] r = right(f), n = ahead(f); int b = Math.max(floor(g, x, z), floor(g, x + n[0], z + n[1])) + 1; both(g, x + n[0], b + 2, z + n[1], f, "道口", "列车", "道口", "列车", 2, 2); Frame q = new Frame(g, x + .5 + r[0] * .5 + n[0] * .5, b, z + .5 + r[1] * .5 + n[1] * .5, f); q.put(0, .16, 0, .44, .32, .44, 0, "polished_andesite"); for (int i = 0; i < 4; i++) q.put(0, .32 + .55 * (i + .5), 0, .15, .55, .15, 0, i % 2 == 0 ? "blue_concrete" : "smooth_quartz"); }
    /** 海报柱：2×2 的白柱，铜绿柱脚与挑檐，四面各贴一张 2×3 的海报，依次朝南、西、北、东；(x,z) 为柱身西北角。 */
    public static void column(G g, int x, int z, String... p) {
        int y = -999; for (int i = -1; i <= 2; i++) for (int j = -1; j <= 2; j++) y = Math.max(y, floor(g, x + i, z + j)); Pen w = new Pen(g, 0, 0, 0); w.markRect(x - 1, z - 1, x + 2, z + 2, G.BUILD); w.clear(x - 1, y + 1, z - 1, x + 2, y + 7, z + 2); w.fill(x, y + 1, z, x + 1, y + 1, z + 1, "waxed_oxidized_cut_copper"); w.fill(x, y + 2, z, x + 1, y + 4, z + 1, "smooth_quartz"); w.stairRing(x - 1, y + 5, z - 1, x + 2, z + 2, "waxed_oxidized_cut_copper", "top"); w.fill(x, y + 5, z, x + 1, y + 5, z + 1, "waxed_oxidized_copper"); w.stairRing(x, y + 6, z, x + 1, z + 1, "waxed_oxidized_cut_copper", "bottom");
        at(g, x, y + 2, z + 2, "south", "海报", p[0], 2, 3); at(g, x - 1, y + 2, z, "west", "海报", p[1], 2, 3); at(g, x + 1, y + 2, z - 1, "north", "海报", p[2], 2, 3); at(g, x + 2, y + 2, z + 1, "east", "海报", p[3], 2, 3); new Frame(g, x + 1, y + 7, z + 1, "south").put(0, .08, 0, .7, .3, .7, 0, "waxed_oxidized_copper").put(0, .3, 0, .34, .16, .34, 0, "waxed_copper_block").put(0, .5, 0, .26, .26, .26, 45, "gold_block");
    }
    /** 旗杆：细白杆、铜绿杆座与金球，横臂下悬一面 1×2 的双面燕尾旗；(x,z) 为杆所在格，side 为旗在杆的右侧（1）或左侧（-1）。 */
    public static void mast(G g, int x, int z, String f, int side, String name) {
        int[] r = right(f), n = ahead(f); int fx = x + r[0] * side, fz = z + r[1] * side, y0 = Math.max(floor(g, x, z), floor(g, fx, fz)) + 4, b = Math.max(floor(g, x, z), floor(g, x + n[0], z + n[1])) + 1; g.mark(x, z, G.KEEP); g.mark(x + n[0], z + n[1], G.KEEP); both(g, fx + n[0], y0, fz + n[1], f, "旗", name, "旗", name, 1, 2);
        double top = y0 + 2.3 - b; new Frame(g, x + .5 + n[0] * .5, b, z + .5 + n[1] * .5, f).put(0, top / 2, 0, .12, top, .12, 0, "smooth_quartz").put(0, .16, 0, .36, .32, .36, 0, "waxed_oxidized_cut_copper").put(0, top + .1, 0, .2, .2, .2, 45, "gold_block").put(side * .78, y0 + 1.94 - b, 0, 1.56, .07, .07, 0, "waxed_oxidized_copper");
    }
    /** 店面侧挂的小圆章，双面，垂直于墙：(x,y,z) 为墙外的一格，f 为墙面朝向；圆章贴在该格看墙者左侧的边线上。 */
    public static void blade(G g, int x, int y, int z, String f, String name) {
        int[] r = right(f), n = ahead(f); String e = r[0] > 0 ? "east" : r[0] < 0 ? "west" : r[1] > 0 ? "south" : "north"; both(g, x, y, z, e, "圆章", name, "圆章", name, 1, 1); double px = x + .5 - r[0] * .5 - n[0] * .5, pz = z + .5 - r[1] * .5 - n[1] * .5, m = (g.get(x - n[0], y + 1, z - n[1]).isSolidRender() ? .1 : 0) - (g.get(x - r[0] - n[0], y + 1, z - r[1] - n[1]).isSolidRender() ? .1 : 0); new Frame(g, px, y, pz, f).put(0, 1.1, .55, .07, .07, 1.1, 0, "waxed_oxidized_copper").put(m, 1.1, .03, .24, .34, .06, 0, "waxed_oxidized_cut_copper").put(0, 1.03, .3, .04, .1, .04, 0, "waxed_copper_block").put(0, 1.03, .7, .04, .1, .04, 0, "waxed_copper_block").put(0, 1.1, 1.12, .11, .11, .11, 45, "gold_block");
    }

    /** 清去牌前挡住视线的高草、花丛与枝叶：自正前方 3 至 10 格处的眼睛向整块牌面看去，途中遇到的一律去掉。 */
    static void trim(G g) {
        List<Placed> all = new ArrayList<>(PLACED); all.addAll(SIGHT); int n = 0; for (Placed b : all) { if (b.flat()) continue; int[] r = right(b.f), a = ahead(b.f); int cx = b.x + r[0] * (b.w / 2), cz = b.z + r[1] * (b.w / 2); for (int d = 3; d <= 10; d++) { int ex = cx + a[0] * d, ez = cz + a[1] * d, y = b.y + b.h; while (y > b.y - 12 && (clear(g, ex, y - 1, ez) || plant(g, ex, y - 1, ez))) y--; double eye = y + 1.62; for (double u = 0; u <= b.w; u += .5) for (double v = 0; v <= b.h; v += .5) { double tx = b.x + .5 + r[0] * (u - .5), tz = b.z + .5 + r[1] * (u - .5), ty = b.y + v; int m = d * 4; for (int k = 0; k < m; k++) { double t = (double) k / m; int x = (int) Math.floor(ex + .5 + (tx - ex - .5) * t), q = (int) Math.floor(eye + (ty - eye) * t), z = (int) Math.floor(ez + .5 + (tz - ez - .5) * t); if (clear(g, x, q, z)) continue; if (!plant(g, x, q, z)) break; for (int e = -1; e <= 1; e++) if (e == 0 || G.name(g.get(x, q + e, z)).equals(G.name(g.get(x, q, z))) && G.name(g.get(x, q, z)).matches(TALL)) { if (e != 0) g.set(x, q + e, z, G.AIR); } g.set(x, q, z, G.AIR); n++; } } } }
        System.err.println("  牌前清去遮挡的草木 " + n + " 格");
    }
    static final String TALL = "tall_grass|large_fern|rose_bush|lilac|peony|sunflower|pitcher_plant";
    public static boolean plant(G g, int x, int y, int z) { String n = G.name(g.get(x, y, z)); return n.matches(TALL + "|short_grass|fern|bush|firefly_bush|sweet_berry_bush|vine") || n.endsWith("_leaves") && !n.contains("azalea"); }

    // ---------- 改名 ----------
    static int side(String s) { return s.startsWith("←") ? -1 : s.endsWith("→") ? 1 : 0; }
    static String text(String s) { return s.replaceAll("[←→↑]", "").strip(); }
    /** 换名：全图以 from 为名的牌都改为 to，位置与支架不变；没有这样的牌时返回 false。 */
    public static boolean rename(String from, String to) { RENAMED.put(from, to); boolean any = false; for (int i = 0; i < PLACED.size(); i++) { Placed b = PLACED.get(i); if (!text(b.name).equals(from)) continue; PLACED.set(i, new Placed(b.x, b.y, b.z, b.f, b.kind, b.name.replace(from, to), b.w, b.h, b.on)); any = true; } return any; }

    // ---------- 挂出 ----------
    /** 绘制全部牌面，切成 128×128 的地图数据并挂出展示框；内容相同的图块共用一个编号，全透明的图块不挂。 */
    static void paint(G g, boolean winter) {
        MapArt.MAPS.clear(); MapArt.palette(); Scene.winter = winter; g.ents.removeIf(e -> e.startsWith("{id:\"minecraft:glow_item_frame\"") && e.contains("lobby_board")); Map<String, int[][]> art = new HashMap<>(); Map<String, Integer> id = new HashMap<>(); Atlas[] map = new Atlas[1]; int n = 0;
        for (Placed b : PLACED) {
            int[][] q = art.computeIfAbsent(b.kind + "|" + b.name + "|" + b.w + "|" + b.h, s -> { BufferedImage im; if (b.kind.equals("海岛地图")) { if (map[0] == null) { map[0] = new Atlas(g, winter); map[0].paint(); } im = map[0].finish(b.name); } else { Ink k = new Ink(b.w * 128, b.h * 128); Face.draw(k, b.kind, b.name); im = k.done(); } return MapArt.quant(im); }); int[] r = right(b.f); if (b.kind.equals("方向")) plank(g, b);
            for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) {
                byte[] t = MapArt.tile(q, i, j); if (t == null) continue; boolean flat = b.flat(), top = b.on == 'c'; int x = b.x + (flat ? i : r[0] * i), y = flat ? b.y : b.y + b.h - 1 - j, z = b.z + (top ? b.h - 1 - j : flat ? j : r[1] * i); if (top && (!free(g, x, y, z) || !g.get(x, y + 1, z).isSolidRender())) continue; n++; Integer m = id.get(new String(t, StandardCharsets.ISO_8859_1)); if (m == null) { m = id.size(); id.put(new String(t, StandardCharsets.ISO_8859_1), m); MapArt.MAPS.put(m, t); }
                g.ents.add("{id:\"minecraft:glow_item_frame\",Pos:[" + Txt.f(x + .5) + "," + Txt.f(y + .5) + "," + Txt.f(z + .5) + "],block_pos:[I;" + x + "," + y + "," + z + "],Rotation:[" + Txt.ff(yaw(b.f)) + "," + (top ? "90f" : flat ? "-90f" : "0f") + "],Facing:" + Txt.dir(b.f) + "b,Fixed:1b,Invisible:1b,Invulnerable:1b,ItemDropChance:0f,Tags:[\"lobby_board\"],Item:{id:\"minecraft:filled_map\",count:1,components:{\"minecraft:map_id\":" + m + "}}}");
            }
        }
        System.err.println("  牌面 " + PLACED.size() + " 块，展示框 " + n + " 个，地图 " + id.size() + " 张");
    }

    // ---------- 核对 ----------
    /** 全部竖直牌面所占的格子与朝向：{x, y, z, 前方 x, 前方 z}。 */
    public static List<int[]> cells() { List<int[]> o = new ArrayList<>(); for (Placed b : PLACED) if (!b.flat()) { int[] r = right(b.f), n = ahead(b.f); for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) o.add(new int[]{b.x + r[0] * i, b.y + j, b.z + r[1] * i, n[0], n[1]}); } return o; }
    /** 全图完成后逐块核对：背板完整、牌面无遮、离地高度、正前方 6 格与 12 格处的视线。 */
    static void check(G g) {
        for (Placed b : PLACED) {
            String s = "  牌 " + b.kind + " " + b.name + "  " + b.w + "×" + b.h + " 朝" + b.f + " " + b.x + "," + b.y + "," + b.z; if (b.on == 'c') { System.err.println(s); continue; } if (b.on == 'g') { int bad = 0; for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) if (!g.air(b.x + i, b.y, b.z + j) || !g.get(b.x + i, b.y - 1, b.z + j).isSolidRender()) bad++; System.err.println(s + (bad > 0 ? "  !! 地面不平整 " + bad + " 格" : "")); continue; }
            int[] r = right(b.f), n = ahead(b.f); int open = 0, busy = 0, low = 0; String by = ""; for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) { int x = b.x + r[0] * i, y = b.y + j, z = b.z + r[1] * i; if (b.on == 'f' ? !free(g, x - n[0], y, z - n[1]) : !g.get(x - n[0], y, z - n[1]).isSolidRender()) open++; if (!free(g, x, y, z)) { busy++; by = G.name(g.get(x, y, z)); } }
            int cx = b.x + r[0] * (b.w / 2), cz = b.z + r[1] * (b.w / 2); while (low < 12 && clear(g, cx + n[0], b.y - 1 - low, cz + n[1])) low++; int hit = 0, all = 0;
            for (int d : new int[]{6, 12}) for (double u = .5; u < b.w; u++) for (double v = .5; v < b.h; v++) { double tx = b.x + .5 + r[0] * (u - .5) + n[0] * .3, tz = b.z + .5 + r[1] * (u - .5) + n[1] * .3, ty = b.y + v, ex = b.x + .5 + r[0] * (b.w - 1) / 2.0 + n[0] * d, ez = b.z + .5 + r[1] * (b.w - 1) / 2.0 + n[1] * d, ey = b.y - low + 1.62; all++; int m = d * 5; for (int k = 0; k < m; k++) { double t = (double) k / m; int x = (int) Math.floor(ex + (tx - ex) * t), y = (int) Math.floor(ey + (ty - ey) * t), z = (int) Math.floor(ez + (tz - ez) * t); if (!clear(g, x, y, z)) { hit++; by = G.name(g.get(x, y, z)) + "(" + x + "," + y + "," + z + ")"; break; } } }
            System.err.println(s + " 离地" + low + (open > 0 ? b.on == 'f' ? "  !! 牌背被方块占住 " + open + " 格" : "  !! 背后不是完整墙面 " + open + " 格" : "") + (busy > 0 ? "  !! 牌面被方块占住 " + busy + " 格 " + by : "") + (hit * 5 > all ? "  !! 正前方视线被挡 " + hit * 100 / all + "% " + by : ""));
        }
    }
    /** 该点是否落在某块牌正前方 12 格的视野里；沿路灯具据此让开。 */
    public static boolean faces(int x, int y, int z) { for (Placed b : PLACED) { if (b.flat()) continue; int[] r = right(b.f), n = ahead(b.f); int d = (x - b.x) * n[0] + (z - b.z) * n[1], s = (x - b.x) * r[0] + (z - b.z) * r[1]; if (d > 0 && d <= 12 && s >= -1 && s <= b.w && y >= b.y - 2 && y <= b.y + b.h) return true; } return false; }
    /** 空气与不可见的屏障、光源方块，都不遮牌面。 */
    static boolean free(G g, int x, int y, int z) { return g.air(x, y, z) || G.name(g.get(x, y, z)).matches("barrier|light"); }
    static boolean clear(G g, int x, int y, int z) { if (g.air(x, y, z)) return true; String n = G.name(g.get(x, y, z)); return n.equals("light") || n.equals("barrier") || n.equals("snow") || n.endsWith("carpet") || n.contains("glass"); }
}
