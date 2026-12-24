package rides.pack;

import static rides.core.Layout.*;

/** 环岛列车：带驾驶室的动力车、敞开式观光车厢与登车踏板。原点在轨面，前进方向为 +z。 */
final class TrainModels {
    static final int NAVY = 0x27507a, CREAM = 0xefe4cb, IVORY = 0xf7f0dd, TEAK = 0xa9743f, DARK = 0x3a3f46, STEEL = 0x5b626b, BRASS = 0xd6a747, COPPER = 0x55a58b, PATINA = 0x86c9ab, TEAL = 0x3f8f8a, LAMP = 0xfffff0c4, RED = 0xffe84a36;
    static final int[] LR = {1, -1};
    static final Mat navy = Mat.panel(NAVY, 0xe3d3a8, .07), navyPlain = Mat.paint(NAVY), cream = Mat.paint(CREAM), ivory = Mat.paint(IVORY), dark = Mat.paint(DARK), steel = Mat.paint(STEEL), brass = Mat.paint(BRASS), teak = Mat.wood(TEAK, .5), deck = Mat.wood(0x8f6338, .25, 2), roof = Mat.copper(COPPER, PATINA, .5, 2), glass = Mat.glass(), lamp = Mat.raw(LAMP);
    /** 车顶下沿的条纹布帘，下边剪成波浪。 */
    static final Mat valance = p -> { double q = p.z / .5, f = q - Math.floor(q); double low = .055 * (1 - Math.sin(Math.PI * f)); if (p.h - p.v < low + p.px * .5) return 0; boolean a = Math.floorMod((int) Math.floor(q), 2) == 0; int c = Mat.rgb(a ? IVORY : TEAL); return Mat.mul(p.v < p.px ? Mat.rgb(BRASS) : c, Mat.grain(p) * (.94 + .06 * Math.sin(Math.PI * f))); };
    /** 天窗侧墙：奶白窗框里嵌暖色玻璃。 */
    static final Mat clerestory = p -> { double q = p.z / .5, f = q - Math.floor(q); boolean g = f > .13 && f < .87 && p.v > p.px && p.h - p.v > p.px; return g ? Mat.mul(0xffffe3a3, .92 + .08 * Mat.hash((int) Math.floor(q), 3, 1)) : Mat.mul(Mat.rgb(CREAM), Mat.grain(p)); };

    static Mesh motor() {
        Mesh m = new Mesh("motor", MOTOR_PART.scale(), 0, MOTOR_PART.y(), 0); chassis(m, true); roof(m, true); end(m, -1); for (double z : MOTOR_ROWS) bench(m, z, 1.42);
        posts(m, MOTOR_POSTS); cab(m); return m;
    }
    static Mesh coach() {
        Mesh m = new Mesh("coach", COACH_PART.scale(), 0, COACH_PART.y(), 0); chassis(m, false); roof(m, false); end(m, 1); end(m, -1); for (double z : COACH_ROWS) bench(m, z, 1.42);
        posts(m, COACH_POSTS); return m;
    }

    // ---------- 底盘 ----------
    static void chassis(Mesh m, boolean motor) {
        m.box(cream, -BODY, 1.06, -HALF, BODY, FLOOR, motor ? 3.24 : HALF).face(deck, 3).face(dark, 2); 
        if (motor) { // 车头地板随正面收窄，两侧沿斜面补齐
            m.box(cream, -1.22, 1.062, 3.24, 1.22, FLOOR - .002, 3.66).face(deck, 3).face(dark, 2); m.box(cream, -.94, 1.062, 3.66, .94, FLOOR - .002, 3.94).face(deck, 3).face(dark, 2);
            for (int s : LR) m.box(cream, s * 1.262 - .4596, 1.07, 3.33, s * 1.262 + .4596, FLOOR - .006, 3.64).face(deck, 3).face(dark, 2).rot('y', s * 45, s * 1.262, 0, 3.662);
        }
        m.box(dark, -.3, .66, -3.9, .3, .9, 3.9); for (double z : new double[]{-3.55, -1.3, 0, 1.3, 3.2}) m.box(dark, -1.5, .74, z - .06, 1.5, .88, z + .06);
        for (int s : LR) {
            // 裙板在两组车轮处断开，转角加斜撑，像一道浅拱
            double front = motor ? 3.24 : 3.95; for (double[] z : new double[][]{{-3.95, -3.28}, {-1.62, 1.62}, {3.28, front}}) if (z[1] - z[0] > .2) m.box(navy, s * 1.54, .42, z[0], s * 1.6, .99, z[1]).face(dark, s > 0 ? 0 : 1);
            m.box(navyPlain, s * 1.54, .86, -3.28, s * 1.598, .99, -1.62); m.box(navyPlain, s * 1.54, .86, 1.62, s * 1.598, .99, 3.28);
            for (double z : new double[]{-BOGIE, BOGIE}) for (int e : LR) { double c = z + e * .83; m.box(navyPlain, s * 1.542, .70, c - .13, s * 1.596, .84, c + .13).rot('x', e * 45, 0, .83, c); }
            m.box(brass, s * 1.6, .99, -3.95, s * 1.625, 1.06, front);
            // 踏脚板与托架
            m.box(teak, s * 1.6, .60, -3.8, s * 1.77, .65, motor ? 3.2 : 3.8); m.box(brass, s * 1.76, .585, -3.8, s * 1.785, .665, motor ? 3.2 : 3.8); for (double z : new double[]{-3.6, -1.2, 0, 1.2, motor ? 3.05 : 3.6}) m.box(dark, s * 1.55, .54, z - .04, s * 1.74, .60, z + .04);
            for (double z : new double[]{-BOGIE, BOGIE}) { m.disc(Mat.paint(0x4a4f57), 'x', s * 1.05, .42, z, .4, .1, 0); m.disc(Mat.paint(0x8d949c), 'x', s * 1.16, .42, z, .27, .012, 0); m.disc(brass, 'x', s * 1.18, .42, z, .09, .03, 0); m.box(dark, s * 1.2, .30, z - .5, s * 1.3, .52, z + .5); }
        }
        for (double z : new double[]{-BOGIE, BOGIE}) { m.box(steel, -1, .36, z - .06, 1, .48, z + .06); m.box(dark, -.8, .5, z - .8, .8, .66, z + .8); }
        for (int e : motor ? new int[]{-1} : LR) {
            m.box(navyPlain, -1.54, .62, e * 3.9, 1.54, 1.06, e * 3.98).face(Mat.panel(NAVY, 0xe3d3a8, .06), e > 0 ? 5 : 4); for (int s : LR) { m.box(steel, s * .68, .74, e * 3.98, s * .8, .86, e * 4.17); m.disc(steel, 'z', s * .74, .80, e * 4.2, .15, .03, 0); m.disc(Mat.raw(RED), 'z', s * 1.3, .80, e * 3.99, .09, .03, 15); }
            m.box(dark, -.07, .72, e * 3.98, .07, .84, e * 4.29);
        }
    }

    /** 吊灯：黄铜灯帽下一截发亮的灯筒，y 为吊顶高度。 */
    static void lantern(Mesh m, double y, double z) { m.box(brass, -.02, y - .16, z - .02, .02, y, z + .02); m.disc(brass, 'y', 0, y - .17, z, .14, .02, 0); m.disc(lamp, 'y', 0, y - .28, z, .085, .09, 15); m.disc(brass, 'y', 0, y - .385, z, .05, .015, 0); }

    // ---------- 座椅与立柱 ----------
    /** 一排横向木条椅，z 为乘客身体中心，w 为半宽。 */
    static void bench(Mesh m, double z, double w) {
        for (int i = 0; i < 3; i++) { double a = z - .21 + i * .17; m.box(teak, -w, 1.52, a, w, 1.58, a + .14); double y = 1.74 + i * .145; m.box(teak, -w, y, z - .30, w, y + .11, z - .25); }
        for (double x : w > 1.2 ? new double[]{-w + .08, 0, w - .08} : new double[]{-w + .08, w - .08}) { m.box(dark, x - .03, FLOOR, z - .19, x + .03, 1.52, z - .13); m.box(dark, x - .03, FLOOR, z + .16, x + .03, 1.52, z + .22); m.box(dark, x - .025, 1.46, z - .13, x + .025, 1.52, z + .16); m.box(dark, x - .03, 1.5, z - .335, x + .03, 2.14, z - .30); }
        for (int s : LR) m.box(brass, s * (w - .01), 2.06, z - .33, s * (w + .05), 2.18, z - .22);
    }
    static final double[] MOTOR_POSTS = {-3.52, -2.22, -.87, .48, 1.78}, COACH_POSTS = {-3.52, -2.02, -.52, .98, 2.48};
    static void posts(Mesh m, double[] zs) {
        for (double z : zs) for (int s : LR) { m.box(ivory, s * 1.46, 1.2, z - .035, s * 1.53, 3.2, z + .035); m.box(brass, s * 1.44, FLOOR, z - .055, s * 1.55, 1.2, z + .055); m.box(brass, s * 1.445, 2.3, z - .05, s * 1.545, 2.36, z + .05); for (int e : LR) m.box(ivory, s * 1.47, 3.0, z + e * .16 - .15, s * 1.52, 3.05, z + e * .16 + .15).rot('x', e * -45, 0, 3.06, z + e * .13); }
    }

    // ---------- 车顶 ----------
    static void roof(Mesh m, boolean motor) {
        double a = -4.02, b = motor ? 4.12 : 4.02; Mat under = Mat.wood(0xe6d6b4, .25, 2);
        m.box(roof, -1.06, 3.44, a, 1.06, 3.5, b).face(under, 2);
        for (int s : LR) { m.box(roof, s * 1.05, 3.44, a, s * 1.81, 3.5, b).face(under, 2).rot('z', s * -22.5, s * 1.06, 3.5, 0); m.box(ivory, s * 1.45, 3.16, -3.95, s * 1.54, 3.26, motor ? 3.35 : 3.95); m.box(brass, s * 1.735, 3.13, a, s * 1.765, 3.2, b); m.box(valance, s * 1.70, 2.94, a + .06, s * 1.705, 3.17, b - .06).only(0, 1).ghost(); }
        for (int e : LR) { double z = e > 0 ? b : a; m.box(cream, -1.08, 3.33, z - e * .05, 1.08, 3.45, z - e * .01); for (int s : LR) m.box(cream, s * 1.03, 3.33, z - e * .048, s * 1.76, 3.45, z - e * .012).rot('z', s * -22.5, s * 1.06, 3.5, 0); }
        // 高侧天窗
        double c = -3.3, d = motor ? 2.6 : 3.3; for (int s : LR) m.box(clerestory, s * .56, 3.5, c, s * .6, 3.78, d).glow(9); for (int e : LR) m.box(cream, -.6, 3.5, e > 0 ? d : c - .04, .6, 3.78, e > 0 ? d + .04 : c); m.box(roof, -.72, 3.78, c - .16, .72, 3.84, d + .16); m.box(roof, -.42, 3.84, c + .1, .42, 3.89, d - .1); m.box(brass, -.045, 3.89, c + .1, .045, 3.93, d - .1);
        // 横梁对着立柱，两头顺着斜面接到檐下；每两根横梁之间挂一盏灯
        double[] zs = motor ? MOTOR_POSTS : COACH_POSTS;
        for (int i = 0; i < zs.length; i++) { double z = zs[i]; m.box(ivory, -1.1, 3.37, z - .04, 1.1, 3.44, z + .04); for (int s : LR) m.box(ivory, s * 1.05, 3.38, z - .035, s * 1.5, 3.44, z + .035).rot('z', s * -22.5, s * 1.06, 3.5, 0); if (i > 0) lantern(m, 3.44, (zs[i - 1] + z) / 2); }
    }

    // ---------- 端墙 ----------
    static void end(Mesh m, int e) {
        double z0 = e * 3.88, z1 = e * 3.95; m.box(cream, -1.52, FLOOR, z0, 1.52, 2.02, z1).face(navy, e > 0 ? 5 : 4); m.box(teak, -1.55, 2.02, e * 3.85, 1.55, 2.09, e * 3.97);
        for (int s : LR) { m.box(ivory, s * 1.44, 2.09, z0, s * 1.53, 3.2, z1); m.box(ivory, s * .5, 2.09, z0 + e * .01, s * .56, 3.33, z1 - e * .01); m.box(brass, s * .62, 2.5, e * 3.9, s * 1.44, 2.54, e * 3.94); }
        m.disc(brass, 'z', 0, 1.58, e * 3.955, .24, .025, 0); m.disc(Mat.paint(IVORY), 'z', 0, 1.58, e * 3.97, .19, .025, 0); m.disc(Mat.paint(COPPER), 'z', 0, 1.58, e * 3.985, .11, .025, 0);
    }

    // ---------- 驾驶室 ----------
    static void cab(Mesh m) {
        Mat apron = Mat.panel(NAVY, 0xe3d3a8, .08); double k = .4596;
        // 正面三折：中间一面，两侧各折 45 度
        m.box(apron, -.95, 1.0, 3.94, .95, 1.98, 4.0).face(cream, 4); m.box(navyPlain, -.95, .42, 3.94, .95, 1.0, 3.99); m.box(brass, -.97, 1.98, 3.93, .97, 2.05, 4.03); m.box(brass, -.96, .97, 3.95, .96, 1.02, 4.015); m.box(cream, -.95, 3.08, 3.94, .95, 3.44, 4.0);
        for (double x : new double[]{-.92, 0, .92}) m.box(ivory, x - .035, 2.05, 3.94, x + .035, 3.08, 4.0); for (int s : LR) m.box(glass, s * .035, 2.05, 3.965, s * .885, 3.08, 3.97).only(4, 5).ghost();
        for (int s : LR) {
            double cx = s * 1.262, cz = 3.662; m.box(navyPlain, cx - k, .42, cz - .03, cx + k, 1.0, cz + .03).rot('y', s * 45, cx, 0, cz); m.box(apron, cx - k, 1.0, cz - .03, cx + k, 1.98, cz + .03).face(cream, 4).rot('y', s * 45, cx, 0, cz);
            // 前檐斜板顺着车顶的坡分六级
            for (int i = 0; i < 6; i++) { double u = i == 0 ? -k : -.286 + .149 * (i - 1), v = -.286 + .149 * i; m.box(cream, cx + s * u, 3.08, cz - .03, cx + s * Math.min(v, k), i == 0 ? 3.44 : 3.446 - .0437 * i, cz + .03).rot('y', s * 45, cx, 0, cz); }
            m.box(brass, cx - k, 1.98, cz - .04, cx + k, 2.05, cz + .05).rot('y', s * 45, cx, 0, cz); m.box(glass, cx - k + .05, 2.05, cz, cx + k - .05, 3.08, cz + .005).only(4, 5).ghost().rot('y', s * 45, cx, 0, cz); m.box(ivory, s * 1.53, FLOOR, 3.26, s * 1.6, 3.2, 3.33);
            m.box(cream, s * 1.54, FLOOR, 2.72, s * 1.6, 1.98, 3.26).face(navy, s > 0 ? 1 : 0); m.box(teak, s * 1.52, 1.98, 2.7, s * 1.62, 2.05, 3.3); m.box(ivory, s * 1.53, FLOOR, 2.66, s * 1.6, 3.2, 2.73);
            m.disc(brass, 'z', s * .72, 1.3, 4.01, .13, .02, 0); m.disc(Mat.raw(0xffffc65c), 'z', s * .72, 1.3, 4.03, .09, .02, 15);
        }
        m.disc(brass, 'z', 0, 1.56, 4.03, .27, .05, 0); m.disc(lamp, 'z', 0, 1.56, 4.06, .2, .05, 15);
        for (int i = -4; i <= 4; i++) m.box(i % 2 == 0 ? brass : navyPlain, i * .19 - .045, .3, 4.03, i * .19 + .045, .8, 4.08).rot('x', -22.5, 0, .8, 4.05); m.box(dark, -.92, .74, 3.96, .92, .84, 4.1);
        // 操纵台、隔断与前排座
        m.box(teak, -.7, FLOOR, 3.45, .7, 1.86, 3.74); m.box(Mat.paint(0x2c3138), -.72, 1.86, 3.42, .72, 1.9, 3.78); m.disc(brass, 'y', .36, 1.93, 3.58, .14, .03, 0); m.box(dark, .34, 1.9, 3.56, .38, 2.02, 3.6); m.box(brass, .34, 2.0, 3.42, .38, 2.04, 3.6); for (double x : new double[]{-.42, -.16}) m.disc(Mat.paint(IVORY), 'z', x, 1.68, 3.44, .09, .015, 0);
        m.box(cream, -1.46, FLOOR, 1.75, 1.46, 1.98, 1.81).face(Mat.wood(TEAK, .25, 1), 4, 5); m.box(brass, -1.46, 1.98, 1.74, 1.46, 2.03, 1.82); bench(m, CAB_ROW, 1.12);
        // 车顶铜铃
        m.box(dark, -.16, 3.5, 3.28, -.12, 3.86, 3.32); m.box(dark, .12, 3.5, 3.28, .16, 3.86, 3.32); m.box(dark, -.16, 3.86, 3.28, .16, 3.9, 3.32); m.disc(brass, 'y', 0, 3.78, 3.3, .07, .07, 0); m.disc(brass, 'y', 0, 3.68, 3.3, .11, .04, 0);
    }

    /** 登车踏板：木面、铜边与防滑条，搭在站台边沿。 */
    static Mesh gangplank() {
        Mesh m = new Mesh("gangplank", PLANK_PART.scale(), PLANK_PART.x(), 0, 0); double l = PLANK, w = PLANK_HALF; m.box(Mat.wood(0xb98350, .22, 2), 0, -.045, -w + .05, l, 0, w - .05).face(dark, 2);
        for (int s : LR) m.box(brass, 0, -.05, s * (w - .05), l, .02, s * w); m.box(brass, l, -.05, -w, l + .03, .004, w); for (double x : new double[]{l - .16, l - .3, l - .44}) m.box(Mat.paint(0xf0c94a), x - .03, 0, -w + .12, x + .03, .008, w - .12); return m;
    }
}
