package rides.pack;

import java.util.*;

/**
 * 一个展示实体的模型，由长方体拼成。坐标单位为格：x 左、y 上、z 前；原点 (ox,oy,oz) 对应实体所在位置。
 * 面的编号：0 右(-x)、1 左(+x)、2 下、3 上、4 后(-z)、5 前(+z)。
 */
public final class Mesh {
    public static final class Box {
        public final double[] a, b, o = new double[3]; public char axis; public double deg; public final Mat[] mat = new Mat[6]; public int glow; public double density = 16; public boolean ghost; Object part;
        Box(Mat m, double x0, double y0, double z0, double x1, double y1, double z1) { a = new double[]{Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)}; b = new double[]{Math.max(x0, x1), Math.max(y0, y1), Math.max(z0, z1)}; Arrays.fill(mat, m); }
        /** 绕经过 (x,y,z) 的轴旋转，角度须为 22.5 的倍数；超过 45 度的部分换算成长方体自身的转向。 */
        Box rot(char ax, double d, double x, double y, double z) {
            o[0] = x; o[1] = y; o[2] = z; axis = ax; d %= 360; if (d > 180) d -= 360; if (d <= -180) d += 360;
            while (d > 45) { quarter(1); d -= 90; } while (d < -45) { quarter(-1); d += 90; } deg = d; if (d == 0) axis = 0; return this;
        }
        /** 再绕模型原点的同一轴转 d 度，用于把已有零件整体摆到圆周上。 */
        Box rot2(double d) { if (axis == 0) return rot('z', d, 0, 0, 0); double r = Math.toRadians(d), c = Math.cos(r), s = Math.sin(r), t = deg + d; int u = axis == 'x' ? 1 : axis == 'y' ? 2 : 0, v = axis == 'x' ? 2 : axis == 'y' ? 0 : 1; double nu = o[u] * c - o[v] * s - o[u], nv = o[u] * s + o[v] * c - o[v]; a[u] += nu; b[u] += nu; a[v] += nv; b[v] += nv; return rot(axis, t, axis == 'x' ? 0 : o[0] + (u == 0 ? nu : v == 0 ? nv : 0), axis == 'y' ? 0 : o[1] + (u == 1 ? nu : v == 1 ? nv : 0), axis == 'z' ? 0 : o[2] + (u == 2 ? nu : v == 2 ? nv : 0)); }
        private void quarter(int s) {
            int u = axis == 'x' ? 1 : axis == 'y' ? 2 : 0, v = axis == 'x' ? 2 : axis == 'y' ? 0 : 1;
            double a0 = a[u] - o[u], a1 = b[u] - o[u], b0 = a[v] - o[v], b1 = b[v] - o[v];
            // (u,v) → (-v,u)·s
            double[] nu = s > 0 ? new double[]{-b1, -b0} : new double[]{b0, b1}, nv = s > 0 ? new double[]{a0, a1} : new double[]{-a1, -a0};
            a[u] = o[u] + nu[0]; b[u] = o[u] + nu[1]; a[v] = o[v] + nv[0]; b[v] = o[v] + nv[1];
            Mat un = mat[2 * u], up = mat[2 * u + 1], vn = mat[2 * v], vp = mat[2 * v + 1];
            if (s > 0) { mat[2 * v + 1] = up; mat[2 * v] = un; mat[2 * u] = vp; mat[2 * u + 1] = vn; } else { mat[2 * v] = up; mat[2 * v + 1] = un; mat[2 * u + 1] = vp; mat[2 * u] = vn; }
        }
        Box face(Mat m, int... f) { for (int i : f) mat[i] = m; return this; }
        /** 只保留列出的面。 */
        Box only(int... f) { for (int i = 0; i < 6; i++) { boolean k = false; for (int j : f) k |= i == j; if (!k) mat[i] = null; } return this; }
        Box glow(int l) { glow = l; return this; }
        Box density(double d) { density = d; return this; }
        /** 不参与遮挡计算（布料、玻璃等带透明的面）。 */
        Box ghost() { ghost = true; return this; }
        /** 把长方体旋转前的点换到旋转后的位置；inv 为 -1 时反过来。 */
        public double[] turn(double[] p, int inv) { return axis == 0 ? p : spin(p, o, inv); }
        public double[] turnDir(double[] d, int inv) { return axis == 0 ? d : spin(d, new double[3], inv); }
        private double[] spin(double[] p, double[] c, int inv) {
            int u = axis == 'x' ? 1 : axis == 'y' ? 2 : 0, v = axis == 'x' ? 2 : axis == 'y' ? 0 : 1; double r = Math.toRadians(deg) * inv, k = Math.cos(r), s = Math.sin(r), pu = p[u] - c[u], pv = p[v] - c[v];
            double[] q = p.clone(); q[u] = c[u] + pu * k - pv * s; q[v] = c[v] + pu * s + pv * k; return q;
        }
    }

    public final String name; public final double scale, ox, oy, oz; public final List<Box> boxes = new ArrayList<>();
    /** 遮挡阴影的取样半径与强度。 */
    double reach = 1.5, depth = .62;

    /** scale 为展示实体的放大倍数，模型在各方向离原点不得超过 1.5 倍 scale。 */
    Mesh(String name, double scale, double ox, double oy, double oz) { this.name = name; this.scale = scale; this.ox = ox; this.oy = oy; this.oz = oz; }

    Box box(Mat m, double x0, double y0, double z0, double x1, double y1, double z1) { Box b = new Box(m, x0, y0, z0, x1, y1, z1); boxes.add(b); return b; }

    /** 圆盘：中心 (x,y,z)，沿 axis 方向厚 2h，边数为 8 或 16。各片逐一略薄，端面不重合。 */
    void disc(Mat m, char axis, double x, double y, double z, double r, double h, int glow) { disc(m, axis, x, y, z, r, h, glow, 8); }
    void disc(Mat m, char axis, double x, double y, double z, double r, double h, int glow, int sides) {
        double k = r * Math.tan(Math.PI / sides), e = Math.min(.004, h * .06) * scale / 3; Object id = new Object();
        for (int i = 0; i < sides / 2; i++) { double t = h - i * e; Box b = axis == 'x' ? new Box(m, x - t, y - r, z - k, x + t, y + r, z + k) : axis == 'y' ? new Box(m, x - k, y - t, z - r, x + k, y + t, z + r) : new Box(m, x - k, y - r, z - t, x + k, y + r, z + t); b.part = id; boxes.add(b.rot(axis, 360.0 / sides * i, x, y, z).glow(glow)); }
    }
}
