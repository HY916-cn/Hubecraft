package mod;

import java.util.*;
import lobby.*;

/** 主楼与出生圆亭的冬季布置：环廊、门廊与圆亭檐下的花环，钟面上方的半圆花环，鲸的围巾与圣诞帽，地球仪的圣诞帽。左右一律对称。 */
final class WinterHall {
    static G g; static Pen p; static final int F2 = HallIn.F2, SZ = HallIn.SZ;
    static void build(G gg) { g = gg; p = Pen.site(g, 0, 82, -48, "south"); garland(); whale(); hat(0, 10, SZ, 2.5); facade(); rotunda(); }
    /** 花环用料：i 为到花环中点的格数，依次为灯、两格针叶、红球、两格针叶。 */
    static String bough(int i) { return switch (i % 6) { case 0 -> "ochre_froglight"; case 3 -> "red_concrete"; default -> "spruce_leaves"; }; }
    static void hang(int x, int y, int z, String s) { if (p.air(x, y, z) && !WinterGuide.sight(p.wx(x, z), p.wy(y), p.wz(x, z))) p.set(x, y, z, s); }
    /** 一跨垂挂花环：两端红结，中段低一格，正中亮灯。 */
    static void swag(int x, int z, int dx, int dz, int len, int y) { for (int i = 0; i <= len; i++) { int k = Math.min(i, len - i), X = x + dx * i, Z = z + dz * i; if (k <= 2) hang(X, y, Z, k == 0 ? "red_wool" : "spruce_leaves"); if (k >= 2) hang(X, y - 1, Z, k == len / 2 ? "ochre_froglight" : "spruce_leaves"); } }

    /** 环廊栏杆内侧的花环，以栏杆立柱分跨，低于扶手，不挡视线。 */
    static void garland() {
        for (int s = -1; s <= 1; s += 2) { int last = 0; for (int z = -12; z >= -51; z--) if (post(12 * s, z)) { if (last != 0) swag(11 * s, z, 0, 1, last - z, F2); last = z; } } int last = 99; for (int x = -11; x <= 11; x++) if (post(x, -11)) { if (last != 99) swag(last, -12, 1, 0, x - last, F2); last = x; }
    }
    static boolean post(int x, int z) { return G.name(p.get(x, F2 + 1, z)).equals("chiseled_quartz_block"); }
    /** 圣诞帽：白绒帽檐、红色帽身，帽尖向一侧垂下。 */
    static void hat(int cx, int y, int cz, double r) {
        for (int i = 0; i < 6; i++) { double q = i == 0 ? r : (r - .4) * (1 - (i - 1) / 5.2); int dx = i < 4 ? 0 : i - 3; for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.hypot(x, z) <= Math.max(q, .5)) hang(cx + dx + x, y + i, cz + z, i == 0 ? "white_wool" : "red_wool"); } hang(cx + 3, y + 4, cz, "red_wool"); hang(cx + 3, y + 3, cz, "white_wool");
    }
    /** 鲸的围巾与圣诞帽：围巾贴身绕在胸鳍前，一端垂在身侧；帽子戴在头顶正中。 */
    static void whale() {
        for (int z = -17; z <= -15; z++) { double t = (HallIn.WZ - z) / HallIn.WL, w = HallIn.wide(t), h = w * .96, cy = HallIn.cy(t); for (int x = -5; x <= 5; x++) for (int y = 10; y <= 23; y++) { double a = x / w, b = (y - cy) / h, c = x / (w + 1.05), d = (y - cy) / (h + 1.05); if (a * a + b * b > 1.02 && c * c + d * d <= 1.03) hang(x, y, z, z == -16 ? "white_wool" : "red_wool"); } }
        for (int i = 0; i < 3; i++) for (int z = -16; z <= -15; z++) hang(4, 14 - i, z, i == 1 ? "white_wool" : "red_wool"); hat(0, 20, -12, 2.3);
    }
    /** 正立面：钟面上方的半圆花环，门廊前沿两侧各两跨花环，台阶两侧的圣诞树。 */
    static void facade() {
        for (int x = -8; x <= 8; x++) for (int y = 15; y <= 23; y++) { double r = Math.hypot(x, y - 15); if (r > 5.9 && r < 7.5) hang(x, y, -5, y == 15 ? "red_wool" : bough((int) Math.round(Math.atan2(Math.abs(x), y - 15) * 6.7))); } for (int x : new int[]{-17, -11, 5, 11}) swag(x, 1, 1, 0, 6, F2);
        for (int s = -1; s <= 1; s += 2) for (int x : new int[]{44, 52}) lights(p.wx(x * s, 17), p.wz(x * s, 17), 3, 80, 96);
    }
    /** 给一棵现成的树挂上彩灯与金球，并在顶端放星灯。 */
    static void lights(int cx, int cz, int r, int y0, int y1) { int top = 0; for (int y = y0; y <= y1; y++) for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) { String n = G.name(g.get(x, y, z)); if (!n.endsWith("leaves")) continue; if (x == cx && z == cz) top = Math.max(top, y); if ((g.air(x + 1, y, z) || g.air(x - 1, y, z) || g.air(x, y, z + 1) || g.air(x, y, z - 1)) && G.rnd(x, y, z, 551) < .12) g.set(x, y, z, new String[]{"ochre_froglight", "gold_block", "red_concrete"}[G.hash(x, y, z, 552) % 3]); } if (top > 0) g.set(cx, top + 1, cz, "ochre_froglight"); }
    /** 圆亭檐口下逐跨垂挂花环：柱头红结，跨中低一格并亮灯。 */
    static void rotunda() {
        int top = Plaza.Y + 9; for (int x = -13; x <= 13; x++) for (int z = Plaza.CZ - 13; z <= Plaza.CZ + 13; z++) { if (Math.abs(Plaza.rad(x, z) - 12) > .5) continue; double f = Math.abs(((Plaza.ang(x, z) - 15) % 30 + 30) % 30 - 15); if (f > 5 && g.air(x, top, z)) g.set(x, top, z, f > 12.4 ? "red_wool" : "spruce_leaves"); if (f < 10 && g.air(x, top - 1, z)) g.set(x, top - 1, z, f < 2.5 ? "ochre_froglight" : "spruce_leaves"); }
    }
}
