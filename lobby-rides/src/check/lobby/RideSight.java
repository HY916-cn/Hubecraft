package lobby;

import org.bukkit.util.Transformation;
import org.joml.*;
import rides.core.*;
import java.lang.Math;
import java.util.*;

/**
 * 乘客视野：从座位朝正前方水平看，载具自身与同伴挡住多少画面。眼睛在坐垫上方 1.02 格，竖直视野 70 度，16:9；
 * 地平线带为上下 15 度、左右 40 度。模型按官方代码解析，透明像素不算遮挡。
 */
public final class RideSight {
    public static final double EYE = 1.02; static final int W = 640, H = 360; static final double TV = Math.tan(Math.toRadians(35)), TH = TV * 16 / 9;
    /** 一个面：一角、两条边、贴图与所属乘客（载具自身为 -1）。 */
    private record Quad(double[] o, double[] u, double[] v, int[] px, int w, int h, int who) {}
    private final List<Quad> quads = new ArrayList<>(); private static final int[] SOLID = {-1};

    public void part(Pose pose, Layout.Part p, double twist) {
        Vector3d at = pose.world(p.x(), p.y(), p.z()); Matrix4f m = new Matrix4f().rotate(new Quaternionf(pose.rot()).rotateY((float) twist)).scale(p.size()).rotateY((float) Math.PI).translate(-.5f, -.5f, -.5f); List<RideView.Face> l; synchronized (RideView.CACHE) { l = RideView.model(p.model()); }
        for (RideView.Face f : l) { Vector3f[] v = new Vector3f[4]; for (int i = 0; i < 4; i++) v[i] = m.transformPosition(new Vector3f(f.v()[i])).add((float) at.x, (float) at.y, (float) at.z); quads.add(new Quad(xyz(v[0]), RideView.sub(v[3], v[0]), RideView.sub(v[1], v[0]), f.px(), f.w(), f.h(), -1)); }
    }
    /** 简化外形的一块：方块展示实体的位置与变换。 */
    public void block(Vector3d at, Transformation t) { box(new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z).translate(t.getTranslation()).rotate(t.getLeftRotation()).scale(t.getScale()), 0, 0, 0, 1, 1, 1, -1); }
    /** 坐着的同伴，连同皮肤外层，头转到最占地方的 45 度也算上。 */
    public void rider(Vector3d at, double yaw, int who) {
        double[][] part = {{2, 0, 4, 12, 4, -81, 12, 9}, {-2, 0, 4, 12, 4, -81, 12, -9}, {0, 12, 8, 12, 4, 0, 0, 0}, {6, 12, 4, 12, 4, -36, 22, 0}, {-6, 12, 4, 12, 4, -36, 22, 0}, {0, 24, 8, 8, 8, 0, 0, 0}, {0, 24, 8, 8, 8, 0, 0, 45}};
        for (double[] p : part) box(new Matrix4f().translate((float) at.x, (float) at.y - .6f, (float) at.z).rotate(new Quaternionf().rotationY((float) Math.toRadians(-yaw))).scale(.9375f / 16).translate((float) -p[0], (float) p[6], 0).rotateY((float) Math.toRadians(-p[7])).rotateX((float) Math.toRadians(p[5])).translate(0, (float) (p[1] - p[6]), 0), -p[2] / 2 - .5, -.5, -p[4] / 2 - .5, p[2] / 2 + .5, p[3] + .5, p[4] / 2 + .5, who);
    }
    private void box(Matrix4f m, double x0, double y0, double z0, double x1, double y1, double z1, int who) {
        double[][][] f = {{{x0, y1, z1}, {x1, y1, z1}, {x0, y0, z1}}, {{x1, y1, z0}, {x0, y1, z0}, {x1, y0, z0}}, {{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z1}}, {{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z0}}, {{x0, y1, z0}, {x1, y1, z0}, {x0, y1, z1}}, {{x0, y0, z1}, {x1, y0, z1}, {x0, y0, z0}}};
        for (double[][] t : f) { Vector3f[] v = new Vector3f[3]; for (int i = 0; i < 3; i++) v[i] = m.transformPosition(new Vector3f((float) t[i][0], (float) t[i][1], (float) t[i][2])); quads.add(new Quad(xyz(v[0]), RideView.sub(v[1], v[0]), RideView.sub(v[2], v[0]), SOLID, 1, 1, who)); }
    }
    private static double[] xyz(Vector3f v) { return new double[]{v.x, v.y, v.z}; }

    /** 第 who 位乘客看出去：地平线带与整幅画面各有多大比例被挡住，不计自己的身体。 */
    public double[] look(Vector3d eye, double yaw, int who) {
        boolean[] mask = mask(eye, yaw, who); int all = 0, band = 0, in = 0;
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) { double cu = ((x + .5) / W * 2 - 1) * TH, cv = (1 - (y + .5) / H * 2) * TV; boolean b = Math.abs(Math.toDegrees(Math.atan(cu))) <= 40 && Math.abs(Math.toDegrees(Math.atan(cv / Math.hypot(1, cu)))) <= 15; if (b) in++; if (mask[y * W + x]) { all++; if (b) band++; } }
        return new double[]{band / (double) in, all / (double) (W * H)};
    }
    private boolean[] mask(Vector3d eye, double yaw, int who) {
        double[][] b = Render.basis(yaw, 0); boolean[] mask = new boolean[W * H]; double[] e = {eye.x, eye.y, eye.z};
        for (Quad q : quads) {
            if (q.who == who) continue; double[] n = {q.v[1] * q.u[2] - q.v[2] * q.u[1], q.v[2] * q.u[0] - q.v[0] * q.u[2], q.v[0] * q.u[1] - q.v[1] * q.u[0]}, r = {q.o[0] - e[0], q.o[1] - e[1], q.o[2] - e[2]}; double on = Props.dot(r, n); if (on >= 0) continue;
            // 先算这个面在画面里的范围，越过镜头的边在近处截断
            double x0 = 9e9, y0 = 9e9, x1 = -9e9, y1 = -9e9; double[][] c = new double[4][]; for (int i = 0; i < 4; i++) { double s = i == 1 || i == 2 ? 1 : 0, t = i > 1 ? 1 : 0; double[] d = new double[3]; for (int k = 0; k < 3; k++) d[k] = r[k] + q.u[k] * s + q.v[k] * t; c[i] = new double[]{Props.dot(d, b[1]), Props.dot(d, b[2]), Props.dot(d, b[0])}; }
            for (int i = 0; i < 4; i++) { double[] p = c[i], o = c[(i + 1) % 4]; double[][] ends = {p[2] >= .05 ? p : null, p[2] < .05 != o[2] < .05 ? cut(p, o) : null}; for (double[] d : ends) if (d != null) { double sx = (d[0] / d[2] / TH + 1) / 2 * W, sy = (1 - d[1] / d[2] / TV) / 2 * H; x0 = Math.min(x0, sx); x1 = Math.max(x1, sx); y0 = Math.min(y0, sy); y1 = Math.max(y1, sy); } }
            int ax = (int) Math.max(0, x0 - 1), bx = (int) Math.min(W - 1, x1 + 1), ay = (int) Math.max(0, y0 - 1), by = (int) Math.min(H - 1, y1 + 1); double[][] g = RideView.dual(q.u, q.v);
            for (int y = ay; y <= by; y++) { double cv = (1 - (y + .5) / H * 2) * TV; for (int x = ax; x <= bx; x++) { if (mask[y * W + x]) continue; double cu = ((x + .5) / W * 2 - 1) * TH; double[] d = new double[3]; for (int k = 0; k < 3; k++) d[k] = b[0][k] + b[1][k] * cu + b[2][k] * cv; double dn = Props.dot(d, n); if (dn >= -1e-12) continue; double t = on / dn; if (t < .05) continue; for (int k = 0; k < 3; k++) d[k] = d[k] * t - r[k]; double u = Props.dot(d, g[0]), v = Props.dot(d, g[1]); if (u >= 0 && v >= 0 && u < 1 && v < 1 && q.px[(int) (v * q.h) * q.w + (int) (u * q.w)] >>> 24 >= 26) mask[y * W + x] = true; } }
        }
        return mask;
    }
    private static double[] cut(double[] a, double[] b) { double t = (.05 - a[2]) / (b[2] - a[2]); return new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, .05}; }
}
