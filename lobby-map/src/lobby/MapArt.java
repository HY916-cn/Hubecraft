package lobby;

import net.minecraft.world.level.material.MapColor;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;

/** 地图画的配色与切块：把画面换成地图调色板的颜色，切成 128×128 的地图数据。 */
public final class MapArt {
    /** 按地图编号存放的颜色数据，编号自 0 起连续。 */
    public static final Map<Integer, byte[]> MAPS = new TreeMap<>();
    public static boolean winter = false;
    /** 绘制全部牌面；preview 不为空时另存一张出生点的海岛地图。 */
    static void make(Render r, String preview) throws Exception { Board.paint(r.g, winter); if (preview.isEmpty()) return; Atlas a = new Atlas(r.g, winter); a.paint(); BufferedImage s = show(quant(a.finish("出生点"))), o = new BufferedImage(s.getWidth() * 2, s.getHeight() * 2, BufferedImage.TYPE_INT_RGB); Graphics2D g = o.createGraphics(); g.drawImage(s, 0, 0, o.getWidth(), o.getHeight(), null); g.dispose(); Render.save(o, preview); }

    // ---------- 地图配色 ----------
    static int[] PAL; static double[][] LAB;
    static void palette() { if (PAL != null) return; PAL = new int[256]; LAB = new double[256][]; for (int id = 1; id < 64; id++) { MapColor m = MapColor.byId(id); if (m == MapColor.NONE || m.id != id) continue; int[] k = {180, 220, 255, 135}; for (int s = 0; s < 4; s++) { int c = m.col, R = (c >> 16 & 255) * k[s] / 255, G = (c >> 8 & 255) * k[s] / 255, B = (c & 255) * k[s] / 255; PAL[id * 4 + s] = R << 16 | G << 8 | B; LAB[id * 4 + s] = lab(R, G, B); } } }
    static double lin(double v) { v /= 255; return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); }
    static double[] lab(double R, double G, double B) { double r = lin(R), g = lin(G), b = lin(B), l = Math.cbrt(.4122214708 * r + .5363325363 * g + .0514459929 * b), m = Math.cbrt(.2119034982 * r + .6806995451 * g + .1073969566 * b), s = Math.cbrt(.0883024619 * r + .2817188376 * g + .6299787005 * b); return new double[]{.2104542553 * l + .793617785 * m - .0040720468 * s, 1.9779984951 * l - 2.428592205 * m + .4505937099 * s, .0259040371 * l + .7827717662 * m - .808675766 * s}; }
    /** 转为调色板编号，透明处为 0。 */
    static int[][] quant(BufferedImage im) {
        palette(); int w = im.getWidth(), h = im.getHeight(); int[][] o = new int[h][w]; Map<Integer, Integer> cache = new HashMap<>(); int[] px = im.getRGB(0, 0, w, h, null, 0, w); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int c = px[y * w + x]; if (c >>> 24 < 128) continue; o[y][x] = cache.computeIfAbsent(c & 0xffffff, q -> { double[] l = lab(q >> 16 & 255, q >> 8 & 255, q & 255); int best = 4; double bd = 1e9; for (int i = 4; i < 256; i++) if (LAB[i] != null) { double a = l[0] - LAB[i][0], b = l[1] - LAB[i][1], e = l[2] - LAB[i][2], d = a * a + 2.2 * (b * b + e * e); if (d < bd) { bd = d; best = i; } } return best; }); } return o;
    }
    static BufferedImage show(int[][] q) { BufferedImage o = new BufferedImage(q[0].length, q.length, BufferedImage.TYPE_INT_RGB); for (int y = 0; y < q.length; y++) for (int x = 0; x < q[0].length; x++) o.setRGB(x, y, PAL[q[y][x]]); return o; }
    /** 第 i 列第 j 行的图块；全透明时返回 null。 */
    static byte[] tile(int[][] q, int i, int j) { byte[] b = new byte[16384]; boolean any = false; for (int y = 0; y < 128; y++) for (int x = 0; x < 128; x++) any |= (b[y * 128 + x] = (byte) q[j * 128 + y][i * 128 + x]) != 0; return any ? b : null; }

    static Font font(int size, boolean bold) { return new Font("PingFang SC", bold ? Font.BOLD : Font.PLAIN, size); }
    static Graphics2D pen(BufferedImage im) { Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); return g; }
}
