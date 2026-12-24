package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

/** 载具的位置与朝向。载具自身坐标：x 左、y 上、z 前。 */
public record Pose(Vector3d pos, Quaternionf rot) {
    /** 载具坐标换算为世界坐标。 */
    public Vector3d world(double x, double y, double z) {
        Vector3f v = rot.transform(new Vector3f((float) x, (float) y, (float) z));
        return new Vector3d(pos.x + v.x, pos.y + v.y, pos.z + v.z);
    }

    /** 世界坐标换算为载具坐标。 */
    public Vector3d local(double x, double y, double z) {
        Vector3f v = new Quaternionf(rot).conjugate().transform(new Vector3f((float) (x - pos.x), (float) (y - pos.y), (float) (z - pos.z)));
        return new Vector3d(v.x, v.y, v.z);
    }

    /** 载具坐标里的水平朝向换算为游戏的 yaw。a 为绕 y 轴的弧度，0 为正前。 */
    public float yaw(double a) {
        Vector3f f = rot.transform(new Vector3f((float) Math.sin(a), 0, (float) Math.cos(a)));
        return (float) Math.toDegrees(Math.atan2(-f.x, f.z));
    }
}
