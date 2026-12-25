package mod;

import lobby.*;

/** 滨海大道街景：海堤矮墙与下沙滩的台阶、观海凸台、路灯、长椅、花池与棕榈。 */
final class SeaProm {
    /** 沙滩台阶、观海凸台与堤上路灯的中心 x。 */
    static final int[] STEPS = {-58, -26, 23, 57}, BAYS = {-70, -50, 15, 84}, LAMPS = {-77, -42, -36, -18, 36, 48, 66, 78};
    /** 北侧花坛的棕榈落点，都选在树冠朝路面倾斜的位置。 */
    static final int[][] PALMS = {{-20, 109}, {-32, 109}, {-44, 110}, {20, 110}, {32, 110}, {45, 110}};
    static int line(int x) { return x < -28 ? 123 : 122; }

    static void build(G g, Terrain t) {
        Pen w = SeaKit.world(g); wall(g, w); for (int c : STEPS) steps(g, w, c, line(c)); for (int c : BAYS) bay(g, w, c); for (int x : LAMPS) SeaPier.lamp(w, x, 69, line(x), true); green(g, w); cove(g, w); hill(g, w); Board.both(g, -32, g.hi(-33, 122) + 1, 121, "north", "街区", "沙滩", "街区背", "沙滩", 3, 4); // 冲浪板立在 -26 台阶西侧
        Meta.add("view", "滨海大道观海台", 15.5, 68, 124.5, 0, "海堤外挑的小平台，正对沙滩与海湾");
    }

    static void wall(G g, Pen w) {
        for (int x = -77; x <= 90; x++) { if (Math.abs(x) <= 9) continue; int z = line(x); for (int q = 121; q <= z; q++) if ((g.occ(x, q) & G.ROAD) == 0) { w.fill(x, Math.min(g.hi(x, q), 66), q, x, 66, q, "sandstone"); w.set(x, 67, q, "polished_andesite"); w.clear(x, 68, q, x, 72, q); g.h[G.col(x, q)] = 67; }
            course(g, w, x, z, x == -77 || Math.floorMod(x, 6) == 0); }
    }
    /** 一列海堤：石砌墙身、砂岩压顶与矮墙，post 处加壁柱。 */
    static void course(G g, Pen w, int x, int z, boolean post) {
        int lo = Math.min(g.hi(x, z + 1), 66); w.fill(x, lo - 1, z, x, 66, z, SeaKit.WALL); w.set(x, 67, z, SeaKit.CREAM); w.clear(x, 68, z, x, 71, z); g.h[G.col(x, z)] = 67; w.mark(x, z, G.BUILD); w.set(x, 68, z, post ? "cut_sandstone" : "sandstone_wall"); if (!post) return;
        w.set(x, 69, z, "smooth_sandstone_slab"); w.fill(x, lo, z + 1, x, 66, z + 1, "cut_sandstone"); w.set(x, 67, z + 1, "smooth_sandstone_stairs[facing=north]"); w.mark(x, z + 1, G.BUILD);
    }
    /** 五格宽的沙滩台阶，自 z 行起逐级下到沙面。 */
    static void steps(G g, Pen w, int c, int z) {
        int n = 67 - g.hi(c, z + 5); for (int x = c - 3; x <= c + 3; x++) { boolean side = Math.abs(x - c) == 3; for (int i = 0; i < n; i++) { int y = 67 - i; w.clear(x, y + 1, z + i, x, y + 5, z + i); w.fill(x, 61, z + i, x, y - 1, z + i, side ? SeaKit.WALL : "smooth_sandstone"); if (side) { w.set(x, y, z + i, SeaKit.CREAM); w.set(x, y + 1, z + i, i == 0 ? "cut_sandstone" : "smooth_sandstone_slab"); } else w.set(x, y, z + i, "smooth_sandstone_stairs[facing=north]"); g.h[G.col(x, z + i)] = y; w.mark(x, z + i, G.BUILD); } if (side) w.set(x, 69, z, "lantern"); }
    }
    /** 观海凸台：自矮墙外挑三格，正中敞开，长椅分列两侧朝海，两角灯柱。 */
    static void bay(G g, Pen w, int c) {
        int z0 = line(c), z1 = z0 + 3; for (int x = c - 4; x <= c + 4; x++) for (int z = z0; z <= z1; z++) { int a = Math.abs(x - c); boolean e = a == 4 || z == z1; w.fill(x, Math.min(g.hi(x, z), 66) - 1, z, x, 66, z, a % 4 == 0 && e ? "cut_sandstone" : SeaKit.WALL); w.set(x, 67, z, e ? SeaKit.CREAM : z == z0 ? "polished_andesite" : "~smooth_sandstone*5|cut_sandstone*2"); w.clear(x, 68, z, x, 73, z); if (e) w.set(x, 68, z, "sandstone_wall"); g.h[G.col(x, z)] = 67; w.mark(x, z, G.BUILD); }
        for (int x = c - 4; x <= c + 4; x++) { w.set(x, 66, z1 + 1, "smooth_sandstone_stairs[facing=north,half=top]"); w.mark(x, z1 + 1, G.BUILD); } for (int s : new int[]{-4, 4}) { w.set(c + s, 68, z0, "cut_sandstone"); w.set(c + s, 69, z0, "smooth_sandstone_slab"); w.set(c + s, 68, z1, "cut_sandstone"); SeaPier.lamp(w, c + s, 69, z1, true); }
        for (int x : new int[]{c - 3, c - 2, c + 2, c + 3}) w.set(x, 68, z0 + 1, "pale_oak_stairs[facing=north]");
    }

    /** 大道北侧绿带：棕榈花坛与临路长椅相间，台地墙脚一道绿篱。 */
    static void green(G g, Pen w) {
        for (int s : new int[]{-1, 1}) {
            for (int a = 16; a <= 54; a++) if (a % 12 != 2) { int x = s * a; if (g.occ(x, 106) == 0 && g.hi(x, 106) == 67) w.set(x, 68, 106, SeaBeach.HEDGE.at(x, 68, 106)); }
            for (int a = 20; a <= 44; a += 12) { int x = s * a, c[] = PALMS[(a - 20) / 12 + (s < 0 ? 0 : 3)]; for (int i = -3; i <= 3; i++) for (int k = -2; k <= 2; k++) { double d = Math.hypot(i / 3.3, k / 2.3); if (d > 1) continue; int y = 67; w.set(x + i, y, 109 + k, "grass_block"); w.set(x + i, y + 1, 109 + k, d > .8 ? "azalea_leaves*3|flowering_azalea_leaves*2" : x + i == c[0] && 109 + k == c[1] ? "air" : "pink_tulip*2|allium*2|oxeye_daisy*2|azure_bluet|short_grass"); w.mark(x + i, 109 + k, G.KEEP); } SeaKit.palm(g, c[0], 67, c[1], 8 + (a / 12) % 3); }
            for (int a = 26; a <= 50; a += 12) { int x = s * a; for (int i = -3; i <= 3; i++) for (int z = 110; z <= 112; z++) { w.set(x + i, 67, z, z == 110 || Math.abs(i) == 3 ? "cut_sandstone" : "polished_andesite"); w.clear(x + i, 68, z, x + i, 71, z); w.mark(x + i, z, G.KEEP); } Kit.bench(w, x - 1, 68, 111, 3, "south", "pale_oak"); SeaPier.lamp(w, x + 3, 68, 110, true); w.set(x - 3, 68, 110, "composter[level=8]"); w.set(x - 3, 69, 110, "flowering_azalea_leaves"); }
        }
    }

    /** 自 z0 起沿 z 方向（s=±1）走出路面后的第一格。 */
    static int edge(G g, int x, int z0, int s) { int z = z0; while ((g.occ(x, z) & G.ROAD) != 0) z += s; return z; }
    /** 河口以西的小沙湾：沿路缘续砌矮墙，正中开台阶。 */
    static void cove(G g, Pen w) {
        int c = -113, zs = 0; for (int x = c - 3; x <= c + 3; x++) zs = Math.max(zs, edge(g, x, 116, 1)); int last = -1;
        for (int x = -126; x <= -102; x++) { int e = edge(g, x, 116, 1), z = Math.abs(x - c) <= 4 ? zs : e; for (int q = e; q <= z; q++) { w.set(x, 67, q, "polished_andesite"); w.fill(x, 63, q, x, 66, q, "sandstone"); w.clear(x, 68, q, x, 72, q); g.h[G.col(x, q)] = 67; w.mark(x, q, G.BUILD); }
            if (last > 0) for (int q = Math.min(z, last) + 1; q <= Math.max(z, last); q++) course(g, w, last < z ? x - 1 : x, q, false); course(g, w, x, z, Math.floorMod(x, 6) == 0); last = z; }
        steps(g, w, c, zs); for (int x : new int[]{-126, -102}) SeaPier.lamp(w, x, 69, edge(g, x, 116, 1), true); for (int[] q : new int[][]{{-121, 128, 8}, {-105, 128, 7}, {-107, 133, 9}}) SeaKit.palm(g, q[0], g.hi(q[0], q[1]), q[1], q[2]);
    }
    /** 西端上坡段的路灯。 */
    static void hill(G g, Pen w) { for (int[] q : new int[][]{{-183, 116, 1}, {-191, 121, -1}, {-198, 130, 1}}) { int z = edge(g, q[0], q[1], q[2]), y = g.hi(q[0], z); w.mark(q[0], z, G.KEEP); SeaPier.lamp(w, q[0], y + 1, z, true); } }
}
