package mod;

import lobby.*;

/** 中轴大台阶：广场(79) → 铁路台地(75) → 海阶花园(71) → 滨海大道(67)，中央叠水，两侧台阶。 */
public final class Axis {
    static G g; static Pen w; static final String STEP = "smooth_sandstone", SINK = "smooth_sandstone_slab[waterlogged=true]";
    static final String PAVE = "~smooth_stone*4|polished_andesite*4|andesite*1.5";
    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); for (int x = -16; x <= 16; x++) for (int z = 44; z <= 112; z++) { boolean rail = t.railF.i[G.col(x, z)] >= 0 && t.railF.dist[G.col(x, z)] <= 3.6; int y = level(z); g.mark(x, z, G.PLAZA); if (rail) continue; for (int k = 60; k <= y - 1; k++) if (g.air(x, k, z) || k >= y - 3) g.set(x, k, z, "stone_bricks*4|andesite|tuff_bricks"); for (int k = y + 1; k <= y + 7; k++) if (!g.air(x, k, z)) g.set(x, k, z, G.AIR); g.set(x, y, z, PAVE); g.h[G.col(x, z)] = y; }
        flight(44, 79); flight(72, 75); flight(104, 71); railTerrace(); parterre(); sides();
        Meta.add("view", "海阶花园", .5, 72, 82.5, 0, "叠水中段，正对栈桥与摩天轮");
    }
    static int level(int z) { return z < 52 ? 79 - (z - 44 + 2) / 2 + (z == 44 ? 1 : 0) : z < 72 ? 75 : z < 80 ? 75 - (z - 72 + 2) / 2 + (z == 72 ? 1 : 0) : z < 104 ? 71 : z < 112 ? 71 - (z - 104 + 2) / 2 + (z == 104 ? 1 : 0) : 67; }
    /** 一段下降 4 格、进深 8 格的台阶：两侧各 8 宽踏步，中央叠水，隔墙与灯。 */
    static void flight(int z0, int y0) {
        for (int i = 0; i < 4; i++) { int y = y0 - i, z = z0 + i * 2; for (int s = -1; s <= 1; s += 2) for (int a = 6; a <= 13; a++) { int x = a * s; boolean ed = a == 6 || a == 13; String m = ed ? "polished_andesite" : STEP; for (int k = y - 3; k < y; k++) { g.set(x, k, z, "stone_bricks"); g.set(x, k, z + 1, "stone_bricks"); } g.set(x, y, z, m + "_stairs[facing=north]"); g.set(x, y - 1, z + 1, ed ? "polished_andesite" : "cut_sandstone*2|smooth_sandstone*3"); for (int k = y; k < y + 6; k++) g.set(x, k + (k == y ? 1 : 1), z, G.AIR); for (int k = y; k < y + 6; k++) g.set(x, k, z + 1, G.AIR); }
            for (int x = -4; x <= 4; x++) for (int q = 0; q < 2; q++) { int zz = z + q; for (int k = y - 4; k < y - 1; k++) g.set(x, k, zz, k == y - 2 ? (x + zz) % 4 == 0 ? "sea_lantern" : "~light_blue_terracotta*2|prismarine|dark_prismarine*.5" : "stone_bricks"); g.set(x, y - 1, zz, "water"); g.set(x, y, zz, q == 0 && i > 0 ? "water[level=1]" : "air"); for (int k = y + 1; k < y + 5; k++) g.set(x, k, zz, G.AIR); }
            for (int s = -1; s <= 1; s += 2) for (int a : new int[]{5, 14}) for (int q = 0; q < 2; q++) { int x = a * s, zz = z + q; for (int k = y - 4; k <= y; k++) g.set(x, k, zz, k == y ? "cut_sandstone" : "smooth_sandstone"); g.set(x, y + 1, zz, q == 0 ? i % 2 == 0 ? "cut_sandstone" : "smooth_sandstone_slab" : "smooth_sandstone_slab"); if (q == 0 && i % 2 == 0) g.set(x, y + 2, zz, "lantern"); } }
        // 上端水源池边与下端收水池
        for (int x = -4; x <= 4; x++) { g.set(x, y0 - 1, z0 - 1, "smooth_sandstone"); g.set(x, y0, z0 - 1, "smooth_sandstone"); g.set(x, y0 + 1, z0 - 1, "smooth_sandstone_slab"); g.set(x, y0 - 5, z0 + 8, "smooth_sandstone"); g.set(x, y0 - 4, z0 + 8, "smooth_sandstone"); g.set(x, y0 - 3, z0 + 8, "smooth_sandstone_slab"); }
        for (int s = -1; s <= 1; s += 2) { g.set(5 * s, y0 - 4, z0 + 8, "smooth_sandstone"); g.set(5 * s, y0 - 3, z0 + 8, "cut_sandstone"); g.set(5 * s, y0 - 2, z0 + 8, "lantern"); }
        for (int x = -4; x <= 4; x++) g.set(x, y0 - 4, z0 + 7, SINK); // 水下踏步，便于上岸
    }
    /** 台阶之间的浅色步道，轨道段留空。 */
    static void line(int x, int z1, int z2, int y) { for (int z = z1; z <= z2; z++) for (int d = -1; d <= 1; d++) if ((g.occ(x + d, z) & G.RAIL) == 0) g.set(x + d, y, z, "smooth_sandstone"); }
    static void railTerrace() {
        for (int s = -1; s <= 1; s += 2) { line(9 * s, 52, 71, 75); }
        // 第二段叠水的水源池
        for (int x = -4; x <= 4; x++) for (int z = 65; z <= 70; z++) { g.set(x, 75, z, z == 65 ? SINK : "water"); g.set(x, 74, z, (x + z) % 4 == 0 ? "sea_lantern" : "~light_blue_terracotta*2|prismarine"); } for (int x = -5; x <= 5; x++) for (int z = 64; z <= 71; z++) if (Math.abs(x) == 5 || z == 64 || z == 71) { g.set(x, 75, z, "smooth_sandstone"); g.set(x, 76, z, "smooth_sandstone_slab"); }
        for (int x = -2; x <= 2; x += 4) Plaza.jetAt(g, x, 75, 67, 3); g.h[G.col(0, 67)] = 75;
    }
    static void parterre() {
        for (int s = -1; s <= 1; s += 2) line(9 * s, 80, 103, 71);
        // 第三段叠水的水源池与雕花喷泉
        for (int x = -4; x <= 4; x++) for (int z = 97; z <= 102; z++) { g.set(x, 71, z, z == 97 ? SINK : "water"); g.set(x, 70, z, (x + z) % 4 == 0 ? "sea_lantern" : "~light_blue_terracotta*2|prismarine"); } for (int x = -5; x <= 5; x++) for (int z = 96; z <= 103; z++) if (Math.abs(x) == 5 || z == 96 || z == 103) { g.set(x, 71, z, "smooth_sandstone"); g.set(x, 72, z, "smooth_sandstone_slab"); }
        for (int s = -1; s <= 1; s += 2) for (int z : new int[]{85, 91}) Kit.bench(w, 7 * s, 72, z - 1, 2, s > 0 ? "east" : "west", "birch");
    }
    /** 台地两翼与中轴的交接：柏树与球形灌木。 */
    static void sides() { for (int s = -1; s <= 1; s += 2) for (int z : new int[]{82, 88, 94, 100}) { int x = 17 * s, y = 71; for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) { g.set(x + i, y, z + k, i == 0 && k == 0 ? "grass_block" : "smooth_sandstone"); g.mark(x + i, z + k, G.KEEP); } Flora.cypress(g, x, y, z, 9); } }
}
