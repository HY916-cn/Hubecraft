package mod;

import lobby.*;
import java.util.*;

/** 导览系统：出生圆亭里的海岛地图与各岔路口的方向牌。牌面由 lobby.Board 在存档写出时绘制。 */
public final class Guide {
    static G g; static Pen w;
    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); map(); turns(); columns(); blades(); flags(t); props();
    }

    // ---------- 圆亭内西侧的地图墙：正面海岛地图，背面度假岛徽记 ----------
    static void map() {
        int y = g.hi(-6, 0) + 1; for (int z = -4; z <= 2; z++) { boolean end = z == -4 || z == 2; w.set(-6, y, z, end ? "chiseled_quartz_block" : "cut_sandstone"); w.fill(-6, y + 1, z, -6, y + 4, z, end ? "quartz_pillar" : "smooth_quartz"); w.set(-6, y + 5, z, end ? "chiseled_quartz_block" : "smooth_quartz"); w.set(-6, y + 6, z, "waxed_oxidized_cut_copper_slab"); }
        Board.at(g, -5, y + 1, 1, "east", "海岛地图", "出生点", 5, 4); Board.at(g, -7, y + 1, -2, "west", "徽记", "度假岛", 3, 4);
    }

    // ---------- 岔路口的方向牌 ----------
    static void turns() {
        Board.way(g, 61, -44, "west", "城区", false, "← 节庆草坪", "山坡街 →");
        Board.way(g, -113, 7, "east", "山林", false, "树篱迷宫 →", "← 海湾酒店");
        Board.way(g, -113, 122, "north", "海滨", true, "← 沙滩", "海湾酒店 →");
        Board.way(g, -12, 122, "north", "海滨", true, "海湾酒店 →", "沙滩站 →", "← 港湾", "← 灯塔");
        Board.way(g, 123, 121, "north", "海滨", true, "← 灯塔", "沙滩 →");
        Board.way(g, 141, -78, "west", "山林", false, "↑ 热气球", "山坡街 →");
        Board.way(g, 0, -124, "south", "城区", false, "← 瀑布跑酷", "后花园站 →");
    }

    // ---------- 海报柱、店面圆章与挂旗：只有图画 ----------
    static void columns() {
        Board.column(g, 13, 98, "沙滩", "摩天轮", "集市小镇", "海湾酒店"); Board.column(g, -14, 98, "灯塔", "热气球", "瀑布跑酷", "列车");
        Board.column(g, 86, 54, "港湾", "热气球", "酒庄", "灯塔"); Board.column(g, -57, 109, "摩天轮", "海湾酒店", "森林营地", "港湾");
        Board.column(g, 57, -52, "瀑布跑酷", "列车", "热气球", "集市小镇"); Board.column(g, 119, -3, "酒庄", "树篱迷宫", "热气球", "沙滩");
    }
    static final List<String> SHOP = List.of("花店", "咖啡馆", "书店", "玩具店", "客栈", "音乐厅", "画廊", "游戏厅", "冰淇淋店", "海鲜餐厅");
    static final Object[][] SPOT = {{"书店", 94, 83, 31}, {"音乐厅", 96, 88, -23}, {"画廊", 129, 86, 28}};
    /** 每家店的招牌旁垂直挑出一枚小圆章，沿街走来先看见图案；就近找靠墙的一格，圆章左右与下方空着，店内外的盆花、灯具让开。 */
    static void blades() {
        for (Board.Placed b : List.copyOf(Board.PLACED)) { if (!b.kind().equals("招牌") || !SHOP.contains(b.name())) continue; Object[] at = Arrays.stream(SPOT).filter(q -> q[0].equals(b.name())).findFirst().orElse(null); if (at != null) { Board.blade(g, (int) at[1], (int) at[2], (int) at[3], b.f(), b.name()); continue; } int[] r = Board.right(b.f()), n = Board.ahead(b.f()); boolean ok = false;
            for (int d = 0; d <= 3 && !ok; d++) for (int y = b.y() + b.h() - 1; y >= b.y() - 1 && !ok; y--) for (int e = 0; e < 2 && !ok; e++) { int i = e == 0 ? -1 - d : b.w() + 1 + d, x = b.x() + r[0] * i, z = b.z() + r[1] * i, u = x - r[0], v = z - r[1]; ok = g.air(x, y, z) && g.air(u, y, v) && (g.air(x, y + 1, z) || g.air(u, y + 1, v)) && (g.air(x, y - 1, z) || g.air(u, y - 1, v)); if (!ok) continue; int c = 0; for (int[] q : new int[][]{{x, z}, {u, v}}) if (g.get(q[0] - n[0], y, q[1] - n[1]).isSolidRender() && g.get(q[0] - n[0], y + 1, q[1] - n[1]).isSolidRender()) c++; if (c == 0) { ok = false; continue; } Board.blade(g, x, y, z, b.f(), b.name()); }
            if (!ok) System.err.println("  店面圆章无处可挂 " + b.name()); }
    }
    /** 滨海大道两侧相间的挂旗，旗面朝向来往两个方向；中轴台阶两侧为度假岛旗。 */
    static void flags(Terrain t) {
        for (int s = -1; s <= 1; s += 2) for (int z : new int[]{64, 88}) Board.mast(g, 12 * s, z, "south", s, "度假岛");
        String[] name = {"海湾酒店", "摩天轮", "热气球", "港湾", "灯塔"}; Plan.Road q = null; for (Plan.Road o : Plan.ROADS) if (o.id.equals("promenade")) q = o; int c = 0, side = 1;
        for (double s = 78; s < q.sp.n / 2.0 - 40; s += 21) for (double a = 0; a <= 8; a += .5) { boolean done = false; for (int v = 0; v < 4 && !done; v++) { int k = (int) ((s + (v % 2 == 0 ? a : -a)) * 2), sd = v < 2 ? side : -side; for (double o = q.w / 2 + .8; o <= q.w / 2 + 2.4 && !done; o += .4) { int x = (int) Math.floor(q.sp.x[k] - q.sp.dz[k] * sd * o), z = (int) Math.floor(q.sp.z[k] + q.sp.dx[k] * sd * o); if (!open(x, z, q.sp.y[k])) continue; Board.mast(g, x, z, "east", sd > 0 ? 1 : -1, name[c++ % name.length]); side = -sd; done = true; } } if (done) break; }
    }
    /** 可立旗杆的空地：不占路面与水面，头顶六格无物，离灯具三格、离牌面六格、离路牌与街区牌十五格以上，也不立在牌面正前方。 */
    static boolean open(int x, int z, double road) {
        for (int i = 0; i <= 1; i++) if ((g.occ(x + i, z) & (G.ROAD | G.RAIL | G.WATER | G.BUILD | G.BRIDGE)) != 0) return false; int h = Board.floor(g, x, z); if (Math.abs(h - road) > 1.6 || Board.floor(g, x + 1, z) != h) return false; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int y = h + 1; y <= h + 7; y++) if (!g.air(x + i, y, z + j) && !(y < h + 3 && Board.plant(g, x + i, y, z + j)) && !(y == h + 1 && i * i + j * j > 0)) return false;
        for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) for (int y = h + 1; y <= h + 6; y++) if (G.name(g.get(x + i, y, z + j)).equals("lantern")) return false; for (int[] b : Board.cells()) if (Math.abs(b[0] - x) + Math.abs(b[2] - z) < 7) return false; for (Board.Placed b : Board.PLACED) if (b.kind().matches("方向|街区|海岛地图") && Math.hypot(b.x() - x, b.z() - z) < 15) return false; for (int y = h + 1; y <= h + 6; y++) if (Board.faces(x, y, z) || Board.faces(x + 1, y, z)) return false; return true;
    }

    /** 可直接游玩的道具：划船起点的四艘船，射箭场木桶里的弓、弩与箭。 */
    static void props() {
        String[] wood = {"oak", "spruce", "birch", "cherry"}; for (int i = 0; i < 4; i++) g.ents.add("{id:\"minecraft:" + wood[i] + "_boat\",Pos:[142.5d,62.52d," + (148.5 + i * 2) + "d],Rotation:[-90f,0f],Tags:[\"lobby_boat\"],Invulnerable:1b}");
        for (int x = -210; x <= -189; x++) for (int y = 84; y <= 90; y++) if (G.name(g.get(x, y, 40)).equals("barrel")) { StringBuilder it = new StringBuilder(); for (int k = 0; k < 27; k++) it.append(k > 0 ? "," : "").append("{Slot:").append(k).append("b,id:\"minecraft:").append(k > 8 ? "arrow" : k % 3 == 2 ? "crossbow" : "bow").append("\",count:").append(k > 8 ? 64 : 1).append("}"); w.nbt(x, y, 40, "{id:\"minecraft:barrel\",Items:[" + it + "]}"); }
    }
}
