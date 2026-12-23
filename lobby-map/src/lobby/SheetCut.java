package lobby;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** 图三：三条剖面。由剖切后的正射渲染加标高线与地点标注组成。 */
final class SheetCut extends SheetKit {
    static final double Q = 4500.0 / 640, YC = 113; static final int SH = 1070, SW = 4500, L = 100; static final Color SOIL = new Color(66, 57, 52);
    static double u(int e, double v) { return e == 0 ? (HZ + HN - v) * Q : (v - HX) * Q; } static double w(double y) { return SH / 2.0 - (y - YC) * Q; }
    /** 剖面上的地点：名称、位置、标高（0 表示取地面）、标注高度（负为写在地下）。 */
    static void draw(String dir, String out) throws Exception {
        int H3 = 200 + 3 * (SH + 150) + 30; BufferedImage o = new BufferedImage(W, H3, BufferedImage.TYPE_INT_RGB); Graphics2D g = sheet(o, "03", "度假岛大厅 · 剖面图", "剖切位置见图 02　｜　横纵同比例　｜　名称下方数字为该处地面标高 y"); Spline r = Plan.rail(); String[] n = {"A – A′　南北中轴剖面（x = 0，向西看；左南右北）", "B – B′　东西剖面（z = 4，向北看；左西右东），经迎宾广场", "C – C′　东西剖面（z = −74，向北看；左西右东），经主楼与节庆草坪"}; String[] f = {"sa", "sb", "sc"};
        for (int e = 0; e < 3; e++) { double top = 290 + e * (SH + 150); text(g, n[e], L, top - 40, 38, true, INK); Graphics2D q = (Graphics2D) g.create(L, (int) top, SW, SH); q.drawImage(ImageIO.read(new File(dir + "/" + f[e] + ".png")), 0, 0, null); soil(q, e); for (int y = 40; y <= 180; y += 20) { q.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[]{10, 10}, 0)); q.setColor(new Color(255, 255, 255, 110)); q.draw(new Line2D.Double(0, w(y), SW, w(y))); for (int k = 0; k < 2; k++) halo(q, "" + y, k == 0 ? 34 : SW - 34, w(y), 24, INK, new Color(255, 255, 255, 220), 6); }
            for (Object[] s : spots(e)) { double x = u(e, ((Number) s[1]).doubleValue()); int y = ((Number) s[2]).intValue(); boolean up = ((Number) s[3]).intValue() > 0; double a = w(y + (up ? 6 : 1)), b = w(Math.abs(((Number) s[3]).intValue())); q.setStroke(round(3)); q.setColor(up ? INK : Color.WHITE); q.draw(new Line2D.Double(x, a, x, up ? b + 44 : b - 28)); q.fill(new Ellipse2D.Double(x - 6, a - 6, 12, 12)); if (up) { halo(q, (String) s[0], x, b - 8, 30, INK, new Color(255, 255, 255, 230), 8); halo(q, "" + y, x, b + 26, 26, RED, new Color(255, 255, 255, 230), 7); } else { mid(q, (String) s[0], x, b, 30, true, Color.WHITE); mid(q, "" + y, x, b + 36, 28, true, new Color(255, 170, 120)); } } q.dispose(); g.setStroke(new BasicStroke(4)); g.setColor(INK); g.draw(new Rectangle2D.Double(L, top, SW, SH)); for (int v = -300; v <= 300; v += 50) { double x = L + u(e, v); if (x < L + 40 || x > L + SW - 40) continue; g.setStroke(new BasicStroke(3)); g.draw(new Line2D.Double(x, top + SH, x, top + SH + 10)); mid(g, (e == 0 ? "z " : "x ") + v, x, top + SH + 28, 24, false, SUB); } }
        g.dispose(); save(o, out + "/03-剖面图.jpg", .9f);
    }
    static void soil(Graphics2D g, int e) { Path2D p = new Path2D.Double(); double z = e == 1 ? 4 : -74; boolean first = true; for (int v = e == 0 ? HZ : HX; v < (e == 0 ? HZ + HN : HX + HN); v++) { int h = 999; for (int k = -5; k <= 5; k++) { int t = Math.max(e == 0 ? HZ : HX, Math.min((e == 0 ? HZ : HX) + HN - 1, v + k)); h = Math.min(h, Math.min(e == 0 ? hi(0, t) : hi(t, z), CAVE[e][t - (e == 0 ? HZ : HX)])); } double x = u(e, v), y = w(h - 3); if (first) p.moveTo(x, y); else p.lineTo(x, y); first = false; } p.lineTo(u(e, e == 0 ? HZ + HN : HX + HN), SH); p.lineTo(u(e, e == 0 ? HZ : HX), SH); p.closePath(); g.setColor(SOIL); g.fill(p); }
    /** 剖切面上最低的空洞高度，避免底色盖住隧道与水池。 */
    static final int[][] CAVE = new int[3][HN]; static void caves(World.Data d) { for (int e = 0; e < 3; e++) for (int i = 0; i < HN; i++) { int x = e == 0 ? 0 : i + HX, z = e == 0 ? i + HZ : e == 1 ? 4 : -74, y = 44; while (y < 200 && d.at(x, y, z).isSolidRender()) y++; CAVE[e][i] = y; } }
    static double cross(Spline s, int e, double at, double near) { double b = near, bd = 1e9; for (int k = 0; k < s.n; k++) { double c = e == 0 ? s.x[k] : s.z[k], v = e == 0 ? s.z[k] : s.x[k]; if (Math.abs(c - at) < .6 && Math.abs(v - near) < bd) { bd = Math.abs(v - near); b = v; } } return b; }
    static Spline road(String id) { for (Plan.Road r : Plan.ROADS) if (r.id.equals(id)) return r.sp; throw new IllegalArgumentException(id); }
    static List<Object[]> spots(int e) {
        List<Object[]> o = new ArrayList<>(); Spline r = Plan.rail(); if (e == 0) { int[] p = SheetLevel.peak(0, -205, 26); Object[][] a = {{"外海岛礁", 306, hi(0, 306), 128}, {"海湾摩天轮", 206, 66, 134}, {"木栈桥", 165, 65, -46}, {"金沙海滩", 137, 63, -50}, {"滨海大道", 117, 67, -46}, {"海阶台地", 92, 71, -52}, {"铁路台地", 58, 75, -46}, {"迎宾广场", 4, 79, -52}, {"主楼前庭", -40, 79, -46}, {"主楼", -82, 82, -52}, {"主楼后院", -122, 82, -46}, {"后山花园径", -147, 92, -54}, {"北山山脊", p[1], hi(0, p[1]), -80}}; Collections.addAll(o, a); return o; }
        if (e == 1) { double w = cross(r, 1, 4, -160), k = cross(r, 1, 4, 160); Object[][] a = {{"森林西坡", -212, hi(-212, 4), -70}, {"环岛轨道", w, 81, -60}, {"林荫河谷路", -108, 79, -52}, {"河谷", low(1, -80, -40), 0, -46}, {"迎宾广场", 0, 79, -52}, {"集市弯街", 46, 79, -46}, {"泉庭", 97, 80, -52}, {"山坡上街", cross(road("upper"), 1, 4, 131), 84, -46}, {"环岛轨道", k, 81, -54}, {"东坡梯田", 206, hi(206, 4), -66}}; Collections.addAll(o, a); }
        else { double w = cross(r, 2, -74, -140), k = cross(r, 2, -74, 158); Object[][] a = {{"西山", -222, hi(-222, -74), -84}, {"环岛轨道", w, 81, -60}, {"林荫河谷路", cross(road("west"), 2, -74, -130), 84, -50}, {"树篱迷宫", -112, 82, -60}, {"河谷", low(2, -100, -60), 0, -46}, {"主楼", 0, 82, -54}, {"节庆草坪", 102, 83, -54}, {"环岛轨道", k, 80, -46}, {"山丘盘道", cross(road("hill"), 2, -74, 186), 0, -62}, {"东山", 218, hi(218, -74), -76}}; Collections.addAll(o, a); }
        for (Object[] a : o) if (((Number) a[2]).intValue() == 0) a[2] = hi(((Number) a[1]).doubleValue(), e == 1 ? 4 : -74); return o;
    }
    static double low(int e, int a, int b) { int x = a, h = 999; for (int i = a; i <= b; i++) { int v = hi(i, e == 1 ? 4 : -74); if (v < h) { h = v; x = i; } } return x; }
}
