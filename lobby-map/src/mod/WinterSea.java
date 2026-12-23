package mod;

import lobby.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 冬季海面：海滩外的冰雪城堡与雪屋、群岛间的冰山、瀑布冰挂。 */
final class WinterSea {
    static G g; static final int CX = -32, CZ = 168; static final String ICE = "~packed_ice*6|blue_ice*2|snow_block";
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static boolean water(int x, int z) { String n = G.name(g.get(x, 62, z)); return n.equals("water") || n.equals("snow_block") || n.endsWith("ice"); }
    static void build(G gg) { g = gg; icebergs(); floe(); castle(Pen.site(g, CX, 62, CZ - 3, "north")); igloo(Pen.site(g, CX - 17, 62, 160, "north")); igloo(Pen.site(g, CX + 16, 62, 161, "north")); falls(); }

    /** 城堡下的整片冰面，与岸冰相连。 */
    static void floe() { for (int x = CX - 26; x <= CX + 25; x++) for (int z = 148; z <= CZ + 18; z++) { double d = Math.min(Math.hypot((x - CX) / 1.25, z - CZ) - 14.5, Math.max(Math.abs(x - CX) - 23, Math.abs(z - 156) - 9)) + 2.2 * G.noise(x * .16, z * .16, 560); if (d > 0 || !water(x, z)) continue; put(x, 62, z, "packed_ice"); put(x, 61, z, "packed_ice"); for (int y = 63; y <= 64; y++) if (WinterTown.clear(x, y, z)) put(x, y, z, "air"); if (G.noise(x * .2, z * .2, 561) > -.05) put(x, 63, z, "snow[layers=" + (1 + G.hash(x, 1, z, 562) % 2) + "]"); g.mark(x, z, G.KEEP); } }

    /** 冰雪城堡：门楼、双塔、主塔与冰座。正面朝沙滩。 */
    static void castle(Pen p) {
        for (int x = -13; x <= 13; x++) for (int z = -17; z <= 4; z++) for (int y = 1; y <= 30; y++) p.set(x, y, z, "air"); for (int x = -11; x <= 11; x++) for (int z = -15; z <= 0; z++) p.set(x, 0, z, Math.abs(x) <= 1 ? "snow_block" : "packed_ice");
        for (int x = -9; x <= 9; x++) for (int y = 1; y <= 8; y++) { double d = y <= 4 ? Math.abs(x) : Math.hypot(x, (y - 4) * 1.2); if (d <= 2.4) continue; p.set(x, y, 0, d <= 3.5 ? "blue_ice" : ICE); if (y <= 6) p.set(x, y, -1, d <= 3.5 ? "snow_block" : ICE); } for (int x = -7; x <= 7; x++) if ((x & 1) == 0) p.set(x, 9, 0, "snow_block"); for (int x : new int[]{-5, 5}) for (int y = 3; y <= 5; y++) { p.set(x, y, 0, "light_blue_stained_glass"); p.set(x, y, -1, "sea_lantern"); }
        for (int s = -1; s <= 1; s += 2) { for (int z = -13; z <= -2; z++) for (int y = 1; y <= 6; y++) p.set(9 * s, y, z, y == 4 && z % 3 == 0 ? "light_blue_stained_glass" : ICE); for (int z = -12; z <= -3; z += 2) p.set(9 * s, 7, z, "snow_block"); tower(p, 9 * s, -1, 3.1, 12, 7); tower(p, 8 * s, -13, 2.4, 10, 6); } for (int x = -7; x <= 7; x++) for (int y = 1; y <= 7; y++) p.set(x, y, -14, ICE);
        tower(p, 0, -13, 4.3, 16, 9); for (int y = 1; y <= 7; y++) for (int x = -2; x <= 2; x++) for (int z = -12; z <= -8; z++) if (y <= 5 || Math.abs(x) <= 1) p.set(x, y, z, "air");
        // 冰座
        for (int x = -2; x <= 2; x++) p.set(x, 1, -10, "smooth_quartz_stairs[facing=north]"); for (int x = -2; x <= 2; x++) for (int z = -12; z <= -11; z++) p.set(x, 1, z, "snow_block"); p.set(0, 2, -12, "smooth_quartz_stairs[facing=north]"); for (int s = -1; s <= 1; s += 2) { p.set(s, 2, -12, "blue_ice"); p.set(s, 3, -12, "smooth_quartz_slab"); p.set(2 * s, 2, -12, "sea_lantern"); p.set(2 * s, 3, -12, "packed_ice"); } for (int y = 2; y <= 6; y++) for (int x = -1; x <= 1; x++) p.set(x, y, -13, x == 0 ? y == 6 ? "gold_block" : "blue_ice" : y < 6 ? "light_blue_stained_glass" : "packed_ice"); p.set(0, 7, -13, "sea_lantern");
        for (int s = -1; s <= 1; s += 2) for (int z : new int[]{-4, -8}) { p.set(5 * s, 1, z, "packed_ice"); p.set(5 * s, 2, z, "blue_ice"); p.set(5 * s, 3, z, "soul_lantern"); } for (int[] q : new int[][]{{-6, 3, 4}, {6, 3, 5}, {-4, 5, 3}, {12, 4, 3}, {-12, 4, 4}}) for (int y = 1; y <= q[2]; y++) p.set(q[0], y, q[1], y == q[2] ? "blue_ice" : "packed_ice");
        Txt.stand(p, 3, 1, 3, "south", "spruce", "white", true, "冰雪城堡", "冰座可合影", "沿岸冰返回沙滩"); Meta.add("view", "冰雪城堡", p.wx(0, 3) + .5, 63, p.wz(0, 3) + .5, 0, "沙滩外冰面上的城堡，内有冰座");
    }
    static void tower(Pen p, int cx, int cz, double r, int h, int cone) {
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double d = Math.hypot(x, z); if (d <= r) for (int y = 1; y <= h; y++) p.set(cx + x, y, cz + z, d > r - 1.05 ? y % 5 == 0 ? "blue_ice" : ICE : "packed_ice"); if (d <= r + .9 && d > r - .4) { p.set(cx + x, h, cz + z, "snow_block"); if ((x + z & 1) == 0) p.set(cx + x, h + 1, cz + z, "snow_block"); } for (int i = 0; i < cone; i++) if (d <= (r - .3) * (1 - i / (cone + .0))) p.set(cx + x, h + 1 + i, cz + z, i % 3 == 0 ? "light_blue_concrete" : "blue_ice"); } p.set(cx, h + cone + 1, cz, "sea_lantern"); p.set(cx, h + cone + 2, cz, "end_rod"); for (int k = 0; k < 4; k++) { int x = cx + (k == 1 ? 1 : k == 3 ? -1 : 0) * (int) r, z = cz + (k == 0 ? 1 : k == 2 ? -1 : 0) * (int) r; for (int y = h - 4; y <= h - 3; y++) if (!p.air(x, y, z)) p.set(x, y, z, "pearlescent_froglight"); }
    }
    /** 雪屋：可进入，内有地毯、箱柜与灯。 */
    static void igloo(Pen p) {
        for (int x = -4; x <= 4; x++) for (int z = -9; z <= 2; z++) { double q = Math.hypot(x, z + 4); if (q > 4.6 && !(Math.abs(x) <= 2 && z > -2)) continue; for (int y = 1; y <= 6; y++) p.set(x, y, z, "air"); p.set(x, 0, z, "snow_block"); } for (int x = -4; x <= 4; x++) for (int z = -8; z <= 0; z++) for (int y = 1; y <= 5; y++) { double r = Math.sqrt(x * x + (z + 4) * (z + 4) + (y - .6) * (y - .6)); if (r <= 4.5 && r > 3.4) p.set(x, y, z, (x + y * 2 + z) % 5 == 0 ? "packed_ice" : "snow_block"); }
        for (int z = 0; z <= 1; z++) for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) p.set(x, y, z, x == 0 && y < 3 ? "air" : "snow_block"); for (int y = 1; y <= 2; y++) for (int z = -1; z <= 1; z++) p.set(0, y, z, "air"); for (int x = -2; x <= 2; x++) for (int z = -6; z <= -2; z++) if (Math.hypot(x, z + 4) < 2.6) p.set(x, 1, z, Math.hypot(x, z + 4) < 1.3 ? "red_carpet" : "white_carpet");
        p.set(-2, 1, -5, "barrel[facing=up]"); p.set(-2, 2, -5, "lantern"); p.set(2, 1, -5, "spruce_stairs[facing=east]"); p.set(2, 1, -3, "spruce_stairs[facing=east]"); p.set(0, 1, -7, "furnace[facing=south,lit=true]"); p.set(0, 4, -4, "ochre_froglight"); p.set(1, 1, 2, "snow_block"); p.set(1, 2, 2, "lantern");
    }

    // ---------- 冰山 ----------
    static void icebergs() { for (int[] b : new int[][]{{-300, -70, 13, 15}, {315, 40, 14, 17}, {262, -215, 12, 13}, {-285, 262, 13, 14}, {40, 318, 15, 16}, {338, 238, 12, 13}, {-338, 110, 12, 12}, {168, 322, 11, 11}, {-130, 338, 13, 13}, {330, -110, 11, 12}, {250, 60, 9, 9}, {-60, 215, 8, 8}, {30, 222, 7, 6}, {150, 235, 9, 9}}) berg(b[0], b[1], b[2], b[3]); }
    static void berg(int cx, int cz, int R, int H) {
        for (int x = -R - 3; x <= R + 3; x++) for (int z = -R - 3; z <= R + 3; z++) if (!G.in(cx + x, 62, cz + z) || !water(cx + x, cz + z)) return; double ta = G.rnd(cx, 1, cz, 563) * 6.28; for (int x = -R - 3; x <= R + 3; x++) for (int z = -R - 3; z <= R + 3; z++) { int X = cx + x, Z = cz + z; double d = Math.hypot(x, z) / R + .28 * G.noise(X * .11, Z * .11, 564); if (d > 1) continue; double tilt = (x * Math.cos(ta) + z * Math.sin(ta)) / R, ridge = 1 - Math.abs(G.noise(X * .09, Z * .09, 565)) * 1.5; int h = (int) Math.round(H * Math.pow(1 - d, .62) * (.62 + .45 * ridge + .35 * tilt)), k = (int) Math.round(10 * Math.pow(1 - d, .5)); for (int y = Math.max(47, 62 - k); y <= 62 + h; y++) { if (y < 62 && solidFloor(X, y, Z)) continue; double n = G.noise(X * .13, y * .3, Z * .13, 566); put(X, y, Z, y == 62 + h && h > 1 ? "snow_block" : n > .3 ? "blue_ice" : "packed_ice"); } if (h > 0) put(X, 63 + h, Z, "snow[layers=" + (1 + G.hash(X, 2, Z, 567) % 3) + "]"); }
    }
    static boolean solidFloor(int x, int y, int z) { return g.get(x, y, z).isSolidRender(); }

    // ---------- 瀑布冰挂 ----------
    /** 高差较大的落水旁，贴着崖壁生成成串冰柱。 */
    static void falls() {
        for (int x = -140; x <= -76; x++) for (int z = -200; z <= -140; z++) { if ((g.occ(x, z) & G.KEEP) != 0) continue; int run = 0; for (int y = 78; y <= 124; y++) { boolean f = false; for (int dx = -3; dx <= 3 && !f; dx++) for (int dz = -3; dz <= 3 && !f; dz++) { BlockState b = g.get(x + dx, y, z + dz); f = b.is(Blocks.WATER) && !b.getFluidState().isSource(); } boolean wall = false; for (int k = 0; k < 4; k++) wall |= solidFloor(x + (k == 0 ? 1 : k == 1 ? -1 : 0), y, z + (k == 2 ? 1 : k == 3 ? -1 : 0)); if (!f || !wall || !g.air(x, y, z)) continue; if (G.noise(x * .55, y * .09, z * .55, 568) > .05 && !g.get(x + 1, y, z).is(Blocks.WATER) && !g.get(x - 1, y, z).is(Blocks.WATER) && !g.get(x, y, z + 1).is(Blocks.WATER) && !g.get(x, y, z - 1).is(Blocks.WATER)) put(x, y, z, G.rnd(x, y / 4, z, 569) < .3 ? "blue_ice" : "packed_ice"); } }
    }
}
