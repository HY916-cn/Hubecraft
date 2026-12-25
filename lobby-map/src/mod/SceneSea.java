package mod;

import java.util.ArrayList;
import java.util.List;
import lobby.*;

/** 海湾小景：礁石上的白石海豚群雕、三只泊着的帆船、两只天鹅脚踏船、跳水浮台、泳区浮标与桨板。泳客用的几样只在夏季，冬日版生成时撤下。 */
public final class SceneSea {
    static G g; static final List<String> SUMMER = new ArrayList<>(); static final List<int[]> SOLID = new ArrayList<>(); static final String WHITE = "smooth_quartz", OAK = "stripped_oak_wood", MAST = "stripped_spruce_wood";

    public static void build(G gg, Terrain t) {
        g = gg; SUMMER.clear(); SOLID.clear(); dolphins(29.5, 185.5, -140); sail(47, 197, 160, "red_terracotta", "red_wool"); sail(-37, 205, 200, "warped_planks", "cyan_wool"); sail(19, 236, 25, "blue_terracotta", "blue_wool"); raft(36, 167);
        int from = g.ents.size(); SOLID.clear(); swan(-21, 195, 150, "pink_terracotta"); swan(-26.5, 199.5, 115, "light_blue_terracotta"); floats(); board(22.5, 161, 35, "warped_planks"); board(25.6, 162.6, 62, "red_terracotta"); SUMMER.addAll(g.ents.subList(from, g.ents.size()));
    }
    /** 冬日版：撤下泳区浮标、桨板与天鹅船，船下的屏障还原成海水。 */
    static void winter(G g) { g.ents.removeAll(new java.util.HashSet<>(SUMMER)); for (int[] q : SOLID) g.set(q[0], 62, q[1], "water"); }
    static boolean sea(int x, int z) { return G.name(g.get(x, 62, z)).equals("water") && g.air(x, 63, z) && (g.occ(x, z) & (G.ROAD | G.BUILD | G.KEEP)) == 0; }
    /** 船身踩得住：水面那层在船底范围内放含水屏障。 */
    static void solid(SceneProps o, double s0, double s1, double half) { for (double s = s0; s <= s1; s += .4) for (double k = -half; k <= half + .01; k += .4) { SceneProps q = o.shift(s, 0, k, 0); int x = (int) Math.floor(q.x()), z = (int) Math.floor(q.z()); if (sea(x, z)) { g.set(x, 62, z, "barrier[waterlogged=true]"); SOLID.add(new int[]{x, z}); } } }

    // ---------- 海豚群雕 ----------
    /** 一座露出水面的礁石，三只白石海豚首尾相随跃过铜绿浪花；水下有灯，夜里照亮礁石。 */
    static void dolphins(double cx, double cz, double yaw) {
        int bx = (int) Math.floor(cx), bz = (int) Math.floor(cz); Pen w = new Pen(g, 0, 0, 0); for (int x = bx - 6; x <= bx + 6; x++) for (int z = bz - 6; z <= bz + 6; z++) { double d = Math.hypot((x - bx) * .92, z - bz) + (G.rnd(x, 3, z, 611) - .5) * 1.5; int lo = g.hi(x, z); if (lo > 62 || d > 5.6) continue; int top = d < 1.75 ? 63 : d < 3.0 ? 62 : d < 3.9 ? 60 : d < 4.8 ? 58 : 56; if (top <= lo) continue; w.fill(x, lo, z, x, top, z, "~stone*3|andesite*2|mossy_cobblestone*2|cobblestone*2"); g.mark(x, z, G.KEEP); double q = G.rnd(x, 5, z, 613); if (top == 62 && q < .5) w.set(x, 63, z, q < .2 ? "mossy_cobblestone_slab" : q < .36 ? "andesite_slab" : "stone_slab"); }
        for (int[] q : new int[][]{{-4, -2}, {4, -1}, {0, 5}, {-2, 5}, {1, -5}}) if (G.name(g.get(bx + q[0], 62, bz + q[1])).equals("water")) w.set(bx + q[0], g.hi(bx + q[0], bz + q[1]), bz + q[1], "sea_lantern");
        SceneProps o = new SceneProps(g, cx, 64, cz, yaw).far(2.5); double[] c = {.3, .55, .85, 1.12, .98, .66, .4, .3, .42, .26}; // 浪身由高低不同的立块排成，浪尖翻着白沫
        for (int i = 0; i < c.length; i++) { double u = -2.1 + i * .36, d = 1.55 - Math.abs(i - 3) * .1; o.put(u, c[i] / 2, -.1 + (i % 3 - 1) * .07, .37, c[i], d, 0, i % 2 == 0 ? "waxed_oxidized_copper" : "waxed_oxidized_cut_copper"); if (i % 2 == 1 || i == 4) o.put(u + .04, c[i] + .02, -.1 + (i % 3 - 1) * .2, .33, .07, d * .55, 0, "white_concrete"); }
        o.put(-.72, 1.2, -.1, .42, .1, 1.0, -24, "waxed_oxidized_copper").put(.5, .16, .62, 1.3, .3, .55, 4, "waxed_oxidized_copper").put(.3, .34, .62, .6, .06, .34, 4, "white_concrete"); new SceneProps(g, bx - 2.2, 63, bz + 1.6, 200).far(1.5).gull();
        dolphin(o.shift(.1, 0, 0, 0), -.15, 1.05, 1.75, 158, 42, 1.32); dolphin(o.shift(-.6, 0, -1.05, 13), -.1, .5, 1.5, 158, 50, 1.1); dolphin(o.shift(.95, 0, 1.0, -14), -.1, .1, 1.15, 160, 44, .82);
    }
    /** 一只跃起的海豚，头朝看者右手：(s,u) 为身体弧线的圆心，r 为半径，自尾 a0 度到头 a1 度排八段，每段两块交叠成圆身，再加腹色、吻、鳍与尾叶。k 为大小。 */
    static void dolphin(SceneProps o, double s, double u, double r, double a0, double a1, double k) {
        String back = "quartz_block", belly = "white_concrete"; double[] h = {.13, .23, .34, .43, .47, .46, .4, .3}, w = {.1, .17, .26, .34, .38, .38, .34, .26}; int n = h.length; double step = (a0 - a1) / n, len = Math.toRadians(step) * r * 1.22;
        for (int i = 0; i < n; i++) { double a = a0 - (i + .5) * step, c = Math.cos(Math.toRadians(a)), q = Math.sin(Math.toRadians(a)), e = r - h[i] * k * .34; o.put(s + c * r, u + q * r, 0, len, h[i] * k, w[i] * k * .72, a - 90, back).put(s + c * r, u + q * r, 0, len * .99, h[i] * k * .7, w[i] * k, a - 90, back); if (i > 1) o.put(s + c * e, u + q * e, 0, len * .97, h[i] * k * .36, w[i] * k * .86, a - 90, belly); }
        double b = a1 - Math.toDegrees(.15 * k / r), c = Math.cos(Math.toRadians(b)), q = Math.sin(Math.toRadians(b)); o.put(s + c * (r - .05 * k), u + q * (r - .05 * k), 0, .34 * k, .1 * k, .13 * k, b - 90 - 6, back); double e = a1 + step * .55; o.put(s + Math.cos(Math.toRadians(e)) * (r + .03 * k), u + Math.sin(Math.toRadians(e)) * (r + .03 * k), 0, .05 * k, .05 * k, .28 * k, e - 90, "polished_blackstone");
        double f = a0 - step * 4.1, fc = Math.cos(Math.toRadians(f)), fs = Math.sin(Math.toRadians(f)), fr = r + .32 * k; o.put(s + fc * fr, u + fs * fr, 0, .2 * k, .26 * k, .06 * k, f - 90 + 28, back).put(s + fc * (fr + .13 * k) - fs * -.09 * k * -1, u + fs * (fr + .13 * k) - fc * .0, 0, .12 * k, .2 * k, .05 * k, f - 90 + 42, back);
        double p = a0 - step * 5.7, pr = r - .22 * k; for (int i = -1; i <= 1; i += 2) o.put(s + Math.cos(Math.toRadians(p)) * pr, u + Math.sin(Math.toRadians(p)) * pr, i * .21 * k, .36 * k, .07 * k, .13 * k, p - 90 + 46, back);
        double z = a0 + Math.toDegrees(.08 * k / r), zc = Math.cos(Math.toRadians(z)), zs = Math.sin(Math.toRadians(z)); o.put(s + zc * r, u + zs * r, 0, .2 * k, .06 * k, .36 * k, z - 90, back); double y = a0 + Math.toDegrees(.18 * k / r); for (int i = -1; i <= 1; i += 2) o.put(s + Math.cos(Math.toRadians(y)) * r, u + Math.sin(Math.toRadians(y)) * r, i * .24 * k, .18 * k, .055 * k, .22 * k, y - 90, back);
    }

    // ---------- 帆船 ----------
    /** 单桅小帆船，长 4.4 格，船头朝看者右手：白船身、彩色舷线、橡木甲板与两排座，主帆微微转开，帆上一道彩条。 */
    static void sail(double x, double z, double yaw, String trim, String stripe) {
        SceneProps o = new SceneProps(g, x, 62.5, z, yaw).far(2.5); solid(o, -1.8, 1.8, .4); double[][] hull = {{-1.95, -1.5, 1.08}, {-1.5, .55, 1.38}, {.55, 1.15, 1.22}, {1.15, 1.6, .96}, {1.6, 1.95, .66}, {1.95, 2.25, .34}};
        for (double[] q : hull) { double c = (q[0] + q[1]) / 2, l = q[1] - q[0]; o.put(c, .32, 0, l, .6, q[2], 0, WHITE).put(c, .6, 0, l + .004, .11, q[2] + .05, 0, trim); if (q[2] > .5) o.put(c, .66, 0, l, .03, q[2] - .14, 0, OAK); }
        for (int i = -1; i <= 1; i += 2) o.put(-1.0, .8, i * .46, 1.1, .1, .3, 0, OAK).put(-1.0, .73, i * .46, 1.0, .1, .2, 0, WHITE); o.put(.55, .86, 0, .95, .38, .82, 0, WHITE).put(.55, 1.07, 0, 1.03, .05, .9, 0, trim).put(.4, .9, 0, .16, .15, .83, 0, "cyan_terracotta").put(.75, .9, 0, .16, .15, .83, 0, "cyan_terracotta").bar(-1.9, 1.0, -1.3, 1.08, 0, .05, MAST).put(-2.0, .5, 0, .07, .9, .24, 0, OAK);
        o.put(.15, 3.45, 0, .09, 5.5, .09, 0, MAST).bar(2.2, .7, .18, 5.9, 0, .025, "light_gray_wool").put(-.02, 6.25, 0, .34, .14, .02, 0, stripe).put(.15, 6.2, 0, .04, .3, .04, 0, MAST);
        SceneProps m = o.shift(.15, 0, 0, 14); m.bar(-2.0, 1.42, 0, 1.46, 0, .07, MAST).bar(-1.93, 1.5, -.09, 5.75, 0, .045, "light_gray_wool"); for (int i = 0; i < 13; i++) { double l = 1.84 * (1 - (i + .3) / 13.2); m.put(-.06 - l / 2, 1.68 + i * .315, 0, l, .317, .035, 0, i == 3 || i == 4 ? stripe : "white_wool"); }
        for (int i = 0; i < 11; i++) { double u = 1.12 + i * .315, e = 2.2 - (u - .7) * .388, b = .42 - i * .012; if (e - b > .08) o.put((e + b) / 2, u, .02, e - b, .317, .03, 0, i == 2 ? stripe : "white_wool"); }
    }

    // ---------- 天鹅脚踏船 ----------
    /** 双座天鹅船：白身、三层翎羽的翅膀、弯颈与橙喙，座椅一粉一蓝。 */
    static void swan(double x, double z, double yaw, String seat) {
        SceneProps o = new SceneProps(g, x, 62.55, z, yaw).far(1.8); solid(o, -.9, .9, .4); for (double[] q : new double[][]{{-1.15, -.8, .74}, {-.8, .55, 1.2}, {.55, .9, .92}, {.9, 1.15, .56}}) o.put((q[0] + q[1]) / 2, .34, 0, q[1] - q[0], .56, q[2], 0, WHITE).put((q[0] + q[1]) / 2, .64, 0, q[1] - q[0], .05, q[2] + .05, 0, "white_concrete");
        for (int i = -1; i <= 1; i += 2) o.put(-.08, .82, i * .6, 1.24, .36, .1, 2, "white_concrete").put(-.24, .98, i * .635, 1.06, .24, .07, 6, WHITE).put(-.4, 1.12, i * .66, .82, .18, .06, 11, "white_concrete").put(.52, .86, i * .56, .22, .3, .1, -24, "white_concrete").put(-.3, .74, i * .27, .42, .12, .44, 0, seat).put(-.55, .98, i * .27, .09, .5, .44, 8, seat);
        o.put(-1.16, .76, 0, .4, .14, .72, -20, "white_concrete").put(-1.3, .9, 0, .34, .1, .46, -32, WHITE); double[][] n = {{.98, .82, .34, .5, -14}, {1.09, 1.18, .27, .44, -8}, {1.1, 1.52, .23, .42, 8}, {1.04, 1.84, .21, .36, 4}}; for (double[] q : n) o.put(q[0], q[1], 0, q[2], q[3], q[2], q[4], "white_concrete");
        o.put(1.12, 2.08, 0, .34, .22, .24, 0, "white_concrete").put(1.34, 2.04, 0, .2, .1, .14, -8, "orange_concrete").put(1.285, 2.1, 0, .05, .09, .15, 0, "black_concrete").put(1.17, 2.12, 0, .045, .045, .25, 0, "black_concrete").put(1.0, 1.0, 0, .36, .08, .36, -10, seat).bar(.2, .66, .32, 1.02, 0, .04, "light_gray_concrete").put(.33, 1.03, 0, .04, .04, .34, 0, "light_gray_concrete");
    }

    // ---------- 跳水浮台 ----------
    /** 离岸十余格的木浮台：四角木桶托着五格见方的甲板，跳板伸向深水，救生圈挂在旗杆上，旁边铺着条纹浴巾；游过来就能上去。 */
    static void raft(int cx, int cz) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (!sea(cx + x, cz + z)) return; Pen w = new Pen(g, 0, 0, 0);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { boolean e = Math.abs(x) == 2 && Math.abs(z) == 2; if (e) w.set(cx + x, 62, cz + z, "barrel[facing=up]"); else if (Math.abs(x) == 2) w.set(cx + x, 62, cz + z, "stripped_spruce_log[axis=z]"); else if (Math.abs(z) == 2) w.set(cx + x, 62, cz + z, "stripped_spruce_log[axis=x]"); w.set(cx + x, 63, cz + z, Math.abs(x) == 2 || Math.abs(z) == 2 ? "oak_slab" : "spruce_slab"); g.mark(cx + x, cz + z, G.KEEP); }
        SceneProps o = new SceneProps(g, cx + .5, 63.5, cz + .5, 180).far(1.8); o.put(-2.1, 1.5, -2.1, .11, 3.0, .11, 0, "white_concrete").put(-2.1, 3.06, -2.1, .17, .14, .17, 45, "waxed_copper_block").put(-1.72, 2.7, -2.1, .62, .34, .02, -4, "red_wool").put(-1.3, 2.68, -2.1, .24, .2, .02, -8, "red_wool");
        ring(o, -2.1, 1.05, -1.98, .34, .13); o.put(1.1, .03, .55, 1.0, .05, 1.9, 0, "white_wool"); for (int i = 0; i < 3; i++) o.put(1.1, .036, -.1 + i * .65, 1.005, .05, .22, 0, "cyan_wool"); o.put(1.1, .1, -.22, .6, .1, .24, 0, "cyan_wool").put(.35, .08, 1.0, .2, .14, .2, 20, "bamboo_mosaic").put(.35, .2, 1.0, .1, .12, .1, 0, "orange_concrete");
        SceneProps b = o.shift(-.6, 0, -2.2, 90); b.put(.9, .18, 0, 2.3, .07, .52, 3, "white_concrete").put(1.95, .24, 0, .2, .075, .53, 3, "red_wool").put(.0, .08, 0, .18, .16, .56, 0, "light_gray_concrete"); // 跳板朝外海
        for (int i = -1; i <= 1; i += 2) { SceneProps l = o.shift(1.6 + i * .24, 0, 2.35, 90); l.bar(0, -.9, 0, .62, 0, .05, "light_gray_concrete").bar(0, .62, .42, .62, 0, .05, "light_gray_concrete").bar(.42, .62, .42, 0, 0, .05, "light_gray_concrete"); } for (int i = 0; i < 3; i++) o.put(1.6, -.75 + i * .3, 2.35, .48, .05, .1, 0, "light_gray_concrete");
        w.set(cx - 2, 64, cz + 2, "lantern"); new SceneProps(g, cx + 2.3, 63.5, cz - 1.4, 60).far(1.5).gull();
    }
    /** 红白救生圈，立面朝看者。 */
    static void ring(SceneProps o, double s, double u, double out, double r, double t) { for (int i = 0; i < 8; i++) { double a = Math.toRadians(i * 45); o.put(s + Math.cos(a) * r, u + Math.sin(a) * r, out, t, (r + t / 2) * .829, .1 - (i % 2) * .003, i * 45, i % 2 == 0 ? "white_concrete" : "red_concrete"); } }

    // ---------- 泳区 ----------
    /** 泳区浮标：红白相间的浮筒自栈桥旁绕出一片浅水，圈住浮台。 */
    static void floats() {
        double px = 0, pz = 0, acc = 0; int n = 0; for (double a = 180; a >= 0; a -= .4) { double c = Math.cos(Math.toRadians(a)), s = Math.sin(Math.toRadians(a)), x = 35.5 + 21.5 * Math.signum(c) * Math.sqrt(Math.abs(c)), z = 151 + 26 * Math.sqrt(s); if (a == 180) { px = x; pz = z; } double d = Math.hypot(x - px, z - pz); acc += d; double yaw = Math.toDegrees(Math.atan2(-(z - pz), x - px)); px = x; pz = z; if (acc < 1.9) continue; acc = 0; if (!sea((int) Math.floor(x), (int) Math.floor(z))) continue; new SceneProps(g, x, 62.9, z, yaw).far(1.5).put(0, 0, 0, .5, .26, .26, 0, n++ % 2 == 0 ? "red_concrete" : "white_concrete").put(0, 0, 0, .58, .1, .1, 0, "light_gray_wool"); }
    }
    /** 浮在浅水里的桨板：奶油色板面、中间一道彩条、尖头，桨横搁在板上。 */
    static void board(double x, double z, double yaw, String stripe) {
        SceneProps o = new SceneProps(g, x, 62.93, z, yaw).far(1.5); o.put(0, 0, 0, 2.1, .09, .66, 0, "birch_planks").put(1.2, .005, 0, .34, .085, .46, 2, "birch_planks").put(1.46, .015, 0, .22, .08, .24, 4, "birch_planks").put(-1.15, 0, 0, .24, .085, .5, 0, "birch_planks").put(-.1, .006, 0, 2.3, .09, .16, 0, stripe).put(-.2, .02, 0, .8, .09, .42, 0, "gray_wool");
        SceneProps p = o.shift(.1, .1, 0, 24); p.put(0, 0, 0, 1.7, .04, .04, 0, OAK).put(.95, 0, 0, .36, .03, .16, 0, stripe).put(-.88, 0, 0, .05, .045, .16, 0, stripe);
    }
}
