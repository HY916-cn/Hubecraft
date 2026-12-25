package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;

/** 摩天轮：轮面在 xy 平面，12 个座舱的中心在半径 R 的圆周上，始终保持竖直。 */
public final class Wheel {
    public static final int CABINS = 12;
    public final double x, y, z, r, period;

    /** 转到最低点前后多少弧度以内开着门；开门与关门各用多少刻。 */
    static final double OPEN = Math.toRadians(16), SWING = 20;

    /** 轮心坐标、座舱中心所在圆周的半径与转一圈的秒数。 */
    public Wheel(double x, double y, double z, double r, double seconds) { this.x = x; this.y = y; this.z = z; this.r = r; period = seconds * 20; }

    public double angle(double t) { return 2 * Math.PI * (t % period) / period; }

    /** 从南侧看顺时针转动。k 为叠放的轮圈序号，相邻两片错开 30 度。 */
    public Pose rim(double t, int k) { return new Pose(new Vector3d(x, y, z), new Quaternionf().rotationZ((float) -(angle(t) + Math.PI * k / 6))); }

    /** 轮心，不随轮子转。 */
    public Pose hub() { return new Pose(new Vector3d(x, y, z), new Quaternionf()); }

    /** 第 i 个座舱的中心。 */
    public Pose cabin(double t, int i) {
        double a = angle(t) + 2 * Math.PI * i / CABINS;
        return new Pose(new Vector3d(x + r * Math.sin(a), y + r * Math.cos(a), z), new Quaternionf());
    }

    /** 第 i 个座舱开门的程度：0 关着，1 全开。 */
    public double open(double t, int i) {
        double a = Math.abs(Math.PI - (angle(t) + 2 * Math.PI * i / CABINS) % (2 * Math.PI)), k = Math.max(0, Math.min(1, (OPEN - a) / (2 * Math.PI) * period / SWING)); return k * k * (3 - 2 * k);
    }
}
