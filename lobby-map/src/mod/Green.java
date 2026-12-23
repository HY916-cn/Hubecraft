package mod;

import lobby.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 城区绿化：台地花园（海阶花园中庭、野餐草坪、棋盘、薰衣草坡）、庭荫树与花带、墙根花草，以及道路照明补点。 */
public final class Green {
    static G g; static Terrain t; static Pen w; static final int N = G.SX * G.SZ;
    static float[] road, build, rail, keep; static List<int[]> sign;

    public static void build(G gg, Terrain tt) {
        g = gg; t = tt; w = new Pen(g, 0, 0, 0); court(); picnic(); chess(); lavender();
        road = dist(G.ROAD | G.PLAZA); build = dist(G.BUILD); rail = dist(G.RAIL); keep = dist(G.KEEP); sign = boards(); trees(); cover(); light();
    }
    /** 到最近一格指定占用的距离（倒角近似）。 */
    static float[] dist(int bits) {
        float[] d = new float[N]; for (int z = G.Z0; z <= G.Z1; z++) for (int x = G.X0; x <= G.X1; x++) d[G.col(x, z)] = (g.occ(x, z) & bits) != 0 ? 0 : 99; for (int s = 0; s < 2; s++) for (int i = 0; i < G.SZ; i++) for (int j = 0; j < G.SX; j++) { int q = s == 0 ? 1 : -1, x = s == 0 ? G.X0 + j : G.X1 - j, z = s == 0 ? G.Z0 + i : G.Z1 - i, c = G.col(x, z); float v = d[c]; if (G.in(x - q, z)) v = Math.min(v, d[G.col(x - q, z)] + 1); if (G.in(x, z - q)) v = Math.min(v, d[G.col(x, z - q)] + 1); if (G.in(x - q, z - q)) v = Math.min(v, d[G.col(x - q, z - q)] + 1.41f); if (G.in(x + q, z - q)) v = Math.min(v, d[G.col(x + q, z - q)] + 1.41f); d[c] = v; } return d;
    }
    static boolean soil(int x, int z) { int y = g.hi(x, z); String n = G.name(g.get(x, y, z)); return (n.equals("grass_block") || n.equals("moss_block") || n.equals("dirt")) && open(x, y + 1, z); }
    static boolean open(int x, int y, int z) { if (g.air(x, y, z)) return true; String n = G.name(g.get(x, y, z)); return n.equals("short_grass") || n.equals("tall_grass") || n.equals("fern"); }
    static boolean city(int x, int z) { return G.in(x, z) && t.wild[G.col(x, z)] < .5 && t.coast[G.col(x, z)] > 3; }
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }

    // ---------- 视线 ----------
    /** 已挂出的导视牌，每块为 {x1,y1,z1,x2,y2,z2,朝向}：自地图展示框读出，同一面上相邻的格合为一块。 */
    static List<int[]> boards() {
        List<int[]> l = new ArrayList<>(); for (String e : g.ents) { int i = e.indexOf("block_pos:[I;"); if (i < 0 || !e.contains("lobby_board")) continue; String[] p = e.substring(i + 13, e.indexOf(']', i)).split(","); int x = Integer.parseInt(p[0].trim()), y = Integer.parseInt(p[1].trim()), z = Integer.parseInt(p[2].trim()), f = e.charAt(e.indexOf("Facing:") + 7) - '0'; int[] b = l.isEmpty() ? null : l.get(l.size() - 1);
            if (b != null && b[6] == f && (f < 4 ? b[2] == z && x >= b[0] - 1 && x <= b[3] + 1 : b[0] == x && z >= b[2] - 1 && z <= b[5] + 1) && y >= b[1] - 1 && y <= b[4] + 1) { b[0] = Math.min(b[0], x); b[1] = Math.min(b[1], y); b[2] = Math.min(b[2], z); b[3] = Math.max(b[3], x); b[4] = Math.max(b[4], y); b[5] = Math.max(b[5], z); } else l.add(new int[]{x, y, z, x, y, z, f}); } return l;
    }
    /** 立在 (x,z)、顶高 top、半宽 r 的物体是否挡住导视牌或观景点：导视牌自牌前 8、16、25 格平视，观景点看正前方 14 格，两侧都留余量。 */
    static boolean blocks(int x, int z, double top, double r) {
        for (int[] b : sign) { int nx = b[6] == 5 ? 1 : b[6] == 4 ? -1 : 0, nz = b[6] == 3 ? 1 : b[6] == 2 ? -1 : 0; double cx = (b[0] + b[3]) / 2.0, cz = (b[2] + b[5]) / 2.0, d = (x - cx) * nx + (z - cz) * nz, s = Math.abs((x - cx) * nz - (z - cz) * nx), half = (b[3] - b[0] + b[5] - b[2] + 1) / 2.0; if (d <= 0 || d > 25 || s > half + r + 2) continue;
            int fx = (int) Math.floor(cx) + nx, fz = (int) Math.floor(cz) + nz, fy = b[1]; while (fy > b[1] - 12 && g.air(fx, fy - 1, fz)) fy--; for (int D : new int[]{8, 16, 25}) { double f = 1 - d / D, eye = fy + 1.62; if (d < D && s - r <= half * f + (b[4] > b[1] ? 2 : .7) && top > eye + (b[1] - eye) * f - .3) return true; } }
        for (Meta.Spot v : Meta.ALL) { if (!v.kind().equals("view") || Double.isNaN(v.yaw()) || top < v.y() + 1) continue; double a = Math.toRadians(v.yaw()), dx = x + .5 - v.x(), dz = z + .5 - v.z(), d = -dx * Math.sin(a) + dz * Math.cos(a), s = Math.abs(dx * Math.cos(a) + dz * Math.sin(a)); if (d > 0 && d < 14 && s - r < 1.5 + d * .2) return true; } return false;
    }
    /** (x,z) 是否正对一段路的中线：沿某个方向的四处取样都在路面正中，行人会迎面看见这里。 */
    static boolean ahead(int x, int z) { for (int k = 0; k < 24; k++) { double a = Math.PI * k / 12, c = Math.cos(a), s = Math.sin(a); boolean hit = true; for (int d = 4; d <= 10 && hit; d += 2) { double px = x + .5 + c * d, pz = z + .5 + s * d; int l = 0, r = 0; if (!way(px, pz)) { hit = false; break; } while (l < 8 && way(px - s * (l + 1), pz + c * (l + 1))) l++; while (r < 8 && way(px + s * (r + 1), pz - c * (r + 1))) r++; hit = Math.abs(l - r) <= 1 && l + r <= 10; } if (hit) return true; } return false; }
    static boolean way(double x, double z) { int a = (int) Math.floor(x), b = (int) Math.floor(z); return G.in(a, b) && (g.occ(a, b) & G.ROAD) != 0; }
    /** 种在低处的树，树冠是否正落在旁边高处行人的眼前。 */
    static boolean brow(int x, int z, int y) { for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { if (!G.in(x + a, z + b) || (g.occ(x + a, z + b) & (G.ROAD | G.PLAZA)) == 0) continue; double d = g.h(x + a, z + b) - y; if (d >= 2 && d <= 7) return true; } return false; }

    // ---------- 台地花园 ----------
    /** 海阶花园中庭：正中铺成直道，两侧矮花床对称，站在道上向南直望水池、栈桥与海面。 */
    static void court() { int Y = 71; for (int x = -5; x <= 5; x++) for (int z = 82; z <= 94; z++) { int a = Math.abs(x); for (int y = Y + 1; y <= Y + 6; y++) put(x, y, z, "air"); if (a < 2) { put(x, Y, z, Axis.PAVE); continue; } boolean e = a == 2 || a == 5 || z == 82 || z == 94; put(x, Y, z, e ? "smooth_sandstone" : "grass_block"); put(x, Y + 1, z, e ? "smooth_sandstone_slab" : z % 5 == 3 ? "azalea_leaves" : a == 3 ? "white_tulip" : "pink_tulip"); } }

    /** 西台地：樱花树下一块野餐布与两张带伞餐桌，前方留整片空草坪；园路连接中轴与河岸步道。 */
    static void picnic() {
        int Y = 71, cx = -35; Trail.lay(g, 3.4, Trail.TOWN, new double[][]{{-13, 95.5, Y}, {-24, 97.5, Y}, {-36, 99, Y}, {-47, 98.5, Y}, {-54, 97.5, 71}, {-62, 97, 71.5}});
        int[][] tr = {{cx, 78, 0}, {cx - 11, 79, 0}, {cx + 11, 79, 0}, {-49, 89, 2}, {-20, 103, 1}, {-31, 104, 3}, {-44, 104, 2}}; for (int[] q : tr) { int y = g.hi(q[0], q[1]); switch (q[2]) { case 0 -> Flora.cherry(g, q[0], y, q[1], q[0] == cx ? 1.15 : 1); case 1 -> Flora.olive(g, q[0], y, q[1]); case 2 -> Flora.umbrella(g, q[0], y, q[1], 9); default -> Flora.oak(g, q[0], y, q[1], .95); } }
        for (int i = -2; i <= 2; i++) for (int k = 0; k < 4; k++) put(cx + i, Y + 1, 82 + k, (i + k & 1) == 0 ? "red_carpet" : "white_carpet"); put(cx, Y + 1, 83, "cake"); put(cx - 2, Y + 1, 82, "barrel[facing=up,open=true]"); put(cx + 2, Y + 1, 82, "melon");
        for (int s = -1; s <= 1; s += 2) { put(cx + 3 * s, Y + 1, 83, "yellow_wool_slab"); put(cx + s, Y + 1, 86, "yellow_wool_slab"); int tx = cx + 8 * s; Kit.longTable(w, tx - 1, tx + 1, Y + 1, 84, "birch"); for (int i = -1; i <= 1; i += 2) { Kit.chair(w, tx + i, Y + 1, 83, "south", "oak"); Kit.chair(w, tx + 2 * i, Y + 1, 84, i < 0 ? "east" : "west", "oak"); } Kit.parasol(w, tx, Y + 2, 84, 2, 2, "red", "white"); put(tx - s, Y + 2, 84, "cake"); put(tx + s, Y + 2, 84, "potted_azure_bluet"); }
        for (int x = -52; x <= -17; x++) for (int z = 77; z <= 104; z++) g.mark(x, z, (x < -46 || z < 80) ? 0 : G.KEEP); Kit.bench(w, -36, Y + 1, 102, 3, "north", "spruce"); Kit.bench(w, -26, Y + 1, 101, 3, "north", "spruce"); for (int[] q : new int[][]{{-18, 98}, {-31, 101}, {-42, 101}, {-50, 100}}) if (g.air(q[0], Y + 1, q[1])) Kit.lamp(w, q[0], Y + 1, q[1], 2);
        Meta.add("poi", "野餐草坪", -34.5, Y + 1, 98.5, 180, "樱花树下的野餐布与餐桌，前方为约 27×9 格空草坪，可作节庆副场地");
    }

    /** 东台地：草石相间的大棋盘。 */
    static void chess() {
        int Y = 71, X = 23, Z = 80; Trail.lay(g, 3.4, Trail.TOWN, new double[][]{{13, 91.5, Y}, {18, 91.5, Y}, {21.5, 91.5, Y}});
        for (int x = X - 1; x <= X + 24; x++) for (int z = Z - 1; z <= Z + 24; z++) { boolean e = x < X || z < Z || x > X + 23 || z > Z + 23; for (int y = Y + 1; y < Y + 9; y++) if (!g.air(x, y, z)) put(x, y, z, "air"); int a = Math.floorDiv(x - X, 3), b = Math.floorDiv(z - Z, 3); put(x, Y, z, e ? "cut_sandstone" : (a + b) % 2 == 0 ? "~smooth_sandstone*3|calcite" : "moss_block"); g.h[G.col(x, z)] = Y; g.mark(x, z, G.KEEP); }
        // 残局布置：白子居南、黑子居北
        String[] n = {"..k..r..", "pp...p.p", "..n..q..", "...p....", "..P.P...", ".B...N..", "PP...P.P", "..R..RK."}; for (int b = 0; b < 8; b++) for (int a = 0; a < 8; a++) { char c = n[b].charAt(a); if (c != '.') piece(X + a * 3 + 1, Y + 1, Z + b * 3 + 1, Character.toUpperCase(c), Character.isUpperCase(c)); }
        for (int[] q : new int[][]{{20, 88}, {20, 94}, {21, 78}, {48, 78}}) if (g.air(q[0], g.hi(q[0], q[1]) + 1, q[1])) Kit.lamp(w, q[0], g.hi(q[0], q[1]) + 1, q[1], 2); Kit.bench(w, 33, Y + 1, 77, 4, "south", "spruce"); Kit.bench(w, 49, Y + 1, 90, 4, "west", "spruce"); Meta.add("game", "棋盘", 21.5, Y + 1, 91.5, -90, "8×8 格，每格 3×3 方块");
    }
    /** 棋子：十字底座上按各自轮廓堆砌——兵为圆头，车为垛口塔楼，马为带鬃的长吻马首，象为开口主教冠，后为芒刺冠，王顶金十字；白子面北，黑子面南。 */
    static void piece(int x, int y, int z, char c, boolean white) {
        String m = white ? "smooth_quartz" : "polished_blackstone", l = white ? "diorite_wall" : "polished_blackstone_wall", o = white ? "chiseled_quartz_block" : "chiseled_polished_blackstone", b = m + "_slab", t = m + "_stairs", eye = white ? "polished_blackstone_button" : "birch_button", mane = white ? "diorite" : "chiseled_polished_blackstone", fore = white ? "north" : "south", back = white ? "south" : "north"; int f = white ? -1 : 1; ring(x, y, z, t, ""); put(x, y, z, m);
        switch (c) {
            case 'P' -> { put(x, y + 1, z, l); put(x, y + 2, z, m); }
            case 'R' -> { for (int k = 1; k <= 2; k++) { put(x, y + k, z, m); for (int[] d : SIDE) put(x + d[0], y + k, z + d[1], l); } for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) { put(x + i, y + 3, z + k, m); if (i * k != 0) put(x + i, y + 4, z + k, m); } }
            case 'N' -> { String down = t + "[facing=" + back + "]", up = t + "[facing=" + fore + "]", jaw = t + "[facing=" + back + ",half=top]"; for (int k = 1; k <= 5; k++) { put(x, y + k, z, m); put(x, y + k, z - f, k == 1 || k == 5 ? up : mane); } put(x, y + 1, z + f, down); put(x, y + 3, z + f, jaw); put(x, y + 4, z + f, m); put(x, y + 5, z + f, down); put(x, y + 3, z + 2 * f, b + "[type=top]"); put(x, y + 4, z + 2 * f, down); put(x, y + 6, z, l); for (int s = -1; s <= 1; s += 2) put(x + s, y + 4, z, eye + "[face=wall,facing=" + (s > 0 ? "east" : "west") + "]"); }
            case 'B' -> { put(x, y + 1, z, m); put(x, y + 2, z, l); ring(x, y + 3, z, t, ",half=top"); put(x, y + 3, z, m); ring(x, y + 4, z, t, ""); put(x, y + 4, z, m); put(x, y + 5, z, t + "[facing=east]"); }
            default -> { put(x, y + 1, z, m); put(x, y + 2, z, l); put(x, y + 3, z, l); ring(x, y + 4, z, t, ",half=top"); put(x, y + 4, z, o); if (c == 'Q') { for (int[] d : SIDE) put(x + d[0], y + 5, z + d[1], "end_rod[facing=up]"); put(x, y + 5, z, "gold_block"); } else { for (int k = 5; k <= 8; k++) put(x, y + k, z, "gold_block"); for (int[] d : SIDE) put(x + d[0], y + 7, z + d[1], "gold_block"); } }
        }
    }
    static final int[][] SIDE = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; static final String[] INWARD = {"west", "east", "north", "south"};
    static void ring(int x, int y, int z, String stair, String half) { for (int i = 0; i < 4; i++) put(x + SIDE[i][0], y, z + SIDE[i][1], stair + "[facing=" + INWARD[i] + half + "]"); }

    /** 东侧低台地：一垄垄东西向的薰衣草铺满整片坡台，橄榄只种在西缘，落地灯笼沿小径外侧摆放。 */
    static void lavender() {
        int Y = 67; Trail.lay(g, 2, Trail.WILD, new double[][]{{82, 112, Y}, {82, 105, Y}, {82, 101, Y}}); Spline p = Trail.lay(g, 3, Trail.WILD, new double[][]{{82, 102, Y}, {78, 98, Y}, {71, 95, Y}, {69.5, 89, Y}, {74, 84, Y}, {82, 83, Y}, {87.5, 85.5, Y}, {88.5, 90, Y}}); Spline.Field f = p.field(40); for (int x = 87; x <= 89; x++) { put(x, Y, 90, x == 88 ? Trail.WILD.full() : Trail.WILD.edge()); g.mark(x, 90, G.ROAD); } // 末端接廊架铺面
        for (int x = 55; x <= 93; x++) for (int z = 77; z <= 107; z++) { int c = G.col(x, z); if (g.hi(x, z) != Y || g.occ(x, z) != 0 && (g.occ(x, z) & ~(G.PAD | G.SOFT)) != 0 || !soil(x, z) || f.i[c] < 0) continue; boolean edge = false; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(g.hi(x + a, z + b) - Y) > 1 || (g.occ(x + a, z + b) & (G.BUILD | G.RAIL)) != 0) edge = true; g.mark(x, z, G.KEEP); if (edge || f.dist[c] < 2.2) continue; boolean row = Math.floorMod(z, 4) != 0; put(x, Y, z, row ? "moss_block" : "~coarse_dirt*3|rooted_dirt"); if (row) put(x, Y + 1, z, "allium"); }
        for (int[] q : new int[][]{{58, 80}, {58, 94}}) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { put(q[0] + a, Y + 1, q[1] + b, "air"); put(q[0] + a, Y, q[1] + b, "grass_block"); } Flora.olive(g, q[0], Y, q[1]); }
        for (double s = 4; s < p.length - 2; s += 8) { int k = Math.min(p.n - 1, (int) (s * 2)), x = (int) Math.floor(p.x[k] + p.dz[k] * 2.3), z = (int) Math.floor(p.z[k] - p.dx[k] * 2.3); if ((g.occ(x, z) & G.ROAD) == 0 && g.hi(x, z) == Y) put(x, Y + 1, z, "lantern"); }
        Meta.add("poi", "薰衣草坡", 71.5, Y + 1, 95.5, -120, "花垄之间，拍照点");
    }

    // ---------- 庭荫树 ----------
    static void trees() {
        List<int[]> p = new ArrayList<>(); for (int z = -140; z <= 125; z++) for (int x = -175; x <= 205; x++) { if (!city(x, z)) continue; int c = G.col(x, z); if (road[c] < 3 || build[c] < 4 || rail[c] < 6.5 || keep[c] < 3 || !soil(x, z)) continue; p.add(new int[]{x, z, G.hash(x, 11, z, 72)}); } p.sort(Comparator.comparingInt(a -> a[2])); List<int[]> put = new ArrayList<>();
        for (int[] q : p) { int x = q[0], z = q[1], c = G.col(x, z), y = g.hi(x, z); double grove = G.noise(x * .035, z * .035, 73), gap = grove > .12 ? 6.2 : grove > -.15 ? 9 : 15; boolean ok = true; for (int[] o : put) if (Math.hypot(o[0] - x, o[1] - z) < gap) { ok = false; break; } for (int k = 1; ok && k < 9; k++) if (!open(x, y + k, z)) ok = false; if (!ok) continue; for (int a = -1; a <= 1 && ok; a++) for (int b = -1; b <= 1; b++) if (Math.abs(g.hi(x + a, z + b) - y) > 1) ok = false; if (!ok || brow(x, z, y) || blocks(x, z, y + 12, 3)) continue;
            put.add(q); double r = G.rnd(x, 12, z, 74); double near = Math.min(build[c], road[c] + 1); boolean river = t.riverF.dist[c] < 22, coast = z > 104; if (near < 5) { if (r < .45) Flora.cypress(g, x, y, z, 8 + (int) (r * 10)); else Flora.olive(g, x, y, z); } else if (coast) Flora.palm(g, x, y, z, 8 + (int) (r * 4)); else if (river && r < .5) Flora.birch(g, x, y, z, 7 + (int) (r * 5)); else if (r < .24) Flora.cherry(g, x, y, z, .85 + r); else if (r < .5) Flora.olive(g, x, y, z); else if (r < .74) Flora.oak(g, x, y, z, .75 + r * .35); else if (r < .88) Flora.umbrella(g, x, y, z, 8 + (int) (r * 3)); else Flora.cypress(g, x, y, z, 10); }
        System.err.println("  城区新植树木 " + put.size()); prune();
    }
    /** 台地草坪小径与相邻路面上方三格保持通畅：修去低垂的枝叶。 */
    static void prune() { for (int z = 74; z <= 111; z++) for (int x = -64; x <= 92; x++) { if ((g.occ(x, z) & G.ROAD) == 0) continue; int h = (int) Math.ceil(g.h[G.col(x, z)] - .01); for (int y = h + 2; y <= h + 3; y++) if (g.air(x, h + 1, z) && G.name(g.get(x, y, z)).endsWith("_leaves")) put(x, y, z, "air"); } }
    // ---------- 花草 ----------
    static final String[] DRIFT = {"~poppy*2|oxeye_daisy*2|short_grass*2", "~cornflower*3|azure_bluet*2|short_grass*2", "~allium*2|pink_tulip*2|short_grass*2", "~white_tulip*2|oxeye_daisy|lily_of_the_valley*2|short_grass*2", "~orange_tulip*2|dandelion|short_grass*2"};
    static void cover() {
        for (int z = -150; z <= 125; z++) for (int x = -175; x <= 210; x++) { if (!city(x, z)) continue; int c = G.col(x, z), y = g.hi(x, z) + 1; if (g.occ(x, z) != 0 && (g.occ(x, z) & ~(G.PAD | G.SOFT)) != 0 || !soil(x, z) || !g.air(x, y, z)) continue; double r = G.rnd(x, 13, z, 75), dr = G.noise(x * .075, z * .075, 76), b = build[c]; int k = Math.floorMod((int) Math.floor((G.noise(x * .021, z * .021, 77) + 1) * 5.5), DRIFT.length);
            if (b >= 1 && b < 1.5 && r < .42) put(x, y, z, r < .12 ? "azalea" : r < .2 ? "flowering_azalea" : DRIFT[k]); else if (dr > .3 && r < .62) put(x, y, z, DRIFT[k]); else if (dr < -.34 && r < .5) put(x, y, z, "~pink_petals[flower_amount=3]|wildflowers[flower_amount=4]*2"); else if (r < .12) put(x, y, z, "short_grass"); else if (r < .128 && road[c] > 3 && b > 3 && keep[c] > 2 && !blocks(x, z, y + 2, 2)) Flora.bush(g, x, y - 1, z, 1.3 + r * 4, Mix.of("~azalea_leaves*3|flowering_azalea_leaves*2")); }
    }

    // ---------- 照明补点 ----------
    /** 逐段检查道路亮度，在暗处路缘外的草土地上补庭院灯：与已有的灯相距 5 格以上，避开导视牌与观景点前方，也不立在迎面的路中线上。 */
    static void light() {
        Map<Long, List<int[]>> cell = new HashMap<>(); Map<Integer, Boolean> bare = new HashMap<>(); int n = 0, dark = 0; for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) { if (road[G.col(x, z)] > 14) continue; int h = g.hi(x, z); for (int y = h - 2; y < h + 14; y++) { BlockState s = g.get(x, y, z); int e = s.getLightEmission(); if (e >= 10) cell.computeIfAbsent(key(x, z), q -> new ArrayList<>()).add(new int[]{x, y, z, e}); } }
        List<int[]> p = new ArrayList<>(); for (int x = G.X0; x <= G.X1; x++) for (int z = G.Z0; z <= G.Z1; z++) if ((g.occ(x, z) & G.ROAD) != 0) p.add(new int[]{x, z, G.hash(x, 14, z, 78)}); p.sort(Comparator.comparingInt(a -> a[2]));
        for (int[] q : p) { int x = q[0], z = q[1], y = g.hi(x, z) + 1; if (lit(cell, x, y, z) >= 4) continue; int[] best = null; double bd = 1e9; for (int a = -7; a <= 7; a++) for (int b = -7; b <= 7; b++) { int u = x + a, v = z + b; if (!G.in(u, v)) continue; float rd = road[G.col(u, v)]; if (rd < 1 || rd > 2.5 || (g.occ(u, v) & (G.ROAD | G.BUILD | G.RAIL | G.WATER | G.PLAZA | G.BRIDGE | G.TUNNEL)) != 0 || build[G.col(u, v)] < 2 || !soil(u, v)) continue; int hy = g.hi(u, v); if (Math.abs(hy + 1 - y) > 2) continue; boolean ok = true; for (int k = 1; k <= 4 && ok; k++) ok = open(u, hy + k, v); if (!ok) continue; double d = Math.hypot(a, b) + Math.abs(rd - 1.4); if (d < bd && alone(cell, u, hy + 3, v) && bare.computeIfAbsent(G.col(u, v), k -> !blocks(u, v, hy + 4, .5) && !ahead(u, v))) { bd = d; best = new int[]{u, hy + 1, v}; } }
            if (best == null) { dark++; continue; } for (int k = 0; k < 4; k++) if (!g.air(best[0], best[1] + k, best[2])) put(best[0], best[1] + k, best[2], "air"); Kit.lamp(w, best[0], best[1], best[2], 2); g.mark(best[0], best[2], G.KEEP); cell.computeIfAbsent(key(best[0], best[2]), k -> new ArrayList<>()).add(new int[]{best[0], best[1] + 2, best[2], 15}); n++; }
        System.err.println("  道路补灯 " + n + " 盏，仍偏暗且无处立灯的路面 " + dark + " 格");
    }
    /** 周围 5 格内没有别的灯。 */
    static boolean alone(Map<Long, List<int[]>> c, int x, int y, int z) { for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { List<int[]> l = c.get(key(x + i * 16, z + j * 16)); if (l != null) for (int[] e : l) if (Math.hypot(e[0] - x, e[2] - z) < 5 && Math.abs(e[1] - y) < 6) return false; } return true; }
    static long key(int x, int z) { return (long) (x >> 4) << 32 | (z >> 4) & 0xffffffffL; }
    static int lit(Map<Long, List<int[]>> c, int x, int y, int z) { int b = 0; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { List<int[]> l = c.get(key(x + i * 16, z + j * 16)); if (l != null) for (int[] e : l) b = Math.max(b, e[3] - Math.abs(e[0] - x) - Math.abs(e[1] - y) - Math.abs(e[2] - z)); } return b; }
}
