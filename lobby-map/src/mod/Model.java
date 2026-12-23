package mod;

import lobby.*;

/** 游客中心沙盘：读取成图后的高度与地表，按 1:22 缩成 23×23 格立体模型。须在全部场景完成后执行。 */
public final class Model {
    static final int N = 23, S = 22, CX = 0, CZ = -32;
    public static void after(G g, Terrain t) {
        boolean[][] rail = new boolean[N][N]; Spline r = Plan.rail(); for (int k = 0; k < r.n; k++) { int i = cell(r.x[k], CX), j = cell(r.z[k], CZ); if (i >= 0 && j >= 0 && i < N && j < N) rail[i][j] = true; }
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) {
            int wx0 = CX + (i - N / 2) * S - S / 2, wz0 = CZ + (j - N / 2) * S - S / 2, n = 0, land = 0, tree = 0, roof = 0, rock = 0, sand = 0, river = 0, teal = 0, pave = 0; double h = 0;
            for (int a = 1; a < S; a += 2) for (int b = 1; b < S; b += 2) {
                int x = wx0 + a, z = wz0 + b; if (!G.in(x, z)) continue; n++; int c = G.col(x, z); if (t.coast[c] <= 0 && g.hi(x, z) < 63) continue; land++; h += g.hi(x, z); if (t.water[c] > 0) river++;
                int y = g.top(x, z); String m = G.name(g.get(x, y, z)); if (m.contains("leaves")) tree++; else if (m.contains("oxidized") || m.contains("weathered")) teal++; else if (m.matches("(acacia|waxed_cut_copper|brick|granite|mangrove|cherry).*(stairs|slab|planks|copper|bricks|granite)")) roof++; else if (m.contains("sand") && y < 68) sand++; else if ((g.occ(x, z) & G.PLAZA) != 0) pave++; else if (m.matches("stone|andesite|tuff|cobblestone|mossy_cobblestone")) rock++;
            }
            int mx = -33 + (i - N / 2), mz = -73 + (j - N / 2), y = 83; if (land < n * .32) { boolean isle = land > n * .05; g.set(mx, y, mz, isle ? "sandstone" : "light_blue_concrete"); g.set(mx, y + 1, mz, isle ? "moss_carpet" : "air"); continue; }
            int half = Math.max(1, (int) Math.round(Math.pow(Math.max(0, h / land - 62) / 108, .7) * 11)); boolean water = river > 26, town = roof > 8, hall = teal > 14; if (water || town || rail[i][j]) half = half / 2 * 2; int full = half / 2, up = y + full + 1;
            String top = hall ? "smooth_quartz" : water ? "light_blue_concrete" : sand > land * .4 ? "smooth_sandstone" : pave > land * .3 ? "polished_diorite" : rock > land * .4 ? "stone" : "moss_block", body = rock > land * .3 ? "stone" : hall ? "smooth_quartz" : "packed_mud"; for (int k = 0; k <= full; k++) g.set(mx, y + k, mz, k == full ? top : body);
            if (hall) { g.set(mx, up, mz, "smooth_quartz"); g.set(mx, up + 1, mz, teal > 60 ? "waxed_oxidized_cut_copper" : "waxed_oxidized_cut_copper_slab"); if (cell(0, CX) == i && cell(-82, CZ) == j) { g.set(mx, up + 2, mz, "waxed_oxidized_cut_copper"); g.set(mx, up + 3, mz, "gold_block"); } }
            else if (rail[i][j]) g.set(mx, up, mz, "red_carpet");
            else if (town) { if ((i * 5 + j * 3) % 4 != 0) { g.set(mx, up, mz, "white_concrete"); g.set(mx, up + 1, mz, (i + j) % 2 == 0 ? "acacia_slab" : "brick_slab"); } else g.set(mx, up, mz, "flowering_azalea"); }
            else if ((half & 1) == 1 && !top.equals("moss_block") && !water) g.set(mx, up, mz, top.equals("stone") ? "stone_slab" : top.equals("smooth_sandstone") ? "smooth_sandstone_slab" : "polished_diorite_slab");
            else if (top.equals("moss_block")) g.set(mx, up, mz, tree > land * .5 ? (i * 7 + j * 5) % 3 == 0 ? "fern" : "azalea" : tree > land * .2 ? "fern" : "moss_carpet");
        }
        marks(g);
    }
    static int cell(double v, int c) { return (int) Math.floor((v - c + S / 2.0) / S) + N / 2; }
    /** 主要地点的灯签与名称。 */
    static void marks(G g) {
        Object[][] m = {{"主楼", 0, -82}, {"出生广场", 0, 4}, {"集市小镇", 92, 34}, {"港湾", 122, 121}, {"灯塔", 210, 180}, {"热气球起点", 188, -118}, {"节庆草坪", 97, -74}, {"瀑布跑酷", -98, -170}, {"树篱迷宫", -114, -56}, {"射箭场", -196, 48}, {"海湾酒店", -152, 124}, {"沙滩", -20, 134}};
        for (Object[] q : m) { double x = (((int) q[1]) - CX) / (double) S - 33 + .5, z = (((int) q[2]) - CZ) / (double) S - 73 + .5; int ix = (int) Math.floor(x), iz = (int) Math.floor(z), y = 82; for (int k = 83; k < 94; k++) if (!g.air(ix, k, iz)) y = k; String n = G.name(g.get(ix, y, iz)); if (n.matches("fern|azalea|short_grass|moss_carpet")) { g.set(ix, y, iz, "end_rod[facing=up]"); } else if (!n.endsWith("_slab")) { y++; g.set(ix, y, iz, "end_rod[facing=up]"); } Txt.label(g, ix + .5, y + 1.15, iz + .5, Double.NaN, .62, "white", 0x70000000, (String) q[0]); }
    }
}
