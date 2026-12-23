package mod;

import lobby.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.phys.AABB;
import java.util.*;

/** 瀑布跑酷：潭边营地起步，树桩 → 潭心石柱 → 西崖栈板与古树台 → 缆木吊台 → 东崖石棱 → 气泡井升至瀑布之巅；另设登山步道供返回。 */
public final class Parkour {
    static G g; static Pen w;
    /** 落脚点：方块范围与顶层高度；kind 见 build；check 为检查点序号（0 普通，-1 起点，9 终点）。 */
    record Step(int x1, int z1, int x2, int z2, int y, char kind, int check) {}
    static final List<Step> ST = new ArrayList<>();
    static void st(int x, int z, int n, int y, char kind, int check) { ST.add(new Step(x, z, x + n - 1, z + n - 1, y, kind, check)); }

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); ST.clear(); camp(); top(); route();
        for (Step s : ST) { clear(s); switch (s.kind) { case 's' -> stump(s); case 'r' -> rock(s); case 'p' -> plank(s); case 'h' -> hang(s); case 't' -> tree(s); case 'b' -> { } default -> { } } mark(s); if (s.check > 0 && s.check < 9) check(s); }
        beam(); ladder(); lift(); trails();
        Meta.add("game", "瀑布跑酷起点", -86.5, 81, -151.5, 135, "25 跳、5 个检查点、终点瀑布之巅"); Meta.add("view", "瀑布之巅", -97.5, 124, -191.5, -30, "跑酷终点，可沿登山步道步行返回");
    }
    static void route() {
        ST.add(new Step(-88, -153, -86, -151, 80, 'b', -1));
        st(-92, -155, 2, 81, 's', 0); st(-95, -159, 2, 82, 's', 0); st(-93, -163, 2, 83, 's', 0); st(-97, -166, 2, 84, 's', 0); st(-96, -170, 2, 85, 's', 0); st(-101, -173, 3, 86, 'r', 1);
        st(-106, -171, 3, 87, 'r', 0); st(-111, -169, 2, 87, 'r', 0); st(-115, -172, 2, 88, 'r', 0); st(-117, -168, 2, 89, 'r', 0); st(-122, -170, 3, 90, 'r', 2);
        ST.add(new Step(-125, -170, -123, -168, 95, 'b', 0));
        st(-123, -165, 2, 96, 'p', 0); st(-121, -161, 2, 97, 'p', 0); st(-124, -157, 3, 98, 't', 3);
        st(-118, -157, 2, 98, 'h', 0); st(-114, -159, 2, 99, 'h', 0); st(-109, -160, 2, 99, 'h', 0); st(-105, -162, 2, 100, 'h', 0); st(-101, -163, 2, 101, 'h', 0); st(-97, -166, 2, 102, 'h', 0); st(-93, -170, 3, 103, 'r', 4);
        st(-92, -174, 2, 104, 'r', 0); st(-96, -177, 2, 105, 'r', 0); st(-96, -181, 2, 106, 'r', 0); st(-101, -184, 3, 107, 'r', 5);
    }
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static boolean solid(int x, int y, int z) { return !g.air(x, y, z) && !G.name(g.get(x, y, z)).equals("water") && !Trail.soft(g, x, y, z); }

    // ---------- 落脚点 ----------
    static void clear(Step s) { for (int x = s.x1 - 1; x <= s.x2 + 1; x++) for (int z = s.z1 - 1; z <= s.z2 + 1; z++) for (int y = s.y + 1; y <= s.y + 5; y++) if (!g.air(x, y, z) && !G.name(g.get(x, y, z)).equals("water") && (s.kind != 'b')) put(x, y, z, "air"); }
    static void mark(Step s) { for (int x = s.x1 - 5; x <= s.x2 + 5; x++) for (int z = s.z1 - 5; z <= s.z2 + 5; z++) g.mark(x, z, G.KEEP); }
    static final String ROCK = "~stone*4|andesite*3|tuff|mossy_cobblestone*2|cobblestone", MOSS = "~moss_block*4|mossy_cobblestone*2|mossy_stone_bricks";
    /** 树桩：2×2 原木直插水底。 */
    static void stump(Step s) { for (int x = s.x1; x <= s.x2; x++) for (int z = s.z1; z <= s.z2; z++) { put(x, s.y, z, "spruce_log[axis=y]"); for (int y = s.y - 1; y > s.y - 24 && !solid(x, y, z); y--) put(x, y, z, "spruce_wood"); } int k = (s.x1 & 1) == 0 ? s.x1 - 1 : s.x2 + 1; if (g.air(k, s.y - 1, s.z1)) put(k, s.y - 1, s.z1, "spruce_wood"); if (g.air(k, s.y, s.z1)) put(k, s.y, s.z1, "brown_mushroom_block"); }
    /** 石柱：自落脚面向下，断面随噪声胀缩，直到触及地面。 */
    static void rock(Step s) {
        double cx = (s.x1 + s.x2 + 1) / 2.0, cz = (s.z1 + s.z2 + 1) / 2.0, r0 = (s.x2 - s.x1 + 1) / 2.0; for (int x = s.x1; x <= s.x2; x++) for (int z = s.z1; z <= s.z2; z++) put(x, s.y, z, MOSS);
        for (int k = 1; k < 30; k++) { int y = s.y - k, open = 0; double r = r0 + (k < 3 ? .35 : k < 9 ? .75 - k * .13 : -.45 + (k - 9) * .09) + G.noise(cx * .7, y * .35, 31) * .7; r = Math.max(1.0, r); for (int x = (int) (cx - r - 2); x <= cx + r + 2; x++) for (int z = (int) (cz - r - 2); z <= cz + r + 2; z++) { double d = Math.hypot(x + .5 - cx, z + .5 - cz) + G.noise(x * .5, y * .4, z * .5, 32) * .5; if (d > r + .1 || solid(x, y, z)) continue; put(x, y, z, ROCK); open++; } if (open == 0) break; }
        for (int i = 0; i < 4; i++) { int x = i < 2 ? (i == 0 ? s.x1 - 1 : s.x2 + 1) : s.x1, z = i < 2 ? s.z2 : (i == 2 ? s.z1 - 1 : s.z2 + 1); if (g.air(x, s.y - 2, z) && solid(x, s.y - 1, z) && G.rnd(x, 3, z, 33) < .6) { put(x, s.y - 2, z, "cave_vines_plant[berries=true]"); if (g.air(x, s.y - 3, z)) put(x, s.y - 3, z, "cave_vines[berries=true]"); else put(x, s.y - 2, z, "cave_vines[berries=true]"); } }
    }
    /** 崖壁挑出的栈板：两根横梁入崖，下设斜撑。 */
    static void plank(Step s) { for (int x = s.x1; x <= s.x2; x++) for (int z = s.z1; z <= s.z2; z++) put(x, s.y, z, "spruce_planks"); for (int z = s.z1; z <= s.z2; z++) for (int x = s.x2; x > s.x1 - 14 && !solid(x, s.y - 1, z); x--) put(x, s.y - 1, z, "stripped_spruce_log[axis=x]"); for (int i = 0; i < 8; i++) { int x = s.x1 - 1 - i, y = s.y - 2 - i; if (solid(x, y, s.z1)) break; put(x, y, s.z1, "spruce_fence"); if (!solid(x - 1, y, s.z1)) put(x - 1, y, s.z1, "spruce_fence"); } put(s.x2 + 1, s.y - 1, s.z2, "spruce_fence"); put(s.x2 + 1, s.y, s.z2, "spruce_fence"); put(s.x2 + 1, s.y + 1, s.z2, "lantern"); }
    /** 吊台：木板与吊链。 */
    static void hang(Step s) { for (int x = s.x1; x <= s.x2; x++) for (int z = s.z1; z <= s.z2; z++) put(x, s.y, z, "spruce_planks"); for (int x = s.x1; x <= s.x2; x++) put(x, s.y, s.z1 - 1, "stripped_spruce_log[axis=x]"); for (int y = s.y + 1; y < BEAM; y++) put(s.x1, y, s.z1 - 1, "iron_chain"); put(s.x2, s.y - 1, s.z2, "lantern[hanging=true]"); }
    static final int BEAM = 109;
    static void beam() { List<int[]> l = new ArrayList<>(); l.add(new int[]{-125, -158}); for (Step s : ST) if (s.kind == 'h') l.add(new int[]{s.x1, s.z1 - 1}); l.add(new int[]{-90, -170}); l.add(new int[]{-82, -172}); for (int i = 0; i + 1 < l.size(); i++) { int[] a = l.get(i), b = l.get(i + 1); int n = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])); for (int k = 0; k <= n; k++) { int x = (int) Math.round(a[0] + (b[0] - a[0]) * (double) k / n), z = (int) Math.round(a[1] + (b[1] - a[1]) * (double) k / n); if (!solid(x, BEAM, z)) put(x, BEAM, z, "spruce_wood"); if (g.air(x, BEAM + 1, z) && G.rnd(x, 7, z, 34) < .35) put(x, BEAM + 1, z, "moss_carpet"); if (g.air(x, BEAM - 1, z) && G.rnd(x, 8, z, 34) < .3) put(x, BEAM - 1, z, "hanging_roots"); } } }
    /** 古树平台：巨杉环台。 */
    static void tree(Step s) {
        int cx = -126, cz = -157, gy = g.hi(cx, cz); for (int y = gy - 2; y <= 121; y++) { double r = y < gy + 5 ? 2.3 - (y - gy) * .12 : y < 112 ? 1.5 : 1; for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (Math.hypot(dx, dz) <= r) put(cx + dx, y, cz + dz, "spruce_wood"); }
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) { int x = cx + dx, z = cz + dz; double r = Math.hypot(dx, dz); if (r > 4.2 || solid(x, s.y, z)) continue; put(x, s.y, z, "spruce_planks"); if (r > 3.4 && !(x >= s.x1 && x <= s.x2 && z >= s.z1 && z <= s.z2)) put(x, s.y + 1, z, "spruce_fence"); for (int y = s.y + 2; y < s.y + 6; y++) if (!solid(x, y, z)) put(x, y, z, "air"); } for (int x = s.x1; x <= s.x2; x++) for (int z = s.z1; z <= s.z2; z++) put(x, s.y, z, "spruce_planks");
        for (int k = 0; k < 4; k++) { int dx = new int[]{3, -3, 0, 0}[k], dz = new int[]{0, 0, 3, -3}[k]; for (int i = 1; i <= 2; i++) put(cx + dx * i / 2 + 0, s.y - 3 + i, cz + dz * i / 2, "spruce_wood"); }
        Mix lv = Mix.of("spruce_leaves*6|dark_oak_leaves"); int[][] b = {{0, 104, 0, 5}, {4, 106, 2, 3}, {-4, 107, -1, 3}, {1, 108, -4, 3}, {-1, 109, 4, 3}, {0, 112, 0, 4}, {2, 115, 1, 3}, {-1, 118, 0, 3}, {0, 121, 0, 2}}; for (int[] q : b) if (q[1] > 104) Flora.bush(g, cx + q[0], q[1], cz + q[2], q[3], lv); put(cx + 2, s.y + 3, cz + 0, "air"); }
    static void check(Step s) { int cx = (s.x1 + s.x2) / 2, cz = (s.z1 + s.z2) / 2; put(cx, s.y, cz, "polished_andesite"); put(cx, s.y + 1, cz, "heavy_weighted_pressure_plate"); int[][] sg = {{s.x2, s.z1}, {s.x1, s.z1}, {s.x1, s.z2}, {s.x2, s.z1}, {s.x2, s.z1}}; int[] q = sg[s.check - 1]; put(q[0], s.y + 1, q[1], "spruce_fence"); put(q[0], s.y + 2, q[1], "lantern"); int sx = q[0] == s.x1 ? s.x2 : s.x1; String[] f = {"south", "east", "east", "west", "south"}; Txt.stand(w, sx, s.y + 1, q[1], f[s.check - 1], "spruce", "yellow", true, "", "检查点 " + s.check, s.check == 5 ? "跳入气泡井登顶" : ""); double[] yaw = {90, 90, -90, 180, 180}; Meta.add("check", "跑酷检查点 " + s.check, cx + .5, s.y + 1, cz + .5, yaw[s.check - 1], "铁质压力板"); }

    // ---------- 藤梯与气泡井 ----------
    static void ladder() { for (int x = -127; x <= -123; x++) for (int z = -170; z <= -168; z++) { put(x, 95, z, MOSS); for (int y = 94; y > 76; y--) if (!solid(x, y, z) && !(x > -123)) put(x, y, z, ROCK); for (int y = 96; y <= 100; y++) if (x > -126 || !solid(x, y, z)) put(x, y, z, "air"); } for (int y = 91; y <= 95; y++) { put(-122, y, -169, "ladder[facing=east]"); for (int z = -170; z <= -168; z += 2) put(-123, y, z, y == 95 ? MOSS : ROCK); } put(-125, 96, -170, "spruce_fence"); put(-125, 97, -170, "lantern"); }
    static void lift() {
        int x = -100, z = -186, b = 105, y1 = 122; for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 1; dz++) for (int y = b - 1; y <= y1; y++) { boolean core = dx == 0 && dz == 0, basin = dz == 1 && Math.abs(dx) <= 1 && y >= b + 1 && y <= b + 2; int xx = x + dx, zz = z + dz; if (core) { put(xx, y, zz, y < b ? "stone" : y == b ? "soul_sand" : "bubble_column[drag=false]"); continue; } if (basin) { put(xx, y, zz, "water"); continue; } if (dz == 1 && y > b + 2) { if (y <= b + 7) put(xx, y, zz, "air"); continue; } boolean ring = Math.abs(dx) <= 1 && Math.abs(dz) <= 1; if (!ring && y > 106 && !solid(xx, y, zz)) continue; put(xx, y, zz, ring && dz == 0 && dx != 0 && y > 108 && y < y1 ? y % 5 == 0 ? "waxed_cut_copper" : "glass" : ring && dz == -1 ? ROCK : solid(xx, y, zz) ? ROCK : ROCK); }
        for (int y = b + 3; y < y1; y++) put(x, y, z + 1, y % 5 == 0 ? "waxed_cut_copper" : "glass"); for (int dx = -1; dx <= 1; dx += 2) for (int y = b + 3; y <= b + 7; y++) put(x + dx, y, z + 1, "air"); put(x, b, z + 1, "stone"); put(x - 1, b, z + 1, "sea_lantern"); put(x + 1, b, z + 1, "sea_lantern"); put(x, y1, z + 1, "waxed_cut_copper");
    }

    // ---------- 营地、山顶与步道 ----------
    static void camp() {
        int cx = -83, cz = -149; for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) { int x = cx + dx, z = cz + dz; double r = Math.hypot(dx, dz * 1.1) + G.noise(x * .3, z * .3, 35) * .8; boolean st = x <= -86 && x >= -88 && z >= -153 && z <= -151; if (r > 6.2 && !st) continue; int hy = g.hi(x, z); for (int y = hy; y < 80; y++) put(x, y, z, "stone*3|andesite|mossy_cobblestone"); for (int y = 81; y <= Math.max(g.top(x, z), 86); y++) if (!g.air(x, y, z)) put(x, y, z, "air"); put(x, 80, z, st ? "smooth_stone" : r > 5.2 ? "~mossy_cobblestone*2|cobblestone|stone" : "~packed_mud*4|coarse_dirt*2|gravel|mud_bricks"); g.h[G.col(x, z)] = 80; g.mark(x, z, G.KEEP); }
        put(-87, 80, -152, "polished_andesite"); put(-87, 81, -152, "light_weighted_pressure_plate");
        // 起点门架与说明牌
        for (int s = 0; s < 2; s++) { int x = s == 0 ? -88 : -85, z = s == 0 ? -150 : -153; for (int y = 81; y <= 84; y++) put(x, y, z, "spruce_log[axis=y]"); put(x, 85, z, "lantern"); } for (int i = 1; i <= 2; i++) put(-88 + i, 84, -150 - i, "stripped_spruce_wood"); put(-87, 84, -150, "stripped_spruce_wood"); put(-86, 84, -151, "stripped_spruce_wood"); put(-85, 84, -152, "stripped_spruce_wood"); Txt.hang(w, -86, 83, -151, "east", "spruce", "yellow", true, "瀑布跑酷", "起点");
        for (int i = 0; i < 4; i++) for (int y = 81; y <= 83; y++) put(-81 + i, y, -154, i == 0 || i == 3 ? "stripped_dark_oak_log[axis=y]" : "spruce_planks"); for (int i = 0; i < 4; i++) put(-81 + i, 84, -154, "dark_oak_slab"); Txt.wall(w, -80, 82, -153, "south", "spruce", "black", true, "瀑布跑酷", "25 跳·5 检查点", "终点 瀑布之巅"); Txt.wall(w, -79, 82, -153, "south", "spruce", "black", true, "失足落水", "向东游回岸边", "沿岸即回营地"); put(-81, 85, -154, "lantern"); put(-78, 85, -154, "lantern");
        put(-82, 81, -148, "campfire[lit=true]"); Kit.bench(w, -84, 81, -145, 3, "north", "spruce"); Kit.bench(w, -79, 81, -150, 3, "west", "spruce"); put(-85, 81, -146, "barrel[facing=up]"); put(-85, 82, -146, "lantern");
    }
    static void top() {
        int Y = 123; for (int x = -103; x <= -93; x++) for (int z = -196; z <= -187; z++) { double r = Math.hypot((x + 98) / 5.4, (z + 191.5) / 4.8) + G.noise(x * .4, z * .4, 36) * .1; if (r > 1 || (g.occ(x, z) & G.WATER) != 0) continue; for (int y = g.hi(x, z); y < Y; y++) if (!solid(x, y, z)) put(x, y, z, ROCK); for (int y = Y + 1; y <= Math.max(g.top(x, z), Y + 6); y++) if (!g.air(x, y, z)) put(x, y, z, "air"); put(x, Y, z, r > .82 ? "~stone_bricks*2|mossy_stone_bricks|cobblestone" : (x + z) % 2 == 0 ? "stripped_spruce_wood" : "spruce_planks"); g.h[G.col(x, z)] = Y; g.mark(x, z, G.KEEP); }
        for (int x = -103; x <= -93; x++) for (int z = -196; z <= -187; z++) { if (g.hi(x, z) != Y || (g.occ(x, z) & G.KEEP) == 0) continue; boolean edge = false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g.hi(x + d[0], z + d[1]) < Y - 2 || (g.occ(x + d[0], z + d[1]) & G.WATER) != 0) edge = true; if (edge && !(x >= -101 && x <= -99 && z >= -188)) { put(x, Y + 1, z, "spruce_fence"); if (Math.floorMod(x * 3 + z, 4) == 0) put(x, Y + 2, z, "lantern"); } }
        put(-98, Y, -191, "gold_block"); put(-98, Y + 1, -191, "light_weighted_pressure_plate"); Txt.stand(w, -100, Y + 1, -193, "south", "spruce", "yellow", true, "瀑布之巅", "恭喜登顶", "下山步道在东侧"); Kit.bench(w, -98, Y + 1, -194, 3, "south", "spruce"); for (int y = 1; y <= 7; y++) put(-102, Y + y, -193, y == 7 ? "gold_block" : "spruce_fence"); for (int i = 0; i < 3; i++) for (int k = 0; k < 2; k++) put(-101 + i, Y + 6 - k, -193, k == 0 ? "light_blue_wool" : "white_wool");
    }
    static void trails() {
        Spline a = Trail.graded(g, .46, new double[][]{{-60.5, -136, 90}, {-67, -142, 0}, {-73, -146, 0}, {-77.5, -148.5, 80}}); Trail.lay(g, 3.4, Trail.WILD, null, a); Trail.lamps(g, a, 3, 9, 2);
        Spline b = Trail.graded(g, .47, new double[][]{{-94, -191.5, 123}, {-88, -191, 0}, {-82, -186, 0}, {-79, -179, 0}, {-75, -172, 0}, {-69, -168, 0}, {-61, -166, 0}, {-52, -163, 0}, {-49, -157, 0}, {-55, -152, 0}, {-63, -149, 0}, {-64, -144, 0}, {-58, -141.6, 91}}); Trail.lay(g, 3.2, Trail.WILD, null, b); Trail.lamps(g, b, 3, 12, 2);
        for (int[] c : new int[][]{{-59, -137}, {-60, -136}}) for (int y = g.hi(c[0], c[1]) + 1; y <= 94; y++) put(c[0], y, c[1], "air"); // 与后山花园径相接的路口敞开
        Txt.stand(w, -61, g.hi(-61, -139) + 1, -139, "east", "spruce", "black", true, "↙ 瀑布跑酷", "↗ 登山步道", "通往瀑布之巅");
    }

    // ---------- 跳跃校验 ----------
    static boolean hit(double x, double y, double z) { for (int a = (int) Math.floor(x - .3); a <= Math.floor(x + .3); a++) for (int c = (int) Math.floor(z - .3); c <= Math.floor(z + .3); c++) for (int b = (int) Math.floor(y) - 1; b <= Math.floor(y + 1.8); b++) { if (!G.in(a, b, c)) continue; for (AABB q : g.get(a, b, c).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) if (a + q.maxX > x - .3 + 1e-7 && a + q.minX < x + .3 - 1e-7 && b + q.maxY > y + 1e-7 && b + q.minY < y + 1.8 - 1e-7 && c + q.maxZ > z - .3 + 1e-7 && c + q.minZ < z + .3 - 1e-7) return true; } return false; }
    /** 按原版运动参数逐刻模拟疾跑跳：v 为起跳水平速度（含疾跑加成），返回是否落在目标上。 */
    static boolean jump(double x, double y, double z, double dx, double dz, double v, Step to) { double vy = .42; for (int t = 0; t < 40; t++) { double nx = x + dx * v, nz = z + dz * v, ny = y + vy; if (hit(nx, y, nz)) return false; x = nx; z = nz; if (vy <= 0 && hit(x, ny, z)) { return Math.abs(Math.ceil(ny - 1e-6) - (to.y + 1)) < .01 && x > to.x1 - .3 && x < to.x2 + 1.3 && z > to.z1 - .3 && z < to.z2 + 1.3; } if (hit(x, ny, z)) return false; y = ny; vy = (vy - .08) * .98; v = v * .91 + .0255; if (y < to.y - 3) return false; } return false; }
    public static void verify(G gg) {
        g = gg; if (ST.isEmpty()) route(); int bad = 0, n = 0; StringBuilder b = new StringBuilder(); for (int i = 0; i + 1 < ST.size(); i++) { Step a = ST.get(i), c = ST.get(i + 1); if (c.y - a.y > 1) continue; n++; double gx = Math.max(0, Math.max(c.x1 - a.x2 - 1, a.x1 - c.x2 - 1)), gz = Math.max(0, Math.max(c.z1 - a.z2 - 1, a.z1 - c.z2 - 1)); double best = 9; double tx = (c.x1 + c.x2 + 1) / 2.0, tz = (c.z1 + c.z2 + 1) / 2.0; for (int ox = 0; ox <= 4; ox++) for (int oz = 0; oz <= 4; oz++) { double sx = a.x1 - .2 + (a.x2 - a.x1 + 1.4) * ox / 4, sz = a.z1 - .2 + (a.z2 - a.z1 + 1.4) * oz / 4; if (hit(sx, a.y + 1, sz)) continue; double l = Math.hypot(tx - sx, tz - sz); for (double v = .14; v <= .37 && v < best; v += .02) if (jump(sx, a.y + 1, sz, (tx - sx) / l, (tz - sz) / l, v, c)) { best = v; break; } } if (best > 1) { bad++; b.append(String.format("%n    第 %d 跳 (%d,%d,%d)→(%d,%d,%d) 间距 %.1f 升 %d：无法完成", n, a.x1, a.y, a.z1, c.x1, c.y, c.z1, Math.hypot(gx, gz), c.y - a.y)); } else b.append(String.format(" %d:%.1f/%.2f", n, Math.hypot(gx, gz), best)); }
        System.err.println("  跑酷 " + n + " 跳，无法完成 " + bad + "；序号:间距/所需起跳速度（疾跑起跳约 0.36）" + b);
    }
}
