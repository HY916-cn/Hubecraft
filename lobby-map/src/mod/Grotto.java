package mod;

import lobby.*;
import java.util.*;

/**
 * 铁路隧道里的洞窟：山丘站与后花园站之间近百格隧道，灯柱之间的石墙开成拱窗，墙后依次是紫晶洞、花藤洞、地下湖与海洋化石层，列车两侧都看得到。
 * s 为沿轨里程，o 为离轨道中心的距离：正值靠山，负值靠岛内。洞内地面方块一律在 F，与轨面大致齐平。
 */
public final class Grotto {
    static final int F = 82, BAY = 9, X0 = 78, X1 = 168, Z0 = -148, Z1 = -70, W = X1 - X0 + 1, D = Z1 - Z0 + 1; static final double WALL = 3.6, FRONT = 4.7;
    /** 各洞的里程范围：前三洞各占三个拱窗，末一洞占一个。 */
    static final int[][] SPAN = {{380, 404}, {407, 431}, {434, 458}, {461, 466}};
    /** 化石层南北两面岩壁前的一格。 */
    static final int DIG_N = -138, DIG_S = -124;
    static G g; static Spline r; static final int[] CAVE = new int[W * D], TOP = new int[W * D]; static final double[] S = new double[W * D], O = new double[W * D]; static final Set<Long> IN = new HashSet<>();

    /** 植被与石块种完之后执行，洞顶不会再被地表的石块嵌进来。 */
    public static void after(G gg, Terrain t) {
        g = gg; r = Plan.rail(); IN.clear(); carve(); shell(); lining(); for (int i = 0; i < W * D; i++) if (CAVE[i] >= 0) switch (CAVE[i]) { case 0 -> geode(i); case 1 -> lush(i); case 2 -> lake(i); default -> { } }
        crystals(); falls(); boat(); fossils();
    }
    /** 洞窟及其洞壁所占的方块，冬日版不作换季处理。 */
    static boolean inside(int x, int y, int z) { return IN.contains(G.pack(x, y, z)); }

    // ---------- 开凿 ----------
    static int id(int x, int z) { return x < X0 || x > X1 || z < Z0 || z > Z1 ? -1 : (z - Z0) * W + x - X0; }
    static boolean open(int x, int y, int z) { int i = id(x, z); return i >= 0 && CAVE[i] >= 0 && y > F && y <= F + TOP[i]; }
    /** 该列是否还在隧道衬砌与灯柱以内。 */
    static boolean front(int x, int z) { int i = id(x, z); return i < 0 || Math.abs(O[i]) <= FRONT; }
    static double wave(int x, int y, int z, double k, int seed) { return G.noise(x * k, y * k, z * k, seed); }
    static void carve() {
        Spline.Field f = r.field(13); Arrays.fill(CAVE, -1); Arrays.fill(TOP, 0); Arrays.fill(O, 99); Map<String, Integer> odd = new TreeMap<>();
        for (int z = Z0; z <= Z1; z++) for (int x = X0; x <= X1; x++) {
            int c = G.col(x, z), k = f.i[c], i = id(x, z); if (k < 0) continue; double d = f.dist[c]; int s = k / 2, q = r.side(k, x + .5, z + .5) > 0 ? 1 : -1; S[i] = k / 2.0; O[i] = d * q; if (d <= WALL) continue;
            int n = -1; for (int j = 0; j < SPAN.length; j++) if (s >= SPAN[j][0] && s <= SPAN[j][1]) n = j; if (n < 0) continue; double h;
            if (d <= FRONT) { if (s % BAY < 2) continue; h = 5 - Math.max(0, Math.abs(s % BAY - 5) - 1); }
            else { double e = Math.min(s - SPAN[n][0], SPAN[n][1] - s) + .5, back = q > 0 ? 10.6 : 8.3, lim = FRONT + (back - FRONT) * Math.sqrt(1 - Math.pow(1 - Math.min(1, e / 3.5), 2)) + .9 * G.noise(x * .24, z * .24, 811); if (n == 3 ? q > 0 ? z < DIG_N : z > DIG_S : d > lim) continue; double u = (d - FRONT) / (lim - FRONT); h = n == 3 ? 5 : Math.max(2, (q > 0 ? 6.6 : 5.3) * Math.sqrt(1 - Math.pow(u, 3) * .8) + 1.1 * G.noise(x * .3, z * .3, 812)); if (n == 1 && q > 0 && Math.abs(S[i] - 419) < 3.4 && d > 7) h = 5; }
            int top = Math.min((int) Math.round(h), g.hi(x, z) - 2 - F); if (top < 2) continue; CAVE[i] = n; TOP[i] = top; for (int y = F + 1; y <= F + top; y++) { String m = G.name(g.get(x, y, z)); if (!m.matches("air|stone|andesite|diorite|granite|tuff|dirt|coarse_dirt|gravel|grass_block|deepslate.*|(mossy_)?stone_bricks|tuff_bricks|cobblestone|mossy_cobblestone|calcite|polished_andesite|(cut_)?sandstone|clay|rooted_dirt|podzol|sand|moss_block")) odd.merge(m + " " + x + "," + y + "," + z, 1, Integer::sum); }
        }
        if (!odd.isEmpty()) System.err.println("  !! 洞窟范围内有建筑方块 " + odd);
    }
    static void shell() {
        for (int z = Z0 + 1; z < Z1; z++) for (int x = X0 + 1; x < X1; x++) {
            int i = id(x, z); if (CAVE[i] < 0) continue; boolean front = front(x, z); for (int y = F + 1; y <= F + TOP[i]; y++) { g.set(x, y, z, G.AIR); IN.add(G.pack(x, y, z)); }
            if (front) { int y = F + TOP[i] + 1; if (y < g.hi(x, z)) g.set(x, y, z, "cut_sandstone"); g.set(x, F, z, floor(CAVE[i], x, z)); IN.add(G.pack(x, F, z)); continue; }
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = F; y <= F + TOP[i] + 1; y++) { int a = x + dx, b = z + dz; if (open(a, y, b) || front(a, b) || IN.contains(G.pack(a, y, b))) continue; if (y >= g.hi(a, b)) continue; int n = owner(a, b); g.set(a, y, b, y == F ? floor(n, a, b) : wall(n, a, y, b)); IN.add(G.pack(a, y, b)); if (y == F && !g.get(a, y - 1, b).isSolidRender()) g.set(a, y - 1, b, "stone"); }
        }
    }
    /** 离该列最近的洞。 */
    static int owner(int x, int z) { int i = id(x, z), n = 0; double b = 1e9; for (int j = 0; j < SPAN.length; j++) { double v = Math.max(SPAN[j][0] - S[i], S[i] - SPAN[j][1]); if (v < b) { b = v; n = j; } } return n; }
    /** 拱窗与灯柱上方露出的土石换成与隧道相同的衬砌；拱顶肩部直接顶着地表的几处，在下面补一层衬砌。 */
    static void lining() {
        Mix m = Mix.of("~stone_bricks*4|deepslate_bricks*1.5|tuff_bricks*2|andesite"); for (int z = Z0 + 1; z < Z1; z++) for (int x = X0 + 1; x < X1; x++) { int i = id(x, z); double d = Math.abs(O[i]); if (d > 5.6 || S[i] < 376 || S[i] > 471) continue; int hi = g.hi(x, z); if (d > 2.6 && d <= FRONT && hi - 1 >= F + 5 && hi <= F + 8 && g.air(x, hi - 1, z)) g.set(x, hi - 1, z, m.at(x, hi - 1, z)); for (int y = F; y <= F + 8 && y < g.hi(x, z); y++) { if (IN.contains(G.pack(x, y, z)) || !G.name(g.get(x, y, z)).matches("stone|dirt|coarse_dirt|grass_block|moss_block|rooted_dirt|podzol|gravel|cobblestone|mossy_cobblestone|granite|diorite|clay|tuff|calcite")) continue; boolean bare = g.air(x, y - 1, z) || g.air(x, y + 1, z) && y + 1 < g.hi(x, z); for (int[] e : STEP) bare |= g.air(x + e[0], y, z + e[1]) && y < g.hi(x + e[0], z + e[1]); if (bare) { g.set(x, y, z, m.at(x, y, z)); IN.add(G.pack(x, y, z)); } } }
    }
    static final Mix MOSS = Mix.of("~moss_block*7|mossy_cobblestone*2|stone|tuff*.6"), DRIP = Mix.of("~stone*2|dripstone_block*3|tuff*2|andesite"), BED = Mix.of("~dripstone_block*2|tuff*2|gravel"); static final String[] STRATA = {"brown_terracotta", "terracotta", "cyan_terracotta", "cyan_terracotta", "cyan_terracotta", "light_gray_terracotta", "smooth_sandstone"};
    static String wall(int n, int x, int y, int z) { return switch (n) { case 0 -> { double v = wave(x, y, z, .15, 821); yield v > -.08 ? "amethyst_block" : v > -.44 ? "calcite" : "smooth_basalt"; } case 1 -> name(MOSS, x, y, z); case 2 -> name(DRIP, x, y, z); default -> STRATA[Math.min(STRATA.length - 1, Math.max(0, y - F - 1 + (x > 94 ? 1 : 0)))]; }; }
    static String floor(int n, int x, int z) { return switch (n) { case 0 -> Math.abs(O[id(x, z)]) + 1.6 * G.noise(x * .3, z * .3, 823) > 5.9 ? "amethyst_block" : "calcite"; case 1 -> "moss_block"; case 2 -> name(BED, x, F, z); default -> G.rnd(x, 1, z, 824) < .3 ? "gravel" : "smooth_sandstone"; }; }
    static String name(Mix m, int x, int y, int z) { return G.name(m.at(x, y, z)); }

    // ---------- 逐列布置 ----------
    static final String[] DIR = {"east", "west", "south", "north"}; static final int[][] STEP = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    static double rnd(int x, int k, int z) { return G.rnd(x, k, z, 831); }
    static void bud(int x, int y, int z, String f, double q) { g.set(x, y, z, (q < .5 ? "amethyst_cluster" : q < .8 ? "large_amethyst_bud" : "medium_amethyst_bud") + "[facing=" + f + "]"); }
    /** 紫晶洞：地面、洞顶与洞壁上长着大小晶簇。 */
    static void geode(int i) {
        int x = i % W + X0, z = i / W + Z0, t = F + TOP[i]; if (front(x, z)) return;
        if (rnd(x, 1, z) < .24) { g.set(x, F, z, "amethyst_block"); bud(x, F + 1, z, "up", rnd(x, 2, z)); } if (rnd(x, 3, z) < .24) { g.set(x, t + 1, z, "amethyst_block"); bud(x, t, z, "down", rnd(x, 4, z)); }
        for (int y = F + 2; y < t; y++) for (int e = 0; e < 4; e++) { int a = x + STEP[e][0], b = z + STEP[e][1]; if (g.air(x, y, z) && !open(a, y, b) && !front(a, b) && G.rnd(x * 5 + e, y, z, 832) < .13) { g.set(a, y, b, "amethyst_block"); bud(x, y, z, DIR[e ^ 1], G.rnd(x, y, z, 833)); } }
    }
    /** 花藤洞：顶上垂着发光浆果，地上是苔藓、杜鹃与垂滴叶。 */
    static void lush(int i) {
        int x = i % W + X0, z = i / W + Z0, t = F + TOP[i]; boolean front = front(x, z); double a = rnd(x, 1, z), b = rnd(x, 2, z), c = rnd(x, 3, z);
        if (a < (front ? .34 : .3) && TOP[i] >= 4) { int n = 1 + (int) (b * (front ? 2 : Math.min(3, TOP[i] - 2))); for (int j = 0; j < n; j++) g.set(x, t - j, z, j == n - 1 ? "cave_vines[age=25,berries=true]" : "cave_vines_plant[berries=" + (G.rnd(x, j, z, 834) < .6) + "]"); } else if (a < .4) g.set(x, t, z, "hanging_roots"); else if (!front && a > .955) g.set(x, t, z, "spore_blossom");
        if (!front && TOP[i] >= 4 && G.noise(x * .37, z * .37, 835) > .2 && !(O[i] > 0 && Math.abs(S[i] - 419) < 3.2)) for (int j = 0; j < (b < .45 ? 2 : 1); j++) if (g.air(x, t - j, z)) g.set(x, t - j, z, (G.rnd(x, j, z, 836) < .55 ? "flowering_azalea_leaves" : "azalea_leaves") + "[distance=7,persistent=true]");
        if (front && c > .3) return; String s = c < .1 ? "flowering_azalea" : c < .15 ? "azalea" : c < .27 ? "short_grass" : c < .35 ? "fern" : c < .47 ? "pink_petals[flower_amount=4]" : c < .53 ? "firefly_bush" : c < .72 ? "moss_carpet" : null; if (s == null || !g.air(x, F + 1, z)) return; g.set(x, F, z, "moss_block"); g.set(x, F + 1, z, s);
    }
    /** 地下湖：湖水约两格深，湖底埋灯；顶上垂钟乳石，露出水面的礁石上立着石笋。 */
    static boolean wet(int x, int z) { int i = id(x, z); if (i < 0 || CAVE[i] != 2 || front(x, z)) return false; double e = Math.min(S[i] - SPAN[2][0], SPAN[2][1] - S[i]); return e > 1.2 && Math.abs(O[i]) > 5.1 + .5 * G.noise(x * .4, z * .4, 841) && G.noise(x * .33, z * .33, 842) < .46; }
    static void lake(int i) {
        int x = i % W + X0, z = i / W + Z0, t = F + TOP[i]; double a = rnd(x, 1, z), b = rnd(x, 2, z), c = rnd(x, 3, z); boolean front = front(x, z), wet = wet(x, z);
        if (wet) { boolean deep = wet(x + 1, z) && wet(x - 1, z) && wet(x, z + 1) && wet(x, z - 1); int y = deep ? F - 1 : F; for (int q = y; q <= F; q++) g.set(x, q, z, "water"); g.set(x, y - 1, z, c < .2 ? "sea_lantern" : name(BED, x, y - 1, z)); g.set(x, y - 2, z, "stone"); if (!deep && c > .72) g.set(x, F, z, "sea_pickle[pickles=" + (2 + (int) (b * 3)) + ",waterlogged=true]"); }
        if (TOP[i] >= 3 && a < (front ? .3 : .4)) drip(x, t, z, 1 + (int) (b * Math.min(front ? 2 : 3, TOP[i] - 2)), -1);
        if (!wet && !front && c < .45) drip(x, F + 1, z, 1 + (int) (rnd(x, 4, z) * 2.4), 1);
        for (int e = 0; e < 4; e++) { int p = x + STEP[e][0], q = z + STEP[e][1], y = F + 2 + (int) (rnd(x, 5 + e, z) * 2); if (y < t && g.air(x, y, z) && !open(p, y, q) && !front(p, q) && rnd(x, 9 + e, z) < .3) g.set(x, y, z, "glow_lichen[" + DIR[e] + "=true]"); }
    }
    /** 一根钟乳石或石笋：dir 为 -1 自 y 向下垂，1 自 y 向上立。空间不够时不放。 */
    static void drip(int x, int y, int z, int n, int dir) { for (int k = 0; k < n; k++) if (!g.air(x, y + dir * k, z)) return; g.set(x, y - dir, z, "dripstone_block"); for (int k = 0; k < n; k++) g.set(x, y + dir * k, z, "pointed_dripstone[thickness=" + (k == n - 1 ? "tip" : k == n - 2 ? "frustum" : k == 0 ? "base" : "middle") + ",vertical_direction=" + (dir < 0 ? "down" : "up") + "]"); }

    // ---------- 定点陈设 ----------
    static int[] cell(double s, double o) { int k = (int) Math.round(s * 2); return new int[]{(int) Math.floor(r.x[k] - r.dz[k] * o), (int) Math.floor(r.z[k] + r.dx[k] * o)}; }
    /** 面向列车的坐标架，落脚处在 (s,o)、高 y。 */
    static SceneProps rig(double s, double o, double y, String more) { int k = (int) Math.round(s * 2); double q = Math.signum(o); return new SceneProps(g, r.x[k] - r.dz[k] * o, y, r.z[k] + r.dx[k] * o, Math.toDegrees(Math.atan2(r.dz[k] * q, -r.dx[k] * q)), "view_range:0.6f," + more); }
    /** 埋在地面里的灯。 */
    static void lamp(double s, double o, String b) { int[] c = cell(s, o); if (open(c[0], F + 1, c[1]) && !(CAVE[id(c[0], c[1])] == 1 && O[id(c[0], c[1])] > 0 && pool(id(c[0], c[1])))) { g.set(c[0], F, c[1], b); g.set(c[0], F + 1, c[1], CAVE[id(c[0], c[1])] == 0 ? "amethyst_cluster[facing=up]" : CAVE[id(c[0], c[1])] == 1 ? "moss_carpet" : "air"); } }
    /** 一根大晶柱：根部在 (side,up)，向左倾 tilt 度，长 len、粗 w，顶端收尖。 */
    static void crystal(SceneProps p, double side, double up, double out, double len, double w, double tilt, String b) {
        double a = Math.toRadians(tilt), sx = -Math.sin(a), sy = Math.cos(a); p.put(side + sx * len / 2, up + sy * len / 2, out, w, len, w * .62, tilt, b).put(side + sx * (len - .03) / 2, up + sy * (len - .03) / 2, out, w * .62, len - .03, w, tilt, b);
        double e = len + w * .2; p.put(side + sx * e, up + sy * e, out, w * .6, w * .42, w * .6, tilt, b); e = len + w * .52; p.put(side + sx * e, up + sy * e, out, w * .3, w * .34, w * .3, tilt, b);
    }
    static void crystals() {
        String on = "brightness:{sky:0,block:15},", dim = "brightness:{sky:0,block:15},", a = "amethyst_block", b = "pearlescent_froglight";
        for (int j = 0; j < 3; j++) { double s = 383.5 + j * 9, m = j == 1 ? -1 : 1; SceneProps p = rig(s, 8.7, F + 1, dim), q = rig(s, 7.5, F + 1, on), l = rig(s, -7.2, F + 1, dim), n = rig(s, -6.3, F + 1, on);
            crystal(p, -1.6 * m, -.4, 0, 3.4, .86, 27 * m, a); crystal(p, -.2 * m, -.4, .1, 4.7, 1.15, 5 * m, a); crystal(p, 1.1 * m, -.4, -.1, 3.8, .92, -19 * m, a); crystal(p, 2.3 * m, -.4, .1, 2.5, .68, -41 * m, a); crystal(p, -2.7 * m, -.4, .3, 1.9, .5, 44 * m, a); crystal(q, .5 * m, -.3, .1, 1.6, .5, -11 * m, a); crystal(q, -.9 * m, -.3, .2, 1.15, .38, 22 * m, a);
            crystal(l, 1.0 * m, -.4, 0, 2.9, .78, -22 * m, a); crystal(l, -.2 * m, -.4, .1, 3.5, .95, 6 * m, a); crystal(l, -1.5 * m, -.4, 0, 2.3, .62, 34 * m, a); crystal(n, .5 * m, -.3, .1, 1.2, .4, -14 * m, a);
            for (double[] c : new double[][]{{-2.7, 7}, {2.8, 7.4}, {-.4, 6.6}, {1.6, 9.2}, {-1.6, 9.4}, {2.4, -5.9}, {-2.5, -6.2}, {.3, -5.8}}) lamp(s + c[0], c[1], b); }
    }
    /** 花藤洞正中的水帘，落进一汪浅池；池底与苔藓下埋灯。 */
    static void falls() {
        for (int z = Z0 + 1; z < Z1; z++) for (int x = X0 + 1; x < X1; x++) { int i = id(x, z); if (CAVE[i] != 1 || O[i] < 5.6 || !pool(i)) continue; for (int y = F + 1; y <= F + 2; y++) if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); g.set(x, F, z, "water"); g.set(x, F - 1, z, rnd(x, 6, z) < .3 ? "sea_lantern" : "clay"); g.set(x, F - 2, z, "stone"); }
        int[] back = null; for (double o = 7; o < 12; o += .2) { int[] c = cell(419, o); if (open(c[0], F + 1, c[1]) && pool(id(c[0], c[1]))) back = c; } if (back == null) return; List<int[]> l = new ArrayList<>(List.of(back)); for (int[] d : STEP) { int x = back[0] + d[0], z = back[1] + d[1], i = id(x, z); if (l.size() < 2 && CAVE[i] == 1 && pool(i) && O[i] > O[id(back[0], back[1])] - .8) l.add(new int[]{x, z}); }
        for (int[] c : l) { int t = F + TOP[id(c[0], c[1])]; for (int y = F + 1; y <= t; y++) g.set(c[0], y, c[1], "water[level=8]"); g.set(c[0], t + 1, c[1], "water"); g.set(c[0], t + 2, c[1], "stone"); }
        for (double s : new double[]{408.5, 411, 413.5, 416, 422.5, 425, 427.5, 430}) { lamp(s, 6.4, "ochre_froglight"); lamp(s + .5, 8.6, "ochre_froglight"); lamp(s + .6, -6.1, "ochre_froglight"); }
    }
    static boolean pool(int i) { return Math.hypot((S[i] - 419) / 3.1, (O[i] - 8) / 2.5) < 1; }
    /** 湖上一条探洞用的小木船，船头立杆挂着灯，船里放着一块刚采的紫晶。 */
    static void boat() {
        SceneProps p = rig(446.2, 7.1, F + .84, ""), l = rig(446.2, 7.1, F + .84, "brightness:{sky:0,block:15},"); String b = "spruce_planks", c = "stripped_birch_wood", d = "dark_oak_planks"; int[] k = cell(446.2, 7.1); for (int x = k[0] - 2; x <= k[0] + 2; x++) for (int z = k[1] - 2; z <= k[1] + 2; z++) for (int y = F + 1; y <= F + 3; y++) if (id(x, z) >= 0 && CAVE[id(x, z)] == 2 && G.name(g.get(x, y, z)).equals("pointed_dripstone")) g.set(x, y, z, G.AIR);
        p.put(0, .05, 0, 2.1, .1, .74, 0, d); for (int e = -1; e <= 1; e += 2) { p.put(0, .22, e * .43, 2.2, .32, .07, 0, b).put(0, .4, e * .455, 2.26, .06, .11, 0, c); for (int f = -1; f <= 1; f += 2) { SceneProps q = p.shift(f * 1.32, 0, e * .24, -f * e * 41); q.put(0, .25, 0, .66, .36, .07, 0, b).put(0, .44, 0, .68, .06, .11, 0, c); } }
        p.put(1.18, .1, 0, .5, .1, .42, 0, d).put(-1.18, .1, 0, .5, .1, .42, 0, d).put(-.55, .3, 0, .24, .05, .84, 0, c).put(.5, .3, 0, .24, .05, .84, 0, c).bar(-1.25, .36, .75, .56, .24, .05, c).put(-1.33, .35, .24, .34, .04, .15, 6, c).put(0, .22, -.05, .5, .5, .5, 0, "amethyst_cluster[facing=up]");
        p.bar(1.42, .3, 1.42, 1.5, 0, .07, b).bar(1.44, 1.47, 1.02, 1.47, 0, .05, b); l.put(1.06, 1.2, 0, .6, .6, .6, 0, "lantern[hanging=true]");
    }

    // ---------- 海洋化石层 ----------
    static final String BONE = "bone_block";
    /** 靠山一侧的岩壁上嵌着一副蛇颈龙骨架，对面是一枚大菊石；地上散着发掘用的灯、木箱与毛刷。 */
    static void fossils() {
        double ax = mid(DIG_N), bx = mid(DIG_S); int[] a = {(int) Math.floor(ax)}, b = {(int) Math.floor(bx)}; String m = "view_range:0.6f,brightness:{sky:0,block:15},"; SceneProps p = new SceneProps(g, ax, F + 1, DIG_N, 0, m), q = new SceneProps(g, bx, F + 1, DIG_S + 1, 180, m); reptile(p); shell(q, 0, 2.35, 1.6, 18, 42); shell(q, -2.2, 1.2, .5, 10, 12); shell(q, 2.2, 1.0, .42, 10, 12);
        for (int e = -1; e <= 1; e += 2) for (int z : new int[]{DIG_N, DIG_S}) { int x = (z == DIG_N ? a : b)[0] + e * 2, v = z + (z == DIG_N ? 1 : -1), y = F + 3; if (CAVE[id(x, v)] != 3) continue; while (y < F + 9 && g.air(x, y, v)) y++; g.set(x, y - 1, v, "lantern[hanging=true]"); }
        Pen w = new Pen(g, 0, 0, 0); int x = a[0], z = DIG_N + 1; w.set(x - 3, F + 1, z, "barrel[facing=up]").set(x - 3, F + 2, z, "lantern").set(x + 2, F + 1, z - 1, "suspicious_gravel").set(x + 3, F + 1, z, "lantern"); item(w, x + 1, z, "brush"); item(w, x - 1, z, "bone");
        x = b[0]; z = DIG_S - 1; w.set(x + 3, F + 1, z, "barrel[facing=up]").set(x + 3, F + 2, z, "lantern").set(x - 3, F + 1, z + 1, "suspicious_gravel").set(x - 3, F + 1, z, "lantern"); item(w, x, z, "nautilus_shell"); item(w, x + 1, z, "brush");
    }
    /** 平放在地上的一件物品。 */
    static void item(Pen w, int x, int z, String id) { Txt.frame(w, x, F + 1, z, "up", "{id:\"minecraft:" + id + "\",count:1}", true); }
    /** 岩壁前那一排的正中。 */
    static double mid(int z) { int lo = 999, hi = -999; for (int x = X0; x <= X1; x++) if (CAVE[id(x, z)] == 3) { lo = Math.min(lo, x); hi = Math.max(hi, x); } return (lo + hi + 1) / 2.0; }
    /** 蛇颈龙：头朝看者左方，长颈、肋笼、四只鳍肢与短尾，宽约六格。 */
    static void reptile(SceneProps p) {
        double[][] s = {{-2.42, 3.2}, {-2.12, 3.22}, {-1.8, 3.08}, {-1.5, 2.86}, {-1.2, 2.66}, {-.85, 2.52}, {-.45, 2.46}, {-.05, 2.46}, {.35, 2.46}, {.75, 2.42}, {1.12, 2.32}, {1.48, 2.2}, {1.84, 2.12}, {2.2, 2.12}, {2.54, 2.2}, {2.84, 2.34}};
        for (int i = 0; i + 1 < s.length; i++) { double w = i < 5 ? .13 + i * .012 : i < 10 ? .2 : .19 - (i - 10) * .022, a = Math.toDegrees(Math.atan2(s[i + 1][1] - s[i][1], s[i + 1][0] - s[i][0])), l = Math.hypot(s[i + 1][0] - s[i][0], s[i + 1][1] - s[i][1]); for (int j = 0; j < 2; j++) { double f = .25 + j * .5, x = s[i][0] + (s[i + 1][0] - s[i][0]) * f, y = s[i][1] + (s[i + 1][1] - s[i][1]) * f; p.put(x, y, .06, l * .42, w, .12, a, BONE); if (i >= 3 && i < 13) p.put(x, y + w * .5 + .05, .045, .05, .12, .07, a, BONE); } }
        for (int i = 0; i < 9; i++) { double x = -.72 + i * .215, k = Math.sin(Math.PI * (i + 1.6) / 11.4), u = 2.42, y = u - .5 * k, z = u - 1.02 * k; p.bar(x, u, x - .09, y, .07, .06, BONE).bar(x - .09, y, x + .05, z, .055, .05, BONE); }
        double[][] fin = {{-.62, 2.3, -1.05, 1.62, .15}, {-.5, 2.62, -.78, 3.18, .12}, {1.12, 2.2, 1.42, 1.58, .14}, {1.05, 2.5, 1.45, 2.98, .11}}, tip = {{-.62, -.5}, {-.42, .52}, {.5, -.44}, {.52, .4}};
        for (int i = 0; i < 4; i++) { double[] f = fin[i], t = tip[i]; p.bar(f[0], f[1], f[2], f[3], .08, f[4], BONE); double a = Math.atan2(t[1], t[0]), l = Math.hypot(t[0], t[1]); for (int j = -1; j <= 1; j++) { double c = a + j * .3, e = l * (j == 0 ? 1 : .84); p.bar(f[2] + Math.cos(c) * .06, f[3] + Math.sin(c) * .06, f[2] + Math.cos(c) * e, f[3] + Math.sin(c) * e, .06, .07, BONE); } }
        p.put(-2.62, 3.24, .09, .42, .27, .18, 4, BONE).put(-2.92, 3.17, .08, .34, .16, .15, 8, BONE).put(-2.8, 3.04, .07, .56, .07, .13, 12, BONE).put(-2.62, 3.28, .185, .11, .1, .02, 4, "black_terracotta").put(-2.97, 3.2, .16, .06, .04, .02, 8, "black_terracotta"); for (int i = 0; i < 4; i++) p.put(-2.72 - i * .085, 3.09 - i * .012, .12, .03, .07, .04, 8, "smooth_quartz");
    }
    /** 菊石：中心在 (x,y)、半径 r 的等角螺线，每圈 n 节、共 all 节，壳环之间露出一线岩石，壳肋凸起、肋间略深。 */
    static void shell(SceneProps p, double x, double y, double r, int n, int all) {
        double step = Math.PI * 2 / n, k = .115; for (int i = 0; i < all; i++) { double a = -.6 + i * step, o = r * Math.exp(-k * i * step), h = o * .455, m = o - h / 2, w = m * step; if (r > 1 && i % 2 == 0) p.put(x + Math.cos(a + step / 2) * m, y + Math.sin(a + step / 2) * m, .05, h * .96, w * 2.02, .1, Math.toDegrees(a + step / 2), "packed_mud"); p.put(x + Math.cos(a) * m, y + Math.sin(a) * m, .075, h * .97, w * .6, .15, Math.toDegrees(a), "smooth_sandstone"); } double c = r * Math.exp(-k * all * step); p.put(x, y, .06, c * 1.3, c * 1.3, .13, 25, "smooth_sandstone");
    }
}
