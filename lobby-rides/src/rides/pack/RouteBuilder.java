package rides.pack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * 由地图的《环岛轨道中心线.csv》算出列车行驶线。
 * 轨道方块每半格一级台阶，行驶高度取贴着台阶顶面的最平顺曲线：任何位置都不低于轨面，平直路段正好落在轨面上。
 */
final class RouteBuilder {
    static String build(Path csv) throws IOException {
        List<double[]> l = new ArrayList<>();
        for (String s : Files.readAllLines(csv, StandardCharsets.UTF_8).subList(1, (int) Files.lines(csv).count())) { String[] p = s.split(","); l.add(new double[]{Double.parseDouble(p[2]), Double.parseDouble(p[3]), Double.parseDouble(p[4])}); }
        int n = l.size(); double[] x = smooth(l, 0), z = smooth(l, 2), top = new double[n], h = new double[n];
        for (int i = 0; i < n; i++) { top[i] = -1e9; for (int k = -3; k <= 3; k++) top[i] = Math.max(top[i], l.get(Math.floorMod(i + k, n))[1]); h[i] = top[i]; }
        double load = 5e-5; for (int it = 0; it < 40000; it++) for (int i = 0; i < n; i++) h[i] = Math.max(top[i], (4 * (h[(i + n - 1) % n] + h[(i + 1) % n]) - h[(i + n - 2) % n] - h[(i + 2) % n]) / 6 - load / 6);
        StringBuilder b = new StringBuilder(); for (int i = 0; i < n; i++) b.append(String.format(Locale.ROOT, "%.4f,%.4f,%.4f%n", x[i], h[i], z[i]));
        return b.toString();
    }
    /** 坐标表只有两位小数，做一次窄窗平滑去掉取整抖动。 */
    static double[] smooth(List<double[]> l, int c) {
        int n = l.size(); double[] o = new double[n]; double[] w = {.06, .24, .4, .24, .06};
        for (int i = 0; i < n; i++) for (int k = -2; k <= 2; k++) o[i] += w[k + 2] * l.get(Math.floorMod(i + k, n))[c];
        return o;
    }
}
