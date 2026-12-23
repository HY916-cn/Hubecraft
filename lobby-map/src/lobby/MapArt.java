package lobby;

import net.minecraft.world.level.material.MapColor;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** 海岛地图：以成图俯视渲染为底，套上与导视牌相同的蓝底白边外框，写上地名、环岛铁路与“你在这里”，转换为地图配色后切成 128×128 的地图数据，编号 0~11，四列三行。 */
public final class MapArt {
    /** 按地图编号存放的颜色数据。 */
    public static final Map<Integer, byte[]> MAPS = new TreeMap<>();
    public static boolean winter = false;
    static final int W = 512, H = 384, MX = 20, MY = 72, MW = 472, MH = 292; static final double K = .615, CX = 0, CZ = 2; // 牌面尺寸、图框位置与尺寸、每格像素、画面中心
    static double px(double x) { return MX + MW / 2.0 + (x - CX) * K; } static double pz(double z) { return MY + MH / 2.0 + (z - CZ) * K; }

    static void make(Render r, String preview) throws Exception {
        BufferedImage base = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB), top = down(r.ortho(CX, 100, CZ, 180, 90, MW / K, MW * 3, MH * 3), 3); base.createGraphics().drawImage(winter ? calm(top) : top, MX, MY, null); int[][] q = quant(guide(base), base); cut(q, 0); Board.paint(); if (preview.isEmpty()) return;
        BufferedImage o = new BufferedImage(W * 2, H * 2, BufferedImage.TYPE_INT_RGB); Graphics2D g = o.createGraphics(); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR); g.drawImage(show(q), 0, 0, W * 2, H * 2, null); g.dispose(); Render.save(o, preview);
    }
    /** 冬日版底图：抹平碎雪与浮冰，整体压暗偏蓝，使白字与白线清楚。 */
    static BufferedImage calm(BufferedImage s) { int w = s.getWidth(), h = s.getHeight(); BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { double[] c = new double[3]; int n = 0; for (int j = Math.max(0, y - 1); j <= Math.min(h - 1, y + 1); j++) for (int i = Math.max(0, x - 1); i <= Math.min(w - 1, x + 1); i++, n++) { int q = s.getRGB(i, j); for (int k = 0; k < 3; k++) c[k] += q >> 16 - 8 * k & 255; } int v = 0; for (int k = 0; k < 3; k++) v = v << 8 | (int) (c[k] / n * .74 + new int[]{20, 38, 62}[k]); o.setRGB(x, y, v); } return o; }
    static BufferedImage down(BufferedImage s, int f) { int w = s.getWidth() / f, h = s.getHeight() / f; BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int R = 0, G = 0, B = 0; for (int j = 0; j < f; j++) for (int i = 0; i < f; i++) { int c = s.getRGB(x * f + i, y * f + j); R += c >> 16 & 255; G += c >> 8 & 255; B += c & 255; } int n = f * f; o.setRGB(x, y, R / n << 16 | G / n << 8 | B / n); } return o; }

    // ---------- 地图配色 ----------
    static int[] PAL; static double[][] LAB;
    static void palette() { if (PAL != null) return; PAL = new int[256]; LAB = new double[256][]; for (int id = 1; id < 64; id++) { MapColor m = MapColor.byId(id); if (m == MapColor.NONE || m.id != id) continue; int[] k = {180, 220, 255, 135}; for (int s = 0; s < 4; s++) { int c = m.col, R = (c >> 16 & 255) * k[s] / 255, G = (c >> 8 & 255) * k[s] / 255, B = (c & 255) * k[s] / 255; PAL[id * 4 + s] = R << 16 | G << 8 | B; LAB[id * 4 + s] = lab(R, G, B); } } }
    static double lin(double v) { v /= 255; return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); }
    static double[] lab(double R, double G, double B) { double r = lin(R), g = lin(G), b = lin(B), l = Math.cbrt(.4122214708 * r + .5363325363 * g + .0514459929 * b), m = Math.cbrt(.2119034982 * r + .6806995451 * g + .1073969566 * b), s = Math.cbrt(.0883024619 * r + .2817188376 * g + .6299787005 * b); return new double[]{.2104542553 * l + .793617785 * m - .0040720468 * s, 1.9779984951 * l - 2.428592205 * m + .4505937099 * s, .0259040371 * l + .7827717662 * m - .808675766 * s}; }
    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
    /** 转为调色板编号，透明处为 0；底图区域做轻微有序抖动，文字与线条不抖动。 */
    static int[][] quant(BufferedImage im, BufferedImage base) {
        palette(); int w = im.getWidth(), h = im.getHeight(); int[][] o = new int[h][w]; Map<Integer, Integer> cache = new HashMap<>(); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int c = im.getRGB(x, y); if (c >>> 24 < 128) continue; c &= 0xffffff; if (base != null && (base.getRGB(x, y) & 0xffffff) == c) { int d = (BAYER[(y & 3) * 4 + (x & 3)] - 8) * 9 / 8; c = cl((c >> 16 & 255) + d) << 16 | cl((c >> 8 & 255) + d) << 8 | cl((c & 255) + d); } o[y][x] = cache.computeIfAbsent(c, q -> { double[] l = lab(q >> 16 & 255, q >> 8 & 255, q & 255); int best = 4; double bd = 1e9; for (int i = 4; i < 256; i++) if (LAB[i] != null) { double a = l[0] - LAB[i][0], b = l[1] - LAB[i][1], e = l[2] - LAB[i][2], d = a * a + 2.2 * (b * b + e * e); if (d < bd) { bd = d; best = i; } } return best; }); } return o;
    }
    static int cl(int v) { return Math.max(0, Math.min(255, v)); }
    static BufferedImage show(int[][] q) { BufferedImage o = new BufferedImage(q[0].length, q.length, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < q.length; y++) for (int x = 0; x < q[0].length; x++) o.setRGB(x, y, PAL[q[y][x]]); return o; }
    static void cut(int[][] q, int id) { for (int j = 0; j < q.length / 128; j++) for (int i = 0; i < q[0].length / 128; i++) { byte[] b = new byte[16384]; for (int y = 0; y < 128; y++) for (int x = 0; x < 128; x++) b[y * 128 + x] = (byte) q[j * 128 + y][i * 128 + x]; MAPS.put(id++, b); } }

    // ---------- 绘制 ----------
    static Font font(int size, boolean bold) { return new Font("PingFang SC", bold ? Font.BOLD : Font.PLAIN, size); }
    static Graphics2D pen(BufferedImage im) { Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); return g; }
    static final Color INK = new Color(18, 32, 52);
    /** 地名：白字描深色边，锚点为中心。 */
    static void name(Graphics2D g, String s, double x, double y) { Shape o = Board.outline(s, 21); Shape t = AffineTransform.getTranslateInstance(x - o.getBounds2D().getCenterX(), y - Board.outline("国", 21).getBounds2D().getCenterY()).createTransformedShape(o); g.setColor(INK); g.setStroke(new BasicStroke(4.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(t); g.setColor(Color.WHITE); g.fill(t); }
    /** 出生点红星。 */
    static void here(Graphics2D g, double x, double y, double r) { Path2D p = new Path2D.Double(); for (int i = 0; i < 10; i++) { double a = Math.PI * i / 5 - Math.PI / 2, d = i % 2 == 0 ? r : r * .45; if (i == 0) p.moveTo(x + Math.cos(a) * d, y + Math.sin(a) * d); else p.lineTo(x + Math.cos(a) * d, y + Math.sin(a) * d); } p.closePath(); g.setColor(Color.WHITE); g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(p); g.setColor(Board.RED); g.fill(p); }
    /** 地名与导视牌用字一致：文字与世界坐标。 */
    static BufferedImage guide(BufferedImage base) {
        Object[][] l = {{"主楼", -14, -104}, {"集市小镇", 98, 28}, {"港湾", 132, 128}, {"灯塔", 236, 172}, {"节庆草坪", 110, -72}, {"山坡街", 198, -14}, {"热气球", 200, -120}, {"瀑布跑酷", -104, -172}, {"森林", -132, -52}, {"海湾酒店", -170, 132}, {"沙滩", -18, 147}, {"你在这里", -80, 4}};
        BufferedImage o = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB); Graphics2D g = pen(o); Board.panel(g, Board.rect(0, 0, W, H)); double cy = 42, w = Board.outline("海岛地图", 40).getBounds2D().getWidth(), x = (W - w - 54) / 2; g.fill(new RoundRectangle2D.Double(x, cy - 20, 40, 40, 10, 10)); Board.text(g, "海岛地图", x + 54 + w / 2, cy, 40); g.setColor(Board.BLUE); g.fill(new Ellipse2D.Double(x + 16, cy - 14, 8, 8)); g.fill(new Rectangle2D.Double(x + 16, cy - 3, 8, 17));
        Shape box = new RoundRectangle2D.Double(MX, MY, MW, MH, 14, 14); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF); g.setClip(box); g.drawImage(base, 0, 0, null); g.setClip(null); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(Color.WHITE); g.setStroke(new BasicStroke(3)); g.draw(box);
        Spline s = Plan.rail(); Path2D p = new Path2D.Double(); for (int i = 0; i < s.n; i += 4) { if (i == 0) p.moveTo(px(s.x[i]), pz(s.z[i])); else p.lineTo(px(s.x[i]), pz(s.z[i])); } p.closePath(); g.setStroke(new BasicStroke(4.4f)); g.setColor(INK); g.draw(p); g.setStroke(new BasicStroke(2.2f)); g.setColor(Color.WHITE); g.draw(p); for (Object[] q : Board.STATION) Board.dot(g, px((int) q[1]), pz((int) q[2]), 5, INK);
        for (Object[] q : l) name(g, Board.RENAMED.getOrDefault((String) q[0], (String) q[0]), px((int) q[1]), pz((int) q[2])); here(g, px(0), pz(4), 9); g.dispose(); return o;
    }
}
