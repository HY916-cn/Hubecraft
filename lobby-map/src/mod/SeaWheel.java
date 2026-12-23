package mod;

import lobby.*;
import java.util.function.DoubleBinaryOperator;

/** 栈桥尽头的观景摩天轮：双圈轮缘、十二个彩色轿厢，最低处的轿厢南北敞开，可由台座走入。 */
final class SeaWheel {
    static final int CX = 0, CZ = 205, DECK = 65, FLOOR = 69, R = 16, CY = FLOOR + 4 + R;
    static final String[] CAB = {"red", "orange", "yellow", "lime", "cyan", "blue", "light_blue", "purple", "magenta", "pink", "yellow", "orange"};

    static void build(G g, Terrain t) {
        Pen w = SeaKit.world(g).at(CX, 0, CZ); deck(g, w); podium(w); wheel(w); frame(w);
        Txt.stand(w, -4, DECK + 1, -10, "north", "pale_oak", "black", true, "海湾摩天轮", "登上台座", "走进轿厢看海"); Meta.add("poi", "海湾摩天轮", CX + .5, FLOOR + 1, CZ + .5, 180, "栈桥尽头的观景摩天轮，最低处的轿厢可以走进去"); Meta.add("view", "栈桥尽头观海台", CX + .5, DECK + 1, CZ + 10.5, 0, "面向外海群岛");
    }

    /** 圆形平台：放射拼花、栏杆、灯柱与桩基。 */
    static void deck(G g, Pen w) {
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            double d = Math.hypot(x, z); if (d > 13.4) continue; double a = Math.toDegrees(Math.atan2(z, x)); int sec = Math.floorMod((int) Math.floor((a + 11.25) / 22.5), 2);
            w.set(x, DECK, z, d > 12.4 ? "stripped_spruce_wood" : d > 11.4 ? "smooth_quartz" : sec == 0 ? "spruce_planks" : "oak_planks"); w.set(x, DECK - 1, z, d > 12.4 ? "spruce_wood[axis=" + (Math.abs(x) > Math.abs(z) ? "z" : "x") + "]" : "spruce_planks"); w.clear(x, DECK + 1, z, x, DECK + 5, z); w.mark(x, z, G.BUILD);
            if (d > 12.4 && !(z < 0 && Math.abs(x) <= 3)) w.set(x, DECK + 1, z, "pale_oak_fence");
        }
        for (int i = 0; i < 12; i++) { double a = Math.toRadians(i * 30 + 15); int x = (int) Math.round(12.9 * Math.cos(a)), z = (int) Math.round(12.9 * Math.sin(a)); w.set(x, DECK + 1, z, "stripped_pale_oak_wood"); w.set(x, DECK + 2, z, "lantern"); int px = (int) Math.round(11 * Math.cos(a)), pz = (int) Math.round(11 * Math.sin(a)); SeaKit.pile(w, px, DECK - 2, pz, "spruce_wood"); }
        for (int[] q : new int[][]{{6, 0}, {-6, 0}, {0, 6}, {0, -6}, {5, 5}, {-5, 5}, {5, -5}, {-5, -5}}) SeaKit.pile(w, q[0], DECK - 2, q[1], "spruce_wood");
        Kit.bench(w, -1, DECK + 1, 11, 3, "south", "pale_oak"); for (int s : new int[]{-1, 1}) { w.fill(s * 6, DECK + 1, 9, s * 6, DECK + 1, 9, "pale_oak_stairs[facing=north]"); w.set(s * 5, DECK + 1, 9, "pale_oak_stairs[facing=north]"); w.set(s * 9, DECK + 1, 3, "composter[level=8]"); w.set(s * 9, DECK + 2, 3, "flowering_azalea_leaves"); w.set(s * 9, DECK + 1, -3, "composter[level=8]"); w.set(s * 9, DECK + 2, -3, "azalea_leaves"); }
    }
    /** 登轮台座：圆鼓形，南北各一道宽阶。 */
    static void podium(Pen w) {
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z); if (d > 7.4) continue; boolean e = d > 6.4; double a = Math.toDegrees(Math.atan2(z, x)); boolean pil = Math.abs(((a + 360 + 15) % 30) - 15) < 5;
            w.set(x, DECK, z, "smooth_quartz"); for (int y = DECK + 1; y < FLOOR; y++) w.set(x, y, z, !e ? "smooth_quartz" : y == DECK + 1 ? "waxed_oxidized_cut_copper" : pil ? "smooth_quartz" : "white_stained_glass");
            w.set(x, FLOOR, z, e ? "smooth_quartz" : d > 5.2 ? "waxed_oxidized_cut_copper" : (x + z & 1) == 0 ? "polished_diorite" : "smooth_quartz"); if (e) w.set(x, FLOOR + 1, z, "pale_oak_fence");
            if (!e && d > 5.4) w.fill(x, DECK + 2, z, x, DECK + 3, z, "ochre_froglight");
        }
        for (int s : new int[]{-1, 1}) for (int i = 0; i < 4; i++) for (int x = -3; x <= 3; x++) { int z = s * (6 + i), y = FLOOR - i; boolean side = Math.abs(x) == 3; w.fill(x, DECK + 1, z, x, y, z, "smooth_quartz"); w.clear(x, y + 1, z, x, FLOOR + 3, z); if (side) w.set(x, y + 1, z, "pale_oak_fence"); else w.set(x, y, z, (Math.abs(x) == 2 ? "smooth_quartz" : "waxed_oxidized_cut_copper") + "_stairs[facing=" + (s < 0 ? "south" : "north") + "]"); }
        for (int s : new int[]{-1, 1}) for (int x : new int[]{-3, 3}) { w.set(x, DECK + 2, s * 9, "stripped_pale_oak_wood"); w.set(x, DECK + 3, s * 9, "lantern"); }
    }

    static int rx(double r, double deg) { return (int) Math.round(r * Math.sin(Math.toRadians(deg)) + 1e-6); }
    static int ry(double r, double deg) { return (int) Math.round(r * Math.cos(Math.toRadians(deg)) + 1e-6); }

    static final String[] CUT = {"", "[type=bottom]", "[type=top]", "[facing=east]", "[facing=west]", "[facing=east,half=top]", "[facing=west,half=top]", ""}; static final int[] BITS = {0, 3, 12, 11, 7, 14, 13, 15};
    /** 以半格精度描绘 xy 平面内的图形：每格分四象限采样，用整块、半砖与楼梯拼出圆滑轮廓。f 为到图形的有符号距离（内部为负）。 */
    static void trace(Pen w, int x1, int y1, int x2, int y2, int z, String m, DoubleBinaryOperator f) {
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) {
            double[] c = new double[4]; double sum = 0; for (int q = 0; q < 4; q++) { for (int i = 0; i < 9; i++) if (f.applyAsDouble(x - .5 + (q & 1) * .5 + (i % 3 + .5) / 6, y - .5 + (q >> 1) * .5 + (i / 3 + .5) / 6) <= 0) c[q] += 1 / 9.0; sum += c[q]; } if (sum < .3) continue; // 象限：左下、右下、左上、右上
            int b = 0; double best = 99; for (int k = 0; k < 8; k++) { double e = 0; for (int q = 0; q < 4; q++) e += (BITS[k] >> q & 1) == 1 ? 1 - c[q] : c[q] * 1.7; if (e < best - 1e-9) { best = e; b = k; } }
            if (b > 0) w.set(x, y, z, b == 7 ? Kit.full(m) : m + (b < 3 ? "_slab" : "_stairs") + CUT[b]);
        }
    }
    static double seg(double x, double y, double x1, double y1, double x2, double y2) { double dx = x2 - x1, dy = y2 - y1, t = G.clamp(((x - x1) * dx + (y - y1) * dy) / (dx * dx + dy * dy), 0, 1); return Math.hypot(x - x1 - dx * t, y - y1 - dy * t); }

    static void wheel(Pen w) {
        Pen c = w.at(0, CY, 0);
        for (int s : new int[]{-2, 2}) {
            trace(c, -18, -18, 18, 18, s, "white_concrete", (x, y) -> { double d = Math.hypot(x, y), v = Math.min(Math.abs(d - R) - .62, Math.abs(d - R * .5) - .3); for (int i = 0; i < 12; i++) { double a = Math.toRadians(i * 30 + 15); v = Math.min(v, seg(x, y, 0, 0, R * Math.sin(a), R * Math.cos(a)) - .3); } return v; });
            trace(c, -4, -4, 4, 4, s, "waxed_oxidized_cut_copper", (x, y) -> Math.hypot(x, y) - 2.9); for (int i = 0; i < 24; i++) c.set(rx(R, i * 15 + 7.5), ry(R, i * 15 + 7.5), s, "ochre_froglight"); for (int i = 0; i < 12; i++) c.set(rx(R * .5, i * 30 + 15), ry(R * .5, i * 30 + 15), s, "ochre_froglight");
            int o = s > 0 ? 3 : -3; for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) c.set(x, y, o, "smooth_quartz");
        }
        c.fill(0, 0, -4, 0, 0, 4, "polished_deepslate"); c.fill(-1, -1, -1, 1, 1, 1, "white_concrete");
        for (int i = 0; i < 12; i++) { int x = rx(R, i * 30), y = ry(R, i * 30); c.fill(x, y, -1, x, y, 1, "smooth_quartz"); cabin(c.at(x, y - 4, 0), CAB[i], i == 6); }
    }
    /** 轿厢：底板 y=0，篮身、窗带与弧顶，共 4 格高。open 时南北敞开，内设两席对坐。 */
    static void cabin(Pen p, String c, boolean open) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { boolean mid = x == 0 && z == 0; String in = x < 0 ? "east" : "west"; p.set(x, 0, z, x == 0 ? c + "_concrete" : c + "_concrete_stairs[facing=" + in + ",half=top]"); p.set(x, 3, z, x == 0 ? c + "_concrete" : c + "_concrete_stairs[facing=" + in + "]"); if (mid) { p.set(x, 2, z, "ochre_froglight"); continue; } p.set(x, 1, z, c + "_concrete"); p.set(x, 2, z, x != 0 && z != 0 ? "white_concrete" : "white_stained_glass"); }
        if (open) { p.clear(0, 1, -1, 0, 2, 1); for (int x : new int[]{-1, 1}) for (int z = -1; z <= 1; z++) { p.set(x, 1, z, "white_concrete_stairs[facing=" + (x < 0 ? "west" : "east") + "]"); p.set(x, 2, z, z == 0 ? "white_stained_glass_pane" : "pale_oak_fence"); } }
    }
    /** 两侧人字支架，自平台边缘斜撑至轮轴。 */
    static void frame(Pen w) {
        int y0 = DECK + 1; for (int s : new int[]{-1, 1}) {
            for (int k = 0; k < 3; k++) trace(w, -13, y0 + (CY - y0) * k / 3, 13, y0 + (CY - y0) * (k + 1) / 3 - 1, s * (6 - k), "smooth_quartz", (x, y) -> Math.min(seg(x, y, 0, CY, 10.5, y0 - 1), seg(x, y, 0, CY, -10.5, y0 - 1)) - .8);
            for (int m : new int[]{-1, 1}) w.fill(m * 9, DECK + 1, s * 6, m * 11, DECK + 1, s * 6, "waxed_oxidized_cut_copper"); trace(w, -3, CY - 3, 3, CY + 3, s * 4, "waxed_oxidized_cut_copper", (x, y) -> Math.hypot(x, y - CY) - 1.6); w.set(0, CY, s * 4, "ochre_froglight");
        }
    }
}
