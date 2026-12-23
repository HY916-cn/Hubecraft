package mod;

import lobby.*;

/** 望海台：上街南端的两层石台，下层花架庭院，上层圆形棱堡朝海，正中一架白铜望远镜。世界坐标。 */
final class HarborLookout {
    static final int F = 80, T = 84, X1 = 136, X2 = 150, Z1 = 59, Z2 = 65, CX = 144, CZ = 72; // 下层与棱堡楼面、下层范围、棱堡圆心
    static final double R = 6.4;
    static final String TC = "cut_sandstone", TR = "smooth_sandstone", LOG = "stripped_spruce_log", BAR = "waxed_oxidized_copper_bars", FIELD = "~polished_andesite*4|andesite*3|stone_bricks*3";
    static G g; static Pen w;

    static boolean disc(int x, int z) { return Math.hypot(x - CX, z - CZ) <= R; }
    static boolean flight(int x, int z) { return x >= X1 && x <= 139 && z >= Z1 && z <= 61; }
    static boolean climb(int x, int z) { return x >= CX - 2 && x <= CX + 2 && z >= 62 && z <= Z2; }
    static boolean low(int x, int z) { return x >= X1 && x <= X2 && z >= Z1 && z <= Z2 && !flight(x, z); }
    static boolean edge(int x, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (!disc(x + a, z + b)) return true; return false; }

    static void build(G gg) {
        g = gg; w = new Pen(g, 0, 0, 0); base(); stairs(); rails(); pergola(); telescope(); green();
        Meta.add("view", "望海台", 142.5, T + 1, 74.5, 0, "上街南端的圆形石台，俯瞰港湾、帆船与外海");
    }

    static void base() {
        for (int x = X1; x <= X2; x++) for (int z = Z1; z <= CZ + 6; z++) {
            boolean d = disc(x, z), l = low(x, z); if (!d && !l) continue; int f = d ? T : F, lo = g.hi(x, z) - 2; boolean e = d ? edge(x, z) : x == X1 || x == X2 || z == Z1 || z == Z2 || x == 140 && z < 62;
            for (int y = lo; y < f; y++) g.set(x, y, z, !e ? "stone_bricks" : y == F ? TC : !d && (x == X1 || x == X2 ? z == Z1 || z == Z2 || z == 62 : (x - CX) % 4 == 0) ? TC : HarborQuay.WALL); for (int y = f + 1; y <= f + 12; y++) g.set(x, y, z, "air"); g.set(x, f, z, d ? round(x, z) : e ? TR : z == 62 ? TC : FIELD); g.h[G.col(x, z)] = f; g.mark(x, z, G.BUILD);
        }
        // 棱堡扶壁与壁灯
        for (int[] q : new int[][]{{0, 7}, {5, 5}, {-5, 5}, {7, 0}, {-7, 0}}) { int x = CX + q[0], z = CZ + q[1]; for (int y = g.hi(x, z) - 1; y <= F; y++) g.set(x, y, z, TC); g.set(x, F + 1, z, TR + "_slab[type=bottom]"); g.mark(x, z, G.BUILD); }
        for (int[] q : new int[][]{{3, 6}, {-3, 6}, {6, 3}, {-6, 3}}) for (int k = 7; k > 3; k--) { int x = CX + (int) Math.round(q[0] * k / 6.0), z = CZ + (int) Math.round(q[1] * k / 6.0); if (disc(x, z)) { g.set(x, T - 2, z, "waxed_copper_bulb[lit=true]"); break; } }
        // 台沿线脚
        for (int x = X1 - 1; x <= X2 + 1; x++) for (int z = Z1 - 1; z <= CZ + 7; z++) { if (low(x, z) || flight(x, z) || disc(x, z)) continue; String[] f = {"east", "west", "north", "south"}; int[][] d = {{1, 0}, {-1, 0}, {0, -1}, {0, 1}}; for (int i = 0; i < 4; i++) { boolean c = disc(x + d[i][0], z + d[i][1]); if (!c && !low(x + d[i][0], z + d[i][1])) continue; int y = c ? T : F; if (g.get(x, y, z).isAir()) g.set(x, y, z, TR + "_stairs[facing=" + f[i] + ",half=top]"); break; } }
    }
    /** 棱堡地面：铜环内的罗盘。 */
    static String round(int x, int z) { if (edge(x, z)) return TR; double d = Math.hypot(x - CX, z - CZ); int a = Math.abs(x - CX), b = Math.abs(z - CZ); return d > 4.4 ? FIELD : d > 3.4 ? "waxed_oxidized_cut_copper" : a == 0 && b == 0 ? "gold_block" : a == 0 || b == 0 ? "blue_concrete" : a == b ? "light_blue_concrete" : TR; }

    /** 街面至下层三级、下层至棱堡四级，两侧为阶梯形矮墙。 */
    static void stairs() {
        for (int x = 135; x <= 141; x++) { for (int y = Math.min(g.hi(x, 58), 75); y < 77; y++) g.set(x, y, 58, "stone_bricks"); for (int y = 78; y <= 84; y++) g.set(x, y, 58, "air"); g.set(x, 77, 58, x == 135 || x > 139 ? TR : "stone_bricks*2|andesite"); g.h[G.col(x, 58)] = 77; g.mark(x, 58, G.BUILD); }
        for (int i = 0; i < 3; i++) { int z = Z1 + i, y = 78 + i; for (int x = X1; x <= 139; x++) { for (int q = g.hi(x, z) - 1; q < y; q++) g.set(x, q, z, x == X1 ? HarborQuay.WALL : "stone_bricks"); for (int q = y; q <= F + 5; q++) g.set(x, q, z, "air"); if (x == X1) { g.set(x, y, z, HarborQuay.WALL); g.set(x, y + 1, z, TR + "_slab[type=bottom]"); } else step(x, y, z, i); g.h[G.col(x, z)] = y; g.mark(x, z, G.BUILD); } } g.set(X1, 78, 58, TC); g.set(X1, 79, 58, "lantern");
        for (int i = 0; i < 4; i++) { int z = 62 + i, y = F + 1 + i; for (int x = CX - 2; x <= CX + 2; x++) { for (int q = F; q < y; q++) g.set(x, q, z, Math.abs(x - CX) == 2 ? HarborQuay.WALL : "stone_bricks"); if (Math.abs(x - CX) == 2) { g.set(x, y, z, HarborQuay.WALL); g.set(x, y + 1, z, TR + "_slab[type=bottom]"); } else step(x, y, z, i); g.h[G.col(x, z)] = y; } }
    }
    static void step(int x, int y, int z, int i) { g.set(x, y, z, (i % 2 == 0 ? TR : "stone_brick") + "_stairs[facing=south]"); }

    static void rails() {
        for (int x = X1; x <= X2; x++) for (int z = Z1; z <= Z2; z++) { if (!low(x, z) || climb(x, z)) continue; boolean ew = x == X1 || x == X2 || x == 140 && z < 62, ns = z == Z1 || z == Z2 && !disc(x, z + 1); if (!ew && !ns) continue; boolean post = ew && ns || (ew ? z == 62 : (x - CX) % 4 == 2); g.set(x, F + 1, z, post ? TC : BAR); if (post) g.set(x, F + 2, z, x == X1 || x == X2 || x == 140 ? "lantern" : TR + "_slab[type=bottom]"); }
        for (int x = CX - 7; x <= CX + 7; x++) for (int z = CZ - 7; z <= CZ + 7; z++) { if (!disc(x, z) || !edge(x, z) || Math.abs(x - CX) <= 1 && z < CZ) continue; int a = Math.abs(x - CX), b = z - CZ; boolean post = a == 6 && b == 0 || a == 4 && Math.abs(b) == 5 || a == 2 && b == -6; g.set(x, T + 1, z, post ? TC : BAR); if (post) g.set(x, T + 2, z, "lantern"); }
    }
    /** 花架：横跨下层庭院北侧与登台石阶，梁上爬满花叶。 */
    static void pergola() {
        for (int x : new int[]{142, 146, 150}) for (int z : new int[]{59, 62}) { int b = x < 150 && z == 62 ? F + 2 : F + 1; w.set(x, b, z, TC); w.fill(x, b + 1, z, x, F + 4, z, LOG); } for (int z : new int[]{59, 62}) w.fill(141, F + 5, z, 151, F + 5, z, LOG + "[axis=x]");
        for (int x : new int[]{144, 148}) { w.fill(x, F + 5, 60, x, F + 5, 61, LOG + "[axis=z]"); w.set(x, F + 4, 60, "lantern[hanging=true]"); } for (int x = 141; x <= 151; x += 2) w.fill(x, F + 6, 58, x, F + 6, 63, "spruce_slab[type=bottom]");
        for (int x = 141; x <= 151; x++) for (int z = 58; z <= 63; z++) { double n = G.rnd(x, 5, z, 77) + G.rnd(x / 2, 6, z / 2, 78) * .6; if (n > .6) w.setIfAir(x, F + 6, z, "~flowering_azalea_leaves*3|azalea_leaves*2"); if (n > 1.05 && z != 60 && z != 61) w.setIfAir(x, F + 5, z, "flowering_azalea_leaves"); }
    }
    /** 望远镜：白色镜筒微仰，铜箍与玻璃物镜，下为石墩。 */
    static void telescope() {
        int x = CX, y = T + 2, z = 74; w.set(x, T + 1, z + 3, "chiseled_stone_bricks"); w.set(x, T + 2, z + 3, "polished_andesite"); for (int k : new int[]{-1, 1}) w.set(x + k, T + 1, z + 3, "polished_andesite_stairs[facing=" + (k < 0 ? "east" : "west") + "]");
        w.set(x, y, z, "waxed_lightning_rod[facing=north]"); w.set(x, y, z + 1, "smooth_quartz"); w.set(x, y, z + 2, "smooth_quartz_slab[type=top]"); w.set(x, y + 1, z + 2, "smooth_quartz_slab[type=bottom]"); w.set(x, y + 1, z + 3, "waxed_copper_block"); w.set(x, y + 1, z + 4, "smooth_quartz_slab[type=top]"); w.set(x, y + 2, z + 4, "smooth_quartz_slab[type=bottom]"); w.set(x, y + 2, z + 5, "waxed_copper_block"); w.set(x, y + 2, z + 6, "light_blue_stained_glass");
        Kit.bench(w, 140, T + 1, 69, 2, "south", "spruce"); Kit.bench(w, 147, T + 1, 69, 2, "south", "spruce"); Txt.stand(w, 146, T + 1, 76, "north", "spruce", "white", true, "望远镜", "远眺港湾", "群岛与外海");
    }
    /** 庭院环椅樱树、花篱与石壁垂藤。 */
    static void green() {
        HarborStreet.ring(g, 148, F, 63); w.set(148, F, 63, "grass_block"); w.set(148, F - 1, 63, "dirt"); Flora.broad(g, 148, F, 63, .55, "cherry_wood", Mix.of("cherry_leaves"), 1.1); for (int x = 137; x <= 141; x++) w.set(x, F + 1, 64, "~flowering_azalea_leaves*2|azalea_leaves");
        for (int x = X1 - 1; x <= X2 + 1; x++) for (int z = Z1; z <= CZ + 7; z++) { if (low(x, z) || flight(x, z) || disc(x, z)) continue; int[][] d = {{1, 0}, {-1, 0}, {0, -1}}; String[] f = {"east", "west", "north"}; for (int i = 0; i < 3; i++) { boolean c = disc(x + d[i][0], z + d[i][1]); if (c || low(x + d[i][0], z + d[i][1])) { HarborStreet.vine(g, x, z, (c ? T : F) - 1, f[i], .56); break; } } }
        Txt.wall(w, 135, 78, 64, "west", "spruce", "white", true, "", "望海台", "由北侧石阶上"); Txt.wall(w, 141, F + 2, 62, "west", "spruce", "white", true, "", "登台观海", "向前右转 →");
    }
}
