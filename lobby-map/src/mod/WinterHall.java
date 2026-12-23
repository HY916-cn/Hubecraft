package mod;

import lobby.*;

/** 主楼与出生圆亭的冬季布置：花环、圣诞树、雪花吊饰，以及铜鲸的围巾和圣诞帽。 */
final class WinterHall {
    static G g; static Pen p; static final int F2 = HallIn.F2, SZ = HallIn.SZ;
    static void build(G gg) { g = gg; p = Pen.site(g, 0, 82, -48, "south"); pool(); garland(); flake(-10, 20, -16); flake(10, 20, -16); whale(); hat(0, 10, SZ, 2.5); facade(); rotunda(); }
    /** 花环用料：彩灯、金球与针叶。 */
    static String bough(int a, int b, int c) { double r = G.rnd(a, b, c, 550); return r < .16 ? "ochre_froglight" : r < .24 ? "gold_block" : r < .32 ? "red_concrete" : "spruce_leaves"; }
    static void hang(int x, int y, int z, String s) { if (p.air(x, y, z)) p.set(x, y, z, s); }

    /** 珊瑚池两侧雪岛上的圣诞树，中间留出望向地球仪的视线。 */
    static void pool() { for (int s = -1; s <= 1; s += 2) { for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z); if (r > 1.8) continue; p.set(5 * s + x, 0, -20 + z, "snow_block"); p.set(5 * s + x, 1, -20 + z, r > 1.2 ? "snow[layers=2]" : "snow_block"); } WinterFest.pine(p.wx(5 * s, -20), 83, p.wz(5 * s, -20), 8, 1.3); } }
    /** 环廊栏杆的垂挂花环。 */
    static void garland() {
        for (int s = -1; s <= 1; s += 2) for (int z = -12; z >= -44; z--) drape(11 * s, z, Math.floorMod(-z - 12, 6)); for (int x = -10; x <= 10; x++) if (Math.abs(x) >= 6) drape(x, -12, Math.floorMod(x, 6));
    }
    static void drape(int x, int z, int k) { if (k == 0) { hang(x, F2 + 1, z, "red_wool"); hang(x, F2, z, "red_wool"); return; } int y = k == 1 || k == 5 ? F2 : F2 - 1; hang(x, y, z, k == 3 ? "ochre_froglight" : "spruce_leaves"); if (k == 2 || k == 4) hang(x, F2, z, "spruce_leaves"); }
    /** 悬吊雪花。 */
    static void flake(int cx, int cy, int z) {
        String[] m = {"...#...", ".#.#.#.", "..###..", "###o###", "..###..", ".#.#.#.", "...#..."}; for (int r = 0; r < 7; r++) for (int c = 0; c < 7; c++) { char q = m[r].charAt(c); if (q != '.') hang(cx + c - 3, cy + 3 - r, z, q == 'o' ? "pearlescent_froglight" : "white_concrete"); } for (int y = cy + 4; y < cy + 14 && p.air(cx, y, z); y++) p.set(cx, y, z, "iron_chain");
    }
    /** 圣诞帽：白绒帽檐、红色帽身，帽尖向一侧垂下。 */
    static void hat(int cx, int y, int cz, double r) {
        for (int i = 0; i < 6; i++) { double q = i == 0 ? r : (r - .4) * (1 - (i - 1) / 5.2); int dx = i < 4 ? 0 : i - 3; for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.hypot(x, z) <= Math.max(q, .5)) hang(cx + dx + x, y + i, cz + z, i == 0 ? "white_wool" : "red_wool"); } hang(cx + 3, y + 4, cz, "red_wool"); hang(cx + 3, y + 3, cz, "white_wool");
    }
    static void whale() {
        double z0 = -9.5, L = 21; for (int z = -19; z <= -17; z++) { double t = (z0 - z) / L, w = 3.35, h = w * .96, cy = HallIn.cy(t); for (int x = -6; x <= 6; x++) for (int y = 9; y <= 25; y++) { double a = x / w, b = (y - cy) / h, c = x / (w + 1.05), d = (y - cy) / (h + 1.05); if (a * a + b * b > 1.02 && c * c + d * d <= 1.03) hang(x, y, z, z == -18 ? "white_wool" : "red_wool"); } }
        for (int i = 0; i < 6; i++) for (int z = -18; z <= -17; z++) hang(4, 16 - i, z + (i > 2 ? 1 : 0), i == 5 ? "white_wool" : i == 3 ? "white_wool" : "red_wool"); hat(0, 20, -11, 2.3);
    }
    /** 正立面：钟面外圈大花环、三联拱门花饰、台阶两侧圣诞树。 */
    static void facade() {
        for (int x = -8; x <= 8; x++) for (int y = 6; y <= 24; y++) { double r = Math.hypot(x, y - 15); if (r > 5.9 && r < 7.5) hang(x, y, -5, bough(x, y, 1)); } String[] bow = {"RR...RR", "RRRGRRR", "RR...RR", "..R.R..", ".RR.RR."}; for (int r = 0; r < 5; r++) for (int c = 0; c < 7; c++) { char q = bow[r].charAt(c); if (q != '.' && G.name(p.get(c - 3, 9 - r, -4)).equals("air")) p.set(c - 3, 9 - r, -4, q == 'G' ? "gold_block" : "red_wool"); }
        for (int c : new int[]{0, -9, 9}) { int hw = c == 0 ? 3 : 2; for (int x = -hw - 1; x <= hw + 1; x++) for (int v = 0; v <= 4 + hw; v++) { double d = v < 3 ? Math.abs(x) : Math.hypot(x, (v - 3) * (hw == 3 ? 1.35 : 1.1)); if (d > hw + .35 && d <= hw + 1.35 && v > 0) hang(c + x, 1 + v, -5, bough(c + x, v, 2)); } }
        for (int s = -1; s <= 1; s += 2) for (int x : new int[]{44, 52}) lights(p.wx(x * s, 17), p.wz(x * s, 17), 3, 80, 96);
    }
    /** 给一棵现成的树挂上彩灯与金球，并在顶端放星灯。 */
    static void lights(int cx, int cz, int r, int y0, int y1) { int top = 0; for (int y = y0; y <= y1; y++) for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) { String n = G.name(g.get(x, y, z)); if (!n.endsWith("leaves")) continue; if (x == cx && z == cz) top = Math.max(top, y); if ((g.air(x + 1, y, z) || g.air(x - 1, y, z) || g.air(x, y, z + 1) || g.air(x, y, z - 1)) && G.rnd(x, y, z, 551) < .2) g.set(x, y, z, new String[]{"ochre_froglight", "gold_block", "red_concrete"}[G.hash(x, y, z, 552) % 3]); } if (top > 0) g.set(cx, top + 1, cz, "ochre_froglight"); }
    /** 圆亭檐口下的花环圈与四向蝴蝶结。 */
    static void rotunda() {
        int top = Plaza.Y + 9; for (int i = 0; i < 160; i++) { double a = i * 2.25; int x = Plaza.px(a, 12), z = Plaza.pz(a, 12); boolean bow = Plaza.diff(a, 0) < 6 || Plaza.diff(a, 90) < 6 || Plaza.diff(a, 180) < 6 || Plaza.diff(a, 270) < 6; if (g.air(x, top, z)) g.set(x, top, z, bow ? "red_wool" : bough(x, top, z)); double k = (a - 15) / 30, f = k - Math.floor(k); if (f > .22 && f < .78 && g.air(x, top - 1, z)) g.set(x, top - 1, z, bow ? "red_wool" : "spruce_leaves"); }
    }
}
