package lobby;

import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/**
 * 全图统一的导视牌，按欧洲道路标牌设计，用地图画拼成：交通蓝底、白字、沿外形一圈白边、圆角；字号按规格固定，文字居中，始终在方块边缘以内。
 * 方向牌 turn：每个去处一块箭头形牌，上下叠在一根钢柱上，用于岔路口；地名牌 gate 高 2 格，用于街区、场馆与车站入口；门牌 plate 高 1 格，用于店铺、室内房间与小型玩法，行首 ↑ 表示上楼；
 * 数字牌 number 为 1×1；海岛地图 chart 为立式 4×3；铁路线路图 route 高 2 格。立式牌一律为灰色钢柱与灰色牌背，柱与牌背是方块展示实体（标签 lobby_board）。
 */
public final class Board {
    enum Kind { GATE("地名牌", 140), PLATE("门牌", 76), TURN("方向牌", 76), NUMBER("数字牌", 88), ROUTE("线路图", 38), CHART("海岛地图", 0); final String name; final int px; Kind(String n, int p) { name = n; px = p; } }
    static final Color BLUE = new Color(39, 67, 135), RED = new Color(226, 38, 38); static final String STEEL = "light_gray_concrete";
    /** 环岛铁路的六座车站，按行车顺序：名称、轨道中心坐标。 */
    static final Object[][] STATION = {{"中央广场站", 33, 57}, {"港湾站", 110, 92}, {"山丘站", 159, -48}, {"后花园站", 40, -131}, {"林谷站", -159, -14}, {"沙滩站", -125, 99}};
    /** 一幅牌面：起始地图编号、种类、宽高（格）与各行文字。 */
    record Art(int id, Kind kind, int w, int h, List<String> line) {}
    /** 已挂出的牌：(x,y,z) 为看牌者左下角的一格，f 为牌面朝向，free 表示立在柱上。 */
    record Placed(int x, int y, int z, String f, Kind kind, int w, int h, boolean free, List<String> line) {}
    static final int FIRST = 12; // 0~11 为海岛地图
    static final Map<String, Art> ALL = new LinkedHashMap<>(); static int next = FIRST; static final List<Placed> PLACED = new ArrayList<>();
    /** 节日主题换过的名称，海岛地图上的地名一并更换。 */
    static final Map<String, String> RENAMED = new HashMap<>();
    static void reset() { ALL.clear(); PLACED.clear(); RENAMED.clear(); next = FIRST; }
    static int art(Placed b) { if (b.kind == Kind.CHART) return 0; return ALL.computeIfAbsent(b.kind + "" + b.w + String.join("|", b.line), k -> { Art a = new Art(next, b.kind, b.w, b.h, b.line); next += b.w * b.h; return a; }).id; }

    // ---------- 挂在墙上或门楣上 ----------
    /** 地名牌：两点为门洞或墙面的左右两端（画笔局部坐标，牌面所在的一层空格），y 为下沿；按名称定宽，与两端中线对齐。 */
    public static void gate(Pen p, int x1, int z1, int x2, int z2, int y, String facing, String name) { wall(p, x1, z1, x2, z2, y, facing, Kind.GATE, 0, name); }
    /** 地名牌铺满整段横梁，用于几块牌并列、需要等宽的地方。 */
    public static void lintel(Pen p, int x1, int z1, int x2, int z2, int y, String facing, String name) { wall(p, x1, z1, x2, z2, y, facing, Kind.GATE, -1, name); }
    public static void plate(Pen p, int x1, int z1, int x2, int z2, int y, String facing, String name) { wall(p, x1, z1, x2, z2, y, facing, Kind.PLATE, 0, name); }
    public static void number(Pen p, int x, int y, int z, String facing, int n) { wall(p, x, z, x, z, y, facing, Kind.NUMBER, 1, "" + n); }
    /** 环岛铁路线路图，宽 5 格（两端间距为偶数时 6 格），本站以红点标出。 */
    public static void route(Pen p, int x1, int z1, int x2, int z2, int y, String facing, String station) { wall(p, x1, z1, x2, z2, y, facing, Kind.ROUTE, 5, station); }

    // ---------- 立在路边 ----------
    /** 方向牌：每行一个去处，行首 ← 或行尾 → 决定箭头形牌的朝向，行首 ↑ 为直行。(x,z) 为立柱所在格。 */
    public static void turn(G g, int x, int z, String f, String... line) { free(g, x, z, f, Kind.TURN, 4, line.length, 2, List.of(line)); }
    public static void gate(G g, int x, int z, String f, String name) { free(g, x, z, f, Kind.GATE, fit(name, Kind.GATE, 0), 2, 2, List.of(name)); }
    public static void plate(G g, int x, int z, String f, String name) { free(g, x, z, f, Kind.PLATE, fit(name, Kind.PLATE, 0), 1, 2, List.of(name)); }
    public static void route(G g, int x, int z, String f, String station) { free(g, x, z, f, Kind.ROUTE, 5, 2, 1, List.of(station)); }
    public static void chart(G g, int x, int z, String f) { free(g, x, z, f, Kind.CHART, 4, 3, 1, List.of("海岛地图")); }

    /** 按字号容纳名称所需的宽度；span 大于 0 时取与其奇偶相同的宽度，使牌面与中线对齐。 */
    static int fit(String name, Kind k, int span) { int w = 1; while (Line.of(name).width(k) + (k == Kind.GATE ? 72 : 52) > w * 128) w++; return span > 0 && (w - span) % 2 != 0 ? w + 1 : w; }
    static void wall(Pen p, int x1, int z1, int x2, int z2, int y, String facing, Kind k, int width, String name) {
        int ax = p.wx(x1, z1), az = p.wz(x1, z1), bx = p.wx(x2, z2), bz = p.wz(x2, z2); String f = p.dir(facing); int[] r = right(f); if ((bx - ax) * r[0] + (bz - az) * r[1] < 0) { int t = ax; ax = bx; bx = t; t = az; az = bz; bz = t; } int span = Math.abs(bx - ax) + Math.abs(bz - az) + 1, w = width < 0 ? span : width > 0 ? width + ((width - span) % 2 != 0 ? 1 : 0) : fit(name, k, span), o = Math.floorDiv(span - w, 2);
        hang(p.g, new Placed(ax + r[0] * o, p.wy(y), az + r[1] * o, f, k, w, k == Kind.PLATE || k == Kind.NUMBER ? 1 : 2, false, List.of(name)));
    }
    /** 看牌者的右手方向与牌面前方。 */
    static int[] right(String f) { return switch (f) { case "south" -> new int[]{1, 0}; case "north" -> new int[]{-1, 0}; case "east" -> new int[]{0, -1}; default -> new int[]{0, 1}; }; }
    static int[] ahead(String f) { return switch (f) { case "south" -> new int[]{0, 1}; case "north" -> new int[]{0, -1}; case "east" -> new int[]{1, 0}; default -> new int[]{-1, 0}; }; }
    static void hang(G g, Placed b) {
        int id = art(b), yaw = switch (b.f) { case "south" -> 0; case "west" -> 90; case "north" -> 180; default -> 270; }; int[] r = right(b.f); PLACED.add(b);
        for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) { int x = b.x + r[0] * i, y = b.y + b.h - 1 - j, z = b.z + r[1] * i; if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); g.ents.add("{id:\"minecraft:glow_item_frame\",Pos:[" + Txt.f(x + .5) + "," + Txt.f(y + .5) + "," + Txt.f(z + .5) + "],block_pos:[I;" + x + "," + y + "," + z + "],Rotation:[" + Txt.ff(yaw) + ",0f],Facing:" + Txt.dir(b.f) + "b,Fixed:1b,Invisible:1b,Invulnerable:1b,ItemDropChance:0f,Tags:[\"lobby_board\"],Item:{id:\"minecraft:filled_map\",count:1,components:{\"minecraft:map_id\":" + (id + j * b.w + i) + "}}}"); }
    }
    static int floor(G g, int x, int z) { int y = g.hi(x, z); while (g.get(x, y + 1, z).isSolidRender() && y < g.hi(x, z) + 3) y++; return y; }
    /** 立式牌：(x,z) 为立柱一排的中间格，牌面在其前方；clear 为牌下净空。 */
    static void free(G g, int x, int z, String f, Kind k, int w, int h, int clear, List<String> line) {
        int[] r = right(f); int k0 = -(w - 1) / 2, y = -999; for (int i = 0; i < w; i++) y = Math.max(y, floor(g, x + r[0] * (k0 + i), z + r[1] * (k0 + i))); post(g, x, z, f, k, w, h, y, y + 1 + clear, line);
    }
    /** y 为立柱处地面，y0 为牌面下沿。 */
    static void post(G g, int x, int z, String f, Kind k, int w, int h, int y, int y0, List<String> line) {
        int[] r = right(f), n = ahead(f); int k0 = -(w - 1) / 2;
        for (int i = 0; i < w; i++) for (int d = -1; d <= 2; d++) { int X = x + r[0] * (k0 + i) + d * n[0], Z = z + r[1] * (k0 + i) + d * n[1]; g.mark(X, Z, G.KEEP); if (d == 0 || d == 1) for (int v = y + 1; v <= y0 + h; v++) if (!g.air(X, v, Z) && !g.get(X, v, Z).isSolidRender() && (v >= y0 || !G.name(g.get(X, v, Z)).matches("short_grass|fern|.*(button|carpet|slab|tulip|daisy|poppy|bluet|dandelion|petals)"))) g.set(X, v, Z, G.AIR); }
        hang(g, new Placed(x + r[0] * k0 + n[0], y0, z + r[1] * k0 + n[1], f, k, w, h, true, line)); int yaw = switch (f) { case "south" -> 0; case "west" -> -90; case "north" -> 180; default -> 90; }; double m = k0 + (w - 1) / 2.0, cx = x + .5 + r[0] * m + n[0] * .5, cz = z + .5 + r[1] * m + n[1] * .5, u = 1 / 128.0;
        // 牌背：矩形，箭头形牌另加一块转 45° 的方板作尖端
        if (k != Kind.TURN) steel(g, cx, y0 + h / 2.0, cz, n, r, 0, .045, w - 14 * u, h - 14 * u, .05, yaw, 0); else for (int j = 0; j < h; j++) { char c = Line.of(line.get(j)).side(); int s = c == '→' ? 1 : c == '←' ? -1 : 0; double cy = y0 + h - 1 - j + .5; steel(g, cx, cy, cz, n, r, s == 0 ? 0 : -s * 30 * u, .045, w - (s == 0 ? 18 : 76) * u, 108 * u, .05, yaw, 0); if (s != 0) steel(g, cx, cy, cz, n, r, s * (w / 2.0 - 65 * u), .045, 74 * u, 74 * u, .046, yaw, 45); }
        double[] at = k == Kind.TURN ? new double[]{0} : new double[]{-(w / 2.0 - .55), w / 2.0 - .55};
        for (double o : at) { int X = (int) Math.floor(cx + r[0] * o - n[0] * .14), Z = (int) Math.floor(cz + r[1] * o - n[1] * .14), b = floor(g, X, Z) + 1; if ((g.occ(X, Z) & (G.ROAD | G.RAIL | G.WATER)) != 0) System.err.println("  !! 导视牌立柱占路 " + String.join(" / ", line) + " " + X + "," + Z); steel(g, cx, (b + y0 + h + .1) / 2, cz, n, r, o, .14, .14, y0 + h + .1 - b, .14, yaw, 0); }
    }
    static void steel(G g, double cx, double cy, double cz, int[] n, int[] r, double side, double back, double w, double h, double d, double yaw, double roll) { Txt.block(g, "lobby_board", cx + r[0] * side - n[0] * back, cy, cz + r[1] * side - n[1] * back, w, h, d, yaw, roll, STEEL, ""); }
    /** 换名：把全图写着 from 的牌改为 to，位置与样式不变，供节日主题使用；立式的地名牌与门牌按新名称重定宽度。 */
    public static void rename(G g, String from, String to) {
        RENAMED.put(from, to);
        for (Placed b : List.copyOf(PLACED)) {
            if (b.line.stream().noneMatch(s -> Line.of(s).text.equals(from))) continue; PLACED.remove(b); int[] r = right(b.f), n = ahead(b.f); Set<String> at = new HashSet<>(); for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) at.add("block_pos:[I;" + (b.x + r[0] * i) + "," + (b.y + j) + "," + (b.z + r[1] * i) + "]");
            g.ents.removeIf(e -> e.contains("lobby_board") && e.contains("block_pos") && at.contains(e.substring(e.indexOf("block_pos"), e.indexOf(']', e.indexOf("block_pos")) + 1)));
            List<String> line = b.line.stream().map(s -> Line.of(s).text.equals(from) ? s.replace(from, to) : s).toList(); int w = b.free && (b.kind == Kind.GATE || b.kind == Kind.PLATE) ? fit(to, b.kind, 0) : b.w;
            if (w == b.w) { hang(g, new Placed(b.x, b.y, b.z, b.f, b.kind, b.w, b.h, b.free, line)); continue; }
            double cx = b.x + .5 + r[0] * (b.w - 1) / 2.0, cz = b.z + .5 + r[1] * (b.w - 1) / 2.0; g.ents.removeIf(e -> { if (!e.contains("lobby_board") || !e.contains("block_display")) return false; String[] q = e.substring(e.indexOf("Pos:[") + 5, e.indexOf(']')).replace("d", "").split(","); return Math.abs(Double.parseDouble(q[0]) - cx) < (r[0] == 0 ? 1.2 : b.w / 2.0) && Math.abs(Double.parseDouble(q[2]) - cz) < (r[1] == 0 ? 1.2 : b.w / 2.0) && Math.abs(Double.parseDouble(q[1]) - b.y) < b.h + 2; });
            int k0 = -(b.w - 1) / 2, x = b.x - r[0] * k0 - n[0], z = b.z - r[1] * k0 - n[1]; post(g, x, z, b.f, b.kind, w, b.h, floor(g, x, z), b.y, line);
        }
    }

    // ---------- 核对 ----------
    /** 全图完成后逐块核对：背板完整、牌面无遮、离地高度、正前方 6 格与 12 格处的视线。 */
    static void check(G g) {
        for (Placed b : PLACED) {
            int[] r = right(b.f), n = ahead(b.f); int open = 0, busy = 0, low = 0; String by = ""; for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++) { int x = b.x + r[0] * i, y = b.y + j, z = b.z + r[1] * i; if (b.free ? !g.air(x - n[0], y, z - n[1]) : !g.get(x - n[0], y, z - n[1]).isSolidRender()) open++; if (!g.air(x, y, z)) busy++; }
            int cx = b.x + r[0] * (b.w / 2), cz = b.z + r[1] * (b.w / 2); while (low < 12 && clear(g, cx + n[0], b.y - 1 - low, cz + n[1])) low++; int hit = 0, all = 0;
            for (int d : new int[]{6, 12}) for (double u = .5; u < b.w; u++) for (double v = .5; v < b.h; v++) { double tx = b.x + .5 + r[0] * (u - .5) + n[0] * .3, tz = b.z + .5 + r[1] * (u - .5) + n[1] * .3, ty = b.y + v, ex = b.x + .5 + r[0] * (b.w - 1) / 2.0 + n[0] * d, ez = b.z + .5 + r[1] * (b.w - 1) / 2.0 + n[1] * d, ey = b.y - low + 1.62; all++; int m = d * 5; for (int k = 0; k < m; k++) { double t = (double) k / m; int x = (int) Math.floor(ex + (tx - ex) * t), y = (int) Math.floor(ey + (ty - ey) * t), z = (int) Math.floor(ez + (tz - ez) * t); if (!clear(g, x, y, z)) { hit++; by = G.name(g.get(x, y, z)) + "(" + x + "," + y + "," + z + ")"; break; } } }
            boolean over = false; for (String s : b.line) over |= Line.of(s).width(b.kind) + 40 > b.w * 128;
            System.err.println("  导视牌 " + b.kind.name + (b.free ? "·立式 " : " ") + String.join(" / ", b.line) + "  " + b.w + "×" + b.h + " 朝" + b.f + " " + b.x + "," + b.y + "," + b.z + " 离地" + low + (open > 0 ? b.free ? "  !! 牌背被方块占住 " + open + " 格" : "  !! 背后不是完整墙面 " + open + " 格" : "") + (busy > 0 ? "  !! 牌面被方块占住 " + busy + " 格" : "") + (over ? "  !! 字数超出牌宽" : "") + (hit * 5 > all ? "  !! 正前方视线被挡 " + hit * 100 / all + "% " + by : ""));
        }
    }
    /** 该点是否落在某块牌正前方 12 格的视野里；沿路灯具据此让开。 */
    static boolean faces(int x, int y, int z) { for (Placed b : PLACED) { int[] r = right(b.f), n = ahead(b.f); int d = (x - b.x) * n[0] + (z - b.z) * n[1], s = (x - b.x) * r[0] + (z - b.z) * r[1]; if (d > 0 && d <= 12 && s >= -1 && s <= b.w && y >= b.y - 2 && y <= b.y + b.h) return true; } return false; }
    static boolean clear(G g, int x, int y, int z) { if (g.air(x, y, z)) return true; String n = G.name(g.get(x, y, z)); return n.equals("light") || n.equals("barrier") || n.equals("snow") || n.endsWith("carpet") || n.contains("glass"); }

    // ---------- 绘制 ----------
    static final FontRenderContext FRC = new FontRenderContext(null, true, true); static final String ARROW = "←↑→↓";
    /** 一行：文字与首尾箭头。 */
    record Line(String text, char lead, char tail) {
        static Line of(String s) { char a = 0, b = 0; s = s.strip(); if (!s.isEmpty() && ARROW.indexOf(s.charAt(0)) >= 0) { a = s.charAt(0); s = s.substring(1).strip(); } if (!s.isEmpty() && ARROW.indexOf(s.charAt(s.length() - 1)) >= 0) { b = s.charAt(s.length() - 1); s = s.substring(0, s.length() - 1).strip(); } return new Line(s, a, b); }
        char side() { return lead != 0 ? lead : tail; }
        double width(Kind k) { return k == Kind.ROUTE || k == Kind.CHART ? 0 : outline(text, k.px).getBounds2D().getWidth() + (side() == '↑' ? 84 : k == Kind.TURN ? 110 : 0); }
    }
    /** 数字用 DIN 字体，中文用苹方粗体。 */
    static Shape outline(String s, double px) { return (s.matches("\\d+") ? new Font("DIN Alternate", Font.BOLD, 1) : MapArt.font(1, true)).deriveFont((float) px).createGlyphVector(FRC, s).getOutline(); }
    /** 以 (x,y) 为中心写一行字；竖向按统一字框对齐。 */
    static void text(Graphics2D g, String s, double x, double y, double px) { Shape o = outline(s, px); g.fill(AffineTransform.getTranslateInstance(x - o.getBounds2D().getCenterX(), y - outline(s.matches("\\d+") ? "0" : "国", px).getBounds2D().getCenterY()).createTransformedShape(o)); }
    /** 凸多边形（顺时针）整体内收 d，再以半径 r 倒圆角。 */
    static Shape round(double[][] p, double d, double r) {
        int n = p.length; Path2D h = new Path2D.Double(); double[][] a = new double[n][]; for (int i = 0; i < n; i++) { double dx = p[(i + 1) % n][0] - p[i][0], dy = p[(i + 1) % n][1] - p[i][1], l = Math.hypot(dx, dy); a[i] = new double[]{p[i][0] - dy / l * (d + r), p[i][1] + dx / l * (d + r), dx, dy}; }
        for (int i = 0; i < n; i++) { double[] u = a[(i + n - 1) % n], v = a[i]; double t = ((v[0] - u[0]) * v[3] - (v[1] - u[1]) * v[2]) / (u[2] * v[3] - u[3] * v[2]), x = u[0] + u[2] * t, y = u[1] + u[3] * t; if (i == 0) h.moveTo(x, y); else h.lineTo(x, y); } h.closePath(); Area o = new Area(h); o.add(new Area(new BasicStroke((float) (2 * r), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(h))); return o;
    }
    static double[][] rect(double x0, double y0, double x1, double y1) { return new double[][]{{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}}; }
    /** 牌面底：蓝底、沿外形内收的一圈白边。 */
    static void panel(Graphics2D g, double[][] p) { g.setColor(BLUE); g.fill(round(p, 1, 17)); Area b = new Area(round(p, 8, 11)); b.subtract(new Area(round(p, 12, 8))); g.setColor(Color.WHITE); g.fill(b); }
    static BufferedImage draw(Art a) {
        int W = a.w * 128, H = a.h * 128; double px = a.kind.px; BufferedImage im = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB); Graphics2D g = MapArt.pen(im);
        if (a.kind == Kind.TURN) for (int i = 0; i < a.h; i++) { Line q = Line.of(a.line.get(i)); double y0 = i * 128 + 3, y1 = i * 128 + 125, cy = i * 128 + 64, t = (y1 - y0) / 2; char c = q.side(); panel(g, c == '→' ? new double[][]{{2, y0}, {W - 2 - t, y0}, {W - 2, cy}, {W - 2 - t, y1}, {2, y1}} : c == '←' ? new double[][]{{2 + t, y0}, {W - 2, y0}, {W - 2, y1}, {2 + t, y1}, {2, cy}} : rect(2, y0, W - 2, y1)); g.setColor(Color.WHITE); row(g, q, W, cy, px); }
        else { panel(g, rect(0, 0, W, H)); g.setColor(Color.WHITE); if (a.kind == Kind.ROUTE) ring(g, W, H, a.line.get(0), px); else row(g, Line.of(a.line.get(0)), W, H / 2.0, px); }
        g.dispose(); return im;
    }
    /** 一行字居中；直行或上楼的 ↑ 与文字合成一组居中。 */
    static void row(Graphics2D g, Line q, int W, double y, double px) { if (q.lead != '↑') { text(g, q.text, W / 2.0, y, px); return; } double w = outline(q.text, px).getBounds2D().getWidth(), x = (W - w - 84) / 2; up(g, x + 31, y, 70); text(g, q.text, x + 84 + w / 2, y, px); }
    /** 直行箭头：中心 (x,y)，高 d。 */
    static void up(Graphics2D g, double x, double y, double d) { double t = d * .19, k = d * .4, v = -d / 2 + .71 * t; Path2D p = new Path2D.Double(); p.moveTo(x, y + d / 2 - t / 2); p.lineTo(x, y + v); p.moveTo(x - k, y + v + k); p.lineTo(x, y + v); p.lineTo(x + k, y + v + k); g.fill(new BasicStroke((float) t, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER).createStrokedShape(p)); }
    /** 环岛铁路线路图：位置与地图方位一致，本站为红点、反白站名。 */
    static void ring(Graphics2D g, int W, int H, String here, double px) {
        double x0 = W * .1, x1 = W * .9, y0 = H / 2.0 - 34, y1 = H / 2.0 + 34; g.setStroke(new BasicStroke(9)); g.draw(new RoundRectangle2D.Double(x0, y0, x1 - x0, y1 - y0, 68, 68)); text(g, "环岛铁路", W / 2.0, H / 2.0, px); int[][] at = {{1, 1}, {2, 1}, {2, 0}, {1, 0}, {0, 0}, {0, 1}};
        for (int i = 0; i < 6; i++) { String s = (String) STATION[i][0]; boolean me = s.equals(here); double x = W * (.2 + .3 * at[i][0]), y = at[i][1] == 1 ? y1 : y0, ty = at[i][1] == 1 ? y1 + 45 : y0 - 45; if (me) { double w = outline(s, px).getBounds2D().getWidth() + 22; g.fill(new RoundRectangle2D.Double(x - w / 2, ty - 25, w, 50, 14, 14)); } dot(g, x, y, 13, me ? RED : BLUE); g.setColor(me ? BLUE : Color.WHITE); text(g, s, x, ty, px); g.setColor(Color.WHITE); }
        for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) { double x = W * (.5 + .15 * e), y = s > 0 ? y1 : y0; Path2D p = new Path2D.Double(); p.moveTo(x + 13 * s, y); p.lineTo(x - 9 * s, y - 13); p.lineTo(x - 9 * s, y + 13); p.closePath(); g.fill(p); }
    }
    /** 站点：白圈与圈心。 */
    static void dot(Graphics2D g, double x, double y, double r, Color c) { g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r)); double q = r * .58; g.setColor(c); g.fill(new Ellipse2D.Double(x - q, y - q, 2 * q, 2 * q)); g.setColor(Color.WHITE); }
    /** 全部牌面写入地图数据。 */
    static void paint() { for (Art a : ALL.values()) MapArt.cut(MapArt.quant(draw(a), null), a.id); }
}
