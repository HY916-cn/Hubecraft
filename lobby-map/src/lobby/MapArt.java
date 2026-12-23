package lobby;

import net.minecraft.world.level.material.MapColor;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** 导览地图画：以成图俯视渲染为底，叠加路线与文字，转换为地图配色后切成 128×128 的地图数据。0~5 海岛导览图，6~11 交通与玩法，12 环线简图。 */
public final class MapArt {
    /** 按地图编号存放的颜色数据。 */
    public static final Map<Integer, byte[]> MAPS = new TreeMap<>();
    /** 冬日版标注。 */
    public static boolean winter = false;
    static final int W = 384, H = 256; static final double K = .545, CX = 52, CZ = -30; // 每格像素与画面中心
    static double px(double x) { return W / 2.0 + (x - CX) * K; } static double pz(double z) { return H / 2.0 + (z - CZ) * K; }

    static void make(Render r, String preview) throws Exception {
        BufferedImage hi = r.ortho(CX, 100, CZ, 180, 90, W / K, W * 3, H * 3), base = down(hi, 3); int lim = (int) px(G.X1 - 1); for (int y = 0; y < H; y++) for (int x = lim; x < W; x++) base.setRGB(x, y, base.getRGB(2 * lim - x - 1, y)); BufferedImage a = guide(base), b = travel(base), c = loop(); int[][] qa = quant(a, base), qb = quant(b, base), qc = quant(c, null); cut(qa, 0); cut(qb, 6); cut(qc, 12); if (preview.isEmpty()) return;
        BufferedImage o = new BufferedImage(W * 2 + 20, H * 2 + 20 + 256, BufferedImage.TYPE_INT_RGB); Graphics2D g = o.createGraphics(); g.drawImage(show(qa), 0, 0, W * 2, H * 2, null); g.dispose(); o = new BufferedImage(W * 4 + 20, H * 2 + 276, BufferedImage.TYPE_INT_RGB); g = o.createGraphics(); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR); g.drawImage(show(qa), 0, 0, W * 2, H * 2, null); g.drawImage(show(qb), W * 2 + 20, 0, W * 2, H * 2, null); g.drawImage(show(qc), 0, H * 2 + 20, 256, 256, null); g.dispose(); Render.save(o, preview);
    }
    static BufferedImage down(BufferedImage s, int f) { int w = s.getWidth() / f, h = s.getHeight() / f; BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int R = 0, G = 0, B = 0; for (int j = 0; j < f; j++) for (int i = 0; i < f; i++) { int c = s.getRGB(x * f + i, y * f + j); R += c >> 16 & 255; G += c >> 8 & 255; B += c & 255; } int n = f * f; o.setRGB(x, y, R / n << 16 | G / n << 8 | B / n); } return o; }

    // ---------- 地图配色 ----------
    static int[] PAL; static double[][] LAB;
    static void palette() { if (PAL != null) return; PAL = new int[256]; LAB = new double[256][]; for (int id = 1; id < 64; id++) { MapColor m = MapColor.byId(id); if (m == MapColor.NONE || m.id != id) continue; int[] k = {180, 220, 255, 135}; for (int s = 0; s < 4; s++) { int c = m.col, R = (c >> 16 & 255) * k[s] / 255, G = (c >> 8 & 255) * k[s] / 255, B = (c & 255) * k[s] / 255; PAL[id * 4 + s] = R << 16 | G << 8 | B; LAB[id * 4 + s] = lab(R, G, B); } } }
    static double lin(double v) { v /= 255; return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); }
    static double[] lab(double R, double G, double B) { double r = lin(R), g = lin(G), b = lin(B), l = Math.cbrt(.4122214708 * r + .5363325363 * g + .0514459929 * b), m = Math.cbrt(.2119034982 * r + .6806995451 * g + .1073969566 * b), s = Math.cbrt(.0883024619 * r + .2817188376 * g + .6299787005 * b); return new double[]{.2104542553 * l + .793617785 * m - .0040720468 * s, 1.9779984951 * l - 2.428592205 * m + .4505937099 * s, .0259040371 * l + .7827717662 * m - .808675766 * s}; }
    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
    /** 转为调色板编号；底图区域做轻微有序抖动，文字与线条不抖动。 */
    static int[][] quant(BufferedImage im, BufferedImage base) {
        palette(); int w = im.getWidth(), h = im.getHeight(); int[][] o = new int[h][w]; Map<Integer, Integer> cache = new HashMap<>(); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int c = im.getRGB(x, y) & 0xffffff; if (base != null && (base.getRGB(x, y) & 0xffffff) == c) { int d = (BAYER[(y & 3) * 4 + (x & 3)] - 8) * 9 / 8; c = cl((c >> 16 & 255) + d) << 16 | cl((c >> 8 & 255) + d) << 8 | cl((c & 255) + d); } o[y][x] = cache.computeIfAbsent(c, q -> { double[] l = lab(q >> 16 & 255, q >> 8 & 255, q & 255); int best = 4; double bd = 1e9; for (int i = 4; i < 256; i++) if (LAB[i] != null) { double a = l[0] - LAB[i][0], b = l[1] - LAB[i][1], e = l[2] - LAB[i][2], d = a * a + 2.2 * (b * b + e * e); if (d < bd) { bd = d; best = i; } } return best; }); } return o;
    }
    static int cl(int v) { return Math.max(0, Math.min(255, v)); }
    static BufferedImage show(int[][] q) { BufferedImage o = new BufferedImage(q[0].length, q.length, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < q.length; y++) for (int x = 0; x < q[0].length; x++) o.setRGB(x, y, PAL[q[y][x]]); return o; }
    static void cut(int[][] q, int id) { for (int j = 0; j < q.length / 128; j++) for (int i = 0; i < q[0].length / 128; i++) { byte[] b = new byte[16384]; for (int y = 0; y < 128; y++) for (int x = 0; x < 128; x++) b[y * 128 + x] = (byte) q[j * 128 + y][i * 128 + x]; MAPS.put(id++, b); } }

    // ---------- 绘制 ----------
    static Font font(int size, boolean bold) { return new Font("PingFang SC", bold ? Font.BOLD : Font.PLAIN, size); }
    static Graphics2D pen(BufferedImage im) { Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); return g; }
    static BufferedImage copy(BufferedImage b) { BufferedImage o = new BufferedImage(b.getWidth(), b.getHeight(), BufferedImage.TYPE_INT_RGB); o.createGraphics().drawImage(b, 0, 0, null); return o; }
    static final Color INK = new Color(24, 26, 30), PAPER = new Color(247, 243, 230), GOLD = new Color(250, 200, 40);
    /** 描边文字，锚点为中心。 */
    static void text(Graphics2D g, String s, double x, double y, int size, Color c) { Font f = font(size, true); FontMetrics m = g.getFontMetrics(f); Shape sh = f.createGlyphVector(g.getFontRenderContext(), s).getOutline((float) (x - m.stringWidth(s) / 2.0), (float) (y + size * .36)); g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.setColor(INK); g.draw(sh); g.setColor(c); g.fill(sh); }
    static void plain(Graphics2D g, String s, double x, double y, int size, boolean bold, Color c) { g.setFont(font(size, bold)); g.setColor(c); g.drawString(s, (float) x, (float) (y + size * .36)); }
    static void path(Graphics2D g, Spline s, Color c, float w, float edge, float[] dash) { Path2D p = new Path2D.Double(); for (int k = 0; k < s.n; k += 3) if (k == 0) p.moveTo(px(s.x[k]), pz(s.z[k])); else p.lineTo(px(s.x[k]), pz(s.z[k])); if (s.closed) p.closePath(); g.setStroke(new BasicStroke(w + edge, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.setColor(INK); if (edge > 0) g.draw(p); g.setStroke(dash == null ? new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND) : new BasicStroke(w, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, dash, 0)); g.setColor(c); g.draw(p); }
    static void dot(Graphics2D g, double x, double y, double r, Color fill, Color rim) { g.setColor(INK); g.fill(new Ellipse2D.Double(x - r - 1, y - r - 1, 2 * r + 2, 2 * r + 2)); g.setColor(rim); g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r)); g.setColor(fill); g.fill(new Ellipse2D.Double(x - r + 1.4, y - r + 1.4, 2 * r - 2.8, 2 * r - 2.8)); }
    static void panel(Graphics2D g, int x, int y, int w, int h) { g.setColor(INK); g.fill(new RoundRectangle2D.Double(x - 1, y - 1, w + 2, h + 2, 9, 9)); g.setColor(PAPER); g.fill(new RoundRectangle2D.Double(x, y, w, h, 8, 8)); }
    static void here(Graphics2D g) { double x = px(0), y = pz(4); Path2D p = new Path2D.Double(); for (int i = 0; i < 10; i++) { double a = Math.PI * i / 5 - Math.PI / 2, r = i % 2 == 0 ? 7.5 : 3.4; if (i == 0) p.moveTo(x + Math.cos(a) * r, y + Math.sin(a) * r); else p.lineTo(x + Math.cos(a) * r, y + Math.sin(a) * r); } p.closePath(); g.setColor(INK); g.setStroke(new BasicStroke(3)); g.draw(p); g.setColor(new Color(235, 40, 40)); g.fill(p); }
    static final Map<String, Color> LINE = Map.of("market", new Color(240, 130, 30), "upper", new Color(240, 215, 60), "west", new Color(130, 215, 40), "westS", new Color(130, 215, 40), "river", new Color(30, 160, 170), "promenade", new Color(80, 190, 240), "garden", new Color(240, 120, 175), "hill", new Color(215, 60, 50), "camp", new Color(130, 215, 40), "alley", new Color(240, 130, 30));

    static BufferedImage guide(BufferedImage base) {
        BufferedImage o = copy(base); Graphics2D g = pen(o); for (Plan.Road r : Plan.ROADS) path(g, r.sp, LINE.getOrDefault(r.id, new Color(235, 235, 235)), 2.4f, 1.8f, null);
        path(g, new Spline(new double[][]{{0, 4}, {0, 60}, {0, 116}}, false), LINE.get("promenade"), 2.4f, 1.8f, null); path(g, new Spline(new double[][]{{0, 4}, {20, 4}, {36, 8}}, false), LINE.get("market"), 2.4f, 1.8f, null); path(g, new Spline(new double[][]{{0, 4}, {-20, 4}, {-36, 8}}, false), LINE.get("west"), 2.4f, 1.8f, null); path(g, new Spline(new double[][]{{0, 4}, {0, -46}}, false), GOLD, 2.4f, 1.8f, null);
        Object[][] l = {{"主楼", 0, -84, 15}, {"集市小镇", 84, 6, 14}, {"港湾", 124, 128, 14}, {"灯塔", 208, 172, 13}, {"节庆草坪", 100, -78, 13}, {"后山花园", 8, -152, 12}, {"瀑布跑酷", -104, -172, 13}, {"温室", -108, -92, 12}, {"迷宫", -120, -58, 13}, {"营地", -208, -28, 12}, {"射箭场", -198, 42, 13}, {"风车", -178, 86, 12}, {"酒店", -154, 130, 13}, {"沙滩", -22, 138, 14}, {"热气球", 190, -122, 13}, {"山坡上街", 166, 26, 12}, {"出生点", 0, 26, 12}};
        if (winter) { l[4][0] = "冬日市集"; l[13][0] = "冰雪城堡"; l[13][1] = -40; l[13][2] = 166; } for (Object[] q : l) text(g, (String) q[0], px(((Number) q[1]).doubleValue()), pz(((Number) q[2]).doubleValue()), (int) q[3], Color.WHITE); here(g);
        panel(g, 306, 8, 72, 118); plain(g, "跟着彩线走", 311, 19, 12, true, INK); String[][] k = {{"market", "集市小镇"}, {"west", "河谷森林"}, {"promenade", "沙滩海滨"}, {"upper", "山坡上街"}, {"garden", "后山花园"}, {"hill", "热气球"}}; for (int i = 0; i < k.length; i++) { g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.setColor(INK); g.draw(new Line2D.Double(313, 36 + i * 15, 322, 36 + i * 15)); g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.setColor(LINE.get(k[i][0])); g.draw(new Line2D.Double(313, 36 + i * 15, 322, 36 + i * 15)); plain(g, k[i][1], 328, 36 + i * 15, 11, true, INK); } compass(g, 362, 236); g.dispose(); return o;
    }
    static void compass(Graphics2D g, int x, int y) { panel(g, x - 11, y - 13, 22, 26); Path2D p = new Path2D.Double(); p.moveTo(x, y - 1); p.lineTo(x - 5, y + 10); p.lineTo(x, y + 7); p.lineTo(x + 5, y + 10); p.closePath(); g.setColor(new Color(215, 40, 40)); g.fill(p); plain(g, "北", x - 5, y - 6, 10, true, INK); }
    static final Color RAILC = new Color(250, 250, 250), STA = new Color(215, 40, 40);
    static BufferedImage travel(BufferedImage base) {
        BufferedImage o = copy(base); Graphics2D g = pen(o); g.setColor(new Color(10, 30, 45, 70)); g.fillRect(0, 0, W, H); path(g, Plan.rail(), STA, 4f, 2f, null); path(g, Plan.rail(), RAILC, 1.2f, 0, new float[]{4, 4}); path(g, new Spline(BALLOON, false), GOLD, 2.2f, 1.6f, new float[]{5, 3});
        for (Plan.Station s : Plan.STATIONS) dot(g, px(s.x()), pz(s.z()), 5, STA, Color.WHITE); double[][] off = {{-14, 13}, {24, 3}, {26, 6}, {4, -13}, {-24, 0}, {-22, -11}}; for (int i = 0; i < 6; i++) { Plan.Station s = Plan.STATIONS[i]; text(g, s.name().replace("中央广场站", "中央站"), px(s.x()) + off[i][0], pz(s.z()) + off[i][1], 12, Color.WHITE); }
        Object[][] l = {{"起飞", 188, -140}, {"降落", -214, 160}, {"跑酷", -104, -176}, {"迷宫", -112, -66}, {"射箭", -200, 44}, {"跳水", 212, 176}, {"划船", 146, 140}, {"排球", -48, 140}, {"摩天轮", 6, 152}, {"游戏厅", 96, 74}}; if (winter) { l[6] = new Object[]{"冰船", 122, 182}; l[7] = new Object[]{"溜冰", -40, 88}; l = Arrays.copyOf(l, 12); l[10] = new Object[]{"雪橇", 134, -128}; l[11] = new Object[]{"雪球", 62, 98}; } for (Object[] q : l) { double x = px(((Number) q[1]).doubleValue()), y = pz(((Number) q[2]).doubleValue()); text(g, (String) q[0], x, y, 12, new Color(255, 226, 90)); } here(g);
        panel(g, 306, 8, 72, 74); plain(g, "环岛列车", 328, 19, 11, true, INK); plain(g, "热气球", 328, 35, 11, true, INK); plain(g, "车站", 328, 51, 11, true, INK); plain(g, "你在这里", 328, 67, 11, true, INK); g.setStroke(new BasicStroke(4)); g.setColor(STA); g.draw(new Line2D.Double(311, 19, 323, 19)); g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[]{4, 2}, 0)); g.setColor(new Color(200, 150, 0)); g.draw(new Line2D.Double(311, 35, 324, 35)); dot(g, 317, 51, 4.4, STA, Color.WHITE); g.setColor(STA); g.fill(new Ellipse2D.Double(313, 63, 8, 8)); compass(g, 362, 236); g.dispose(); return o;
    }
    /** 热气球建议航线（起点 → 主楼 → 海湾 → 终点），与说明文档一致。 */
    public static double[][] BALLOON = {{188, -118}, {120, -60}, {62, 10}, {10, 110}, {-90, 172}, {-172, 176}, {-206, 142}};
    /** 站内环线简图。 */
    static BufferedImage loop() {
        BufferedImage o = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB); Graphics2D g = pen(o); g.setColor(PAPER); g.fillRect(0, 0, 128, 128); g.setColor(STA); g.fillRect(0, 0, 128, 17); plain(g, "环岛列车 · 逆时针", 12, 8.5, 12, true, Color.WHITE); g.setStroke(new BasicStroke(4)); g.setColor(STA); g.draw(new RoundRectangle2D.Double(26, 34, 76, 76, 40, 40)); double[][] p = {{64, 110}, {102, 92}, {102, 52}, {64, 34}, {26, 52}, {26, 92}}, q = {{0, 11}, {-19, 0}, {-19, 0}, {0, -10}, {19, 0}, {19, 0}}; String[] n = {"中央广场", "港湾", "山丘", "后花园", "林谷", "沙滩"}; g.setColor(INK); for (int i = 0; i < 6; i++) { dot(g, p[i][0], p[i][1], 5, Color.WHITE, STA); g.setFont(font(11, true)); g.setColor(INK); int w = g.getFontMetrics().stringWidth(n[i]); plain(g, n[i], G.clamp(p[i][0] + q[i][0] - w / 2.0, 2, 126 - w), p[i][1] + q[i][1], 11, true, INK); } plain(g, "全程 " + Math.round(Plan.rail().length / 10) * 10 + " 格", 30, 72, 11, false, INK); g.dispose(); return o;
    }
}
