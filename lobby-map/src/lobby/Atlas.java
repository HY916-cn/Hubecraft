package lobby;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import static lobby.Ink.*;

/**
 * 海岛地图：由方块网格描出海岸、台地、沙滩、河流、道路、树林与屋顶，画成度假区导览图；每个去处以自己的图标圆章标出并写上名称，环岛铁路与六座车站用列车一套标识。
 * 出生点与六座车站共用同一幅底图，只有“当前位置”不同。全幅包含整座主岛与近海小岛。
 */
final class Atlas {
    static final int W = 640, H = 512, S = 4, RIM = 15; static final double K = .955, CX = -2, CZ = -26;
    static double px(double x) { return W / 2.0 + (x - CX) * K; } static double pz(double z) { return H / 2.0 + (z - CZ) * K; }

    // ---------- 逐列读取 ----------
    static final int N = G.SX, M = G.SZ; static final String SKIP = "light|barrier|.*lantern|iron_chain|chain|.*_rod|.*_button|.*_carpet|.*banner|.*_bars|short_grass|tall_grass|fern|large_fern|.*tulip|dandelion|poppy|.*bluet|.*daisy|cornflower|allium|.*orchid|lily.*|.*_petals|sugar_cane|bamboo|vine|.*vines.*|kelp.*|seagrass|tall_seagrass|snow|.*candle|.*_head|potted_.*|flower_pot|ladder|.*rail|torch|.*_torch|.*sign|dead_bush|.*bush|cobweb|scaffolding|glow_lichen";
    final G g; final boolean winter; final float[] land = new float[N * M], sand = new float[N * M], rock = new float[N * M], wood = new float[N * M], path = new float[N * M], trail = new float[N * M], fresh = new float[N * M], floe = new float[N * M], high = new float[N * M]; final int[] roof = new int[N * M], top = new int[N * M], deck = new int[N * M]; final String[] leaf = new String[N * M];
    /** 迷宫树篱的记号，画成绿篱而不是屋顶。 */
    static final int HEDGE = 64;
    Atlas(G g, boolean winter) { this.g = g; this.winter = winter; scan(); }
    static int id(int x, int z) { return (z - G.Z0) * N + x - G.X0; }
    void scan() {
        Map<String, Boolean> skip = new HashMap<>(); for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) {
            int i = id(x, z), gy = g.hi(x, z), occ = g.occ(x, z), y = G.Y1; while (y > G.Y0) { if (!g.air(x, y, z)) { String n = G.name(g.get(x, y, z)); if (n.endsWith("_leaves") || n.endsWith("mushroom_block")) { if (leaf[i] == null) leaf[i] = n; } else if (!skip.computeIfAbsent(n, q -> q.matches(SKIP))) { if (!(leaf[i] != null && n.matches(".*(_log|_wood|_stem)") && y > gy + 1)) break; } } y--; }
            var st = g.get(x, y, z); int c = st.getBlock().defaultMapColor().id; top[i] = y; String n = G.name(st); boolean wet = n.matches("water|.*ice|bubble_column"), sea = gy < G.SEA && (occ & G.WATER) == 0; high[i] = Math.max(gy, 58);
            if ((occ & G.WATER) != 0 && wet) { land[i] = 1; fresh[i] = 1; } else if (!sea) land[i] = 1; else if (y >= G.SEA && (n.matches("snow_block|.*ice|powder_snow") || winter && n.equals("water") && !G.name(g.get(x, G.SEA - 1, z)).equals("water"))) floe[i] = 1; else if (!wet && y >= G.SEA) deck[i] = c;
            if (land[i] == 1 && fresh[i] == 0) {
                var sf = g.get(x, gy, z); int q = sf.getBlock().defaultMapColor().id; String s = G.name(sf); boolean up = y >= gy + 3 && !wet, way = (occ & (G.ROAD | G.PLAZA)) != 0 && (occ & G.TUNNEL) == 0 && !up;
                if (x >= -132 && x <= -96 && z >= -74 && z <= -38) { if (leaf[i] != null) { roof[i] = HEDGE; leaf[i] = null; } else trail[i] = 1; } else if (way && (occ & G.PLAZA) != 0 && s.matches("water|.*ice")) fresh[i] = 1; else if (way && !((occ & G.ROAD) == 0 && s.matches("grass_block|moss_block|snow_block|podzol"))) { if (s.matches("packed_mud|mud_bricks|dirt_path|coarse_dirt|rooted_dirt|gravel")) trail[i] = 1; else path[i] = 1; }
                else if (q == 2 && gy <= 68 && (occ & G.BUILD) == 0) sand[i] = 1; else if ((q == 11 || q == 59 || q == 9 || q == 44) && (occ & (G.BUILD | G.RAIL)) == 0) rock[i] = 1;
                if (leaf[i] != null) wood[i] = 1; if (up && roof[i] == 0 && (occ & (G.BUILD | G.KEEP | G.PLAZA)) != 0) roof[i] = c; }
        }
        // 去掉零碎的小构件，只留成片的屋顶、栈桥与浮冰
        int[] ice = new int[N * M]; for (int i = 0; i < ice.length; i++) ice[i] = (int) floe[i]; for (int[] m : new int[][]{roof, deck, ice}) { boolean[] seen = new boolean[N * M]; int[] q = new int[N * M]; for (int i = 0; i < m.length; i++) { if (m[i] == 0 || seen[i]) continue; int a = 0, b = 0; q[b++] = i; seen[i] = true; while (a < b) { int j = q[a++]; int x = j % N, z = j / N; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int u = x + d[0], v = z + d[1]; if (u < 0 || v < 0 || u >= N || v >= M) continue; int n = v * N + u; if (m[n] != 0 && !seen[n]) { seen[n] = true; q[b++] = n; } } } if (b < (m == roof ? 26 : m == deck ? 10 : 60)) for (int j = 0; j < b; j++) m[q[j]] = 0; } }
        for (int i = 0; i < ice.length; i++) floe[i] = ice[i];
    }
    /** 高斯模糊，r 为标准差（格）。 */
    static float[] blur(float[] s, double r) { int n = (int) Math.ceil(r * 3); double[] w = new double[2 * n + 1]; double t = 0; for (int i = -n; i <= n; i++) t += w[i + n] = Math.exp(-i * i / (2 * r * r)); float[] a = new float[s.length], o = new float[s.length]; for (int z = 0; z < M; z++) for (int x = 0; x < N; x++) { double v = 0; for (int i = -n; i <= n; i++) v += w[i + n] * s[z * N + Math.max(0, Math.min(N - 1, x + i))]; a[z * N + x] = (float) (v / t); } for (int z = 0; z < M; z++) for (int x = 0; x < N; x++) { double v = 0; for (int i = -n; i <= n; i++) v += w[i + n] * a[Math.max(0, Math.min(M - 1, z + i)) * N + x]; o[z * N + x] = (float) (v / t); } return o; }
    static double at(float[] s, double x, double z) { x -= G.X0 + .5; z -= G.Z0 + .5; int i = (int) Math.floor(x), j = (int) Math.floor(z); if (i < 0 || j < 0 || i >= N - 1 || j >= M - 1) return s[Math.max(0, Math.min(M - 1, j)) * N + Math.max(0, Math.min(N - 1, i))]; double u = x - i, v = z - j; return (s[j * N + i] * (1 - u) + s[j * N + i + 1] * u) * (1 - v) + (s[(j + 1) * N + i] * (1 - u) + s[(j + 1) * N + i + 1] * u) * v; }

    // ---------- 底图 ----------
    BufferedImage base; 
    void paint() {
        float[] la = blur(land, 1.1), sa = blur(sand, 1.2), ro = blur(rock, 1.6), wo = blur(wood, 2.2), pa = blur(path, .75), tr = blur(trail, .7), fr = blur(fresh, .8), ice = blur(floe, 1.3), hi = blur(high, 1.5), far = blur(land, 7), wide = blur(land, 15); int w = W * S, h = H * S; base = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); int[] o = new int[w * h];
        int deep = rgb(map(31, 1)), mid = rgb(map(31, 2)), shoal = rgb(map(31, 3)), foam = rgb(IVORY), dune = rgb(SAND), wet = rgb(map(2, 2)), road = rgb(IVORY), kerb = rgb(map(13, 1)), lane = rgb(map(2, 2)), stream = rgb(map(17, 3)), bank = rgb(map(17, 1)); int snow = rgb(WHITE), rime = rgb(map(17, 3)); int[] lawn = {rgb(map(27, 2)), rgb(map(27, 3)), rgb(map(1, 2)), rgb(map(1, 3))}, crag = {rgb(map(11, 2)), rgb(map(11, 3)), rgb(map(22, 2)), rgb(map(3, 2))}, floor = {rgb(map(27, 1)), rgb(map(27, 1)), rgb(map(27, 2)), rgb(map(27, 3))};
        if (winter) { lawn = new int[]{rgb(map(9, 3)), rgb(PEARL), rgb(map(8, 2)), rgb(WHITE)}; crag = new int[]{rgb(map(9, 1)), rgb(map(9, 2)), rgb(map(9, 3)), rgb(map(3, 3))}; floor = new int[]{rgb(map(61, 1)), rgb(map(61, 2)), rgb(map(9, 3)), rgb(PEARL)}; dune = rgb(map(14, 3)); wet = rgb(map(14, 2)); bank = rgb(map(9, 3)); road = rgb(map(2, 3)); }
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            double x = (((i + .5) / S) - W / 2.0) / K + CX, z = (((j + .5) / S) - H / 2.0) / K + CZ, l = at(la, x, z); int c; if (l < .5) { double e = winter ? at(ice, x, z) : 0; c = e > .5 ? snow : e > .34 ? rime : l > .34 ? foam : at(far, x, z) > .09 ? shoal : at(wide, x, z) > .10 ? mid : deep; } else {
                double y = at(hi, x, z), sx = at(hi, x + 1.2, z) - at(hi, x - 1.2, z), sz = at(hi, x, z + 1.2) - at(hi, x, z - 1.2), lit = (sx + sz) * .5; int t = y < 72 ? 3 : y < 104 ? 3 : 2; t += lit > .9 ? 0 : lit < -1.7 ? -2 : lit < -.75 ? -1 : 0; if (lit > 1.5) t = Math.min(3, t + 1); t = Math.max(0, Math.min(3, t)); c = at(sa, x, z) > .5 ? lit < -.6 ? wet : dune : at(ro, x, z) > .5 ? crag[t] : at(wo, x, z) > .42 ? floor[t] : lawn[t];
                double f = at(fr, x, z), p = at(pa, x, z), q = at(tr, x, z); if (f > .5) c = f < .62 ? bank : stream; if (p + q > .48) c = p > q ? road : lane; else if (p + q > .28 && f < .5) c = kerb; }
            o[j * w + i] = c; }
        base.setRGB(0, 0, w, h, o, 0, w); Ink k = new Ink(base); waves(k, la); roofs(k); trees(k, wo, pa); rail(k); k.g.dispose();
    }
    static int rgb(Color c) { return c.getRGB() & 0xffffff; }
    /** 海面上的浪纹。 */
    void waves(Ink k, float[] la) { for (int j = 0; j < 20; j++) for (int i = 0; i < 24; i++) { double x = 14 + i * 27 + (j % 2) * 13 + (G.rnd(i, 1, j, 41) - .5) * 9, y = 14 + j * 26 + (G.rnd(i, 2, j, 41) - .5) * 8, wx = (x - W / 2.0) / K + CX, wz = (y - H / 2.0) / K + CZ; boolean ok = true; for (int d = -12; d <= 12; d += 4) ok &= at(la, wx + d, wz) < .02 && at(la, wx, wz + d * .8) < .02 && deck[Math.floorMod(id((int) wx + d, (int) wz), N * M)] == 0; if (!ok) continue; Path2D p = new Path2D.Double(); p.moveTo(x - 7, y); p.quadTo(x - 3.5, y - 3.4, x, y); p.quadTo(x + 3.5, y - 3.4, x + 7, y); k.line(p, map(31, 3), 1.5); } }
    /** 屋顶与栈桥：按格描出，朝西北的坡亮、朝东南的坡暗，外缘深色描边并带落影。 */
    void roofs(Ink k) {
        for (int pass = 0; pass < 3; pass++) for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { int i = id(x, z); boolean r = roof[i] != 0, d = deck[i] != 0; if (!r && !d) continue; double u = px(x), v = pz(z); if (roof[i] == HEDGE) { if (pass == 2) k.fill(new Rectangle2D.Double(u, v, K + .06, K + .06), winter ? map(8, 2) : map(7, G.rnd(x, 1, z, 5) < .3 ? 2 : 1)); continue; } if (u < -4 || v < -4 || u > W + 4 || v > H + 4) continue;
            if (pass == 0) { if (r) k.fill(new Rectangle2D.Double(u + 1.4, v + 1.8, K + .1, K + .1), winter ? map(9, 1) : map(27, 0)); } else if (pass == 1) k.fill(new Rectangle2D.Double(u - .9, v - .9, K + 1.8, K + 1.8), r ? map(29, 3) : map(26, 1)); else { int c = r ? roof[i] : deck[i], t = 2; if (r) { int s = top[id(x + 1, z)] - top[id(x - 1, z)] + top[id(x, z + 1)] - top[id(x, z - 1)]; t = s > 0 ? 3 : s < 0 ? 1 : 2; } k.fill(new Rectangle2D.Double(u, v, K + .06, K + .06), map(c, t)); } }
    }
    /** 树：按树种画成小树，云杉为尖塔形，樱花为粉色，棕榈与其他阔叶为圆冠。 */
    void trees(Ink k, float[] wo, float[] pa) {
        List<double[]> t = new ArrayList<>(); for (int j = 0; j < 86; j++) for (int i = 0; i < 108; i++) { double x = i * 6 + (j % 2) * 3 + (G.rnd(i, 3, j, 43) - .5) * 3.4, y = j * 6 + (G.rnd(i, 4, j, 43) - .5) * 3; double wx = (x - W / 2.0) / K + CX, wz = (y - H / 2.0) / K + CZ; if (!G.in((int) wx, (int) wz)) continue; int c = id((int) Math.floor(wx), (int) Math.floor(wz)); if (at(wo, wx, wz) < .4 || roof[c] != 0 || at(pa, wx, wz) > .2) continue; String n = leaf[c]; for (int d = 1; d < 5 && n == null; d++) for (int[] e : new int[][]{{d, 0}, {-d, 0}, {0, d}, {0, -d}}) if (n == null) n = leaf[Math.floorMod(c + e[0] + e[1] * N, N * M)]; if (n != null) t.add(new double[]{x, y, n.startsWith("spruce") ? 0 : n.startsWith("cherry") ? 1 : n.startsWith("jungle") ? 2 : n.contains("azalea") ? 3 : 4}); }
        t.sort(Comparator.comparingDouble(q -> q[1])); for (double[] q : t) { double x = q[0], y = q[1]; int c = (int) q[2]; if (c == 0) { k.fill(poly(x, y - 6.4, x + 4, y + 3.4, x - 4, y + 3.4), winter ? map(56, 0) : map(27, 0)); k.fill(poly(x - .4, y - 5, x + 2, y + 2.4, x - 2.8, y + 2.4), winter ? map(56, 1) : map(7, 1)); if (winter) k.fill(poly(x, y - 6.4, x + 2, y - 1.4, x + .4, y - 2.2, x - 1, y - .8, x - 2, y - 1.4), WHITE); } else { Color a = c == 1 ? map(20, winter ? 2 : 1) : winter ? map(61, 1) : map(27, 1), b = c == 1 ? map(20, 3) : winter ? map(61, 3) : c == 2 ? map(1, 3) : map(1, 1); k.fill(disc(x, y, 3.9), a).fill(disc(x - .8, y - 1, 2.6), b); if (winter) k.fill(disc(x - .6, y - 1.6, 2.1), WHITE); } }
    }
    /** 环岛铁路：海军蓝线身，象牙白枕木格。 */
    void rail(Ink k) { Spline s = Plan.rail(); Path2D p = new Path2D.Double(); for (int i = 0; i < s.n; i += 3) if (i == 0) p.moveTo(px(s.x[i]), pz(s.z[i])); else p.lineTo(px(s.x[i]), pz(s.z[i])); p.closePath(); k.line(p, IVORY, 7.6); k.line(p, NAVY, 5.4); k.g.setPaint(IVORY); k.g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[]{7, 6}, 0)); k.g.draw(p); }

    // ---------- 标注 ----------
    /** 去处：名称、圆章所在世界坐标、圆章半径、字号、名称在圆章的哪一侧（b 下 t 上 l 左 r 右）。 */
    record Mark(String name, double x, double z, double r, double px, char side) {}
    static final List<Mark> MARK = List.of(
        new Mark("主楼", 0, -88, 19, 23, 'b'), new Mark("集市小镇", 90, 4, 17, 21, 'b'), new Mark("山坡街", 143, -16, 15, 19, 'b'), new Mark("节庆草坪", 98, -78, 17, 21, 'b'), new Mark("港湾", 136, 138, 17, 21, 'r'), new Mark("沙滩", -30, 139, 17, 21, 'b'), new Mark("森林", -204, -112, 17, 21, 'b'), new Mark("海湾酒店", -158, 134, 17, 21, 'b'),
        new Mark("摩天轮", 0, 199, 17, 19, 'l'), new Mark("热气球", 192, -128, 17, 19, 'r'), new Mark("热气球", -211, 140, 17, 19, 'l'), new Mark("灯塔", 214, 178, 17, 19, 'r'), new Mark("瀑布跑酷", -108, -166, 16, 19, 'b'),
        new Mark("树篱迷宫", -108, -46, 13, 15, 'b'), new Mark("射箭场", -200, 38, 13, 15, 'b'), new Mark("植物温室", -107, -93, 13, 15, 'b'), new Mark("森林营地", -212, -44, 13, 15, 'b'), new Mark("水磨坊", -100, 22, 13, 15, 'b'), new Mark("酒庄", 217, 40, 13, 15, 'b'), new Mark("水上滑梯", 72, 137, 13, 15, 'l'), new Mark("排球场", -78, 142, 13, 15, 'b'), new Mark("划船赛道", 100, 170, 13, 15, 'b'), new Mark("跳水台", 200, 208, 13, 15, 'l'));
    /** 车站：名称、站牌相对站点的偏移（像素）。 */
    static final Object[][] STOP = {{"中央广场站", 0, 21}, {"港湾站", 0, 21}, {"山丘站", 38, 0}, {"后花园站", 0, -21}, {"林谷站", 0, 21}, {"沙滩站", 38, 0}};
    static final String FONT = "PingFangSC-Semibold";
    static Shape word(String s, double px, double x, double y) { Shape o = Ink.type(FONT, s, px, 0); Rectangle2D b = o.getBounds2D(), h = Ink.type(FONT, "国", px, 0).getBounds2D(); return move(o, x - b.getCenterX(), y - h.getCenterY()); }
    static void name(Ink k, String s, double px, double x, double y) { Shape o = word(s, px, x, y); k.line(o, NAVY, px * .27).fill(o, WHITE); }
    static void mark(Ink k, Mark m) { char side = MapArt.winter && m.name.equals("排球场") ? 'l' : m.side; String n = Board.RENAMED.getOrDefault(m.name, m.name); double x = px(m.x), y = pz(m.z), w = Ink.type(FONT, n, m.px, 0).getBounds2D().getWidth() / 2 + m.r + 5; Theme.badge(k, Theme.of(n), x, y, m.r); name(k, n, m.px, side == 'r' ? x + w : side == 'l' ? x - w : x, side == 'b' ? y + m.r + m.px * .5 + 3 : side == 't' ? y - m.r - m.px * .5 - 3 : y); }
    /** 车站：救生圈站点与海军蓝站名条；me 为看图者所在站，站名条换为珊瑚红。 */
    static void stop(Ink k, String n, double x, double y, double dx, double dy, boolean me) { double px = 14, w = Ink.type(FONT, n, px, 0).getBounds2D().getWidth() / 2 + 7; if (dx != 0) dx = Math.signum(dx) * (w + 16); Shape p = rr(x + dx - w, y + dy - 10, x + dx + w, y + dy + 10, 5); k.fill(grow(p, 1.6), IVORY).fill(p, me ? RED : map(25, 1)).fill(word(n, px, x + dx, y + dy), WHITE); k.fill(disc(x, y, 13), NAVY); Area ring = cut(disc(x, y, 12), disc(x, y, 6)); k.fill(ring, IVORY); for (int i = 0; i < 4; i++) k.fill(meet(ring, new Arc2D.Double(x - 16, y - 16, 32, 32, 23 + 90 * i, 44, Arc2D.PIE)), RED); k.fill(disc(x, y, 6), map(25, 1)).fill(disc(x, y, 2.4), IVORY); }
    /** 所在位置：珊瑚红图钉。 */
    static void pin(Ink k, double x, double y) { Shape p = join(disc(x, y - 22, 12), poly(x - 10.6, y - 16.4, x + 10.6, y - 16.4, x, y)); k.fill(grow(p, 2.4), WHITE).fill(p, RED).fill(disc(x, y - 22, 5), WHITE); }
    /** 罗盘：八角星，指北一角为珊瑚红。 */
    static void compass(Ink k, double x, double y, double r) { k.fill(disc(x, y, r), map(25, 1)).fill(cut(disc(x, y, r - 2.4), disc(x, y, r - 4)), SAND); for (int i = 0; i < 8; i++) { int j = i < 4 ? 2 * i + 1 : 2 * (i - 4); double a = Math.PI * j / 4 - Math.PI / 2, l = j % 2 == 0 ? r - 7 : r * .5, w = j % 2 == 0 ? r * .2 : r * .16, ca = Math.cos(a), sa = Math.sin(a); for (int s = -1; s <= 1; s += 2) k.fill(poly(x, y, x + ca * l, y + sa * l, x + Math.cos(a + s * Math.PI / 4) * w, y + Math.sin(a + s * Math.PI / 4) * w), j == 0 ? s < 0 ? RED : map(52, 2) : s < 0 ? IVORY : map(2, 1)); } Shape n = word("北", 15, x, y - r - 11); k.line(n, NAVY, 4).fill(n, WHITE); }
    /** 题签：海军蓝铭牌，四角内凹，黄铜细线，行首为度假岛圆章。 */
    static void title(Ink k, String s, double x, double y) { double px = 33, tw = Ink.type(Theme.SONG, s, px, 3).getBounds2D().getWidth(), w = tw + 78, h = 56; Shape p = plaque(x, y, x + w, y + h, 9); k.fill(move(p, 2, 3), map(31, 0)).fill(p, NAVY).fill(inset(p, 2), map(25, 1)).fill(cut(inset(p, 5), inset(p, 6.6)), SAND); Theme.badge(k, Theme.of("度假岛"), x + 37, y + h / 2, 21); Shape t = Ink.type(Theme.SONG, s, px, 3); k.fill(Ink.at(t, x + 64 + tw / 2, y + h / 2), IVORY); }
    static void rim(Ink k, int w, int h) { Shape o = new Rectangle2D.Double(0, 0, w, h); k.fill(cut(o, rr(12, 12, w - 12, h - 12, 9)), map(25, 1)).fill(cut(o, new Rectangle2D.Double(2.5, 2.5, w - 5, h - 5)), NAVY).fill(cut(rr(6, 6, w - 6, h - 6, 12), rr(7.8, 7.8, w - 7.8, h - 7.8, 11)), BRASS).fill(cut(rr(11, 11, w - 11, h - 11, 10), rr(14, 14, w - 14, h - 14, 8)), IVORY); }
    /** 成图：here 为看图者所在处，取“出生点”或站名。 */
    BufferedImage finish(String here) {
        BufferedImage im = new BufferedImage(W * S, H * S, BufferedImage.TYPE_INT_ARGB); im.createGraphics().drawImage(base, 0, 0, null); Ink k = new Ink(im); for (Mark m : MARK) mark(k, m); for (int i = 0; i < 6; i++) { Object[] q = Board.STATION[i]; double x = px((int) q[1]), y = pz((int) q[2]); boolean me = q[0].equals(here); stop(k, (String) q[0], x, y, ((Number) STOP[i][1]).doubleValue(), ((Number) STOP[i][2]).doubleValue(), me); if (me) pin(k, x, y - 7); }
        if (here.equals("出生点")) { double x = px(.5), y = pz(4.5), w = Ink.type(FONT, "你在这里", 17, 0).getBounds2D().getWidth() / 2 + 8; Shape q = rr(x - w, y + 9, x + w, y + 33, 6); k.fill(grow(q, 2.2), WHITE).fill(q, RED).fill(word("你在这里", 17, x, y + 21), WHITE); pin(k, x, y + 4); }
        title(k, "海岛地图", 24, 24); compass(k, 594, 74, 27); rim(k, W, H); return k.done();
    }
}
