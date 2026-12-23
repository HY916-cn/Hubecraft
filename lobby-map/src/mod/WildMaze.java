package mod;

import lobby.*;
import java.util.*;

/** 树篱迷宫：12×12 单元，深度优先生成并校验可解；中央两层小亭，经高架木桥返回入口旁。 */
final class WildMaze {
    static final int N = 12, S = 3 * N, X = -132, Z = -74, Y = 82, IN = 8, OUT = 6; static final String HEDGE = "~azalea_leaves*5|flowering_azalea_leaves*.8|oak_leaves*3|spruce_leaves", FLOOR = "~gravel*3|dirt_path*2|coarse_dirt*1.4|andesite*.6";
    /** east[i][j]、south[i][j]：该单元与东邻、南邻是否连通。 */
    static boolean[][] east, south;
    static boolean core(int i, int j) { return i >= 4 && i < 8 && j >= 4 && j < 8; }
    static boolean exit(int i, int j) { return i == 0 && j >= 4 && j <= OUT; }
    static boolean cell(int i, int j) { return i >= 0 && j >= 0 && i < N && j < N && !core(i, j) && !exit(i, j); }
    static boolean open(int i, int j, int[] d) { return d[0] == 1 ? east[i][j] : d[0] == -1 ? i > 0 && east[i - 1][j] : d[1] == 1 ? south[i][j] : j > 0 && south[i][j - 1]; }
    static void link(int i, int j, int[] d) { if (d[0] == 1) east[i][j] = true; else if (d[0] == -1) east[i - 1][j] = true; else if (d[1] == 1) south[i][j] = true; else south[i][j - 1] = true; }

    /** 生成一局并返回入口到中央豁口的最短单元数；有不可达单元则返回 -1。 */
    static int carve(long seed) {
        Random r = new Random(seed); east = new boolean[N][N]; south = new boolean[N][N]; boolean[][] seen = new boolean[N][N]; Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{0, IN, 1, 0}); seen[0][IN] = true;
        while (!st.isEmpty()) { int[] c = st.peek(); List<int[]> o = new ArrayList<>(); for (int[] d : WildKit.D4) if (cell(c[0] + d[0], c[1] + d[1]) && !seen[c[0] + d[0]][c[1] + d[1]]) { o.add(d); if (d[0] == c[2] && d[1] == c[3]) { o.add(d); o.add(d); } } if (o.isEmpty()) { st.pop(); continue; } int[] d = o.get(r.nextInt(o.size())); link(c[0], c[1], d); seen[c[0] + d[0]][c[1] + d[1]] = true; st.push(new int[]{c[0] + d[0], c[1] + d[1], d[0], d[1]}); }
        for (int k = 0; k < 9; ) { int i = r.nextInt(N), j = r.nextInt(N); int[] d = WildKit.D4[r.nextInt(4)]; if (cell(i, j) && cell(i + d[0], j + d[1]) && !open(i, j, d)) { link(i, j, d); k++; } }
        int[][] q = new int[N][N]; for (int[] a : q) Arrays.fill(a, -1); Deque<int[]> f = new ArrayDeque<>(); f.add(new int[]{0, IN}); q[0][IN] = 0; while (!f.isEmpty()) { int[] c = f.poll(); for (int[] d : WildKit.D4) { int i = c[0] + d[0], j = c[1] + d[1]; if (cell(i, j) && open(c[0], c[1], d) && q[i][j] < 0) { q[i][j] = q[c[0]][c[1]] + 1; f.add(new int[]{i, j}); } } }
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) if (cell(i, j) && q[i][j] < 0) return -1; return q[8][5];
    }
    static boolean solid(int x, int z) {
        boolean a = x % 3 == 0, b = z % 3 == 0; int i = x / 3, j = z / 3; if (x > 12 && x < 24 && z > 12 && z < 24 || x > 0 && x < 3 && z > 12 && z < 21) return false; if (a && b) return true; if (!a && !b) return false;
        if (a) { if (x == 0) return j != IN && j != OUT; if (x == S) return true; if (x == 24 && j == 5) return false; return !(cell(i - 1, j) && cell(i, j) && east[i - 1][j]); } if (z == 0 || z == S) return true; return !(cell(i, j - 1) && cell(i, j) && south[i][j - 1]);
    }

    static void build(G g, Terrain t) {
        long best = 0; int gap = 999; for (long s = 1; s <= 240; s++) { int d = carve(s); if (d > 0 && Math.abs(d - 44) < gap) { gap = Math.abs(d - 44); best = s; } } if (carve(best) < 0) throw new IllegalStateException("迷宫无解");
        new WildLand(g, t, X - 12, Z - 12, X + S + 14, Z + S + 12).level(WildLand.rect(X - 1, Z - 1, X + S + 1, Z + S + 1, 3), Y, .8, 1.2).apply(); Pen p = WildKit.world(g).at(X, Y, Z);
        for (int x = -1; x <= S + 1; x++) for (int z = -1; z <= S + 1; z++) { if ((g.occ(p.wx(x, z), p.wz(x, z)) & G.ROAD) != 0) continue; p.clear(x, 1, z, x, 8, z); boolean out = x < 0 || z < 0 || x > S || z > S; p.mark(x, z, out ? G.KEEP : G.BUILD); if (out) { p.set(x, 0, z, "grass_block"); if (!(x < 0 && (z / 3 == IN || z / 3 == OUT) && z % 3 != 0) && G.rnd(x, 1, z, 471) < .75) p.set(x, 1, z, "~short_grass*2|fern|azure_bluet|oxeye_daisy|pink_petals[flower_amount=3]"); else p.set(x, 0, z, FLOOR); continue; }
            p.set(x, 0, z, FLOOR); if (!solid(x, z)) continue; p.set(x, 0, z, "rooted_dirt"); int h = x == 0 || z == 0 || x == S || z == S ? 4 : 3; boolean lamp = x % 9 == 0 && z % 9 == 0; p.fill(x, 1, z, x, h, z, lamp ? "mossy_stone_bricks*2|stone_bricks" : HEDGE); if (lamp) { p.set(x, h, z, "chiseled_stone_bricks"); p.set(x, h + 1, z, "lantern"); } }
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) { if (!cell(i, j) || i == 0 && j == IN || i == 8 && j == 5) continue; int deg = 0; int[] o = null; for (int[] d : WildKit.D4) if (cell(i + d[0], j + d[1]) && open(i, j, d)) { deg++; o = d; } if (deg == 1) nook(p, i, j, o); }
        for (double[] c : new double[][]{{Z + 3 * IN + 2, 82}, {Z + 3 * OUT + 2, 82.3}}) WildKit.path(g, t, 2.2, WildKit.LANE, new double[]{X - 5, c[0], c[1]}, new double[]{X - .5, c[0], 82}); pavilion(p); bridge(p); gate(g, p); Meta.add("game", "树篱迷宫", X - 1 + .5, Y + 1, Z + 3 * IN + 2, -90, "中央小亭有纪念铜像，登亭过桥可出");
        Meta.add("treasure", "迷宫铜像", X + 18 + .5, Y + 1, Z + 21 + .5, 180, "位于迷宫中央小亭");
    }
    /** 死路尽头的小景：靠里侧一角，不挡通行。 */
    static void nook(Pen p, int i, int j, int[] d) {
        int x = 3 * i + (d[0] == 1 ? 1 : d[0] == -1 ? 2 : 1 + G.hash(i, 1, j, 472) % 2), z = 3 * j + (d[1] == 1 ? 1 : d[1] == -1 ? 2 : 1 + G.hash(i, 2, j, 472) % 2);
        switch (G.hash(i, 3, j, 472) % 6) { case 0 -> { p.set(x, 1, z, "mossy_stone_brick_wall"); p.set(x, 2, z, "potted_flowering_azalea_bush"); } case 1 -> p.set(x, 1, z, "decorated_pot"); case 2 -> { p.set(x, 0, z, "moss_block"); p.set(x, 1, z, "rose_bush"); p.set(x, 2, z, "rose_bush[half=upper]"); } case 3 -> { p.set(x, 1, z, "stone_brick_wall"); p.set(x, 2, z, "lantern"); } case 4 -> p.set(x, 1, z, "spruce_stairs[facing=" + (d[0] == 1 ? "west" : d[0] == -1 ? "east" : d[1] == 1 ? "north" : "south") + "]"); default -> { p.set(x, 0, z, "moss_block"); p.set(x, 1, z, "firefly_bush"); } }
    }
    /** 中央小亭：底层铜像，上层平台可俯瞰全园。 */
    static void pavilion(Pen p) {
        for (int x = 13; x <= 23; x++) for (int z = 13; z <= 23; z++) { double d = Math.hypot(x - 18, z - 18); p.set(x, 0, z, d < 4.6 ? d > 3.7 ? "polished_andesite" : "~stone_bricks*2|mossy_stone_bricks|andesite" : d < 5.6 ? FLOOR : "~moss_block*2|grass_block"); if (d > 5.7 && z > 15) p.set(x, 1, z, "~allium|pink_tulip|azure_bluet|fern"); }
        for (int x : new int[]{15, 21}) for (int z : new int[]{15, 21}) { p.set(x, 1, z, "chiseled_stone_bricks"); p.fill(x, 2, z, x, 9, z, "stripped_oak_log"); } for (int x = 15; x <= 21; x++) for (int z = 15; z <= 21; z++) { boolean e = x == 15 || x == 21 || z == 15 || z == 21; p.set(x, 5, z, e ? "stripped_dark_oak_wood" : "~oak_planks*3|stripped_oak_wood"); if (e && p.air(x, 6, z) && !(z == 15 && x > 15 && x < 18)) p.set(x, 6, z, "oak_fence"); if (e && p.air(x, 9, z)) p.set(x, 9, z, "stripped_dark_oak_log[axis=" + (z == 15 || z == 21 ? "x" : "z") + "]"); }
        for (int x : new int[]{15, 21}) for (int z : new int[]{15, 21}) { int a = x == 15 ? 1 : -1, b = z == 15 ? 1 : -1; for (int y : new int[]{4, 8}) { p.set(x + a, y, z, "oak_stairs[facing=" + (a > 0 ? "west" : "east") + ",half=top]"); p.set(x, y, z + b, "oak_stairs[facing=" + (b > 0 ? "north" : "south") + ",half=top]"); } }
        int top = Kit.hip(p, 15, 15, 21, 21, 10, Kit.TEAL, 1, 9); p.set(18, 9, 18, "stripped_dark_oak_log[axis=x]"); for (int x = 16; x <= 20; x++) p.set(x, 9, 18, "stripped_dark_oak_log[axis=x]"); p.set(18, 8, 18, "lantern[hanging=true]");
        // 铜像
        for (int x = 17; x <= 19; x++) for (int z = 17; z <= 19; z++) p.set(x, 1, z, x == 18 && z == 18 ? "chiseled_tuff_bricks" : x != 18 && z != 18 ? "polished_tuff" : "polished_tuff_slab"); p.set(18, 2, 18, "waxed_chiseled_copper"); p.set(18, 3, 18, "waxed_copper_golem_statue[copper_golem_pose=star,facing=east]"); p.set(18, 4, 18, "air"); for (int[] c : new int[][]{{17, 17}, {19, 17}, {17, 19}, {19, 19}}) p.set(c[0], 2, c[1], "candle[candles=3,lit=true]"); for (int x : new int[]{16, 20}) p.set(x, 4, 18, "lantern[hanging=true]");
        p.set(17, 1, 22, "oak_stairs[facing=south]"); p.set(18, 1, 22, "oak_stairs[facing=south]"); p.set(19, 1, 22, "oak_stairs[facing=south]"); p.set(20, 7, 21, "air");
    }
    /** 出园捷径：木梯上亭，四格宽廊桥越过树篱，西端下至矮台后跃下。 */
    static void bridge(Pen p) {
        for (int i = 0; i < 5; i++) for (int z = 13; z <= 14; z++) { int x = 21 - i; p.set(x, 1 + i, z, "oak_stairs[facing=west]"); if (i > 0) p.set(x, i, z, "oak_stairs[facing=east,half=top]"); for (int y = 1; y < i; y++) if (i == 4 && z == 13) p.set(x, y, z, "stripped_oak_log"); }
        for (int x = 0; x <= 16; x++) for (int z = 12; z <= 15; z++) { if (z == 15 && (x == 1 || x == 2 || x > 14)) continue; boolean rail = z == 12 || z == 15 || x == 0; p.set(x, 5, z, rail ? "stripped_dark_oak_wood" : "~oak_planks*3|stripped_oak_wood"); if (rail) p.set(x, 6, z, "oak_fence"); p.clear(x, rail ? 7 : 6, z, x, 8, z); }
        for (int x : new int[]{3, 9}) { for (int z : new int[]{12, 15}) p.fill(x, 1, z, x, 4, z, "stripped_oak_log"); for (int z = 13; z <= 14; z++) p.set(x, 4, z, "stripped_oak_log[axis=z]"); } for (int x : new int[]{6, 12}) for (int z : new int[]{12, 15}) p.set(x, 7, z, "lantern");
        for (int x = 17; x <= 22; x++) { int h = x < 20 ? 6 : 26 - x; for (int y = 4; y <= h; y++) p.set(x, y, 12, y == h ? "oak_fence" : HEDGE); }
        // 西端下行
        for (int x = 1; x <= 2; x++) { for (int i = 0; i < 3; i++) { p.set(x, 5 - i, 15 + i, "oak_stairs[facing=north]"); p.fill(x, 1, 15 + i, x, 4 - i, 15 + i, "~mossy_cobblestone*2|cobblestone|stone_bricks"); } p.fill(x, 1, 18, x, 2, 18, "~mossy_cobblestone*2|cobblestone|stone_bricks"); p.fill(x, 1, 13, x, 4, 14, "~mossy_cobblestone*2|cobblestone|stone_bricks"); } p.fill(0, 5, 16, 0, 6, 18, HEDGE); p.fill(3, 4, 16, 3, 6, 18, HEDGE); p.set(3, 6, 15, "oak_fence"); p.set(0, 7, 12, "lantern"); p.set(3, 6, 18, "stripped_oak_log"); p.set(3, 7, 18, "lantern"); p.fill(0, 5, 19, 0, 5, 20, "stripped_oak_log[axis=z]"); p.fill(0, 4, 19, 0, 4, 20, "air");
        p.fill(0, 1, 18, 0, 5, 18, "stripped_oak_log"); p.fill(0, 1, 21, 0, 5, 21, "stripped_oak_log"); p.set(0, 4, 19, "oak_stairs[facing=north,half=top]"); p.set(0, 4, 20, "oak_stairs[facing=south,half=top]"); p.set(0, 6, 19, "oak_slab"); p.set(0, 6, 20, "oak_slab");
    }
    static void gate(G g, Pen p) {
        Pen e = p.at(0, 0, 3 * IN + 1).turn(1); WildKit.arch(e, -1, 2, Kit.TEAL, "树篱迷宫"); for (int x = -2; x <= 3; x++) if (x < -1 || x > 2) e.set(x, 4, 0, HEDGE); e.set(-2, 4, 0, "lantern[hanging=true]"); e.set(3, 4, 0, "lantern[hanging=true]");
        Txt.stand(e, 4, 1, 1, "south", "dark_oak", "white", true, "树篱迷宫", "寻找中央小亭", "登亭过桥即可离开"); Txt.wall(e, -7, 5, 1, "south", "oak", "black", false, "", "迷宫出口");
    }
}
