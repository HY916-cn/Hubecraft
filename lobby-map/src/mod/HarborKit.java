package mod;

import lobby.*;

/** 上街与港湾共用构件：筒拱、圆拱窗、货物堆等。局部坐标约定同 Pen。 */
final class HarborKit {
    static final Kit.Tile CREAM = new Kit.Tile("smooth_sandstone"), QUARTZ = new Kit.Tile("smooth_quartz");
    static final String COB = "chiseled_stone_bricks";

    // ---------- 筒拱 ----------
    /** 拱面高度（相对起拱层底面，半格取整）；下标 0 对应 x1。 */
    static double[] vault(int x1, int x2, double rise) { int n = x2 - x1 + 1; double c = (n - 1) / 2.0, a = n / 2.0; double[] h = new double[n]; for (int i = 0; i < n; i++) { double d = (i - c) / a; h[i] = Math.max(.5, Math.round(2 * rise * Math.sqrt(Math.max(0, 1 - d * d))) / 2.0); } return h; }
    /** 各列瓦面最低一格（相对起拱层），与外侧邻列搭接。 */
    static int[] vaultLow(double[] h) { int n = h.length; int[] lo = new int[n]; for (int i = 0; i < n; i++) { int o = i < n / 2 ? i - 1 : i > (n - 1) / 2 ? i + 1 : i; double ho = o < 0 || o >= n ? 0 : h[o]; if (n % 2 == 1 && i == n / 2) ho = Math.min(h[i - 1], h[i + 1]); lo[i] = (int) Math.min(Math.ceil(ho), Math.ceil(h[i]) - 1); if (lo[i] < 0) lo[i] = 0; } return lo; }
    /** 筒拱屋面：跨度 x1..x2，纵深 z1..z2，y 为起拱层。lining 为内衬。 */
    static void barrel(Pen p, int x1, int x2, int z1, int z2, int y, double rise, Kit.Tile t, String lining) {
        double[] h = vault(x1, x2, rise); int[] lo = vaultLow(h); int n = h.length;
        for (int i = 0; i < n; i++) { int x = x1 + i, top = (int) Math.floor(h[i] + .01); boolean half = h[i] - top > .25; int o = i < n / 2 ? i - 1 : i + 1; double ho = o < 0 || o >= n ? 0 : h[o]; String in = i < n / 2 ? "east" : "west";
            for (int z = z1; z <= z2; z++) { for (int k = lo[i]; k < top; k++) p.set(x, y + k, z, !half && k == top - 1 && h[i] - ho >= 1 ? t.stair(in, false) : t.full()); if (half) p.set(x, y + top, z, t.slab("bottom"));
                if (lining != null) { int in0 = o < 0 || o >= n ? 0 : lo[o]; for (int k = Math.min(lo[i], in0 + 1) - 1; k < lo[i]; k++) if (k >= 0) p.set(x, y + k, z, lining); } } }
    }
    /** 拱形端墙：填满拱面以下的墙体。 */
    static void vaultWall(Pen p, int x1, int x2, int z, int y, double rise, String wall) { double[] h = vault(x1, x2, rise); int[] lo = vaultLow(h); for (int i = 0; i < h.length; i++) for (int k = 0; k < lo[i]; k++) p.set(x1 + i, y + k, z, wall); }

    // ---------- 洞口 ----------
    /** 圆拱洞口：宽 w、直墙高 h，拱顶以倒置楼梯收角；frame 为洞口外圈。 */
    static void archway(Pen p, int x, int y, int z, int w, int h, String fill, String stair) {
        p.fill(x, y, z, x + w - 1, y + h - 1, z, fill); if (w == 1) return;
        p.set(x, y + h, z, stair + "_stairs[facing=west,half=top]"); p.set(x + w - 1, y + h, z, stair + "_stairs[facing=east,half=top]"); if (w > 2) p.fill(x + 1, y + h, z, x + w - 2, y + h, z, fill);
    }
    /** 半圆扇窗：以 (cx,y) 为圆心，按角度分色。 */
    static void lunette(Pen p, int cx, int y, int z, double r, String... glass) { int R = (int) Math.ceil(r); for (int a = -R; a <= R; a++) for (int b = 0; b <= R; b++) { if (Math.hypot(a, b + .3) > r + .2) continue; double t = Math.atan2(b + .5, a) / Math.PI; int k = (int) Math.min(glass.length - 1, Math.floor(t * glass.length)); p.set(cx + a, y + b, z, glass[k]); } }
    /** 壁柱：柱础、柱身、柱头，凸出墙面一格。 */
    static void pilaster(Pen p, int x, int y1, int y2, int z, String base, String shaft, String cap) { p.set(x, y1, z, base); p.fill(x, y1 + 1, z, x, y2 - 1, z, shaft); p.set(x, y2, z, cap); }

    // ---------- 陈设 ----------
    /** 垂挂植物：叶簇沿墙顶垂下。 */
    static void drape(Pen p, int x, int y, int z, int len, String leaf) { for (int i = 0; i < len; i++) if (p.air(x, y - i, z)) p.set(x, y - i, z, leaf); else break; }
    /** 盆栽：陶盆与花木。 */
    static void pot(Pen p, int x, int y, int z, String leaf) { p.set(x, y, z, "decorated_pot"); p.set(x, y + 1, z, leaf); }

    // ---------- 店招 ----------
    /** 墙面大字：中心在 (x,y,z) 格，字面贴在该格朝 +Z 的一面外侧。 */
    static void title(Pen p, double x, double y, int z, double scale, String color, String text) {
        int q = (int) Math.floor(x); double fx = x - q; String f = p.dir("south"); int ex = p.wx(1, 0) - p.wx(0, 0), ez = p.wz(1, 0) - p.wz(0, 0), ax = p.wx(0, 1) - p.wx(0, 0), az = p.wz(0, 1) - p.wz(0, 0);
        double yaw = switch (f) { case "south" -> 0; case "west" -> 90; case "north" -> 180; default -> 270; }; Txt.label(p.g, p.wx(q, z) + .5 + ex * fx + ax * .54, p.oy + y - .15 * scale, p.wz(q, z) + .5 + ez * fx + az * .54, yaw, scale, color, 0, text);
    }
    /** 像素画：字符按 ink 映射为方块，'.' 跳过；rows 自上而下，贴 z 平面。 */
    static void pixels(Pen p, int x, int y, int z, java.util.function.Function<Character, String> ink, String... rows) { for (int j = 0; j < rows.length; j++) for (int i = 0; i < rows[j].length(); i++) if (rows[j].charAt(i) != '.') p.set(x + i, y + rows.length - 1 - j, z, ink.apply(rows[j].charAt(i))); }
}
