package lobby;

import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.awt.image.BufferedImage;
import java.util.*;

/** 步行可达性检查：以玩家碰撞箱（宽 0.6、高 1.8）从出生点遍历全图，核对登记地点能否走到、是否需要跳跃、有无走进去出不来的地方。 */
public class Walk {
    final G g; static final double[][] RG = {{.2, .8, .2, .8}, {0, .5, .2, .8}, {.5, 1, .2, .8}, {.2, .8, 0, .5}, {.2, .8, .5, 1}};
    final float[][][] box = new float[G.STATES.length][][]; final boolean[] wet = new boolean[G.STATES.length], climb = new boolean[G.STATES.length];
    Walk(G g) { this.g = g; }

    float[][] of(int id) {
        if (box[id] != null) return box[id]; BlockState s = G.STATES[id]; List<AABB> l = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs(); float[][] r = new float[5][];
        for (int k = 0; k < 5; k++) { double[] q = RG[k]; float[] t = new float[l.size() * 2]; int n = 0; for (AABB b : l) if (b.maxX > q[0] + 1e-6 && b.minX < q[1] - 1e-6 && b.maxZ > q[2] + 1e-6 && b.minZ < q[3] - 1e-6) { t[n++] = (float) b.minY; t[n++] = (float) b.maxY; } r[k] = Arrays.copyOf(t, n); }
        String nm = G.name(s); wet[id] = !s.getFluidState().isEmpty(); climb[id] = nm.equals("ladder") || nm.endsWith("vine") || nm.endsWith("vines") || nm.endsWith("vines_plant") || nm.equals("scaffolding") || nm.equals("bubble_column"); return box[id] = r;
    }
    int id(int x, int y, int z) { return G.in(x, y, z) ? g.v[G.idx(x, y, z)] : 0; }
    /** 区域内不高于 lim 的最高承托面；遇到水面时返回水面高度并置 water。 */
    boolean water; float below(int x, int z, int k, float lim) {
        water = false; for (int y = Math.min(G.Y1, (int) Math.floor(lim)); y >= G.Y0; y--) { int i = id(x, y, z); float[] b = of(i)[k]; float m = -9; for (int j = 0; j < b.length; j += 2) if (y + b[j + 1] <= lim + 1e-3) m = Math.max(m, y + b[j + 1]); if (m > -9) return m; if (wet[i] && y + .875f <= lim && !wet[id(x, y + 1, z)]) { water = true; return y + .875f; } } return -99;
    }
    boolean clear(int x, int z, int k, float a, float b) { for (int y = (int) Math.floor(a) - 1; y <= (int) Math.floor(b); y++) { float[] q = of(id(x, y, z))[k]; for (int j = 0; j < q.length; j += 2) if (y + q[j + 1] > a + 1e-3 && y + q[j] < b - 1e-3) return false; } return true; }

    static long key(int x, int z, float f) { return ((long) (x - G.X0) << 40) | ((long) (z - G.Z0) << 20) | Math.round(f * 16); }
    static int kx(long k) { return (int) (k >> 40) + G.X0; } static int kz(long k) { return (int) (k >> 20 & 0xfffff) + G.Z0; } static float kf(long k) { return (k & 0xfffff) / 16f; }
    static final int[][] DIR = {{1, 0, 2, 1}, {-1, 0, 1, 2}, {0, 1, 4, 3}, {0, -1, 3, 4}};

    /** 遍历结果：level 0 步行、1 需跳跃、2 坠落或游水后可达。 */
    final Long2ByteOpenHashMap seen = new Long2ByteOpenHashMap(); final LongArrayList from = new LongArrayList(), to = new LongArrayList();
    void run(int x0, int z0, float f0) {
        seen.defaultReturnValue((byte) 9); ArrayDeque<Long>[] q = new ArrayDeque[]{new ArrayDeque<>(), new ArrayDeque<>(), new ArrayDeque<>()}; long s = key(x0, z0, below(x0, z0, 0, f0 + .6f)); seen.put(s, (byte) 0); q[0].add(s);
        for (int lv = 0; lv < 3; lv++) while (!q[lv].isEmpty()) { long k = q[lv].poll(); if (seen.get(k) != lv) continue; int x = kx(k), z = kz(k); float f = kf(k); int fy = (int) Math.floor(f + 1e-3), here = id(x, fy, z); of(here); float dep = fy + .889f - f; boolean inW = wet[here] && (dep > .4f || dep < .1f), cl = climb[here] || climb[id(x, fy - 1, z)] && of(id(x, fy - 1, z)) != null;
            if (inW && dep > .4f && !wet[id(x, fy + 1, z)]) edge(q, k, key(x, z, fy + .875f), lv, 0); if (climb[here] || cl) { if (climb[here] && clear(x, z, 0, f + .1f, f + 2.8f)) edge(q, k, key(x, z, fy + 1), lv, 0); of(id(x, fy - 1, z)); if (climb[id(x, fy - 1, z)]) edge(q, k, key(x, z, fy - 1), lv, 0); }
            for (int[] d : DIR) { int nx = x + d[0], nz = z + d[1]; if (!G.in(nx, nz)) continue; int side = id(nx, fy, nz); of(side); if (climb[side] && clear(nx, nz, 0, f, f + 1.8f)) edge(q, k, key(nx, nz, fy), lv, 0);
                float lim = f + (inW ? .3f : 1.252f); for (int it = 0; it < 5; it++) { float f2 = below(nx, nz, 0, lim); boolean w2 = water; if (f2 < -50) break; if (w2 && f2 < f - .1f && !inW || w2 && inW) { if (clear(nx, nz, 0, Math.min(f, f2), f + 1.8f) && clear(x, z, d[2], f, f + 1.8f)) edge(q, k, key(nx, nz, f2), lv, f2 < f - 1.3 || !inW ? 2 : 0); break; }
                    int fb = (int) Math.floor(f2 + 1e-3); of(id(nx, fb, nz)); of(id(nx, fb + 1, nz)); if (w2 || wet[id(nx, fb, nz)] && wet[id(nx, fb + 1, nz)]) break; // 不进入水下
                    if (clear(nx, nz, 0, f2, f2 + 1.8f)) { float h1 = below(nx, nz, d[3], Math.max(f, f2)); if (h1 < f - 4) h1 = Math.min(f, f2); float c = Math.max(f, h1); if (clear(x, z, d[2], c, c + 1.8f) && clear(nx, nz, d[3], c, c + 1.8f) && clear(nx, nz, 0, f2, c + 1.8f)) { boolean walk = h1 - f <= .6f && f2 - Math.max(h1, Math.min(f, f2)) <= .6f; if (walk) { edge(q, k, key(nx, nz, f2), lv, f - f2 > 1.3 ? 2 : 0); break; } if (clear(x, z, 0, f, f2 + 1.8f)) { edge(q, k, key(nx, nz, f2), lv, 1); } } }
                    if (f2 < f - .6) break; lim = f2 - .02f; } }
        }
    }
    void edge(ArrayDeque<Long>[] q, long a, long b, int lv, int cost) { int n = Math.max(lv, cost); from.add(a); to.add(b); if (seen.get(b) > n) { seen.put(b, (byte) n); q[n].add(b); } }

    /** 从需跳跃的地点往回找最近的起跳处。 */
    String first(Meta.Spot s) {
        Long2ObjectOpenHashMap<LongArrayList> rev = new Long2ObjectOpenHashMap<>(); for (int i = 0; i < from.size(); i++) if (seen.get(to.getLong(i)) == 1 && seen.get(from.getLong(i)) < 2) rev.computeIfAbsent(to.getLong(i), k -> new LongArrayList(4)).add(from.getLong(i));
        LongOpenHashSet done = new LongOpenHashSet(); LongArrayFIFOQueue q = new LongArrayFIFOQueue(); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (float f = -1; f <= 1; f += .0625f) { long k = key((int) Math.floor(s.x()) + dx, (int) Math.floor(s.z()) + dz, (float) (Math.round(s.y() * 16) / 16.0 + f)); if (seen.get(k) == 1 && done.add(k)) q.enqueue(k); }
        while (!q.isEmpty()) { long k = q.dequeueLong(); LongArrayList l = rev.get(k); if (l != null) for (long p : l) { if (seen.get(p) == 0) return String.format("，最近的起跳处 (%d,%.2f,%d)→(%d,%.2f,%d)", kx(p), kf(p), kz(p), kx(k), kf(k), kz(k)); if (done.add(p)) q.enqueue(p); } } return "";
    }
    /** 沿道路中心线核对：打印不能直接步行经过的路段。 */
    void roads() { for (Plan.Road r : Plan.ROADS) { StringBuilder b = new StringBuilder(); int n = 0; for (int k = 0; k < r.sp.n; k += 2) { int x = (int) Math.floor(r.sp.x[k]), z = (int) Math.floor(r.sp.z[k]), best = 9; for (float f = -3; f <= 3.01f; f += .0625f) best = Math.min(best, seen.get(key(x, z, (float) (Math.round(r.sp.y[k] * 16) / 16.0 + f)))); if (best > 0 && n++ < 8) b.append(String.format(" (%d,%d)%s", x, z, best == 9 ? "断" : best == 1 ? "跳" : "落")); } if (n > 0) System.err.println("  道路 " + r.name + " 有 " + n + " 处不能直接走过：" + b); } }
    static final String[] LV = {"步行", "需跳跃", "坠落/游水"};
    /** 检查登记地点并打印不可达、需跳跃的地点与无法返回的区域；png 非空时输出可达性平面图。 */
    /** 从出生点遍历全图，并求出走得进去却走不回来的站位。 */
    static Walk scan(G g) {
        Walk w = new Walk(g); double sx = .5, sy = 80, sz = 6.5; for (Meta.Spot s : Meta.ALL) if (s.kind().equals("spawn")) { sx = s.x(); sy = s.y(); sz = s.z(); } w.run((int) Math.floor(sx), (int) Math.floor(sz), (float) sy);
        long root = key((int) Math.floor(sx), (int) Math.floor(sz), w.below((int) Math.floor(sx), (int) Math.floor(sz), 0, (float) sy + .6f)); Long2ObjectOpenHashMap<LongArrayList> rev = new Long2ObjectOpenHashMap<>(); for (int i = 0; i < w.from.size(); i++) rev.computeIfAbsent(w.to.getLong(i), k -> new LongArrayList(4)).add(w.from.getLong(i));
        LongOpenHashSet back = w.back; LongArrayFIFOQueue q = new LongArrayFIFOQueue(); back.add(root); q.enqueue(root); while (!q.isEmpty()) { LongArrayList l = rev.get(q.dequeueLong()); if (l != null) for (long k : l) if (back.add(k)) q.enqueue(k); }
        for (long k : w.seen.keySet()) if (!back.contains(k)) w.trap.add(k); return w;
    }
    final LongOpenHashSet back = new LongOpenHashSet(), trap = new LongOpenHashSet();
    /** 自然地形上的小坑：按离入口的步数逐级垫高坑底，使玩家能跳着走出来。返回垫高的格数。 */
    static int fill(G g, String mat) {
        int n = 0; for (int pass = 0; pass < 3; pass++) { Walk w = scan(g); Long2LongOpenHashMap door = new Long2LongOpenHashMap(); for (int j = 0; j < w.from.size(); j++) { long a = w.from.getLong(j), b = w.to.getLong(j); if (w.trap.contains(b) && !w.trap.contains(a) && (!door.containsKey(b) || kf(door.get(b)) > kf(a))) door.put(b, a); } int m = 0;
            Long2IntOpenHashMap want = new Long2IntOpenHashMap(); ArrayDeque<long[]> q = new ArrayDeque<>(); for (var e : door.long2LongEntrySet()) q.add(new long[]{e.getLongKey(), (int) Math.ceil(kf(e.getLongValue()) - 1.2)}); while (!q.isEmpty()) { long[] c = q.poll(); if (c[1] <= kf(c[0]) || want.getOrDefault(c[0], -99) >= c[1]) continue; want.put(c[0], (int) c[1]); for (int[] d : DIR) for (int e = -20; e <= 20; e++) { long b = key(kx(c[0]) + d[0], kz(c[0]) + d[1], kf(c[0]) + e / 16f); if (w.trap.contains(b)) q.add(new long[]{b, c[1] - 1}); } }
            for (long k : w.trap) { int x = kx(k), z = kz(k), y = (int) Math.floor(kf(k)); if (g.get(x, y, z).is(Blocks.WATER) && g.get(x, y, z).getFluidState().isSource() && g.get(x, y - 1, z).isSolidRender()) { g.set(x, y, z, "smooth_sandstone_slab[waterlogged=true]"); m++; } }
            for (var e : want.long2IntEntrySet()) { int x = kx(e.getLongKey()), z = kz(e.getLongKey()), lo = (int) Math.floor(kf(e.getLongKey()) + .01), hi = e.getIntValue(), deck = lo < g.h(x, z) - 3 ? 0 : G.RAIL | G.BRIDGE; if ((g.occ(x, z) & (G.BUILD | G.ROAD | G.PLAZA | deck | (mat == null ? G.KEEP : 0))) != 0) continue; BlockState floor = g.get(x, lo - 1, z); if (!floor.isSolidRender() && !(floor.getBlock() instanceof LeavesBlock)) { floor = g.get(x, lo - 2, z); if (!floor.isSolidRender()) continue; lo--; } boolean ok = true; for (int y = lo; y < hi + 2; y++) { BlockState b = g.get(x, y, z); ok &= y >= hi ? b.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() : !b.isSolidRender(); ok &= b.getFluidState().isEmpty(); } if (!ok || hi <= lo) continue; boolean grass = floor.is(Blocks.GRASS_BLOCK); if (grass) g.set(x, lo - 1, z, "dirt"); for (int y = lo; y < hi; y++) g.set(x, y, z, mat != null ? G.b(mat) : grass && y < hi - 1 ? G.b("dirt") : floor); m += hi - lo; }
            n += m; if (m == 0) break; } return n;
    }
    public static Walk check(G g, String png) throws Exception {
        Walk w = scan(g); w.roads(); LongOpenHashSet back = w.back, trap = w.trap;
        int bad = 0; for (Meta.Spot s : Meta.ALL) { int best = 9; boolean ret = false; for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (float f = -1; f <= 1; f += .0625f) { long k = key((int) Math.floor(s.x()) + dx, (int) Math.floor(s.z()) + dz, (float) (Math.round(s.y() * 16) / 16.0 + f)); int v = w.seen.get(k); if (v < best) { best = v; ret = back.contains(k); } else if (v == best && back.contains(k)) ret = true; } if (best == 0 && ret) continue; bad++; System.err.printf("  地点 [%s] %s (%.1f, %.1f, %.1f): %s%s%n", s.kind(), s.name(), s.x(), s.y(), s.z(), best == 9 ? "无法到达" : LV[best] + (best == 1 ? w.first(s) : ""), ret || best == 9 ? "" : "，且无法返回"); }
        int total = trap.size(); List<long[]> groups = new ArrayList<>(); LongOpenHashSet left = new LongOpenHashSet(trap); while (!left.isEmpty()) { long a = left.iterator().nextLong(); left.remove(a); LongArrayFIFOQueue z = new LongArrayFIFOQueue(); z.enqueue(a); int n = 0; long mn = a; while (!z.isEmpty()) { long k = z.dequeueLong(); n++; int x = kx(k), zz = kz(k); float f = kf(k); for (int[] d : DIR) for (int e = -16; e <= 16; e++) { long b = key(x + d[0], zz + d[1], f + e / 16f); if (left.remove(b)) z.enqueue(b); } } groups.add(new long[]{n, mn}); }
        groups.sort((a, b) -> Long.compare(b[0], a[0])); System.err.printf("  登记地点 %d 处，需留意 %d 处；可到达站位 %d，困住玩家的站位 %d（%d 片）%n", Meta.ALL.size(), bad, w.seen.size(), total, groups.size()); for (int i = 0; i < Math.min(12, groups.size()); i++) { long k = groups.get(i)[1]; long in = 0, at = 0; LongOpenHashSet gs = new LongOpenHashSet(); LongArrayFIFOQueue fz = new LongArrayFIFOQueue(); gs.add(k); fz.enqueue(k); while (!fz.isEmpty()) { long b = fz.dequeueLong(); for (int[] d : DIR) for (int e = -16; e <= 16; e++) { long c = key(kx(b) + d[0], kz(b) + d[1], kf(b) + e / 16f); if (trap.contains(c) && gs.add(c)) fz.enqueue(c); } } for (int j = 0; j < w.from.size(); j++) if (gs.contains(w.to.getLong(j)) && !trap.contains(w.from.getLong(j))) { in = w.from.getLong(j); at = w.to.getLong(j); break; } System.err.printf("    被困区 %d 格：约 (%d, %.1f, %d)，入口 (%d, %.2f, %d)→(%d, %.2f, %d)%n", groups.get(i)[0], kx(k), kf(k), kz(k), kx(in), kf(in), kz(in), kx(at), kf(at), kz(at)); }
        if (png != null) { BufferedImage im = new BufferedImage(G.SX, G.SZ, BufferedImage.TYPE_INT_RGB); for (int z = 0; z < G.SZ; z++) for (int x = 0; x < G.SX; x++) { int h = g.hi(x + G.X0, z + G.Z0), v = h <= 62 ? 0x20405a : (int) G.clamp(40 + (h - 62) * 1.3, 40, 150) * 0x10101; im.setRGB(x, z, v); } int[] col = {0x35c06a, 0xf2c230, 0x4aa8ff}; for (var e : w.seen.long2ByteEntrySet()) { long k = e.getLongKey(); im.setRGB(kx(k) - G.X0, kz(k) - G.Z0, trap.contains(k) ? 0xff2a2a : col[e.getByteValue()]); } for (Meta.Spot s : Meta.ALL) for (int d = -2; d <= 2; d++) { int x = (int) Math.floor(s.x()) - G.X0, z = (int) Math.floor(s.z()) - G.Z0; if (x > 3 && z > 3 && x < G.SX - 4 && z < G.SZ - 4) { im.setRGB(x + d, z, 0xff30ff); im.setRGB(x, z + d, 0xff30ff); } } Render.save(im, png); }
        return w;
    }
}
