package lobby;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import static lobby.Ink.*;

/** 路牌画法。形状看用途：指路为箭头板，车站为救生圈横牌，街区各有一块门牌，景点只挂图案；颜色、图标与字体一律取自去处自己的主题。 */
final class Sign {
    // ---------- 方向牌 ----------
    static final double WAY = 74, TIP = 50;
    /** 箭头板在 512 像素宽的牌面里的左右端；dir 为 -1 朝左、1 朝右、0 直行。 */
    static double[] span(String name, int dir) { double len = Theme.of(name).type(name, WAY).getBounds2D().getWidth() + 150 + (dir == 0 ? 6 : TIP), x0 = dir < 0 ? 3 : dir > 0 ? 509 - len : (512 - len) / 2; return new double[]{x0, x0 + len}; }
    /** 一块箭头板：按名称定长，图标圆章在尾端、箭尖在前端；dir 为 -1 朝左、1 朝右、0 直行。返回牌面外形。 */
    static Shape way(Ink k, double cy, String name, int dir) {
        Theme t = Theme.of(name); Shape s = t.type(name, WAY); double[] e = span(name, dir); double tw = s.getBounds2D().getWidth(), tip = dir == 0 ? 0 : TIP, x0 = e[0], x1 = e[1], y0 = cy - 53, y1 = cy + 53;
        Shape p = soft(dir == 0 ? rr(x0, y0, x1, y1, 1) : arrow(x0, y0, x1, y1, dir, tip, 0), 7); board(k, p, t, name.hashCode()); double bx = dir > 0 ? x0 + 62 : x1 - 62, tx = dir > 0 ? x0 + 121 + tw / 2 : dir < 0 ? x1 - 121 - tw / 2 : x0 + 28 + tw / 2; if (dir == 0) { bx = x0 + 62; tx = x0 + 121 + tw / 2; }
        Theme.badge(k, t, bx, cy, 43); word(k, t, at(s, tx, cy)); return p;
    }
    /** 彩漆木板：深色边、与字同色的细线，两端各一枚钉帽。 */
    static void board(Ink k, Shape p, Theme t, int seed) { k.fill(p, t.dark()); k.wood(inset(p, 4), t.tone(), 6, seed); k.fill(cut(inset(p, 8), inset(p, 11)), t.ink()); }
    static void word(Ink k, Theme t, Shape s) { if (t.light()) k.fill(move(s, 1.6, 1.6), t.tone()[3]).fill(s, t.ink()); else k.fill(move(s, 2.4, 2.4), t.dark()).fill(s, t.ink()); }

    // ---------- 车站 ----------
    /** 站名牌：救生圈居中，海军蓝横牌压在其上，站名居中；上下各一道黄铜细线。 */
    static void station(Ink k, String name) {
        Theme t = Theme.of(name); double W = k.w, H = k.h, cx = W / 2, cy = H / 2; k.buoy(cx, cy, 125, 34).fill(disc(cx, cy, 91), map(17, 2)); Shape s = t.type(name, 112); double w = Math.min(W - 8, s.getBounds2D().getWidth() + 120); Shape p = rr(cx - w / 2, cy - 74, cx + w / 2, cy + 74, 26);
        k.fill(p, INK).fill(inset(p, 3), t.base()).fill(cut(inset(p, 3), move(inset(p, 3), 0, 4)), map(25, 1)).fill(cut(inset(p, 9), inset(p, 14)), BRASS); word(k, t, at(s, cx, cy));
    }
    /** 各站周边的去处，线路图上以圆章列出。 */
    static final String[][] NEAR = {{"主楼", "集市小镇", "摩天轮"}, {"港湾", "划船赛道", "灯塔"}, {"山坡街", "热气球", "酒庄"}, {"节庆草坪", "瀑布跑酷"}, {"森林营地", "射箭场", "树篱迷宫"}, {"海湾酒店", "沙滩", "排球场"}};
    /** 站在线路图上的列与行：上排自西向东为林谷、后花园、山丘，下排为沙滩、中央广场、港湾，与地图方位一致。 */
    static final int[][] CELL = {{1, 1}, {2, 1}, {2, 0}, {1, 0}, {0, 0}, {0, 1}};
    /** 环岛铁路线路图：象牙白珐琅板、海军蓝边、黄铜线；线身与海岛地图同画法，站点为救生圈，站名外侧为周边去处的圆章，本站为珊瑚红。 */
    static void route(Ink k, String here) {
        double W = k.w, H = k.h, m = H / 2, u = 62, x0 = 66, x1 = W - 66; Shape o = rr(1, 1, W - 1, H - 1, 26); k.fill(o, INK).fill(inset(o, 2.5), map(25, 1)).fill(cut(inset(o, 7), inset(o, 9.4)), BRASS).fill(inset(o, 14), IVORY);
        Shape loop = rr(x0, m - u, x1, m + u, u); k.fill(loop, map(17, 3)).fill(inset(loop, 0), new Color(0, 0, 0, 0)); Shape c = k.g.getClip(); k.g.clip(loop); k.fill(new Rectangle2D.Double(0, 0, W, H), map(25, 1)); for (int i = 0; i < 4; i++) { Path2D w = new Path2D.Double(); double y = m + u - 34 + i * 10; w.moveTo(0, y); for (double x = 0; x < W; x += 26) { w.quadTo(x + 6.5, y - 5, x + 13, y); w.quadTo(x + 19.5, y + 5, x + 26, y); } k.line(w, map(25, 2), 2); } k.g.setClip(c);
        Shape line = loop; k.line(line, IVORY, 22).line(line, NAVY, 17); k.g.setPaint(IVORY); k.g.setStroke(new BasicStroke(5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[]{14, 11}, 0)); k.g.draw(line);
        Theme t = Theme.of("列车"); Shape s = Ink.type(t.font(), "环岛铁路", 58, 5); double tw = s.getBounds2D().getWidth(), r = 43, w = 2 * r + 18 + tw; Theme.badge(k, t, W / 2 - w / 2 + r, m, r); k.fill(at(s, W / 2 - w / 2 + 2 * r + 18 + tw / 2, m), IVORY);
        for (int q = -1; q <= 1; q += 2) for (int e = -1; e <= 1; e += 2) { double x = W / 2 + e * 95, y = m + q * u; k.fill(poly(x + 15 * q, y, x - 8 * q, y - 14, x - 8 * q, y + 14), IVORY).fill(poly(x + 10.5 * q, y, x - 5.4 * q, y - 9.4, x - 5.4 * q, y + 9.4), RED); }
        for (int i = 0; i < 6; i++) {
            String n = (String) Board.STATION[i][0]; boolean me = n.equals(here); int d = CELL[i][1] == 1 ? 1 : -1; double x = 122 + (W - 244) / 2 * CELL[i][0], y = m + d * u, ty = y + d * 40, by = y + d * 85; Shape a = Ink.type(t.font(), n, 27, 0); double hw = a.getBounds2D().getWidth() / 2 + 12;
            if (me) k.fill(rr(x - hw, ty - 18, x + hw, ty + 18, 9), RED); k.fill(at(a, x, ty), me ? IVORY : map(25, 1)); k.fill(disc(x, y, 22), NAVY).buoy(x, y, 20.5, 9).fill(disc(x, y, 11.5), me ? RED : map(25, 1)).fill(disc(x, y, 4.6), IVORY);
            String[] v = NEAR[i]; for (int j = 0; j < v.length; j++) { String z = Board.RENAMED.getOrDefault(v[j], v[j]); Theme.badge(k, Theme.of(z), x + (j - (v.length - 1) / 2.0) * 55, by, 24.5); }
        }
    }
    /** 站台展板的背面：海军蓝板、黄铜细线，左右各一张海报，中间一列为铁路圆章；高 4 格时上方另有一条“环岛铁路”横匾。names 为两张海报的名称，以竖线分隔。 */
    static void rear(Ink k, String names) {
        double W = k.w, H = k.h; Theme t = Theme.of("列车"); k.fill(new Rectangle2D.Double(0, 0, W, H), NAVY).fill(new Rectangle2D.Double(2, 2, W - 4, H - 4), map(25, 1)); double top = H - 384; if (top > 0) { Shape p = new Rectangle2D.Double(0, 0, W, top); k.fill(cut(inset(p, 9), inset(p, 11.4)), BRASS); Shape s = Ink.type(t.font(), "环岛铁路", 66, 14); double tw = s.getBounds2D().getWidth(); k.fill(at(s, W / 2, top / 2), IVORY); for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 3; i++) k.fill(poly(W / 2 + q * (tw / 2 + 30 + i * 22), top / 2 - 13, W / 2 + q * (tw / 2 + 43 + i * 22), top / 2, W / 2 + q * (tw / 2 + 30 + i * 22), top / 2 + 13), i == 0 ? RED : BRASS); }
        String[] n = names.split("\\|"); for (int i = 0; i < 2; i++) { Ink q = new Ink(256, 384); Poster.draw(q, n[i]); k.g.drawImage(q.im, AffineTransform.getTranslateInstance(i == 0 ? 8 : W - 248, top + 8).createTransformedShape(new Rectangle2D.Double(0, 0, 1, 1)).getBounds().x, (int) top + 6, 240, 368, null); q.g.dispose(); }
        double cy = top + 192; k.fill(new Rectangle2D.Double(W / 2 - 1.4, top + 26, 2.8, 332), BRASS); Theme.badge(k, t, W / 2, cy, 58); for (int q = -1; q <= 1; q += 2) k.fill(poly(W / 2, cy + q * 116 - 9, W / 2 + 9, cy + q * 116, W / 2, cy + q * 116 + 9, W / 2 - 9, cy + q * 116), RED);
    }
    /** 平交道口标志：斜十字板，象牙白底、珊瑚红两端，正中为铁路圆章。 */
    static void cross(Ink k) {
        double c = k.w / 2.0; for (int q = -1; q <= 1; q += 2) { AffineTransform a = AffineTransform.getRotateInstance(Math.toRadians(q * 45), c, c); Shape b = a.createTransformedShape(rr(c - 158, c - 27, c + 158, c + 27, 5)); Shape in = new Rectangle2D.Double(3, 3, k.w - 6, k.h - 6); Area p = meet(b, in); k.fill(p, NAVY).fill(inset(p, 4), IVORY); for (int e = -1; e <= 1; e += 2) k.fill(meet(inset(p, 4), a.createTransformedShape(new Rectangle2D.Double(e < 0 ? c - 170 : c + 92, c - 40, 78, 80))), RED).fill(meet(inset(p, 4), a.createTransformedShape(new Rectangle2D.Double(e < 0 ? c - 92 : c + 84, c - 40, 8, 80))), BRASS); } Theme.badge(k, Theme.of("列车"), c, c, 66);
    }
    /** 灯柱挂旗：宽 1 格、高 2 格，顶端横杆，燕尾下摆；上部为圆章，下部为该去处的两道配色。 */
    static void flag(Ink k, String name) {
        Theme t = Theme.of(name); double W = k.w, H = k.h; Shape p = poly(9, 12, W - 9, 12, W - 9, H - 8, W / 2, H - 46, 9, H - 8); k.fill(p, t.dark()).fill(inset(p, 3), t.base()); Shape in = inset(p, 3); for (int i = 0; i < 2; i++) { double y = 158 + i * 26; k.fill(meet(in, poly(0, y, W / 2, y - 26, W, y, W, y + 13, W / 2, y - 13, 0, y + 13)), i == 0 ? t.a() : t.c().equals(t.a()) ? t.ink() : t.c()); } k.fill(cut(inset(p, 7), inset(p, 9)), t.a()); Theme.badge(k, t, W / 2, 78, 50); k.fill(rr(1, 3, W - 1, 14, 5), map(40, 1)).fill(rr(2, 4, W - 2, 9, 3), map(40, 3));
    }
    /** 圆章挂牌：只有图案，没有字。 */
    static void hang(Ink k, String name) { Theme.badge(k, Theme.of(name), k.w / 2.0, k.h / 2.0, Math.min(k.w, k.h) / 2.0 - 2); }
}
