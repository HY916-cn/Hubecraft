package mod;

import lobby.*;
import java.util.*;

/** 导览系统：出生亭两侧地图墙、路口指路牌、广场出口标题。地图画面由 lobby.MapArt 在存档写出时生成。 */
public final class Guide {
    static G g; static Pen w;
    /** 目的地：名称与该路口处的行进方向。 */
    record To(String name, double dx, double dz) {}
    static To to(String n, double dx, double dz) { double l = Math.hypot(dx, dz); return new To(n, dx / l, dz / l); }

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); board(-1, 0); board(1, 6); posts(); titles(); props();
    }

    // ---------- 地图墙：3×2 张地图，贴在圆亭 ±45° 立柱前，面向出生点 ----------
    static void board(int s, int id) {
        int cx = 8 * s, z = -2, y = 81; for (int dx = -1; dx <= 1; dx++) { g.set(cx + dx, y, z, "smooth_sandstone"); for (int k = 1; k <= 2; k++) g.set(cx + dx, y + k, z, "smooth_quartz"); g.set(cx + dx, y + 3, z, "waxed_oxidized_cut_copper_slab"); g.set(cx + dx, y, z + 1, "smooth_quartz_slab"); }
        for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) Txt.frame(w, cx - 1 + i, y + 2 - k, z + 1, "south", "{id:\"minecraft:filled_map\",count:1,components:{\"minecraft:map_id\":" + (id + k * 3 + i) + "}}", false);
        Txt.label(g, cx + .5, y + 3.62, z + .5, 0, 1.1, "gold", 0x60000000, s < 0 ? "海岛导览图" : "交通与玩法");
    }

    // ---------- 指路牌 ----------
    static void post(int x, int z, To... d) {
        int y = g.hi(x, z); if ((g.occ(x, z) & (G.RAIL | G.BUILD)) != 0) { System.err.println("  指路牌位置被占用 " + x + "," + z); return; } while (!g.air(x, y + 1, z) && y < g.hi(x, z) + 2 && G.name(g.get(x, y + 1, z)).endsWith("_slab")) y++;
        for (int k = 1; k <= 6; k++) if (!g.air(x, y + k, z)) g.set(x, y + k, z, G.AIR); g.set(x, y + 1, z, "chiseled_stone_bricks"); for (int k = 2; k <= 4; k++) g.set(x, y + k, z, "stripped_dark_oak_log[axis=y]"); g.set(x, y + 5, z, "lantern"); g.mark(x, z, G.KEEP);
        String[] f = {"south", "north", "east", "west"}; int[][] n = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}}; for (int i = 0; i < 4; i++) { double lx = -n[i][0], lz = -n[i][1], rx = -lz, rz = lx; List<String> l = new ArrayList<>(); for (To q : d) { double fw = q.dx * lx + q.dz * lz, r = q.dx * rx + q.dz * rz; if (fw > .72) l.add("↑ " + q.name); else if (Math.abs(r) > .45 && fw > -.75) l.add(r > 0 ? q.name + " →" : "← " + q.name); } if (l.isEmpty()) continue; int sx = x + n[i][0], sz = z + n[i][1]; while (l.size() > 4) { int m = Math.min(4, l.size() - 4); sign(sx, y + 4, sz, f[i], l.subList(0, m)); l = new ArrayList<>(l.subList(m, l.size())); } sign(sx, y + 3, sz, f[i], l); }
    }
    static void sign(int x, int y, int z, String f, List<String> l) { if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); String[] a = new String[4]; Arrays.fill(a, ""); int o = l.size() <= 2 ? 1 : 0; for (int i = 0; i < l.size(); i++) a[i + o] = l.get(i); Txt.wall(w, x, y, z, f, "spruce", "white", true, a); }

    /** 可直接游玩的道具：划船起点的四艘船，射箭场木桶里的弓、弩与箭。 */
    static void props() {
        String[] wood = {"oak", "spruce", "birch", "cherry"}; for (int i = 0; i < 4; i++) g.ents.add("{id:\"minecraft:" + wood[i] + "_boat\",Pos:[142.5d,62.52d," + (148.5 + i * 2) + "d],Rotation:[-90f,0f],Tags:[\"lobby_boat\"],Invulnerable:1b}");
        for (int x = -210; x <= -189; x++) for (int y = 84; y <= 90; y++) if (G.name(g.get(x, y, 40)).equals("barrel")) { StringBuilder it = new StringBuilder(); for (int k = 0; k < 27; k++) it.append(k > 0 ? "," : "").append("{Slot:").append(k).append("b,id:\"minecraft:").append(k > 8 ? "arrow" : k % 3 == 2 ? "crossbow" : "bow").append("\",count:").append(k > 8 ? 64 : 1).append("}"); w.nbt(x, y, 40, "{id:\"minecraft:barrel\",Items:[" + it + "]}"); }
    }

    static void posts() {
        post(40, 13, to("集市弯街", 1, .15), to("出生广场", -1, 0), to("港湾码头", 1, .4)); post(-40, 13, to("河谷森林", -1, 0), to("出生广场", 1, 0), to("主楼大厅", .6, -1));
        post(-35, 24, to("河岸步道", -.7, .7), to("沙滩", -.5, .9), to("出生广场", 1, -.6)); post(59, -34, to("山坡上街", 1, .1), to("节庆草坪", .8, -1), to("主楼大厅", -1, -.2), to("出生广场", -1, .6));
        post(-103, 11, to("林谷站", -1, -.4), to("树篱迷宫", -.6, -1), to("西岸村舍", -.3, 1), to("出生广场", 1, 0)); post(-131, -29, to("森林营地", -1, .1), to("射箭场", -1, .3), to("树篱迷宫", .5, -1), to("玻璃温室", .3, -1), to("出生广场", .7, .8));
        post(-140, -52, to("树篱迷宫", 1, 0), to("玻璃温室", .5, -1), to("林谷站", -.2, 1)); post(-119, 110, to("海湾酒店", -1, .1), to("沙滩站", -.5, -1), to("栈桥摩天轮", 1, .1), to("西岸村舍", .1, -1));
        post(-56, 112, to("栈桥摩天轮", 1, .1), to("沙滩", 0, 1), to("海湾酒店", -1, 0), to("河岸步道", -.1, -1)); post(16, 114, to("出生广场", -.2, -1), to("中央车站", .3, -1), to("沙滩栈桥", -.6, 1), to("港湾码头", 1, 0), to("海湾酒店", -1, 0));
        post(108, 113, to("集市弯街", 0, -1), to("钟楼游戏厅", .2, -1), to("港湾站", .5, -1), to("灯塔跳水", 1, .1), to("沙滩", -1, 0)); post(103, 72, to("集市弯街", -.5, -1), to("港湾码头", .3, 1), to("画廊", 1, -.5), to("音乐厅", 1, -.8));
        post(123, 2, to("轨旁步道", 1, -.8), to("山丘站", 1, -1), to("画廊", .6, 1), to("音乐厅", -1, -.6), to("节庆草坪", -1, -.9)); post(134, -66, to("热气球起点", 1, 0), to("山丘站", 1, .5), to("节庆草坪", -1, -.2), to("山坡上街", .2, 1));
        post(171, 128, to("灯塔跳水", 1, 1), to("港湾码头", -1, -.2)); post(-140, 107, to("海湾酒店", -.6, 1), to("森林营地", -1, -.6), to("沙滩站", 1, -.2), to("沙滩", 1, .8)); post(-178, 58, to("射箭场", -1, -.9), to("风车", -.3, 1), to("海湾酒店", 1, 1), to("森林营地", -.5, -1));
        post(-55, -109, to("后山花园", -.8, -1), to("瀑布跑酷", -.8, -1), to("后花园站", 1, -.6), to("主楼大厅", 1, .2)); post(98, -103, to("后山花园", -.1, -1), to("瀑布跑酷", -.4, -1), to("节庆草坪", 0, 1)); post(-192, 129, to("热气球终点", -1, .9), to("海湾酒店", 1, -.4), to("沙滩", 1, -.6));
    }
    /** 广场出口的悬浮标题。 */
    static void titles() {
        Object[][] e = {{36.5, 83.6, 7.5, "集市小镇", "gold"}, {-35.5, 83.6, 7.5, "河谷森林", "green"}, {-30.5, 83.4, 24.5, "河岸步道", "aqua"}, {.5, 83.4, 42.5, "中央车站 · 沙滩", "aqua"}, {54.5, 83.6, -39.5, "山坡上街 · 节庆草坪", "yellow"}};
        for (Object[] q : e) Txt.label(g, (double) q[0], (double) q[1], (double) q[2], Double.NaN, 1.7, (String) q[4], 0x50000000, (String) q[3]);
    }
}
