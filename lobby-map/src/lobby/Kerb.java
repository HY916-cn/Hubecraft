package lobby;

import java.util.*;
import net.minecraft.world.level.block.VegetationBlock;

/** 地块与自然地面相接处的收边：填平路旁一两格宽的浅沟，笔直的裸土坎改成低石坎或苔藓坎，夹在石墙里的土层补成石料，高土壁改成岩面。 */
final class Kerb {
    static final Mix WOOD = Mix.of("~mossy_cobblestone*3|cobblestone*2|mossy_stone_bricks*2|stone_bricks"); static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; static final int N = G.SX * G.SZ, HOLD = G.BUILD | G.PLAZA | G.ROAD | G.BRIDGE | G.RAIL | G.WATER;
    static final String SOIL = "grass_block|dirt|coarse_dirt|rooted_dirt|podzol", STONE = ".*(stone_bricks|tuff_bricks|andesite|sandstone|cobblestone)";
    static G g; static Terrain t;
    static void run(G g0, Terrain t0) { g = g0; t = t0; int a = fill(), b = edge(), c = seam(), d = cliff(); System.err.println("  收边：浅沟 " + a + " 格，土坎 " + b + " 格，墙间土层 " + c + " 格，土壁 " + d + " 格"); }

    static boolean is(int x, int y, int z, String re) { return G.name(g.get(x, y, z)).matches(re); }
    static boolean open(int x, int y, int z) { var b = g.get(x, y, z); return b.getFluidState().isEmpty() && b.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).isEmpty(); }
    /** 离道路 r 格以内。 */
    static boolean near(int x, int z, double r) { int c = G.col(x, z); for (int i = 0; i < Plan.ROADS.length; i++) if (t.roadF[i].dist[c] <= Plan.ROADS[i].w / 2 + r) return true; return false; }
    static int occ(int x, int z) { return G.in(x, z) ? g.occ(x, z) : G.WATER; }
    static boolean built(int x, int z, int r) { for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if ((occ(x + a, z + b) & (G.BUILD | G.PLAZA)) != 0) return true; return false; }
    static boolean flower(int x, int y, int z) { return g.get(x, y, z).getBlock() instanceof VegetationBlock && !is(x, y, z, "short_grass|tall_grass|fern|large_fern|bush|leaf_litter"); }
    static void bare(int x, int y, int z) { for (int q = y + 2; q > y; q--) if (g.get(x, q, z).getBlock() instanceof VegetationBlock || is(x, q, z, "leaf_litter|wildflowers|pink_petals")) g.set(x, q, z, G.AIR); }

    /** 路旁自然地面上一两格宽、一格深、不短于三格的浅沟，填到与两侧地面齐平。 */
    static int fill() {
        Map<Integer, Integer> cut = new HashMap<>(); for (int x = G.X0 + 3; x < G.X1 - 3; x++) for (int z = G.Z0 + 3; z < G.Z1 - 3; z++) {
            if ((occ(x, z) & HOLD) != 0 || !near(x, z, 5)) continue; int y = ground(x, z); if (y < 60 || !is(x, y, z, SOIL + "|moss_block|mossy_cobblestone")) continue;
            for (int k = 0; k < 2; k++) { int ax = 1 - k, az = k; if (ground(x - ax, z - az) != y + 1) continue; int w = ground(x + ax, z + az) == y ? 2 : 1; if (ground(x + ax * w, z + az * w) != y + 1 || w == 2 && (occ(x + ax, z + az) & HOLD) != 0) continue; for (int i = 0; i < w; i++) cut.put(G.col(x + ax * i, z + az * i), y); break; } }
        int n = 0; Set<Integer> done = new HashSet<>(); for (int c0 : List.copyOf(cut.keySet())) { if (!done.add(c0)) continue; List<Integer> one = new ArrayList<>(List.of(c0)); for (int i = 0; i < one.size(); i++) for (int o : new int[]{1, -1, G.SX, -G.SX}) { Integer q = cut.get(one.get(i) + o); if (q != null && q.equals(cut.get(c0)) && done.add(one.get(i) + o)) one.add(one.get(i) + o); } if (one.size() < 3) continue;
            for (int c : one) { int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = cut.get(c); bare(x, y, z); if (is(x, y, z, "grass_block")) g.set(x, y, z, "dirt"); g.set(x, y + 1, z, "grass_block"); g.h[c] = y + 1; n++; } }
        return n;
    }
    /** 该处地面高度：顶上三格敞开才算；被房屋、墙垣或陈设占着时返回 -99。 */
    static int ground(int x, int z) { if (!G.in(x, z)) return -99; int h = (int) Math.floor(g.h(x, z) + 1e-3); for (int y = h + 2; y > h - 4; y--) if (g.get(x, y, z).isSolidRender()) { for (int q = y + 1; q <= y + 3; q++) if (!g.air(x, q, z) && !(g.get(x, q, z).getBlock() instanceof VegetationBlock) && !is(x, q, z, "leaf_litter|wildflowers|pink_petals")) return -99; return y; } return -99; }

    /** 路旁与地块旁不短于六格的笔直土坎：换成低石坎；种着花的换成苔藓，侧面也是绿的。与石坎相接的短边一并处理。 */
    static int edge() {
        List<int[]> all = new ArrayList<>(); for (int f = 0; f < 4; f++) { int ux = Math.abs(D[f][1]), uz = Math.abs(D[f][0]); for (int y = 67; y < 125; y++) for (int x = G.X0 + 2; x < G.X1 - 2; x++) for (int z = G.Z0 + 2; z < G.Z1 - 2; z++) { if (!lip(x, y, z, f) || lip(x - ux, y, z - uz, f)) continue; int n = 0; while (lip(x + ux * n, y, z + uz * n, f)) n++; if (n > 2) all.add(new int[]{x, y, z, f, n, 0}); } }
        for (int[] r : all) { int ux = Math.abs(D[r[3]][1]), uz = Math.abs(D[r[3]][0]), soil = 0, by = 0; for (int i = 0; i < r[4]; i++) { int x = r[0] + ux * i, z = r[2] + uz * i; if (is(x, r[1], z, SOIL)) soil++; if (near(x, z, 14) || built(x, z, 5)) by++; } if (by * 2 < r[4]) continue; if (bloom(r) * 4 > r[4]) r[5] = 2; else if (r[4] > 5 && soil * 5 >= r[4] * 3) r[5] = 1; }
        for (boolean more = true; more; ) { more = false; for (int[] r : all) if (r[5] == 0) for (int[] s : all) if (s[5] == 1 && s[1] == r[1] && s[3] / 2 != r[3] / 2 && touch(r, s)) { r[5] = 1; more = true; break; } }
        int n = 0; for (int k = 2; k > 0; k--) for (int[] r : all) if (r[5] == k) for (int i = 0; i < r[4]; i++) { int x = r[0] + Math.abs(D[r[3]][1]) * i, z = r[2] + Math.abs(D[r[3]][0]) * i; Mix m = x < -95 || z < -105 ? WOOD : Infra.WALL; if (k == 1) bare(x, r[1], z); for (int q = r[1]; q > r[1] - 8 && is(x, q, z, SOIL + "|moss_block") && open(x + D[r[3]][0], q, z + D[r[3]][1]); q--) { g.set(x, q, z, k == 2 ? G.b("moss_block") : m.at(x, q, z)); n++; } }
        return n;
    }
    static int bloom(int[] r) { int n = 0; for (int i = 0; i < r[4]; i++) if (flower(r[0] + Math.abs(D[r[3]][1]) * i, r[1] + 1, r[2] + Math.abs(D[r[3]][0]) * i)) n++; return n; }
    static boolean touch(int[] a, int[] b) { for (int e = 0; e < 2; e++) { int x = a[0] + Math.abs(D[a[3]][1]) * (a[4] - 1) * e, z = a[2] + Math.abs(D[a[3]][0]) * (a[4] - 1) * e; for (int k = 0; k < 2; k++) if (Math.abs(b[0] + Math.abs(D[b[3]][1]) * (b[4] - 1) * k - x) <= 1 && Math.abs(b[2] + Math.abs(D[b[3]][0]) * (b[4] - 1) * k - z) <= 1) return true; } return false; }
    /** 地面边沿：顶上敞开，朝 f 一侧露出，坎下八格以内是低处的地面。 */
    static boolean lip(int x, int y, int z, int f) {
        if (!is(x, y, z, SOIL + "|moss_block") || (occ(x, z) & G.RAIL) != 0 || g.get(x, y + 1, z).isSolidRender()) return false; int px = x + D[f][0], pz = z + D[f][1]; if (!g.get(px, y + 1, pz).getFluidState().isEmpty()) return false;
        for (int q = y; q > y - 9; q--) { if (g.get(px, q, pz).isSolidRender()) return q < y; if (!open(px, q, pz)) return false; } return false;
    }

    static final Mix ROCK = Mix.of("~stone*4|andesite*2|cobblestone*1.5|mossy_cobblestone|moss_block*.8");
    /** 三格以上的裸土壁：表层两格以下换成岩面。 */
    static int cliff() {
        int n = 0; for (int x = G.X0 + 1; x < G.X1; x++) for (int z = G.Z0 + 1; z < G.Z1; z++) for (int[] d : D) for (int y = 122; y > 63; y--) { if (!is(x, y, z, SOIL) || is(x, y + 1, z, SOIL) && open(x + d[0], y + 1, z + d[1]) || !open(x + d[0], y, z + d[1])) continue; int h = 0; while (is(x, y - h, z, SOIL + "|moss_block") && open(x + d[0], y - h, z + d[1])) h++; if (h < 3) continue; for (int q = y - (g.get(x, y + 1, z).isSolidRender() ? 0 : 1); q > y - h; q--) { g.set(x, q, z, ROCK.at(x, q, z)); n++; } }
        return n;
    }

    /** 上下都是石料、侧面露出的土层，补成同样的石料。 */
    static int seam() {
        int n = 0; for (int x = G.X0 + 1; x < G.X1; x++) for (int z = G.Z0 + 1; z < G.Z1; z++) for (int y = 64; y < 120; y++) { if (!is(x, y, z, SOIL + "|moss_block") || !is(x, y + 1, z, STONE + "|smooth_stone")) continue; int lo = y; while (lo > y - 3 && is(x, lo - 1, z, SOIL + "|moss_block")) lo--; if (!is(x, lo - 1, z, STONE + "|stone|smooth_stone")) continue; boolean out = false; for (int[] d : D) for (int q = lo; q <= y; q++) out |= open(x + d[0], q, z + d[1]); if (!out || !near(x, z, 14) && !built(x, z, 2)) continue; for (int q = lo; q <= y; q++) { g.set(x, q, z, Infra.WALL.at(x, q, z)); n++; } }
        return n;
    }
}
