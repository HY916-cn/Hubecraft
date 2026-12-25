package lobby;

import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;

/** 牌面绘制工具：放大 4 倍绘制后缩小；坐标单位为地图像素，128 像素为一格。材质以 8×8 像素为一个纹理点，与方块贴图的像素同大，牌子因此与周围方块合为一体。 */
final class Ink {
    static final int S = 4; final int w, h; final BufferedImage im; final Graphics2D g;
    Ink(int w, int h) { this.w = w; this.h = h; im = new BufferedImage(w * S, h * S, BufferedImage.TYPE_INT_ARGB); g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); g.scale(S, S); }
    /** 在已按 4 倍放大的底图上继续绘制。 */
    Ink(BufferedImage im) { this.im = im; w = im.getWidth() / S; h = im.getHeight() / S; g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); g.scale(S, S); }
    /** 缩回原尺寸，透明边缘按面积取舍。 */
    BufferedImage done() {
        g.dispose(); BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); int[] a = im.getRGB(0, 0, w * S, h * S, null, 0, w * S);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int A = 0, R = 0, G = 0, B = 0; for (int j = 0; j < S; j++) for (int i = 0; i < S; i++) { int c = a[(y * S + j) * w * S + x * S + i], k = c >>> 24; A += k; R += (c >> 16 & 255) * k; G += (c >> 8 & 255) * k; B += (c & 255) * k; } if (A > 0) o.setRGB(x, y, Math.min(255, A / (S * S)) << 24 | R / A << 16 | G / A << 8 | B / A); }
        return o;
    }

    // ---------- 颜色：取自地图调色板，量化后不变色 ----------
    /** 地图色 id 的第 k 档，0 最暗、3 最亮。 */
    static Color map(int id, int k) { int c = net.minecraft.world.level.material.MapColor.byId(id).col, m = new int[]{135, 180, 220, 255}[k]; return new Color((c >> 16 & 255) * m / 255, (c >> 8 & 255) * m / 255, (c & 255) * m / 255); }
    static Color[] tones(int... idk) { Color[] o = new Color[idk.length]; for (int i = 0; i < o.length; i++) o[i] = map(idk[i] / 10, idk[i] % 10); return o; }
    static final Color WHITE = map(8, 3), IVORY = map(14, 3), PEARL = map(14, 2), SAND = map(2, 3), NAVY = map(25, 0), COBALT = map(25, 2), TEAL = map(56, 3), PATINA = map(56, 1), BRASS = map(40, 3), RED = map(52, 3), INK = map(29, 3), PINE = map(7, 0), LEAF = map(7, 1), PINK = map(20, 3), ORANGE = map(15, 3), SKY = map(17, 3), AQUA = map(31, 3), BARK = map(48, 1), GRAPE = map(46, 1);
    static Color mix(Color a, Color b, double t) { return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t), (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t)); }

    // ---------- 文字 ----------
    static final FontRenderContext FRC = new FontRenderContext(null, true, true);
    /** 字形轮廓；track 为字间距，单位为像素。 */
    static Shape type(String font, String s, double px, double track) {
        Font f = new Font(font, Font.PLAIN, 1).deriveFont((float) px); Path2D o = new Path2D.Double(Path2D.WIND_NON_ZERO); double x = 0; for (int i = 0; i < s.length(); i++) { GlyphVector v = f.createGlyphVector(FRC, s.substring(i, i + 1)); o.append(AffineTransform.getTranslateInstance(x, 0).createTransformedShape(v.getOutline()), false); x += v.getGlyphMetrics(0).getAdvance() + track; } return o;
    }
    /** 把轮廓移到以 (x,y) 为中心；上下左右均按墨迹实际边界居中。 */
    static Shape at(Shape s, double x, double y) { Rectangle2D b = s.getBounds2D(); return AffineTransform.getTranslateInstance(x - b.getCenterX(), y - b.getCenterY()).createTransformedShape(s); }
    static Shape move(Shape s, double dx, double dy) { return AffineTransform.getTranslateInstance(dx, dy).createTransformedShape(s); }
    static Shape grow(Shape s, double d) { Area a = new Area(s); a.add(new Area(new BasicStroke((float) (2 * d), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(s))); return a; }

    Ink fill(Shape s, Paint p) { g.setPaint(p); g.fill(s); return this; }
    Ink line(Shape s, Paint p, double w) { g.setPaint(p); g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(s); return this; }
    /** 平涂字，可带描边。 */
    Ink flat(Shape s, Color c, Color rim, double d) { if (rim != null) line(s, rim, 2 * d); return fill(s, c); }
    /** 刻字：字口左上有阴影、右下有受光边，字内填色。 */
    Ink carve(Shape s, Color face, Color dark, Color light, double d) { fill(move(s, d * .8, d * .8), light); fill(s, dark); Shape c = g.getClip(); g.clip(s); fill(move(s, d, d), face); g.setClip(c); return this; }
    /** 立体字：右下有厚度。 */
    Ink raise(Shape s, Color face, Color side, double d) { for (double k = d; k > 0; k -= .5) fill(move(s, k, k), side); return fill(s, face); }
    /** 贴金字：深色底边，上半受光、下半为黄铜色，字口左上有一道亮边。 */
    Ink gilt(Shape s, Color rim, double d) { Rectangle2D b = s.getBounds2D(); double m = b.getY() + b.getHeight() * .52; line(move(s, d * .5, d * .8), rim, 2 * d); line(s, rim, 2 * d); fill(s, map(40, 3)); fill(meet(s, new Rectangle2D.Double(b.getX(), b.getY(), b.getWidth(), m - b.getY())), map(2, 2)); return fill(cut(s, move(s, 2, 2.4)), SAND).fill(meet(s, new Rectangle2D.Double(b.getX(), b.getY(), b.getWidth(), (m - b.getY()) * .55)), SAND); }

    // ---------- 外形 ----------
    static Shape rr(double x0, double y0, double x1, double y1, double r) { return new RoundRectangle2D.Double(x0, y0, x1 - x0, y1 - y0, 2 * r, 2 * r); }
    static Shape disc(double x, double y, double r) { return new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r); }
    static Shape poly(double... p) { Path2D o = new Path2D.Double(); for (int i = 0; i < p.length; i += 2) if (i == 0) o.moveTo(p[0], p[1]); else o.lineTo(p[i], p[i + 1]); o.closePath(); return o; }
    static Area cut(Shape a, Shape... b) { Area o = new Area(a); for (Shape s : b) o.subtract(new Area(s)); return o; }
    static Area join(Shape... b) { Area o = new Area(); for (Shape s : b) o.add(new Area(s)); return o; }
    static Area meet(Shape a, Shape b) { Area o = new Area(a); o.intersect(new Area(b)); return o; }
    /** 整体内收 d。 */
    static Area inset(Shape s, double d) { return cut(s, new BasicStroke((float) (2 * d), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(s)); }
    /** 四角内凹的铭牌形。 */
    static Shape plaque(double x0, double y0, double x1, double y1, double r) { return cut(new Rectangle2D.Double(x0, y0, x1 - x0, y1 - y0), disc(x0, y0, r), disc(x1, y0, r), disc(x0, y1, r), disc(x1, y1, r)); }
    /** 箭头板：side 为 -1 朝左、1 朝右、0 为平头；t 为箭尖长。尾端为内凹的燕尾缺口，k 为缺口深。 */
    static Shape arrow(double x0, double y0, double x1, double y1, int side, double t, double k) { double m = (y0 + y1) / 2; return side > 0 ? poly(x0, y0, x1 - t, y0, x1, m, x1 - t, y1, x0, y1, x0 + k, m) : side < 0 ? poly(x1, y0, x0 + t, y0, x0, m, x0 + t, y1, x1, y1, x1 - k, m) : poly(x0, y0, x1, y0, x1, y1, x0, y1); }
    /** 倒圆角。 */
    static Shape soft(Shape s, double r) { return grow(inset(s, r), r); }

    // ---------- 材质 ----------
    static double rnd(int x, int y, int seed) { return G.rnd(x, y, seed, 77); }
    /** 木板：横纹，自上而下每 row 个纹理点为一条木板；tone 由暗到亮四档。 */
    Ink wood(Shape s, Color[] tone, int row, int seed) {
        Rectangle2D b = s.getBounds2D(); Shape c = g.getClip(); g.clip(s); int x0 = (int) Math.floor(b.getX() / 8), x1 = (int) Math.ceil(b.getMaxX() / 8), y0 = (int) Math.floor(b.getY() / 8), y1 = (int) Math.ceil(b.getMaxY() / 8);
        for (int y = y0; y < y1; y++) { int k = Math.floorMod(y - y0, row), at = y * 31 + seed; for (int x = x0; x < x1; ) { int len = 2 + (int) (rnd(x, at, seed) * 6); double v = rnd(x + 7, at, seed + 3); int t = k == row - 1 ? 0 : k == 0 ? (v < .7 ? 3 : 2) : v < .16 ? 1 : v < .80 ? 2 : 3; g.setPaint(tone[t]); g.fill(new Rectangle2D.Double(x * 8, y * 8, Math.min(len, x1 - x) * 8, 8)); x += len; } }
        g.setClip(c); return this;
    }
    /** 白釉瓷砖：n 像素一块，砖缝浅灰，釉面左上有高光。 */
    Ink tile(Shape s, int n, int seed) {
        Rectangle2D b = s.getBounds2D(); Shape c = g.getClip(); g.clip(s); fill(s, map(3, 2)); double x0 = b.getX(), y0 = b.getY(); for (int j = 0; y0 + j * n < b.getMaxY(); j++) for (int i = 0; x0 + i * n < b.getMaxX(); i++) { double x = x0 + i * n, y = y0 + j * n; fill(rr(x + 1, y + 1, x + n - 1, y + n - 1, 3), rnd(i, j, seed) < .18 ? PEARL : IVORY); fill(new Rectangle2D.Double(x + 5, y + 4, 10, 3), WHITE); } g.setClip(c); return this;
    }
    /** 沿路径绕一圈麻绳。 */
    Ink rope(Shape path, double w) {
        line(path, map(48, 2), w + 3); line(path, map(13, 3), w); PathIterator it = new FlatteningPathIterator(path.getPathIterator(null), .3); double[] q = new double[6]; double px = 0, py = 0, sx = 0, sy = 0, left = 0, step = w * .95; g.setStroke(new BasicStroke((float) (w * .24), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (; !it.isDone(); it.next()) { int k = it.currentSegment(q); if (k == PathIterator.SEG_MOVETO) { px = sx = q[0]; py = sy = q[1]; continue; } double ex = k == PathIterator.SEG_CLOSE ? sx : q[0], ey = k == PathIterator.SEG_CLOSE ? sy : q[1], l = Math.hypot(ex - px, ey - py); if (l < 1e-6) continue; double ux = (ex - px) / l, uy = (ey - py) / l; for (double d = left; d < l; d += step) { double x = px + ux * d, y = py + uy * d, a = w * .42; g.setPaint(map(2, 2)); g.draw(new Line2D.Double(x - ux * a * .7 - uy * a, y - uy * a * .7 + ux * a, x + ux * a * .7 + uy * a, y + uy * a * .7 - ux * a)); left = d + step - l; } if (left < 0) left = 0; px = ex; py = ey; }
        return this;
    }
    /** 救生圈：外半径 r、圈宽 t。 */
    Ink buoy(double x, double y, double r, double t) {
        Area ring = cut(disc(x, y, r), disc(x, y, r - t)); fill(ring, IVORY); for (int i = 0; i < 4; i++) { double a = 45 + 90 * i; Shape band = new Arc2D.Double(x - r - 4, y - r - 4, 2 * r + 8, 2 * r + 8, a - 17, 34, Arc2D.PIE); fill(meet(ring, band), RED); } line(disc(x, y, r - 1), NAVY, 2.4); line(disc(x, y, r - t), NAVY, 2.4); return this;
    }
    /** 钉帽。 */
    Ink nail(double x, double y, double r, Color dark, Color lit) { fill(disc(x, y, r), dark); return fill(disc(x - r * .25, y - r * .25, r * .5), lit); }
}
