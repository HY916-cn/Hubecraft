package lobby;

import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import static lobby.Ink.*;

/**
 * 图标库：每个去处一枚小画，同画在 100×100 的网格上，中心为原点，主体不出半径 45 的圆。
 * 统一画法：平涂色块，左上受光、右侧一档暗面；线条不细于 1.6；远景（海面、山影、云）铺满圆章内侧，只用底色的深浅，主体用象牙白与两种点缀色。
 */
final class Icon {
    final Ink k; final AffineTransform t; final Color f, b, a, c, dk, lt; final boolean scene; boolean bare;
    Icon(Ink k, Theme q, double x, double y, double d, boolean scene) { this.k = k; t = new AffineTransform(d / 100, 0, 0, d / 100, x, y); f = q.ink(); b = q.base(); a = q.a(); c = q.c(); dk = q.tone()[0]; lt = q.tone()[3]; this.scene = scene; }
    /** 以 (x,y) 为中心、网格边长缩放为 d 画出图标；scene 为真时连远景一起画，远景铺满半径 54 的圆。 */
    static void draw(Ink k, Theme q, double x, double y, double d, boolean scene) { new Icon(k, q, x, y, d, scene).paint(q.icon()); }

    /** 只取主体，不带浪线与星月，放进已有天空和海面的画里。 */
    static void body(Ink k, Theme q, double x, double y, double d) { Icon i = new Icon(k, q, x, y, d, false); i.bare = true; i.paint(q.icon()); }

    // ---------- 画笔 ----------
    void s(Color q, Shape s) { k.fill(t.createTransformedShape(s), q); }
    void l(Color q, double w, Shape s) { k.fill(t.createTransformedShape(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(s)), q); }
    void o(Color q, double x, double y, double r) { s(q, disc(x, y, r)); }
    void ov(Color q, double x, double y, double rx, double ry) { s(q, oval(x, y, rx, ry)); }
    static Shape oval(double x, double y, double rx, double ry) { return new Ellipse2D.Double(x - rx, y - ry, 2 * rx, 2 * ry); }
    static Shape box(double x0, double y0, double x1, double y1) { return new Rectangle2D.Double(x0, y0, x1 - x0, y1 - y0); }
    void r(Color q, double x0, double y0, double x1, double y1, double n) { s(q, rr(x0, y0, x1, y1, n)); }
    void p(Color q, double... v) { s(q, poly(v)); }
    void n(Color q, double w, double... v) { Path2D o = new Path2D.Double(); for (int i = 0; i < v.length; i += 2) if (i == 0) o.moveTo(v[0], v[1]); else o.lineTo(v[i], v[i + 1]); l(q, w, o); }
    /** 路径：M L Q C S Z，绝对坐标；S 之后的各点以光滑曲线依次穿过。 */
    static Path2D path(String d) {
        Path2D o = new Path2D.Double(); String[] v = d.replaceAll("([MLQCSZ])", " $1 ").strip().split("[\\s,]+"); double[] q = new double[6]; for (int i = 0; i < v.length; ) {
            char m = v[i++].charAt(0); if (m == 'Z') { o.closePath(); continue; }
            if (m == 'S') { List<double[]> e = new ArrayList<>(); Point2D z = o.getCurrentPoint(); e.add(new double[]{z.getX(), z.getY()}); while (i < v.length && !Character.isLetter(v[i].charAt(0))) e.add(new double[]{Double.parseDouble(v[i++]), Double.parseDouble(v[i++])}); int n = e.size(); for (int j = 0; j < n - 1; j++) { double[] w = e.get(Math.max(0, j - 1)), x = e.get(j), y = e.get(j + 1), u = e.get(Math.min(n - 1, j + 2)); o.curveTo(x[0] + (y[0] - w[0]) / 6, x[1] + (y[1] - w[1]) / 6, y[0] - (u[0] - x[0]) / 6, y[1] - (u[1] - x[1]) / 6, y[0], y[1]); } continue; }
            int n = m == 'M' || m == 'L' ? 2 : m == 'Q' ? 4 : 6; do { for (int j = 0; j < n; j++) q[j] = Double.parseDouble(v[i++]); switch (m) { case 'M' -> o.moveTo(q[0], q[1]); case 'L' -> o.lineTo(q[0], q[1]); case 'Q' -> o.quadTo(q[0], q[1], q[2], q[3]); default -> o.curveTo(q[0], q[1], q[2], q[3], q[4], q[5]); } if (m == 'M') m = 'L'; } while (i < v.length && !Character.isLetter(v[i].charAt(0))); } return o;
    }
    void d(Color q, String v) { s(q, path(v)); }
    void e(Color q, double w, String v) { l(q, w, path(v)); }
    static Shape turn(Shape s, double deg, double x, double y) { return AffineTransform.getRotateInstance(Math.toRadians(deg), x, y).createTransformedShape(s); }
    static Shape mirror(Shape s) { return AffineTransform.getScaleInstance(-1, 1).createTransformedShape(s); }
    static Shape scale(Shape s, double x, double y) { return AffineTransform.getScaleInstance(x, y).createTransformedShape(s); }
    /** 只写右半边、沿中轴闭合的路径，补成左右对称的整形。 */
    static Area sym(String half) { Shape h = path(half); return join(h, mirror(h)); }
    /** 图形在 x 右侧的部分，用于暗面。 */
    static Area right(Shape s, double x) { return meet(s, box(x, -80, 90, 80)); }
    static Shape star(double x, double y, double r, double q, int n) { double[] v = new double[4 * n]; for (int i = 0; i < 2 * n; i++) { double u = Math.PI * i / n - Math.PI / 2, m = i % 2 == 0 ? r : r * q; v[2 * i] = x + Math.cos(u) * m; v[2 * i + 1] = y + Math.sin(u) * m; } return poly(v); }
    void st(Color q, double x, double y, double r) { s(q, grow(star(x, y, r * .86, .5, 5), r * .1)); }
    /** 粗细渐变的肢节：依次给出 x、y、半径。 */
    static Area limb(double... v) {
        Area o = new Area(); for (int i = 0; i + 5 < v.length; i += 3) { double x0 = v[i], y0 = v[i + 1], r0 = v[i + 2], x1 = v[i + 3], y1 = v[i + 4], r1 = v[i + 5], m = Math.hypot(x1 - x0, y1 - y0); o.add(new Area(disc(x0, y0, r0))); o.add(new Area(disc(x1, y1, r1))); if (m <= Math.abs(r0 - r1) + 1e-6) continue; double u = Math.atan2(y1 - y0, x1 - x0), w = Math.acos((r0 - r1) / m); o.add(new Area(poly(x0 + r0 * Math.cos(u + w), y0 + r0 * Math.sin(u + w), x1 + r1 * Math.cos(u + w), y1 + r1 * Math.sin(u + w), x1 + r1 * Math.cos(u - w), y1 + r1 * Math.sin(u - w), x0 + r0 * Math.cos(u - w), y0 + r0 * Math.sin(u - w)))); } return o;
    }
    /** 光滑曲线上的渐变笔触：依次给出 x、y、半径。 */
    static Area brush(double... v) {
        int n = v.length / 3, m = 8; double[] o = new double[((n - 1) * m + 1) * 3]; for (int j = 0, z = 0; j < n - 1; j++) for (int i = 0; i < m + (j == n - 2 ? 1 : 0); i++, z += 3) { double u = (double) i / m; for (int h = 0; h < 3; h++) { double p0 = v[Math.max(0, j - 1) * 3 + h], p1 = v[j * 3 + h], p2 = v[(j + 1) * 3 + h], p3 = v[Math.min(n - 1, j + 2) * 3 + h]; o[z + h] = h == 2 ? p1 + (p2 - p1) * u : .5 * (2 * p1 + (p2 - p0) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (3 * p1 - p0 - 3 * p2 + p3) * u * u * u); } } return limb(o);
    }

    // ---------- 远景 ----------
    static final Shape FIELD = disc(0, 0, 54.4);
    void in(Color q, Shape s) { if (scene) s(q, meet(s, FIELD)); }
    static double swell(double x, double y, double h, double n, double at) { return y + h * Math.sin(2 * Math.PI * (x / n + at)); }
    static Path2D swellLine(double x0, double x1, double y, double h, double n, double at) { Path2D o = new Path2D.Double(); for (double x = x0; x <= x1 + .01; x += 1) if (x == x0) o.moveTo(x, swell(x, y, h, n, at)); else o.lineTo(x, swell(x, y, h, n, at)); return o; }
    /** 海面：y 以下整片，上沿为波浪。 */
    void sea(Color q, double y, double h, double n, double at) { Path2D o = swellLine(-58, 58, y, h, n, at); o.lineTo(58, 60); o.lineTo(-58, 60); o.closePath(); in(q, o); }
    /** 一道浪线。 */
    void crest(Color q, double w, double x0, double x1, double y, double h, double n, double at) { if (!bare) l(q, w, swellLine(x0, x1, y, h, n, at)); }
    void cloud(Color q, double x, double y, double m) { in(q, new AffineTransform(m, 0, 0, m, x, y).createTransformedShape(join(disc(-9, 0, 6), disc(0, -4, 8), disc(9, 0, 6), rr(-15, 0, 15, 6, 3)))); }
    void flake(Color q, double x, double y, double r, double w) { for (int i = 0; i < 6; i++) { Shape m = path("M 0 0 L 0 " + -r + " M " + -r * .3 + " " + -r * .86 + " L 0 " + -r * .56 + " L " + r * .3 + " " + -r * .86); l(q, w, AffineTransform.getTranslateInstance(x, y).createTransformedShape(turn(m, 60 * i, 0, 0))); } }
    /** 云杉：四层下垂的枝，底边中点 (x,y)，高 h。 */
    static Area fir(double x, double y, double h) { Area o = new Area(); for (int i = 0; i < 4; i++) { double w = 13 + 5.4 * i, u = -100 + 19 * i, v = -66 + 19 * i; o.add(sym(String.format(Locale.ROOT, "M 0 %1$.1f C 3 %2$.1f %3$.1f %4$.1f %5$.1f %6$.1f Q %7$.1f %8$.1f 0 %9$.1f Z", u, u + 16, w * .55, v - 9, w, v, w * .5, v + 3.5, v + 1))); } return new Area(new AffineTransform(h / 100, 0, 0, h / 100, x, y).createTransformedShape(o)); }
    /** 棕榈叶：自 (x,y) 伸向 (ex,ey)，向上拱起 h，叶宽 w。 */
    static Area frond(double x, double y, double ex, double ey, double h, double w) { double mx = (x + ex) / 2, my = (y + ey) / 2 - h; return new Area(path(String.format(Locale.ROOT, "M %.2f %.2f Q %.2f %.2f %.2f %.2f Q %.2f %.2f %.2f %.2f Z", x, y, mx - (ex > x ? -1 : 1) * w * .1, my - w * .55, ex, ey, mx + (ex > x ? -1 : 1) * w * .2, my + w * .75, x, y))); }
    /** 棕榈大叶：自 (x,y) 拱起 h 后垂向叶尖 (ex,ey)，下沿有裂口。 */
    static Area palm(double x, double y, double ex, double ey, double h) {
        double dx = ex - x, dy = ey - y, q = Math.hypot(dx, dy); double[][] u = {{x, y}, {x + dx * .22, y + dy * .22 - h * 1.15}, {x + dx * .78, y + dy * .55 - h * 1.05}, {ex, ey}}, v = {{x, y}, {x + dx * .30, y + dy * .28 - h * .30}, {x + dx * .70, y + dy * .72 - h * .10}, {ex, ey}}; Path2D o = new Path2D.Double(); o.moveTo(x, y); o.curveTo(u[1][0], u[1][1], u[2][0], u[2][1], ex, ey); o.curveTo(v[2][0], v[2][1] + q * .02, v[1][0], v[1][1] + q * .06, x, y); o.closePath(); Area a = new Area(o); if (q < 12) return a;
        for (int i = 0; i < 4; i++) { double t = .34 + .15 * i, w = 1 - t; double[] c = new double[2], g = new double[2]; for (int j = 0; j < 2; j++) { c[j] = w * w * w * v[0][j] + 3 * w * w * t * v[1][j] + 3 * w * t * t * v[2][j] + t * t * t * v[3][j]; double t2 = t - .05, w2 = 1 - t2; g[j] = w2 * w2 * w2 * u[0][j] + 3 * w2 * w2 * t2 * u[1][j] + 3 * w2 * t2 * t2 * u[2][j] + t2 * t2 * t2 * u[3][j]; } c[1] += q * .05; double mx = c[0] + (g[0] - c[0]) * .62, my = c[1] + (g[1] - c[1]) * .62, nx = dx / q * q * .035, ny = dy / q * q * .035; a.subtract(new Area(poly(c[0] - nx, c[1] - ny + 1, mx, my, c[0] + nx, c[1] + ny + 1))); } return a;
    }
    /** 小屋：左右边、地面、檐口、屋脊高，墙与屋顶两色；右侧墙面与屋顶各有暗面。 */
    void house(double x0, double x1, double y, double eave, double ridge, Color wall, Color shade, Color roof, Color dim) { double m = (x0 + x1) / 2, w = x1 - x0; p(wall, x0, y, x0, eave, m, ridge + 3, x1, eave, x1, y); p(shade, x1 - w * .24, y, x1 - w * .24, eave - 4, x1, eave, x1, y); p(roof, x0 - 2.6, eave + 1.6, m, ridge, m, ridge + 6, x0 + 1, eave + 4.4); p(dim, x1 + 2.6, eave + 1.6, m, ridge, m, ridge + 6, x1 - 1, eave + 4.4); }
    static String fmt(String s, Object... v) { return String.format(Locale.ROOT, s, v); }

    void paint(String name) {
        switch (name) {
            // ---- 交通 ----
            case "列车" -> {
                sea(map(25, 1), 33, 2.2, 24, 0); crest(f, 2.6, -40, 40, 34, 2.2, 24, 0); crest(map(17, 3), 2.2, -29, 29, 42, 1.8, 20, .3);
                d(f, "M -19 -41 Q 0 -46 19 -41 Q 25 -39 27 -32.5 L -27 -32.5 Q -25 -39 -19 -41 Z"); d(PEARL, "M 8 -44 Q 14 -43 19 -41 Q 25 -39 27 -32.5 L 15 -32.5 Z");
                Area m = sym("M 0 -30 L 25 -30 L 29.5 3 C 30.5 17 25 27 13 28.5 L 0 28.5 Z"); s(f, m); s(PEARL, right(m, 21)); s(b, meet(m, box(-40, 1.4, 40, 6.6))); s(BRASS, meet(m, box(-40, -2.4, 40, -.4))); s(BRASS, meet(m, box(-40, 8.4, 40, 10.4)));
                Shape w = soft(path("M -20.4 -25 L -1.8 -25 L -1.8 -6 L -23 -6 Z"), 2.2); for (Shape q : new Shape[]{w, mirror(w)}) { s(b, q); s(map(17, 2), meet(q, poly(-19, -26, -12, -26, -19, -5, -26, -5))); s(map(17, 2), meet(q, poly(8, -26, 15, -26, 8, -5, 1, -5))); }
                o(BRASS, 0, 17.4, 7.2); o(SAND, 0, 17.4, 5); o(f, -1.4, 16, 1.7); o(c, -17.5, 17.4, 3.6); o(c, 17.5, 17.4, 3.6); r(BRASS, -17, 27, 17, 31, 2);
            }
            case "热气球" -> {
                cloud(lt, -36, 20, .9); cloud(lt, 37, -18, .8); cloud(lt, 34, 30, .6); Area m = sym("M 0 -45 C 25 -45 37 -28 34 -10 C 31 6 15 15 10 25 L 0 25 Z"); Color[] q = {f, a, f}; double[] w = {1, .66, .24}; for (int i = 0; i < 3; i++) { Shape u = scale(m, w[i], 1); s(q[i], u); s(i == 1 ? map(56, 0) : PEARL, meet(right(u, 0), cut(m, scale(m, .5, 1), box(-90, -90, 0, 90)))); }
                d(a, "M -9.5 -42.8 Q 0 -47.6 9.5 -42.8 Q 0 -39.6 -9.5 -42.8 Z"); r(SAND, -11, 22.6, 11, 26.4, 1.8); for (int i = -1; i <= 1; i++) n(f, 1.7, 8 * i, 26, 6.4 * i, 34); r(c, -8.4, 34, 8.4, 45, 3); n(map(26, 2), 1.4, -6, 39.6, 6, 39.6); r(f, -9.8, 32.6, 9.8, 36, 1.7);
            }
            case "摩天轮" -> {
                in(map(20, 2), disc(0, -6, 44)); n(f, 4.8, 0, -6, -19, 40); n(PEARL, 4.8, 0, -6, 19, 40); n(f, 4.8, 0, -6, 17, 34); Shape foot = rr(-32, 38.4, 32, 43.8, 2.7); s(f, foot); s(PEARL, right(foot, 10));
                for (int i = 0; i < 8; i++) { double u = Math.PI * (i + .5) / 4; n(f, 1.8, 0, -6, Math.cos(u) * 31, -6 + Math.sin(u) * 31); } l(f, 3, disc(0, -6, 31)); l(f, 1.8, disc(0, -6, 20));
                for (int i = 0; i < 8; i++) { double u = Math.PI * (i + .5) / 4; AffineTransform q = AffineTransform.getTranslateInstance(Math.cos(u) * 31, -4 + Math.sin(u) * 31); Shape top = q.createTransformedShape(path("M -7.4 -1 Q -5 -7.4 0 -7.4 Q 5 -7.4 7.4 -1 Z")), body = q.createTransformedShape(path("M -6.2 1 L 6.2 1 L 6.2 3 Q 5 8 0 8 Q -5 8 -6.2 3 Z")); s(map(20, 0), grow(join(top, body, q.createTransformedShape(box(-5, -2, 5, 2))), 1.5)); s(f, top); s(f, q.createTransformedShape(box(-5, -2, -3.4, 2))); s(f, q.createTransformedShape(box(3.4, -2, 5, 2))); s(i % 2 == 0 ? a : c, body); }
                o(f, 0, -6, 7.4); o(a, 0, -6, 4);
            }
            // ---- 街区 ----
            case "主楼" -> {
                Color roof = map(56, 3), dim = map(56, 2); in(dk, path("M -60 35 Q 0 31 60 35 L 60 60 L -60 60 Z"));
                for (int q = -1; q <= 1; q += 2) { r(q < 0 ? f : PEARL, q < 0 ? -31 : 11, 7, q < 0 ? -11 : 31, 34, 0); p(q < 0 ? roof : dim, 11 * q, 8, 31 * q, 8, 28 * q, -2, 11 * q, -2); for (int i = 0; i < 3; i++) { double x = q * (16.2 + 5 * i); d(b, fmt("M %1$.1f 27 L %1$.1f 16 Q %2$.1f 12 %3$.1f 16 L %3$.1f 27 Z", x - 1.7, x, x + 1.7)); }
                    r(q < 0 ? f : PEARL, q < 0 ? -39 : 29.6, -2, q < 0 ? -29.6 : 39, 34, 0); d(q < 0 ? roof : dim, fmt("M %.1f -1.4 Q %.1f -9 %.1f -19 Q %.1f -9 %.1f -1.4 Z", 34.3 * q - 6.8, 34.3 * q - 4.6, 34.3 * q, 34.3 * q + 4.6, 34.3 * q + 6.8)); o(SAND, 34.3 * q, -20, 1.9); r(b, 34.3 * q - 1.8, 6, 34.3 * q + 1.8, 13, 1.7); }
                r(f, -13, -14, 13, 34, 0); r(PEARL, 7.6, -14, 13, 34, 0); Area z = sym("M 0 -36 C 10 -35 14.6 -27 14.6 -16 L 0 -16 Z"); s(roof, z); s(dim, right(z, 4)); r(f, -16, -17.4, 16, -13, 1); r(f, -2.8, -41, 2.8, -34.6, 0); o(SAND, 0, -43, 3);
                o(SAND, 0, -2.4, 8); o(f, 0, -2.4, 6); n(dk, 1.7, 0, -6.4, 0, -2.4, 3, -.8); d(b, "M -6 34 L -6 20 Q 0 11.6 6 20 L 6 34 Z"); r(f, -41, 33, 41, 37.4, 1.4);
            }
            case "集市小镇" -> {
                in(dk, box(-29, -14, 29, 16)); if (!scene) r(dk, -29, -14, 29, 16, 0); r(f, -32, -14, -28, 40, 0); r(PEARL, 28, -14, 32, 40, 0);
                Color[] q = {ORANGE, map(1, 3), map(52, 3)}; for (int i = 0; i < 3; i++) { double x = -18.6 + 18.6 * i; o(q[i], x - 5, 9.6, 5.4); o(q[i], x + 5, 9.6, 5.4); o(q[i], x, 1.4, 5.4); o(f, x - 1.6, -.4, 1.5); } r(f, -37, 14, 37, 19.4, 1.6); r(a, -32, 19.4, 32, 41, 0); r(map(2, 2), 14, 19.4, 32, 41, 0); for (int i = 0; i < 4; i++) r(map(40, 3), -28 + 15 * i, 24, -17 + 15 * i, 36, 1.2);
                Color[] m = {f, map(56, 2)}; for (int i = 0; i < 6; i++) { double x0 = -28 + i * 56 / 6.0, x1 = x0 + 56 / 6.0, u0 = -39 + 13 * i, u1 = u0 + 13; p(m[i % 2], x0, -36, x1, -36, u1, -13, u0, -13); s(m[i % 2], new Arc2D.Double(u0, -19.5, 13, 13, 180, 180, Arc2D.PIE)); } r(f, -30, -40, 30, -35, 1.8);
            }
            case "港湾" -> {
                sea(dk, 30, 2.4, 26, 0); l(f, 4.8, disc(0, -35, 6.6)); s(f, limb(-17, -18, 4, -16, -18, 2.7, 16, -18, 2.7, 17, -18, 4)); s(f, limb(0, -27, 3.6, 0, 33, 4.8)); s(f, brush(-31, 6, 2.6, -26, 23, 3.8, -13, 33, 4.8, 0, 36, 5.4, 13, 33, 4.8, 26, 23, 3.8, 31, 6, 2.6)); p(f, -7, 37, 7, 37, 0, 45);
                Shape w = path("M 32 -11 Q 38 1 44 12 Q 36 10 31 12 Q 25 14 18 13 Q 28 3 32 -11 Z"); s(f, w); s(f, mirror(w)); Shape rope = path("M 7 -36 C 28 -38 32 -18 12 -8 C -8 1 -24 7 -14 17 C -8 23 6 22 14 17"); l(b, 7.4, rope); l(a, 4, rope); s(f, meet(limb(0, -27, 3.6, 0, 33, 4.8), box(-6, 13, 6, 26))); for (double[] q : new double[][]{{19, -34}, {25, -24}, {18, -11}, {4, -4}, {-10, 3}, {-17, 10}}) n(map(40, 3), 1.5, q[0] - 1.4, q[1] - 1.8, q[0] + 1.4, q[1] + 1.8);
            }
            case "沙滩" -> {
                in(map(31, 3), box(-60, -60, 60, 10)); crest(IVORY, 2.4, -46, -8, -12, 1.6, 15, 0); crest(IVORY, 2.4, 14, 50, -2, 1.6, 15, .5); in(b, path("M -60 12 Q -20 -4 12 6 Q 40 14 60 4 L 60 60 L -60 60 Z")); in(lt, path("M -60 19 Q -20 3 12 13 Q 40 21 60 11 L 60 60 L -60 60 Z")); ov(map(2, 1), 16, 37, 25, 4.6);
                double g = 17, gx = 4, gy = 38; l(NAVY, 3.4, turn(path("M 4 -34 L 4 38"), g, gx, gy)); double[] z = {-1, -.809, -.309, .309, .809, 1}; Color[] q = {RED, IVORY, RED, IVORY, RED}; Shape dome = path("M -36 0 C -36 -25 -20 -37 0 -37 C 20 -37 36 -25 36 0 Z");
                for (int i = 0; i < 5; i++) { double u = 36 * z[i], v = 36 * z[i + 1]; Area m = i < 2 ? cut(scale(dome, -z[i], 1), scale(dome, Math.max(.001, -z[i + 1]), 1), box(0, -60, 60, 60)) : i > 2 ? cut(scale(dome, z[i + 1], 1), scale(dome, z[i], 1), box(-60, -60, 0, 60)) : new Area(scale(dome, .309, 1)); m.subtract(new Area(path(fmt("M %1$.1f 1 L %1$.1f 0 Q %2$.1f -5 %3$.1f 0 L %3$.1f 1 Z", u, (u + v) / 2, v)))); s(q[i], turn(AffineTransform.getTranslateInstance(4, 0).createTransformedShape(m), g, gx, gy)); }
                s(IVORY, turn(disc(4, -38, 2.8), g, gx, gy)); double x = -25, y = 27; o(IVORY, x, y, 9.4); for (int i = 0; i < 3; i++) s(new Color[]{RED, COBALT, map(30, 3)}[i], new Arc2D.Double(x - 9.4, y - 9.4, 18.8, 18.8, 30 + 120 * i, 60, Arc2D.PIE)); o(IVORY, x, y, 2.4);
            }
            case "森林" -> {
                in(lt, path("M -60 22 S -34 10 -8 18 20 12 60 24 L 60 60 L -60 60 Z")); Color g = map(1, 1), h = map(27, 3); r(BARK, -31, 28, -27, 38, 0); s(h, fir(-27, 34, 56)); s(g, right(fir(-27, 34, 56), -27)); r(BARK, 26, 28, 30, 39, 0); s(h, fir(28, 35, 50)); s(g, right(fir(28, 35, 50), 28)); s(b, grow(fir(0, 37, 84), 2)); r(BARK, -3.2, 28, 3.2, 44, 0); s(f, fir(0, 37, 84)); s(PEARL, right(fir(0, 37, 84), 0));
            }
            case "山坡街" -> {
                in(map(27, 2), path("M -60 34 S -30 24 0 28 30 22 60 32 L 60 60 L -60 60 Z")); Color dim = map(15, 1);
                house(-12, 13, 24, -16, -37, SAND, map(2, 2), ORANGE, dim); r(dk, -6.6, -13, -1.6, -5, 2.5); r(dk, 3, -13, 8, -5, 2.5); r(map(56, 2), -6.6, 1, -1.6, 9, .8); r(map(56, 2), 3, 1, 8, 9, .8);
                house(-40, -14, 32, 1, -17, f, PEARL, map(56, 2), map(56, 1)); r(dk, -34.6, 4, -29.6, 12, 2.5); r(dk, -25, 4, -20, 12, 2.5); d(ORANGE, "M -31.4 32 L -31.4 22 Q -28 17.6 -24.6 22 L -24.6 32 Z");
                house(15, 40, 32, -4, -22, map(60, 3), map(60, 2), ORANGE, dim); r(f, 20, 0, 25.2, 8, .8); r(f, 29.6, 0, 34.8, 8, .8); d(dk, "M 24.4 32 L 24.4 20 Q 27.7 15.6 31 20 L 31 32 Z");
                for (int i = 0; i < 5; i++) { double y = 42 - 5 * i, w = 15 - 1.8 * i; r(i % 2 == 0 ? f : PEARL, -w, y - 5, w, y, 0); }
            }
            case "节庆草坪" -> {
                in(map(27, 3), path("M -60 44 Q 0 32 60 44 L 60 60 L -60 60 Z")); for (int i = 0; i < 12; i++) { double u = Math.PI * i / 6, x = Math.cos(u), y = Math.sin(u); boolean g = i % 2 == 0; s(g ? a : c, limb(x * 8, -15 + y * 8, .7, x * (g ? 25 : 18), -15 + y * (g ? 25 : 18), g ? 2.3 : 1.9)); if (!g) o(f, x * 25, -15 + y * 25, 1.8); } o(f, 0, -15, 3.6);
                for (double[] q : new double[][]{{-35, -22}, {35, -24}}) for (int i = 0; i < 8; i++) { double u = Math.PI * i / 4, x = Math.cos(u), y = Math.sin(u); s(lt, limb(q[0] + x * 3.4, q[1] + y * 3.4, .6, q[0] + x * 8.4, q[1] + y * 8.4, 1.5)); }
                Color[] q = {map(56, 3), f, RED, a, RED, f, map(56, 3)}; for (int i = 0; i < 7; i++) { double x = -39 + 13 * i, y = 24 - x * x * .0072, g = -x * .0144; p(q[i], x - 5.6, y - 5.6 * g, x + 5.6, y + 5.6 * g, x + 1.5 * -g, y + 15); } Path2D m = new Path2D.Double(); for (double x = -47; x <= 47; x++) if (x == -47) m.moveTo(x, 24 - x * x * .0072); else m.lineTo(x, 24 - x * x * .0072); l(f, 2.4, m);
            }
            // ---- 景点与玩法 ----
            case "灯塔" -> {
                in(map(60, 3), poly(0, -28, -64, -50, -64, -6)); in(map(60, 3), poly(0, -28, 64, -50, 64, -6)); in(SAND, poly(0, -28, -64, -38, -64, -18)); in(SAND, poly(0, -28, 64, -38, 64, -18)); sea(NAVY, 33, 2.2, 24, 0); d(BARK, "M -27 40 S -20 31 -9 28 9 28 20 31 27 40 Z");
                Shape m = poly(-12.4, 32, -7.6, -17, 7.6, -17, 12.4, 32); s(f, m); for (int i = 0; i < 2; i++) s(b, meet(m, box(-20, -7 + 20 * i, 20, 3.6 + 20 * i))); s(PEARL, meet(right(m, 4), join(box(-20, -17, 20, -7), box(-20, 3.6, 20, 13), box(-20, 23.6, 20, 32)))); s(dk, meet(right(m, 4), join(box(-20, -7, 20, 3.6), box(-20, 13, 20, 23.6)))); r(f, -11.4, -20, 11.4, -16, 1.2); r(SAND, -6.4, -31, 6.4, -20, 0); n(b, 1.6, 0, -31, 0, -20); s(NAVY, sym("M 0 -41 C 5 -40 8.6 -36 9.4 -30.4 L 0 -30.4 Z")); o(SAND, 0, -42.6, 2.3); crest(f, 2.5, -41, 41, 34, 2.2, 24, 0); crest(SKY, 2, -28, 28, 43.6, 1.6, 18, .4);
            }
            case "树篱迷宫" -> {
                double[][] ring = {{40, -90, 13}, {29, 128, 18}, {18, -30, 27}}; for (int j = 0; j < 2; j++) { double y = j == 0 ? 2.8 : 0; Color q = j == 0 ? dk : f; for (double[] v : ring) l(q, 5, new Arc2D.Double(-v[0], y - v[0], 2 * v[0], 2 * v[0], v[1] + v[2], 360 - 2 * v[2], Arc2D.OPEN)); for (double[] v : new double[][]{{38, 29, 40}, {-152, 29, 40}, {82, 18, 29}, {-118, 18, 29}, {170, 18, 29}}) { double u = Math.toRadians(v[0]); n(q, 5, Math.cos(u) * v[1], y - Math.sin(u) * v[1], Math.cos(u) * v[2], y - Math.sin(u) * v[2]); } }
                for (int i = 0; i < 5; i++) o(a, Math.sin(Math.PI * .4 * i) * 4.6, -Math.cos(Math.PI * .4 * i) * 4.6, 3.9); o(c, 0, 0, 3);
            }
            case "射箭场" -> {
                in(lt, path("M -60 34 Q 0 24 60 34 L 60 60 L -60 60 Z")); s(map(13, 3), limb(-10, 14, 2.6, -23, 45, 2.6)); s(map(13, 2), limb(10, 14, 2.6, 23, 45, 2.6)); ov(dk, 1.6, 3, 33.6, 33.6); Color[] q = {f, a, f, a, SAND}; for (int i = 0; i < 5; i++) o(q[i], -1, 0, 33 - 6.8 * i);
                Shape m = limb(-1, 0, 1.1, 31, -31, 1.9); s(dk, grow(m, 1.7)); s(BARK, m); for (int i = -1; i <= 1; i += 2) { Shape v = AffineTransform.getTranslateInstance(31, -31).createTransformedShape(turn(poly(0, 1.4 * i, -13, 1.4 * i, -8, 7.4 * i, 6, 7.4 * i), -44, 0, 0)); s(dk, grow(v, 1.3)); s(i < 0 ? f : map(56, 3), v); }
            }
            case "瀑布跑酷" -> {
                in(lt, path("M -20 -60 L 24 -60 S 20 -30 26 0 22 20 28 60 L -24 60 S -18 20 -23 0 -17 -30 -20 -60 Z")); for (double[] q : new double[][]{{-11, -48, -20}, {3, -52, -38}, {14, -30, -2}, {-14, 8, 26}, {8, 12, 30}}) n(map(17, 2), 2.2, q[0], q[1], q[0] + .6, q[2]); in(PEARL, box(-46, 23, -20, 60)); in(map(9, 2), box(-28, 23, -20, 60)); in(map(1, 2), rr(-48, 18, -18, 25, 2)); in(PEARL, box(17, 10, 43, 60)); in(map(9, 2), box(35, 10, 43, 60)); in(map(1, 2), rr(15, 5, 45, 12, 2)); sea(map(31, 2), 38, 2.4, 22, 0); crest(f, 2.4, -36, 36, 39, 2.4, 22, 0);
                double x = -4, y = -4; Area m = join(disc(x + 14, y - 29, 6.2), limb(x + 8, y - 19, 4.8, x + 1, y - 4, 4.4), limb(x + 9, y - 20, 2.9, x + 20, y - 15, 2.6, x + 29, y - 24, 2), limb(x + 6, y - 20, 2.9, x - 7, y - 22, 2.6, x - 14, y - 12, 2), limb(x + 2, y - 3, 4.2, x + 17, y - 1, 3.4, x + 25, y + 8, 2.4), limb(x, y - 3, 4.2, x - 11, y + 8, 3.4, x - 25, y + 8, 2.4)); s(b, grow(m, 1.7)); s(f, m);
            }
            case "水上滑梯" -> {
                Color sun = ORANGE, gold = map(15, 1); Shape tower = poly(-8, -26, 8, -26, 13, 38, -13, 38); double[] y = {-17, -1, 15}, w = {18, 21.6, 25.2}; sea(map(17, 2), 33, 2.2, 22, 0);
                for (int i = 0; i < 3; i++) { double w1 = i == 0 ? 12 : w[i - 1]; l(gold, 7.6, path(fmt("M %.1f %.1f C %.1f %.1f %.1f %.1f %.1f %.1f", w1 - 1, y[i] - 8, w1 - 5, y[i] - 13, -w[i] + 4, y[i] - 10, -w[i], y[i] - 1))); } s(f, tower); s(PEARL, right(tower, 3)); for (int i = 0; i < 3; i++) r(b, -2.4, -19 + 16 * i, 2.4, -13 + 16 * i, 2.4);
                for (int i = 0; i < 3; i++) { Path2D q = i < 2 ? path(fmt("M %.1f %.1f C %.1f %.1f %.1f %.1f %.1f %.1f", -w[i], y[i] - 1, -w[i] + 3, y[i] + 8, w[i] - 5, y[i] + 12, w[i] - 1, y[i] + 8)) : path("M -25.2 14 C -21 25 6 24 20 26 S 33 30 42 27"); l(b, 10.4, q); l(sun, 7.6, q); l(SAND, 1.8, move(q, 0, -2.6)); }
                p(RED, -13, -25, 0, -42, 13, -25); p(map(52, 1), 4, -36.8, 13, -25, 4, -25); n(f, 1.7, 0, -42, 0, -49); p(SAND, .6, -49, 9, -46.4, .6, -43.8); sea(map(17, 2), 36, 2.2, 22, 0); crest(f, 2.5, -41, 41, 36.6, 2.2, 22, 0); crest(f, 2, -28, 28, 44, 1.7, 18, .3); for (double[] q : new double[][]{{34, 18, 2.2}, {41, 13, 1.7}, {45, 20, 1.6}}) o(f, q[0], q[1], q[2]);
            }
            case "投掷场" -> {
                for (int i = 0; i < 9; i++) { Color q = i % 2 == 0 ? f : dk; double x = -58.5 + 13 * i; in(q, box(x, -60, x + 13, -41)); in(q, new Arc2D.Double(x, -47.5, 13, 13, 180, 180, Arc2D.PIE)); } in(dk, box(-60, 34, 60, 60)); r(f, -42, 30, 42, 35.6, 1.6);
                double[][] at = {{-12, 30}, {5, 30}, {22, 30}, {-3.5, 12.4}, {13.5, 12.4}, {5, -5.2}}; for (double[] q : at) { double x = q[0], y = q[1]; r(b, x - 8.4, y - 17.6, x + 8.4, y, 2); r(f, x - 7.4, y - 16.6, x + 7.4, y, 1.6); r(PEARL, x + 3, y - 16.6, x + 7.4, y, 1.4); r(map(56, 2), x - 7.4, y - 11.6, x + 7.4, y - 4.6, 0); r(map(56, 1), x + 3, y - 11.6, x + 7.4, y - 4.6, 0); }
                for (double[] q : new double[][]{{-41, -1, -34, -5.6}, {-41, 12, -30.6, 2.6}, {-33, 17, -25, 7}}) s(a, limb(q[0], q[1], .8, q[2], q[3], 1.7)); o(b, -24, -8, 11); o(a, -24, -8, 9.4); d(map(40, 3), "M -32 -5 Q -24 0 -16 -5 Q -18 1.4 -24 1.4 Q -30 1.4 -32 -5 Z"); o(f, -27, -11.4, 2.4);
            }
            case "排球场" -> {
                for (int i = -5; i <= 5; i++) { in(map(15, 2), box(i * 10 - .9, -32, i * 10 + .9, 60)); in(map(15, 2), box(-60, i * 10 + 8, 60, i * 10 + 9.8)); } in(f, box(-60, -36, 60, -30)); o(map(15, 1), 1.6, 3, 36.6); o(f, 0, 0, 35); ball(0, 0, 35);
            }
            case "划船赛道" -> {
                for (double[] q : new double[][]{{-46, -18, -28}, {8, 46, 30}, {20, 48, -30}, {-48, -22, 22}, {-20, 14, 43}, {-14, 16, -44}}) crest(lt.equals(b) ? map(17, 2) : lt, 2.4, q[0], q[1], q[2], 1.7, 14, 0); double g = 38; Shape hull = turn(sym("M 0 -45 C 9 -33 14 -16 14 2 C 14 18 11 30 8 37 L 0 37 Z"), g, 0, 0), well = turn(sym("M 0 -35 C 6 -26 9.6 -14 9.6 2 C 9.6 16 7.6 26 5.6 32 L 0 32 Z"), g, 0, 0);
                for (int i = -1; i <= 1; i += 2) { Shape m = join(limb(5 * i, 0, 1.6, 30 * i, 10, 1.5), turn(oval(36 * i, 12.4, 8.6, 4), 22 * i, 36 * i, 12.4)); s(b, turn(grow(m, 1.6), g, 0, 0)); s(a, turn(m, g, 0, 0)); }
                s(b, grow(hull, 1.8)); s(f, hull); s(map(13, 2), well); s(map(13, 3), cut(well, turn(box(1, -50, 40, 50), g, 0, 0))); for (double y : new double[]{-17, 2, 19}) s(f, turn(rr(-12, y - 2.4, 12, y + 2.4, 1), g, 0, 0)); s(RED, meet(hull, turn(box(-20, -50, 20, -33), g, 0, 0)));
            }
            case "跳水台" -> {
                o(SAND, -27, -30, 9); in(f, box(-46, -2, -39, 60)); in(PEARL, box(-41.6, -2, -39, 60)); in(f, rr(-70, -8, -18, -2, 1.6)); in(RED, rr(-24, -8, -18, -2, 1.6)); sea(map(31, 2), 33, 2.4, 22, 0); crest(f, 2.6, -40, 40, 34, 2.4, 22, 0); crest(f, 2, -26, 26, 43, 1.8, 18, .3);
                double x = 3, y = 1; Area legs = limb(x - 17, y - 42, 1.3, x - 12, y - 41, 2, x - 1, y - 37, 3.3, x + 10, y - 30, 4.6), body = limb(x + 10, y - 30, 4.6, x + 18, y - 19, 5.4, x + 20, y - 15, 4.8), arms = join(limb(x + 21, y - 14, 2.8, x + 26, y - 1, 2.2, x + 28, y + 9, 1.4), limb(x + 18, y - 13, 2.8, x + 20, y, 2.2, x + 23, y + 11, 1.4)), m = join(legs, body, arms, disc(x + 27.6, y - 9.4, 5.6)); s(b, grow(m, 1.6)); s(f, arms); s(f, legs); s(f, body); s(RED, meet(join(legs, body), turn(box(x + 4, y - 42, x + 15, y - 16), 35, x + 10, y - 30))); o(b, x + 27.6, y - 9.4, 6.6); o(f, x + 27.6, y - 9.4, 5.4);
                for (double[] q : new double[][]{{22, 23, 1.9}, {37, 20, 2.2}, {31, 26, 1.7}, {42, 27, 1.6}, {15, 27, 1.5}}) o(f, q[0], q[1], q[2]);
            }
            case "植物温室" -> {
                Area house = join(sym("M 0 -36 C 14 -35 21 -24 21 -10 L 21 36 L 0 36 Z"), sym("M 20 -3 C 33 -2 40 6 40 17 L 40 36 L 20 36 Z")); s(map(31, 3), house); s(map(31, 2), right(house, 12)); Color g = map(7, 0), h = map(27, 2);
                s(g, meet(house, join(limb(0, 36, 1.7, 1, 2, 1.3), frond(1, 2, -15, 10, 9, 8), frond(1, 2, 17, 10, 9, 8), frond(1, 2, -13, -6, 7, 8), frond(1, 2, 14, -7, 7, 8), frond(1, 2, -7, -15, 1, 8), frond(1, 2, 9, -15, 1, 8)))); s(h, meet(house, join(disc(-30, 33, 9), disc(-20, 37, 8), disc(31, 32, 9), disc(20, 37, 8), disc(-36, 38, 7), disc(37, 38, 7)))); s(a, disc(-27, 27, 2.4)); s(a, disc(32, 26, 2.4)); s(c, disc(-35, 33, 2)); s(c, disc(24, 32, 2));
                for (int i = -1; i <= 1; i += 2) { e(f, 2, fmt("M 0 -36 C %d -30 %d -20 %d -8 L %d 36", 6 * i, 9 * i, 10 * i, 10 * i)); e(f, 2, fmt("M %d 0 C %d 4 %d 10 %d 18 L %d 36", 21 * i, 28 * i, 30 * i, 31 * i, 31 * i)); n(f, 2, 21 * i, 18, 40 * i, 18); } n(f, 2, -21, -10, 21, -10); n(f, 2, -21, 13, 21, 13); l(f, 3.2, join(sym("M 0 -36 C 14 -35 21 -24 21 -10 L 21 36 L 0 36 Z"))); l(f, 3.2, house); r(f, -44, 34.4, 44, 39.4, 1.6); n(f, 2.4, 0, -36, 0, -43); o(a, 0, -44.6, 2.6);
            }
            case "森林营地" -> {
                in(lt, fir(-37, 34, 62)); in(lt, fir(39, 34, 70)); in(lt, fir(-20, 32, 44)); in(dk, path("M -60 32 Q 0 26 60 32 L 60 60 L -60 60 Z")); if (!bare) { s(SAND, cut(disc(21, -29, 9.6), disc(25.6, -32, 8.4))); st(f, -22, -32, 4.2); st(f, 2, -40, 3.2); st(f, -38, -14, 2.8); }
                n(map(13, 3), 2.6, -13, -22, -5, -9); n(map(13, 3), 2.6, -3, -22, -11, -9); p(f, -8, -16, 21, 32, -37, 32); p(PEARL, -8, -16, 21, 32, 8, 32); p(ORANGE, -8, -7, 3, 32, -19, 32); p(SAND, -8, 6, -1, 32, -15, 32); p(PEARL, -8, -7, -19, 32, -24, 32);
                AffineTransform q = new AffineTransform(.92, 0, 0, .92, .6, 2); s(BARK, q.createTransformedShape(limb(20, 40, 2, 39, 36.4, 2))); s(map(26, 2), q.createTransformedShape(limb(20, 36.4, 2, 39, 40, 2))); s(ORANGE, q.createTransformedShape(path("M 29.5 37 C 19 37 19 27 25 21 C 25.6 25 28 25 28 20 C 28 15 31 12 32 9 C 34 17 41 22 40 29 C 39.4 34.6 35 37 29.5 37 Z"))); s(SAND, q.createTransformedShape(path("M 30 37 C 24.6 37 24.6 31 28 27.6 C 29 30 31 28 31 23.6 C 34 27 36 30 35 33.4 C 34 36 32.6 37 30 37 Z")));
            }
            // ---- 店铺 ----
            case "海湾酒店" -> {
                sea(lt, 31, 2.2, 24, 0); crest(map(56, 3), 2, -44, -18, 38, 1.6, 14, 0); crest(map(56, 3), 2, 18, 44, 38, 1.6, 14, .5); int n = 9; Area all = new Area(sym("M 0 20 L 15 22 L 19 31 Q 12 38 0 39 Z")); Area[] rib = new Area[n], lit = new Area[n]; for (int i = 0; i < n; i++) { double u = Math.toRadians(-90 + (i - 4) * 14.2), m = 59 - (i - 4) * (i - 4) * .85; rib[i] = limb(0, 28, 2, Math.cos(u) * m, 28 + Math.sin(u) * m, 8.6); lit[i] = limb(Math.cos(u) * 8, 28 + Math.sin(u) * 8, .9, Math.cos(u) * (m + .6), 28 + Math.sin(u) * (m + .6), 5.9); all.add(rib[i]); }
                s(dk, grow(all, 1.8)); s(map(40, 3), all); for (int i = 0; i < n; i++) s(i < 6 ? f : map(2, 2), lit[i]); for (int i = 0; i < 2; i++) { double y = i == 0 ? 31 : 43; Shape band = cut(disc(0, 28, y + 1), disc(0, 28, y - 1)); for (Area q : lit) s(map(2, 1), meet(q, band)); } s(f, sym("M 0 24 L 13 24 L 16.6 30.6 Q 10 36 0 37 Z")); s(map(2, 2), right(sym("M 0 24 L 13 24 L 16.6 30.6 Q 10 36 0 37 Z"), 6)); o(dk, 0, 27, 8.8); o(IVORY, 0, 27, 7.4); s(PEARL, cut(disc(0, 27, 7.4), disc(-1.8, 25.4, 7.4))); o(WHITE, -2.4, 24.6, 2);
            }
            case "花店" -> {
                Color g = map(7, 1), h = map(1, 2); for (double[] q : new double[][]{{-29, -6, -48}, {29, -6, 48}, {-21, -27, -26}, {21, -27, 26}, {-10, -38, -10}, {10, -38, 10}, {-24, 4, -70}, {24, 4, 70}}) { s(q[1] < -20 ? h : g, turn(oval(q[0], q[1], 5.6, 11), q[2], q[0], q[1])); l(q[1] < -20 ? g : h, 1.4, turn(path(fmt("M %.1f %.1f L %.1f %.1f", q[0], q[1] - 7, q[0], q[1] + 7)), q[2], q[0], q[1])); } s(g, disc(0, -4, 22)); d(f, "M -29 2 Q 0 17 29 2 L 9 39 Q 0 44 -9 39 Z"); d(PEARL, "M 29 2 Q 17 8.4 6 9.4 L 3 42 Q 7 41.4 9 39 Z"); d(WHITE, "M -29 2 Q 0 17 29 2 L 27.4 5.4 Q 0 20 -27.4 5.4 Z");
                r(RED, -13.4, 25, 13.4, 30, 2.4); d(RED, "M 0 27.6 S -12 18 -16 24 -13 34 0 27.6 Z"); d(RED, "M 0 27.6 S 12 18 16 24 13 34 0 27.6 Z"); d(RED, "M -2 28 L -9 40 L -4.6 39.6 L -2 43 L 1 29 Z"); d(RED, "M 2 28 L 9 40 L 4.6 39.6 L 2 43 L -1 29 Z"); o(map(52, 1), 0, 27.6, 3.2); bloom(-17, -5, 13, map(53, 3), a); bloom(17, -5, 13, a, map(40, 3)); bloom(0, -21, 15.4, f, a);
            }
            case "咖啡馆" -> {
                ov(dk, -2, 34, 37, 8.6); ov(f, -2, 31, 36, 8); ov(PEARL, -2, 30, 24, 4.8); l(f, 5, oval(23, 3, 10.4, 10.4)); d(f, "M -29 -9 L 23 -9 C 23 13 14 29 -3 29 C -20 29 -29 13 -29 -9 Z"); d(PEARL, "M 23 -9 C 23 13 14 29 -3 29 C 6 25 13 12 13 -9 Z"); ov(f, -3, -9, 26, 6.8); ov(map(37, 2), -3, -8.6, 22, 4.8); ov(a, -3, -8, 9, 2);
                for (int i = -1; i <= 1; i++) { double x = -3 + 12.5 * i, y = i == 0 ? -4 : 0; s(a, brush(x, -20 + y, .8, x - 4, -26 + y, 2.1, x + 2.6, -33 + y, 2.3, x - 1, -40 + y, .7)); }
            }
            case "书店" -> {
                Area cover = sym("M 0 -15 C 10 -25 28 -26 43 -21 L 43 29 C 28 24 10 25 0 34 Z"); s(a, cover); s(map(52, 1), right(cover, 0)); Area page = sym("M 0 -20 C 9 -29 25 -31 39 -26 L 39 22 C 25 17 9 19 0 28 Z"); s(IVORY, page); s(PEARL, meet(page, path("M 0 -30 L 39 -30 L 39 -26 C 25 -31 9 -29 0 -20 Z"))); s(PEARL, meet(page, box(0, -40, 7, 40))); s(map(14, 1), meet(page, box(-1, -40, 1.6, 40)));
                for (int i = 0; i < 4; i++) { double y = -17 + 9.4 * i; e(map(56, 1), 2.2, fmt("M -33 %.1f Q -20 %.1f -8 %.1f", y, y - 4.6, y + 2.6)); if (i > 1) e(map(56, 1), 2.2, fmt("M 33 %.1f Q 20 %.1f 11 %.1f", y, y - 4.6, y + 1.6)); } s(SAND, meet(path("M 11 -19 Q 20 -24.6 33 -21.4 L 33 -3 Q 20 -7 11 -1 Z"), page)); s(c, meet(path("M 11 -4 L 18 -13 L 23 -8 L 27 -13 L 33 -5 L 33 0 L 11 4 Z"), path("M 11 -19 Q 20 -24.6 33 -21.4 L 33 -3 Q 20 -7 11 -1 Z")));
                d(map(30, 2), "M -4 27 L 4 27 L 4 44 L 0 40 L -4 44 Z");
            }
            case "玩具店" -> {
                o(PEARL, 23, -22, 12.6); o(f, -23, -22, 12.6); o(a, -22.4, -21, 6.4); o(map(2, 2), 22.4, -21, 6.4); Shape m = oval(0, -2, 34.6, 31); s(f, m); s(PEARL, cut(m, oval(-6, -5, 35, 32))); ov(a, 0, 9, 15.6, 12.4); o(BARK, -13, -7, 4.2); o(BARK, 13, -7, 4.2); o(f, -14.2, -8.4, 1.4); o(f, 11.8, -8.4, 1.4); ov(BARK, 0, 3.4, 5.6, 4); e(BARK, 2.4, "M 0 7 L 0 11 Q -4 15.4 -8 12.4 M 0 11 Q 4 15.4 8 12.4"); ov(map(60, 3), -23, 5, 4.6, 3); ov(map(60, 3), 23, 5, 4.6, 3);
                d(c, "M 0 33 L -17 24 L -17 42 Z"); d(map(17, 1), "M 0 33 L 17 24 L 17 42 Z"); o(SAND, 0, 33, 4.6);
            }
            case "客栈" -> {
                for (double[] q : new double[][]{{-38, -30, 2.6}, {36, 30, 3}, {-6, -44, 2.2}, {42, 4, 2}}) st(lt, q[0], q[1], q[2] + 1); Shape bite = disc(11.8, -4, 31.4); s(f, cut(disc(-5, 1, 37), bite)); s(map(40, 3), cut(disc(-5, 1, 37), bite, disc(-8, -2.4, 36.4))); n(a, 1.7, 5, -33.6, 5, -14); s(a, sym("M 0 -15 L 5 -11 L 9 -5 L 0 -5 Z").createTransformedArea(AffineTransform.getTranslateInstance(5, 0))); r(a, -2.6, -6, 12.6, 13, 1.4); r(ORANGE, -.4, -3.4, 10.4, 10, .6); d(SAND, "M 5 9 C -.4 9 .6 3.4 5 -2 C 9.4 3.4 10.4 9 5 9 Z"); r(a, -4.4, 11.6, 14.4, 15.6, 1.4); st(f, 31, -14, 6.4); st(f, 24, 6, 3);
            }
            case "音乐厅" -> {
                Color lo = map(40, 3); for (int i = -1; i <= 1; i += 2) { Color q = i < 0 ? f : lo; s(q, brush(7 * i, 31, 4, 20 * i, 25, 5.4, 26 * i, 10, 5, 20 * i, -6, 3.8, 18 * i, -20, 3, 25 * i, -33, 2.6, 33 * i, -36, 2, 36 * i, -30, 1.7, 32 * i, -27, 1.5)); } for (int i = -2; i <= 2; i++) n(a, 1.6, 5.2 * i, -24, 3.6 * i, 27); s(f, limb(-23, -24, 3.2, -21, -24, 2.3, 21, -24, 2.3, 23, -24, 3.2)); d(f, "M -14 24 L 14 24 Q 13 32 8 36 L -8 36 Q -13 32 -14 24 Z"); d(lo, "M 4 24 L 14 24 Q 13 32 8 36 L 4 36 Z"); r(f, -14, 36, 14, 41, 1.6); r(lo, 4, 36, 14, 41, 1.6); o(dk, 0, 30, 2.6);
            }
            case "画廊" -> {
                n(PEARL, 2, -17, -28, 0, -43, 17, -28); o(a, 0, -44, 2.6); r(a, -40, -30, 40, 34, 2); p(map(40, 3), 40, -30, 40, 34, -40, 34, -33, 27, 33, 27, 33, -23); r(BARK, -34.4, -24.4, 34.4, 28.4, 0); r(IVORY, -33, -23, 33, 27, 0); Shape v = box(-27.6, -17.6, 27.6, 21.6); s(map(17, 3), v); o(SAND, 13, -6, 6.6); s(COBALT, meet(v, box(-40, 3, 40, 40))); s(map(31, 2), meet(v, path("M -40 13 Q -10 8 40 14 L 40 40 L -40 40 Z"))); s(map(27, 2), meet(v, path("M -40 4 L -40 -5 Q -24 -9 -12 3.4 Z"))); d(IVORY, "M -6 8 L -6 -12 Q 5 -4 6 8 Z"); d(PEARL, "M -8 8 L -8 -7 Q -14 0 -15 8 Z"); d(RED, "M -16 9.6 L 9 9.6 Q 6 15 1 15 L -9 15 Q -14 14 -16 9.6 Z"); for (int i = -1; i <= 1; i += 2) for (int j = 0; j < 2; j++) o(map(15, 1), 36.6 * i, j == 0 ? -26.6 : 30.6, 2.2);
            }
            case "游戏厅" -> {
                Shape m = path("M -23 -45 L 23 -45 L 23 -29 L 19 -26 L 19 5 L 27 14 L 27 43 L -27 43 L -27 14 L -19 5 L -19 -26 L -23 -29 Z"); s(f, m); s(map(31, 1), right(m, 15)); r(a, -20, -42, 20, -31, 1.6); st(IVORY, 0, -36.4, 4.6); o(c, -11, -36.5, 2); o(c, 11, -36.5, 2); r(b, -15.6, -26, 15.6, 3, 1.6);
                String[] q = {".x...x.x...x", "xx...x.x...xx".substring(0, 12), "x.xxxxxxx..x"}; String[] g = {"x.........x", "xx..x.x..xx", ".x.xxxxx.x.", "..xxoxoxx..", "..xxxxxxx..", ".x.x.x.x.x."}; double u = 2.3; for (int j = 0; j < g.length; j++) for (int i = 0; i < 11; i++) { char z = g[j].charAt(i); if (z == 'x') s(ORANGE, box((i - 5.5) * u, -19 + j * u, (i - 4.5) * u + .1, -19 + (j + 1) * u + .1)); }
                p(IVORY, -18, 6, 18, 6, 24.6, 14, -24.6, 14); n(b, 2, -10, 10, -11, 3); o(a, -11, 1, 4); o(RED, 3, 10, 2.6); o(map(30, 2), 10, 10, 2.6); o(map(1, 3), 17, 10, 2.6); r(b, -9, 21, 9, 36, 1.4); r(c, -5.6, 24, -2.6, 28, .5); r(c, 2.6, 24, 5.6, 28, .5);
            }
            case "冰淇淋店" -> {
                Shape m = path("M -18 5 L 18 5 L 3 42 Q 0 47 -3 42 Z"); s(a, m); Color w = map(40, 3); for (int i = -4; i <= 4; i++) { s(w, meet(m, limb(-30 + 10 * i, 4, .8, -6 + 10 * i, 48, .8))); s(w, meet(m, limb(30 + 10 * i, 4, .8, 6 + 10 * i, 48, .8))); }
                Shape l1 = path("M -26 -8 C -26 -18 -20 -23 -12 -23 C -4 -23 2 -18 2 -8 C 2 -2 1 4 -2.4 4 C -6 4 -5 -1 -8 -1 C -11 -1 -10.4 8 -14 8 C -17.4 8 -16.6 0 -19.4 0 C -21.6 0 -21.4 4 -23.4 3.4 C -26 2.6 -26 -3 -26 -8 Z"), l2 = path("M -2 -8 C -2 -18 4 -23 12 -23 C 20 -23 26 -18 26 -8 C 26 -3 26 5 23 5.4 C 20 5.6 20.4 0 17.6 0 C 14.6 0 15.4 10 11.4 10 C 7.6 10 8.4 1 5.6 1 C 3.4 1 3.6 4 1.6 3.4 C -1 2.6 -2 -3 -2 -8 Z"), l3 = path("M -15 -24 C -15 -35 -8 -40 0 -40 C 8 -40 15 -35 15 -24 C 15 -19 15 -13 12 -12.6 C 9 -12.4 9.4 -18 6.6 -18 C 3.6 -18 4.4 -9 .4 -9 C -3.4 -9 -2.6 -17 -5.4 -17 C -8 -17 -7.6 -13 -10.4 -13.4 C -14 -14 -15 -19 -15 -24 Z");
                s(map(31, 3), l1); s(map(31, 2), meet(l1, cut(l1, move(l1, -4, -3)))); s(b, grow(l2, 1.4)); s(map(60, 3), l2); s(map(60, 2), cut(l2, move(l2, -4, -3))); s(b, grow(l3, 1.4)); s(f, l3); s(PEARL, cut(l3, move(l3, -4, -3))); e(WHITE, 2.4, "M -9 -30 Q -7 -34 -3 -35"); e(map(27, 2), 1.8, "M 1 -42 Q 3 -47 8 -48"); o(RED, 0, -41, 4.8); o(f, -1.6, -42.6, 1.4);
            }
            case "海鲜餐厅" -> {
                o(dk, 0, 2.8, 31.4); o(f, 0, 0, 31); o(PEARL, 0, 0, 25.6); o(f, 0, 0, 24.2); Area body = new Area(path("M -21 1 C -13 -12 5 -13 14 -2 L 14 4 C 5 14 -13 13 -21 1 Z")), tail = new Area(path("M 11 1 C 16 -2 19 -8 24 -10 C 21 -3 21 5 24 12 C 19 10 16 4 11 1 Z")), fin = join(path("M -9 -8 C -4 -16 5 -14 8 -10 L 6 -3 Z"), path("M -4 9 L 3 14.6 L 7 7 Z")); s(map(25, 1), fin); s(map(25, 3), tail); s(map(25, 3), body); s(map(25, 1), meet(body, path("M -21 1 Q -5 9 14 2 L 14 20 L -21 20 Z"))); o(f, -13.4, -2, 2.1); e(f, 1.9, "M -7.6 -6.6 Q -4 1 -7.6 8.4"); for (double[] v : new double[][]{{0, -2}, {6, -.4}, {2.6, 4.4}}) l(f, 1.5, new Arc2D.Double(v[0] - 2.2, v[1] - 2.2, 4.4, 4.4, -80, 160, Arc2D.OPEN));
                for (int i = -1; i <= 1; i++) n(f, 2, -40.4 + 3.6 * i, -25, -40.4 + 3.6 * i, -14); d(f, "M -45 -15 L -35.8 -15 Q -35.8 -7 -38.4 -5 L -42.4 -5 Q -45 -7 -45 -15 Z"); s(f, limb(-40.4, -5, 1.8, -40.4, 24, 2.7)); d(f, "M 38 -26 Q 45.4 -20 44.6 0 L 38 1 Z"); s(f, limb(40.4, 0, 1.9, 40.4, 24, 2.7));
            }
            case "渔市" -> {
                sea(dk, 36, 2, 22, 0); for (int i = 0; i < 2; i++) { AffineTransform q = new AffineTransform(i == 0 ? -1 : 1, 0, 0, 1, 0, i == 0 ? -15 : 15); Color m = i == 0 ? f : a, lo = i == 0 ? PEARL : map(2, 2); Shape body = path("M -40 1 C -30 -15 -4 -17 17 -3 L 17 4 C -2 17 -29 15 -40 1 Z"), tail = path("M 13 .5 C 21 -3 27 -12 38 -14 C 32 -6 32 7 38 15 C 27 13 21 4 13 .5 Z"), fin = path("M -16 -9 C -8 -20 4 -19 11 -15 L 6 -5 Z"), low = path("M -10 11 L -1 18 L 5 9 Z"); for (Shape z : new Shape[]{fin, low, tail, body}) s(b, q.createTransformedShape(grow(z, 1.3))); s(lo, q.createTransformedShape(fin)); s(lo, q.createTransformedShape(low)); s(m, q.createTransformedShape(tail)); s(m, q.createTransformedShape(body)); s(lo, q.createTransformedShape(meet(body, path("M -40 1 Q -10 9 17 2 L 17 20 L -40 20 Z")))); s(b, q.createTransformedShape(disc(-29, -2, 2.9))); s(b, q.createTransformedShape(new BasicStroke(2.2f, 1, 1).createStrokedShape(path("M -20 -8.4 Q -15 1 -20 9")))); for (double[] v : new double[][]{{-9, -4}, {0, -2}, {-5, 3}, {4, 4}}) s(b, q.createTransformedShape(new BasicStroke(1.5f, 1, 1).createStrokedShape(new Arc2D.Double(v[0] - 2.6, v[1] - 2.6, 5.2, 5.2, -80, 160, Arc2D.OPEN)))); }
            }
            case "海滩酒吧" -> {
                in(lt, path("M -60 34 Q 0 26 60 34 L 60 60 L -60 60 Z")); s(f, brush(7, -8, 2.2, 15, -34, 2.2, 19, -41, 2.2, 30, -43, 2.2)); s(c, meet(brush(7, -8, 2.2, 15, -34, 2.2, 19, -41, 2.2, 30, -43, 2.2), join(box(-60, -30, 60, -25), box(-60, -20, 60, -15), box(22, -60, 27, 0)))); s(map(13, 3), limb(-9, -8, 1.1, -23, -34, 1.1)); Shape top = path("M -20 0 C -20 -11 -10 -16 0 -16 C 10 -16 20 -11 20 0 Q 15 -3.4 10 0 Q 5 -3.4 0 0 Q -5 -3.4 -10 0 Q -15 -3.4 -20 0 Z"); AffineTransform q = AffineTransform.getTranslateInstance(-20, -26); s(map(20, 3), turn(q.createTransformedShape(top), -26, -20, -26)); s(f, turn(q.createTransformedShape(meet(top, path("M 0 -17 Q 9 -8 10 2 L 0 2 L -10 2 Q -9 -8 0 -17 Z"))), -26, -20, -26));
                d(f, "M -34 -5 C -34 25 -18 43 0 43 C 18 43 34 25 34 -5 Z"); Shape shell = path("M -31.4 -4 C -31.4 23 -17 40 0 40 C 17 40 31.4 23 31.4 -4 Z"); s(map(26, 2), shell); s(map(26, 1), right(shell, 11)); for (double[] v : new double[][]{{-22, 8, -17, 20}, {-9, 12, -7, 27}, {5, 10, 5, 24}, {17, 12, 13, 24}, {-1, 29, 0, 35}}) n(map(26, 3), 1.7, v[0], v[1], v[2], v[3]); ov(f, 0, -5, 34, 9.6); ov(PEARL, 1, -4.4, 29, 7.4); ov(map(31, 3), 0, -4, 26, 5.8);
                s(f, limb(7, -5, 2.2, 8, -9, 2.2)); s(map(13, 3), limb(-9, -5, 1.1, -10.6, -10, 1.1)); bloom(-22, 4, 9.6, c, a);
            }
            case "池畔酒吧" -> {
                crest(lt, 2.4, -44, -16, 26, 1.7, 14, 0); crest(lt, 2.4, 16, 46, 26, 1.7, 14, 0); crest(lt, 2.4, -36, -14, 35, 1.7, 14, .5); crest(lt, 2.4, 14, 38, 35, 1.7, 14, .5); s(c, limb(4, 0, 1.7, 19, -41, 1.7)); p(map(5, 3).equals(b) ? f : map(31, 3), -30, -25, 30, -25, 0, 9); p(a, -23, -17, 23, -17, 0, 9.6); p(c, -13.6, -6, 13.6, -6, 0, 9.6); s(f, limb(-32, -26, 1.9, 0, 10.6, 1.9)); s(PEARL, limb(32, -26, 1.9, 0, 10.6, 1.9)); s(f, limb(-32, -26, 1.9, 32, -26, 1.9)); s(f, sym("M 0 9 L 2.4 11 L 2.6 33 Q 12 35 17 41 L 0 41 Z")); s(PEARL, right(sym("M 0 9 L 2.4 11 L 2.6 33 Q 12 35 17 41 L 0 41 Z"), 1.2)); o(RED, 6, -13, 4.2); o(f, 4.8, -14.4, 1.3);
                o(b, -28, -27, 14.4); o(c, -28, -27, 12.4); o(f, -28, -27, 9.6); for (int i = 0; i < 6; i++) { double u = Math.PI * (i + .5) / 3; s(c, limb(-28 + Math.cos(u) * 3.6, -27 + Math.sin(u) * 3.6, .7, -28 + Math.cos(u) * 6.4, -27 + Math.sin(u) * 6.4, 2)); }
            }
            case "水磨坊" -> {
                double x = 11, y = 8; Color w = map(17, 3); in(lt, path("M -60 22 Q -46 6 -28 10 L 30 10 Q 46 4 60 16 L 60 60 L -60 60 Z")); house(-42, 3, 34, -9, -38, c, map(2, 2), map(56, 1), map(56, 0)); o(b, -19.5, -14, 4.2); r(b, -36, 12, -26, 40, 4); r(b, -36, 20, -26, 40, 0);
                in(map(13, 3), box(14, -21.6, 60, -18)); in(map(13, 3), box(44, -18, 47.4, 40)); in(w, box(13, -25.4, 60, -21.6)); in(w, path("M 16 -25.4 L 13 -25.4 Q 1 -25.4 -3 -14 L 4 -10 Q 7 -19 16 -19 Z"));
                o(b, x, y, 26.6); s(w, cut(meet(disc(x, y, 22.4), box(x - 30, y - 30, x + 1, y + 30)), disc(x, y, 15.6))); for (int i = 0; i < 12; i++) s(i > 2 && i < 6 ? PEARL : f, AffineTransform.getTranslateInstance(x, y).createTransformedShape(turn(turn(rr(-1.5, -25.4, 1.5, -14.6, .7), -20, 0, -20), 30 * i + 6, 0, 0)));
                l(f, 2.8, disc(x, y, 22.2)); l(f, 2.4, disc(x, y, 14.6)); for (int i = 0; i < 3; i++) { double u = Math.PI * i / 3 + .35, e = Math.cos(u) * 14, h = Math.sin(u) * 14; n(f, 2.5, x - e, y - h, x + e, y + h); } o(f, x, y, 4.8); o(b, x, y, 2);
                sea(map(17, 2), 31, 2.4, 22, 0); crest(f, 2.5, -42, 42, 32, 2.4, 22, 0); crest(f, 2, -28, 28, 41, 1.8, 18, .3);
            }
            case "酒庄" -> {
                Color lo = map(24, 2), hi = map(38, 3); e(map(13, 2), 3.4, "M -2 -14 S -2 -28 6 -39 14 -44"); Shape leaf = path("M 5 -19 L 10 -24 L 7 -33 L 16 -32 L 20 -42 L 27 -34 L 37 -36 L 35 -27 L 42 -20 L 33 -17 L 31 -8 L 22 -13 L 14 -9 L 13 -16 Z"); s(b, grow(leaf, 2.4)); s(c, soft(leaf, 1.2)); e(map(27, 2), 1.7, "M 9 -19 L 33 -28 M 20 -23 L 20 -36 M 22 -24 L 30 -12"); int[] q = {4, 3, 2, 1}; for (int j = 3; j >= 0; j--) for (int i = 0; i < q[j]; i++) { double x = -4 + (i - (q[j] - 1) / 2.0) * 15.6, y = -5 + 13.4 * j; o(b, x, y, 9.4); o(lo, x, y, 8.2); s(hi, meet(disc(x, y, 8.2), disc(x - 2.4, y - 2.4, 7.4))); o(f, x - 2.8, y - 3, 2.2); }
            }
            // ---- 主楼厅室 ----
            case "玩法大厅" -> {
                in(dk, box(-60, 36, 60, 60)); Area gate = sym("M 0 -43 C 20 -43 33 -29 33 -9 L 33 38 L 0 38 Z"), hole = sym("M 0 -33 C 14 -33 23 -23 23 -8 L 23 38 L 0 38 Z"); s(f, gate); s(PEARL, cut(gate, move(gate, -4, 0))); s(map(31, 2), hole); s(map(31, 3), sym("M 0 -26 C 10 -26 17 -18 17 -7 L 17 38 L 0 38 Z")); for (int i = 0; i < 7; i++) { double u = Math.PI * i / 6; n(b, 1.7, Math.cos(u) * 24.4, -9 - Math.sin(u) * 25.6, Math.cos(u) * 32, -9 - Math.sin(u) * 33); } st(b, .8, 3.4, 16.4); st(a, 0, 2, 15); r(f, -39, 35.4, 39, 40.4, 1.6);
            }
            case "荣誉馆" -> {
                for (int i = -1; i <= 1; i += 2) { s(IVORY, brush(6 * i, 41, .9, 22 * i, 35, 1.1, 34 * i, 20, 1.1, 38 * i, 2, .9, 34 * i, -14, .6)); double[][] v = {{17, 37, 62}, {27, 30, 40}, {34, 19, 22}, {38, 6, 4}, {37, -7, -16}}; for (double[] q : v) { s(IVORY, turn(oval(q[0] * i + 4.4 * i, q[1] - 2, 2.7, 6.4), (q[2] + 34) * i, q[0] * i, q[1])); s(IVORY, turn(oval(q[0] * i - 4 * i, q[1] - 3, 2.5, 6), (q[2] - 36) * i, q[0] * i, q[1])); } }
                Color lo = map(40, 3); e(f, 4, "M -16 -31 S -28 -31 -27 -18 -12 -5"); e(lo, 4, "M 16 -31 S 28 -31 27 -18 12 -5"); Area cup = sym("M 0 -38 L 19 -38 C 19 -12 13 3 4 7 L 4 19 L 0 19 Z"); s(f, cup); s(lo, right(cup, 8)); ov(map(40, 3), 0, -38, 19, 3.6); s(f, sym("M 0 18 L 5 18 Q 6 24 13 26 L 13 30 L 0 30 Z")); s(lo, right(sym("M 0 18 L 5 18 Q 6 24 13 26 L 13 30 L 0 30 Z"), 5)); r(IVORY, -17, 29, 17, 36, 1.2); st(IVORY, 0, -18, 8.6);
            }
            case "海岛沙盘" -> {
                in(lt, path("M -60 38 L 60 38 L 60 60 L -60 60 Z")); s(f, sym("M 0 18 L 14 18 L 9 36 L 20 41 L 0 41 Z")); s(PEARL, right(sym("M 0 18 L 14 18 L 9 36 L 20 41 L 0 41 Z"), 5)); d(PEARL, "M -42 8 L 42 8 L 42 15 Q 0 32 -42 15 Z"); ov(f, 0, 8, 42, 13); ov(map(17, 2), 0, 7.6, 37.6, 10.2); ov(map(31, 3), 0, 7, 30, 7.4); d(SAND, "M -25 8 S -14 0 0 -3 15 0 25 8 14 12 0 12.6 -14 12 -25 8 Z"); d(map(1, 2), "M -18 6 S -14 -10 -5 -13 6 -8 10 -4 16 2 19 6 0 10 -18 6 Z");
                s(map(26, 3), limb(1, -2, 1.7, 4, -18, 1.4, 3, -28, 1.3)); for (double[] q : new double[][]{{-15, -19}, {-13, -34}, {19, -36}, {22, -20}}) s(f, frond(3, -28, q[0], q[1], 6, 8)); r(f, -14, -6, -5, 3, 0); p(ORANGE, -16, -5, -9.5, -12, -3, -5);
            }
            case "跑酷榜" -> {
                for (int i = 0; i < 3; i++) s(lt.equals(b) ? map(56, 2) : lt, limb(-46 + 5 * i, -20 + 12 * i, 1.3, -31 + 2 * i, -20 + 12 * i, 1.3)); Shape m = path("M -23 -21 Q -14 -25 -7 -23 C -5 -14 2 -12 8 -19 L 14 -15 C 19 -4 30 0 39 5 Q 45 9 44 17 L -28 17 C -31 6 -29 -8 -23 -21 Z"); s(f, m); s(a, meet(m, path("M -32 2 C -20 0 -14 6 -12 18 L -32 18 Z"))); s(PEARL, meet(m, path("M 20 18 Q 24 4 36 2 L 48 6 L 48 18 Z"))); d(RED, "M -6 -23 C -5 -14 2 -12 8 -19 L 14 -15 L 5 -5 C -4 -5 -10 -12 -11 -23 Z"); for (int i = 0; i < 3; i++) n(b, 2.6, 13.6 + 6 * i, -9 + 4.6 * i, 7.6 + 6 * i, -2 + 4 * i); d(a, "M -30 18 L 44 18 Q 45 27 37 27.6 L -23 27.6 Q -31 27 -30 18 Z"); n(map(40, 3), 1.7, -22, 23, 36, 23);
            }
            case "竞速榜" -> {
                s(map(13, 2), limb(-29, -40, 2.4, -20, 43, 2.8)); o(a, -29.4, -42, 3.6); int w = 6, h = 4; java.util.function.DoubleBinaryOperator X = (u, v) -> -27 + u * 66 + v * 4.6, Y = (u, v) -> -36 + v * 42 - 6 * Math.sin(u * 6.6) + u * 3; for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) { Path2D q = new Path2D.Double(); for (int e = 0; e <= 6; e++) { double u = (i + e / 6.0) / w, v = (double) j / h; if (e == 0) q.moveTo(X.applyAsDouble(u, v), Y.applyAsDouble(u, v)); else q.lineTo(X.applyAsDouble(u, v), Y.applyAsDouble(u, v)); } for (int e = 6; e >= 0; e--) { double u = (i + e / 6.0) / w, v = (j + 1.0) / h; q.lineTo(X.applyAsDouble(u, v), Y.applyAsDouble(u, v)); } q.closePath(); s((i + j) % 2 == 0 ? (i == 2 || i == 3 ? PEARL : f) : INK, q); }
            }
            // ---- 冬日版 ----
            case "冬日市集" -> {
                in(f, path("M -60 38 Q 0 30 60 38 L 60 60 L -60 60 Z")); for (double[] q : new double[][]{{-36, -18, 2}, {-26, -36, 1.7}, {33, -28, 2}, {40, -4, 1.7}, {-42, 8, 1.7}, {27, 12, 1.5}}) o(f, q[0], q[1], q[2]); r(map(26, 2), -4, 30, 4, 43, 0); Shape m = fir(0, 37, 78); s(dk, grow(m, 1.6)); s(map(1, 2), m); s(map(27, 2), right(m, 0)); for (int i = 0; i < 3; i++) { double y = -10 + 15 * i, w = 11 + 6 * i; e(a, 2.4, fmt("M %.1f %.1f Q 0 %.1f %.1f %.1f", -w, y, y + 7, w, y - 4)); } double[][] v = {{-6, -9}, {5, -3}, {-12, 5}, {2, 9}, {13, 6}, {-17, 22}, {-4, 24}, {10, 23}, {20, 21}}; for (int i = 0; i < v.length; i++) o(new Color[]{c, f, map(17, 3)}[i % 3], v[i][0], v[i][1], 2.7); st(dk, 0, -39, 10.4); st(a, 0, -40, 9);
            }
            case "冰雪城堡" -> {
                in(map(17, 0), path("M -60 38 Q 0 33 60 38 L 60 60 L -60 60 Z")); for (double[] q : new double[][]{{-38, -26, 2}, {-22, -40, 1.7}, {30, -36, 2}, {43, -16, 1.7}}) o(f, q[0], q[1], q[2]); Color roof = map(25, 2), dim = map(25, 1); r(PEARL, 13, -2, 33, 38, 0); r(f, -33, -2, -13, 38, 0); r(f, -15, -14, 15, 38, 0); r(map(17, 3), 8, -14, 15, 38, 0); for (int i = 0; i < 3; i++) { r(f, -34 + 7.6 * i, -6, -29 + 7.6 * i, 0, 0); r(PEARL, 14 + 7.6 * i, -6, 19 + 7.6 * i, 0, 0); }
                p(roof, -18, -13, 0, -40, 18, -13); p(dim, 4, -34, 18, -13, 4, -13); for (int i = -1; i <= 1; i += 2) { r(i < 0 ? f : PEARL, i < 0 ? -41 : 31, 2, i < 0 ? -31 : 41, 38, 0); p(i < 0 ? roof : dim, 36 * i - 7.6, 3, 36 * i, -17, 36 * i + 7.6, 3); r(b, 36 * i - 1.8, 11, 36 * i + 1.8, 19, 1.8); } n(f, 1.7, 0, -40, 0, -47); p(RED, 0, -47.6, 9, -45, 0, -42.4); d(b, "M -7 38 L -7 22 Q 0 12 7 22 L 7 38 Z"); r(b, -3, -5, 3, 5, 3); r(b, -25.4, 9, -21, 18, 2.2); r(b, 21, 9, 25.4, 18, 2.2);
            }
            case "冰船赛道" -> {
                in(lt, box(-60, 14, 60, 60)); for (double[] q : new double[][]{{-46, -18, 26}, {-34, -8, 33}, {10, 44, 38}, {-20, 8, 45}, {22, 48, 22}}) s(f, limb(q[0], q[2], .9, q[1], q[2], 1.2)); flake(f, -22, -25, 13, 2.4); flake(f, 20, -34, 9, 2); for (int i = 0; i < 3; i++) s(f, limb(-46 + 4 * i, -3 + 7 * i, .7, -33 + 2 * i, -3 + 7 * i, 1.5)); ov(b, 6, 24, 34, 3.6); Shape hull = path("M -27 -2 L 44 -7 C 42 12 30 22 14 22 L -10 22 C -21 21 -27 11 -27 -2 Z"); s(map(26, 3), hull); s(map(26, 2), meet(hull, path("M -30 10 Q 8 14 44 3 L 44 30 L -30 30 Z"))); d(f, "M -29 -5 L 45 -10 L 44 -4.6 L -28 .6 Z"); d(RED, "M 45 -10 L 44 -4.6 L 30 -3.4 L 30 -9 Z"); s(a, limb(2, -20, 1.6, 20, 15, 1.6)); s(a, turn(oval(22, 19, 3.6, 7), -27, 22, 19));
            }
            case "雪球场" -> {
                for (double[] q : new double[][]{{-38, -22, 2}, {-26, -39, 1.8}, {37, -28, 2}, {42, 6, 1.8}, {-43, 6, 1.8}, {28, -42, 1.6}}) o(f, q[0], q[1], q[2]); Shape hand = path("M -20 34 C -22 24 -24 14 -23 2 C -22 -14 -12 -26 3 -26 C 18 -26 27 -14 26 2 C 25.6 14 21 24 20 34 Z"), thumb = path("M -19 18 C -28 12 -37 2 -36 -6 C -35 -13 -27 -14 -23 -8 C -19 -2 -14 2 -9 6 Z"); s(b, grow(join(hand, thumb), 1.6)); s(RED, hand); s(map(52, 1), cut(hand, move(hand, -7, 0))); o(map(52, 1), 2, -11, 21); o(f, 2, -14, 21); s(map(17, 3), cut(disc(2, -14, 21), disc(-2, -17.4, 21))); o(WHITE, -6, -23, 3.6); flake(map(17, 3), 0, -14, 10, 1.8); s(map(52, 1), meet(grow(thumb, 1.4), join(hand, disc(2, -14, 21)))); s(RED, thumb); Shape cuff = rr(-25, 30, 25, 42, 5); s(f, cuff); s(PEARL, right(cuff, 12)); for (int i = 0; i < 3; i++) n(PEARL, 1.8, -17 + 11 * i, 33, -17 + 11 * i, 39);
            }
            case "冰雪滑梯" -> {
                for (double[] q : new double[][]{{-6, -40, 1.8}, {12, -32, 2}, {34, -26, 1.8}, {-42, -14, 1.7}, {42, -6, 1.7}}) o(f, q[0], q[1], q[2]); in(lt, fir(33, 34, 50)); in(f, path("M -60 -8 S -40 -8 -20 6 10 30 34 36 60 36 L 60 60 L -60 60 Z")); in(PEARL, path("M -60 12 S -40 14 -16 30 20 46 60 46 L 60 60 L -60 60 Z")); double g = 35, x = 0, y = 4; AffineTransform q = AffineTransform.getTranslateInstance(x, y); Shape run = path("M -30 11 L 25 11 S 36 9 38 -2 32 -10 27 -6"), deck = rr(-28, -5, 26, 0, 2); l(map(40, 3), 3, turn(q.createTransformedShape(run), g, x, y)); for (int i = 0; i < 3; i++) l(map(40, 3), 2.6, turn(q.createTransformedShape(path(fmt("M %d -2 L %d 10", -20 + 20 * i, -20 + 20 * i))), g, x, y)); s(RED, turn(q.createTransformedShape(deck), g, x, y)); s(SAND, turn(q.createTransformedShape(rr(-25, -13, -3, -5, 2)), g, x, y)); s(RED, turn(q.createTransformedShape(box(-15.6, -13, -12.6, -5)), g, x, y)); flake(f, 19, -14, 9, 2);
            }
            // ---- 全岛 ----
            case "度假岛" -> {
                o(a, 17, -13, 18); sea(lt, 26, 2.4, 24, 0); Shape m = path("M -42 28 C -34 18 -20 11 -3 11 C 16 11 32 18 42 28 Z"); s(f, m); s(PEARL, cut(m, move(m, -7, -2))); s(f, brush(0, 16, 4.2, 2.4, 3, 3.3, -1, -12, 2.8, -8, -25, 2.4)); s(PEARL, meet(brush(0, 16, 4.2, 2.4, 3, 3.3, -1, -12, 2.8, -8, -25, 2.4), move(brush(0, 16, 4.2, 2.4, 3, 3.3, -1, -12, 2.8, -8, -25, 2.4), 3.4, 0)));
                for (double[] q : new double[][]{{-41, -3, 13}, {-43, -26, 12}, {-28, -45, 5}, {11, -46, 5}, {25, -29, 12}, {21, -3, 14}}) { Area u = q[2] < 6 ? palm(-8, -27, q[0], q[1], 0) : palm(-8, -27, q[0], q[1], q[2]); if (q[2] < 6) { double sx = q[0] < -8 ? -1 : 1; u = new Area(path(fmt("M -8 -27 C %.1f %.1f %.1f %.1f %.1f %.1f C %.1f %.1f %.1f %.1f -8 -27 Z", -8 + sx * -1, -39.0, -8 + sx * 7, -47.0, q[0], q[1], -8 + sx * 14, -42.0, -8 + sx * 9, -34.0))); } s(b, grow(u, 1.1)); s(f, u); } o(map(26, 2), -11, -22, 3); o(map(26, 2), -5, -21.6, 3); sea(lt, 30, 2.4, 24, .1); crest(f, 2.8, -43, 43, 31, 2.4, 24, .1); crest(f, 2.4, -30, 30, 40, 2, 20, .4);
            }
            default -> throw new IllegalArgumentException("没有这个图标：" + name);
        }
    }
    /** 五瓣花。 */
    void bloom(double x, double y, double r, Color q, Color heart) { for (int j = 0; j < 2; j++) for (int i = 0; i < 5; i++) { Shape m = turn(oval(x, y - r * .56, r * .4, r * .47), 72 * i, x, y); s(j == 0 ? b : q, j == 0 ? grow(m, 1.2) : m); } for (int i = 0; i < 5; i++) l(mix(q, b, .35), 1.4, turn(path(fmt("M %.2f %.2f L %.2f %.2f", x, y - r * .3, x, y - r * .7)), 72 * i, x, y)); o(heart, x, y, r * .26); }
    /** 排球：立方体六面各三条的缝线投到球面上，从一个角正对着看。 */
    void ball(double x, double y, double r) {
        double[][] e = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}; double q = 1 / Math.sqrt(3), h = 1 / Math.sqrt(2), g = 1 / Math.sqrt(6); double[] ax = {h, -h, 0}, ay = {g, g, -2 * g}, az = {q, q, q};
        for (int i = 0; i < 3; i++) { double[] n = e[i], u = e[(i + 1) % 3], v = e[(i + 2) % 3]; Color[] tone = {null, new Color[]{SAND, map(17, 3), SAND}[i], null}; double[] at = {-1, -1 / 3.0, 1 / 3.0, 1};
            for (int j = 0; j < 3; j++) { if (tone[j] == null) continue; Path2D o = new Path2D.Double(); for (int m = 0; m <= 60; m++) { double s1 = m < 30 ? at[j] : at[j + 1], s2 = m < 30 ? -1 + m / 14.5 : 1 - (m - 30) / 15.0; double[] z = shot(n, u, v, s1, s2, ax, ay, az); if (m == 0) o.moveTo(x + z[0] * r, y + z[1] * r); else o.lineTo(x + z[0] * r, y + z[1] * r); } o.closePath(); s(SAND, meet(o, disc(x, y, r))); }
        }
        for (int i = 0; i < 3; i++) { double[] n = e[i], u = e[(i + 1) % 3], v = e[(i + 2) % 3]; for (int j = 0; j < 6; j++) { Path2D o = new Path2D.Double(); for (int m = 0; m <= 30; m++) { double w = -1 + m / 15.0; double[] z = j < 4 ? shot(n, u, v, new double[]{-1, -1 / 3.0, 1 / 3.0, 1}[j], w, ax, ay, az) : shot(n, u, v, w, j == 4 ? -1 : 1, ax, ay, az); if (m == 0) o.moveTo(x + z[0] * r, y + z[1] * r); else o.lineTo(x + z[0] * r, y + z[1] * r); } s(map(15, 1), meet(new BasicStroke(1.9f, 1, 1).createStrokedShape(o), disc(x, y, r))); } }
        l(map(15, 1), 2, disc(x, y, r));
    }
    private static double[] shot(double[] n, double[] u, double[] v, double s, double w, double[] ax, double[] ay, double[] az) { double[] p = new double[3]; double m = 0; for (int i = 0; i < 3; i++) { p[i] = n[i] + u[i] * s + v[i] * w; m += p[i] * p[i]; } m = Math.sqrt(m); double a = 0, b = 0, c = 0; for (int i = 0; i < 3; i++) { a += p[i] / m * ax[i]; b += p[i] / m * ay[i]; c += p[i] / m * az[i]; } if (c < 0) { double z = Math.hypot(a, b); a = a / z * 1.02; b = b / z * 1.02; } return new double[]{a, b}; }
}
