package mod;

import lobby.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 局部地形整形：在高度缓冲上编辑，再统一写回方块并按坡度重铺地表，使挖填与周围自然衔接。 */
final class WildLand {
    /** 到场地边界的距离，内部为负。 */
    interface Dist { double at(double x, double z); }
    static final int LOCK = G.ROAD | G.BUILD | G.RAIL | G.WATER | G.BRIDGE | G.TUNNEL | G.KEEP;
    static final Mix ROCK = Mix.of("~stone*6|andesite*3|tuff*1.6|cobblestone*.8|mossy_cobblestone*.6"), LUSH = Mix.of("~moss_block*8|mossy_cobblestone|stone|rooted_dirt*.6"), GRASS = Mix.of("~grass_block*7|moss_block*3"), EDGE = Mix.of("moss_block*7|grass_block*2");
    final G g; final Terrain t; final int x0, z0, x1, z1, w; final float[] h; final boolean[] edit, lock;

    WildLand(G g, Terrain t, int x0, int z0, int x1, int z1) {
        this.g = g; this.t = t; this.x0 = x0; this.z0 = z0; this.x1 = x1; this.z1 = z1; w = x1 - x0 + 1; int n = w * (z1 - z0 + 1); h = new float[n]; edit = new boolean[n]; lock = new boolean[n];
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { h[i(x, z)] = g.h(x, z); lock[i(x, z)] = (g.occ(x, z) & LOCK) != 0; }
    }
    int i(int x, int z) { return (z - z0) * w + x - x0; }
    boolean in(int x, int z) { return x >= x0 && x <= x1 && z >= z0 && z <= z1; }
    double get(int x, int z) { return in(x, z) ? h[i(x, z)] : g.h(x, z); }
    void set(int x, int z, double v) { if (!in(x, z) || lock[i(x, z)]) return; h[i(x, z)] = (float) v; edit[i(x, z)] = true; }

    static Dist rect(double ax, double az, double bx, double bz, double r) { double cx = (ax + bx + 1) / 2, cz = (az + bz + 1) / 2, hw = (bx + 1 - ax) / 2, hd = (bz + 1 - az) / 2; return (x, z) -> { double qx = Math.abs(x - cx) - hw + r, qz = Math.abs(z - cz) - hd + r; return Math.hypot(Math.max(qx, 0), Math.max(qz, 0)) + Math.min(Math.max(qx, qz), 0) - r; }; }
    static Dist disc(double cx, double cz, double r) { return (x, z) -> Math.hypot(x - cx, z - cz) - r; }

    /** 平整：dist<=0 处取 y，外侧以每格 up（上坡）/down（下坡）的坡度接回原地形。 */
    WildLand level(Dist f, double y, double up, double down) {
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { double e = f.at(x + .5, z + .5); if (e <= 0) { set(x, z, y); continue; } double n = .8 * G.noise(x * .17, z * .17, 411), a = get(x, z), v = G.clamp(a, y - Math.max(0, e - .4 + n) * down, y + Math.max(0, e - .4 + n) * up); if (Math.abs(v - a) > .05) set(x, z, v); }
        return this;
    }
    /** 写回：水边不低于相邻水面，裸岩与草坡按坡度区分。 */
    void apply() {
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; int[] old = new int[h.length];
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { int i = i(x, z); old[i] = g.hi(x, z); if (!edit[i]) continue; double v = Math.round(h[i]); for (int[] d : D) { int c = G.col(x + d[0], z + d[1]); if (t.water[c] > 0) v = Math.max(v, t.water[c]); } g.h[G.col(x, z)] = (float) v; }
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { int i = i(x, z); if (edit[i]) surface(g, x, z, old[i]); }
    }
    /** 临空护墙：way 为路面各列；外侧两格内落差达两格半处，沿路砌高出相邻路面一格的连续石墙，不足五格的零段略去。 */
    static void guard(G g, Collection<Integer> way) {
        Set<Integer> in = new HashSet<>(way); Map<Integer, Float> r = new TreeMap<>(); int[] D = {1, -1, G.SX, -G.SX, G.SX + 1, G.SX - 1, 1 - G.SX, -1 - G.SX};
        for (int c : in) for (int k = 0; k < 8; k++) { int n = c + D[k], x = n % G.SX + G.X0, z = n / G.SX + G.Z0, hy = g.hi(x, z) + 1; if (in.contains(n) || (g.occ[n] & (G.ROAD | G.RAIL | G.BUILD | G.PLAZA | G.WATER | G.BRIDGE)) != 0) continue; if (G.name(g.get(x, hy, z)).equals("spruce_fence")) g.set(x, hy, z, G.AIR); if (k < 4) r.merge(n, g.h[c], Math::max); }
        for (var it = r.entrySet().iterator(); it.hasNext(); ) { var e = it.next(); int c = e.getKey(), x = c % G.SX + G.X0, z = c / G.SX + G.Z0, hy = g.hi(x, z); double low = 999; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (a * a + b * b <= 5) low = Math.min(low, g.h(x + a, z + b)); if (e.getValue() - low < 2.5 || g.h[c] > e.getValue() + .5 || !g.air(x, hy + 1, z) && !Trail.soft(g, x, hy + 1, z)) it.remove(); }
        Set<Integer> left = new TreeSet<>(r.keySet()); while (!left.isEmpty()) { List<Integer> run = new ArrayList<>(); run.add(left.iterator().next()); left.remove(run.get(0)); for (int i = 0; i < run.size(); i++) for (int d : D) if (left.remove(run.get(i) + d)) run.add(run.get(i) + d); if (run.size() < 5) continue;
            for (int c : run) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, fy = (int) Math.floor(r.get(c) + 1e-3); boolean half = r.get(c) - fy > .25; for (int y = Math.max(g.hi(x, z), fy - 5) + 1; y <= fy + 1; y++) g.set(x, y, z, "~mossy_cobblestone*2|cobblestone"); for (int y = fy + 2; y <= fy + 4; y++) if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); if (half) g.set(x, fy + 2, z, "~mossy_cobblestone_slab*2|cobblestone_slab"); g.h[c] = fy + (half ? 1.5f : 1); g.mark(x, z, G.KEEP); } }
    }
    /** 按 g.h 重写一列；old 为原地面高度。 */
    static void surface(G g, int x, int z, int old) {
        int hy = g.hi(x, z); for (int y = hy + 1; y <= old; y++) g.set(x, y, z, G.AIR);
        double low = 999, steep = 0; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { low = Math.min(low, g.h(x + d[0], z + d[1])); steep = Math.max(steep, hy - g.h(x + 3 * d[0], z + 3 * d[1])); }
        double sl = hy - low, n = G.noise(x * .06, z * .06, 64); steep /= 3; boolean bare = sl >= 4 || steep > 1.5 + .5 * n || sl >= 3 && steep > 1.1;
        for (int y = (int) Math.min(Math.min(low, old), hy) - 3; y <= hy; y++) { int dep = hy - y; BlockState s = bare ? dep == 0 && sl < 3 && n > .1 ? GRASS.at(x, y, z) : ROCK.at(x, y, z) : dep == 0 ? (sl >= 1 ? EDGE : GRASS).at(x, y, z) : dep < 4 ? LUSH.at(x, y, z) : ROCK.at(x, y, z); g.set(x, y, z, s); }
    }
}
