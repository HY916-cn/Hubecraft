package mod;

import lobby.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 冬季海面：海滩外的冰雪城堡与雪屋、群岛间的冰山、瀑布冰挂。 */
final class WinterSea {
    static G g; static final int CX = -26, CZ = 168;
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static boolean water(int x, int z) { String n = G.name(g.get(x, 62, z)); return n.equals("water") || n.equals("snow_block") || n.endsWith("ice"); }
    static void build(G gg) { g = gg; icebergs(); aisle(); floe(); castle(Pen.site(g, CX, 62, CZ - 3, "north")); igloo(Pen.site(g, CX - 14, 62, 152, "north"), false); igloo(Pen.site(g, CX + 14, 62, 152, "north"), true); falls(); }

    /** 台阶到岸边正对城门的一条沙滩留空，七格宽以内的遮阳伞、躺椅与浴巾收起。 */
    static void aisle() { for (int x = CX - 3; x <= CX + 3; x++) for (int z = 134; z <= 146; z++) for (int y = g.hi(x, z) + 1; y <= 72; y++) if (G.name(g.get(x, y, z)).matches(".*(wool|_fence|log|lantern|trapdoor|planks|carpet|barrel).*")) put(x, y, z, "air"); }
    /** 城堡下的整片冰面，与岸冰相连，东边止于栈桥。 */
    static void floe() { for (int x = CX - 26; x <= CX + 20; x++) for (int z = 148; z <= CZ + 18; z++) { double d = Math.min(Math.hypot((x - CX) / 1.25, z - CZ) - 14.5, Math.max(Math.abs(x - CX) - 23, Math.abs(z - 156) - 9)) + 2.2 * G.noise(x * .16, z * .16, 560); if (d > 0 || !water(x, z)) continue; put(x, 62, z, "packed_ice"); put(x, 61, z, "packed_ice"); for (int y = 63; y <= 64; y++) if (WinterTown.clear(x, y, z)) put(x, y, z, "air"); if (G.noise(x * .2, z * .2, 561) > -.05) put(x, 63, z, "snow[layers=" + (1 + G.hash(x, 1, z, 562) % 2) + "]"); g.mark(x, z, G.KEEP); } }

    /** 冰雪城堡：正对沙滩台阶，左右对称。门楼与四座圆塔围出中庭，正中是敞开的冰座厅，厅后整面冰墙嵌着发光的雪花。 */
    static void castle(Pen p) {
        for (int x = -14; x <= 14; x++) for (int z = -18; z <= 5; z++) for (int y = 1; y <= 32; y++) p.set(x, y, z, "air"); for (int x = -11; x <= 11; x++) for (int z = -15; z <= 0; z++) p.set(x, 0, z, "packed_ice"); for (int z = -11; z <= 11; z++) for (int x = -1; x <= 1; x++) { p.set(x, 0, z, "snow_block"); p.set(x, 1, z, z < 0 ? "red_carpet" : "air"); }
        // 门楼：拱门宽五格，雪砖包边
        for (int x = -7; x <= 7; x++) for (int y = 1; y <= 9; y++) { double d = y <= 4 ? Math.abs(x) : Math.hypot(x, y - 4); if (d <= 2.4) continue; for (int z = -1; z <= 0; z++) p.set(x, y, z, d <= 3.6 ? "snow_block" : y == 8 ? "blue_ice" : "packed_ice"); } for (int x = -6; x <= 6; x += 2) p.set(x, 10, 0, "snow_block"); for (int s = -1; s <= 1; s += 2) for (int y = 3; y <= 5; y++) { p.set(5 * s, y, 0, "light_blue_stained_glass"); p.set(5 * s, y, -1, "sea_lantern"); }
        // 侧墙、后墙与四角圆塔
        for (int s = -1; s <= 1; s += 2) { for (int z = -13; z <= -2; z++) for (int y = 1; y <= 6; y++) p.set(9 * s, y, z, y == 6 ? "blue_ice" : (z == -4 || z == -7 || z == -10) && (y == 3 || y == 4) ? "light_blue_stained_glass" : "packed_ice"); for (int z = -11; z <= -3; z += 2) p.set(9 * s, 7, z, "snow_block"); for (int x = 6; x <= 8; x++) for (int y = 1; y <= 7; y++) p.set(x * s, y, -14, y == 6 ? "blue_ice" : y == 7 && x != 7 ? "air" : "packed_ice"); tower(p, 9 * s, -1, 3.1, 1, 12, 7); tower(p, 9 * s, -13, 2.6, 1, 10, 6); }
        // 冰座厅：正面大拱门，屋顶之上立主塔
        for (int x = -5; x <= 5; x++) for (int z = -15; z <= -8; z++) for (int y = 1; y <= 10; y++) { boolean front = z == -8, wall = Math.abs(x) == 5 || z == -15 || front || y == 10; double d = y <= 5 ? Math.abs(x) : Math.hypot(x, y - 5); if (!wall || front && d <= 3.4) continue; p.set(x, y, z, front && d <= 4.6 || front && Math.abs(x) == 5 ? "snow_block" : z == -15 && Math.abs(x) < 5 && y < 10 ? "blue_ice" : "packed_ice"); }
        for (int x = -5; x <= 5; x++) for (int z = -15; z <= -8; z++) if ((Math.abs(x) == 5 || z == -8 || z == -15) && (x + z & 1) != 0) p.set(x, 11, z, "snow_block"); tower(p, 0, -12, 3.4, 11, 18, 8);
        String[] f = {"...#...", ".#.#.#.", "..###..", "#######", "..###..", ".#.#.#.", "...#..."}; for (int r = 0; r < 7; r++) for (int c = 0; c < 7; c++) if (f[r].charAt(c) == '#') p.set(c - 3, 9 - r, -15, "sea_lantern");
        // 两级台基上的冰座：红毯顺台阶铺到座前，红座面配金扶手，左右各一根灯柱
        for (int x = -3; x <= 3; x++) { p.set(x, 1, -11, (Math.abs(x) <= 1 ? "red_wool" : "smooth_quartz") + "_stairs[facing=north]"); for (int z = -14; z <= -12; z++) p.set(x, 1, z, "snow_block"); } for (int x = -1; x <= 1; x++) { p.set(x, 2, -12, "red_carpet"); p.set(x, 2, -13, "red_wool_stairs[facing=north]"); p.set(x, 2, -14, "snow_block"); } p.set(0, 3, -14, "red_wool_stairs[facing=north]"); for (int s = -1; s <= 1; s += 2) { p.set(s, 3, -14, "gold_block"); p.set(3 * s, 2, -14, "blue_ice"); p.set(3 * s, 3, -14, "blue_ice"); p.set(3 * s, 4, -14, "lantern"); for (int z : new int[]{-3, -6}) lamp(p, 5 * s, z); for (int z : new int[]{3, 7}) lamp(p, 3 * s, z); }
        Meta.add("view", "冰雪城堡", p.wx(0, 3) + .5, 63, p.wz(0, 3) + .5, 0, "沙滩外冰面上的城堡，内有冰座");
    }
    /** 冰灯柱。 */
    static void lamp(Pen p, int x, int z) { p.set(x, 1, z, "packed_ice"); p.set(x, 2, z, "blue_ice"); p.set(x, 3, z, "lantern"); }
    /** 实心圆塔：自 y0 起、顶高 h，每五格一圈蓝冰，雪砖城垛，尖顶高 cone 格；塔身四面各有一扇亮窗。 */
    static void tower(Pen p, int cx, int cz, double r, int y0, int h, int cone) {
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double d = Math.hypot(x, z); if (d <= r) for (int y = y0; y <= h; y++) p.set(cx + x, y, cz + z, y % 5 == 0 ? "blue_ice" : "packed_ice"); if (d <= r + .9 && d > r - .4) { p.set(cx + x, h, cz + z, "snow_block"); if ((x + z & 1) == 0) p.set(cx + x, h + 1, cz + z, "snow_block"); } for (int i = 0; i < cone; i++) if (d <= (r - .3) * (1 - i / (double) cone)) p.set(cx + x, h + 1 + i, cz + z, "blue_ice"); } p.set(cx, h + cone + 1, cz, "sea_lantern"); p.set(cx, h + cone + 2, cz, "end_rod"); for (int[] q : new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}}) for (int y = h - 4; y <= h - 3; y++) p.set(cx + q[0] * (int) r, y, cz + q[1] * (int) r, "ochre_froglight");
    }
    /** 雪屋：一左一右立在通往城堡的岸边，雪砖穹顶前伸出低矮的门廊，廊口玻璃窗里亮着灯；tree 为真时屋内是圣诞树与礼物，否则是壁炉与一对座椅。只供观赏。 */
    static void igloo(Pen p, boolean tree) {
        for (int x = -5; x <= 5; x++) for (int z = -9; z <= 2; z++) { if (Math.hypot(x, z + 4) > 5.4 && (Math.abs(x) > 3 || z < -2)) continue; for (int y = 1; y <= 6; y++) p.set(x, y, z, "air"); p.set(x, 0, z, "snow_block"); } for (int x = -5; x <= 5; x++) for (int z = -9; z <= 1; z++) for (int y = 1; y <= 5; y++) { double r = Math.sqrt(x * x + (z + 4) * (z + 4) + (y - .6) * (y - .6)); if (r <= 4.6 && r > 3.5) p.set(x, y, z, y == 1 ? "packed_ice" : "snow_block"); }
        for (int z = -1; z <= 1; z++) for (int x = -2; x <= 2; x++) for (int y = 1; y <= 3; y++) { boolean in = Math.abs(x) <= 1 && y <= 2; if (Math.abs(x) == 2 && y == 3) continue; p.set(x, y, z, !in ? "snow_block" : z == 0 ? "glass" : "air"); } p.set(0, 4, -4, "ochre_froglight"); for (int x = -1; x <= 1; x++) for (int z = -5; z <= -2; z++) p.set(x, 1, z, "red_carpet");
        if (tree) { for (int[] q : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) p.set(q[0], 1, -5 + q[1], "spruce_leaves"); p.set(0, 2, -5, "spruce_leaves"); p.set(0, 3, -5, "ochre_froglight"); for (int s = -1; s <= 1; s += 2) { p.set(2 * s, 1, -4, s < 0 ? "red_wool" : "green_wool"); p.set(2 * s, 2, -4, "white_carpet"); } }
        else { p.fill(-1, 1, -7, 1, 2, -7, "bricks"); p.set(0, 1, -7, "campfire[lit=true]"); for (int s = -1; s <= 1; s += 2) p.set(2 * s, 1, -5, "spruce_stairs[facing=" + (s < 0 ? "west" : "east") + "]"); }
    }

    // ---------- 冰山 ----------
    static void icebergs() { for (int[] b : new int[][]{{-300, -70, 13, 15}, {315, 40, 14, 17}, {262, -215, 12, 13}, {-285, 262, 13, 14}, {40, 318, 15, 16}, {338, 238, 12, 13}, {-338, 110, 12, 12}, {168, 322, 11, 11}, {-130, 338, 13, 13}, {330, -110, 11, 12}, {250, 60, 9, 9}, {-60, 215, 8, 8}, {30, 222, 7, 6}, {150, 235, 9, 9}}) berg(b[0], b[1], b[2], b[3]); }
    static void berg(int cx, int cz, int R, int H) {
        for (int x = -R - 3; x <= R + 3; x++) for (int z = -R - 3; z <= R + 3; z++) if (!G.in(cx + x, 62, cz + z) || !water(cx + x, cz + z)) return; double ta = G.rnd(cx, 1, cz, 563) * 6.28; for (int x = -R - 3; x <= R + 3; x++) for (int z = -R - 3; z <= R + 3; z++) { int X = cx + x, Z = cz + z; double d = Math.hypot(x, z) / R + .28 * G.noise(X * .11, Z * .11, 564); if (d > 1) continue; double tilt = (x * Math.cos(ta) + z * Math.sin(ta)) / R, ridge = 1 - Math.abs(G.noise(X * .09, Z * .09, 565)) * 1.5; int h = (int) Math.round(H * Math.pow(1 - d, .62) * (.62 + .45 * ridge + .35 * tilt)), k = (int) Math.round(10 * Math.pow(1 - d, .5)); for (int y = Math.max(47, 62 - k); y <= 62 + h; y++) { if (y < 62 && solidFloor(X, y, Z)) continue; double n = G.noise(X * .13, y * .3, Z * .13, 566); put(X, y, Z, y == 62 + h && h > 1 ? "snow_block" : n > .3 ? "blue_ice" : "packed_ice"); } if (h > 0) put(X, 63 + h, Z, "snow[layers=" + (1 + G.hash(X, 2, Z, 567) % 3) + "]"); }
    }
    static boolean solidFloor(int x, int y, int z) { return g.get(x, y, z).isSolidRender(); }

    // ---------- 瀑布冰挂 ----------
    /** 瀑布两侧的冰挂：从崖顶与每道石台的边沿垂下，长短错落，越靠近水帘越密；让开水流、跑酷路线与牌面。 */
    static void falls() {
        Set<Long> lane = lane(); for (int x = -124; x <= -84; x++) { if (x >= -110 && x <= -104) continue; double d = x < -107 ? -111 - x : x + 103;
            for (int z = -186; z <= -160; z++) { int top = g.hi(x, z); if (g.get(x, top, z).is(Blocks.SNOW)) top--; int drop = top - g.hi(x, z + 1); if (top < 84 || drop < 5 || !solidFloor(x, top, z) || G.noise(x * .5, z * .5, 568) < d * .03 - .35) continue;
                double len = Math.min(26, drop * (.3 + .6 * G.rnd(x, 1, z, 569))); for (int y = top; y > top - len && free(x, y, z + 1) && !lane.contains(G.pack(x, y, z + 1)) && !WinterGuide.sight(x, y, z + 1); y--) put(x, y, z + 1, G.rnd(x, Math.floorDiv(y, 5), z, 570) < .3 ? "blue_ice" : "packed_ice"); } }
    }
    static boolean free(int x, int y, int z) { BlockState b = g.get(x, y, z); return b.isAir() || b.is(Blocks.SNOW) || b.is(Blocks.VINE); }
    /** 跑酷落脚点与相邻两点之间的起跳空间。 */
    static Set<Long> lane() {
        Set<Long> s = new HashSet<>(); Parkour.Step p = null; for (Parkour.Step q : Parkour.ST) { box(s, q.x1(), q.x2(), q.z1(), q.z2(), q.y(), q.y()); if (p != null) for (int k = 1; k < 8; k++) { int x = (int) Math.round((p.x1() + p.x2() + (q.x1() + q.x2() - p.x1() - p.x2()) * k / 8.0) / 2), z = (int) Math.round((p.z1() + p.z2() + (q.z1() + q.z2() - p.z1() - p.z2()) * k / 8.0) / 2); box(s, x, x, z, z, Math.min(p.y(), q.y()), Math.max(p.y(), q.y())); } p = q; } return s;
    }
    static void box(Set<Long> s, int x1, int x2, int z1, int z2, int y1, int y2) { for (int x = x1 - 2; x <= x2 + 2; x++) for (int z = z1 - 2; z <= z2 + 2; z++) for (int y = y1; y <= y2 + 5; y++) s.add(G.pack(x, y, z)); }
}
