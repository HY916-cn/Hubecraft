package mod;

import lobby.*;

/** 岬角边缘：高空跳台与跳水湾、折返崖壁石阶、崖脚小洞、望海石墙与长椅。 */
final class SeaCape {
    static final int Y = 80, DX = 207, PX = 207, PZ = 206;
    static final String STONE = "~stone_bricks*5|andesite*2|mossy_stone_bricks|cobblestone", LOW = "stone_brick_wall*4|mossy_stone_brick_wall|andesite_wall";

    static void build(G g, Terrain t) { Pen w = SeaKit.world(g); shore(g, t); bay(g); board(g, w); stairs(g, w); grotto(g, w); rim(g, w); terrace(g, w); }

    /** 抹平水线内侧的小水坑。 */
    static void shore(G g, Terrain t) { for (int x = 184; x <= 238; x++) for (int z = 170; z <= 208; z++) { int c = G.col(x, z); if (t.coast[c] > .6 && g.hi(x, z) < G.SEA) SeaKit.ground(g, x, z, G.SEA, "sand", "sandstone_slab", "sand"); } }
    /** 跳水湾：中心水深 8，向岸边渐浅。 */
    static void bay(G g) { for (int x = PX - 10; x <= PX + 10; x++) for (int z = PZ - 11; z <= PZ + 11; z++) { double d = Math.hypot((x - PX) / 9.0, (z - PZ) / 9.5); if (d > 1 || g.hi(x, z) > 72) continue; SeaKit.dredge(g, x, z, d < .78 ? 8 : 5); g.mark(x, z, G.KEEP); } }

    /** 植被完成后：落水区清成净水，湾内其余礁石中六面不见水的珊瑚换成砂岩。 */
    static void reef(G g) {
        for (int x = PX - 5; x <= PX + 5; x++) for (int z = PZ - 5; z <= PZ + 7; z++) if (Math.hypot((x - PX) / 4.5, (z - PZ - 1) / 5.5) < 1) for (int y = G.SEA - 7; y < G.SEA; y++) if (coral(g, x, y, z)) g.set(x, y, z, "water");
        for (int x = PX - 9; x <= PX + 9; x++) for (int z = PZ - 10; z <= PZ + 10; z++) for (int y = G.SEA - 8; y < G.SEA; y++) if (coral(g, x, y, z) && !wet(g, x, y, z)) g.set(x, y, z, "sandstone");
    }
    static boolean coral(G g, int x, int y, int z) { return G.name(g.get(x, y, z)).contains("_coral"); }
    static boolean wet(G g, int x, int y, int z) { return SeaKit.liquid(g, x, y, z) || SeaKit.liquid(g, x + 1, y, z) || SeaKit.liquid(g, x - 1, y, z) || SeaKit.liquid(g, x, y + 1, z) || SeaKit.liquid(g, x, y - 1, z) || SeaKit.liquid(g, x, y, z + 1) || SeaKit.liquid(g, x, y, z - 1); }

    /** 跳台：崖顶平台、外挑木台与斜撑，端部不设栏杆。 */
    static void board(G g, Pen w) {
        for (int x = DX - 4; x <= DX + 4; x++) for (int z = 189; z <= 195; z++) { boolean e = Math.abs(x - DX) == 4 || z == 189 || z == 195; SeaKit.ground(g, x, z, Y, e ? "polished_andesite" : Lighthouse.PAVE, "smooth_sandstone_slab", "stone"); w.mark(x, z, G.BUILD); for (int y = Y - 1; y > 62 && (w.air(x, y, z) || y > Y - 4); y--) w.set(x, y, z, STONE); }
        for (int z = 194; z <= 203; z++) for (int a = -2; a <= 2; a++) { int x = DX + a; boolean side = Math.abs(a) == 2; if (side && z > 201) continue; w.set(x, Y, z, side || z == 203 ? "stripped_spruce_wood[axis=" + (side ? "z" : "x") + "]" : z % 3 == 2 ? "white_concrete" : "spruce_planks"); if (z > 195) w.set(x, Y - 1, z, side ? "spruce_wood[axis=z]" : z % 3 == 0 ? "spruce_wood[axis=x]" : "air"); if (side) w.set(x, Y + 1, z, z == 201 || z == 195 ? "stripped_pale_oak_wood" : "pale_oak_fence"); if (side && (z == 201 || z == 195)) w.set(x, Y + 2, z, "lantern"); }
        for (int s : new int[]{-2, 2}) for (int i = 0; i < 5; i++) { w.set(DX + s, Y - 2 - i, 200 - i, "stripped_spruce_wood"); if (i < 4) w.set(DX + s, Y - 3 - i, 200 - i, "stripped_spruce_wood"); }
        Board.medal(g, DX - 2, 190, "north", "海滨", 1, "跳水台"); w.markRect(DX - 4, 176, DX - 1, 188, G.KEEP); // 圆章正前方不长高草
        Meta.add("game", "跳水台", DX + .5, Y + 1, 193.5, 0, "木台外挑出崖，下方海湾水深八格；上岸后沿石阶返回");
    }

    /** 折返石阶：自崖脚沙滩沿崖壁向东上到转角平台，再折向西登上岬角。 */
    static void stairs(G g, Pen w) {
        for (int i = 0; i < 9; i++) flight(g, w, 216 + i, 64 + i, 195, 197, "east"); for (int x = 225; x <= 227; x++) for (int z = 192; z <= 197; z++) { base(g, w, x, 72, z); w.set(x, 73, z, x == 225 && z > 194 && z < 197 ? "stone_brick_stairs[facing=east]" : x == 227 || z == 197 || z == 192 ? "stone_bricks" : "andesite*2|stone_bricks"); w.clear(x, 74, z, x, 84, z); if (x == 227 || z == 197) w.set(x, 74, z, LOW); g.h[G.col(x, z)] = 73; } w.set(227, 74, 197, "stone_bricks"); w.set(227, 75, 197, "lantern"); w.set(225, 74, 197, "stone_bricks");
        for (int[] a : new int[][]{{219, 65}, {223, 68}}) for (int k = -1; k <= 1; k++) { int top = a[1] + (k == 0 ? 1 : 0); w.fill(a[0] + k, 64, 197, a[0] + k, top, 197, "air"); w.fill(a[0] + k, 63, 196, a[0] + k, Math.min(top + 1, a[0] + k - 153), 196, "stone_bricks"); if (k != 0) w.set(a[0] + k, a[1], 197, "stone_brick_stairs[facing=" + (k < 0 ? "west" : "east") + ",half=top]"); } w.set(219, 64, 197, "lantern"); w.set(223, 64, 197, "lantern");
        for (int i = 0; i < 7; i++) flight(g, w, 224 - i, 74 + i, 192, 194, "west"); for (int x = 216; x <= 217; x++) { SeaKit.ground(g, x, 193, Y, "polished_andesite", "smooth_sandstone_slab", "stone"); w.mark(x, 193, G.BUILD); } // 石阶顶端与岬角铺装接平
        for (int i = 0; i < 9; i += 4) { w.set(216 + i, 65 + i, 197, "stone_bricks"); w.set(216 + i, 66 + i, 197, "lantern"); } w.set(218, 82, 194, "lantern"); w.set(215, 64, 197, "stone_bricks"); w.set(215, 65, 197, "lantern"); Meta.add("poi", "跳水湾沙滩", 214.5, 64, 197.5, 90, "落水后在这里上岸，石阶通回岬角");
    }
    static void base(G g, Pen w, int x, int y, int z) { for (int q = y; q > 56 && (q > y - 2 || q > g.hi(x, z) - 1); q--) w.set(x, q, z, STONE); w.mark(x, z, G.BUILD); }
    /** 一级石阶：z1..z2 三格宽，外侧（z2）为矮墙。 */
    static void flight(G g, Pen w, int x, int y, int z1, int z2, String up) { for (int z = z1; z <= z2; z++) { base(g, w, x, y - 1, z); boolean e = z == z2; w.set(x, y, z, e ? STONE : "stone_brick_stairs[facing=" + up + "]"); w.clear(x, y + 1, z, x, Y + 5, z); if (e) w.set(x, y + 1, z, LOW); g.h[G.col(x, z)] = y; } }

    /** 崖脚小洞：入口在石阶起步处西侧。 */
    static void grotto(G g, Pen w) {
        Mix m = Mix.of("~stone*4|andesite*2|mossy_cobblestone|tuff"); for (int x = 207; x <= 217; x++) for (int z = 185; z <= 194; z++) for (int y = 62; y <= 69; y++) { double d = Math.hypot(Math.hypot((x - 212) / 3.4, (z - 190) / 3.3), (y - 64.5) / 3.1); if (d < 1 && y > 63) w.set(x, y, z, "air"); else if (d < 1.5) g.set(x, y, z, m.at(x, y, z)); if (y == 63 && d < 1.2) g.set(x, y, z, G.b(G.rnd(x, 2, z, 440) < .3 ? "gravel" : "sand")); }
        for (int z = 193; z <= 197; z++) for (int x = 211; x <= 213; x++) { if (z < 196) { w.set(x, 63, z, "sand"); w.clear(x, 64, z, x, x == 212 ? 67 : 66, z); } else if (g.hi(x, z) < 63) SeaKit.ground(g, x, z, 63, "sand", "sandstone_slab", "sand"); w.mark(x, z, G.BUILD); } for (int x = 214; x <= 215; x++) { SeaKit.ground(g, x, 195, 63, "sand", "sandstone_slab", "sand"); w.mark(x, 195, G.BUILD); } for (int x = 208; x <= 212; x++) if (g.hi(x, 196) == 64) { SeaKit.ground(g, x, 196, 63, "sand", "sandstone_slab", "sand"); w.mark(x, 196, G.BUILD); } // 洞口、石阶与崖脚沙滩之间平接
        w.set(212, 64, 187, "chest[facing=south]"); w.set(211, 64, 187, "barrel[facing=up]"); w.set(211, 65, 187, "lantern"); w.set(214, 64, 188, "amethyst_block"); w.set(214, 65, 188, "amethyst_cluster"); w.set(210, 64, 189, "decorated_pot"); w.set(212, 67, 190, "lantern[hanging=true]"); w.set(212, 68, 190, "stone"); Meta.add("treasure", "崖脚小洞", 212.5, 64, 189.5, 180, "石阶脚下的岩洞里藏着一只旧木箱");
    }

    /** 崖缘矮墙：顺着陡坎自然走线，墙身高出内侧地面一格。 */
    static void rim(G g, Pen w) {
        for (int x = 194; x <= 224; x++) for (int z = 172; z <= 196; z++) { if (g.hi(x, z) < 79 || (g.occ(x, z) & (G.BUILD | G.ROAD)) != 0) continue; int low = 99, y = g.hi(x, z), top = y; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int n = g.hi(x + d[0], z + d[1]); low = Math.min(low, n); if (n == y + 1) top = n; } if (low > y - 4) continue; w.fill(x, y, z, x, top, z, "stone_bricks"); w.set(x, top + 1, z, LOW); w.mark(x, z, G.BUILD); }
        for (int s : new int[]{-1, 1}) for (int z = 193; z <= 195; z++) w.set(DX + s * 4, Y + 1, z, z == 195 ? "stone_bricks" : LOW); for (int x : new int[]{DX - 3, DX + 3}) w.set(x, Y + 1, 195, LOW);
    }

    /** 望海石墙：半圆铺地与一格高的弧形矮墙，正对海湾与摩天轮；长椅分列入口两侧。 */
    static void terrace(G g, Pen w) {
        int cx = 200, cz = 181; for (int x = 194; x <= 203; x++) for (int z = cz - 6; z <= cz + 6; z++) { double d = Math.hypot(x - cx, z - cz); if (d > 5.6 || x > cx + 2) continue; boolean e = x <= cx && Math.hypot(Math.abs(x - cx) + 1, Math.abs(z - cz) + 1) > 5.6; SeaKit.ground(g, x, z, Y, e ? "stone_bricks" : d > 3.7 ? "polished_andesite" : Lighthouse.PAVE, "smooth_sandstone_slab", "stone"); for (int y = Y - 4; y > 60 && w.air(x, y, z); y--) w.set(x, y, z, STONE); w.mark(x, z, G.BUILD); if (e) { boolean post = Math.abs(z - cz) == 5; w.set(x, Y + 1, z, post ? "stone_bricks" : LOW); if (post && x == cx) w.set(x, Y + 2, z, "lantern"); } }
        for (int z : new int[]{cz - 4, cz + 3}) Kit.bench(w, cx + 1, Y + 1, z, 2, "west", "spruce"); Meta.add("view", "望海石墙", cx + .5, Y + 1, cz + .5, 90, "一格高的石墙外，海湾与摩天轮一览无余");
    }
}
