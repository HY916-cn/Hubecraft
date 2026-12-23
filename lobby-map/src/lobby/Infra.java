package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 道路、挡土墙、栏杆、铁路、桥梁、跌水。 */
public final class Infra {
    final G g; final Terrain t; static final int N = G.SX * G.SZ;
    public final byte[] road = new byte[N]; final float[] rd = new float[N]; final int[] rk = new int[N];
    Infra(G g, Terrain t) { this.g = g; this.t = t; Arrays.fill(road, (byte) -1);
        for (int i = 0; i < Plan.ROADS.length; i++) { double hw = Plan.ROADS[i].w / 2; for (int c = 0; c < N; c++) { float d = t.roadF[i].dist[c]; if (d > hw) continue; float q = (float) (d / hw); if (road[c] < 0 || q < rd[c]) { road[c] = (byte) i; rd[c] = q; rk[c] = t.roadF[i].i[c]; } } } }

    /** 铺装风格：full, slab, edgeFull, edgeSlab, 导览色。 */
    record Pave(String full, String slab, String edge, String edgeSlab, String guide) {}
    static final Pave TOWN = new Pave("~polished_andesite*4|andesite*3|stone_bricks*3|cracked_stone_bricks*.4", "~polished_andesite_slab*4|andesite_slab*3|stone_brick_slab*3", "cut_sandstone", "cut_sandstone_slab", "orange_concrete");
    static final Map<String, Pave> PAVE = new HashMap<>();
    static { PAVE.put("market", TOWN); PAVE.put("upper", new Pave(TOWN.full, TOWN.slab, TOWN.edge, TOWN.edgeSlab, "polished_sulfur"));
        PAVE.put("promenade", new Pave("~smooth_sandstone*5|cut_sandstone*2|sandstone*.6", "smooth_sandstone_slab*5|cut_sandstone_slab*2", "polished_andesite", "polished_andesite_slab", "light_blue_concrete"));
        PAVE.put("west", new Pave("~stone_bricks*3|polished_andesite*2|andesite*3|mossy_stone_bricks*1.4|mossy_cobblestone", "~stone_brick_slab*3|andesite_slab*3|mossy_stone_brick_slab*1.5", "cobblestone|mossy_cobblestone", "cobblestone_slab|mossy_cobblestone_slab", "lime_concrete")); PAVE.put("westS", PAVE.get("west"));
        PAVE.put("river", new Pave("~stone_bricks*3|andesite*2|mossy_stone_bricks*2|tuff_bricks", "~stone_brick_slab*3|andesite_slab*2|mossy_stone_brick_slab*2", "tuff_bricks", "tuff_brick_slab", "cyan_concrete"));
        PAVE.put("garden", new Pave("~polished_diorite*2|calcite|polished_andesite*2|andesite", "~polished_diorite_slab*2|polished_andesite_slab*2|andesite_slab", "stone_bricks", "stone_brick_slab", "pink_concrete"));
        PAVE.put("hill", new Pave("~cobblestone*2|andesite*3|gravel*1.5|stone*1.5|coarse_dirt", "~cobblestone_slab*2|andesite_slab*3|stone_slab", "mossy_cobblestone|cobblestone", "mossy_cobblestone_slab|cobblestone_slab", "polished_cinnabar"));
        PAVE.put("alley", new Pave("~mossy_stone_bricks|stone_bricks*3|andesite*2|polished_andesite*2", "~stone_brick_slab*3|andesite_slab*2|polished_andesite_slab*2", "stone_bricks", "stone_brick_slab", "orange_concrete")); PAVE.put("eastlink", new Pave(TOWN.full, TOWN.slab, "stone_bricks", "stone_brick_slab", "polished_sulfur")); PAVE.put("camp", new Pave("~cobblestone|andesite*2|coarse_dirt*2|gravel*2|mossy_cobblestone*1.5", "~cobblestone_slab|andesite_slab*2|mossy_cobblestone_slab*1.5", "~podzol|coarse_dirt|mossy_cobblestone", "mossy_cobblestone_slab", "mud_brick")); }

    static String gf(String s) { return s.equals("mud_brick") ? "mud_bricks" : s; }
    void column(int x, int z, float h, String full, String slab) {
        int y = (int) Math.floor(h + 1e-4); boolean half = h - y > .25; for (int k = y + 1; k <= y + 4; k++) if (!g.air(x, k, z)) g.set(x, k, z, G.AIR);
        g.set(x, y, z, Mix.of(full).at(x, y, z)); g.set(x, y - 1, z, G.b("stone")); if (half) g.set(x, y + 1, z, Mix.of(slab).at(x, y + 1, z));
    }
    void roads() {
        for (int c = 0; c < N; c++) if (t.walk[c] > 0 && road[c] < 0) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; column(x, z, g.h[c], "~stone_bricks*3|polished_andesite*2|smooth_stone*2|andesite", "~stone_brick_slab*3|polished_andesite_slab*2|smooth_stone_slab*2|andesite_slab"); }
        for (int c = 0; c < N; c++) { if (road[c] < 0 || (g.occ[c] & (G.WATER)) != 0) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; Plan.Road r = Plan.ROADS[road[c]]; if ((g.occ[c] & G.RAIL) != 0 && t.railF.dist[c] <= 3.6) { double df = r.sp.y[rk[c]] - Plan.rail().y[t.railF.i[c]]; if (Math.abs(df) > 2) continue; }
            Pave p = PAVE.get(r.id); double d = rd[c] * r.w / 2; boolean edge = d > r.w / 2 - 1.0; int s = rk[c] / 2; boolean guide = d < .5 && (s % 6) < 2; String full = edge ? p.edge : guide ? gf(p.guide) : p.full, slab = edge ? p.edgeSlab : guide ? p.guide + "_slab" : p.slab;
            column(x, z, g.h[c], full, slab); }
    }

    // ---------- 挡土墙与栏杆 ----------
    static final Mix WALL = Mix.of("~stone_bricks*6|andesite*2|polished_andesite*1.5|tuff_bricks*1.5|mossy_stone_bricks*.8");
    /** 需要砌筑挡墙的位置：城区、硬质场地与建筑基座。 */
    boolean masonry(int c) { return t.wild[c] < .5 && t.region[c] != 2 || (g.occ[c] & G.PAD) != 0 && (g.occ[c] & G.SOFT) == 0; }
    void walls() {
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { int c = G.col(x, z); if (t.coast[c] < -1 || (g.occ[c] & (G.WATER | G.TUNNEL)) != 0) continue; int hy = g.hi(x, z), low = hy; boolean city = masonry(c); for (int[] d : D) low = Math.min(low, g.hi(x + d[0], z + d[1]));
            int drop = hy - low; boolean paved = (g.occ[c] & (G.ROAD | G.RAIL)) != 0; if (drop < 2) continue; boolean post = Math.floorMod(x * 3 + z * 5, 7) == 0; int foot = (int) Math.ceil(g.h[c] - .01) + 1;
            if (!city) { if (paved && drop >= 3 && (g.occ[c] & G.RAIL) == 0 && !lowRoad(x, z)) fence(x, foot, z, post); continue; }
            for (int y = low; y < hy; y++) g.set(x, y, z, post && drop > 2 ? CREAM.at(x, y, z) : WALL.at(x, y, z)); if ((g.occ[c] & G.BUILD) != 0) continue;
            if (!paved) { g.set(x, hy, z, CREAM.at(x, hy, z)); if (drop >= 3) balustrade(x, hy + 1, z, post); } else if (drop >= 3 && (g.occ[c] & G.RAIL) == 0 && !lowRoad(x, z)) balustrade(x, foot, z, post);
        }
    }
    static final Mix CREAM = Mix.of("cut_sandstone*3|smooth_sandstone*2");
    boolean lowRoad(int x, int z) { int hy = g.hi(x, z); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (hy - g.hi(x + d[0], z + d[1]) >= 3 && (g.occ(x + d[0], z + d[1]) & (G.ROAD | G.BRIDGE)) != 0) return true; return false; }
    void balustrade(int x, int y, int z, boolean post) { if (!g.air(x, y, z)) return; g.set(x, y, z, post ? "cut_sandstone" : "sandstone_wall"); if (post) g.set(x, y + 1, z, G.rnd(x, 0, z, 71) < .4 ? "lantern" : "smooth_sandstone_slab"); }
    void fence(int x, int y, int z, boolean post) { if (!g.air(x, y, z)) return; g.set(x, y, z, "spruce_fence"); if (post && G.rnd(x, 0, z, 72) < .5) g.set(x, y + 1, z, "lantern"); }

    // ---------- 铁路 ----------
    static double deck(double y) { return Math.round(y * 2) / 2.0; }
    void railway() {
        Spline r = Plan.rail(); double[] pier = piers(r);
        // 桥拱与隧道先行
        for (int c = 0; c < N; c++) { int k = t.railF.i[c]; if (k < 0) continue; double d = t.railF.dist[c]; if (d > 5.2) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; int kd = t.railKind[k]; int y = (int) Math.floor(deck(r.y[k]) + 1e-4); boolean half = deck(r.y[k]) - y > .25;
            if (kd == 2) { tunnel(x, z, d, y, k); if (d > 3.6) continue; }
            if (d > 3.6) continue; double side = r.side(k, x + .5, z + .5); double o = side < 0 ? -d : d; if (kd == 1) arch(x, z, d, y, k, pier, r);
            for (int q = y + 1; q <= y + 6; q++) if (!g.air(x, q, z)) g.set(x, q, z, G.AIR);
            boolean crossing = road[c] >= 0 && Math.abs(Plan.ROADS[road[c]].sp.y[rk[c]] - r.y[k]) < 2 || Math.abs(x) < 13 && z > 45 && z < 70;
            String top, sl; double ad = d; int s = k / 2; boolean tie = s % 2 == 0;
            if (ad < .55) { top = tie ? "spruce_planks" : "~gravel*2|andesite"; sl = tie ? "spruce_slab" : "andesite_slab"; } else if (ad < 1.55) { top = "polished_deepslate"; sl = "polished_deepslate_slab"; } else if (ad < 2.5) { top = tie ? "spruce_planks" : "~gravel*2|andesite"; sl = tie ? "spruce_slab" : "andesite_slab"; } else { top = "stone_bricks"; sl = "stone_brick_slab"; }
            if (crossing && !(ad >= .55 && ad < 1.55)) { top = "polished_andesite"; sl = "polished_andesite_slab"; }
            g.set(x, y, z, Mix.of(top).at(x, y, z)); g.set(x, y - 1, z, "stone_bricks"); if (half) g.set(x, y + 1, z, Mix.of(sl).at(x, y + 1, z));
            if (kd == 1 && d > 2.75) { int py = y + (half ? 2 : 1); if (half) g.set(x, y + 1, z, "stone_bricks"); g.set(x, py, z, "stone_brick_wall"); if (Math.abs(pier[k]) < .6 && d > 3.1) g.set(x, py + 1, z, "lantern"); }
            if (kd != 2) g.h[c] = (float) deck(r.y[k]);
        }
        portals(r);
    }
    /** 每个采样点到最近桥墩中心的距离（格）；spanAt 为所在桥孔的半跨。非高架为大值。桥墩避开下方道路。 */
    double[] spanAt;
    double[] piers(Spline r) {
        int n = r.n; double[] p = new double[n]; spanAt = new double[n]; Arrays.fill(p, 999); boolean[] under = new boolean[n]; for (int c = 0; c < N; c++) { int k = t.railF.i[c]; if (k >= 0 && t.railF.dist[c] < 3.6 && (road[c] >= 0 || t.walk[c] > 0)) under[k] = true; }
        int i0 = 0; while (i0 < n && t.railKind[i0] == 1) i0++;
        for (int a = i0; a < i0 + n; ) { if (t.railKind[a % n] != 1) { a++; continue; } int b = a; while (t.railKind[b % n] == 1) b++; double len = (b - a) / 2.0; List<Double> at = new ArrayList<>(List.of(0.0));
            for (int q = a; q < b; q++) if (under[q % n]) { int e = q; for (int m = q; m < Math.min(b, e + 8); m++) if (under[m % n]) e = m; double u1 = (q - a) / 2.0 - 2.6, u2 = (e - a) / 2.0 + 2.6; if (u1 > at.get(at.size() - 1) + 3) at.add(u1); if (u2 < len - 3) at.add(u2); q = e; } at.add(len);
            List<Double> all = new ArrayList<>(); for (int i = 0; i + 1 < at.size(); i++) { double u = at.get(i), w = at.get(i + 1) - u; int m = Math.max(1, (int) Math.round(w / 15)); for (int j = 0; j < m; j++) all.add(u + w * j / m); } all.add(len);
            for (int q = a; q < b; q++) { double u = (q - a) / 2.0; int i = 0; while (i + 2 < all.size() && all.get(i + 1) < u) i++; double u0 = all.get(i), u1 = all.get(i + 1); p[q % n] = u - u0 < u1 - u ? u - u0 : u - u1; spanAt[q % n] = (u1 - u0) / 2; } a = b; } return p;
    }
    static final Mix PIER = Mix.of("~stone_bricks*5|tuff_bricks*1.5|andesite*1.2|mossy_stone_bricks*.8|polished_andesite"), RING = Mix.of("cut_sandstone*3|smooth_sandstone");
    void arch(int x, int z, double d, int y, int k, double[] pier, Spline r) {
        int gy = g.hi(x, z); double u = Math.abs(pier[k]), half = spanAt[k], pw = 1.7; int top = y - 2; if (d > 3.2) { g.set(x, y - 1, z, "stone_brick_stairs[half=top,facing=" + inward(r, k, x, z) + "]"); return; }
        int hgt = top - gy; if (hgt <= 0) return; double a = half - pw, rise = Math.min(a, Math.max(1.2, Math.min(hgt - .5, a))), cy = top - .2 - rise; double e = half - u; boolean face = d > 2.2;
        for (int q = gy - 1; q <= top; q++) { double v = q - cy; double rho = v <= 0 ? e / a : Math.hypot(e / a, v / rise); if (rho < 1) continue; boolean ring = face && (v > 0 ? rho < 1 + 1.25 / Math.min(a, rise) : e < a + 1.1 && v > -1); boolean base = q <= gy + 1; g.set(x, q, z, ring ? RING.at(x, q, z) : base ? G.b("polished_andesite") : PIER.at(x, q, z)); }
    }
    static String inward(Spline r, int k, int x, int z) { double ax = r.x[k] - x - .5, az = r.z[k] - z - .5; return Math.abs(ax) > Math.abs(az) ? (ax > 0 ? "east" : "west") : (az > 0 ? "south" : "north"); }
    static final Mix LINING = Mix.of("~stone_bricks*4|deepslate_bricks*1.5|tuff_bricks*2|andesite");
    void tunnel(int x, int z, double d, int y, int k) {
        double top = d < 3.6 ? 4.2 + 2.2 * Math.sqrt(1 - (d / 3.9) * (d / 3.9)) : 0; for (int q = y; q <= y + 8; q++) { double v = q - y; if (d <= 3.6 && v >= 1 && v <= top) g.set(x, q, z, G.AIR); else if (v <= (d < 3.6 ? top + 1.3 : 5.2 - (d - 3.6)) + .01) if (!g.air(x, q, z)) g.set(x, q, z, LINING.at(x, q, z)); }
        int s = k / 2; if (d > 3.6 && d < 4.7 && s % 9 < 2) for (int q = y + 1; q <= y + 4; q++) g.set(x, q, z, q == y + 3 ? "waxed_copper_bulb[lit=true]" : "polished_andesite");
    }
    void portals(Spline r) {
        int n = r.n; for (int k = 0; k < n; k++) { int a = t.railKind[k], b = t.railKind[(k + 1) % n]; if ((a == 2) == (b == 2)) continue; int y = (int) Math.floor(deck(r.y[k]) + 1e-4); boolean in = b == 2; // 从隧道外沿切线方向向外两格立门洞
            for (int st = -1; st <= 2; st++) { int kk = Math.floorMod(k + (in ? -st : st), n); double px = r.x[kk], pz = r.z[kk], nx = -r.dz[kk], nz = r.dx[kk]; for (double o = -7.5; o <= 7.5; o += .4) { int x = (int) Math.floor(px + nx * o), z = (int) Math.floor(pz + nz * o); double d = Math.abs(o); double top = d < 3.6 ? 4.2 + 2.2 * Math.sqrt(1 - (d / 3.9) * (d / 3.9)) : 0; int cap = 9 - (int) Math.max(0, (d - 4.5) * 1.2); if (G.in(x, z) && road[G.col(x, z)] >= 0 && g.hi(x, z) > y + 4) cap = Math.min(cap, g.hi(x, z) - y - 1); for (int q = 0; q <= cap; q++) { boolean open = d <= 3.6 && q >= 1 && q <= top; if (open) { g.set(x, y + q, z, G.AIR); continue; } if (q == 0 && d <= 3.6) continue; boolean ring = d <= 4.7 && q <= top + 1.6 || d > 3.6 && d < 4.7 && q <= 5; String m = q == cap && cap == 9 - (int) Math.max(0, (d - 4.5) * 1.2) ? "smooth_stone_slab" : ring ? "cut_sandstone" : d > 5.6 && d < 6.8 ? "polished_andesite" : "~stone_bricks*4|tuff_bricks|mossy_stone_bricks"; g.set(x, y + q, z, Mix.of(m).at(x, y + q, z)); } } } }
    }

    // ---------- 跨河桥 ----------
    void bridges() {
        for (int i = 0; i < Plan.ROADS.length; i++) { Plan.Road r = Plan.ROADS[i]; Spline.Field f = r.sp.field(r.w / 2 + 1.6); for (int k = 0; k < r.sp.n; k++) if (t.span[i][k]) { int b = k; while (b + 1 < r.sp.n && t.span[i][b + 1]) b++; bridge(r, f, k - 5, b + 5); k = b; } }
        overpass();
    }
    /** 石拱桥：按跨度分孔，桥面微拱，桥墩落到河床或谷坡。 */
    void bridge(Plan.Road r, Spline.Field f, int a, int b) {
        Pave p = PAVE.get(r.id); double mid = (a + b) / 2.0, L = (b - a) / 4.0; int spans = Math.max(1, (int) Math.round(L * 2 / 13)); double bay = L * 2 / spans;
        for (int c = 0; c < N; c++) { int k = f.i[c]; if (k < a || k > b) continue; double d = f.dist[c]; if (d > r.w / 2 + 1.1) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; double u = (k - mid) / 2 / L, y = Math.round((r.sp.y[k] + Math.min(1, L / 24) * (1 - u * u)) * 2) / 2.0; int fy = (int) Math.floor(y), bed = Math.min(g.hi(x, z), t.water[c] > 0 ? t.water[c] - 1 : 999); boolean para = d > r.w / 2;
            double s = (k - a) / 2.0, q = s / bay - Math.floor(s / bay), e = Math.abs(q - .5) * bay, hw = bay / 2 - 1.1, rise = Math.min(hw, Math.max(1.5, fy - 1.6 - Math.max(bed, t.water[c]))), cy = fy - 1.4 - rise;
            for (int v = bed - 1; v < fy; v++) { double up = v - cy, rho = up <= 0 ? e / hw : Math.hypot(e / hw, up / rise); if (rho < 1) continue; boolean ring = d > r.w / 2 - .6 && (up > 0 ? rho < 1 + 1.2 / Math.min(hw, rise) : e < hw + 1 && up > -1); g.set(x, v, z, (ring ? RING : PIER).at(x, v, z)); }
            g.h[c] = (float) y; g.occ[c] |= G.ROAD | G.BRIDGE; boolean edge = d > r.w / 2 - 1, guide = d < .5 && (k / 2 % 6) < 2; column(x, z, (float) y, edge ? p.edge : guide ? gf(p.guide) : p.full, edge ? p.edgeSlab : guide ? p.guide + "_slab" : p.slab); g.set(x, fy - 1, z, "stone_bricks");
            if (para) { if (y - fy > .25) g.set(x, fy + 1, z, "stone_bricks"); int py = (int) Math.ceil(y - .01) + 1; boolean post = Math.floorMod((int) Math.round((k - mid) / 2), 7) == 0; g.set(x, py, z, post ? "cut_sandstone" : "sandstone_wall"); if (post) g.set(x, py + 1, z, "lantern"); } }
    }
    /** 道路跨越铁路的桥。 */
    void overpass() {
        Spline rl = Plan.rail(); for (Plan.Road r : Plan.ROADS) { Spline.Field f = r.sp.field(r.w / 2 + 1.1); for (int c = 0; c < N; c++) { int k = f.i[c]; if (k < 0 || t.railF.i[c] < 0 || t.railF.dist[c] > 6.5) continue; double ry = rl.y[t.railF.i[c]], y = Math.round(r.sp.y[k] * 2) / 2.0; if (y - ry < 5) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0; double d = f.dist[c]; int fy = (int) Math.floor(y); Pave p = PAVE.get(r.id); boolean para = d > r.w / 2; double rdist = t.railF.dist[c]; int un = (int) Math.round(ry + 5.4 + (rdist > 3.6 ? -(rdist - 3.6) * 1.5 : 0)); for (int q = Math.min(un, fy - 1); q < fy; q++) g.set(x, q, z, PIER.at(x, q, z)); if (rdist > 4.2) for (int q = (int) ry; q < fy; q++) { if (q == (int) ry + 4 && rdist < 5.4 && t.railF.i[c] / 2 % 7 < 2) g.set(x, q, z, "waxed_copper_bulb[lit=true]"); else g.set(x, q, z, PIER.at(x, q, z)); } column(x, z, (float) y, p.full, p.slab); g.set(x, fy - 1, z, "stone_bricks"); g.h[c] = (float) y; if (para) { if (y - fy > .25) g.set(x, fy + 1, z, "stone_bricks"); g.set(x, (int) Math.ceil(y - .01) + 1, z, "stone_brick_wall"); } } }
    }
    // ---------- 收尾：消除路面上超过半格的台阶 ----------
    static String slabOf(String n) { for (String q : new String[]{n + "_slab", n.replaceAll("s$", "") + "_slab", n.replace("_block", "") + "_slab"}) if (G.exists(q)) return q; return "andesite_slab"; }
    /** 与轨面同高的平交口。 */
    boolean track(int c) { return (g.occ[c] & G.RAIL) != 0 && t.railF.dist[c] < 3.7 && Math.abs(g.h[c] - Plan.rail().y[t.railF.i[c]]) < 1.6; }
    void ease() {
        for (int c = 0; c < N; c++) if (road[c] >= 0 && rd[c] * Plan.ROADS[road[c]].w / 2 < Plan.ROADS[road[c]].w / 2 - 1.05 && (g.occ[c] & (G.ROAD | G.BRIDGE)) != 0) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = (int) Math.ceil(g.h[c] - .01); for (int q = y + 1; q <= y + 2; q++) if (!g.air(x, q, z)) { String m = G.name(g.get(x, q, z)); if (m.endsWith("_fence") || m.endsWith("_wall") || m.equals("lantern") || m.equals("cut_sandstone") || m.endsWith("slab")) g.set(x, q, z, G.AIR); } } // 路心不留栏杆
        BitSet path = new BitSet(N); float[] s = g.h.clone(); int[] D = {1, -1, G.SX, -G.SX};
        for (int c = 0; c < N; c++) { if ((g.occ[c] & (G.ROAD | G.BRIDGE)) == 0) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = (int) Math.ceil(g.h[c] - .01); if (g.air(x, y + 1, z) && g.air(x, y + 2, z)) path.set(c); }
        for (int it = 0; it < 16; it++) { boolean any = false; for (int c = path.nextSetBit(0); c >= 0; c = path.nextSetBit(c + 1)) for (int o : D) { int n = c + o; if (!path.get(n)) continue; float df = s[n] - s[c]; if (df <= .5f || df > 2.6f) continue; if (!track(c)) s[c] += .5f; else if (!track(n)) s[n] -= .5f; else continue; any = true; } if (!any) break; }
        for (int c = path.nextSetBit(0); c >= 0; c = path.nextSetBit(c + 1)) { if (s[c] == g.h[c]) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y0 = (int) Math.floor(g.h[c] + 1e-4), y = (int) Math.floor(s[c] + 1e-4); BlockState m = g.get(x, y0, z); if (m.isAir()) continue; for (int q = Math.min(y, y0); q <= y + 3; q++) g.set(x, q, z, q <= y ? m : G.AIR); if (s[c] - y > .25) g.set(x, y + 1, z, slabOf(G.name(m))); g.h[c] = s[c]; }
    }
    public void build() { roads(); walls(); railway(); bridges(); ease(); }
}
