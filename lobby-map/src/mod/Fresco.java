package mod;

import lobby.*;

/** 墙面壁画：海滩隧道东壁的“从林到海”长卷与西壁的贝壳图谱，音乐厅对面粉墙上的敞廊窗景。 */
public final class Fresco {
    static G g; static Pen w; static final String WALL = "~stone_bricks*5|mossy_stone_bricks|andesite", TRIM = "cut_sandstone";

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); tunnel(); garland();
        // 粉墙：两窗之间五格宽的墙面，画面底边落在矮墙上沿
        Board.at(g, 91, 85, -41, "west", "壁画", "琴声窗景", 5, 3);
    }
    static boolean deck(int x, int z) { return g.get(x, 74, z).isSolidRender() && g.get(x, 75, z).isSolidRender(); }

    /** 铁路台地下的海滩隧道：顶面与两壁整平，砂岩勒脚与立柱，东壁挂六格长卷，西壁挂四格图谱，顶上嵌四盏铜灯。 */
    static void tunnel() {
        for (int x = -119; x <= -113; x++) for (int z = 98; z <= 109; z++) if (deck(x, z)) for (int y = 70; y <= 73; y++) if (g.get(x, y, z).isSolidRender()) g.set(x, y, z, G.AIR);
        for (int z = 99; z <= 104; z++) for (int y = 69; y <= 73; y++) w.set(-120, y, z, z == 99 || z == 104 || y == 69 || y == 73 ? TRIM : WALL);
        for (int z = 103; z <= 109; z++) for (int y = 67; y <= 73; y++) w.set(-112, y, z, z == 103 || y < 70 || y == 73 ? TRIM : WALL);
        for (int[] q : new int[][]{{-118, 102}, {-115, 104}, {-118, 106}, {-115, 108}}) if (deck(q[0], q[1])) w.set(q[0], 74, q[1], "waxed_oxidized_copper_bulb[lit=true]");
        Board.at(g, -113, 70, 104, "west", "壁画", "从林到海", 6, 3); Board.at(g, -119, 70, 103, "east", "壁画", "贝壳图谱", 4, 3);
    }
    /** 隧道北口上沿垂满杜鹃花叶。 */
    static void garland() {
        for (int x = -121; x <= -111; x++) for (int z = 97; z <= 104; z++) { if (!deck(x, z)) continue; for (int[] d : new int[][]{{0, -1}, {1, 0}, {1, -1}}) { int a = x + d[0], b = z + d[1]; if (deck(a, b)) continue; for (int y = 74; y <= 77; y++) if (g.air(a, y, b) && g.rnd(a, y, b, 733) < new double[]{.86, .74, .42, .2}[y - 74]) w.set(a, y, b, "~azalea_leaves[persistent=true]*2|flowering_azalea_leaves[persistent=true]*3"); } }
    }
}
