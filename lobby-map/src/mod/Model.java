package mod;

import lobby.*;
import java.util.*;

/** 海岛沙盘：读取成图后的高度与地表，按 1:22 缩成主楼西翼首层的立体模型。海面为真水，陆地以整块与半砖做半格缓坡；铁路、道路、河流与地标为按真实尺寸缩小的方块展示实体（标签 lobby_model）。须在全部场景完成后执行。 */
public final class Model {
    static final int S = 22, MX = -35, MZ = -73, CZ = 10, SEA = 83, X0 = -46, X1 = -20, Z0 = -86, Z1 = -60, NX = X1 - X0 + 1, NZ = Z1 - Z0 + 1; static final double RAIL = SEA + 2; static G g; static double[][] top;
    static double mx(double x) { return MX + .5 + x / S; } static double mz(double z) { return MZ + .5 + (z - CZ) / S; }
    static int col(double x) { return (int) Math.floor(mx(x)) - X0; } static int row(double z) { return (int) Math.floor(mz(z)) - Z0; }
    static boolean in(int i, int j) { return i >= 0 && j >= 0 && i < NX && j < NZ; }
    /** 沙盘上某处的顶面高度，海上为水面。 */
    static double ground(double x, double z) { int i = col(x), j = row(z); return in(i, j) && top[i][j] > 0 ? top[i][j] : SEA + .89; }
    /** 真实高度换算为高出海岸的格数，低处略放大，取半格。 */
    static double lift(double h) { return Math.min(4.5, Math.round(Math.pow(Math.max(0, h - 64) / 100, .8) * 11) / 2.0); }

    public static void after(G gg, Terrain t) { g = gg; top = new double[NX][NZ]; land(t); lines(t); marks(); glow(); }

    // ---------- 地形 ----------
    static boolean isle(double x, double z) { for (Plan.Isle q : Plan.ISLES) if (Math.hypot((x - q.x()) / (q.rx() * 1.6 + 4), (z - q.z()) / (Math.max(q.rx(), q.rz()) * 1.6 + 4)) < 1) return true; return false; }
    static void land(Terrain t) {
        boolean[][] busy = new boolean[NX][NZ], track = new boolean[NX][NZ]; Spline r = Plan.rail(); for (int k = 0; k < r.n; k++) for (int a = -6; a <= 6; a += 6) for (int b = -6; b <= 6; b += 6) { int i = col(r.x[k] + a), j = row(r.z[k] + b); if (in(i, j)) { busy[i][j] = true; if (t.railKind[k] != 2) track[i][j] = true; } } for (Plan.Road q : Plan.ROADS) for (int k = 0; k < q.sp.n; k++) { int i = col(q.sp.x[k]), j = row(q.sp.z[k]); if (in(i, j)) busy[i][j] = true; } for (Plan.Plot q : Plan.PLOTS) if (in(col(q.x()), row(q.z()))) busy[col(q.x())][row(q.z())] = true;
        for (int i = 0; i < NX; i++) for (int j = 0; j < NZ; j++) {
            double wx = (i + X0 - MX - .5) * S, wz = (j + Z0 - MZ - .5) * S + CZ; int n = 0, land = 0, tree = 0, rock = 0, sand = 0, crop = 0; double h = 0; Map<String, Integer> kind = new TreeMap<>();
            for (int a = 1; a < S; a += 2) for (int b = 1; b < S; b += 2) { int x = (int) Math.floor(wx + a), z = (int) Math.floor(wz + b); n++; if (!G.in(x, z)) continue; if (t.coast[G.col(x, z)] <= 0 && g.hi(x, z) < 63 || isle(x, z)) continue; land++; h += g.hi(x, z); String m = G.name(g.get(x, g.top(x, z), z)); if (m.contains("leaves")) { tree++; kind.merge(m.contains("spruce") ? "spruce" : m.contains("cherry") ? "cherry" : "oak", 1, Integer::sum); } else if (m.contains("sand") && h / land < 68) sand++; else if (m.matches("wheat|farmland|carrots|potatoes|beetroots|allium|cornflower|sunflower|hay_block|sweet_berry_bush")) crop++; else if (m.matches(".*(stone|andesite|tuff|cobble|gravel|deepslate).*") && (g.occ(x, z) & (G.ROAD | G.PLAZA | G.RAIL | G.BUILD)) == 0) rock++; }
            if (land < n * .4) continue; double v = lift(h / land), cx = wx + S / 2.0, cz = wz + S / 2.0; boolean pave = false; for (Plan.Pad p : Plan.PADS) if (!p.soft() && p.dist(cx, cz) <= 3) { v = lift(p.y()); pave |= p.id().matches("spawn|fore|main|harbor"); } if (track[i][j]) v = Math.min(v, 1);
            String m = pave ? "polished_diorite" : sand > land * .45 ? "smooth_sandstone" : rock > land * .3 && v >= 2 ? "andesite" : crop > land * .3 ? "lime_wool" : "green_wool"; boolean wood = m.equals("green_wool") && tree > land * .38 && !busy[i][j]; if (wood) v = Math.floor(v); String cap = m.equals("green_wool") ? "moss_block" : m;
            int x = i + X0, z = j + Z0, full = (int) Math.floor(v); for (int y = 0; y <= full; y++) g.set(x, SEA + y, z, y == full || full < 3 ? cap : "stone"); if (v > full) g.set(x, SEA + full + 1, z, m + "_slab"); top[i][j] = SEA + 1 + v; if (wood) g.set(x, SEA + full + 1, z, kind.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey() + "_sapling"); }
    }

    /** 沙盘上空隔四格布一处不可见光源，让整座岛受光均匀。 */
    static void glow() { for (int i = 1; i < NX; i += 4) for (int j = 1; j < NZ; j += 4) { int y = (int) Math.max(SEA + 4, Math.ceil(top[i][j]) + 1); if (g.air(i + X0, y, j + Z0)) g.set(i + X0, y, j + Z0, "light[level=15]"); } }

    // ---------- 缩微件 ----------
    /** 缩微件画笔：原点为世界坐标，y 为沙盘上的底面高度，k 为一格真实长度在沙盘上的长度，yaw 为绕竖轴的转角。各部件的位置与尺寸都用真实格数。 */
    record Mini(double x, double y, double z, double k, double yaw) {
        /** 直立方块：底面中心与宽、高、深。 */
        Mini box(double cx, double y0, double cz, double w, double h, double d, String b) { return beam(cx, y0 + h / 2, cz, w, h, d, 0, 0, b); }
        /** 近似八边形的柱体：两个方块错开 45°。 */
        Mini oct(double cx, double y0, double cz, double w, double h, String b) { box(cx, y0, cz, w, h, w, b); return beam(cx, y0 + h / 2 - .02, cz, w, h - .04, w, 45, 0, b); }
        /** 任意摆放的方块：中心、尺寸、绕竖轴与绕进深轴的转角。 */
        Mini beam(double cx, double cy, double cz, double w, double h, double d, double turn, double roll, String b) {
            double a = Math.toRadians(yaw); Txt.block(g, "lobby_model", x + k * (cx * Math.cos(a) + cz * Math.sin(a)), y + k * cy, z + k * (cz * Math.cos(a) - cx * Math.sin(a)), k * w, k * h, k * d, yaw + turn, roll, b, "brightness:{sky:12,block:14},view_range:0.6f,"); return this; }
    }
    static Mini at(double x, double z, double zoom) { return at(x, z, zoom, 0); }
    static Mini at(double x, double z, double zoom, double yaw) { return new Mini(mx(x), ground(x, z), mz(z), zoom / S, yaw); }
    static Mini up(Mini m, double y) { return new Mini(m.x, m.y + y, m.z, m.k, m.yaw); }

    // ---------- 铁路、道路、河流 ----------
    static double heading(double dx, double dz) { return Math.toDegrees(Math.atan2(-dz, dx)); }
    /** 沿曲线从 a 到 b 铺一条连续的带子。y 小于 0 时贴地：先求在整个带宽内不低于地形、坡度不超过 45° 的包络线，台地换级处成为斜坡，再化简为尽量长的直段；y 大于 0 时保持定高，悬空处立桥墩。 */
    static void ribbon(Spline r, int a, int b, double w, double h, String block, double y) {
        int n = b - a + 1; double[] X = new double[n], Y = new double[n], Z = new double[n]; for (int i = 0; i < n; i++) { int k = Math.floorMod(a + i, r.n); X[i] = mx(r.x[k]); Z[i] = mz(r.z[k]); Y[i] = y; if (y < 0) for (int e = -1; e <= 1; e++) Y[i] = Math.max(Y[i], ground(r.x[k] - r.dz[k] * e * w * S / 2, r.z[k] + r.dx[k] * e * w * S / 2)); }
        if (y < 0) for (int s = 1; s >= -1; s -= 2) for (int i = 1; i < n; i++) { int u = s > 0 ? i : n - 1 - i, v = u - s; Y[u] = Math.max(Y[u], Y[v] - Math.hypot(X[u] - X[v], Z[u] - Z[v])); }
        for (int i = 0, j; i < n - 1; i = j) {
            for (j = i + 1; j < n - 1; j++) { double dx = X[j + 1] - X[i], dy = Y[j + 1] - Y[i], dz = Z[j + 1] - Z[i], l = Math.hypot(dx, dz); boolean ok = l < 3; for (int c = i + 1; c <= j && ok; c++) { double q = ((X[c] - X[i]) * dx + (Z[c] - Z[i]) * dz) / (l * l); ok = Math.hypot(X[c] - X[i] - q * dx, Z[c] - Z[i] - q * dz) < .08 && Math.abs(Y[c] - Y[i] - q * dy) < .03; } if (!ok) break; }
            double dx = X[j] - X[i], dy = Y[j] - Y[i], dz = Z[j] - Z[i], l = Math.hypot(dx, dz), cx = (X[i] + X[j]) / 2, cy = (Y[i] + Y[j]) / 2, cz = (Z[i] + Z[j]) / 2; if (!in((int) Math.floor(cx) - X0, (int) Math.floor(cz) - Z0)) continue; new Mini(cx, cy, cz, 1, heading(dx, dz)).beam(0, h / 2, 0, Math.hypot(l, dy) + w * .35, h, w, 0, Math.toDegrees(Math.atan2(dy, l)), block);
            double u = top[(int) Math.floor(cx) - X0][(int) Math.floor(cz) - Z0]; if (y > 0 && cy - Math.max(u, SEA + .89) > .2) new Mini(cx, Math.max(u, SEA + .89), cz, 1, 0).box(0, 0, 0, .14, cy - Math.max(u, SEA + .89), .14, "smooth_sandstone"); }
    }
    static void lines(Terrain t) {
        Spline r = Plan.rail(); int n = r.n; for (int i = 0; i < n; i++) { if (t.railKind[i] == 2 || t.railKind[Math.floorMod(i - 1, n)] != 2) continue; int j = i; while (t.railKind[(j + 1) % n] != 2) j++; int a = portal(r, i, -1), b = portal(r, j, 1); ribbon(r, a, b, .36, .1, "gray_concrete", RAIL); }
        for (Plan.Road q : Plan.ROADS) if (!q.id.matches("backE|alley")) ribbon(q.sp, 0, q.sp.n - 1, .2, .05, "smooth_sandstone", -1); ribbon(Plan.river(), 0, Plan.river().n - 1, .5, .07, "light_blue_concrete", -1);
    }
    /** 铁路进山处：自明线端点 k 向山里延伸到地面高过轨道为止，在那里立石砌洞口，返回轨道的终点。 */
    static int portal(Spline r, int k, int step) {
        int e = k; while (Math.abs(e - k) < 60 && ground(r.x[Math.floorMod(e, r.n)], r.z[Math.floorMod(e, r.n)]) < RAIL + .4) e += step; int c = Math.floorMod(e, r.n); System.err.printf("  沙盘铁路洞口 (%.0f, %.0f) 地面高出轨道 %.1f%n", r.x[c], r.z[c], ground(r.x[c], r.z[c]) - RAIL); if (ground(r.x[c], r.z[c]) < RAIL + .4) return k;
        new Mini(mx(r.x[c]), RAIL, mz(r.z[c]), 1, heading(r.dx[c], r.dz[c])).box(0, 0, 0, .16, .6, .74, "stone_bricks").box(0, .1, 0, .2, .36, .42, "black_concrete"); return e;
    }

    // ---------- 地标 ----------
    static final String Q = "smooth_quartz", TEAL = "waxed_oxidized_cut_copper", GOLD = "gold_block", GLASS = "light_blue_stained_glass";
    static void marks() {
        hall(); town(); shore(); sky(); isles();
    }
    static void hall() {
        Mini m = at(0, -48, 1); m.box(0, 0, -34, 118, 1.5, 68, "smooth_sandstone").box(0, 1, -32, 36, 15, 52, Q).box(0, 16, -32, 36, 5, 52, TEAL).box(0, 21, -32, 29, 5, 52, TEAL).box(0, 26, -32, 17, 4, 52, TEAL).box(0, 9, -5.6, 27, 15, 1.4, GLASS).box(0, 10, -5, 11, 11, 1.4, "white_concrete").box(0, 1, -2, 36, 7, 5, Q).box(0, 1, -63, 18, 9, 10, GLASS);
        for (int s = -1; s <= 1; s += 2) m.box(33 * s, 1, -25, 31, 15, 31, Q).box(33 * s, 16, -25, 33, 3.4, 33, TEAL).box(33 * s, 19.4, -25, 25, 3, 25, TEAL).box(33 * s, 22.4, -25, 12, 4, 12, GLASS).oct(52 * s, 1, -13, 10.5, 28, Q).oct(52 * s, 29, -13, 11.5, 4, TEAL).oct(52 * s, 33, -13, 6.5, 3, TEAL).box(52 * s, 36, -13, 2.4, 4, 2.4, GOLD);
        m.box(0, 27, -33, 17, 10, 17, Q).oct(0, 37, -33, 12.8, 13, Q).oct(0, 50, -33, 14.5, 5, TEAL).oct(0, 55, -33, 9, 4, TEAL).box(0, 59, -33, 3.6, 10, 3.6, GOLD);
        // 出生圆亭
        m = at(0, 4, 1.15); m.oct(0, 0, 0, 24, 1.2, Q); for (int i = 0; i < 6; i++) { double a = Math.toRadians(i * 60 + 30); m.box(Math.sin(a) * 9.5, 1, Math.cos(a) * 9.5, 2, 8, 2, Q); } m.oct(0, 9, 0, 21, 2.2, Q).oct(0, 11, 0, 18, 4, TEAL).oct(0, 15, 0, 11, 3, TEAL).box(0, 18, 0, 3.4, 6, 3.4, GOLD);
    }
    /** 街屋：墙体与人字屋顶；屋顶是绕进深轴转 45° 的方梁，下半截藏在墙内。 */
    static void town() {
        String[] wall = {"white_concrete", "white_terracotta", "pink_concrete", "yellow_terracotta"}, roof = {"red_terracotta", "acacia_planks", "bricks", "red_terracotta"}; int n = 0;
        for (Plan.Plot q : Plan.PLOTS) { double f = switch (q.face()) { case "south" -> 0; case "west" -> -90; case "north" -> 180; default -> 90; }, h = 8.5; n++; boolean tall = q.id().equals("H0"); Mini m = at(q.x(), q.z(), 1.12, f); m.box(0, 0, -q.d() / 2.0, q.w(), h, q.d(), wall[n % 4]); if (tall) { m.box(0, h, -q.d() / 2.0, 7, 14, 7, "smooth_sandstone").box(0, h + 14, -q.d() / 2.0, 8.5, 3, 8.5, TEAL).box(0, h + 17, -q.d() / 2.0, 4, 4, 4, TEAL); continue; } double a = (q.w() + 1.5) / Math.sqrt(2); m.beam(0, h, -q.d() / 2.0, a, a, q.d() + 1.5, 0, 45, roof[n / 3 % 4]); }
        // 车站：蓝顶小站房，朝向随轨道
        double[][] st = {{33, 49}, {104, 99}, {167, -48}, {39, -123}, {-151, -14}, {-131, 106}}; Spline r = Plan.rail(); for (double[] p : st) { int k = r.nearest(p[0], p[1]); double y = Math.max(ground(p[0], p[1]), RAIL - .1); new Mini(mx(p[0]), y, mz(p[1]), 1.3 / S, heading(r.dx[k], r.dz[k])).box(0, 0, 0, 17, 5, 6, "white_concrete").box(0, 5, 0, 20, 1.8, 9, "blue_concrete"); }
        // 列车：中央广场站驶向港湾
        int k = r.nearest(62, 60); for (int i = 0; i < 4; i++) { int c = Math.floorMod(k - i * 34, r.n); new Mini(mx(r.x[c]), RAIL + .1, mz(r.z[c]), 1.45 / S, heading(r.dx[c], r.dz[c])).box(0, 0, 0, 10, 4, 5, i == 0 ? "yellow_concrete" : "red_concrete").box(0, 4, 0, 10, 1, 5, "white_concrete"); }
        at(-108, -86, 1).box(0, 0, 0, 24, 8, 15, GLASS).box(0, 8, 0, 15, 4, 9, GLASS); Mini w = at(-178, 90, 1.5); w.oct(0, 0, 0, 7, 12, "white_concrete").oct(0, 12, 0, 6, 3.5, "red_terracotta").beam(0, 12, 5, 27, 2.6, .8, 0, 25, "white_wool").beam(0, 12, 5, 27, 2.6, .8, 0, 115, "white_wool");
        w = at(-114, -56, 1); w.box(0, 0, 0, 37, .6, 37, "smooth_sandstone"); for (int i = 0; i < 3; i++) { double s = 36 - i * 11; for (int e = -1; e <= 1; e += 2) w.box(e * s / 2, 0, 0, 2.6, 4, s, "moss_block").box(0, 0, e * s / 2, s, 4, 2.6, "moss_block"); } w.box(0, 0, 0, 6, 7, 6, TEAL);
        at(97, -74, 1).box(0, 0, 0, 44, .8, 44, "lime_wool").beam(0, .3, 0, 44, .9, 44, 45, 0, "lime_wool").box(-24, 0, 0, 5, 9, 18, Q);
    }
    static void shore() {
        Mini m = at(-152, 124, 1); m.box(0, 0, -8, 52, 7, 18, Q).box(0, 7, -9, 44, 5, 15, Q).box(0, 12, -10, 34, 5, 12, Q).box(0, 17, -10, 36, 2.4, 14, TEAL).box(0, 19.4, -10, 24, 2.4, 9, TEAL).box(0, 19, -10, 7, 8, 7, Q).box(0, 27, -10, 8.5, 3, 8.5, TEAL).box(0, 0, 15, 28, .8, 10, "light_blue_concrete");
        // 栈桥与摩天轮
        m = new Mini(mx(0), SEA + 1.02, mz(130), 1d / S, 0); m.box(0, 1, 32, 11, 1.4, 66, "oak_planks").box(0, .6, 75, 34, 2, 30, "oak_planks"); m = new Mini(mx(0), SEA + 1.12, mz(205), 1.35 / S, 0); String[] c = {"red", "orange", "yellow", "lime", "light_blue", "purple"}; for (int i = 0; i < 12; i++) { double a = Math.toRadians(i * 30), b = Math.toRadians(i * 30 + 15); m.beam(Math.sin(b) * 15.5, 22 + Math.cos(b) * 15.5, 0, 8.6, 1.1, 1.6, 0, -(i * 30 + 15), "white_concrete").box(Math.sin(a) * 16, 20 + Math.cos(a) * 16, 0, 3.6, 3.6, 3.6, c[i % 6] + "_concrete"); if (i < 6) m.beam(0, 22, 0, 31, .7, .7, 0, i * 30, "white_concrete"); } for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) m.beam(5 * e, 11, 3 * s, 25, 1.4, 1.4, 0, 64 * -e, Q); m.beam(0, 22, 0, 3.4, 3.4, 8, 0, 45, GOLD);
        m = at(213, 180, 1.5); for (int i = 0; i < 5; i++) m.oct(0, i * 4, 0, 8.6 - i * .6, 4, i % 2 == 0 ? "white_concrete" : "red_concrete"); m.oct(0, 20, 0, 8, .8, Q).box(0, 20.8, 0, 4.6, 3.6, 4.6, "ochre_froglight").oct(0, 24.4, 0, 6.4, 1.6, TEAL).box(0, 26, 0, 3, 2, 3, TEAL);
        // 帆船与小艇
        ship(120, 155, 1.7, 0); for (double[] q : new double[][]{{60, 176, 30}, {160, 190, -40}, {-70, 172, 200}, {-140, 190, 20}, {190, 218, 75}, {-205, 170, 120}}) new Mini(mx(q[0]), SEA + .84, mz(q[1]), 1.6 / S, q[2]).box(0, 0, 0, 8, 1.8, 3, "white_concrete").box(.5, 1.8, 0, 5, 7, .5, "white_wool");
        for (int i = 0; i < 6; i++) { double x = new double[]{-84, -62, -46, 28, 46, 64}[i], z = 132; Mini u = at(x, z, 1.5); u.box(0, 0, 0, .7, 4, .7, "oak_planks").oct(0, 4, 0, 5.4, 1, c[i] + "_wool"); }
    }
    static void ship(double x, double z, double e, double yaw) { Mini m = new Mini(mx(x), SEA + .8, mz(z), e / S, yaw); m.box(0, 0, 0, 26, 4.5, 7.5, "spruce_planks").box(-10, 4.5, 0, 6.5, 3, 7.5, "spruce_planks").beam(15, 5, 0, 9, 1, 1, 0, 24, "spruce_planks"); for (int s = -1; s <= 1; s += 2) m.box(5.5 * s, 4.5, 0, 1, 19 - s, 1, "dark_oak_planks").box(5.5 * s + .9, 8, 0, .8, 6.5, 11, "white_wool").box(5.5 * s + .9, 15.4, 0, .8, 4.6, 8.5, "white_wool"); }
    /** 两只热气球与瀑布。 */
    static void sky() {
        String[][] c = {{"orange_wool", "yellow_wool"}, {"light_blue_wool", "white_wool"}}; double[][] p = {{192.5, -113.5, 1.1}, {-208.5, 147.5, .55}}; for (int i = 0; i < 2; i++) { Mini m = up(at(p[i][0], p[i][1], 1.5), p[i][2]); m.box(0, 0, 0, 4, 3, 4, "oak_planks").oct(0, 6, 0, 7.5, 3.2, c[i][1]).oct(0, 9.2, 0, 13, 4, c[i][0]).oct(0, 13.2, 0, 13.4, 3, c[i][1]).oct(0, 16.2, 0, 12.4, 3.4, c[i][0]).oct(0, 19.6, 0, 7, 2.4, c[i][1]); for (int s = -1; s <= 1; s += 2) m.box(1.7 * s, 3, 0, .35, 3.4, .35, "oak_planks"); }
    }
    static void isles() {
        for (Plan.Isle q : Plan.ISLES) { if (!in(col(q.x()), row(q.z()))) continue; Mini m = new Mini(mx(q.x()), SEA + .8, mz(q.z()), 1d / S, -q.rot()); double w = q.rx() * 1.7, d = q.rz() * 1.7, h = q.h() * 1.15 + 1; switch (q.kind()) { case "stack" -> m.oct(0, 0, 0, w * .9, h + 6, "stone").box(0, h + 6, 0, w * .8, 1.4, w * .8, "moss_block"); case "hill" -> { m.box(0, 0, 0, w, 3.2, d * .8, "smooth_sandstone").box(0, 0, 0, w * .72, 3.3, d * 1.1, "smooth_sandstone").box(0, 3, 0, w * .78, h * .4, d * .66, "moss_block").box(w * .05, 3 + h * .4, 0, w * .42, h * .5, d * .4, "moss_block"); } default -> m.box(0, 0, 0, w * .9, 2.8, d * .5, "smooth_sandstone").beam(0, 1.3, 0, w * .6, 2.7, d * .6, 30, 0, "smooth_sandstone"); } }
    }

    /** 冬日版：草地积雪，林地换成灰白苔藓，树木保留。 */
    public static void winter(G g) {
        for (int x = X0; x <= X1; x++) for (int z = Z0; z <= Z1; z++) for (int y = SEA; y <= SEA + 6; y++) { String n = G.name(g.get(x, y, z)); if (n.equals("moss_block")) g.set(x, y, z, G.name(g.get(x, y + 1, z)).endsWith("sapling") ? "pale_moss_block" : "snow_block"); else if (n.matches("(green|lime)_wool")) g.set(x, y, z, "snow_block"); else if (n.matches("(green|lime)_wool_slab")) g.set(x, y, z, "white_wool_slab"); }
        g.ents.replaceAll(s -> s.contains("lobby_model") ? s.replaceAll("minecraft:(lime_wool|moss_block)", "minecraft:snow_block") : s);
    }
}
