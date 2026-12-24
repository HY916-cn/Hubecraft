package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;

/** 摩天轮：轮面在 xy 平面，12 个轿厢吊在半径 R 的圆周上，始终保持竖直。 */
public final class Wheel {
    public static final int CABINS = 12;
    public final double x, y, z, r, period;

    /** 轮心坐标、吊点半径与转一圈的秒数。 */
    public Wheel(double x, double y, double z, double r, double seconds) { this.x = x; this.y = y; this.z = z; this.r = r; period = seconds * 20; }

    public double angle(double t) { return 2 * Math.PI * (t % period) / period; }

    /** 从南侧看顺时针转动。k 为叠放的轮圈序号，相邻两片错开 30 度。 */
    public Pose rim(double t, int k) { return new Pose(new Vector3d(x, y, z), new Quaternionf().rotationZ((float) -(angle(t) + Math.PI * k / 6))); }

    /** 第 i 个轿厢的吊点。 */
    public Pose cabin(double t, int i) {
        double a = angle(t) + 2 * Math.PI * i / CABINS;
        return new Pose(new Vector3d(x + r * Math.sin(a), y + r * Math.cos(a), z), new Quaternionf());
    }

    /** 第 i 个轿厢距离最低点还需的刻数；已过最低点则为下一圈。 */
    public double toBottom(double t, int i) { double a = (angle(t) + 2 * Math.PI * i / CABINS) % (2 * Math.PI), d = Math.PI - a; if (d < 0) d += 2 * Math.PI; return d / (2 * Math.PI) * period; }
}
