package mod;

import lobby.*;

/** 海滨各场景共用的小构件。 */
final class SeaKit {
    static final Kit.Tile STRAW = new Kit.Tile("bamboo_mosaic*6|birch");
    static final String WALL = "~stone_bricks*6|andesite*2|polished_andesite*1.5|tuff_bricks*1.5|mossy_stone_bricks*.6", CREAM = "cut_sandstone*3|smooth_sandstone*2";

    /** 以世界坐标作画的画笔。 */
    static Pen world(G g) { return new Pen(g, 0, 0, 0); }
    static boolean liquid(G g, int x, int y, int z) { return !g.get(x, y, z).getFluidState().isEmpty(); }

    /** 重设一列地面：h 可带 .5（以半砖收面），上方清空，低于海面处回填海水。 */
    static void ground(G g, int x, int z, double h, String top, String slab, String under) {
        int y = (int) Math.floor(h + 1e-4), old = g.hi(x, z); Pen w = world(g);
        for (int q = Math.min(old, y) - 3; q < y; q++) w.set(x, q, z, under); w.set(x, y, z, top);
        for (int q = y + 1; q <= Math.max(old + 2, y + 4); q++) g.set(x, q, z, q <= G.SEA && y < G.SEA ? "water" : "air");
        if (h - y > .25) w.set(x, y + 1, z, slab); g.h[G.col(x, z)] = (float) h;
    }
    /** 给平台外露的侧面包石砌面：范围内顶面为 y、邻格更低的列，自压顶砌到邻格地面。 */
    static void clad(G g, int x1, int z1, int x2, int z2, int y) {
        Pen w = world(g); for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { if (g.hi(x, z) != y || (g.occ(x, z) & G.BUILD) == 0) continue; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int q = y - 1; q > G.Y0 && (g.air(x + d[0], q, z + d[1]) || liquid(g, x + d[0], q, z + d[1])); q--) w.set(x, q, z, q == y - 1 ? CREAM : WALL); }
    }
    /** 下挖水域，使水深不小于 dep。 */
    static void dredge(G g, int x, int z, int dep) { int f = G.SEA - dep; if (g.hi(x, z) > f) { for (int y = f + 1; y <= g.hi(x, z) + 1; y++) g.set(x, y, z, y <= G.SEA ? "water" : "air"); g.h[G.col(x, z)] = f; g.set(x, f, z, "sand"); g.set(x, f - 1, z, "sandstone"); } }
    /** 自 y 向下砌到实地（穿过水与空气）。 */
    static void pile(Pen w, int x, int y, int z, String m) { for (int q = y; q > G.Y0 && (w.air(x, q, z) || !w.get(x, q, z).getFluidState().isEmpty()); q--) w.set(x, q, z, m); }

    /** 躺椅：头枕 + 两格椅面，look 为脚的朝向。 */
    static void lounger(Pen w, int x, int y, int z, String look, String color) {
        int dx = look.equals("east") ? 1 : look.equals("west") ? -1 : 0, dz = look.equals("south") ? 1 : look.equals("north") ? -1 : 0; String back = switch (look) { case "south" -> "north"; case "north" -> "south"; case "east" -> "west"; default -> "east"; };
        w.set(x, y, z, color + "_wool_stairs[facing=" + back + "]"); for (int i = 1; i <= 2; i++) w.set(x + dx * i, y, z + dz * i, (i == 1 ? color + "_wool" : "white_wool") + "_slab[type=bottom]");
    }
    static boolean trunk(G g, int x, int y, int z) { return G.name(g.get(x, y, z)).endsWith("oak_wood"); }
    /** 棕榈：树形取自 Flora，树干斜向错位处补一格，使上下相接。 */
    static void palm(G g, int x, int y, int z, int h) {
        Flora.palm(g, x, y, z, h); int px = x, pz = z; for (int i = 2; i <= h; i++) { int qx = px, qz = pz; if (!trunk(g, px, y + i, pz)) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (trunk(g, px + a, y + i, pz + b)) { qx = px + a; qz = pz + b; } if (qx != px || qz != pz) { g.set(qx, y + i - 1, qz, "oak_wood"); if (qx != px && qz != pz) g.set(qx, y + i - 1, pz, "oak_wood"); } px = qx; pz = qz; }
    }

    /** 按原版流动规则推演范围内的水流，直到稳定：下方可通过时只下落，否则向四周逐级减弱。 */
    static void flow(G g, int x1, int y1, int z1, int x2, int y2, int z2) {
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; boolean any = true; for (int it = 0; it < 300 && any; it++) { any = false; for (int y = y2; y >= y1; y--) for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            int cur = amount(g, x, y, z); if (cur == 9 || cur == 0 && !g.air(x, y, z)) continue; int nw = 0; if (amount(g, x, y + 1, z) > 0) nw = 8; else for (int[] d : D) { int a = amount(g, x + d[0], y, z + d[1]); if (a == 0) continue; boolean hole = g.air(x + d[0], y - 1, z + d[1]) || amount(g, x + d[0], y - 1, z + d[1]) > 0; if (a == 9 || !hole) nw = Math.max(nw, Math.min(a, 8) - 1); } if (nw > 0 && nw < 8) for (int[] d : D) nw = Math.max(nw, Math.min(amount(g, x + d[0], y, z + d[1]), 8) - 1);
            boolean fall = nw == 8; String s = nw == 0 ? "air" : fall ? "water[level=8]" : "water[level=" + (8 - nw) + "]"; if (g.get(x, y, z) != G.b(s)) { g.set(x, y, z, s); any = true; } } }
    }
    /** 水量：9 为水源，8 为下落水柱，1..7 为流动水，0 为无水。 */
    static int amount(G g, int x, int y, int z) { net.minecraft.world.level.block.state.BlockState s = g.get(x, y, z); if (!G.name(s).equals("water")) return 0; int l = Integer.parseInt(G.prop(s, "level")); return l == 0 ? 9 : l >= 8 ? 8 : 8 - l; }

    /** 回旋楼梯：以半砖逐级升半格，rise 为每圈升高；f0、f1 为起止脚底高度，start 为起步方位（0 东 90 南 180 西 270 北），dir=1 俯视顺时针上行。首圈梯下净高不足三格处以 base 砌实。画笔原点为塔心。 */
    static void spiral(Pen w, int f0, int f1, java.util.function.IntToDoubleFunction radius, double rise, double start, int dir, String wood, String core, String base) {
        for (int y = f0; y < f1; y++) w.set(0, y, 0, (y - f0) % 4 == 2 ? "ochre_froglight" : core); double step = 180 / rise;
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { double r = Math.hypot(x, z); if (r < .5) continue; double a = ((Math.toDegrees(Math.atan2(z, x)) - start) * dir + step / 2 + 1080) % 360;
            for (double t = a / step + 1e-6; ; t += 360 / step) { double f = f0 + Math.floor(t) / 2; if (f >= f1) break; int y = (int) Math.floor(f); boolean half = f - y > .25, low = f < f0 + 3.25; if (f < f0 + .25 || r > radius.applyAsDouble(half ? y : y - 1)) continue;
                w.set(x, half ? y : y - 1, z, !half && low ? wood + "_planks" : wood + "_slab[type=" + (half ? "bottom" : "top") + "]"); if (low) for (int q = f0; q < (half ? y : y - 1); q++) w.set(x, q, z, base); } }
    }
}
