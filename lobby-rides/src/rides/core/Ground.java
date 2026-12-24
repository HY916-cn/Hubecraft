package rides.core;

import java.util.List;

/** 方块的形状，来自服务器世界或离线网格。 */
public interface Ground {
    /** 玩家的半宽与身高。 */
    double HALF = .3, TALL = 1.8;

    /** (x,y,z) 处方块的碰撞箱 {x0,y0,z0,x1,y1,z1}，世界坐标。 */
    List<double[]> boxes(int x, int y, int z);
    /** 这一格里看得见的外形最高到哪里（世界坐标），空的为 NaN。薄雪、地毯没有碰撞箱却看得见。 */
    double sight(int x, int y, int z);

    /** 这个范围内是否没有碰撞箱。 */
    default boolean free(double x0, double y0, double z0, double x1, double y1, double z1) {
        double e = 1e-4; // 栅栏一类的碰撞箱会高出方块，所以从下面一格查起
        for (int y = cell(y0) - 1; y <= cell(y1); y++) for (int x = cell(x0); x <= cell(x1); x++) for (int z = cell(z0); z <= cell(z1); z++)
            for (double[] b : boxes(x, y, z)) if (b[0] < x1 - e && b[3] > x0 + e && b[1] < y1 - e && b[4] > y0 + e && b[2] < z1 - e && b[5] > z0 + e) return false;
        return true;
    }

    /** 玩家在这里是否不与任何方块重叠。 */
    default boolean fits(double x, double y, double z) { return free(x - HALF, y, z - HALF, x + HALF, y + TALL, z + HALF); }

    /** 以 (x,z) 为中心、半宽 r 的范围正下方，lo 与 hi 之间最高的台面，没有则为 NaN。 */
    default double top(double x, double z, double r, double lo, double hi) {
        double best = Double.NaN;
        for (int y = cell(lo) - 1; y <= cell(hi); y++) for (int i = cell(x - r); i <= cell(x + r); i++) for (int k = cell(z - r); k <= cell(z + r); k++)
            for (double[] b : boxes(i, y, k)) if (b[0] <= x + r && x - r <= b[3] && b[2] <= z + r && z - r <= b[5] && b[4] >= lo && b[4] <= hi && !(b[4] <= best)) best = b[4];
        return best;
    }

    /** 玩家站在这里时脚底的高度，站不下或脚下没有台面则为 NaN。 */
    default double stand(double x, double z, double lo, double hi) { double y = top(x, z, HALF - 1e-3, lo, hi); return !Double.isNaN(y) && fits(x, y, z) ? y : Double.NaN; }

    static int cell(double v) { return (int) Math.floor(v); }
}
