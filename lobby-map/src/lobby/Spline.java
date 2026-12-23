package lobby;

import java.util.*;

/** 过控制点的平滑曲线（向心 Catmull-Rom），按 0.5 格等距采样。控制点为 {x, z, y}。 */
public final class Spline {
    public final double[] x, z, y, s, dx, dz; public final int n; public final boolean closed; public final double length;

    public Spline(double[][] p, boolean closed) {
        this.closed = closed; List<double[]> o = new ArrayList<>(); int m = p.length, seg = closed ? m : m - 1;
        for (int i = 0; i < seg; i++) {
            double[] a = at(p, i - 1, closed), b = at(p, i, closed), c = at(p, i + 1, closed), d = at(p, i + 2, closed);
            double t0 = 0, t1 = t0 + k(a, b), t2 = t1 + k(b, c), t3 = t2 + k(c, d); int N = 200;
            for (int j = 0; j < N; j++) { double t = t1 + (t2 - t1) * j / N; o.add(new double[]{cr(a[0], b[0], c[0], d[0], t0, t1, t2, t3, t), cr(a[1], b[1], c[1], d[1], t0, t1, t2, t3, t), yv(b) + (yv(c) - yv(b)) * ss((double) j / N)}); }
        }
        o.add(closed ? o.get(0) : new double[]{p[m - 1][0], p[m - 1][1], yv(p[m - 1])});
        double len = 0; double[] acc = new double[o.size()]; for (int i = 1; i < o.size(); i++) { len += Math.hypot(o.get(i)[0] - o.get(i - 1)[0], o.get(i)[1] - o.get(i - 1)[1]); acc[i] = len; }
        length = len; n = (int) Math.round(len * 2) + (closed ? 0 : 1); x = new double[n]; z = new double[n]; y = new double[n]; s = new double[n]; dx = new double[n]; dz = new double[n]; int j = 0;
        for (int i = 0; i < n; i++) { double q = closed ? len * i / n : len * i / (n - 1); while (j < acc.length - 2 && acc[j + 1] < q) j++; double f = acc[j + 1] > acc[j] ? (q - acc[j]) / (acc[j + 1] - acc[j]) : 0; double[] a = o.get(j), b = o.get(j + 1); x[i] = a[0] + (b[0] - a[0]) * f; z[i] = a[1] + (b[1] - a[1]) * f; y[i] = a[2] + (b[2] - a[2]) * f; s[i] = q; }
        for (int i = 0; i < n; i++) { int a = closed ? (i - 2 + n) % n : Math.max(0, i - 2), b = closed ? (i + 2) % n : Math.min(n - 1, i + 2); double ux = x[b] - x[a], uz = z[b] - z[a], l = Math.hypot(ux, uz); dx[i] = ux / l; dz[i] = uz / l; }
    }
    static double ss(double t) { return t; }
    static double yv(double[] p) { return p.length > 2 ? p[2] : 0; }
    static double[] at(double[][] p, int i, boolean c) { int m = p.length; if (c) return p[Math.floorMod(i, m)]; if (i < 0) return new double[]{2 * p[0][0] - p[1][0], 2 * p[0][1] - p[1][1], yv(p[0])}; if (i >= m) return new double[]{2 * p[m - 1][0] - p[m - 2][0], 2 * p[m - 1][1] - p[m - 2][1], yv(p[m - 1])}; return p[i]; }
    static double k(double[] a, double[] b) { return Math.max(1e-3, Math.sqrt(Math.hypot(a[0] - b[0], a[1] - b[1]))); }
    static double cr(double a, double b, double c, double d, double t0, double t1, double t2, double t3, double t) {
        double A1 = (t1 - t) / (t1 - t0) * a + (t - t0) / (t1 - t0) * b, A2 = (t2 - t) / (t2 - t1) * b + (t - t1) / (t2 - t1) * c, A3 = (t3 - t) / (t3 - t2) * c + (t - t2) / (t3 - t2) * d;
        double B1 = (t2 - t) / (t2 - t0) * A1 + (t - t0) / (t2 - t0) * A2, B2 = (t3 - t) / (t3 - t1) * A2 + (t - t1) / (t3 - t1) * A3; return (t2 - t) / (t2 - t1) * B1 + (t - t1) / (t2 - t1) * B2;
    }

    /** 栅格化后的距离场：dist 距中心线，i 最近采样点，side 左负右正。 */
    public static final class Field { public final float[] dist = new float[G.SX * G.SZ]; public final int[] i = new int[G.SX * G.SZ]; Field() { Arrays.fill(dist, 1e9f); Arrays.fill(i, -1); } }
    public Field field(double rad) { return field(rad, 1); }
    public Field field(double rad, int step) {
        Field f = new Field(); int r = (int) Math.ceil(rad);
        for (int k = 0; k < n; k += step) { int cx = (int) Math.floor(x[k]), cz = (int) Math.floor(z[k]); for (int a = cx - r; a <= cx + r; a++) for (int b = cz - r; b <= cz + r; b++) { if (!G.in(a, b)) continue; double d = Math.hypot(a + .5 - x[k], b + .5 - z[k]); int c = G.col(a, b); if (d < f.dist[c]) { f.dist[c] = (float) d; f.i[c] = k; } } }
        return f;
    }
    public double side(int k, double px, double pz) { return dx[k] * (pz - z[k]) - dz[k] * (px - x[k]); }
    public int nearest(double px, double pz) { int b = 0; double bd = 1e18; for (int i = 0; i < n; i++) { double d = (x[i] - px) * (x[i] - px) + (z[i] - pz) * (z[i] - pz); if (d < bd) { bd = d; b = i; } } return b; }
}
