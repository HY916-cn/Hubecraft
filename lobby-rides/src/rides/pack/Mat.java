package rides.pack;

import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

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
    }

    // ---------- 颜色与噪声 ----------
    static int rgb(int c) { return 0xff000000 | c; }
    static int mul(int c, double k) { return c & 0xff000000 | ch((c >> 16 & 255) * k) << 16 | ch((c >> 8 & 255) * k) << 8 | ch((c & 255) * k); }
    static int mix(int a, int b, double t) { int o = 0; for (int s = 0; s <= 24; s += 8) o |= ch((a >>> s & 255) * (1 - t) + (b >>> s & 255) * t) << s; return o; }
    static int ch(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int) (v + .5); }
    static double hash(int a, int b, int c) { int h = a * 374761393 + b * 668265263 + c * 1274126177; h = (h ^ h >>> 13) * 1274126177; h ^= h >>> 16; return (h & 0xffffff) / 16777216.0; }
    static double noise(double x, double y, int s) { int i = (int) Math.floor(x), j = (int) Math.floor(y); double f = x - i, g = y - j; f = f * f * (3 - 2 * f); g = g * g * (3 - 2 * g); return (hash(i, j, s) * (1 - f) + hash(i + 1, j, s) * f) * (1 - g) + (hash(i, j + 1, s) * (1 - f) + hash(i + 1, j + 1, s) * f) * g; }
    static double grain(P p) { return p.plain ? 1 : 1 - hash(p.i, p.j, p.seed) * .035; }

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
    /** 只保留判定为真的像素。 */
    static Mat clip(Mat m, java.util.function.Predicate<P> keep) { return p -> keep.test(p) ? m.at(p) : 0; }
    /** 圆章：导视图标铺满整个面，圆外透空，外沿将近两个像素取图标的描边色，近看远看都连成一圈。 */
    static Mat badge(String name) { BufferedImage im = icon(name); int line = 0xff000000 | im.getRGB(im.getWidth() - 3, im.getHeight() / 2); return p -> { double x = p.u / p.w, y = p.v / p.h, s = p.px / p.w, r = Math.hypot(x - .5, y - .5); return r > .5 ? 0 : mix(0xff000000 | area(im, x, y, s), line, Math.max(0, Math.min(1, (r - .5) / s + 2.3))); }; }

    // ---------- 导视图标 ----------
    static BufferedImage icon(String name) { try (InputStream in = Mat.class.getResourceAsStream("/icons/" + name + ".png")) { return ImageIO.read(in); } catch (IOException e) { throw new UncheckedIOException(e); } }
    /** 图标上以 (x,y) 为中心、边长 s 的一小块的平均颜色，坐标与边长都以图标的边长为 1。 */
    static int area(BufferedImage im, double x, double y, double s) {
        int n = im.getWidth(), x0 = (int) Math.max(0, (x - s / 2) * n), x1 = (int) Math.min(n, Math.ceil((x + s / 2) * n)), y0 = (int) Math.max(0, (y - s / 2) * n), y1 = (int) Math.min(n, Math.ceil((y + s / 2) * n)); double a = 0, r = 0, g = 0, b = 0;
        for (int j = y0; j < y1; j++) for (int i = x0; i < x1; i++) { int c = im.getRGB(i, j), k = c >>> 24; a += k; r += (c >> 16 & 255) * k; g += (c >> 8 & 255) * k; b += (c & 255) * k; }
        return a == 0 ? 0 : ch(a / ((x1 - x0) * (y1 - y0))) << 24 | ch(r / a) << 16 | ch(g / a) << 8 | ch(b / a);
    }
}
