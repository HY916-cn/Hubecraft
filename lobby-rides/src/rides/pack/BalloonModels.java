package rides.pack;

import static rides.core.Layout.*;
import static rides.pack.TrainModels.*;

/** 热气球：彩条与奶白相间的十六瓣球囊、沙金囊口、深棕藤篮与燃烧器，篮外挂热气球圆章。造型与配色取自导视图标，颜色提亮一档，抵消游戏对侧面的压暗。 */
final class BalloonModels {
    static final int TEAL = 0x48b0aa, AMBER = 0xfa9a3a, GOLD = WheelModels.GOLD;
    /** 球囊子午线：半径、相对球心的高度，自囊口到囊顶。 */
    static final double R = 8.3, TS = Math.tan(Math.PI / 16), H = R * TS;
    static final double[][] LINE = {{2.5, -9.2}, {7.062, -4.638}, {R, -H}, {R, H}, {R * Math.cos(Math.PI / 8) - H * Math.sin(Math.PI / 8), R * Math.sin(Math.PI / 8) + H * Math.cos(Math.PI / 8)}, {R * Math.cos(Math.PI / 4) - H * Math.sin(Math.PI / 4), R * Math.sin(Math.PI / 4) + H * Math.cos(Math.PI / 4)}, {H, R}};

    /** 囊口半径与高度；裙边下沿的高度；收口处透出的亮度。 */
    static final double MOUTH = 2.5, LIP = -9.2, HEM = -10.05; static final int GLOW = 11;

    static int color(String name) { return name.equals("teal") ? TEAL : name.equals("amber") ? AMBER : CREAM; }
    /** 同色四瓣，朝向相隔 90 度。crown 带囊顶。夜里囊布透着燃烧器的光，越往上越暗。 */
    static Mesh envelope(String name) {
        Mesh m = new Mesh("envelope_" + name, ENVELOPE_SCALE, 0, ENVELOPE_Y, 0); m.reach = 3; m.depth = .4;
        for (int i = 1; i + 1 < LINE.length; i++) panel(m, LINE[i], LINE[i + 1], gore(color(name), 1.65), GLOW - i, 1); tapes(m, name, LINE, 1);
        if (name.equals("crown")) { double q = H + .14; Mat a = cloth(CREAM), b = cloth(GOLD); m.box(Mat.clip(p -> (Math.hypot(p.X, p.Z) < .5 ? b : a).at(p), p -> WheelModels.round(p.X, p.Z) < q), -q, R + .01, -q, q, R + .045, q).only(2, 3).density(32).glow(GLOW - 5).ghost(); }
        return m;
    }
    /** 球囊的收口与囊口裙边。竖直方向按 CONE_TALL 的倒数拉高，摆放时再压回来。 */
    static final double[][] CONE = {{MOUTH, (HEM - CONE_Y) / CONE_TALL}, {MOUTH, (HEM + .16 - CONE_Y) / CONE_TALL}, {MOUTH, (LIP - CONE_Y) / CONE_TALL}, {(MOUTH + LINE[1][0]) / 2, ((LIP + LINE[1][1]) / 2 - CONE_Y) / CONE_TALL}, {LINE[1][0], (LINE[1][1] - CONE_Y) / CONE_TALL}};
    static Mesh cone(String name) {
        Mesh m = new Mesh("cone_" + name, CONE_SCALE, 0, 0, 0); m.depth = 0; int c = color(name); double k = CONE_TALL; panel(m, CONE[2], CONE[4], gore(c, 1.65 / k), GLOW, k * 1.3); panel(m, CONE[0], CONE[2], skirt(CONE[1][1]), GLOW + 1, k); tapes(m, name, CONE, 2); return m;
    }
    /** 沿子午线自 p 到 q 的一段离竖直方向倾斜多少度，向上收拢为正。 */
    static double tilt(double[] p, double[] q) { return 22.5 * Math.round(Math.toDegrees(Math.atan2(p[0] - q[0], q[1] - p[1])) / 22.5); }
    static void panel(Mesh m, double[] p, double[] q, Mat mat, int glow, double tall) {
        double r = (p[0] + q[0]) / 2, v = (p[1] + q[1]) / 2, l = Math.hypot(p[0] - q[0], p[1] - q[1]) / 2, w = Math.max(p[0], q[0]) * TS + .18, t = .05;
        for (int s : LR) { m.box(mat, -w, v - l, s * (r - t), w, v + l, s * r).only(4, 5).density(24).tall(tall).glow(glow).rot('x', -s * tilt(p, q), 0, v, s * r); m.box(mat, s * (r - t), v - l, -w, s * r, v + l, w).only(0, 1).density(24).tall(tall).glow(glow).rot('z', s * tilt(p, q), s * r, v, 0); }
    }
    /** 沿瓣边裁成梯形，两边各多留一个像素：从里面看，相邻两瓣的交线就是一条直边；外面由缝带压住。 */
    static boolean inGore(Mat.P p) { double a = Math.max(Math.abs(p.X), Math.abs(p.Z)), b = Math.min(Math.abs(p.X), Math.abs(p.Z)); return a * TS - b > -.04; }
    static Mat cloth(int c) { return p -> Mat.mul(Mat.rgb(c), (.965 + .05 * Mat.noise(p.X * 1.3 + p.Z * .7, p.Y * 1.3, 5)) * Mat.grain(p)); }
    /** 球瓣：横向每隔 band 一道加固带。 */
    static Mat gore(int c, double band) { Mat a = cloth(c); return Mat.clip(p -> { double q = p.Y / band; return Mat.mul(a.at(p), Math.min(p.v, p.h - p.v) < .06 || (q - Math.floor(q)) * 1.65 < .06 ? .945 : 1); }, BalloonModels::inGore); }
    /** 囊口的沙金裙边，下沿一道深色包边。 */
    static Mat skirt(double hem) { Mat a = cloth(GOLD), b = cloth(Mat.mul(GOLD, .8)); return Mat.clip(p -> (p.Y < hem ? b : a).at(p), BalloonModels::inGore); }
    /** 彩色球瓣两边的缝带：自 from 起沿十六边形的棱通到囊顶，两组各比球瓣偏半瓣，颜色深一档。奶白球瓣的边由相邻的彩色球瓣压住。 */
    static void tapes(Mesh m, String name, double[][] line, int from) {
        if (color(name) == CREAM) return; double k = 1 / Math.cos(Math.PI / 16), w = .065; Mat a = cloth(Mat.mul(color(name), .72));
        for (int e : LR) {
            Mesh t = new Mesh(m.name + (e > 0 ? "_left" : "_right"), m.scale, 0, m.oy, 0); t.about = 'y'; t.spin = 11.25 * e; t.depth = 0; m.more.add(t);
            for (int i = from; i + 1 < line.length; i++) { double[] p = {line[i][0] * k, line[i][1]}, q = {line[i + 1][0] * k, line[i + 1][1]}; double r = (p[0] + q[0]) / 2, v = (p[1] + q[1]) / 2, l = Math.hypot(p[0] - q[0], p[1] - q[1]) / 2 + .006; int g = line == LINE ? GLOW - i : GLOW; for (int s : LR) { t.box(a, -w, v - l, s * (r - .03), w, v + l, s * (r + .03)).only(0, 1, 2, 3, s > 0 ? 5 : 4).glow(g).rot('x', -s * tilt(p, q), 0, v, s * r); t.box(a, s * (r - .03), v - l, -w, s * (r + .03), v + l, w).only(2, 3, 4, 5, s > 0 ? 1 : 0).glow(g).rot('z', s * tilt(p, q), s * r, v, 0); } }
        }
    }

    // ---------- 吊篮 ----------
    /** 四角切去一块的方篮；篮门在 +z 一面正中。 */
    static final double CUT = .5;
    static final double[][] DECK = {{BASKET, CUT - BASKET}, {BASKET, BASKET - CUT}, {BASKET - CUT, BASKET}, {CUT - BASKET, BASKET}, {-BASKET, BASKET - CUT}, {-BASKET, CUT - BASKET}, {CUT - BASKET, -BASKET}, {BASKET - CUT, -BASKET}};
    /** 藤编：每两行一组，经条压纬条交错起伏。 */
    static Mat weave(int c) { return p -> { double u = p.along(p.uAxis()) / .125, v = p.along(p.vAxis()) / .0625; int i = (int) Math.floor(u + 1e-3), j = (int) Math.floor(v + 1e-3); double f = u - i, g = v - j; boolean over = Math.floorMod(i + j, 2) == 0; double k = over ? 1.06 - .16 * Math.abs(f - .5) * 2 : .80; if (g < .5 * p.px / .0625) k *= .82; return Mat.mul(Mat.rgb(c), k * (.95 + .1 * Mat.hash(i, j, 4))); }; }
    /** 拧成一股的绳索与绳边。 */
    static Mat twist(int c, int along) { return p -> { double t = (p.along(along) + (along == 2 && p.f / 2 == 1 ? p.u : p.v) * .8) / .1875; return Mat.mul(Mat.rgb(c), t - Math.floor(t) < .34 ? .78 : 1.02); }; }

    /** 藤篮与编边的颜色；篮内被燃烧器照着的亮度。 */
    static final int WICKER = 0x85583a, PLAIT = 0x5e3b25, LANTERN = 7;
    static final Mat dye = Mat.paint(TEAL), brown = Mat.paint(PLAIT), wick = weave(WICKER), inner = weave(0xb98a58), braid = twist(PLAIT, 2), rope = Mat.flat(0xefe3c6), tube = Mat.paint(0x4a443d), hose = Mat.paint(0x2c2723), badge = Mat.badge("balloon"), stitch = Mat.clip(brown, p -> (p.i + 1) % 4 < 2);
    /** 吊篮。open 为篮门已经放下，门另成模型。 */
    static Mesh basket(boolean open) {
        Mesh m = new Mesh(open ? "basket_open" : "basket", BASKET_PART.scale(), 0, BASKET_PART.y(), 0); double f = BASKET_FLOOR, top = BASKET_RIM;
        // 底托、藤编篮壁、上下两道编边、奶白篮沿
        for (int s : new int[]{-1, 0, 1}) m.box(Mat.wood(0x7a5231, .5, 2), s * 1.15 - .1, 0, -1.72, s * 1.15 + .1, .1, 1.72); m.wall(Mat.wood(0x8d6239, .5), DECK, .06, .1, .08, .17, x -> x.only(1, 2, 3)); m.box(Mat.clip(Mat.wood(0x7d5632, .25, 0), p -> Math.abs(p.x) + Math.abs(p.z) < 2 * BASKET - CUT - .14), .1 - BASKET, .1, .1 - BASKET, BASKET - .1, .13, BASKET - .1).only(2).ghost();
        m.wall(wick, DECK, .02, .05, .15, top - .12, x -> x.only(1).density(32)); m.wall(inner, DECK, .02, .05, .15, top - .12, x -> x.only(0).density(32).glow(LANTERN)); m.wall(braid, DECK, -.01, .06, .15, .25, x -> x.only(1, 2, 3).density(32)); m.wall(braid, DECK, -.005, .06, top - .24, top - .15, x -> x.only(1, 2, 3).density(32));
        m.wall(cream, DECK, -.045, .17, top - .15, top - .03, x -> {}); m.wall(cream, DECK, -.015, .11, top - .04, top, x -> x.only(0, 1, 3)); m.wall(stitch, DECK, -.05, .02, top - .1, top - .08, x -> x.only(1).ghost());
        // 门洞两侧的奶白立边，门下一块踏脚；关着时门就在洞里
        if (open) m.cut(b -> b.a[2] > BASKET - .3 && b.a[1] > .1 && b.b[1] > .3, GATE); else trim(m);
        for (int s : LR) { m.box(cream, s * GATE, .16, BASKET - .06, s * (GATE + .06), top - .15, BASKET + .03).only(s > 0 ? 1 : 0, 2, 4, 5); if (open) m.box(cream, s * GATE, .16, BASKET - .125, s * (GATE + .03), top - .004, BASKET + .04).only(s > 0 ? 0 : 1, 3, 5); } if (open) { m.box(teak, -GATE, .2, BASKET - .1, GATE, GATE_Y, BASKET + .004).only(3, 4, 5); m.box(teak, -GATE, GATE_Y - .01, BASKET - .1, GATE, f - .03, BASKET - .07).only(5); m.box(yellow, -GATE, f - .04, BASKET - .12, GATE, f + .004, BASKET - .055).only(2, 3, 5); }
        m.box(teak, -.42, .12, BASKET, .42, .17, BASKET + .26); for (int s : LR) m.box(tube, s * .34 - .02, .04, BASKET - .02, s * .34 + .02, .12, BASKET + .22);
        // 四角的沙袋与提绳，没有门的三面各挂一枚圆章
        for (int s : LR) for (int e : LR) { double c = BASKET - CUT / 2 + .07, r = 45 * (s * e > 0 ? 1 : -1); m.box(cream, s * c - .13, .52, e * c - .085, s * c + .13, .86, e * c + .085).rot('y', r, s * c, 0, e * c); m.box(dye, s * c - .1, .86, e * c - .06, s * c + .1, .9, e * c + .06).rot('y', r, s * c, 0, e * c); m.box(rope, s * c - .015, .9, e * c - .015, s * c + .015, top - .14, e * c + .015).rot('y', r, s * c, 0, e * c); }
        double y0 = .72, r0 = .4, b0 = BASKET + .03; for (int s : LR) { m.disc(brown, 'x', s * BASKET, y0, 0, r0 + .03, .03, 0, 16); m.box(badge, s * b0, y0 - r0, -r0, s * (b0 + .012), y0 + r0, r0).only(s > 0 ? 1 : 0).density(64 / r0).ghost(); } m.disc(brown, 'z', 0, y0, -BASKET, r0 + .03, .03, 0, 16); m.box(badge, -r0, y0 - r0, -b0 - .012, r0, y0 + r0, -b0).only(4).density(64 / r0).ghost();
        // 篮内：地板、气瓶、四面朝外的长凳与靠背
        m.lit = LANTERN; m.box(Mat.clip(deck, p -> Math.abs(p.x) + Math.abs(p.z) < 2 * BASKET - CUT - .08), .06 - BASKET, f - .04, .06 - BASKET, BASKET - .06, f, BASKET - .06).only(3).ghost();
        for (int s : LR) for (int e : LR) { m.disc(p -> (p.Y > 1.2 && p.Y < 1.33 ? dye : cream).at(p), 'y', s * .3, 1.0, e * .3, .27, .5, 0, 16); m.disc(tube, 'y', s * .3, 1.54, e * .3, .13, .05, 0); m.disc(Mat.paint(AMBER), 'y', s * .3, 1.62, e * .3, .08, .02, 0); }
        for (int q = 0; q < 4; q++) bench(m, q); m.lit = 0;
        // 立柱、方框与双头燃烧器
        double p = BASKET - CUT / 2 - .03, y1 = 3.4; for (int s : LR) for (int e : LR) { m.box(cream, s * p - .055, top - .03, e * p - .055, s * p + .055, y1, e * p + .055); for (double y : new double[]{1.7, 2.35, 3.0}) m.box(dye, s * p - .065, y, e * p - .065, s * p + .065, y + .06, e * p + .065); m.box(tube, s * p - .09, y1 - .04, e * p - .09, s * p + .09, y1 + .12, e * p + .09); }
        for (int s : LR) { m.box(tube, s * p - .045, y1, -p, s * p + .045, y1 + .08, p).only(0, 1, 2, 3); m.box(tube, -p, y1, s * p - .045, p, y1 + .08, s * p + .045).only(2, 3, 4, 5); m.box(tube, -p, y1 + .01, s * .3 - .03, p, y1 + .07, s * .3 + .03).only(2, 3, 4, 5); m.box(tube, s * .62 - .03, y1 + .012, -.3, s * .62 + .03, y1 + .068, .3).only(0, 1, 2, 3); }
        for (int s : LR) {
            double x = s * .3; m.disc(dye, 'y', x, 3.5, 0, .2, .16, 0, 16); m.disc(cream, 'y', x, 3.68, 0, .23, .03, 0, 16); for (int i = 0; i < 4; i++) m.disc(Mat.paint(i % 2 == 0 ? 0xc98f52 : 0xa86f3a), 'y', x, 3.75 + i * .075, 0, .24 - i % 2 * .02, .036, 0, 16); m.disc(steel, 'y', x, 4.06, 0, .27, .03, 0, 16); m.disc(Mat.raw(0xffffb347), 'y', x, 4.095, 0, .15, .02, 15); m.disc(tube, 'y', x, 3.3, 0, .05, .06, 0); m.box(Mat.paint(AMBER), x - .1, 3.2, -.025, x + .1, 3.25, .025);
            // 软管沿立柱下到气瓶
            m.box(hose, s * p - s * .1 - .02, top, p - .12, s * p - s * .1 + .02, y1, p - .08); m.box(hose, s * p - s * .1 - .02, y1 - .07, 0, s * p - s * .1 + .02, y1 - .03, p - .08); m.box(hose, s * .3, y1 - .07, -.02, s * p - s * .08, y1 - .03, .02);
        }
        // 吊索自方框张开，接到球囊外侧
        for (int s : LR) { line(m, rope, tube, 'z', s * p, y1 + .04, 0, s, 4.66); line(m, rope, tube, 'x', 0, y1 + .04, s * p, s, 4.66); for (int e : LR) { line(m, rope, tube, 'z', s * p, y1 + .04, e * p, s, 5.26); line(m, rope, tube, 'x', s * p, y1 + .04, e * p, e, 5.26); } }
        return m;
    }
    /** 门面上的零件：下沿的滚边、两只铰链、两侧插销与拉手。 */
    static void trim(Mesh m) { double z = BASKET; m.box(cream, .03 - GATE, GATE_Y, z - .01, GATE - .03, GATE_Y + .06, z + .024); for (int s : LR) { m.box(cream, s * (GATE - .07), GATE_Y + .06, z - .01, s * (GATE - .02), BASKET_RIM - .24, z + .022); m.box(tube, s * .3 - .07, GATE_Y - .02, z + .01, s * .3 + .07, GATE_Y + .14, z + .04); m.box(tube, s * (GATE - .12), .98, z + .015, s * (GATE + .05), 1.03, z + .05); } m.box(rope, -.12, .96, z + .02, .12, .99, z + .055); for (int s : LR) m.box(tube, s * .12 - .02, .94, z + .01, s * .12 + .02, 1.01, z + .05); }
    /** 会放下的篮门：外面与篮壁同样的藤编和篮沿，里面是走道。 */
    static Mesh gate() {
        Mesh m = new Mesh("basket_gate", GATE_PART.scale(), 0, GATE_Y, BASKET); double z = BASKET, top = BASKET_RIM, w = GATE - .01; m.box(wick, -w, GATE_Y, z - .06, w, top - .13, z - .02).density(32).face(p -> Math.abs(p.X) > w - .05 ? white.at(p) : WheelModels.ramp.at(p), 4).face(cream, 0, 1).face(teak, 2);
        m.box(twist(PLAIT, 0), -w, top - .24, z - .03, w, top - .15, z + .005).only(0, 1, 2, 3, 5).density(32); m.box(cream, -w, top - .15, z - .062, w, top, z + .045).face(yellow, 4); m.box(stitch, -w, top - .1, z + .03, w, top - .08, z + .05).only(5).ghost(); trim(m); return m;
    }
    /** 一根吊索：自 (x,y,z) 向外斜 22.5 度，长 l，根部一只锁扣。axis 为 z 时朝 ±x 斜，为 x 时朝 ±z 斜。 */
    static void line(Mesh m, Mat rope, Mat ring, char axis, double x, double y, double z, int s, double l) { double d = axis == 'z' ? s * -22.5 : s * 22.5; m.box(rope, x - .02, y, z - .02, x + .02, y + l, z + .02).only(0, 1, 4, 5).rot(axis, d, x, y, z); m.box(ring, x - .035, y + .1, z - .035, x + .035, y + .3, z + .035).rot(axis, d, x, y, z); }
    /** 一面长凳：座箱、三根凳条与靠背，q 为朝向（0 为 +z，每次转 90 度）。转角处前后两面的凳条出头，左右两面的凳条顶在它们之间。 */
    static void bench(Mesh m, int q) {
        double y = BASKET_FLOOR; java.util.function.Consumer<Mesh.Box> t = b -> b.rot('y', 90 * q, 0, 0, 0); boolean out = q % 2 == 0; double n = out ? 1.27 : .845;
        t.accept(m.box(cream, -1.24, y, .9, 1.24, .87, 1.24).only(5)); t.accept(m.box(brown, -1.26, y, 1.22, 1.26, y + .07 - q % 2 * .01, 1.26).only(3, 5)); t.accept(m.box(brown, -n, .86, .85, n, .89, 1.27)); for (int i = 0; i < 3; i++) { double z = .86 + i * .16, l = out ? z + .14 : z - .008; t.accept(m.box(teak, -l, .89, z, l, .94, z + .14)); }
        for (int i = 0; i < 3; i++) { double v = 1.04 + i * .15; t.accept(m.box(teak, -.74, v, .74, .74, v + .13, .785)); } for (int s : LR) t.accept(m.box(brown, s * .66 - .03, .92, .70, s * .66 + .03, 1.5, .742));
    }

    /** 火焰：两股十字交叉的火舌，自发光。 */
    static Mesh flame() {
        Mesh m = new Mesh("flame", FLAME_PART.scale(), 0, 0, 0); Mat fire = p -> { double t = (p.Y + .32) / 1.9, q = Math.min(Math.abs(Math.abs(p.X) - .3), 1), z = Math.abs(p.Z), r = Math.max(p.f < 2 ? z : q, 0), w = .19 * Math.pow(1 - t, .7) * (1 + .35 * Math.sin(t * 11 + (p.f < 2 ? 1 : 0))) + .015; if (r > w) return 0; double k = r / w + t * .55; return k < .42 ? 0xffffee7c : k < .78 ? 0xffffcb3c : k < 1.1 ? 0xffff8f22 : 0xffee5a1f; };
        for (int s : LR) { m.box(fire, s * .3 - .26, -.32, -.001, s * .3 + .26, 1.58, .001).only(4, 5).ghost().glow(15).density(16); m.box(fire, s * .3 - .001, -.32, -.26, s * .3 + .001, 1.58, .26).only(0, 1).ghost().glow(15).density(16); } return m;
    }
}
