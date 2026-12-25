package mod;

import java.util.*;
import lobby.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 冬日玩法场地：冰船赛道、溜冰场、冰雪滑梯、雪球场。 */
final class WinterGames {
    static G g; static Pen w;
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static void build(G gg) { g = gg; w = new Pen(g, 0, 0, 0); g.ents.removeIf(s -> s.contains("lobby_boat")); race(); rink(); luge(); snowball(); }
    static void boat(double x, double y, double z, double yaw, String wood) { g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:%s_boat\",Pos:[%.2fd,%.2fd,%.2fd],Rotation:[%.1ff,0f],Tags:[\"lobby_boat\"],Invulnerable:1b}", wood, x, y, z, yaw)); }
    static boolean seaTop(int x, int z) { String n = G.name(g.get(x, 62, z)); return n.equals("water") || n.equals("snow_block") || n.endsWith("ice"); }

    // ---------- 冰船赛道 ----------
    /** 沿浮标赛道铺蓝冰，两侧雪墙，外侧为可行走的冰面；码头尽头以半砖踏步接到冰上。 */
    static void race() {
        int n = HarborBoats.LOOP.length; int[] bx = {1000, 1000, -1000, -1000}; java.util.List<double[]> p = new java.util.ArrayList<>(); for (double t = 0; t < n; t += .01) { double[] q = HarborBoats.at(t); p.add(q); bx[0] = Math.min(bx[0], (int) q[0]); bx[1] = Math.min(bx[1], (int) q[1]); bx[2] = Math.max(bx[2], (int) q[0]); bx[3] = Math.max(bx[3], (int) q[1]); }
        for (int x = bx[0] - 14; x <= bx[2] + 14; x++) for (int z = bx[1] - 14; z <= bx[3] + 14; z++) { double d = 1e9; int k = 0; for (int i = 0; i < p.size(); i++) { double a = Math.hypot(p.get(i)[0] - x - .5, p.get(i)[1] - z - .5); if (a < d) { d = a; k = i; } } if (d > 12) continue; String c = G.name(g.get(x, 62, z)); boolean buoy = (c.equals("orange_concrete") || c.equals("white_concrete")) && G.name(g.get(x, 63, z)).equals("sea_lantern"); if (!seaTop(x, z) && !buoy) continue; boolean pier = near(x, z);
            for (int y = 63; y <= 65; y++) if (buoy || G.name(g.get(x, y, z)).matches("snow|snow_block")) put(x, y, z, "air"); if (d <= 4.6) put(x, 62, z, d < 3.4 ? "blue_ice" : "packed_ice"); else if (d <= 5.9) { put(x, 62, z, "packed_ice"); if (!pier) { put(x, 63, z, k / 12 % 2 == 0 ? "snow_block" : "red_wool"); if (k % 48 < 2 && d > 5.2) { put(x, 63, z, "snow_block"); put(x, 64, z, "lantern"); } else if (k / 12 % 2 == 0) put(x, 64, z, "snow[layers=" + (2 + G.hash(x, 1, z, 530) % 3) + "]"); } } else if (d < 9 + 2.5 * G.noise(x * .15, z * .15, 531)) put(x, 62, z, G.noise(x * .2, z * .2, 532) > .2 ? "snow_block" : "packed_ice"); }
        for (int x = 144; x <= 145; x++) { put(x, 62, 148, "packed_ice"); put(x, 63, 148, "spruce_slab[type=bottom]"); } put(141, 62, 148, "packed_ice");
        String[] wood = {"spruce", "oak", "birch", "cherry"}; for (int i = 0; i < 4; i++) boat(142.5, 63.0, 148.5 + i * 2, -90, wood[i]); Board.rename("划船赛道", "冰船赛道");
    }
    /** 靠近栈桥与门架的位置不砌雪墙，留出上下船的开口。 */
    static boolean near(int x, int z) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int y = 62; y <= 64; y++) { String n = G.name(g.get(x + a, y, z + b)); if (n.contains("spruce") && !n.contains("leaves") || n.contains("dark_oak")) return true; } return false; }

    // ---------- 溜冰场 ----------
    /** 椭圆冰场：矮围栏红白相间、八盏灯左右对称，南口对着野餐小径，北端轴线上立一棵圣诞树；冰面中央嵌着发光的雪花。 */
    static void rink() {
        int Y = 71, cx = -34, cz = 88; double rx = 12.6, rz = 6.9;
        for (int x = cx - 17; x <= cx + 17; x++) for (int z = cz - 10; z <= cz + 8; z++) for (int y = Y + 1; y <= Y + 6; y++) if (G.name(g.get(x, y, z)).matches(".*_wool_slab|.*_carpet|barrel")) { put(x, y, z, "air"); if (y == Y + 1 && g.hi(x, z) == Y) Winter.snow(x, y, z, 1); }
        for (int x = cx - 15; x <= cx + 15; x++) for (int z = cz - 9; z <= cz + 9; z++) { int a = Math.abs(x - cx), b = Math.abs(z - cz); double q = Math.hypot(a / rx, b / rz), d = (q - 1) * rz * 1.25; if (d > 1.1) continue; for (int y = Y + 1; y <= Y + 5; y++) { String n = G.name(g.get(x, y, z)); if (d <= 0 || !n.contains("log") && !n.contains("leaves") && !n.equals("snow_block")) put(x, y, z, "air"); }
            if (d <= 0) { boolean flake = Math.hypot(a, b) < 4.7 && (a == 0 || b == 0 || a == b) || a * b == 3; put(x, Y, z, flake ? "white_stained_glass" : q > .82 ? "blue_ice" : "packed_ice"); put(x, Y - 1, z, flake ? "sea_lantern" : "stone"); continue; }
            put(x, Y, z, "white_concrete"); if (a <= 1 && z > cz) continue; put(x, Y + 1, z, (int) (Math.toDegrees(Math.atan2(b / rz, a / rx)) / 15) % 2 == 0 ? "red_wool" : "white_wool"); if (a == 2 && z > cz || a == 9 && b == 5 || a == 13 && b == 0) put(x, Y + 2, z, "lantern"); }
        for (int x = cx - 1; x <= cx + 1; x++) { put(x, Y, cz + 8, "white_concrete"); put(x, Y + 1, cz + 8, "air"); put(x, Y + 1, cz + 9, "air"); }
        fell(cx, cz - 11, Y, 3.2); WinterFest.pine(cx, Y, cz - 11, 3.2, 2.3, 2.7, 1.5, 2, 1, 1); Meta.add("game", "溜冰场", cx + .5, Y + 1, cz + 9.5, 180, "椭圆冰场约 25×14 格，北端立着圣诞树");
    }

    /** 移走树干离 (x, z) 不足 r 格的树：树干、枝叶与冠上积雪一并清走，挨着的别的树按离树干远近保留。 */
    static void fell(int x, int z, int y, double r) {
        List<int[]> cut = new ArrayList<>(), keep = new ArrayList<>(); for (int a = -18; a <= 18; a++) for (int b = -18; b <= 18; b++) if (Winter.k(x + a, y + 1, z + b) == Winter.LOG && Winter.k(x + a, y + 2, z + b) == Winter.LOG) (Math.hypot(a, b) < r ? cut : keep).add(new int[]{x + a, z + b});
        for (int a = x - 11; a <= x + 11; a++) for (int b = z - 11; b <= z + 11; b++) { double d = far(cut, a, b); if (d > 8 || d >= far(keep, a, b)) continue; for (int v = y + 1; v <= y + 24; v++) { int k = Winter.k(a, v, b); if (k == Winter.LEAF || k == Winter.LOG || v > y + 2 && G.name(g.get(a, v, b)).matches("snow|snow_block")) put(a, v, b, "air"); } }
    }
    static double far(List<int[]> l, int x, int z) { double d = 1e9; for (int[] q : l) d = Math.min(d, Math.hypot(q[0] - x, q[1] - z)); return d; }

    // ---------- 冰雪滑梯 ----------
    static final double[][] LUGE = {{160, -131, 109}, {149, -137, 107}, {133, -141, 104}, {117, -139, 101}, {106, -131, 98}, {110, -121, 95}, {123, -115, 92}, {127, -109, 89.5}, {118, -105, 87}, {110, -103, 85}, {107, -98, 83}};
    static void luge() {
        Spline s = new Spline(LUGE, false); Spline.Field f = s.field(12); short[] was = g.occ.clone(); for (int x = 90; x <= 172; x++) for (int z = -154; z <= -90; z++) { int c = G.col(x, z); if (f.i[c] < 0) continue; double d = f.dist[c]; int k = f.i[c], y = (int) Math.floor(s.y[k]), hy = g.hi(x, z), o = g.occ(x, z); if (d > 9 || (o & (G.ROAD | G.BUILD | G.PLAZA)) != 0 && d > 2.6) continue; boolean end = k <= 1 && ((x - s.x[0]) * s.dx[0] + (z - s.z[0]) * s.dz[0]) < -.5 || k >= s.n - 2 && ((x - s.x[s.n - 1]) * s.dx[s.n - 1] + (z - s.z[s.n - 1]) * s.dz[s.n - 1]) > .5; if (end) continue;
            double q = d - 3.7; int lip = Math.min(2, (s.n - 1 - k) / 5), top = d <= 2.6 ? y : d <= 3.7 ? y + lip : hy > y + lip ? Math.min(hy, (int) Math.floor(y + lip + q * 1.3)) : Math.max(hy, (int) Math.floor(y + lip - q * .9)); if (d > 3.7 && ((o | was[c + 1] | was[c - 1] | was[c + G.SX] | was[c - G.SX]) & G.KEEP) != 0) continue; for (int b = Math.max(g.top(x, z), y + 7); b > top; b--) put(x, b, z, "air"); for (int b = Math.min(hy, d <= 3.7 ? y : top - 1); b <= top; b++) put(x, b, z, "snow_block"); for (int b = top - 1; b > top - 14 && !g.get(x, b, z).isSolidRender(); b--) put(x, b, z, "snow_block"); g.h[c] = top; g.mark(x, z, G.KEEP); if (d <= 2.6) { put(x, y, z, d < 1.7 ? "blue_ice" : "packed_ice"); if (d < .55 && k % 16 < 2) put(x, y, z, "sea_lantern"); } else if (d <= 3.7) put(x, top + 1, z, "snow[layers=2]"); else put(x, top + 1, z, "snow[layers=" + (1 + G.hash(x, 1, z, 540) % 3) + "]"); }
        for (double u = 9; u < s.length - 4; u += 11) { int k = (int) (u * 2); for (int sd = -1; sd <= 1; sd += 2) { int x = (int) Math.floor(s.x[k] - s.dz[k] * 3.2 * sd), z = (int) Math.floor(s.z[k] + s.dx[k] * 3.2 * sd), y = g.hi(x, z); if (y > s.y[k] + 3 || !g.get(x, y, z).isSolidRender()) continue; put(x, y + 1, z, "red_concrete"); put(x, y + 2, z, "white_concrete"); put(x, y + 3, z, "lantern"); } }
        loose(90, 172, -154, -90);
        // 终点缓冲：冰面铺到草坪环道边
        for (int x = 102; x <= 111; x++) for (int z = -98; z <= -94; z++) { if (Math.abs(x - 107 + (z + 98) * .6) > 3 || Festival.d(x, z) <= 2.1) continue; put(x, 83, z, "packed_ice"); for (int y = 84; y <= 87; y++) put(x, y, z, "air"); }
        // 起点平台，东侧木板接到山丘盘道；门架朝着来路
        for (int x = 159; x <= 166; x++) for (int z = x > 163 ? -131 : -134; z <= -128; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; for (int y = 110; y <= Math.max(116, g.top(x, z)); y++) put(x, y, z, "air"); for (int y = g.hi(x, z); y < 109; y++) put(x, y, z, "snow_block"); put(x, 109, z, "spruce_planks"); g.h[G.col(x, z)] = 109; }
        for (int z : new int[]{-134, -128}) { for (int y = 110; y <= 114; y++) put(159, y, z, y % 2 == 0 ? "red_concrete" : "white_concrete"); put(159, 115, z, "lantern"); } for (int z = -133; z <= -129; z++) { put(159, 113, z, "white_concrete"); put(159, 114, z, z % 2 == 0 ? "ochre_froglight" : "spruce_leaves"); } Board.wall(w, 160, -133, 160, -129, 112, "east", "圆章", "冰雪滑梯", 3, 3); Board.wall(w, 158, -133, 158, -129, 112, "west", "圆章", "冰雪滑梯", 3, 3);
        boat(160.5, 110, -130.5, 90, "spruce"); boat(162.5, 110, -132.0, 90, "birch"); Meta.add("game", "冰雪滑梯", 162.5, 110, -129.5, 90, "乘船沿冰道滑到节庆草坪北侧，长约 " + Math.round(s.length) + " 格，落差 26 格；沿山丘盘道返回起点");
    }
    /** 冰道穿过树冠处，清掉四周没有树干支撑的零散枝叶。 */
    static void loose(int x0, int x1, int z0, int z1) {
        Set<Integer> seen = new HashSet<>(); for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 84; y <= 145; y++) { int a = G.idx(x, y, z); if (Winter.KIND[g.v[a]] != Winter.LEAF || !seen.add(a)) continue; List<Integer> m = new ArrayList<>(List.of(a)); boolean held = false;
            for (int q = 0; q < m.size(); q++) for (int d = 0; d < 27; d++) { int dx = d % 3 - 1, dy = d / 3 % 3 - 1, dz = d / 9 - 1, i = m.get(q) + dx + dz * G.SX + dy * Winter.L, k = Winter.KIND[g.v[i]]; if (k == Winter.LEAF) { if (seen.add(i)) m.add(i); } else if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == 1 && k != Winter.AIR && k != Winter.PLANT && k != Winter.LIGHT && !G.STATES[g.v[i]].is(Blocks.SNOW)) held = true; }
            if (!held) for (int i : m) { g.v[i] = 0; if (G.STATES[g.v[i + Winter.L]].is(Blocks.SNOW)) g.v[i + Winter.L] = 0; } }
    }

    // ---------- 雪球场 ----------
    /** 雪球场：中段小径为中线，红蓝雪堡与四段掩体左右对称。堡背敞开，正面墙内侧各有一桶雪球，桶面挂着雪球。 */
    static void snowball() {
        int Y = 67, mid = 69, cz = 90; for (int[] q : new int[][]{{55, 62, 90, 98}, {73, 80, 87, 95}}) for (int x = q[0]; x <= q[1]; x++) for (int z = q[2]; z <= q[3]; z++) if ((g.occ(x, z) & G.BUILD) == 0) for (int y = Y + 1; y <= Y + 14; y++) put(x, y, z, "air");
        for (int x = mid - 13; x <= mid + 13; x++) for (int z = cz - 5; z <= cz + 5; z++) { if ((g.occ(x, z) & (G.ROAD | G.BUILD)) != 0 || g.hi(x, z) != Y || G.name(g.get(x, Y + 1, z)).matches(".*(brick|fence|stone|lantern|wall).*")) continue; put(x, Y, z, "snow_block"); for (int y = Y + 1; y <= Y + 2; y++) put(x, y, z, "air"); }
        for (int s = -1; s <= 1; s += 2) { String c = s < 0 ? "red_wool" : "blue_wool"; int fx = mid + 9 * s; for (int b = -3; b <= 3; b++) { put(fx, Y + 1, cz + b, "snow_block"); if (b % 2 != 0) put(fx, Y + 2, cz + b, c); } for (int a = 1; a <= 3; a++) for (int b = -3; b <= 3; b += 6) put(fx + a * s, Y + 1, cz + b, "snow_block");
            for (int y = 2; y <= 6; y++) put(fx, Y + y, cz, "spruce_fence"); for (int b = 1; b <= 3; b++) for (int y = 5; y <= 6; y++) put(fx, Y + y, cz + b, c); for (int z : new int[]{cz - 3, cz + 3}) for (int b = -1; b <= 1; b++) { put(mid + 4 * s, Y + 1, z + b, "snow_block"); if (b == 0) put(mid + 4 * s, Y + 2, z, "snow_block"); }
            StringBuilder it = new StringBuilder(); for (int i = 0; i < 27; i++) it.append(i > 0 ? "," : "").append("{Slot:").append(i).append("b,id:\"minecraft:snowball\",count:16}"); put(fx + s, Y + 1, cz, "barrel[facing=up]"); w.nbt(fx + s, Y + 1, cz, "{id:\"minecraft:barrel\",Items:[" + it + "]}"); Txt.frame(w, fx + 2 * s, Y + 1, cz, s < 0 ? "west" : "east", "{id:\"minecraft:snowball\",count:1}", true); }
        Board.medal(g, 80, 95, "south", "山林", 1, "雪球场"); Meta.add("game", "雪球场", 71.5, Y + 1, 95.5, 160, "红蓝两座雪堡相对，木桶内备有雪球");
    }
}
