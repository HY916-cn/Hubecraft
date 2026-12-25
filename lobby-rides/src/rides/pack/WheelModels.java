package rides.pack;

import static rides.core.Layout.*;
import static rides.pack.TrainModels.*;

/** 摩天轮：奶白轮圈与辐条、莓粉灯带与轮毂；座舱上半截奶白、下半截浅青与沙金相间。轮圈原点在轮心，座舱原点在座舱中心。造型与配色取自导视图标，颜色提亮一档，抵消游戏对侧面的压暗。 */
final class WheelModels {
    static final int BERRY = 0xd96690, CYAN = 0x70f0ea, GOLD = 0xffdf74;
    static final Mat berry = Mat.paint(BERRY), rose = Mat.paint(0xe07a9c), gold = Mat.paint(GOLD), badge = Mat.badge("wheel");
    /** 座舱的玻璃，比车窗浅。 */
    static final Mat tint = p -> { double d = (p.X + p.Z) * .8 - p.Y, q = d / 1.28 - Math.floor(d / 1.28); return q > .40 && q < .49 || q > .54 && q < .57 ? 0x8cb9d6e6 : 0x8c5b7f9e; };
    /** 座舱中心到轮心的距离，与配置里的 wheel.radius 一致；轮圈两面到轮面的近、远距离；灯泡的间距。 */
    static final double R = 17.5, Z0 = .46, Z1 = .66, BULB = .78;

    /**
     * 轮圈的三分之一：四只抱住座舱的圆环、圆环之间的四段弧、对应的辐条。三片各错开 30 度后合成整轮。
     * 前后两面相同，中间用短杆连起来。
     */
    static Mesh rim() {
        Mesh m = new Mesh("wheel_rim", RIM_PART.scale(), 0, 0, 0); m.reach = 1.6; m.depth = .5; double t = Math.tan(Math.PI / 24);
        for (int k = 0; k < 4; k++) {
            double a = 90 * k, b = a + 45;
            for (int s : LR) {
                // 圆环之间的弧：内外两道弦杆，中间莓粉底板上五颗灯泡
                double out = 18.04 * t, in = 17.18 * t; m.box(cream, -out, 17.8, s * Z0, out, 18.04, s * Z1).rot('z', b, 0, 0, 0); m.box(cream, -in, 16.96, s * Z0, in, 17.18, s * Z1).rot('z', b, 0, 0, 0); m.box(sockets, -in, 17.16, s * .5, in, 17.82, s * .58).density(64).only(4, 5).glow(7).rot('z', b, 0, 0, 0);
                for (int i = -2; i <= 2; i++) bulb(m, i * BULB, 17.49, s * .57, s * .665, .125, b); for (int e : LR) { m.box(cream, e * 2.0 - .07, 17.16, s * .486, e * 2.0 + .07, 17.82, s * .64).rot('z', b, 0, 0, 0); }
                // 圆环两侧的短弦
                for (int e : LR) { m.box(cream, e * 1.86, 17.8, s * (Z0 + .012), e * (out + .02), 18.04, s * (Z1 - .012)).rot('z', a, 0, 0, 0); m.box(cream, e * 1.86, 16.96, s * (Z0 + .012), e * (in + .02), 17.18, s * (Z1 - .012)).rot('z', a, 0, 0, 0); }
                // 圆环，环外四颗轴帽
                double h = RING * T; for (int i = 0; i < 16; i++) m.box(white, -h, R + RING - .13, s * (Z0 + i % 2 * .004), h, R + RING, s * (Z1 + .02 - i % 2 * .004)).rot('z', 22.5 * i, 0, R, 0).rot2(a);
                for (int i = 0; i < 4; i++) m.box(berry, -.07, R + RING - .142, s * (Z1 + .01), .07, R + RING + .012, s * (Z1 + .055)).rot('z', 45 + 90 * i, 0, R, 0).rot2(a);
                // 主辐条接到圆环，细拉杆接到弧
                m.box(cream, -.13, 2.2, s * (Z0 + .016), .13, R - RING + .1, s * Z1).rot('z', a, 0, 0, 0); m.box(berry, -.035, 2.7, s * (Z1 - .01), .035, R - RING - .5, s * (Z1 + .015)).only(4, 5).rot('z', a, 0, 0, 0); m.box(cream, -.3, R - RING - .22, s * (Z0 + .03), .3, R - RING + .06, s * (Z1 + .034)).rot('z', a, 0, 0, 0); m.box(berry, -.09, R - RING - .15, s * (Z1 + .01), .09, R - RING - .01, s * (Z1 + .05)).rot('z', a, 0, 0, 0);
                m.box(cream, -.045, 2.2, s * .52, .045, 17.0, s * .6).rot('z', b, 0, 0, 0); m.box(berry, -.11, 16.78, s * .49, .11, 16.97, s * .63).rot('z', b, 0, 0, 0);
                // 半径中段的一道细圈，把辐条拉住
                double q = 9.3 * t; for (double c : new double[]{a, b}) m.box(cream, -q, 9.2, s * .5, q, 9.3, s * .62).rot('z', c, 0, 0, 0); m.box(berry, -.2, 9.12, s * .455, .2, 9.38, s * .69).rot('z', a, 0, 0, 0);
            }
            // 圆环与座舱之间的滚轴，前后两面之间的横杆
            for (int i = 0; i < 4; i++) m.box(steel, -.05, R + POD + .005, .01 - Z1, .05, R + RING - .125, Z1 - .01).rot('z', 45 + 90 * i, 0, R, 0).rot2(a);
            for (int e : LR) { m.box(cream, e * 2.02 - .05, 17.87, -Z0, e * 2.02 + .05, 17.97, Z0).only(0, 1, 2, 3).rot('z', b, 0, 0, 0); m.box(cream, e * 2.02 - .05, 17.02, -Z0, e * 2.02 + .05, 17.12, Z0).only(0, 1, 2, 3).rot('z', b, 0, 0, 0); } m.box(cream, -.05, 9.2, -.5, .05, 9.3, .5).only(0, 1, 2, 3).rot('z', a, 0, 0, 0); m.box(cream, -.12, R - RING - .16, -Z0, .12, R - RING, Z0).only(0, 1, 2, 3).rot('z', a, 0, 0, 0);
        }
        return m;
    }

    /** 弧段底板：莓粉底，每颗灯泡外一圈奶白灯座。 */
    static final Mat sockets = p -> { double a = Math.atan2(p.Y, p.X), q = a - (Math.floor(a / (Math.PI / 2)) + .5) * Math.PI / 2, r = Math.hypot(p.X, p.Y), t = r * Math.sin(q), x = t - Math.max(-2, Math.min(2, Math.round(t / BULB))) * BULB, d = Math.hypot(x, r * Math.cos(q) - 17.49); int c = berry.at(p); return Mat.mix(Mat.mix(c, Mat.mul(c, .7), Math.clamp((.235 - d) / p.px + .5, 0, 1)), white.at(p), Math.clamp((.2 - d) / p.px + .5, 0, 1)); };
    /** 八角灯泡：中心 (x,y)，自 z0 凸到 z1，半径 r；摆好后整体绕轮心转 deg 度。中间亮白，边上偏暖。 */
    static void bulb(Mesh m, double x, double y, double z0, double z1, double r, double deg) {
        Mat glow = p -> Mat.mix(0xffffffff, 0xffffdf96, Math.min(1, Math.hypot(p.u - p.w / 2, p.v - p.h / 2) / r)); double h = r * Math.tan(Math.PI / 8), e = Math.signum(z1 - z0) * m.scale * .0001; int f = z1 > z0 ? 5 : 4; Object id = new Object();
        for (int i = 0; i < 4; i++) m.box(Mat.raw(0xffffe6ad), x - h, y - r, z0, x + h, y + r, z1 - i * e).only(2, 3, f).face(glow, f).density(48).glow(15).rot('z', 45 * i, x, y, 0).rot2(deg).part = id;
    }

    /** 轮毂：奶白外圈、莓粉盘面，盘上一圈小灯，正中一颗沙金轴帽。 */
    static Mesh hub() {
        Mesh m = new Mesh("wheel_hub", HUB_PART.scale(), 0, 0, 0); m.disc(steel, 'z', 0, 0, 0, .42, 3.5, 0, 16);
        for (int s : LR) {
            m.disc(cream, 'z', 0, 0, s * .56, 2.62, .22, 0, 16); m.disc(rose, 'z', 0, 0, s * .56, 2.18, .27, 0, 16); m.disc(cream, 'z', 0, 0, s * .9, 1.22, .14, 0, 16); m.disc(berry, 'z', 0, 0, s * 1.3, .98, .4, 0, 16); m.disc(cream, 'z', 0, 0, s * 1.75, 1.08, .1, 0, 16); m.disc(gold, 'z', 0, 0, s * 1.95, .72, .16, 0, 16); m.disc(cream, 'z', 0, 0, s * 2.15, .5, .08, 0, 16);
            for (int i = 0; i < 8; i++) { bulb(m, 0, 1.68, s * .8, s * .9, .1, 45 * i); m.box(steel, -.05, 2.32, s * .77, .05, 2.48, s * .8).rot('z', 45 * i, 0, 0, 0); }
        }
        return m;
    }

    /** 轮心圆盘：摩天轮图标外镶一圈莓粉灯带，背面贴着支架顶端，夜里自己亮着。 */
    static Mesh crest() {
        Mesh m = new Mesh("wheel_crest", CREST_PART.scale(), 0, 0, 0); m.lit = 12; double r = 1.5;
        for (int s : LR) {
            double z = s * CREST_Z; m.disc(cream, 'z', 0, 0, z + s * .1, 1.9, .09, 0, 16); m.disc(berry, 'z', 0, 0, z + s * .12, 1.82, .09, 0, 16); m.disc(cream, 'z', 0, 0, z + s * .15, r + .04, .09, 0, 16);
            for (int i = 0; i < 16; i++) bulb(m, 0, 1.69, z + s * .2, z + s * .28, .08, 22.5 * i); m.hoop(white, 0, 0, r * .925, r * 1.04, z + s * .27 - .06, z + s * .27 + .06, 16); m.box(badge, -r, -r, z, r, r, z + s * .255).only(s > 0 ? 5 : 4).density(128 / r).ghost();
        }
        return m;
    }

    // ---------- 座舱 ----------
    /** 舱身：圆筒形，两头收圆，BRIM 为圆边半径。上半截奶白、下半截彩色，交界处一道莓粉腰线，WAIST 为它的下沿，正对窗洞中间。 */
    static final double BRIM = .32, FACE = DEEP - .004, WAIST = .1586;
    static int paint(String color) { return color.equals("cyan") ? CYAN : GOLD; }
    static Mat coat(int c) { Mat a = Mat.flat(c), b = Mat.flat(BERRY); return p -> (p.Y > WAIST + .125 ? white : p.Y > WAIST ? b : a).at(p); }
    /** 模型整体转过 deg 度时，图案仍按摆好以后的位置画。 */
    static Mat turned(Mat a, double deg) { double k = Math.toRadians(deg), cos = Math.cos(k), sin = Math.sin(k); return p -> { double x = p.X, y = p.Y; p.X = x * cos - y * sin; p.Y = x * sin + y * cos; int c = a.at(p); p.X = x; p.Y = y; return c; }; }
    /** 舱身圆筒与两头圆边，四个方向各一格，整体转过 deg 度。十六个方向分在四个模型里，每一格都正对自己的朝向，明暗才匀；侧窗跨三格，两色座舱开关共用。 */
    static Mesh shell(Mesh m, int c, double deg) {
        m.spin = deg; double w = DEEP - BRIM + BRIM * T, h = POD * T, b = POD - .05; Mat coat = turned(coat(c), deg), skin = turned(pane(coat(c), berry, WheelModels::side), deg), edge = turned(face(coat(c)), deg);
        for (int i = 0; i < 4; i++) {
            int d = i < 2 ? 1 : -1; double x = Math.cos(Math.toRadians(deg + 90 * i)), y = Math.sin(Math.toRadians(deg + 90 * i)), e = Math.cos(Math.PI / 8), f = Math.sin(Math.PI / 8); boolean k = Math.abs(x) > .9; (i % 2 == 0 ? m.box(k ? skin : coat, d * b, -h, -w, d * POD, h, w).only(d > 0 ? 1 : 0) : m.box(k ? skin : coat, -h, d * b, -w, h, d * POD, w).only(d > 0 ? 3 : 2)).density(k ? 64 : 16).ghost();
            // 端面的边另贴一窄条，与圆边接成直线，盖住整块端面裁出来的像素台阶
            double r = POD - BRIM * (1 - T), a = d * (r - .045), o = d * r, v = r * T, px = 128; for (int s : LR) (i % 2 == 0 ? m.box(edge, a, -v, s * (DEEP - .02), o, v, s * DEEP) : m.box(edge, -v, a, s * (DEEP - .02), v, o, s * DEEP)).only(s > 0 ? 5 : 4).density(px).ghost();
            for (int s : LR) curve(m, coat, 0, 0, POD, i, BRIM, s * (DEEP - BRIM), s, px, Math.min(1, lit(x * e, y * e, s * f) / lit(x, y, 0)), Math.min(1, lit(x * f, y * f, s * e) / lit(0, 0, s)));
        }
        return m;
    }
    /** 朝向 (x,y,z) 的面应有的亮度。客户端只按最近的轴向打光，圆边的过渡由贴图压暗来补；座舱始终朝北，方向是固定的。 */
    static double lit(double x, double y, double z) { double a = .1617 * x - .5659 * z, b = .8085 * y; return Math.min(1, (Math.max(0, b + a) + Math.max(0, b - a)) * .6 + .4); }
    static final java.util.Map<String, java.util.List<Mesh>> SHELLS = new java.util.HashMap<>();
    /** 离舱中心 z 处，舱身外沿到轴线的距离。 */
    static double hull(double z) { double e = Math.max(Math.abs(z) - DEEP + BRIM, 0), r = POD; for (double a : new double[]{Math.PI / 8, 3 * Math.PI / 8}) r = Math.min(r, POD - BRIM + (BRIM - e * Math.sin(a)) / Math.cos(a)); return r; }
    /** 只画舱壁以内的部分，方角不伸出外壳。 */
    static Mat within(Mat m) { return Mat.clip(m, p -> round(p.X, p.Y) < hull(p.Z) - .004 - p.px * .7); }
    /** 门心圆章的半径。 */
    static final double BADGE = .2;
    /** 前后大窗与两侧窗的窗洞：离轮面最远的两面看 x，侧面看 z。 */
    static double front(Mat.P p) { return gap(p.X, p.Y, 0, .24, 1.02, .70, .34); }
    /** 正面的外皮：大窗，窗下一扇门，门缝与门心各一道线。 */
    static Mat face(Mat coat) { return pane(p -> { double g = Math.abs(gap(p.X, p.Y, 0, -.98, .52, .38, .1)), q = gap(p.X, p.Y, 0, -1.0, .40, .24, .06); return p.Y < -.57 && g < .018 ? Mat.mul(berry.at(p), 1.1) : p.Y < -.60 && q > -.03 && q < 0 ? Mat.mul(coat.at(p), .84) : coat.at(p); }, berry, WheelModels::front); }
    /** 会掀起的大窗与会放下的门各自的范围；窗角由弧边压住，这里裁得略圆一些。 */
    static boolean lid(Mat.P p) { return gap(p.X, p.Y, 0, .24, 1.12, .80, .50) < 0; }
    static boolean door(Mat.P p) { return Math.abs(p.X) < .54 && p.Y > DOOR_Y && p.Y < -.56; }
    static double side(Mat.P p) { return gap(p.Z, p.Y, 0, .24, .34, .70, .16); }
    static double round(double x, double y) { double r = 0; x = Math.abs(x); y = Math.abs(y); for (int i = 0; i < 5; i++) r = Math.max(r, x * Math.cos(i * Math.PI / 8) + y * Math.sin(i * Math.PI / 8)); return r; }

    /** 座舱：前低后高两排，全部朝北（-z）。外壳只画朝外的一面，里面另有一圈细窗框。open 为北面的大窗与门已经打开，两者另成模型。 */
    static Mesh cabin(String color, boolean open) {
        Mesh m = new Mesh("cabin_" + color + (open ? "_open" : ""), 1.3, 0, 0, 0); m.depth = .45; int c = paint(color); Mat coat = coat(c); shell(m, c, 0); m.more.addAll(SHELLS.computeIfAbsent(color, k -> java.util.stream.DoubleStream.of(22.5, 45, 67.5).mapToObj(d -> shell(new Mesh("cabin_" + k + "_" + (int) d, 1.3, 0, 0, 0), c, d)).toList()));
        // 舱壁不画，只替舱内的零件挡光
        for (int i = 0; i < 16; i++) if (i % 8 > 1 && i % 8 < 7) m.box(null, POD - .05, -POD * T, -1, POD, POD * T, 1).rot('z', 22.5 * i, 0, 0, 0);
        for (int s : LR) {
            double r = POD - BRIM * (1 - T), f0 = s * FACE; int f = s > 0 ? 5 : 4; boolean gone = open && s < 0;
            // 正面的大窗，窗下一扇门与踏脚
            m.box(Mat.clip(face(coat), p -> round(p.X, p.Y) < r - p.px * .7 && !(gone && (gap(p.X, p.Y, 0, .24, 1.12, .80, .44) < .02 || door(p)))), -r, -r, s * (DEEP - .02), r, r, f0).only(f).density(64).ghost();
            if (!gone) { m.box(tint, -1.08, -.52, s * (DEEP - .06), 1.08, 1.0, s * (DEEP - .04)).only(f).ghost(); m.box(badge, -BADGE, -1 - BADGE, f0, BADGE, BADGE - 1, s * (FACE + .012)).only(f).density(64 / BADGE).ghost(); m.box(berry, s * .30 - .1, -.83, f0, s * .30 + .1, -.79, s * (FACE + .03)); }
            m.box(cream, -.46, -1.495, s * (DEEP - .02), .46, -1.445, s * (DEEP + .1)); for (int e : LR) m.box(berry, e * .36 - .03, -1.53, s * (DEEP - .02), e * .36 + .03, -1.49, s * (DEEP + .08));
            for (int i = -1; i < 2; i++) { double u = POD - .06, h = u * T; m.box(Mat.clip(tint, p -> side(p) < -.02), u, -h, -.36, u + .01, h, .36).only(1).density(64).rot('z', (s > 0 ? 0 : 180) + 22.5 * i, 0, 0, 0).ghost(); }
            // 里面的窗框：前后各一圈，两侧各两根细肋，都贴着舱壁
            m.lit = Mesh.INSIDE; double q = 1.65, h = q * T; for (int i = 0; i < 16; i++) { double e = i % 2 * .0015; m.box(cream, q - .15, -h, s * 1.1 - .02 + e, q, h, s * 1.1 + .02 - e).only(0, s > 0 ? 4 : 5).rot('z', 22.5 * i, 0, 0, 0); } for (int e : LR) for (int i = -1; i < 2; i++) { double u = POD - .12, d = i * i * .0015; m.box(cream, u, -u * T, e * .42 - .025 + d, u + .05, u * T, e * .42 + .025 - d).only(0, 4, 5).rot('z', (s > 0 ? 0 : 180) + 22.5 * i, 0, 0, 0); } m.lit = 0;
        }
        // 舱内：地板、木护壁、顶棚与顶灯
        m.lit = Mesh.INSIDE; double in = POD - .1; for (int i = 9; i < 16; i++) { double h = in * T; m.box(Mat.clip(i > 9 && i < 15 ? teak : cream, p -> p.Y < -.74), in, -h, -1.16, in + .02, h, 1.16).only(0).rot('z', 22.5 * i, 0, 0, 0).ghost(); } for (int i = 2; i < 7; i++) { double h = in * T, e = i % 2 * .0015; m.box(bead, in, -h, e - 1.16, in + .02, h, 1.16 - e).only(0).density(32).rot('z', 22.5 * i, 0, 0, 0); } for (int s : LR) m.box(within(cream), s * 1.46, -.76, -1.18, s * 1.53, -.71, 1.18).only(s > 0 ? 0 : 1, 2, 3).density(64).ghost();
        m.box(within(deck), -.82, -1.58, -1.18, .82, CABIN_FLOOR, 1.18).only(3).ghost(); for (int s : LR) for (int e : LR) {
            double x = open && s < 0 ? .545 : 0; m.box(within(teak), e * x, -1.53, s * 1.165 - .008, e * 1.38, -.78, s * 1.165 + .008).only(s > 0 ? 4 : 5).density(32).ghost(); m.box(within(cream), e * x, -.78, s * 1.18 - .05, e * 1.42, -.73, s * 1.18 + .05).only(2, 3, s > 0 ? 4 : 5, e > 0 ? 0 : 1).density(64).ghost(); if (x == 0) continue;
            // 门洞的两侧与门槛，窗洞的一圈边
            m.lit = 0; m.box(cream, e * .54, DOOR_Y, .004 - FACE, e * .58, -.735, -1.13).only(e > 0 ? 0 : 1, 3, 5); if (e > 0) m.box(cream, -.58, -1.52, .004 - FACE, .58, DOOR_Y, -1.17).only(3, 5);
            double u = 1.12, r = .44, h = r * T, v = -.012 - FACE; m.box(coat, e * u, r - .56 - h, v, e * (u + .04), LID_Y - r + h, v + .08).only(e > 0 ? 0 : 1, 4, 5); if (e > 0) m.box(coat, r - u - h, LID_Y, v, u - r + h, LID_Y + .04, v + .08).only(2, 4, 5); m.box(coat, e * .54, -.6, v, e * (u - r + h), -.56, v + .08).only(3, 4, 5, e > 0 ? 0 : 1);
            for (int k : LR) m.bend(coat, e * (u - r), k > 0 ? LID_Y - r : r - .56, r + .04, e > 0 ? k > 0 ? 0 : 3 : k > 0 ? 1 : 2, .04, v, v + .08, q -> q.only(0, 4, 5)); m.lit = Mesh.INSIDE;
            // 门窗开着时看得见的前壁内面
            if (e > 0) m.box(within(Mat.clip(white, p -> p.Y > -.75 && !door(p) && gap(p.X, p.Y, 0, .24, 1.12, .80, .44) > .02)), -POD, -.8, v + .05, POD, POD, v + .075).only(5).density(64).ghost();
        } m.disc(cream, 'y', 0, 1.58, .2, .25, .04, 0, 16); m.disc(lamp, 'y', 0, 1.51, .2, .17, .05, 15, 16);
        // 前排
        double a = -.42; m.box(within(cream), -.96, -1.52, a - .16, .96, -1.27, a + .2).only(0, 1, 4, 5).density(32); m.box(within(berry), -.98, -1.52, a - .18, .98, -1.46, a + .22).only(0, 1, 3, 4, 5).density(32); m.box(berry, -1.0, -1.28, a - .21, 1.0, -1.245, a + .23); for (int i = 0; i < 3; i++) { double q = a - .22 + i * .16; m.box(teak, -1.02, -1.25, q, 1.02, -1.2, q + .14); } for (int i = 0; i < 2; i++) { double y = -1.08 + i * .16; m.box(teak, -1.04, y, a + .25, 1.04, y + .14, a + .295); } for (int s : LR) for (double x : new double[]{.42, .98}) m.box(berry, s * x - .025, -1.24, a + .29, s * x + .025, -.78, a + .325);
        // 后排的台阶与长凳
        double b = .74; m.box(teak, -1.3, -1.0, .02, 1.3, -.94, .56).only(0, 1, 3, 4); m.box(within(cream), -1.26, -1.52, .05, 1.26, -1.0, .1).only(4).density(32); m.box(yellow, -1.3, -.97, .004, 1.3, -.936, .05).only(3, 4); m.box(cream, -1.3, -.94, b - .18, 1.3, -.47, b - .14).only(4); m.box(berry, -1.34, -.48, b - .21, 1.34, -.445, 1.1); for (int i = 0; i < 3; i++) { double q = b - .22 + i * .16; m.box(teak, -1.06, -.45, q, 1.06, -.4, q + .14); } for (int i = 0; i < 2; i++) { double y = -.26 + i * .16; m.box(teak, -1.06, y, b + .25, 1.06, y + .14, b + .295); } for (int s : LR) for (double x : new double[]{.42, .98}) m.box(berry, s * x - .025, -.44, b + .29, s * x + .025, .04, b + .325);
        return m;
    }
    /** 会掀起的大窗，原点在上沿的铰链处。 */
    static Mesh lid(String color) {
        Mesh m = new Mesh("cabin_lid_" + color, 1.3, 0, LID_Y, -DEEP); double x = 1.12, y0 = -.56, r = .44, z = -FACE, b = z + .05, h = r * T; Mat coat = coat(paint(color));
        m.box(Mat.clip(face(coat), WheelModels::lid), -x, y0, z, x, LID_Y, b).only(4).density(128).ghost(); m.box(Mat.clip(pane(cream, berry, WheelModels::front), WheelModels::lid), -x, y0, z, x, LID_Y, b).only(5).density(128).glow(Mesh.INSIDE).ghost(); m.box(Mat.clip(tint, p -> gap(p.X, p.Y, 0, .24, 1.12, .80, .50) < -.03), -x, y0, z + .02, x, LID_Y, z + .03).only(4, 5).ghost();
        for (int s : LR) { m.box(cream, s * (x - .05), y0 + r - h, z, s * x, LID_Y - r + h, b).only(s > 0 ? 1 : 0); m.box(cream, -x + r - h, s > 0 ? LID_Y - .05 : y0, z, x - r + h, s > 0 ? LID_Y : y0 + .05, b).only(s > 0 ? 3 : 2); for (int k : LR) m.bend(cream, s * (x - r), k > 0 ? LID_Y - r : y0 + r, r, s > 0 ? k > 0 ? 0 : 3 : k > 0 ? 1 : 2, .05, z - .004, b + .004, q -> q.face(coat, 4).only(1, 4, 5)); }
        return m;
    }
    /** 会放下的门，里面是走道，原点在下沿的铰链处。 */
    static Mesh door(String color) {
        Mesh m = new Mesh("cabin_door_" + color, 1, 0, DOOR_Y, -DEEP); double z = -FACE; m.box(face(coat(paint(color))), -.54, DOOR_Y, z, .54, -.56, z + .045).density(64).face(p -> p.Y > -.62 ? yellow.at(p) : Math.abs(p.X) > .49 ? white.at(p) : ramp.at(p), 5).face(cream, 0, 1, 2, 3); m.box(berry, -.40, -.83, z - .03, -.20, -.79, z); m.box(badge, -BADGE, -1 - BADGE, z - .012, BADGE, BADGE - 1, z).only(4).density(64 / BADGE).ghost(); return m;
    }
    /** 门板背面的走道，木纹横着走。 */
    static final Mat ramp = Mat.wood(0xc08d55, .16, 0);
}
