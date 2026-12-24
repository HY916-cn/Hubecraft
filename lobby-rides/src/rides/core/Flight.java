package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;

/** 热气球航线：经过各点的平滑曲线，两只气球对飞，中途各自靠右错开。 */
public final class Flight {
    static final int N = 1200;
    final Vector3d[] p = new Vector3d[N + 1]; final double[] s = new double[N + 1]; final double yawA, yawB;
    public final double length, side;

    /** via 为吊篮底部中心依次经过的点；yawA、yawB 为两端停靠时吊篮开口的朝向（度，按游戏 yaw）；side 为交会处各自偏移的格数。 */
    public Flight(double[][] via, double yawA, double yawB, double side) {
        this.side = side; this.yawA = yawA; double d = (yawB - yawA) % 360; if (d > 180) d -= 360; if (d < -180) d += 360; this.yawB = yawA + d; int m = via.length - 1;
        double[] k = new double[m + 1]; for (int i = 1; i <= m; i++) k[i] = k[i - 1] + Math.sqrt(dist(via[i], via[i - 1]));
        for (int j = 0; j <= N; j++) {
            double t = k[m] * j / N; int i = 0; while (i < m - 1 && t > k[i + 1]) i++;
            double[] a = i > 0 ? via[i - 1] : mirror(via[0], via[1]), b = via[i], c = via[i + 1], e = i < m - 1 ? via[i + 2] : mirror(via[m], via[m - 1]);
            double k0 = i > 0 ? k[i - 1] : k[0] - (k[1] - k[0]), k3 = i < m - 1 ? k[i + 2] : k[m] + (k[m] - k[m - 1]); p[j] = catmull(a, b, c, e, k0, k[i], k[i + 1], k3, t);
            s[j] = j == 0 ? 0 : s[j - 1] + p[j].distance(p[j - 1]);
        }
        length = s[N];
    }

    static double dist(double[] a, double[] b) { return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])); }
    static double[] mirror(double[] a, double[] b) { return new double[]{2 * a[0] - b[0], 2 * a[1] - b[1], 2 * a[2] - b[2]}; }
    static Vector3d catmull(double[] a, double[] b, double[] c, double[] e, double k0, double k1, double k2, double k3, double t) {
        double[] o = new double[3];
        for (int i = 0; i < 3; i++) {
            double a1 = lin(a[i], b[i], k0, k1, t), a2 = lin(b[i], c[i], k1, k2, t), a3 = lin(c[i], e[i], k2, k3, t);
            o[i] = lin(lin(a1, a2, k0, k2, t), lin(a2, a3, k1, k3, t), k1, k2, t);
        }
        return new Vector3d(o[0], o[1], o[2]);
    }
    static double lin(double a, double b, double t0, double t1, double t) { return a + (b - a) * (t - t0) / (t1 - t0); }

    Vector3d along(double d) {
        d = Math.max(0, Math.min(length, d)); int lo = 0, hi = N; while (hi - lo > 1) { int m = (lo + hi) / 2; if (s[m] <= d) lo = m; else hi = m; }
        return new Vector3d(p[lo]).lerp(p[hi], (d - s[lo]) / Math.max(1e-9, s[hi] - s[lo]));
    }

    /** 全程进度 u（0 起飞，1 着陆），两端各用 ramp 的时间缓起缓停。 */
    static double ease(double u, double ramp) { u = Math.max(0, Math.min(1, u)); return Timetable.travel(u, 1, 1 / (1 - ramp), ramp); }

    /** back 为真时从终点飞回起点。 */
    public Pose at(double u, boolean back) {
        double q = ease(u, .16), d = (back ? 1 - q : q) * length; Vector3d a = along(d), t = along(d + 1).sub(along(d - 1)); t.y = 0;
        double h = t.length(), k = h < 1e-6 ? 0 : side * Math.pow(Math.sin(Math.PI * q), 2) * (back ? -1 : 1) / h;
        a.x -= t.z * k; a.z += t.x * k;
        double w = back ? 1 - q : q, yaw = yawA + (yawB - yawA) * w * w * (3 - 2 * w);
        return new Pose(a, new Quaternionf().rotationY((float) Math.toRadians(-yaw)));
    }
}
