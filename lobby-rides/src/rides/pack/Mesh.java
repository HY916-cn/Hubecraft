package rides.pack;

import java.util.*;

/**
 * 一个展示实体的模型，由长方体拼成。坐标单位为格：x 左、y 上、z 前；原点 (ox,oy,oz) 对应实体所在位置。
 * 面的编号：0 右(-x)、1 左(+x)、2 下、3 上、4 后(-z)、5 前(+z)。
 */
public final class Mesh {
    public static final class Box {
        public final double[] a, b, o = new double[3]; public char axis; public double deg; public final Mat[] mat = new Mat[6]; public int glow; public double density = 16, tall = 1, tone = 1; public boolean ghost; Object part;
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
        /** 贴图高度方向的像素密度另乘 k，用于竖直方向会被压扁的模型。 */
        Box tall(double k) { tall = k; return this; }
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
    /** 与本模型同属一件物品的其他模型，各自整体绕原点的 about 轴（y 或 z）转过 spin 度：一个长方体只能绕一个轴倾斜，要朝斜角方向时靠它。 */
    public final List<Mesh> more = new ArrayList<>(); double spin; char about = 'z';
    /** 遮挡阴影的取样半径与强度。 */
    double reach = 1.5, depth = .62;
    /** 之后加入的零件自带的亮度，用来表现舱内的灯光；白天有天光，看不出差别。INSIDE 为三种载具内饰的亮度。 */
    int lit; static final int INSIDE = 13;

    /** scale 为展示实体的放大倍数，模型在各方向离原点不得超过 1.5 倍 scale。 */
    Mesh(String name, double scale, double ox, double oy, double oz) { this.name = name; this.scale = scale; this.ox = ox; this.oy = oy; this.oz = oz; }

    Box box(Mat m, double x0, double y0, double z0, double x1, double y1, double z1) { Box b = new Box(m, x0, y0, z0, x1, y1, z1).glow(lit); boxes.add(b); return b; }

    /** 把 which 选中的长方体自 -w 到 w 挖去一段，断面不画。 */
    void cut(java.util.function.Predicate<Box> which, double w) {
        for (Box b : List.copyOf(boxes)) if (which.test(b) && b.a[0] < -w && b.b[0] > w) { Box c = new Box(null, w, b.a[1], b.a[2], b.b[0], b.b[1], b.b[2]); System.arraycopy(b.mat, 0, c.mat, 0, 6); c.glow = b.glow; c.density = b.density; c.ghost = b.ghost; b.b[0] = -w; b.mat[1] = c.mat[0] = null; boxes.add(c); }
    }

    /** 圆盘：中心 (x,y,z)，沿 axis 方向厚 2h，边数为 8 或 16。各片厚薄差一点点，端面不重合，相邻两片最多差两档；各片的长边都压在别的片里，不画。 */
    void disc(Mat m, char axis, double x, double y, double z, double r, double h, int glow) { disc(m, axis, x, y, z, r, h, glow, 8); }
    void disc(Mat m, char axis, double x, double y, double z, double r, double h, int glow, int sides) {
        double k = r * Math.tan(Math.PI / sides), e = Math.min(.0003, h * .06) * scale / 3; Object id = new Object(); int n = sides / 2;
        for (int i = 0; i < n; i++) { double t = h - (i < n / 2 ? 2 * i : 2 * (n - i) - 1) * e; Box b = axis == 'x' ? new Box(m, x - t, y - r, z - k, x + t, y + r, z + k) : axis == 'y' ? new Box(m, x - k, y - t, z - r, x + k, y + t, z + r) : new Box(m, x - k, y - r, z - t, x + k, y + r, z + t); b.part = id; b.mat[axis == 'x' ? 4 : 0] = b.mat[axis == 'x' ? 5 : 1] = null; boxes.add(b.rot(axis, 360.0 / sides * i, x, y, z).glow(Math.max(glow, lit))); }
    }

    /** 十六边的圆环，轴沿 z，圆心 (x,y)，自 r0 到 r1。相邻两段的正反面错开一点，靠前的一段裁成楔形，接缝正好在折角上。 */
    void hoop(Mat m, double x, double y, double r0, double r1, double z0, double z1, double px) { double h = r1 * Math.tan(Math.PI / 16), e = scale * .0008; for (int i = 0; i < 16; i++) { double d = i % 2 * e, c = Math.PI / 2 + Math.PI / 8 * i; Box b = box(m, x - h, y + r0, z0 + d, x + h, y + r1, z1 - d).only(2, 3, 4, 5).density(px); if (i % 2 == 0) b.face(Mat.clip(m, p -> Math.abs(Math.IEEEremainder(Math.atan2(p.Y - y, p.X - x) - c, 2 * Math.PI)) < Math.PI / 16), 4, 5); b.rot('z', 22.5 * i, x, y, 0); } }
    /** 圆角：圆心 (x,y)、半径 r 的三片弧板，沿 z 拉伸。q 为象限，0 在 +x+y，按 +x 转向 +y 的方向数。set 在转到位之前设置各面，此时 1 为外侧、0 为内侧。相邻两片前后错开一点，端面不重合。 */
    void bend(Mat m, double x, double y, double r, int q, double t, double z0, double z1, java.util.function.Consumer<Box> set) { double h = r * Math.tan(Math.PI / 16), e = scale * .001; for (int i = 1; i < 4; i++) { double d = i % 2 * e; Box b = box(m, x + r - t, y - h, z0 + d, x + r, y + h, z1 - d); set.accept(b); b.rot('z', 90 * q + 22.5 * i, x, y, 0); } }

    /**
     * 沿平面轮廓立一圈板。o 为 (x,z) 顶点，俯视从 +x 转向 +z 排列，各边朝向须为 22.5 度的倍数；in 为整圈向内收的距离，t 为板厚。
     * set 在转到位之前设置各面，此时 1 为外侧、0 为内侧；edges 为要立板的边，不写则为整圈。
     */
    void wall(Mat m, double[][] o, double in, double t, double y0, double y1, java.util.function.Consumer<Box> set, int... edges) {
        double[][] p = inset(o, in); int n = p.length; for (int i = 0; i < n; i++) { int e = i; if (edges.length > 0 && Arrays.stream(edges).noneMatch(q -> q == e)) continue; double[] a = p[i], b = p[(i + 1) % n]; double dx = b[0] - a[0], dz = b[1] - a[1], h = Math.hypot(dx, dz) / 2, x = (a[0] + b[0]) / 2, z = (a[1] + b[1]) / 2, d = i % 2 * scale * .001; Box w = box(m, x - t, y0 + d, z - h, x, y1 - d, z + h); set.accept(w); w.rot('y', -22.5 * Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 22.5), x, 0, z); }
    }
    /** 轮廓各边向内平移 in 后的顶点。 */
    static double[][] inset(double[][] o, double in) {
        int n = o.length; double[][] l = new double[n][]; for (int i = 0; i < n; i++) { double[] a = o[i], b = o[(i + 1) % n]; double dx = b[0] - a[0], dz = b[1] - a[1], h = Math.hypot(dx, dz), nx = dz / h, nz = -dx / h; l[i] = new double[]{nx, nz, nx * a[0] + nz * a[1] - in}; }
        double[][] p = new double[n][]; for (int i = 0; i < n; i++) { double[] a = l[(i + n - 1) % n], b = l[i]; double d = a[0] * b[1] - a[1] * b[0]; p[i] = new double[]{(a[2] * b[1] - b[2] * a[1]) / d, (a[0] * b[2] - b[0] * a[2]) / d}; } return p;
    }
}
