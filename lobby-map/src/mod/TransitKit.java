package mod;

import lobby.*;

/** 环线车站共用构件：沿轨坐标、站台、站名牌、站号柱、站钟、指引牌、雨棚与灯具。 */
final class TransitKit {
    /** 站序即行车方向：中央 → 港湾 → 山丘 → 后花园 → 林谷 → 沙滩 → 中央。 */
    static final String[] NAME = {"中央广场站", "港湾站", "山丘站", "后花园站", "林谷站", "沙滩站"};
    static final String BLUE = "blue_concrete", WHITE = "white_concrete", LINE = "yellow_concrete", INK = "polished_blackstone", CU = "waxed_oxidized_cut_copper", ROD = "waxed_oxidized_lightning_rod", LAMP = "lantern", DIAL = "pearlescent_froglight";
    static int next(int i) { return (i + 1) % 6; }
    static int prev(int i) { return (i + 5) % 6; }

    static G g;
    /** 沿轨坐标：s 为距停车中心的里程差（行进方向为正），o 为横向偏移（站台一侧为正）。side=1 表示站台在行进方向右侧。 */
    static final class Line {
        final Terrain t; final Spline r = Plan.rail(); final int k0, side;
        Line(Terrain t, double x, double z, int side) { this.t = t; this.side = side; k0 = r.nearest(x, z); }
        int k(int x, int z) { return t.railF.i[G.col(x, z)]; }
        double s(int x, int z) { int k = k(x, z); if (k < 0) return 1e9; int d = k - k0; if (d > r.n / 2) d -= r.n; if (d < -r.n / 2) d += r.n; return d / 2.0; }
        double o(int x, int z) { int k = k(x, z); return k < 0 ? 1e9 : side * Math.signum(r.side(k, x + .5, z + .5)) * t.railF.dist[G.col(x, z)]; }
        /** 整格近边到轨道中心线的水平距离。 */
        double near(int x, int z) { int k = k(x, z); if (k < 0) return 1e9; double d = 1e9; for (int j = -56; j <= 56; j++) { int m = Math.floorMod(k + Math.floorDiv(j, 4), r.n), n = (m + 1) % r.n; double u = Math.floorMod(j, 4) / 4.0, a = r.x[m] + (r.x[n] - r.x[m]) * u, c = r.z[m] + (r.z[n] - r.z[m]) * u; d = Math.min(d, Math.hypot(Math.max(0, Math.abs(a - x - .5) - .5), Math.max(0, Math.abs(c - z - .5) - .5))); } return d; }
        /** 整格是否在列车净空（中心线两侧 3.6 格）之外。 */
        boolean clear(int x, int z) { return near(x, z) >= 3.6; }
        /** 轨面方块高度，可为半格。 */
        double deck(int x, int z) { return Math.round(r.y[k(x, z)] * 2) / 2.0; }
        int[] at(double s, double o) { int k = Math.floorMod(k0 + (int) Math.round(s * 2), r.n); return new int[]{(int) Math.floor(r.x[k] - r.dz[k] * side * o), (int) Math.floor(r.z[k] + r.dx[k] * side * o)}; }
        /** 停车中心说明。 */
        String note() { double a = Math.toDegrees(Math.atan2(-r.dx[k0], r.dz[k0])); String[] d = {"南", "西南", "西", "西北", "北", "东北", "东", "东南"}; return String.format(java.util.Locale.ROOT, "停车位轨道中心 (%.1f, %.2f, %.1f)，行进方向朝%s（切线 dx=%.3f, dz=%.3f，yaw=%.1f）", r.x[k0], r.y[k0], r.z[k0], d[Math.floorMod((int) Math.round(a / 45), 8)], r.dx[k0], r.dz[k0], a); }
        /** 登记候车点：s=0、偏移 o，面向轨道。 */
        void meta(int i, double o, int foot, String more) { int[] q = at(0, o); double a = Math.toDegrees(Math.atan2(-r.dz[k0] * side, -r.dx[k0] * side)); Meta.add("station", NAME[i], q[0] + .5, foot, q[1] + .5, Math.round(a), note() + "；" + more); }
    }
    interface Cell { void at(int x, int z, double s, double o); }
    /** 逐格处理沿轨条带 s∈[s1,s2]、o∈[o1,o2]。 */
    static void strip(Line l, double s1, double s2, double o1, double o2, Cell c) {
        int cx = (int) l.r.x[l.k0], cz = (int) l.r.z[l.k0]; for (int x = cx - 44; x <= cx + 44; x++) for (int z = cz - 44; z <= cz + 44; z++) { if (l.k(x, z) < 0) continue; double s = l.s(x, z), o = l.o(x, z); if (s >= s1 && s <= s2 && o >= o1 && o <= o2) c.at(x, z, s, o); }
    }
    /** 弯道站台铺面，near 为近边距：石英压顶、黄色安全线、其余为 body。 */
    static String pave(double near, String body) { return near < 4.6 ? "smooth_quartz" : near < 5.6 ? LINE : body; }
    /** 站台与道床之间的窄条，与轨面齐平。 */
    static void flush(Line l, int x, int z) { double k = l.deck(x, z); int y = (int) Math.floor(k); grade(x, z, y, "stone_bricks"); if (k > y) g.set(x, y + 1, z, "stone_brick_slab"); }
    static String tiles(int x, int z, String a, String b) { return (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? a : b; }
    /** 拆去站台一侧的桥栏（桥栏位于列车净空内）。y 为轨面之上第一层。 */
    static void openSide(Line l, double s1, double s2, int y) { strip(l, s1, s2, 2.4, 3.8, (x, z, s, o) -> { for (int q = y; q <= y + 3; q++) g.set(x, q, z, G.AIR); }); }

    /** 高架台面：登记格子后按落差自动补边栏。 */
    static final class Deck {
        final int y; final java.util.List<int[]> cells = new java.util.ArrayList<>(); final java.util.Set<Integer> on = new java.util.HashSet<>();
        Deck(int y) { this.y = y; }
        void add(int x, int z) { if (on.add(G.col(x, z))) cells.add(new int[]{x, z}); }
        boolean has(int x, int z) { return on.contains(G.col(x, z)); }
        void rail(String bar, String post, int every) { for (int[] c : cells) { boolean e = false; for (int[] d : D4) { int x = c[0] + d[0], z = c[1] + d[1]; e |= !has(x, z) && g.air(x, y, z) && g.air(x, y - 1, z); } if (!e || !g.air(c[0], y + 1, c[1])) continue; boolean p = Math.floorMod(c[0] + c[1], every) == 0; g.set(c[0], y + 1, c[1], p ? post : bar); if (p) g.set(c[0], y + 2, c[1], LAMP); } }
    }
    /** 整平一格地面到 y：削去高出的地形或填实低处，表面为 top。 */
    static void grade(int x, int z, int y, String top) { int h = g.hi(x, z); for (int q = y + 1; q <= h + 2; q++) g.set(x, q, z, G.AIR); for (int q = Math.min(h, y) - 1; q < y; q++) g.set(x, q, z, y - q <= 2 && top.startsWith("grass") ? "dirt" : "stone"); g.set(x, y, z, top); g.h[G.col(x, z)] = y; g.mark(x, z, G.BUILD); }
    /** 半砖缓坡双坡顶：屋脊沿局部 z，i 为距檐口格数，每两格升一格。x1..x2 含出檐。 */
    static void lowGable(Pen p, int x1, int x2, int z1, int z2, int y, Kit.Tile t) { for (int x = x1; x <= x2; x++) { int i = Math.min(x - x1, x2 - x), v = y + i / 2; for (int z = z1; z <= z2; z++) if (i % 2 == 1) p.set(x, v, z, t.full()); else { p.set(x, v, z, t.slab("bottom")); if (i > 0) p.set(x, v - 1, z, t.slab("top")); } } }
    static boolean road(int x, int z) { return (g.occ(x, z) & G.ROAD) != 0; }
    static final int[][] D4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    /** 悬挑雨棚：横梁沿偏移 oc 延伸，向轨道一侧逐级抬高；posts 为沿行进方向的立柱坐标，柱间挂灯；y 为台面。 */
    static void canopy(Line l, double s1, double s2, double oc, double o2, int y, Kit.Tile t, String foot, String post, String beam, int[]... posts) {
        strip(l, s1, s2, 3.9, o2, (x, z, s, o) -> { if (!l.clear(x, z)) return; double q = oc - o; if (Math.abs(q) <= .6) g.set(x, y + 4, z, beam); else if (q < 0) g.set(x, y + 4, z, t.slab("top")); else g.set(x, y + 5, z, t.slab(q < 2.3 ? "bottom" : "top")); if (Math.abs(q) <= .6) g.set(x, y + 5, z, t.slab("bottom")); });
        for (int i = 0; i < posts.length; i++) { int[] c = posts[i]; double s = l.s(c[0], c[1]), o = l.o(c[0], c[1]); g.set(c[0], y + 1, c[1], foot); g.set(c[0], y + 2, c[1], post); g.set(c[0], y + 3, c[1], post); g.set(c[0], y + 4, c[1], beam); for (double q = 1; q <= 2; q++) { int[] b = l.at(s, o - q); if (g.air(b[0], y + 4, b[1])) g.set(b[0], y + 4, b[1], CU + "_slab[type=top]"); }
            if (i + 1 < posts.length) { int[] b = l.at((s + l.s(posts[i + 1][0], posts[i + 1][1])) / 2, oc - 1.5); if (g.air(b[0], y + 4, b[1]) && !g.air(b[0], y + 5, b[1])) g.set(b[0], y + 4, b[1], LAMP + "[hanging=true]"); } }
    }
    /** 圆拱洞：中心 c、洞底 y、半宽 hw、直边高 h，拱圈与边框为 ring；fill 为洞内材料。 */
    static void arch(Pen q, int c, int y, int z, int hw, int h, String fill, String ring) { for (int x = -hw - 1; x <= hw + 1; x++) for (int v = 0; v <= h + hw + 1; v++) { double d = v < h ? Math.abs(x) : Math.hypot(x, v - h + .3); if (d <= hw + .45) q.set(c + x, y + v, z, fill); else if (d <= hw + 1.45 && ring != null) q.set(c + x, y + v, z, ring); } }
    /** 指引柱：白柱蓝顶，前后各贴若干块牌。 */
    static void guide(Pen p, int x, int y, int z, String[]... l) { int n = l.length; p.set(x, y, z, "polished_andesite"); for (int i = 0; i < n; i++) { p.set(x, y + n - i, z, WHITE); plate(p, x, y + n - i, z + 1, l[i]); plate(p.at(x, y + n - i, z).turn(2), 0, 0, 1, l[i]); } p.set(x, y + n + 1, z, BLUE); p.set(x, y + n + 2, z, CU + "_slab[type=bottom]"); }

    // ---------- 标识 ----------
    /** 白底蓝字的墙挂标识，画笔正面 +Z。 */
    static void plate(Pen p, int x, int y, int z, String first, String[] more) { String[] l = new String[1 + more.length]; l[0] = first; System.arraycopy(more, 0, l, 1, more.length); plate(p, x, y, z, l); }
    static void plate(Pen p, int x, int y, int z, String... l) { Txt.wall(p, x, y, z, "south", "pale_oak", "blue", false, l); }
    /** 双面悬挂标识，牌面朝向画笔 ±Z。 */
    static void hang(Pen p, int x, int y, int z, String... l) { Txt.hang(p, x, y, z, "south", "pale_oak", "blue", false, l); }
    static double yaw(Pen p) { return switch (p.dir("south")) { case "south" -> 0; case "west" -> 90; case "north" -> 180; default -> -90; }; }
    /** 大字：画笔局部 (x,y,z) 所在方块的正面中央。 */
    static void title(Pen p, double x, double yc, int z, double scale, String color, String text) {
        double a = Math.toRadians(yaw(p)), fx = -Math.sin(a), fz = Math.cos(a); int bx = (int) Math.floor(x), wx = p.wx(bx, z), wz = p.wz(bx, z), ex = p.wx(bx + 1, z) - wx, ez = p.wz(bx + 1, z) - wz; double q = x - bx;
        Txt.label(p.g, wx + .5 + ex * q + fx * .54, p.oy + yc - .15 * scale, wz + .5 + ez * q + fz * .54, yaw(p), scale, color, 0, text);
    }
    /** 站名牌：半宽 hw、上蓝下白的双面大牌。dir 为正面读者看去列车驶离的方向（-1 左、1 右）；big 为 1 时正面加大字，-1 时背面加大字。 */
    static void board(Pen p, int x, int y, int z, int hw, int i, int dir, int big) {
        for (int a = -hw; a <= hw; a++) { p.set(x + a, y, z, WHITE); p.set(x + a, y + 1, z, BLUE); p.set(x + a, y + 2, z, CU + "_slab[type=bottom]"); }
        for (int f = 0; f < 2; f++) { Pen q = p.at(x, y, z); if (f == 1) q = q.turn(2); int d = f == 0 ? dir : -dir; String go = d > 0 ? NAME[next(i)] + " →" : "← " + NAME[next(i)];
            plate(q, 0, 0, 1, "", (i + 1) + " 号站", NAME[i]); plate(q, d * hw, 0, 1, "", "下一站", go); plate(q, -d * hw, 0, 1, "", "上一站", NAME[prev(i)]); if (big == (f == 0 ? 1 : -1)) title(q, 0, 1.5, 0, 3.6, "white", NAME[i]); }
    }
    /** 环线简图：挂在 (x,y,z) 处墙面的地图。 */
    static void chart(Pen p, int x, int y, int z) { Txt.frame(p, x, y, z, "south", "{id:\"minecraft:filled_map\",count:1,components:{\"minecraft:map_id\":12}}", true); }
    /** 站号柱：石座、蓝柱、数字旗与顶灯。 */
    static void totem(Pen p, int x, int y, int z, int i) {
        p.set(x, y, z, "polished_andesite"); p.set(x, y + 1, z, WHITE); p.set(x, y + 2, z, BLUE); p.set(x, y + 3, z, BLUE); p.set(x, y + 4, z, CU + "_slab[type=bottom]"); p.set(x, y + 5, z, "air");
        for (int f = 0; f < 4; f++) { Pen q = p.at(x, y, z).turn(f); if (f % 2 == 0) digit(q, 0, 3, 1, i + 1); plate(q, 0, 1, 1, "环线", (i + 1) + " 号站", NAME[i]); }
    }
    /** 蓝底白字的数字旗。 */
    static void digit(Pen p, int x, int y, int z, int n) {
        String[] k = switch (n) { case 1 -> new String[]{"square_top_left:white", "stripe_center:white", "stripe_bottom:white", "border:blue"}; case 2 -> new String[]{"stripe_top:white", "rhombus:blue", "stripe_downleft:white", "stripe_bottom:white", "border:blue"}; case 3 -> new String[]{"stripe_middle:white", "stripe_left:blue", "stripe_bottom:white", "stripe_right:white", "stripe_top:white", "border:blue"};
            case 4 -> new String[]{"half_horizontal:white", "stripe_center:blue", "stripe_right:white", "stripe_middle:white", "border:blue"}; case 5 -> new String[]{"stripe_downright:white", "curly_border:blue", "square_bottom_left:white", "stripe_top:white", "stripe_bottom:white", "border:blue"}; default -> new String[]{"half_horizontal_bottom:white", "stripe_center:blue", "stripe_bottom:white", "stripe_middle:white", "stripe_left:white", "stripe_top:white", "border:blue"}; };
        Txt.banner(p, x, y, z, "south", "blue", k);
    }
    /** 站钟：直径 5 的发光圆盘，细指针指向 3 点整。 */
    static void clock(Pen p, int x, int y, int z) {
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { boolean rim = Math.abs(a) == 2 || Math.abs(b) == 2; if (Math.abs(a) == 2 && Math.abs(b) == 2) continue; p.set(x + a, y + b, z, rim ? CU : DIAL); }
        p.set(x, y, z + 1, INK + "_button[face=wall,facing=south]"); p.set(x, y + 1, z + 1, ROD + "[facing=up]"); p.set(x + 1, y, z + 1, ROD + "[facing=east]");
    }
}
