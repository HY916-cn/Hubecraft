package rides.pack;

/** 材质：给出面上一个像素的颜色（ARGB）。 */
@FunctionalInterface
interface Mat {
    int at(P p);

    /** 像素所在位置：x,y,z 为长方体旋转前的坐标，X,Y,Z 为旋转后的模型坐标，f 为面编号，u 向右、v 向下（格），w×h 为面的尺寸，px 为一个像素的边长；plain 表示不画边线与颗粒（几片叠成的圆盘端面）。 */
    final class P {
        double x, y, z, X, Y, Z, u, v, w, h, px; int f, i, j, seed; boolean plain;
        double along(int axis) { return axis == 0 ? x : axis == 1 ? y : z; }
        /** 面的横向与纵向各对应哪个坐标轴。 */
        int uAxis() { return f < 2 ? 2 : 0; } int vAxis() { return f == 2 || f == 3 ? 2 : 1; }
        double edge() { return Math.min(Math.min(u, w - u), Math.min(v, h - v)); }
    }

    // ---------- 颜色与噪声 ----------
    static int rgb(int c) { return 0xff000000 | c; }
    static int mul(int c, double k) { return c & 0xff000000 | ch((c >> 16 & 255) * k) << 16 | ch((c >> 8 & 255) * k) << 8 | ch((c & 255) * k); }
    static int mix(int a, int b, double t) { int o = 0; for (int s = 0; s <= 24; s += 8) o |= ch((a >>> s & 255) * (1 - t) + (b >>> s & 255) * t) << s; return o; }
    static int ch(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int) (v + .5); }
    static double hash(int a, int b, int c) { int h = a * 374761393 + b * 668265263 + c * 1274126177; h = (h ^ h >>> 13) * 1274126177; h ^= h >>> 16; return (h & 0xffffff) / 16777216.0; }
    static double noise(double x, double y, int s) { int i = (int) Math.floor(x), j = (int) Math.floor(y); double f = x - i, g = y - j; f = f * f * (3 - 2 * f); g = g * g * (3 - 2 * g); return (hash(i, j, s) * (1 - f) + hash(i + 1, j, s) * f) * (1 - g) + (hash(i, j + 1, s) * (1 - f) + hash(i + 1, j + 1, s) * f) * g; }
    static double grain(P p) { return p.plain ? 1 : 1 + (hash(p.i, p.j, p.seed) - .5) * .05; }

    // ---------- 材质 ----------
    /** 漆面金属：上沿一道亮边、下沿一道暗边。 */
    static Mat paint(int c) { return p -> { double k = grain(p); if (!p.plain && Math.min(p.w, p.h) > p.px * 2.5) { if (p.v < p.px) k *= 1.07; else if (p.h - p.v < p.px) k *= .86; } return mul(rgb(c), k); }; }
    /** 不带亮暗边的纯色。 */
    static Mat flat(int c) { return p -> mul(rgb(c), grain(p)); }
    /** 自发光或玻璃一类不加颗粒的颜色，c 含透明度。 */
    static Mat raw(int c) { return p -> c; }
    /** 木板：纹理沿长边走，每块板宽 w。 */
    static Mat wood(int c, double w) { return wood(c, w, -1); }
    static Mat wood(int c, double w, int along) {
        return p -> {
            boolean au = along < 0 ? p.w >= p.h : p.uAxis() == along; double t = p.along(au ? p.uAxis() : p.vAxis()), q = p.along(au ? p.vAxis() : p.uAxis()); int b = (int) Math.floor(q / w + 1e-6); double f = q - b * w;
            double k = .92 + .16 * hash(b, 17, 3), g = noise(t * 1.6, q * 13, b); k *= g > .62 ? .90 : g < .25 ? 1.05 : 1; k *= 1 + (noise(t * 5, q * 16, b + 9) - .5) * .08;
            if (w > p.px * 2.5 && f < p.px) k *= .70; double cut = t + hash(b, 5, 1) * 3; if (w > .15 && Math.floorMod((int) Math.floor(cut / p.px), (int) Math.round(3 / p.px)) == 0) k *= .74; return mul(rgb(c), k);
        };
    }
    /** 铜皮屋面：沿 across 方向每隔 w 一道立缝，带雨痕。 */
    static Mat copper(int c, int c2, double w, int across) {
        return p -> { double q = p.along(across), t = across == 2 ? (p.f == 3 || p.f == 2 ? p.x : p.y) : p.z; double f = q / w - Math.floor(q / w); double n = noise(q * 3.1, t * 1.1, 7) * .6 + noise(q * 9, t * 3, 8) * .4; int o = mix(rgb(c), rgb(c2), Math.max(0, n - .35) * 1.3); double k = f * w < p.px ? 1.16 : f * w < 2 * p.px ? .84 : 1; return mul(o, k * grain(p)); };
    }
    /** 氧化铜绿：不分方向的斑驳。 */
    static Mat patina(int c, int c2) { return p -> p.plain ? rgb(c) : mul(mix(rgb(c), rgb(c2), Math.max(0, noise(p.X * 2.3 + p.Z, p.Y * 2.3 - p.Z, 11) - .35) * .9), grain(p)); }
    /** 镶板：底色加一圈细线。 */
    static Mat panel(int c, int line, double inset) { Mat q = paint(c); return p -> { double e = p.edge(); return e >= inset && e < inset + p.px ? mul(rgb(line), grain(p)) : q.at(p); }; }
    /** 沿 axis 方向的条纹。 */
    static Mat stripes(int a, int b, double w, int axis) { return p -> { double q = p.along(axis) / w; boolean k = Math.floorMod((int) Math.floor(q + 1e-6), 2) == 0; double fold = 1 - .08 * Math.abs(q - Math.floor(q) - .5) * 2; return mul(rgb(k ? a : b), fold * grain(p)); }; }
    /** 藤编：交错的横条与竖桩。 */
    static Mat wicker(int c) { return p -> { int i = (int) Math.floor(p.along(p.uAxis()) / p.px + 1e-3), j = (int) Math.floor(p.along(p.vAxis()) / p.px + 1e-3); boolean up = Math.floorMod(i / 2 + j, 2) == 0; double k = Math.floorMod(i, 4) == 0 ? .78 : up ? 1.08 : .92; k *= .94 + .12 * hash(i / 2, j, 4); return mul(rgb(c), k); }; }
    /** 玻璃：全透明，只留几道斜向反光。贴图只用全透明与不透明两种像素，各版本客户端显示一致。 */
    static Mat glass() { return p -> { double d = p.u + p.v, q = d / .62 - Math.floor(d / .62); int k = Math.floorMod((int) Math.floor(d / .62), 3); return p.edge() < p.px ? 0xffdfeef0 : q < p.px / .62 && k == 0 && hash((int) Math.floor((p.u - p.v) / .4), k, 2) > .45 ? 0xfff4fbfb : 0; }; }
    /** 只保留判定为真的像素。 */
    static Mat clip(Mat m, java.util.function.Predicate<P> keep) { return p -> keep.test(p) ? m.at(p) : 0; }
}
