package mod;

import lobby.*;

/** 小船与划船竞速：渔船、划艇、货驳，浮标赛道与起点门架。 */
final class HarborBoats {
    static final double[][] LOOP = {{146, 151.5}, {155, 158}, {157, 172}, {148, 186}, {128, 193}, {104, 194}, {84, 193}, {71, 184}, {77, 173}, {94, 172}, {114, 172}, {129, 169}, {139, 158}};
    static void build(G g) {
        fisher(new Pen(g, 91, 62, 137, 0, false), "light_blue", "white"); fisher(new Pen(g, 99, 62, 146, 2, false), "red", "white"); row(new Pen(g, 110, 62, 137, 0, false), "white", "spruce"); row(new Pen(g, 132, 62, 148, 2, false), "orange", "birch"); row(new Pen(g, 132, 62, 136, 0, false), "cyan", "birch");
        barge(g); race(g);
    }

    /** 划艇：3×6，船尾在 z=0、船首在 z=5。 */
    static void row(Pen p, String c, String wood) {
        for (int z = 0; z <= 4; z++) { p.set(0, 0, z, wood + "_planks"); for (int s : new int[]{-1, 1}) { p.set(s, 0, z, c + "_concrete_stairs[half=top,waterlogged=true,facing=" + (s < 0 ? "east" : "west") + "]"); p.set(s, 1, z, c + "_concrete_stairs[facing=" + (s < 0 ? "west" : "east") + "]"); } } p.set(0, 0, 5, c + "_concrete_stairs[half=top,waterlogged=true,facing=north]"); p.set(0, 1, 5, c + "_concrete_stairs[facing=south]"); p.set(0, 1, 0, c + "_concrete_stairs[facing=north]"); p.set(0, 1, 2, wood + "_slab[type=bottom]");
    }
    /** 渔船：5×10，后部驾驶舱，中部桅杆与网具。 */
    static void fisher(Pen p, String c, String c2) {
        int[] h = {2, 2, 2, 2, 2, 2, 2, 1, 1, 0}; for (int z = 0; z < 10; z++) for (int x = -h[z]; x <= h[z]; x++) { boolean e = Math.abs(x) == h[z] || z == 0; String out = z == 0 && Math.abs(x) < 2 ? "south" : x < 0 ? "east" : x > 0 ? "west" : "north"; p.set(x, 0, z, e ? c2 + "_concrete_stairs[half=top,waterlogged=true,facing=" + out + "]" : "spruce_planks"); p.set(x, 1, z, e ? c + "_concrete" : "spruce_planks"); if (e) p.set(x, 2, z, z >= 7 ? c + "_concrete" : c2 + "_concrete_slab[type=bottom]"); if (e && z >= 7) p.set(x, 3, z, c2 + "_concrete_slab[type=bottom]"); }
        // 驾驶舱
        p.fill(-1, 2, 1, 1, 4, 3, c2 + "_concrete"); p.clear(0, 2, 2, 0, 3, 3); for (int s : new int[]{-1, 1}) { p.set(s, 3, 2, "glass_pane"); p.set(s, 3, 3, "glass_pane"); } p.set(0, 4, 2, "ochre_froglight"); p.set(0, 3, 1, "glass_pane"); p.fill(-1, 5, 1, 1, 5, 3, c + "_concrete_slab[type=bottom]"); p.set(0, 6, 2, "waxed_lightning_rod"); p.set(0, 5, 2, c + "_concrete");
        // 桅杆、吊臂、网具与渔获
        p.fill(0, 2, 5, 0, 8, 5, "stripped_spruce_log"); p.set(0, 9, 5, "lantern"); p.set(0, 7, 6, "stripped_spruce_log[axis=z]"); p.set(0, 7, 7, "stripped_spruce_log[axis=z]"); p.set(0, 6, 7, "iron_chain"); p.set(0, 5, 7, "iron_chain"); p.set(0, 4, 7, "mangrove_roots[waterlogged=false]"); p.set(-1, 2, 5, "barrel[facing=up]"); p.set(1, 2, 6, "barrel[facing=up]"); p.set(1, 3, 6, "lantern"); p.set(-1, 2, 6, "mangrove_roots[waterlogged=false]");
    }
    static void barge(G g) {
        Pen p = new Pen(g, 143, 62, 137, 0, false); for (int x = -2; x <= 2; x++) for (int z = 0; z <= 6; z++) { boolean e = Math.abs(x) == 2 || z == 0 || z == 6; p.set(x, 0, z, "spruce_planks"); p.set(x, 1, z, e ? "stripped_dark_oak_log[axis=" + (z == 0 || z == 6 ? "x" : "z") + "]" : "spruce_slab[type=bottom]"); } p.set(-1, 1, 1, "barrel[facing=up]"); p.set(-1, 2, 1, "barrel[facing=south]"); p.set(1, 1, 1, "hay_block"); p.set(1, 1, 2, "barrel[facing=up]"); p.set(-1, 1, 5, "stripped_bamboo_block"); p.set(2, 2, 6, "lantern");
    }

    // ---------- 竞速赛道 ----------
    static double[] at(double t) { int n = LOOP.length, i = (int) Math.floor(t); double f = t - i; double[] a = LOOP[Math.floorMod(i - 1, n)], b = LOOP[Math.floorMod(i, n)], c = LOOP[Math.floorMod(i + 1, n)], d = LOOP[Math.floorMod(i + 2, n)], o = new double[2]; for (int k = 0; k < 2; k++) o[k] = .5 * (2 * b[k] + (c[k] - a[k]) * f + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * f * f + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * f * f * f); return o; }
    static void race(G g) {
        double run = 6; double[] q = at(0); int cp = 0, k = 0; for (double t = .002; t < LOOP.length; t += .002) { double[] n = at(t); run += Math.hypot(n[0] - q[0], n[1] - q[1]); if (run >= 13 && t > .35 && t < LOOP.length - .3) { run = 0; k++; double dx = n[0] - q[0], dz = n[1] - q[1], l = Math.hypot(dx, dz); for (int s : new int[]{-1, 1}) buoy(g, (int) Math.floor(n[0] - dz / l * 5.5 * s), (int) Math.floor(n[1] + dx / l * 5.5 * s), s < 0 ? "orange" : "white"); if (k % 5 == 0) Meta.add("check", "划船竞速计时点 " + ++cp, Math.floor(n[0]) + .5, 63, Math.floor(n[1]) + .5, Math.round(Math.toDegrees(Math.atan2(-dx, dz))), "沿浮标继续前进"); } q = n; }
        // 起点门架：横跨赛道，黑白格旗横梁
        Pen w = new Pen(g, 0, 0, 0); for (int z : new int[]{146, 157}) { for (int y = HarborQuay.seabed(146, z); y <= 72; y++) w.set(146, y, z, "stripped_dark_oak_log"); w.set(146, 73, z, "lantern"); for (int y = 62; y <= 63; y++) w.set(146, y, z, "orange_concrete"); }
        for (int z = 147; z <= 156; z++) { w.set(146, 69, z, "stripped_spruce_log[axis=z]"); w.set(146, 70, z, z % 2 == 0 ? "black_concrete" : "white_concrete"); w.set(146, 71, z, z % 2 == 0 ? "white_concrete" : "black_concrete"); w.set(146, 72, z, "stripped_spruce_log[axis=z]"); } for (int z : new int[]{149, 154}) w.set(146, 68, z, "lantern[hanging=true]"); for (int z = 150; z <= 153; z++) for (int y = 70; y <= 71; y++) w.set(146, y, z, "blue_concrete");
        HarborKit.title(Pen.site(g, 146, 0, 151, "west"), .5, 71, 0, 3, "white", "划船竞速"); for (int z : new int[]{151, 152}) Txt.wall(w, 147, 70, z, "east", "spruce", "white", true, "", z == 151 ? "终点" : "起点");
        Txt.stand(w, 144, 64, 145, "south", "spruce", "white", true, "划船竞速", "沿浮标绕行一圈", "橙浮标在左手边", "驶回门架即完成"); Meta.add("game", "划船竞速", 142.5, 64, 146.5, -90, "东栈桥尽头出发，门架处起终点合一");
    }
    static void buoy(G g, int x, int z, String c) { for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) if (g.get(x + a, 62, z + b).getFluidState().isEmpty()) return; g.set(x, 61, z, "iron_chain[waterlogged=true]"); g.set(x, 62, z, c + "_concrete"); g.set(x, 63, z, "sea_lantern"); g.set(x, 64, z, c + "_concrete_slab[type=bottom]"); }
}
