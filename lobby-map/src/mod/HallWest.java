package mod;

import lobby.*;

/** 主楼西翼：首层整层为海岛沙盘，从中庭展窗与外窗观看；二层环廊隔着玻璃护栏俯瞰全岛。坐标同 Hall，画笔已沿中轴镜像，x 向西为正。 */
final class HallWest {
    static final int F2 = HallIn.F2, CX = 33, CZ = -25; static final String W = Hall.W, TR = Hall.TR, TC = Hall.TC;
    /** 二层楼板的洞口。 */
    static boolean hole(int x, int z) { return x >= 23 && x <= 43 && z >= -34 && z <= -16; }

    static void build(Pen q) { basin(q); gallery(q); doors(q); HallIn.spiral(q); stairwell(q); seats(q); names(q); }

    /** 首层：外圈石沿，内为海面；岛屿由 Model 在全图完成后放入。 */
    static void basin(Pen q) {
        q.fill(18, 1, -39, 18, F2 - 1, -11, W); q.fill(19, 0, -39, 47, 0, -11, "smooth_stone"); q.clear(19, 1, -39, 47, F2 - 1, -11);
        for (int x = 19; x <= 47; x++) for (int z = -39; z <= -11; z++) { boolean e = x == 19 || x == 47 || z == -39 || z == -11; q.set(x, 0, z, e ? W : "light_blue_concrete"); q.set(x, 1, z, e ? W : "water"); if (!e && Math.floorMod(x - 21, 4) == 0 && Math.floorMod(z + 25, 4) == 0) q.set(x, F2 + (hole(x, z) ? 0 : -1), z, "light[level=15]"); }
    }
    /** 二层：木地板环廊，临沙盘一圈为玻璃楼板与玻璃护栏，低头也能看见岛；灯带藏在楼板下沿。护栏上方有不可见屏障，人翻不进沙盘。 */
    static void gallery(Pen q) {
        q.fill(18, Hall.EAVE - 1, -39, 47, Hall.EAVE - 1, -11, W); for (int y = Hall.EAVE; y < Hall.EAVE + 9; y++) q.clear(CX - 4, y, CZ - 4, CX + 4, y, CZ + 4);
        for (int x = 18; x <= 47; x++) for (int z = -39; z <= -11; z++) { boolean rim = !hole(x, z) && x >= 22 && x <= 44 && z >= -35 && z <= -15; int k = x == 22 || x == 44 ? z + 25 : x - CX;
            if (rim) { boolean corner = (x == 22 || x == 44) && (z == -35 || z == -15); int dx = x == 22 ? -1 : x == 44 ? 1 : 0, dz = z == -35 ? -1 : z == -15 ? 1 : 0; q.set(x, F2, z, corner ? W : "glass"); q.set(x + dx, F2 - 1, z + dz, Math.floorMod(k, 4) == 2 && !corner ? "ochre_froglight" : TR); if (corner) { q.set(x + dx, F2 - 1, z, TR); q.set(x, F2 - 1, z + dz, TR); } q.set(x, F2 + 1, z, "glass_pane"); q.set(x, F2 + 2, z, "barrier"); q.set(x, F2 + 3, z, "barrier"); }
            else if (!hole(x, z)) q.set(x, F2, z, "birch_planks");
            if (Math.abs(x - CX) <= 4 && Math.abs(z - CZ) <= 4) q.set(x, Hall.EAVE - 1, z, "air"); boolean ax = Math.floorMod(x - 21, 6) == 0; if ((ax || Math.floorMod(-z - 13, 6) == 0) && x > 18 && !q.air(x, Hall.EAVE - 1, z)) q.set(x, Hall.EAVE - 2, z, "stripped_dark_oak_log[axis=" + (ax ? "z" : "x") + "]"); }
        for (int x : new int[]{21, 45}) for (int z : new int[]{-37, -13}) for (int[] d : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { q.set(x + d[0], Hall.EAVE - 3, z + d[1], "birch_fence"); q.set(x + d[0], Hall.EAVE - 4, z + d[1], "lantern[hanging=true]"); }
    }
    /** 中庭一侧，门洞与东翼等宽等高：首层镶玻璃作展窗，二层为环廊入口；二层塔楼门通往观景塔。 */
    static void doors(Pen q) {
        for (int y0 : new int[]{1, 8}) for (int z = -28; z <= -22; z++) for (int y = 0; y <= 5; y++) { boolean in = Math.abs(z + 25) < 3 && y < 5; q.fill(17, y0 + y, z, 18, y0 + y, z, in ? "air" : TC); if (in && y0 == 1) { if (y == 0) q.fill(17, 1, z, 18, 1, z, W); else q.set(18, 1 + y, z, "glass_pane"); } }
        for (int z = -29; z <= -21; z++) q.set(18, F2, z, TC);
        q.fill(47, 8, -14, 50, 10, -12, "air"); for (int z : new int[]{-15, -11}) q.fill(48, 8, z, 48, 11, z, TC); q.fill(48, 11, -14, 48, 11, -12, TC);
    }
    /** 观景塔首层不开放：二层铺满楼面，坡道自此向上，首层只留窗景灯。 */
    static void stairwell(Pen q) {
        int cx = Hall.TX, cz = Hall.TZ; double a0 = Math.toRadians(-90); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r > 4.5 || Math.abs(x) + Math.abs(z) <= 1) continue; double t = (Math.atan2(x, z) - a0) / (2 * Math.PI); t -= Math.floor(t); double h = Math.floor((9 + t * 8 - .8) * 2) / 2; int y = (int) Math.floor(h); q.fill(cx + x, 1, cz + z, cx + x, F2 - 1, cz + z, "air"); q.set(cx + x, F2, cz + z, r > 3.6 ? TC : "polished_diorite"); if (y > 9 || y == 8 && h == y) q.set(cx + x, F2 + 1, cz + z, "air"); }
        for (int[] d : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) { q.set(cx + d[0], F2 - 1, cz + d[1], "iron_chain"); q.set(cx + d[0], F2 - 2, cz + d[1], "lantern[hanging=true]"); }
    }
    /** 环廊陈设：南北各两张长椅、西侧一张，三角各一盆绿植。 */
    static void seats(Pen q) {
        int y = F2 + 1; for (int x : new int[]{26, 38}) { Kit.bench(q, x, y, -11, 3, "north", "birch"); Kit.bench(q, x, y, -39, 3, "south", "birch"); } Kit.bench(q, 47, y, -26, 3, "west", "birch"); Kit.plant(q, 46, y, -38, 1); Kit.plant(q, 19, y, -38, 1); Kit.plant(q, 19, y, -12, 1);
        // 《岛屿指南》讲台立在问讯台正面两侧
        Pen p = q.flip(); for (int s = -1; s <= 1; s += 2) { p.set(3 * s, 1, Hall.SZ + 3, "lectern[facing=south,has_book=true]"); p.nbt(3 * s, 1, Hall.SZ + 3, Guidebook.lectern()); p.set(3 * s, 2, Hall.SZ + 3, "air"); }
    }
    static void names(Pen q) { Board.wall(q, 16, -27, 16, -23, F2 - 1, "west", "厅室", "↑ 海岛沙盘", 5, 1); Board.wall(q, 16, -27, 16, -23, F2 + 6, "west", "厅室", "海岛沙盘", 5, 1); }
}
