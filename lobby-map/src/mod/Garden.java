package mod;

import lobby.*;

/** 主楼后院与后山：东侧玫瑰园、西侧静水园、站前长廊道、山坡花田与观景台。后院地面 y=82。 */
public final class Garden {
    static final int Y = 82; static G g; static Pen w;
    static final String CREAM = "smooth_sandstone", SINK = "smooth_sandstone_slab[waterlogged=true]", PAVE = "~polished_andesite*4|andesite*2|smooth_stone*3";

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); promenade(); landing(); roses(39, -102); still(-39, -102); slope(t); belvedere(0, -142); lamps(road("garden").sp);
        Meta.add("poi", "玫瑰园", 39.5, 83, -94.5, 180, "主楼东翼背后"); Meta.add("poi", "静水园", -38.5, 83, -93.5, 180, "主楼西翼背后"); Meta.add("view", "后山观景台", .5, 93, -141.5, 0, "正对主楼中轴，俯瞰列车与两侧花园");
    }
    static Plan.Road road(String id) { for (Plan.Road r : Plan.ROADS) if (r.id.equals(id)) return r; throw new IllegalArgumentException(id); }
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static boolean free(int x, int z) { return (g.occ(x, z) & (G.ROAD | G.RAIL | G.BUILD | G.WATER | G.KEEP)) == 0; }

    /** 花园径路灯：自院墙外起，两侧交替；观景台一段由台上的灯照亮。 */
    static void lamps(Spline sp) { int n = 0; for (double s = 19.5; s < sp.length; s += 13) { int k = Math.min(sp.n - 1, (int) (s * 2)), sd = n++ % 2 == 0 ? -1 : 1; for (int i = 0; i < 2; i++, sd = -sd) { int x = (int) Math.floor(sp.x[k] - sp.dz[k] * 3.4 * sd), z = (int) Math.floor(sp.z[k] + sp.dx[k] * 3.4 * sd), y = g.hi(x, z); if (Math.abs(x) < 18 && z > -153 && z < -142) break; if ((g.occ(x, z) & (G.ROAD | G.RAIL | G.BUILD | G.WATER | G.BRIDGE | G.PLAZA)) != 0 || Math.abs(y - sp.y[k]) > 2 || !g.air(x, y + 2, z)) continue; Kit.lamp(w, x, y + 1, z, 0); g.mark(x, z, G.KEEP); break; } } }

    // ---------- 站前长廊道 ----------
    /** 横路：中段接主楼后门，西端转入院子，东端经站台接后院东径。 */
    static void promenade() {
        for (int x = -60; x <= 62; x++) for (int z = -126; z <= -117; z++) { if ((g.occ(x, z) & (G.ROAD | G.RAIL | G.PLAZA)) != 0 || g.hi(x, z) != Y || Math.hypot(x, z + 106) < 11) continue; boolean way = z >= -123 && z <= -120, axis = Math.abs(x) <= 2, west = x <= -55; if (way || axis && z > -120 || west && z > -120) { boolean e = z == -123 || (z == -120 ? !axis && !west : z > -120 && (Math.abs(x) == 2 || x == -55)); put(x, Y, z, e ? "cut_sandstone" : PAVE); g.mark(x, z, G.ROAD); } }
        // 花带与绿篱：主楼一侧为花，铁路一侧为绿篱；花带开口对准两侧园子的正中通道，花色左右对称
        for (int x = -56; x <= 58; x++) { int ax = Math.abs(x); if (ax > 13) for (int z = -119; z <= -117; z++) { if (!free(x, z) || g.hi(x, z) != Y || (g.occ(x, z) & G.PLAZA) != 0) continue; g.mark(x, z, G.KEEP); if (Math.abs(ax - 39) <= 1) { put(x, Y, z, ax == 39 ? PAVE : "cut_sandstone"); continue; } put(x, Y + 1, z, z == -117 ? "~azalea_leaves*3|flowering_azalea_leaves*2" : new String[]{"~pink_tulip*3|white_tulip", "~allium*3|cornflower", "~oxeye_daisy*3|white_tulip", "~red_tulip*2|orange_tulip"}[ax < 26 ? 0 : ax < 38 ? 1 : ax < 48 ? 2 : 3]); }
            if (x < 18 && free(x, -125) && g.hi(x, -125) == Y) { put(x, Y + 1, -125, "~azalea_leaves*3|oak_leaves|flowering_azalea_leaves"); if (Math.floorMod(x, 9) != 4) put(x, Y + 2, -125, "~azalea_leaves*3|flowering_azalea_leaves"); else { put(x, Y + 1, -125, "cut_sandstone"); put(x, Y + 2, -125, "sandstone_wall"); put(x, Y + 3, -125, "lantern"); } g.mark(x, -125, G.KEEP); } }
        for (int x = -46; x <= 14; x += 12) { if (Math.abs(x) < 5) continue; Kit.bench(w, x, Y + 1, -124, 3, "south", "spruce"); g.mark(x, -124, G.KEEP); }
        for (int s = -1; s <= 1; s += 2) { put(4 * s, Y + 1, -119, "cut_sandstone"); put(4 * s, Y + 2, -119, "sandstone_wall"); put(4 * s, Y + 3, -119, "lantern"); g.mark(4 * s, -119, G.KEEP); }
    }

    /** 花园径下到院子处，按路面设计高补上半级台阶。 */
    static void landing() { for (int x = -59; x <= -55; x++) for (int z = -116; z <= -105; z++) if (onRoad(x, z) && g.h(x, z) > Y + .25 && g.air(x, Y + 1, z)) put(x, Y + 1, z, "stone_brick_slab"); }

    // ---------- 玫瑰园 ----------
    static void roses(int cx, int cz) {
        for (int dx = -17; dx <= 17; dx++) for (int dz = -10; dz <= 10; dz++) { int x = cx + dx, z = cz + dz, ax = Math.abs(dx), az = Math.abs(dz); double r = Math.hypot(dx, dz); g.mark(x, z, G.KEEP); if (r <= 7.4) { put(x, Y, z, r > 6.4 ? "cut_sandstone" : PAVE); continue; } boolean path = ax <= 1 || az <= 1; if (path) { put(x, Y, z, ax == 0 || az == 0 ? PAVE : "cut_sandstone"); continue; } boolean e = ax == 17 || az == 10 || ax == 2 || az == 2 || r < 8.5; if (e) { put(x, Y, z, CREAM); put(x, Y + 1, z, "smooth_sandstone_slab"); continue; } put(x, Y, z, "grass_block"); int ring = Math.min(Math.min(ax - 2, 17 - ax), Math.min(az - 2, 10 - az)); boolean hedge = ring == 1; if (hedge) { put(x, Y + 1, z, "azalea_leaves"); continue; } if (((dx + dz) & 1) == 0) { put(x, Y + 1, z, "rose_bush"); put(x, Y + 2, z, "rose_bush[half=upper]"); } else put(x, Y + 1, z, dx * dz > 0 ? "~red_tulip|poppy" : "~pink_tulip|white_tulip"); }
        fountain(cx, cz, 4); for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) { int x = cx + 12 * sx, z = cz + 6 * sz; for (int y = 1; y <= 3; y++) put(x, Y + y, z, "air"); Flora.cherry(g, x, Y, z, .7); Kit.lamp(w, cx + 6 * sx, Y + 1, cz + 5 * sz, 2); }
        for (int s = -1; s <= 1; s += 2) { for (int t = 0; t < 2; t++) Kit.bench(w, cx + 6 * s, Y + 1, cz + (t == 0 ? -4 : 3), 2, s > 0 ? "west" : "east", "birch"); arch(cx + 17 * s, cz); }
    }
    /** 八角三层喷泉。 */
    static void fountain(int cx, int cz, int R) {
        for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) { double r = Math.hypot(dx, dz); if (r > R + .4) continue; int x = cx + dx, z = cz + dz; if (r > R - .6) { put(x, Y, z, CREAM); put(x, Y + 1, z, "smooth_quartz_slab"); } else { put(x, Y - 1, z, (dx + dz) % 3 == 0 ? "sea_lantern" : "~light_blue_terracotta*2|prismarine"); put(x, Y - 2, z, "stone"); put(x, Y, z, r > R - 1.6 ? SINK : "water"); } }
        for (int y = 0; y <= 1; y++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (y == 0 || dx * dz == 0) put(cx + dx, Y + y, cz + dz, dx == 0 && dz == 0 ? "quartz_pillar" : y == 0 ? "smooth_quartz" : "smooth_quartz_slab"); put(cx, Y + 2, cz, "quartz_pillar"); put(cx, Y + 3, cz, "chiseled_quartz_block"); put(cx, Y + 4, cz, "water"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { put(cx + d[0], Y + 4, cz + d[1], "water[level=1]"); for (int y = 2; y <= 3; y++) put(cx + d[0], Y + y, cz + d[1], "water[level=8]"); put(cx + d[0], Y + 1, cz + d[1], "water[level=8]"); put(cx + 2 * d[0], Y + 1, cz + 2 * d[1], "water[level=1]"); }
    }
    static void arch(int x, int z) { for (int s = -1; s <= 1; s += 2) { for (int y = 1; y <= 4; y++) put(x, Y + y, z + 2 * s, y == 1 ? "chiseled_quartz_block" : "quartz_pillar"); g.mark(x, z + 2 * s, G.KEEP); } for (int i = -2; i <= 2; i++) { put(x, Y + 5, z + i, "stripped_oak_log[axis=z]"); put(x, Y + 6, z + i, "~flowering_azalea_leaves*3|azalea_leaves"); } put(x, Y + 4, z, "lantern[hanging=true]"); }

    // ---------- 静水园 ----------
    static boolean onRoad(int x, int z) { return (g.occ(x, z) & G.ROAD) != 0; }
    /** 静水园：一整面齐平地面的长水池，两头有睡莲与滴水叶；南北两列丝柏与花床夹出正中通道，长椅在水池两头隔水相对。 */
    static void still(int cx, int cz) {
        for (int dx = -18; dx <= 18; dx++) for (int dz = -10; dz <= 10; dz++) { int x = cx + dx, z = cz + dz, ax = Math.abs(dx), az = Math.abs(dz); boolean pool = ax <= 13 && az <= 3; if (onRoad(x, z) && !pool || ax > 15 && az >= 4 && az <= 5) continue; g.mark(x, z, G.KEEP); if (pool) { if (ax == 13 || az == 3) { put(x, Y, z, "smooth_quartz"); continue; } put(x, Y - 2, z, "stone"); put(x, Y - 1, z, az == 0 && ax % 3 == 0 ? "sea_lantern" : "~dark_prismarine*2|prismarine_bricks|prismarine"); put(x, Y, z, az == 2 ? "prismarine_brick_slab[waterlogged=true]" : "water"); if (ax >= 6 && az < 2 && G.rnd(x, 1, z, 8) < .3) put(x, Y + 1, z, "lily_pad"); continue; }
            if (az >= 4 && az <= 5 || ax >= 14 && ax <= 15 && az <= 5) { put(x, Y, z, az == 5 || ax == 15 ? "cut_sandstone" : PAVE); continue; } if (az >= 6 && az <= 9 && ax <= 15) { boolean gap = ax <= 1; if (gap) { put(x, Y, z, PAVE); continue; } boolean e = az == 6 || az == 9 || ax == 15 || ax == 2 || onRoad(x - 1, z) || onRoad(x + 1, z) || onRoad(x, z - 1) || onRoad(x, z + 1); if (e) { put(x, Y, z, CREAM); put(x, Y + 1, z, "smooth_sandstone_slab"); } else { put(x, Y, z, "grass_block"); put(x, Y + 1, z, dz > 0 ? "~allium*3|cornflower*2|azure_bluet" : "~white_tulip*2|lily_of_the_valley*2|oxeye_daisy"); } } }
        for (int s = -1; s <= 1; s += 2) { for (int i = -12; i <= 12; i += 4) { if (i == 0) continue; for (int y = 1; y <= 2; y++) put(cx + i, Y + y, cz + 8 * s, "air"); Flora.cypress(g, cx + i, Y, cz + 8 * s, 7 + Math.abs(i) % 3); } for (int i = -1; i <= 1; i += 2) Kit.lamp(w, cx + i * (s > 0 ? 14 : 11), Y + 1, cz + 6 * s, 2); Kit.bench(w, cx + 16 * s, Y + 1, cz - 1, 3, s > 0 ? "west" : "east", "birch");
            for (int[] q : new int[][]{{10, 0}, {8, 1}, {8, -1}}) { int x = cx + q[0] * s, z = cz + q[1]; String f = q[1] == 0 ? s > 0 ? "west" : "east" : q[1] > 0 ? "south" : "north"; put(x, Y - 1, z, "clay"); put(x, Y, z, "big_dripleaf_stem[waterlogged=true,facing=" + f + "]"); put(x, Y + 1, z, "big_dripleaf[facing=" + f + "]"); } }
    }

    // ---------- 山坡花田 ----------
    static void slope(Terrain t) {
        Plan.Road r = road("garden"); for (int x = -50; x <= 74; x++) for (int z = -152; z <= -134; z++) { int c = G.col(x, z); if (!free(x, z) || (g.occ[c] & (G.PAD | G.BRIDGE | G.TUNNEL)) != 0 && z > -136) continue; double d = 1e9; int k = r.sp.nearest(x + .5, z + .5); d = Math.hypot(r.sp.x[k] - x - .5, r.sp.z[k] - z - .5); int hy = g.hi(x, z); boolean south = z > r.sp.z[k]; if (d < 3 || d > (south ? 9.5 : 7) || t.railF.dist[c] < 5.2 || !G.name(g.get(x, hy, z)).matches("grass_block|moss_block")) continue; int row = (int) Math.floor((d - 3) / 1.6); g.mark(x, z, G.KEEP); if (G.rnd(x, 5, z, 9) < .12) continue; put(x, hy, z, "grass_block"); String[] rows = {"allium", "pink_tulip", "white_tulip", "cornflower", "orange_tulip"}; put(x, hy + 1, z, rows[Math.min(4, row)]); }
    }
    /** 山路南侧的观景台：方亭压在主楼中轴上，四面敞开，台沿只有一格高的铜栏杆；(cx, cz) 为亭心。 */
    static void belvedere(int cx, int cz) {
        int y = 92; for (int dx = -7; dx <= 7; dx++) for (int dz = -4; dz <= 5; dz++) { int x = cx + dx, z = cz + dz, ax = Math.abs(dx), az = Math.abs(dz); if (onRoad(x, z)) continue; boolean rim = ax == 7 || dz == 5, pier = dz == 5 && ax == 4 || ax == 7 && (dz == -4 || dz == 0 || dz == 5); for (int k = Math.min(g.hi(x, z), y - 1); k < y; k++) put(x, k, z, !rim ? "stone" : pier || k == y - 1 ? CREAM : "~stone_bricks*4|andesite|mossy_stone_bricks"); put(x, y, z, rim ? "cut_sandstone" : ax > 4 ? PAVE : ax == 4 || az == 4 ? CREAM : (dx + dz) % 2 == 0 ? "polished_diorite" : "smooth_stone"); for (int k = 1; k <= 12; k++) put(x, y + k, z, "air"); g.h[G.col(x, z)] = y; g.mark(x, z, rim ? G.KEEP : G.ROAD); if (rim) put(x, y + 1, z, pier ? "cut_sandstone" : "waxed_oxidized_copper_bars"); if (ax == 7 && (dz == 5 || dz == -4)) put(x, y + 2, z, "lantern"); }
        Pen p = new Pen(g, cx, y, cz); for (int s = -1; s <= 1; s += 2) { for (int dz : new int[]{-4, -2, 2, 4}) { p.set(4 * s, 1, dz, "chiseled_quartz_block"); p.fill(4 * s, 2, dz, 4 * s, 5, dz, "quartz_pillar"); } for (int dx = 5; dx <= 6; dx++) p.set(dx * s, 1, -3, "birch_stairs[facing=north]"); }
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) { double r = Math.hypot(dx, dz); if (Math.max(Math.abs(dx), Math.abs(dz)) < 5 && r > 3.4) p.set(dx, 6, dz, CREAM); if (r > 4.2) p.set(dx, 7, dz, "smooth_sandstone_slab"); } p.stairRing(-5, 6, -5, 5, 5, CREAM, "top");
        Kit.dome(p, 0, 7, 0, 4.2, 3.4, "~waxed_oxidized_cut_copper*4|waxed_oxidized_copper", "gold_block", 4, 0); p.set(0, 11, 0, "gold_block"); p.set(0, 12, 0, "waxed_oxidized_lightning_rod"); p.set(0, 9, 0, "iron_chain"); p.set(0, 8, 0, "lantern[hanging=true]");
    }
}
