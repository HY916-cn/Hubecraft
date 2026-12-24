package rides.pack;

import static rides.core.Layout.*;
import static rides.pack.TrainModels.*;

/** 热气球：十六瓣球囊、藤编吊篮与燃烧器。 */
final class BalloonModels {
    /** 球囊子午线：半径、相对球心的高度，自囊口到囊顶。 */
    static final double R = 8.3, T = Math.tan(Math.PI / 16), H = R * T;
    static final double[][] LINE = {{2.5, -9.2}, {7.062, -4.638}, {R, -H}, {R, H}, {R * Math.cos(Math.PI / 8) - H * Math.sin(Math.PI / 8), R * Math.sin(Math.PI / 8) + H * Math.cos(Math.PI / 8)}, {R * Math.cos(Math.PI / 4) - H * Math.sin(Math.PI / 4), R * Math.sin(Math.PI / 4) + H * Math.cos(Math.PI / 4)}, {H, R}};
    static final double[] TILT = {-45, -22.5, 0, 22.5, 45, 67.5};

    /** 同色四瓣，朝向相隔 90 度；i 为在十六瓣里的次序，第一种颜色带囊顶，双数瓣压在单数瓣上面。 */
    static Mesh envelope(String belt, String color, int i0) {
        Mesh m = new Mesh("envelope_" + belt + "_" + color, ENVELOPE_SCALE, 0, ENVELOPE_Y, 0); m.reach = 3; m.depth = .4; int b = Palette.wool(belt), c = Palette.wool(color);
        boolean over = i0 % 2 == 0; for (int i = 0; i < TILT.length; i++) panel(m, LINE[i], LINE[i + 1], TILT[i], gore(TILT[i] == -45 ? Mat.mul(Mat.rgb(c), 1.3) : c, b, over), i == 2 ? 9 : 5); panel(m, new double[]{2.5, -10.05}, new double[]{2.5, -9.2}, 0, skirt(b, over), 9);
        if (i0 == 0) { double q = H + .12; m.box(Mat.clip(cloth(b), p -> Math.hypot(p.X, p.Z) < q), -q, R + .01, -q, q, R + .04, q).only(2, 3).density(8).ghost(); }
        return m;
    }
    static void panel(Mesh m, double[] p, double[] q, double tilt, Mat mat, int glow) {
        double r = (p[0] + q[0]) / 2, v = (p[1] + q[1]) / 2, l = Math.hypot(p[0] - q[0], p[1] - q[1]) / 2, w = Math.max(p[0], q[0]) * T + .18, t = .05;
        for (int k = 0; k < 4; k++) { int s = k < 2 ? 1 : -1; if (k % 2 == 0) m.box(mat, -w, v - l, s * (r - t), w, v + l, s * r).only(4, 5).density(12).glow(glow).rot('x', -s * tilt, 0, v, s * r); else m.box(mat, s * (r - t), v - l, -w, s * r, v + l, w).only(0, 1).density(12).glow(glow).rot('z', s * tilt, s * r, v, 0); }
    }
    /** 沿瓣边裁成梯形。over 的一瓣多留两个像素压住邻瓣，邻瓣收在接缝以内，接缝处便是一条整齐的搭边。 */
    static boolean inGore(Mat.P p, boolean over) { return seam(p) > p.px * (over ? -1.6 : .5); }
    static double seam(Mat.P p) { double a = Math.max(Math.abs(p.X), Math.abs(p.Z)), b = Math.min(Math.abs(p.X), Math.abs(p.Z)); return a * T - b; }
    static Mat cloth(int c) { return p -> Mat.mul(Mat.rgb(c), (.965 + .05 * Mat.noise(p.X * 1.3 + p.Z * .7, p.Y * 1.3, 5)) * Mat.grain(p)); }
    /** 球瓣：腰间一道彩带，上下镶白边，正中一盏圆灯。 */
    static Mat gore(int c, int belt, boolean over) {
        Mat a = cloth(c), b = cloth(belt), w = cloth(Palette.wool("white")), y = cloth(Palette.wool("yellow"));
        return Mat.clip(p -> { double h = Math.abs(p.Y), t = Math.min(Math.abs(p.X), Math.abs(p.Z)), e = seam(p); if (Math.abs(p.Y) < H - .01) { if (h + t * .9 < .52) return y.at(p); if (h < .62) return b.at(p); if (h < .92) return w.at(p); if (h + t * .62 < 1.42) return b.at(p); } int o = a.at(p); return over && e < p.px * .4 ? Mat.mul(o, .84) : Math.min(p.v, p.h - p.v) < p.px ? Mat.mul(o, .92) : o; }, p -> inGore(p, over));
    }
    /** 囊口的裙边，下沿剪成圆弧。 */
    static Mat skirt(int belt, boolean over) { Mat b = cloth(belt), w = cloth(Palette.wool("white")); return Mat.clip(p -> p.Y > -9.36 ? w.at(p) : b.at(p), p -> { double t = Math.min(Math.abs(p.X), Math.abs(p.Z)) / (2.5 * T); return inGore(p, over) && p.Y > -10.05 + .28 * t * t; }); }

    /** 吊篮：开口朝 +z，三面长凳，四角立杆托着燃烧器。 */
    static Mesh basket() {
        Mesh m = new Mesh("basket", BASKET_PART.scale(), 0, BASKET_PART.y(), 0); double b = BASKET, i = b - .16, f = BASKET_FLOOR; Mat wick = Mat.wicker(0xb98a4e), dw = Mat.wicker(0x8a5f34), leather = Mat.paint(0x6e4226), floor = Mat.wood(0x9a6b3e, .25, 2), rope = Mat.flat(0xcdb98c), tube = Mat.paint(0x4b4f58);
        m.box(dw, -b, 0, -b, b, f, b).face(floor, 3).face(Mat.wood(0x6b4a2a, .25, 0), 2);
        m.box(wick, -b, f, -b, b, 1.04, -i); for (int s : LR) { m.box(wick, s * i, f, -i, s * b, 1.04, b); m.box(wick, s * .66, f, i, s * i, 1.04, b); m.box(dw, s * (b - .001), .1, -b - .03, s * (b + .03), .26, b + .03); m.box(dw, s * b, .54, -b, s * (b + .025), .62, b); }
        m.box(dw, -b, .1, -b - .03, b, .26, -b); m.box(dw, -b, .54, -b - .025, b, .62, -b); for (int s : LR) { m.box(dw, s * .66, .1, b, s * b, .26, b + .03); m.box(dw, s * .66, .54, b, s * b, .62, b + .025); }
        // 皮革包边与门边立柱
        m.box(leather, -b - .04, 1.04, -b - .04, b + .04, 1.18, -i + .03); for (int s : LR) { m.box(leather, s * (i - .03), 1.04, -i + .03, s * (b + .04), 1.18, b + .04); m.box(leather, s * .60, 1.04, i - .03, s * (i - .03), 1.18, b + .04); m.box(leather, s * .58, f, i - .02, s * .68, 1.04, b + .02); }
        // 长凳
        m.box(teak, -i, .50, -i, i, .57, -.94); m.box(dw, -i, f, -1.02, i, .50, -.98); for (int s : LR) { m.box(teak, s * .94, .50, -.94, s * i, .57, 1.3); m.box(dw, s * .98, f, -.94, s * 1.02, .50, 1.26); }
        // 四角立杆、绳结与沙袋
        for (int s : LR) for (int e : LR) { m.box(leather, s * 1.56, 1.18, e * 1.56, s * 1.68, 3.36, e * 1.68); for (double y : new double[]{1.5, 2.3, 3.1}) m.box(brass, s * 1.55, y, e * 1.55, s * 1.69, y + .05, e * 1.69); }
        for (int s : LR) for (double z : new double[]{-.9, .3}) { m.box(Mat.flat(0xa98d62), s * (b + .03), .36, z - .17, s * (b + .25), .8, z + .17); m.box(rope, s * (b + .05), .8, z - .05, s * (b + .15), 1.06, z + .05); }
        // 燃烧器架：方框、十字梁与双喷口
        for (int s : LR) { m.box(tube, s * 1.57, 3.36, -1.67, s * 1.67, 3.46, 1.67); m.box(tube, -1.57, 3.36, s * 1.57, 1.57, 3.46, s * 1.67); } m.box(tube, -1.57, 3.37, -.05, 1.57, 3.45, .05); m.box(tube, -.05, 3.372, -1.57, .05, 3.448, -.05); m.box(tube, -.05, 3.372, .05, .05, 3.448, 1.57);
        for (int s : LR) { m.disc(brass, 'y', s * .3, 3.72, 0, .22, .30, 0); m.disc(Mat.paint(0x9c6b3a), 'y', s * .3, 4.06, 0, .27, .05, 0); m.disc(Mat.raw(0xffffb347), 'y', s * .3, 4.12, 0, .14, .03, 15); m.box(tube, s * .3 - .03, 3.28, .1, s * .3 + .03, 3.5, .16); } m.box(tube, -.3, 3.55, -.06, .3, 3.63, .06);
        // 吊索：每个角两根，外斜至囊口上方的球瓣
        for (int s : LR) for (int e : LR) { double c = 1.62, y = 3.42, l = 5.16; m.box(tube, s * (c - .02), y, e * c - .02, s * (c + .02), y + l, e * c + .02).rot('x', e * 22.5, 0, y, e * c); m.box(tube, s * c - .02, y, e * (c - .02), s * c + .02, y + l, e * (c + .02)).rot('z', s * -22.5, s * c, y, 0); }
        return m;
    }

    /** 火焰：两股十字交叉的火舌，自发光。 */
    static Mesh flame() {
        Mesh m = new Mesh("flame", FLAME_PART.scale(), 0, 0, 0); Mat fire = p -> { double t = (p.Y + .45) / 1.9, q = Math.min(Math.abs(Math.abs(p.X) - .3), 1), z = Math.abs(p.Z), r = Math.max(p.f < 2 ? z : q, 0), w = .19 * Math.pow(1 - t, .7) * (1 + .35 * Math.sin(t * 11 + (p.f < 2 ? 1 : 0))) + .015; if (r > w) return 0; double k = r / w + t * .55; return k < .42 ? 0xfffff6d2 : k < .78 ? 0xffffd35a : k < 1.1 ? 0xffff9a2e : 0xffee5a1f; };
        for (int s : LR) { m.box(fire, s * .3 - .26, -.45, -.001, s * .3 + .26, 1.45, .001).only(4, 5).ghost().glow(15).density(16); m.box(fire, s * .3 - .001, -.45, -.26, s * .3 + .001, 1.45, .26).only(0, 1).ghost().glow(15).density(16); } return m;
    }
}
