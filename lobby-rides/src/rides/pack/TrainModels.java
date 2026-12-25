package rides.pack;

import rides.core.Layout;
import static rides.core.Layout.*;

/** 环岛列车：圆角车身的动力车与客车、可放下的侧板。原点在轨面，前进方向为 +z。造型与配色取自导视图标：奶白车身，藏蓝腰线夹在两道黄铜细线之间，正中一盏大灯，两旁各一盏红灯；侧面挂救生圈圆章。 */
final class TrainModels {
    static final int NAVY = 0x1f2e69, CREAM = 0xfffaf0, YELLOW = 0xffdc74, BRASS = 0xcf9834, RED = 0xc4312f, TEAK = 0xb9864f, DARK = 0x2a3044, STEEL = 0x6b7380;
    static final int[] LR = {1, -1};
    /** 大面积的漆面：颗粒比一般漆面更淡。 */
    static Mat satin(int c) { return p -> Mat.mul(Mat.rgb(c), 1 - Mat.hash(p.i, p.j, p.seed) * .018); }
    static final Mat navy = Mat.paint(NAVY), cream = Mat.paint(CREAM), white = satin(CREAM), yellow = satin(YELLOW), brass = Mat.paint(BRASS), red = Mat.paint(RED), dark = Mat.paint(DARK), steel = Mat.paint(STEEL), teak = Mat.wood(TEAK, .5), deck = Mat.wood(0xa9763f, .16, 2), lamp = Mat.raw(0xfffffaec);
    /** 车里窗台以下的护墙板，竖着拼。 */
    static final Mat panel = Mat.wood(0xc08d55, .16, 1);
    /** 顶棚：奶白窄板顺着长度方向拼，板与板之间一道浅缝。 */
    static final Mat bead = p -> { double s = p.f < 2 ? p.h : p.w, q = p.f < 2 ? p.v : p.u, w = s / Math.round(s / .16); return Mat.mul(white.at(p), q - Math.floor(q / w + 1e-6) * w < p.px ? .84 : 1); };
    /** 车窗玻璃：从外面看是藏蓝色，斜着两道反光；只画朝外的一面，坐在里面看出去完全透明。 */
    static final Mat glass = p -> { double d = (p.X + p.Z) * .8 - p.Y, q = d / 1.28 - Math.floor(d / 1.28); return q > .40 && q < .49 || q > .54 && q < .57 ? 0x9c5884ba : 0xa81b285e; };

    // ---------- 车身外壳 ----------
    /** 腰线以下、以上的半宽；车身底、腰线、车顶的高度；上下圆角半径；车头正面的位置。 */
    static final double LOW = BODY, UP = 1.5, BOT = .8, BELT = HINGE_Y + FLAP, TOP = 4.12, RT = .55, RB = .3, NOSE = 4.36, T = Math.tan(Math.PI / 16);
    /** 腰线的下沿与上沿，离窗台正好 17 与 3 个像素（每格 32 个），各段车身上的线才接得齐；RAIL 为车顶檐下一道藏蓝细线的下沿，线宽两个像素，同样落在像素边上。 */
    static final double B0 = BELT - 17 / 32.0, B1 = BELT - 3 / 32.0, RAIL = TOP - RT + RT * T - 4 / 32.0;
    private static final Mat line = satin(BRASS), band = satin(NAVY);
    /** 高 y 处的漆色：藏蓝宽带上下各隔一道奶白，再各一道黄铜细线。 */
    static Mat stripe(double y) { double k = (BELT - y) * 32; return k > 3 && k < 5 || k > 15 && k < 17 ? line : k > 7 && k < 13 || y > RAIL && y < RAIL + 2 / 32.0 ? band : white; }
    static final Mat livery = p -> stripe(p.Y).at(p);

    /** 外壳的一圈：整圈内收 d，板厚 t，下半截自 z0 到 z1，上半截的前沿再退后 back；end 为露出的端面（4 朝后、5 朝前），另一头也画，-1 为两头都没有。what 为 0 画整圈，1 不画两侧立面，2 只画两侧立面。 */
    static void ring(Mesh m, double d, double t, double z0, double z1, double back, int end, int what) {
        double r = RT - d, q = RB - d, u = z1 - back, hr = r * T, hq = q * T; int e = end < 0 ? 1 : end, g = end < 0 ? 1 : 9 - end;
        if (what < 2) { m.box(livery, -UP + RT - hr, TOP - d - t, z0, UP - RT + hr, TOP - d, u).only(3, end < 0 ? 3 : e, end < 0 ? 3 : g); m.box(livery, -LOW + RB - hq, BOT + d, z0, LOW - RB + hq, BOT + d + t, z1).only(2, end < 0 ? 2 : e, end < 0 ? 2 : g); }
        for (int s : LR) {
            int o = s > 0 ? 1 : 0; if (what < 2) { m.bend(livery, s * (UP - RT), TOP - RT, r, s > 0 ? 0 : 1, t, z0, u, b -> b.only(1, e, g)); m.bend(livery, s * (LOW - RB), BOT + RB, q, s > 0 ? 3 : 2, t, z0, z1, b -> b.only(1, e, g)); }
            if (what == 1) continue; int c = end < 0 ? o : e, k = end < 0 ? o : g; m.box(livery, s * (UP - d - t), BELT - .02, z0, s * (UP - d), TOP - RT + hr, u).density(32).only(o, c, k); m.box(livery, s * (LOW - d - t), BOT + RB - hq, z0, s * (LOW - d), B0, z1).only(o, c, k); m.box(livery, s * (LOW - d - t), B0, z0, s * (LOW - d), BELT, z1).density(32).only(o, 3, c, k);
        }
    }
    /** (x,y) 是否在内收 d 的车身轮廓里。 */
    static boolean in(double x, double y, double d) {
        x = Math.abs(x); if (y > TOP - d || y < BOT + d || x > (y > BELT ? UP : LOW) - d) return false; double cx = y > BELT ? UP - RT : LOW - RB, cy = y > BELT ? TOP - RT : BOT + RB, r = (y > BELT ? RT : RB) - d, a = x - cx, b = Math.abs(y - cy); if (a < 0 || (y > BELT ? y < cy : y > cy)) return true;
        for (int i = 0; i < 5; i++) if (a * Math.cos(i * Math.PI / 8) + b * Math.sin(i * Math.PI / 8) > r) return false; return true;
    }
    /** 点到圆角窗洞边沿的距离，洞里为负：洞中心 (u,v)、半宽 a、半高 b、圆角 r。 */
    static double gap(double x, double y, double u, double v, double a, double b, double r) { double p = Math.abs(x - u) - a + r, q = Math.abs(y - v) - b + r; return Math.hypot(Math.max(p, 0), Math.max(q, 0)) + Math.min(Math.max(p, q), 0) - r; }
    /** 开窗的蒙皮：洞里透空，洞边一圈胶条，外面再一道压条。 */
    static Mat pane(Mat skin, java.util.function.ToDoubleFunction<Mat.P> gap) { return pane(skin, navy, gap); }
    static Mat pane(Mat skin, Mat seal, java.util.function.ToDoubleFunction<Mat.P> gap) { return p -> { double d = gap.applyAsDouble(p); return d < 0 ? 0 : d < .036 ? seal.at(p) : d > .066 && d < .098 ? Mat.mul(skin.at(p), .86) : skin.at(p); }; }

    static Mesh motor() { Mesh m = new Mesh("motor", MOTOR_PART.scale(), 0, MOTOR_PART.y(), 0); hull(m, true); m.lit = Mesh.INSIDE; bench(m, -3.72, 2.4); cab(m); return m; }
    static Mesh coach() { Mesh m = new Mesh("coach", COACH_PART.scale(), 0, COACH_PART.y(), 0); hull(m, false); m.lit = Mesh.INSIDE; bench(m, -3.72, 3.72); return m; }

    /** 细柱上黄铜扶手的下端。 */
    static final double GRAB = 1.84;
    /** 客车两端都接通道；动力车 +z 一端是车头。 */
    static void hull(Mesh m, boolean nose) {
        // 两端各一圈略微高起的包边，压住车顶与车底的边
        double a = -HALF + .06, b = BAYS * BAY / 2, lip = .025, over = lip + .012, foot = nose ? 4.07 : b; if (!nose) ring(m, 0, .06, a + lip, b - lip, 0, -1, 1); ring(m, -.003, .073, a, a + over, 0, 4, 0); ring(m, -.003, .073, nose ? b : b - over, nose ? b + over : b, 0, nose ? 4 : 5, 0);
        for (int s : LR) {
            int o = s > 0 ? 1 : 0; m.lit = Mesh.INSIDE;
            // 车窗之间的细柱自地板立到窗上的横梁，柱脚一圈藏蓝，手扶的一段包黄铜，两头珊瑚红
            for (int i = 1; i < (nose ? BAYS + 1 : BAYS); i++) { double z = -b + i * BAY; m.box(cream, s * (UP - .12), FLOOR, z - .025, s * (UP - .07), 3.6, z + .025).only(0, 1, 4, 5); m.box(navy, s * (UP - .135), FLOOR, z - .04, s * (UP - .055), FLOOR + .05, z + .04).only(0, 1, 3, 4, 5); if (i == BAYS) continue; m.box(brass, s * (UP - .127), GRAB, z - .032, s * (UP - .063), GRAB + .42, z + .032).only(0, 1, 4, 5); for (double y : new double[]{GRAB, GRAB + .39}) m.box(red, s * (UP - .135), y, z - .04, s * (UP - .055), y + .03, z + .04); } m.box(cream, s * (UP - .13), 3.5, a, s * (UP - .07), 3.72, b).only(0, 1, 2); m.box(teak, s * 1.29, FLOOR - .06, -b, s * HINGE_X, FLOOR - .003, foot).only(o, 3);
            // 车门两端的门框，外侧让出车窗与侧板的厚度
            for (int e : LR) { double z = e * (b - .001), y = e * (b - .05); int f = e > 0 ? 4 : 5; boolean open = nose && e > 0; int in = open ? 1 - o : o, g = open ? 5 : f; m.box(cream, s * (LOW - .13), HINGE_Y - .004, y, s * (HINGE_X - .003), BELT - .003, z).only(o, in, 3, f, g); m.box(cream, s * (UP - .134), BELT - .003, y, s * (UP - .053), 3.72, z).only(o, in, f, g); } m.lit = 0;
            // 车窗上方的侧墙与地板外沿
            m.box(livery, s * (UP - .06), WING_Y, a + lip, s * UP, TOP - RT + RT * T, nose ? b : b - lip).only(o, 2);
            m.box(navy, s * 1.42, .98, -b, s * (LOW - .005), HINGE_Y - .005, b).only(o, 3);
        }
        // 地板铺到车头墙根，上面是天花板与顶灯
        m.lit = Mesh.INSIDE; m.box(deck, -1.3, FLOOR - .05, a, 1.3, FLOOR, foot).only(3); m.box(bead, -1.0, 3.74, a, 1.0, 3.8, b).only(2).density(32).tall(.5); for (int s : LR) m.bend(bead, s * (UP - RT), TOP - RT, .42, s > 0 ? 0 : 1, .03, a, b, x -> x.only(0).density(32)); for (double z : new double[]{-2.56, 0, 2.56}) { m.disc(cream, 'y', 0, 3.72, z, .24, .03, 0); m.disc(lamp, 'y', 0, 3.70, z, .18, .03, 15); } m.lit = 0;
        // 车顶中央的通风脊
        m.box(white, -.5, TOP - .02, -3.3, .5, TOP + .07, 3.2).only(0, 1, 3, 4, 5); m.box(white, -.42, TOP + .05, -3.2, .42, TOP + .11, 3.1).only(0, 1, 3, 4, 5); for (int i = 0; i < 5; i++) m.box(navy, -.26, TOP + .1, -2.6 + i * 1.28, .26, TOP + .125, -2.3 + i * 1.28).only(0, 1, 3, 4, 5);
        end(m, -1); if (nose) nose(m); else end(m, 1); under(m, nose);
    }

    /** 一排车窗：蒙皮、玻璃与雨檐。s 为所在一侧，x 为蒙皮外面到中线的距离，y0 为车窗铰链的高度。inner 为真时里面也画。 */
    static void windows(Mesh m, int s, double x, double y0, boolean inner) {
        int o = s > 0 ? 1 : 0; double b = BAYS * BAY / 2, lo = y0 - WING_Y + BELT - .02, v = y0 - WING_Y + 2.77; Mat skin = pane(p -> satin(CREAM).at(p), p -> { double d = 9; for (int i = 0; i < BAYS; i++) d = Math.min(d, gap(p.z, p.y, bay(i), v, .51, .69, .17)); return d; });
        m.box(skin, s * (x - .02), lo, -b + .01, s * x, y0, b - .01).only(o).density(64).ghost(); m.box(glass, s * (x - .06), lo + .02, -b + .02, s * (x - .035), y0 - .02, b - .02).only(o).ghost(); m.box(navy, s * x, y0 - WING_Y + RAIL, -b + .02, s * (x + .03), y0 - WING_Y + RAIL + 2 / 32.0, b - .02).only(o, 2, 3, 4, 5);
        if (inner) { m.box(cream, s * (x - .05), y0 - .03, -b + .01, s * x, y0, b - .01).only(3, 4, 5); m.box(skin, s * (x - .05), lo, -b + .01, s * (x - .03), y0, b - .01).only(1 - o).density(96).glow(Mesh.INSIDE).ghost(); m.box(glass, s * (x - .04), lo + .02, -b + .02, s * (x - .03), y0 - .02, b - .02).only(1 - o).ghost(); m.box(cream, s * (x - .05), lo - .03, -b + .01, s * x, lo, b - .01).only(2, 4, 5, o, 1 - o); }
    }

    /** 与邻车相接的一端：平整的端墙与折棚。 */
    static void end(Mesh m, int e) {
        double z = e * (BAYS * BAY / 2), w = e * HALF; ring(m, .05, .06, Math.min(z, w), Math.max(z, w), 0, e > 0 ? 5 : 4, 0);
        m.box(Mat.clip(livery, p -> in(p.x, p.y, .08)), -LOW + .08, BOT + .08, w - e * .03, LOW - .08, TOP - .08, w - e * .004).only(e > 0 ? 5 : 4).density(32); m.lit = Mesh.INSIDE; m.box(Mat.clip(white, p -> in(p.x, p.y, .075) && p.y > FLOOR), -LOW + .07, BOT + .1, z - e * .03, LOW - .07, TOP - .07, z - e * .02).only(e > 0 ? 4 : 5);
        // 端墙里面：窗台以下是柚木护墙板与压条，上面挂一枚圆章
        double r = .44, x = LOW - .13; int f = e > 0 ? 4 : 5; m.box(panel, -x, FLOOR, z - e * .036, x, BELT - .05, z - e * .03).only(f); m.box(teak, -x, BELT - .05, z - e * .06, x, BELT - .003, z - e * .03).only(f, 2, 3); m.box(badge, -r, 2.92 - r, z - e * .045, r, 2.92 + r, z - e * .03).only(e > 0 ? 4 : 5).density(64 / r).ghost(); m.lit = 0;
        // 折棚
        for (int i = 0; i < 3; i++) { double q = .8 - i % 2 * .06, h = 3.38 - i % 2 * .06; m.box(dark, -q, 1.0 + i % 2 * .06, w + e * (.0 + i * .14), q, h, w + e * (.14 + i * .14)).face(Mat.flat(0x1b2030), e > 0 ? 5 : 4); }
    }

    /** 车头正面腰线以上比以下退后的距离；车头各边的圆角半径；正面平直部分离外缘的距离。 */
    static final double BACK = .06, RN = .3, W = RN * (1 - T);
    /** 侧面收向端面的圆边折成两片，半径为 1 时各自的起止位置与倾角。 */
    private static final double[][] CURVE = {{-T, Math.tan(Math.PI / 8), 22.5}, {-Math.tan(Math.PI / 8), T, 67.5}};
    /** 圆筒收向端面的圆边，朝第 i 个四分方向（自 +x 转向 +y）的一格：圆筒中心 (u,v)、半径 r、每格 22.5 度，圆边半径 n，圆心在 z=c，s 为端面的朝向，px 为像素密度，tone 为两片各自的明暗。两端是斜口，沿圆周的像素密四倍，斜口才平直；漆面颗粒仍是方的。 */
    static void curve(Mesh m, Mat coat, double u, double v, double r, int i, double n, double c, int s, double px, double... tone) {
        boolean h = i % 2 == 0; int d = i < 2 ? 1 : -1; double w = r * T, a = d * (r - .05), b = d * r; Mat skin = Mat.clip(p -> { if (h) p.j /= 4; else p.i /= 4; return coat.at(p); }, p -> Math.abs(h ? p.Y - v : p.X - u) < d * (h ? p.X - u : p.Y - v) * T + .125 / px);
        for (int k = 0; k < 2; k++) { double[] q = CURVE[k]; double z0 = c + s * n * q[0], z1 = c + s * n * q[1]; Mesh.Box x = h ? m.box(skin, u + a, v - w, z0, u + b, v + w, z1).only(d > 0 ? 1 : 0) : m.box(skin, u - w, v + a, z0, u + w, v + b, z1).only(d > 0 ? 3 : 2); x.density(h ? px : px * 4).tall(h ? 4 : .25).ghost(); if (tone.length > 0) x.tone = tone[k]; if (h) x.rot('y', -d * s * q[2], u + d * (r - n), 0, c); else x.rot('x', d * s * q[2], 0, v + d * (r - n), c); }
    }

    /** 车头：各边用斜面收圆；正面两扇窗、三盏灯、一道黄铜保险杠。 */
    static void nose(Mesh m) {
        double r = RN, b = BAYS * BAY / 2, z = NOSE - r + r * T, front = NOSE - r, side = LOW - RB, k = RB * T; ring(m, 0, .06, -HALF + .085, front + .006, 0, -1, 1); ring(m, 0, .06, b, z, BACK, -1, 2); int from = m.boxes.size();
        // 车底与两侧的下圆边伸到车头，正面的下圆边；都在与四角斜片的交界处裁齐
        m.box(white, -side - k, BOT, front + .006, side + k, BOT + .06, z).only(2); for (int s : LR) m.bend(Mat.clip(white, p -> p.Z - front < (Math.abs(p.X) - side) * T + p.px / 2), s * side, BOT + RB, RB, s > 0 ? 3 : 2, .06, front - .004, z, q -> q.only(1).density(128)); for (int i = 1; i < 4; i++) m.box(Mat.clip(white, p -> Math.abs(p.X) - side < (p.Z - front) * T + p.px / 2), -side - k, BOT + RB - k, NOSE - .05, side + k, BOT + RB + k, NOSE).density(64).only(5).rot('x', 22.5 * i, 0, BOT + RB, front);
        for (double[] q : CURVE) {
            double g = r * q[0], h = r * q[1]; for (int s : LR) for (double[] y : new double[][]{{BOT + RB - RB * T, B0, LOW, 0}, {B0, BELT, LOW, 0}, {BELT, TOP - RT + RT * T, UP, BACK}}) { double x = s * (y[2] - r), c = NOSE - r - y[3]; m.box(y[0] < BELT ? livery : Mat.clip(livery, p -> corner(p, false)), x + s * (r - .05), y[0], c + g, x + s * r, y[1], c + h).density(y[0] == B0 ? 32 : 64).only(s > 0 ? 1 : 0, y[1] == BELT ? 3 : s > 0 ? 1 : 0).rot('y', -s * q[2], x, 0, c); }
            double w = UP - RT + RT * T, c = NOSE - r - BACK; m.box(Mat.clip(livery, p -> corner(p, true)), -w, TOP - .05, c + g, w, TOP, c + h).density(64).only(3).rot('x', q[2], 0, TOP - r, c);
        }
        for (Mesh.Box q : m.boxes.subList(from, m.boxes.size())) q.ghost(); for (double d : new double[]{22.5, 45, 67.5}) m.more.add(corner(d)); for (double d : new double[]{22.5, 67.5}) m.more.add(chin(d));
        double hem = RAIL + 2 / 32.0; for (double[] y : new double[][]{{BELT, hem}, {hem, TOP - W}}) m.box(Mat.clip(pane(livery, TrainModels::front), p -> in(p.x, p.y, W - p.px * .75)), -UP + W, y[0], NOSE - BACK - .03, UP - W, y[1], NOSE - BACK).only(5).density(64).ghost(); m.box(livery, -LOW + W, BOT + W, NOSE - .03, LOW - W, B0, NOSE).only(5).density(32); m.box(livery, -LOW + W, B0, NOSE - .03, LOW - W, BELT, NOSE).density(32).only(5);
        // 正面自檐下细线的上沿分成两块，线与转角对齐。腰线处的窗台
        m.box(Mat.clip(white, p -> { double u = Math.abs(p.x) - LOW + r, v = p.z - NOSE + r; return u < 0 || v < 0 || Math.hypot(u, v) < r - .004; }), -LOW + .01, BELT - .02, NOSE - r - .1, LOW - .01, BELT - .003, NOSE - .005).only(3).density(32).ghost();
        m.box(glass, -1.2, 2.1, NOSE - BACK - .06, 1.2, 3.56, NOSE - BACK - .04).only(5).ghost();
        // 里面只留中间与两角的细窗柱，窗台下是内墙
        m.lit = Mesh.INSIDE; for (double x : new double[]{0, 1.33, -1.33}) m.box(cream, x - .03, BELT, 4.12, x + .03, 3.6, 4.18).only(0, 1, 4); m.box(panel, -1.5, FLOOR, 4.06, 1.5, BELT - .04, 4.1).only(4); m.box(teak, -1.5, BELT - .06, 3.98, 1.5, BELT - .01, 4.12).only(3, 4);
        for (int s : LR) { int in = s > 0 ? 0 : 1; m.box(panel, s * (LOW - .13), FLOOR, b, s * (LOW - .06), BELT - .02, 4.07).only(in); m.box(white, s * (LOW - .13), BELT - .02, b, s * (LOW - .01), BELT - .003, NOSE - r - .1).only(3, in); } m.lit = 0;
        // 正中的大灯与两旁的红灯，都有黄铜灯圈
        lamp(m, 0, .295, .21, 0xfffffdf2, 0xfffbe39a, 15); for (int s : LR) lamp(m, s * .95, .165, .115, 0xffe8604f, 0xffb82a29, 9);
        // 雨刮停在窗下沿：底座在窗台上，短臂托着横放的胶条。只画朝外的面，坐在前排看不到
        for (int s : LR) { double x = s * .2, y = BELT + .03, f = NOSE - BACK; m.box(navy, x - .045, BELT - .01, f, x + .045, y + .035, f + .036).only(5); m.box(navy, x, y - .014, f, x + s * .3, y + .014, f + .029).only(2, 5).rot('z', s * 22.5, x, y, 0); m.box(dark, s * .26, y + .1, f, s * .98, y + .13, f + .022).only(2, 5, s > 0 ? 1 : 0); }
        // 保险杠，下面的挡板接着侧裙的波浪
        m.box(brass, -1.02, .54, 4.16, 1.02, .71, 4.46); for (int s : LR) { m.box(brass, s * 1.0, .54, 4.158, s * 1.1, .71, 4.40); m.box(brass, s * 1.09, .56, 4.156, s * 1.15, .69, 4.36); m.box(navy, s * .62, .57, 3.9, s * .82, .68, 4.17); } m.box(wave(0), -1.12, .13, 4.2, 1.12, .55, 4.32).density(32).only(0, 1, 2, 4, 5);
        crest(m, TOP + .01, NOSE - BACK + .075);
    }
    /** 车头站徽：一枚立着的救生圈，下半截贴着前檐，上半截由两根黄铜斜撑连到车顶。(y,z) 为圆心。圈身的红白取自图标，RING0、RING1 为红白带在图标上的内外半径。 */
    private static void crest(Mesh m, double y, double z) {
        double r = .48, in = r * .73, a = y + .36, b = z - .04; java.awt.image.BufferedImage im = Mat.icon("train"); java.util.function.Predicate<Mat.P> disc = p -> Math.hypot(p.X, p.Y - y) < r * .8;
        Mat ring = p -> { double u = p.X / r, v = (p.Y - y) / r, q = Math.hypot(u, v), g = q * Math.cos(Math.IEEEremainder(Math.atan2(v, u), Math.PI / 8)), e = p.px * 2 / r, k = (p.f > 3 ? RING0 + (RING1 - RING0) * Math.max(0, Math.min(1, (q - .73) / .29)) : .87) / q / 2; return Mat.mul(0xff000000 | Mat.area(im, .5 + u * k, .5 - v * k, p.px / r / 2), p.f > 3 && (g > 1 - e || g < .73 + e) ? .86 : 1); };
        m.hoop(ring, 0, y, in, r, z - .05, z + .05, 64 / r); m.box(Mat.clip(badge, disc), -r, y - r, z, r, y + r, z + .015).only(5).density(64 / r).ghost(); m.box(Mat.clip(navy, disc), -r, y - r, z - .015, r, y + r, z).only(4).density(64).ghost();
        for (int s : LR) { m.box(brass, s * .2 - .02, a - .56, b - .02, s * .2 + .02, a, b + .02).rot('x', 45, 0, a, b); m.box(navy, s * .2 - .055, TOP - .01, b - (a - TOP) - .08, s * .2 + .055, TOP + .03, b - (a - TOP) + .08); }
    }
    private static final double RING0 = .745, RING1 = .97;
    /** 一盏圆灯：灯圈半径 a、灯面半径 b，灯面自左上的亮处渐变到边上。 */
    private static void lamp(Mesh m, double x, double a, double b, int hot, int rim, int glow) { double y = 1.13; m.disc(brass, 'z', x, y, NOSE - .06, a, .11, 0, 16); int n = m.boxes.size(); m.disc(p -> Mat.mix(hot, rim, Math.min(1, Math.hypot(p.X - x + b * .3, p.Y - y - b * .3) / b)), 'z', x, y, NOSE + .04, b, .03, glow, 16); for (Mesh.Box q : m.boxes.subList(n, m.boxes.size())) q.density(48); }
    /** 车头上面两角斜着朝外的几片：整体绕 z 轴转过 deg 度，每次转角各顾到左右两角的一片。 */
    static Mesh corner(double deg) {
        Mesh m = new Mesh("motor_" + (int) deg, MOTOR_PART.scale(), 0, MOTOR_PART.y(), 0); m.spin = deg; double k = Math.toRadians(deg), cos = Math.cos(k), sin = Math.sin(k);
        for (int i = 0; i < 2; i++) { double x = (i == 0 ? 1 : -1) * (UP - RT), y = TOP - RT - m.oy; curve(m, white, x * cos + y * sin, y * cos - x * sin + m.oy, RT, i, RN, NOSE - RN - BACK, 1, 128); }
        return m;
    }
    /** 上边或两侧的弧板伸到上面两角时，只留与斜片交界以内的部分。 */
    private static boolean corner(Mat.P p, boolean flat) { double a = Math.abs(p.X) - UP + RT, b = p.Y - TOP + RT; return (flat ? a : b) < Math.max(flat ? b : a, 0) * T + p.px / 2; }
    /** 车头下面两角：整体绕 y 轴转过 deg 度，左角用朝前的一面，右角用朝右的一面，各三片向车底收圆。客户端按朝前或朝侧面给它们打光，与旁边的车身一致。 */
    static Mesh chin(double deg) {
        Mesh m = new Mesh("motor_chin_" + (int) deg, MOTOR_PART.scale(), 0, MOTOR_PART.y(), 0); m.about = 'y'; m.spin = deg; double k = Math.toRadians(deg), cos = Math.cos(k), sin = Math.sin(k), r = RB, h = r * T, w = r * Math.tan(Math.PI / 8), y = BOT + r, wide = Math.tan(Math.PI / 8), hi = deg < 45 ? wide : T, lo = deg < 45 ? T : wide;
        for (int s : LR) for (int i = 1; i < 4; i++) {
            double x = s * (LOW - r) * cos - (NOSE - r) * sin, z = s * (LOW - r) * sin + (NOSE - r) * cos; Mat coat = Mat.clip(white, p -> { double q = s > 0 ? p.X - x : p.Z - z, a = s > 0 ? p.Z - z : x - p.X; return q < a * hi + p.px / 2 && -q < a * lo + p.px / 2; });
            if (s > 0) m.box(coat, x - w, y - h, z + r - .05, x + w, y + h, z + r).only(5).density(128).ghost().rot('x', 22.5 * i, 0, y, z); else m.box(coat, x - r, y - h, z - w, x - r + .05, y + h, z + w).only(0).density(128).ghost().rot('z', 22.5 * i, x, y, 0);
        } return m;
    }
    static double front(Mat.P p) { return gap(Math.abs(p.x), p.y, .62, 2.83, .51, .66, .17); }

    /** 藏蓝底上两道波浪，沿 axis 方向起伏：上面奶白，下面浅蓝。 */
    static Mat wave(int axis) { Mat blue = satin(0x6699d8); return p -> p.f / 2 == axis || p.f / 2 == 1 ? navy.at(p) : (crest(p, axis, .21, 0) < .03 ? white : crest(p, axis, .33, 2.2) < .018 ? blue : navy).at(p); }
    /** 离一道波浪的距离：y 为波浪离板上沿的平均深度，shift 为相位。 */
    private static double crest(Mat.P p, int axis, double y, double shift) { double k = 2 * Math.PI / .56, t = p.along(axis) * k + shift; return Math.abs(p.v - y - .045 * Math.sin(t)) / Math.hypot(1, .045 * k * Math.cos(t)); }
    /** 车轮：钢轮圈、藏蓝轮心与五根奶白轮辐。WHEEL 为轮心高度，轮缘离轨面留一线，过坡顶坡底时不会压进道砟。 */
    static final double WHEEL = .362;
    static final Mat wheel = p -> { if (p.f / 2 != 0) return Mat.paint(0x7a8492).at(p); double r = Math.hypot(p.Y - WHEEL, q(p.Z)), a = Math.atan2(p.Y - WHEEL, q(p.Z)) / (2 * Math.PI) * 5; return (r > .25 ? steel : r < .08 || Math.abs(a - Math.round(a)) * r * 1.26 < .03 ? cream : navy).at(p); };
    private static double q(double z) { double e = Math.abs(Math.abs(z) - BOGIE); return e - .52; }
    /** 裙板上画着波浪，两台转向架露在外面。 */
    static void under(Mesh m, boolean nose) {
        m.box(navy, -1.2, .5, -3.7, 1.2, .86, nose ? 4.1 : 3.7).only(0, 1, 4, 5, 2);
        for (int s : LR) m.box(wave(2), s * 1.3, .34, -1.44, s * 1.42, .84, 1.44).density(32).only(s > 0 ? 1 : 0, 2, 4, 5);
        for (double z : new double[]{-BOGIE, BOGIE}) {
            // 构架、两对车轮、轴箱与中间的弹簧
            m.box(dark, -.94, .36, z - .86, .94, .6, z + .86);
            for (int s : LR) {
                m.box(navy, s * 1.2, .5, z - .84, s * 1.29, .62, z + .84); m.box(navy, s * 1.2, .4, z - .2, s * 1.29, .5, z + .2); m.box(dark, s * 1.2, .74, z - .26, s * 1.33, .8, z + .26);
                for (int i = 0; i < 2; i++) { double q = z - .11 + i * .22; m.box(steel, s * 1.22, .62, q - .035, s * 1.29, .74, q + .035); for (int k = 0; k < 3; k++) m.box(steel, s * 1.2, .635 + k * .036, q - .07, s * 1.32, .655 + k * .036, q + .07); }
                for (int e : LR) { double q = z + e * .52; m.disc(wheel, 'x', s * 1.08, WHEEL, q, .325, .08, 0, 16); m.disc(dark, 'x', s * .98, WHEEL, q, .345, .02, 0, 16); m.box(steel, s * 1.18, .24, q - .11, s * 1.3, .47, q + .11); m.disc(cream, 'x', s * 1.31, .36, q, .075, .018, 0); m.box(navy, s * 1.2, .44, q - .15, s * 1.31, .5, q + .15); }
            }
        }
    }

    // ---------- 车内 ----------
    /** 居中的长凳，两面朝外，共用一道靠背。 */
    static void bench(Mesh m, double a, double b) {
        m.box(cream, -.6, FLOOR, a + .05, .6, 1.5, b - .05).only(0, 1, 4, 5); m.box(navy, -.62, FLOOR, a + .03, .62, FLOOR + .06, b - .03).only(0, 1, 3, 4, 5);
        for (int s : LR) { for (int i = 0; i < 3; i++) { double x = .19 + i * .19; m.box(teak, s * x, 1.53, a, s * (x + .17), 1.58, b); double y = 1.70 + i * .15; m.box(teak, s * .1, y, a, s * .145, y + .13, b).rot('z', s * 22.5, s * .12, 2.12, 0); } }
        m.box(dark, -.64, 1.5, a + .06, .64, 1.53, b - .06); m.box(teak, -.15, 2.1, a - .02, .15, 2.15, b + .02);
        for (double z : new double[]{a + .02, b - .07}) m.box(Mat.clip(teak, p -> Math.abs(p.x) < .1 + (2.12 - p.y) * Math.tan(Math.PI / 8)), -.35, 1.58, z, .35, 2.1, z + .05).ghost();
    }
    /** 车头的双人座与仪表台。 */
    static void cab(Mesh m) {
        double z = CAB_Z; m.box(cream, -1, FLOOR, z - .2, 1, 1.5, z + .16).only(0, 1, 4, 5); m.box(navy, -1.02, FLOOR, z - .22, 1.02, FLOOR + .06, z + .18).only(0, 1, 3, 4, 5); m.box(dark, -1.02, 1.5, z - .18, 1.02, 1.53, z + .16); for (int i = 0; i < 3; i++) { double a = z - .22 + i * .16; m.box(teak, -1.06, 1.53, a, 1.06, 1.58, a + .14); double y = 1.66 + i * .15; m.box(teak, -1.06, y, z - .345, 1.06, y + .13, z - .30); } for (int s : LR) m.box(navy, s * 1.0, 1.5, z - .36, s * 1.05, 2.13, z - .285);
        m.box(cream, -.5, FLOOR, 3.86, .5, 1.72, 4.07).only(0, 1, 4); m.box(navy, -.54, 1.72, 3.82, .54, 1.78, 4.07); for (int s : LR) m.disc(lamp, 'y', s * .3, 1.785, 3.94, .05, .012, 15); m.box(steel, -.02, 1.78, 3.9, .02, 1.93, 3.94); m.disc(red, 'y', 0, 1.95, 3.92, .045, .035, 0);
    }

    // ---------- 侧板 ----------
    /** 侧板外面：h 为离铰链的高度，s 为离本格正中的距离。腰线接着车身，格与格之间一道缝，门边内侧一道浅线，把手下一块凹陷。 */
    static int door(Mat.P p, double h, double s) { double y = HINGE_Y + h, e = Math.min(BAY / 2 - Math.abs(s), Math.min(h, FLAP - h)); int o = stripe(y).at(p); if (BAY / 2 - Math.abs(s) < .03) return Mat.mul(navy.at(p), 1.1); if (gap(s, y, GRIP, GRIP_Y, .15, .055, .05) < 0) return Mat.mul(o, .74); return e > .06 && e < .092 && (y < B0 - .03 || y > B1) ? Mat.mul(o, .88) : o; }
    /** 把手的位置：离本格正中的距离与高度。 */
    static final double GRIP = .4, GRIP_Y = 1.25;
    /** 救生圈圆章：每侧两枚，挂在从两头数第二格的侧板上，压着腰线。 */
    static final double BADGE = .31, BADGE_Y = 1.62;
    static final Mat badge = Mat.badge("train");
    static final Mat walk = Mat.wood(0xc08d55, .16, 0);
    static Mesh sides(boolean both) {
        Mesh m = new Mesh(both ? "train_sides" : "train_side", SIDES_PART.scale(), 0, SIDES_PART.y(), 0); double b = BAYS * BAY / 2; Mat out = p -> { double s = p.z + b; s -= Math.floor(s / BAY) * BAY + BAY / 2; return door(p, p.y - HINGE_Y, p.f == 1 ? -s : s); };
        for (int s : both ? LR : new int[]{1}) {
            windows(m, s, UP, WING_Y, false); m.box(out, s * HINGE_X, HINGE_Y, -b, s * BODY, HINGE_Y + FLAP, b).density(32).face(panel, s > 0 ? 0 : 1).face(cream, 3, 4, 5).face(navy, 2);
            for (int i = 0; i < BAYS; i++) { double z = bay(i), g = z - s * GRIP; if (badged(i)) m.box(badge, s * BODY, BADGE_Y - BADGE, z - BADGE, s * (BODY + .012), BADGE_Y + BADGE, z + BADGE).only(s > 0 ? 1 : 0).density(64 / BADGE).ghost(); m.box(navy, s * (BODY + .012), GRIP_Y - .02, g - .11, s * (BODY + .034), GRIP_Y + .02, g + .11); for (int e : LR) m.box(navy, s * (BODY - .01), HINGE_Y - .01, z + e * .4 - .07, s * (BODY + .02), HINGE_Y + .075, z + e * .4 + .07); }
        } return m;
    }
    /** 掀起的整排车窗，原点在上沿的铰链处。 */
    static Mesh wing() { Mesh m = new Mesh("train_wing", WING_PART.scale(), 0, 0, 0); windows(m, 1, 0, 0, true); return m; }
    /** 登车踏板：放下来的一格侧板，长度方向随站台远近拉伸。badge 为带圆章的一格。 */
    static Mesh gangplank(boolean badge) {
        Layout.Part part = badge ? PLANK_BADGE : PLANK_PART; Mesh m = new Mesh(part.model(), part.scale(), 0, 0, 0); double l = PLANK, w = BAY / 2, t = BODY - HINGE_X;
        // 立起来时 +x 朝上，圆章跟着横过来画，并随板长一起拉长
        if (badge) { double k = l / FLAP, x = (BADGE_Y - HINGE_Y) * k, r = BADGE; m.box(p -> { double u = p.u, v = p.v; p.u = p.w * (1 - v / p.h); p.v = p.h * u / p.w; int c = TrainModels.badge.at(p); p.u = u; p.v = v; return c; }, x - r * k, -t - .012, -r, x + r * k, -t, r).only(2).density(64 / r / k).tall(k).ghost(); } m.box(p -> door(p, p.x / l * FLAP, -p.z), 0, -t, -w, l, 0, w).density(32).face(p -> p.x > l * .93 ? yellow.at(p) : Math.abs(p.z) > w - .05 ? white.at(p) : walk.at(p), 3).face(cream, 0, 1, 4, 5); double g = (GRIP_Y - HINGE_Y) / FLAP * l, q = l / FLAP; m.box(navy, g - .02 * q, -t - .034, -GRIP - .11, g + .02 * q, -t - .012, -GRIP + .11); for (int e : LR) m.box(navy, -.01 * q, -t - .02, e * .4 - .07, .075 * q, -t + .01, e * .4 + .07); return m;
    }
}
