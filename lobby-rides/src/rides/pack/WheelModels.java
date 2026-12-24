package rides.pack;

import static rides.core.Layout.*;
import static rides.pack.TrainModels.*;

/** 摩天轮：轮圈、轮毂与十二个轿厢。轮圈原点在轮心，轿厢原点在吊点。 */
final class WheelModels {
    static final double R = 16;
    static final Mat white = Mat.paint(0xf0eee6), verdigris = Mat.patina(COPPER, PATINA), froglight = Mat.raw(0xfffbe7a6);

    /** 轮圈的三分之一：八段弧、四根主辐条、四根拉杆。三片各错开 30 度后合成 24 边形。 */
    static Mesh rim() {
        Mesh m = new Mesh("wheel_rim", RIM_PART.scale(), 0, 0, 0); m.reach = 2; double t = Math.tan(Math.PI / 24);
        for (int s : LR) for (int i = 0; i < 8; i++) {
            double a = 45 * i, z0 = s * 1.74, z1 = s * 2.44, l = 16.62 * t; m.box(white, -l, 15.42, z0, l, 16.62, z1).rot('z', a, 0, 0, 0); m.box(verdigris, -l + .3, 15.86, z1, l - .3, 16.18, s * 2.5).only(s > 0 ? 5 : 4).rot('z', a, 0, 0, 0);
            // 接缝处的圆灯
            stud(m, brass, l, 16.02, s, 1.7, 2.52, .42, a, 0); stud(m, froglight, l, 16.02, s, 1.68, 2.56, .3, a, 15);
            double q = 8.26 * t; m.box(white, -q, 7.8, s * 1.88, q, 8.26, s * 2.3).rot('z', a, 0, 0, 0);
            if (i % 2 == 0) { m.box(brass, -.05, 2.6, s * 2.04, .05, 15.42, s * 2.14).rot('z', a, 0, 0, 0); stud(m, brass, 0, 16, s, 1.66, 2.54, .46, a, 0); stud(m, verdigris, 0, 16, s, 1.64, 2.58, .33, a, 0); }
            else { m.box(white, -.27, 2.5, s * 1.9, .27, 15.42, s * 2.28).rot('z', a, 0, 0, 0); m.box(brass, -.09, 3, s * 2.28, .09, 15.4, s * 2.31).only(s > 0 ? 5 : 4).rot('z', a, 0, 0, 0); m.box(froglight, -.34, 7.69, s * 1.84, .34, 8.37, s * 2.36).rot('z', a, 0, 0, 0).glow(15); if (s > 0) for (double r : new double[]{8.03, 16.02}) m.box(white, -.14, r - .14, -1.8, .14, r + .14, 1.8).only(0, 1, 2, 3).rot('z', a, 0, 0, 0); }
        }
        return m;
    }

    /** 轮圈上的八角圆钉，由两块互错 45 度的方块叠成，再绕轮心转 a 度。 */
    static void stud(Mesh m, Mat t, double x, double y, int s, double z0, double z1, double r, double a, int glow) { double e = r * Math.tan(Math.PI / 8); Object id = new Object(); for (int i = 0; i < 4; i++) { Mesh.Box b = m.box(t, x - r, y - e, s * (z0 - i * .003), x + r, y + e, s * (z1 + i * .003)).rot('z', 45 * i, x, y, 0).rot2(a).glow(glow); b.part = id; } }

    /** 轮毂：铜绿圆盘、奶白压圈与放射铜条。 */
    static Mesh hub() {
        Mesh m = new Mesh("wheel_hub", HUB_PART.scale(), 0, 0, 0); m.disc(Mat.paint(0x4b4f58), 'z', 0, 0, 0, .62, 3.46, 0, 16);
        for (int s : LR) { m.disc(white, 'z', 0, 0, s * 2.09, 2.95, .4, 0, 16); m.disc(verdigris, 'z', 0, 0, s * 2.09, 2.6, .47, 0, 16); m.disc(brass, 'z', 0, 0, s * 2.62, 1.5, .1, 0, 16); m.disc(white, 'z', 0, 0, s * 2.9, 1.32, .3, 0, 16); for (int i = 0; i < 8; i++) m.box(brass, -.07, 1.5, s * 2.5, .07, 2.5, s * 2.62).rot('z', 45 * i, 0, 0, 0); }
        return m;
    }

    /** 轿厢：南北敞开门洞，两侧长椅相对而坐。 */
    static Mesh cabin(String color) {
        Mesh m = new Mesh("cabin_" + color, 2.6, 0, -1.6, 0); int c = Palette.concrete(color); Mat body = Mat.panel(c, 0xf3e6bf, .09), plain = Mat.paint(c), floor = Mat.wood(0x9a6b3e, .25, 2), under = Mat.wood(0xeadcbc, .25, 2); double f = CABIN_FLOOR, x = CABIN_X, z = CABIN_Z;
        m.box(plain, -1.22, -3.44, -z + .01, 1.22, f, z - .01).face(floor, 3).face(Mat.panel(Mat.mix(Mat.rgb(c), 0xffffffff, .4) & 0xffffff, 0xfff6dc, .14), 2); m.box(brass, -1.24, f - .055, -z - .02, 1.24, f - .015, z + .02);
        for (int s : LR) {
            // 侧墙、窗台、长椅与靠背
            m.box(body, s * (x - .07), -3.40, -z, s * x, -2.36, z).face(cream, s > 0 ? 0 : 1); m.box(teak, s * (x - .11), -2.36, -z, s * (x + .02), -2.29, z); m.box(brass, s * (x - .055), -1.86, -z + .02, s * (x - .015), -1.82, z - .02);
            for (int i = 0; i < 3; i++) { double a = .70 + i * .17; m.box(teak, s * a, -2.92, -1.36, s * (a + .14), -2.86, 1.36); } m.box(cream, s * .78, f, -1.30, s * .84, -2.92, 1.30); m.box(teak, s * 1.2, -2.70, -1.36, s * 1.26, -2.56, 1.36); m.box(teak, s * 1.2, -2.50, -1.36, s * 1.26, -2.38, 1.36);
            for (int e : LR) {
                // 门洞两侧的矮墙与四角立柱
                m.box(body, s * .68, -3.40, e * (z - .07), s * (x - .07), -2.36, e * z).face(cream, e > 0 ? 4 : 5); m.box(teak, s * .66, -2.36, e * (z - .1), s * (x - .11), -2.29, e * (z + .02)); m.box(white, s * (x - .095), -2.29, e * (z - .1), s * (x - .01), -1.0885, e * (z - .01)); m.box(white, s * .68, -2.29, e * (z - .08), s * .75, -.86, e * (z - .02)); m.box(brass, s * .60, -3.36, e * (z - .05), s * .645, -2.46, e * (z - .005)); m.box(brass, s * .60, -2.46, e * (z - .05), s * .68, -2.42, e * (z - .005)); m.box(brass, s * .75, -1.86, e * (z - .06), s * (x - .09), -1.82, e * (z - .03));
            }
            // 弧形顶
            m.box(plain, s * 1.13, -.965, -z - .05, s * 1.558, -.905, z + .05).face(under, 2).rot('z', s * -45, s * 1.168, -.905, 0); m.box(plain, s * .60, -.755, -z - .055, s * 1.21, -.695, z + .055).face(under, 2).rot('z', s * -22.5, s * .66, -.695, 0); m.box(brass, s * 1.38, -1.25, -z - .06, s * 1.44, -1.18, z + .06);
        }
        m.box(plain, -.68, -.70, -z - .06, .68, -.64, z + .06).face(under, 2); m.box(white, -.5, -.64, -z - .02, .5, -.59, z + .02); for (int e : LR) { m.box(white, -.9, -.95, e * (z - .07), .9, -.80, e * (z - .01)); m.box(white, -.68, -.80, e * (z - .068), .68, -.70, e * (z - .012)); }
        lantern(m, -.70, 0);
        // 吊架与吊轴
        m.disc(steel, 'z', 0, 0, 0, .1, 1.72, 0); for (int e : LR) { m.disc(brass, 'z', 0, 0, e * 1.1, .2, .075, 0); m.box(plain, -.13, -.64, e * 1.045, .13, 0, e * 1.155); for (int s : LR) m.box(plain, s * .04, -.62, e * 1.05, s * .15, -.02, e * 1.15).rot('z', s * 45, s * .1, -.02, 0); }
        return m;
    }
}
