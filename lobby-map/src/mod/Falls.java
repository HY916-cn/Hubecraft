package mod;

import lobby.*;
import java.util.*;

/** 瀑布寻宝洞：环形崖壁、水帘后的石龛与钟乳石洞，沿潭边小径可至。 */
public final class Falls {
    static final int CX = -107, POOL = 77, F = 78; // 瀑布中线、潭面、水帘后地面
    static final int[] LIP = {-177, -176, -176, -175, -176, -176, -177}; // x = -110..-104 各列崖口
    static double cx(int z) { return CX - Math.max(0, -186 - z) * .6; }

    public static void build(G g, Terrain t) { cliff(g, t); curtain(g, t); Cave.build(g); trail(g, t); ledges(g); }

    /** 以弧形崖线填出谷口绝壁，溪床抬高到水面下两格，两侧并入原有山坡。 */
    static void cliff(G g, Terrain t) {
        int x0 = -132, x1 = -80, z0 = -194, z1 = -164, w = x1 - x0 + 1; double[] nh = new double[w * (z1 - z0 + 1)]; int[] old = new int[nh.length];
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { int i = (z - z0) * w + x - x0, c = G.col(x, z); old[i] = g.hi(x, z); double a = g.h(x, z); boolean stream = t.water[c] > 100; if (stream || z >= -192 && x >= -114 && x <= -100 && a > 100 && (g.h(x - 1, z) < a - 6 || g.h(x + 1, z) < a - 6) && z > -190) a = Math.min(a, 78 + Math.max(0, -176 - z) * 2.6); // 溪槽薄壁按谷坡估算
            double dx = x - cx(z), m = Math.abs(dx), n = G.noise(x * .11, z * .11, 491), top = 121.6 + Math.max(0, -184 - z) * .33 + .16 * Math.max(0, m - 5) - .6 * Math.max(0, m - 9) + .8 * n, zf = -176.4 + .018 * dx * dx + 2.8 * G.noise(x * .15, 3, 492) + 1.5 * G.noise(x * .42, z * .2, 493), v = z <= zf ? top : face(x, z - zf, top); if (m <= 4.5) v = z <= -177 ? top : -1; nh[i] = Math.max(a, v); }
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { int i = (z - z0) * w + x - x0, c = G.col(x, z), wy = t.water[c]; boolean stream = wy > 100 && z <= -177;
            if (stream) { if (z > -193) for (int y = Math.min(old[i], 78); y <= wy - 2; y++) g.set(x, y, z, WildLand.ROCK.at(x, y, z)); g.h[c] = wy - 2; for (int y = wy - 1; y <= wy; y++) if (!G.name(g.get(x, y, z)).equals("water")) g.set(x, y, z, "water"); for (int y = wy + 1; y <= wy + 6; y++) if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); nh[i] = wy - 2; continue; }
            double v = nh[i]; for (int[] d : WildKit.D4) { int k = t.water[G.col(x + d[0], z + d[1])]; if (k > 100 && z + d[1] <= -177 && v > 100) v = Math.max(v, k); } v = Math.rint(v); nh[i] = v; boolean hung = wy > 100 || old[i] > v + 1 && x >= -114 && x <= -100 && z >= -191; if (v <= old[i] && !hung) continue; if (wy == POOL && v <= POOL) continue;
            if (hung) { int from = wy > 100 ? 78 : (int) v + 1; for (int y = from; y <= 127; y++) g.set(x, y, z, G.AIR); if (wy > 100 && v <= POOL) { t.water[c] = (short) POOL; g.set(x, 77, z, "water"); g.set(x, 76, z, "water"); g.set(x, 75, z, WildLand.ROCK.at(x, 75, z)); g.set(x, 74, z, "stone"); g.h[c] = 75; continue; } } g.h[c] = (float) v; t.water[c] = 0; g.occ[c] &= ~G.WATER; }
        for (int z = z0 + 1; z < z1; z++) for (int x = x0 + 1; x < x1; x++) { int i = (z - z0) * w + x - x0, c = G.col(x, z); if (t.water[c] > 0 || g.hi(x, z) == old[i]) continue; for (int y = Math.min(old[i], 74); y <= g.hi(x, z); y++) if (g.air(x, y, z) || G.name(g.get(x, y, z)).equals("water")) g.set(x, y, z, WildLand.ROCK.at(x, y, z)); WildLand.surface(g, x, z, old[i]); }
    }
    /** 崖面剖面：两道随岩脉起伏的石台，其余近乎直立。e 为距崖顶边线的水平距离。 */
    static double face(int x, double e, double top) { double a = .6 + 3.4 * Math.max(0, G.noise(x * .16, 21, 494) + .25), b = a + .6 + 3.8 * Math.max(0, G.noise(x * .13, 57, 494) + .3), h1 = 106 + 8 * G.noise(x * .1, 5, 495), h2 = 91 + 7 * G.noise(x * .12, 8, 495); return e < a ? Math.min(top, h1 + (a - e) * 1.2) : e < b ? h2 + (b - e) * 1.4 : h2 - (e - b) * 12; }
    /** 水帘：崖口溢流，直落潭面；其后掏出石龛。 */
    static void curtain(G g, Terrain t) {
        for (int x = -113; x <= -101; x++) for (int z = -181; z <= -173; z++) { int c = G.col(x, z), k = x + 110; boolean in = k >= 0 && k < 7; int lip = in ? LIP[k] : -178;
            if (in && z >= -178 && z <= lip) { for (int y = 118; y <= 120; y++) g.set(x, y, z, WildLand.ROCK.at(x, y, z)); g.set(x, 121, z, "water"); g.set(x, 122, z, G.AIR); g.set(x, 123, z, G.AIR); t.water[c] = 121; g.occ[c] |= G.WATER; }
            if (in && z == lip + 1) { g.set(x, 121, z, "water[level=1]"); for (int y = F; y <= 120; y++) g.set(x, y, z, "water[level=8]"); pool(g, t, x, z); } else if (z > (in ? lip + 1 : -177) && z <= -174 && g.hi(x, z) < 118 && t.water[c] < 100) { if (Math.abs(x - CX) <= 5) { for (int y = F; y <= 122; y++) g.set(x, y, z, G.AIR); pool(g, t, x, z); } } }
        for (int x = -114; x <= -100; x++) for (int z = -181; z <= -174; z++) { double e = Math.pow((x - CX) / 7.2, 2) + Math.pow((z + 177.2) / 3.6, 2); if (z == (x >= -110 && x <= -104 ? LIP[x + 110] + 1 : 99)) continue; int hy = (int) Math.round(F + 6.4 * Math.sqrt(Math.max(0, 1 - e)) + .8 * G.noise(x * .5, z * .5, 495)); boolean behind = z <= (x >= -110 && x <= -104 ? LIP[x + 110] : -176); if (e >= 1 || !behind) continue; for (int y = F + 1; y <= hy; y++) g.set(x, y, z, G.AIR); g.set(x, F, z, Cave.lane(x, z, 1.5) ? WAY : "~mossy_cobblestone*2|stone*2|andesite|moss_block*1.4"); g.set(x, F - 1, z, "stone"); g.set(x, F - 2, z, "stone"); g.mark(x, z, G.KEEP); g.occ[G.col(x, z)] &= ~G.WATER; }
        // 石龛内的灯火与滴水石，透过水帘隐约可见
        Pen w = WildKit.world(g); for (int[] c : new int[][]{{-111, -179}, {-103, -179}}) { int y = F + 1; if (w.air(c[0], y, c[1])) { w.set(c[0], y, c[1], "mossy_cobblestone_wall"); w.set(c[0], y + 1, c[1], "lantern"); } }
    }
    static void pool(G g, Terrain t, int x, int z) { int c = G.col(x, z); g.set(x, 77, z, "water"); g.set(x, 76, z, "water"); g.set(x, 75, z, "water"); for (int y = 72; y <= 74; y++) g.set(x, y, z, WildLand.ROCK.at(x, y, z)); g.h[c] = 74; t.water[c] = (short) POOL; g.occ[c] |= G.WATER; }

    /** 林荫路终点至水帘：石阶下坡、临水小径、贴崖栈道与汀步，全程约三格宽。 */
    static void trail(G g, Terrain t) {
        Pen w = WildKit.world(g); double[][] in = {{-121.3, -129.5, 90}, {-119.4, -132.8, 89.4}, {-118, -135, 88.9}, {-117.5, -136.6, 88.5}}, shore = {{-117.5, -143.6, 82.4}, {-117.5, -147, 80.8}, {-118.5, -151.5, 79}, {-120.6, -156, 78}, {-121.8, -160.5, 78}, {-121.6, -164.5, 78}}; WildKit.path(g, t, 3.4, WildKit.TRAIL, in); int y = 88; for (int z = -138; z >= -143; z--, y--) for (int x = -120; x <= -116; x++) { boolean s = x >= -119 && x <= -117; w.clear(x, y + 1, z, x, y + 4, z); int b = Math.min(g.hi(x, z), y); w.fill(x, b - 1, z, x, y - (s ? 1 : 0), z, "~mossy_cobblestone*2|cobblestone|stone|moss_block"); if (s) w.set(x, y, z, "~mossy_cobblestone_stairs*2|cobblestone_stairs|andesite_stairs"); if (s) w.set(x, y, z, G.name(w.get(x, y, z)) + "[facing=south]"); g.h[G.col(x, z)] = y; w.mark(x, z, s ? G.ROAD : G.KEEP); if (!s && z % 3 == 0) { w.set(x, y + 1, z, "mossy_cobblestone_wall"); if (z == -141 && x == -120) w.set(x, y + 2, z, "lantern"); } }
        WildKit.path(g, t, 3.4, WildKit.TRAIL, shore); verge(g, 4.2, in); verge(g, 2.8, shore);
        double[][] walk = {{-121.4, -164}, {-120.6, -166.6}, {-118.6, -169.4}, {-116.6, -171.8}, {-114.8, -174}}, stone = {{-114.8, -174}, {-113.4, -176}, {-111.5, -178}}; Spline a = new Spline(walk, false), b = new Spline(stone, false);
        for (int x = -124; x <= -109; x++) for (int z = -180; z <= -162; z++) { double da = near(a, x, z), db = near(b, x, z); int c = G.col(x, z); if ((g.occ[c] & G.ROAD) != 0) continue; if (da < WALK) { for (int k = F + 1; k <= F + 4; k++) w.set(x, k, z, G.AIR); w.set(x, F, z, da > 1.15 ? "stripped_spruce_wood" : "~spruce_planks*4|stripped_spruce_wood"); if (Math.floorMod(x + z, 4) == 0 && da > 1.15 && g.hi(x, z) < F) w.fill(x, g.hi(x, z), z, x, F - 1, z, "stripped_spruce_log"); w.mark(x, z, G.ROAD); } else if (db < 1.7) { for (int k = F + 1; k <= F + 4; k++) w.set(x, k, z, G.AIR); w.fill(x, 74, z, x, F, z, WAY); w.mark(x, z, G.ROAD); } }
        // 栈道临水侧：连续扶手与灯
        for (int z = -162; z >= -176; z--) for (int x = -124; x <= -109; x++) { if ((g.occ(x, z) & G.ROAD) != 0 || !G.name(g.get(x, POOL, z)).equals("water") || !g.air(x, F, z)) continue; boolean adj = false; for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) adj |= (g.occ(x + i, z + k) & G.ROAD) != 0 && near(a, x + i, z + k) < WALK; if (!adj) continue; w.set(x, F, z, "stripped_spruce_wood"); w.set(x, F + 1, z, "spruce_fence"); w.mark(x, z, G.KEEP); if (Math.floorMod(x + 2 * z, 5) == 0) { w.set(x, F + 2, z, "lantern"); w.fill(x, g.hi(x, z), z, x, F - 1, z, "stripped_spruce_log"); } }
        WildKit.post(w, -115, g.hi(-115, -134) + 1, -134, 3, "west"); WildKit.post(w, -115, g.hi(-115, -148) + 1, -148, 3, "west"); WildKit.post(w, -123, g.hi(-123, -153) + 1, -153, 3, "east");
        for (int z = -152; z <= -151; z++) { w.clear(-121, F + 2, z, -121, F + 4, z); w.set(-121, F + 1, z, "mossy_cobblestone"); w.set(-121, F + 2, z, "spruce_stairs[facing=west]"); g.h[G.col(-121, z)] = F + 1; w.mark(-121, z, G.KEEP); } w.set(-125, F, -162, "mossy_cobblestone"); w.clear(-125, F + 1, -162, -125, F + 3, -162); w.set(-125, F + 1, -162, "mossy_cobblestone_wall"); w.set(-125, F + 2, -162, "lantern"); w.mark(-125, -162, G.KEEP); Meta.add("view", "观瀑潭岸", -118.5, F + 2, -151.5, 205, "瀑布潭西岸小径");
    }
    static final double WALK = 1.85; static final String WAY = "~mossy_cobblestone*3|cobblestone*2|andesite"; // 栈道半宽；汀步与洞内主道铺石
    /** 小径两侧留出矮草带，草木从带外起，路口与路面始终看得见。 */
    static void verge(G g, double r, double[]... pts) { Spline s = new Spline(pts, false); for (int k = 0; k < s.n; k++) for (int x = (int) (s.x[k] - r) - 1; x <= s.x[k] + r; x++) for (int z = (int) (s.z[k] - r) - 1; z <= s.z[k] + r; z++) if (Math.hypot(x + .5 - s.x[k], z + .5 - s.z[k]) < r && (g.occ(x, z) & (G.ROAD | G.WATER | G.BUILD)) == 0) g.mark(x, z, G.KEEP); }
    static double near(Spline s, int x, int z) { double d = 99; for (int i = 0; i < s.n; i++) d = Math.min(d, Math.hypot(x + .5 - s.x[i], z + .5 - s.z[i])); return d; }
    /** 崖面与石台上的苔草、垂藤。 */
    static void ledges(G g) {
        for (int z = -192; z <= -165; z++) for (int x = -128; x <= -84; x++) { int y = g.hi(x, z); if ((g.occ(x, z) & (G.WATER | G.ROAD | G.KEEP)) != 0 || y < 79) continue; String n = G.name(g.get(x, y, z)); double r = G.rnd(x, 1, z, 497); if (g.air(x, y + 1, z) && (n.contains("moss_block") || n.equals("grass_block")) && r < .34) g.set(x, y + 1, z, r < .12 ? "fern" : r < .2 ? "short_grass" : r < .25 ? "azalea" : r < .3 ? "flowering_azalea" : "moss_carpet");
            for (int[] d : WildKit.D4) { int o = g.hi(x + d[0], z + d[1]); if (y - o < 7 || G.rnd(x + d[0], 2, z + d[1], 498) > .3 || (g.occ(x + d[0], z + d[1]) & (G.ROAD | G.KEEP)) != 0) continue; int len = 3 + G.hash(x, 3, z, 499) % 9; String f = d[0] == 1 ? "west" : d[0] == -1 ? "east" : d[1] == 1 ? "north" : "south"; for (int k = 0; k < len && y - k > o + 1; k++) if (g.air(x + d[0], y - k, z + d[1]) && G.name(g.get(x, y - k, z)).matches("stone|andesite|tuff|cobblestone|mossy_cobblestone|moss_block|grass_block")) g.set(x + d[0], y - k, z + d[1], "vine[" + f + "=true]"); else break; } }
    }

    /** 洞穴：两室相连，前室低窄，后室高阔。 */
    static final class Cave {
        static final double[][] ROOM = {{-107, -181.5, 2.3, 2.2, 4.2}, {-107.6, -183.6, 2.4, 2.4, 4.4}, {-109, -186, 4.6, 3.6, 6}, {-107.5, -189, 2.6, 2.6, 4.6}, {-106.5, -190.6, 2.6, 2.4, 4.8}, {-106, -196, 7.4, 6, 8.6}}; // 中心 x、z，半径 x、z，高
        static double in(double x, double z) { double b = 9; for (double[] r : ROOM) b = Math.min(b, Math.hypot((x - r[0]) / r[2], (z - r[1]) / r[3])); return b; }
        static double height(double x, double z) { double h = 0; for (double[] r : ROOM) { double q = Math.hypot((x - r[0]) / r[2], (z - r[1]) / r[3]); if (q < 1) h = Math.max(h, r[4] * Math.pow(1 - q * q * .86, .5)); } return h; }
        static boolean pond(int x, int z) { return Math.hypot((x + 101.6) / 2.7, (z + 196.4) / 3.4) < 1; }

        static void build(G g) {
            Pen w = WildKit.world(g); Mix floor = Mix.of("~stone*3|moss_block*3|tuff*2|dripstone_block*1.4|gravel*.8"), wall = Mix.of("~stone*3|tuff*2|dripstone_block*2.4|mossy_cobblestone|andesite|calcite*.5"); int[][] top = new int[48][32];
            for (int x = -120; x <= -92; x++) for (int z = -205; z <= -180; z++) { double q = in(x + .5, z + .5) + .13 * G.noise(x * .45, z * .45, 501); if (q >= 1.45) continue; double hh = height(x + .5, z + .5); int hy = q < 1 ? F + Math.max(2, (int) Math.round(hh + .8 * G.noise(x * .5, z * .5, 502))) : F; if (z > -181 && q >= 1) continue;
                for (int y = F - 3; y <= hy + 3; y++) if (y <= F || y > hy || q >= 1) { if (z >= -181 && y > F) continue; g.set(x, y, z, (y == F && q < 1 && lane(x, z, 1.5) ? Mix.of(WAY) : y <= F ? floor : wall).at(x, y, z)); } if (q >= 1) { for (int y = F + 1; y <= F + 9; y++) if (!g.air(x, y, z) && z < -181) g.set(x, y, z, wall.at(x, y, z)); continue; } for (int y = F + 1; y <= hy; y++) g.set(x, y, z, G.AIR); top[x + 125][z + 210] = hy; }
            // 地下水池
            for (int x = -106; x <= -97; x++) for (int z = -201; z <= -191; z++) if (pond(x, z) && top[x + 125][z + 210] > 0) { g.set(x, F, z, "water"); g.set(x, F - 1, z, "water"); g.set(x, F - 2, z, G.rnd(x, 1, z, 503) < .16 ? "sea_lantern" : "~gravel|clay|stone"); g.set(x, F - 3, z, "stone"); if (G.rnd(x, 2, z, 503) < .14) g.set(x, F + 1, z, "lily_pad"); }
            for (int x = -120; x <= -92; x++) for (int z = -204; z <= -182; z++) { int hy = top[x + 125][z + 210]; if (hy == 0) continue; boolean wet = pond(x, z), lane = lane(x, z, 1.9); double r = G.rnd(x, 1, z, 504), r2 = G.rnd(x, 2, z, 505); int room = hy - F;
                // 顶：钟乳石、发光浆果、垂根
                if (r < .13 && room >= 4) drip(g, x, hy, z, 1 + (int) (r2 * Math.min(3, room - 3)), true); else if (r < .25 && room >= 5) { int len = 1 + (int) (r2 * Math.min(4, room - 4)); for (int k = 0; k < len; k++) g.set(x, hy - k, z, (k == len - 1 ? "cave_vines" : "cave_vines_plant") + "[berries=" + (G.rnd(x, k, z, 506) < .6) + "]"); } else if (r < .3 && !lane) g.set(x, hy, z, "hanging_roots");
                if (wet || lane || !g.air(x, F + 1, z)) continue; double e = in(x + .5, z + .5);
                if (r2 < .1 && e > .6) drip(g, x, F + 1, z, 1 + (int) (r * 12) % 3, false); else if (e > .74 && r2 < .34) { g.set(x, F, z, r2 < .2 ? "budding_amethyst" : "amethyst_block"); g.set(x, F, z, "amethyst_block"); g.set(x, F + 1, z, r2 < .22 ? "amethyst_cluster[facing=up]" : r2 < .28 ? "large_amethyst_bud[facing=up]" : "medium_amethyst_bud[facing=up]"); } else if (r2 > .55 && r2 < .72) { g.set(x, F, z, "moss_block"); g.set(x, F + 1, z, r2 < .6 ? "azalea" : r2 < .65 ? "fern" : "moss_carpet"); } }
            for (int[] c : new int[][]{{-112, -186}, {-105, -189}}) { int y = F + 1; if (top[c[0] + 125][c[1] + 210] == 0) continue; g.set(c[0], y, c[1], "mossy_cobblestone_wall"); g.set(c[0], y + 1, c[1], "lantern"); }
            shrine(w); Meta.add("treasure", "瀑布秘洞", -105.5, F + 1, -196.5, 180, "水帘之后，洞穴尽头");
        }
        /** 是否落在主通道中线 r 格以内；铺面取 1.5，净空取 1.9。 */
        static boolean lane(int x, int z, double r) { double[][] c = {{-111.5, -178}, {-108.5, -179.5}, {-107, -181.3}, {-107.6, -183.6}, {-108.2, -186}, {-107.4, -189}, {-106.4, -191.5}, {-105.6, -196}, {-105.6, -199}}; for (int i = 0; i + 1 < c.length; i++) for (double f = 0; f <= 1; f += .2) if (Math.hypot(x + .5 - G.lerp(f, c[i][0], c[i + 1][0]), z + .5 - G.lerp(f, c[i][1], c[i + 1][1])) < r) return true; return false; }
        static void drip(G g, int x, int y, int z, int n, boolean down) { int s = down ? -1 : 1; for (int k = 0; k < n; k++) if (!g.air(x, y + s * k, z)) return; g.set(x, y - s, z, "dripstone_block"); for (int k = 0; k < n; k++) g.set(x, y + s * k, z, "pointed_dripstone[thickness=" + (k == n - 1 ? "tip" : k == n - 2 ? "frustum" : k == 0 ? "base" : "middle") + ",vertical_direction=" + (down ? "down" : "up") + "]"); }
        /** 尽头的紫晶石台与宝箱。 */
        static void shrine(Pen w) {
            for (int x = -108; x <= -104; x++) for (int z = -202; z <= -199; z++) { w.clear(x, F + 1, z, x, F + 4, z); w.set(x, F, z, "tuff_bricks"); } for (int x = -107; x <= -105; x++) for (int z = -202; z <= -200; z++) w.set(x, F + 1, z, z == -200 ? "tuff_brick_stairs[facing=north]" : x == -106 ? "chiseled_tuff_bricks" : "tuff_bricks"); w.set(-106, F + 2, -201, "chest[facing=south]"); w.fill(-108, F + 1, -203, -104, F + 4, -203, "amethyst_block"); w.set(-106, F + 3, -202, "amethyst_cluster[facing=south]"); for (int x : new int[]{-107, -105}) { w.set(x, F + 2, -202, "amethyst_cluster[facing=up]"); w.set(x, F + 2, -201, "candle[candles=3,lit=true]"); } w.set(-106, F + 2, -202, "amethyst_block"); for (int x : new int[]{-108, -104}) { w.set(x, F + 1, -200, "chiseled_tuff"); w.set(x, F + 2, -200, "lantern"); }
        }
    }
}
