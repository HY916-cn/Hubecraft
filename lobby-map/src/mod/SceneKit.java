package mod;

import lobby.*;

/** 沿路小景公用：选位核对、占地登记与地面高度。各区小景只在核对通过的空地上摆放。 */
final class SceneKit {
    static final int BUSY = G.ROAD | G.BUILD | G.RAIL | G.WATER | G.BRIDGE | G.TUNNEL;
    /** 七处节庆预留区（坐标表第 11 节）与冬日版溜冰场，小景一律让开：x0,z0,x1,z1。 */
    static final int[][] RESERVE = {{66, -101, 128, -47}, {-47, 86, -19, 105}, {-11, -44, 11, -35}, {-58, -38, 56, -34}, {121, 115, 148, 121}, {-20, 32, 22, 37}, {-20, 117, 60, 121}, {-58, 154, -9, 186}};
    static boolean reserved(int x, int z) { for (int[] r : RESERVE) if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) return true; return false; }
    /** 该列最高的实体方块高度，不计花草、地毯与雪层。 */
    static int ground(G g, int x, int z) { return Board.floor(g, x, z); }
    /**
     * 核对 (x0,z0)–(x1,z1) 能否摆放高 h 格的小景：地面高差不超过 slope，不占道路、轨道、水面、建筑与节庆预留区，上方无物，离轨道中心五格半以上，
     * 不压牌面、不挡牌前视线。plaza 为真时允许落在广场与铺装上。不能放时打印原因并返回 false，调用处应整组跳过。
     */
    static boolean fits(G g, Terrain t, String name, int x0, int z0, int x1, int z1, int h, int slope, boolean plaza) {
        int lo = 999, hi = -999; String why = null; for (int x = x0; x <= x1 && why == null; x++) for (int z = z0; z <= z1 && why == null; z++) { int c = G.col(x, z), y = ground(g, x, z), o = g.occ(x, z); lo = Math.min(lo, y); hi = Math.max(hi, y); if ((o & BUSY) != 0) why = "占地标记 " + (o & BUSY) + " 于 " + x + "," + z; else if (reserved(x, z)) why = "节庆预留区 " + x + "," + z; else if (!plaza && (o & G.PLAZA) != 0) why = "广场铺装 " + x + "," + z; else if (t.railF.i[c] >= 0 && t.railF.dist[c] < 5.5) why = "离轨道过近 " + x + "," + z; else for (int v = y + 1; v <= y + h; v++) if (!g.air(x, v, z)) { why = "上方有 " + G.name(g.get(x, v, z)) + " " + x + "," + v + "," + z; break; } }
        if (why == null && hi - lo > slope) why = "高差 " + (hi - lo); if (why == null) for (int[] b : Board.cells()) if (b[0] >= x0 - 1 && b[0] <= x1 + 1 && b[2] >= z0 - 1 && b[2] <= z1 + 1) { why = "紧贴牌面 " + b[0] + "," + b[1] + "," + b[2]; break; }
        if (why == null) for (int x = x0; x <= x1 && why == null; x++) for (int z = z0; z <= z1 && why == null; z++) for (int v = 1; v <= h; v++) if (Board.faces(x, hi + v, z)) { why = "挡住牌前视线 " + x + "," + (hi + v) + "," + z; break; }
        if (why != null) { System.err.println("  小景未放 " + name + "：" + why); return false; } return true;
    }
    /** 登记占地，并在外圈 m 格内不长树木与高草。 */
    static void claim(G g, int x0, int z0, int x1, int z1, int m) { for (int x = x0 - m; x <= x1 + m; x++) for (int z = z0 - m; z <= z1 + m; z++) g.mark(x, z, x >= x0 && x <= x1 && z >= z0 && z <= z1 ? G.BUILD : G.KEEP); }
}
