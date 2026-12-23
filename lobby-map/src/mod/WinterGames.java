package mod;

import lobby.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 冬日玩法场地：冰船赛道、溜冰场、雪橇滑道、雪球场。 */
final class WinterGames {
    static G g; static Pen w;
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }
    static void build(G gg) { g = gg; w = new Pen(g, 0, 0, 0); g.ents.removeIf(s -> s.contains("lobby_boat")); race(); rink(); luge(); snowball(); }
    static void boat(double x, double y, double z, double yaw, String wood) { g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:%s_boat\",Pos:[%.2fd,%.2fd,%.2fd],Rotation:[%.1ff,0f],Tags:[\"lobby_boat\"],Invulnerable:1b}", wood, x, y, z, yaw)); }
    static boolean seaTop(int x, int z) { String n = G.name(g.get(x, 62, z)); return n.equals("water") || n.equals("snow_block") || n.endsWith("ice"); }

    // ---------- 冰船赛道 ----------
    /** 沿浮标赛道铺蓝冰，两侧雪墙，外侧为可行走的冰面。 */
    static void race() {
        int n = HarborBoats.LOOP.length; int[] bx = {1000, 1000, -1000, -1000}; java.util.List<double[]> p = new java.util.ArrayList<>(); for (double t = 0; t < n; t += .01) { double[] q = HarborBoats.at(t); p.add(q); bx[0] = Math.min(bx[0], (int) q[0]); bx[1] = Math.min(bx[1], (int) q[1]); bx[2] = Math.max(bx[2], (int) q[0]); bx[3] = Math.max(bx[3], (int) q[1]); }
        for (int x = bx[0] - 14; x <= bx[2] + 14; x++) for (int z = bx[1] - 14; z <= bx[3] + 14; z++) { double d = 1e9; int k = 0; for (int i = 0; i < p.size(); i++) { double a = Math.hypot(p.get(i)[0] - x - .5, p.get(i)[1] - z - .5); if (a < d) { d = a; k = i; } } if (d > 12) continue; String c = G.name(g.get(x, 62, z)); boolean buoy = (c.equals("orange_concrete") || c.equals("white_concrete")) && G.name(g.get(x, 63, z)).equals("sea_lantern"); if (!seaTop(x, z) && !buoy) continue; boolean pier = near(x, z);
            for (int y = 63; y <= 65; y++) if (buoy || G.name(g.get(x, y, z)).matches("snow|snow_block")) put(x, y, z, "air"); if (d <= 4.6) put(x, 62, z, d < 3.4 ? "blue_ice" : "packed_ice"); else if (d <= 5.9) { put(x, 62, z, "packed_ice"); if (!pier) { put(x, 63, z, k / 12 % 2 == 0 ? "snow_block" : "red_wool"); if (k % 48 < 2 && d > 5.2) { put(x, 63, z, "snow_block"); put(x, 64, z, "lantern"); } else if (k / 12 % 2 == 0) put(x, 64, z, "snow[layers=" + (2 + G.hash(x, 1, z, 530) % 3) + "]"); } } else if (d < 9 + 2.5 * G.noise(x * .15, z * .15, 531)) { put(x, 62, z, "packed_ice"); if (G.noise(x * .2, z * .2, 532) > -.15) put(x, 63, z, "snow[layers=" + (1 + G.hash(x, 2, z, 533) % 2) + "]"); } }
        String[] wood = {"spruce", "oak", "birch", "cherry"}; for (int i = 0; i < 4; i++) boat(142.5, 63.0, 148.5 + i * 2, -90, wood[i]); Txt.stand(w, 144, 64, 145, "south", "spruce", "white", true, "冰船竞速", "沿蓝冰绕行一圈", "红白雪墙为界", "驶回门架即完成");
    }
    /** 靠近栈桥与门架的位置不砌雪墙，留出上下船的开口。 */
    static boolean near(int x, int z) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int y = 62; y <= 64; y++) { String n = G.name(g.get(x + a, y, z + b)); if (n.contains("spruce") && !n.contains("leaves") || n.contains("dark_oak")) return true; } return false; }

    // ---------- 溜冰场 ----------
    static void rink() {
        int Y = 71, cx = -34, cz = 88; double rx = 12.6, rz = 6.9; for (int x = cx - 15; x <= cx + 15; x++) for (int z = cz - 9; z <= cz + 9; z++) { double q = Math.hypot((x - cx) / rx, (z - cz) / rz), d = (q - 1) * Math.min(rx, rz) * 1.25; if (d > 1.1) continue; for (int y = Y + 1; y <= Y + 5; y++) { String n = G.name(g.get(x, y, z)); if (d <= 0 || !n.contains("log") && !n.contains("leaves") && !n.equals("snow_block")) put(x, y, z, "air"); } double a = Math.abs(x - cx), b = Math.abs(z - cz); boolean gate = a <= 1 && z > cz || a >= 11 && b <= 1 && x > cx;
            if (d <= 0) { double r = Math.hypot(x - cx, z - cz), t = Math.toDegrees(Math.atan2(z - cz, x - cx)); boolean flake = r < 5.4 && (Math.min(a, b) < .5 || Math.abs(a - b) < .5) || Math.abs(r - 3.6) < .5; put(x, Y, z, flake ? "white_stained_glass" : Math.abs(q - .78) < .05 ? "light_blue_concrete" : G.noise(x * .3, z * .3, 534) > .15 ? "blue_ice" : "packed_ice"); put(x, Y - 1, z, flake ? "sea_lantern" : "stone"); } else { put(x, Y, z, "white_concrete"); if (!gate) { put(x, Y + 1, z, (x + z & 3) == 0 ? "red_wool" : "white_wool"); if (Math.floorMod(x * 3 + z * 5, 11) == 0) put(x, Y + 2, z, "lantern"); } } }
        WinterFest.pine(cx, Y, cz, 9, 2.6);
        Kit.bench(w, cx - 5, Y + 1, cz + 9, 3, "north", "spruce"); Kit.bench(w, cx + 3, Y + 1, cz + 9, 3, "north", "spruce"); Txt.stand(w, cx + 2, Y + 1, cz + 8, "south", "spruce", "white", true, "溜冰场", "从正门入场", "绕中央小树滑行"); Meta.add("game", "溜冰场", cx + .5, Y + 1, cz + 9.5, 180, "椭圆冰场约 25×14 格，场心有小圣诞树");
    }

    // ---------- 雪橇滑道 ----------
    static final double[][] LUGE = {{160, -131, 109}, {149, -137, 107}, {133, -141, 104}, {117, -139, 101}, {106, -131, 98}, {110, -121, 95}, {123, -115, 92}, {127, -109, 89.5}, {118, -105, 87}, {109, -103, 85}, {105, -98, 84}};
    static void luge() {
        Spline s = new Spline(LUGE, false); Spline.Field f = s.field(12); for (int x = 90; x <= 172; x++) for (int z = -154; z <= -90; z++) { int c = G.col(x, z); if (f.i[c] < 0) continue; double d = f.dist[c]; int k = f.i[c], y = (int) Math.floor(s.y[k]), hy = g.hi(x, z), o = g.occ(x, z); if (d > 9 || (o & (G.ROAD | G.BUILD | G.PLAZA)) != 0 && d > 2.6) continue; boolean end = k <= 1 && ((x - s.x[0]) * s.dx[0] + (z - s.z[0]) * s.dz[0]) < -.5 || k >= s.n - 2 && ((x - s.x[s.n - 1]) * s.dx[s.n - 1] + (z - s.z[s.n - 1]) * s.dz[s.n - 1]) > .5; if (end) continue;
            double q = d - 3.7; int top = d <= 2.6 ? y : d <= 3.7 ? y + 2 : hy > y + 2 ? Math.min(hy, (int) Math.floor(y + 2 + q * 1.3)) : Math.max(hy, (int) Math.floor(y + 2 - q * .9)); if (d > 3.7 && (o & G.KEEP) != 0) continue; for (int b = Math.max(g.top(x, z), y + 7); b > top; b--) put(x, b, z, "air"); for (int b = Math.min(hy, top); b <= top; b++) put(x, b, z, "snow_block"); for (int b = top - 1; b > top - 14 && !g.get(x, b, z).isSolidRender(); b--) put(x, b, z, "snow_block"); g.h[c] = top; g.mark(x, z, G.KEEP); if (d <= 2.6) { put(x, y, z, d < 1.7 ? "blue_ice" : "packed_ice"); if (d < .55 && k % 16 < 2) put(x, y, z, "sea_lantern"); } else if (d <= 3.7) put(x, top + 1, z, "snow[layers=2]"); else put(x, top + 1, z, "snow[layers=" + (1 + G.hash(x, 1, z, 540) % 3) + "]"); }
        for (double u = 9; u < s.length - 4; u += 11) { int k = (int) (u * 2); for (int sd = -1; sd <= 1; sd += 2) { int x = (int) Math.floor(s.x[k] - s.dz[k] * 3.2 * sd), z = (int) Math.floor(s.z[k] + s.dx[k] * 3.2 * sd), y = g.hi(x, z); if (y > s.y[k] + 3 || !g.get(x, y, z).isSolidRender()) continue; put(x, y + 1, z, "red_concrete"); put(x, y + 2, z, "white_concrete"); put(x, y + 3, z, "lantern"); } }
        // 起点平台与终点缓冲
        for (int x = 159; x <= 163; x++) for (int z = -134; z <= -128; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; for (int y = 110; y <= Math.max(116, g.top(x, z)); y++) put(x, y, z, "air"); for (int y = g.hi(x, z); y < 109; y++) put(x, y, z, "snow_block"); put(x, 109, z, "spruce_planks"); g.h[G.col(x, z)] = 109; }
        for (int z : new int[]{-134, -128}) { for (int y = 110; y <= 114; y++) put(159, y, z, y % 2 == 0 ? "red_concrete" : "white_concrete"); put(159, 115, z, "lantern"); } for (int z = -133; z <= -129; z++) put(159, 114, z, "~spruce_leaves*4|red_concrete|ochre_froglight"); put(159, 114, -131, "red_concrete"); Txt.hang(w, 159, 113, -131, "east", "spruce", "white", true, "雪橇滑道", "乘船下滑", "直达市集");
        boat(160.5, 110, -130.5, 90, "spruce"); boat(162.5, 110, -132.0, 90, "birch"); Meta.add("game", "雪橇滑道", 162.5, 110, -129.5, 90, "乘船沿冰道滑到节庆草坪北侧，长约 " + Math.round(s.length) + " 格，落差 25 格；沿山丘盘道返回起点");
    }

    // ---------- 雪球场 ----------
    static void snowball() {
        int Y = 67; int[][] fort = {{60, 87, 1}, {80, 97, -1}}; for (int[] q : fort) { String c = q[2] > 0 ? "red" : "blue"; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { int x = q[0] + a, z = q[1] + b; if (g.hi(x, z) != Y) continue; boolean wall = Math.max(Math.abs(a), Math.abs(b)) == 3 && !(a * q[2] == -3 && Math.abs(b) <= 1); for (int y = 1; y <= 4; y++) put(x, Y + y, z, "air"); put(x, Y, z, "snow_block"); if (wall) { put(x, Y + 1, z, "snow_block"); if ((a + b & 1) == 0) put(x, Y + 2, z, "packed_ice"); } } for (int y = 1; y <= 4; y++) put(q[0], Y + y, q[1] - 2, "spruce_fence"); put(q[0], Y + 5, q[1] - 2, c + "_wool"); put(q[0], Y + 4, q[1] - 1, c + "_wool"); put(q[0], Y + 5, q[1] - 1, c + "_wool"); int bx = q[0], bz = q[1] + 2; put(bx, Y + 1, bz, "barrel[facing=up]"); StringBuilder it = new StringBuilder(); for (int i = 0; i < 27; i++) it.append(i > 0 ? "," : "").append("{Slot:").append(i).append("b,id:\"minecraft:snowball\",count:16}"); w.nbt(bx, Y + 1, bz, "{id:\"minecraft:barrel\",Items:[" + it + "]}"); }
        int[][] walls = {{66, 84, 1}, {68, 92, 0}, {64, 97, 1}, {74, 89, 0}, {74, 99, 1}, {72, 81, 1}, {80, 88, 1}, {68, 101, 0}}; for (int[] q : walls) for (int i = -1; i <= 1; i++) { int x = q[0] + (q[2] == 1 ? 0 : i), z = q[1] + (q[2] == 1 ? i : 0); if (g.hi(x, z) != Y || G.name(g.get(x, Y + 1, z)).contains("log") || G.name(g.get(x, Y, z)).matches(".*(mud|slab|cobble).*")) continue; put(x, Y + 1, z, "snow_block"); if (i != 0) put(x, Y + 2, z, "snow_block"); }
        Txt.stand(w, 84, Y + 1, 102, "south", "spruce", "white", true, "雪球场", "红蓝两队对攻", "木桶里取雪球"); Meta.add("game", "雪球场", 71.5, Y + 1, 95.5, -120, "红蓝两座雪堡与矮雪墙，木桶内备有雪球");
    }
}
