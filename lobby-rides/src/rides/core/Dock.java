package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;
import java.util.ArrayList;
import java.util.List;
import static rides.core.Layout.*;

/**
 * 停站时车厢一侧的站台。side 为 1 在左、-1 在右；edge 为车厢中线到站台边沿的距离，top 为台面高度；
 * stowed 与 laid 为踏板收在车底和搭上站台时的位置。
 */
public record Dock(int side, double edge, double top, Pose stowed, Pose laid) {
    /** 踏板搭在站台上的长度、板面高出台面的距离，靠车一端的支点，以及内端最远能拉出到离车厢中线多远。 */
    static final double LAP = .2, OVER = .065, HINGE_X = 1.25, HINGE_Y = .985, SILL = 1.5;

    /** only 为站台所在的一侧，0 为两侧都找。 */
    public static List<Dock> find(Ground g, Pose on, int only) {
        // 车厢随坡度略有俯仰，站台是平的，所以踏板只取车厢的朝向
        Pose car = new Pose(on.pos(), new Quaternionf().rotationY((float) -Math.toRadians(on.yaw(0)))); List<Dock> l = new ArrayList<>();
        for (int side : new int[]{1, -1}) {
            if (side == -only) continue;
            // 站台边沿往往是锯齿形：near 为踏板宽度内离车最近处，edge 为最远处
            double near = 9, edge = 0; boolean ok = true;
            for (double z = -PLANK_HALF; z < PLANK_HALF + .1 && ok; z += .22) { double d = edge(g, car, side, z); ok = !Double.isNaN(d); near = Math.min(near, d); edge = Math.max(edge, d); }
            if (!ok) continue;
            // 站台至少一格多深且平整；栏杆顶、矮墙和树叶不算
            double top = height(g, car, side * (edge + .25), 0); for (double out = .25; out < 1.3 && ok; out += .5) for (double z : new double[]{-.9, 0, .9}) ok &= Math.abs(height(g, car, side * (edge + out), z) - top) < .3;
            if (!ok) continue;
            double skin = top; for (double z = -PLANK_HALF; z < PLANK_HALF + .1; z += .22) for (double d = near; d < edge + LAP + .1; d += .1) { Vector3d p = car.world(side * d, 1, z); double s = g.sight(Ground.cell(p.x), Ground.cell(top + .01), Ground.cell(p.z)); if (s - top < .3) skin = Math.max(skin, s); }
            // 板面向上斜时架在站台边沿上，向下斜时外端落在台面上
            double far = Math.min(edge + LAP, SILL + PLANK * .985); near -= .08; double lift = rise(car, side, near, skin), a = Math.atan2(lift - HINGE_Y, near - HINGE_X); if (a < 0) { lift = rise(car, side, far, skin); a = Math.atan2(lift - HINGE_Y, far - HINGE_X); }
            Quaternionf turn = new Quaternionf(car.rot()); if (side < 0) turn.rotateY((float) Math.PI); double x = far - PLANK * Math.cos(a), y = HINGE_Y + (x - HINGE_X) * Math.tan(a);
            // 收进车底时：向上斜的沿板面方向退回，向下斜的放平，伸出途中都不会碰到站台边
            Pose laid = new Pose(car.world(side * x, y, 0), new Quaternionf(turn).rotateZ((float) a)); double in = SILL - PLANK;
            l.add(new Dock(side, edge, top, a > 0 ? new Pose(car.world(side * in, HINGE_Y + (in - HINGE_X) * Math.tan(a), 0), laid.rot()) : new Pose(car.world(side * in, HINGE_Y, 0), turn), laid));
        }
        return l;
    }

    /** 台面在载具坐标里的高度，加上板面高出的距离。 */
    private static double rise(Pose car, int side, double d, double top) { Vector3d q = car.world(side * d, 1, 0); return car.local(q.x, top + OVER, q.z).y; }
    /** 从车身侧面向外找第一处台面。 */
    static double edge(Ground g, Pose car, int side, double z) { for (double d = 1.9; d < 5.3; d += .05) { double y = height(g, car, side * d, z); if (!Double.isNaN(y)) return d; } return Double.NaN; }
    /** 正下方站台台面的高度，上面要容得下人。 */
    static double height(Ground g, Pose car, double x, double z) { Vector3d p = car.world(x, 1, z); double y = g.top(p.x, p.z, 0, car.pos().y + .3, car.pos().y + 1.9); return !Double.isNaN(y) && g.free(p.x - .05, y + .2, p.z - .05, p.x + .05, y + Ground.TALL, p.z + .05) ? y : Double.NaN; }

    /** (x,z) 处是否在站台台面上。 */
    public boolean on(Ground g, double x, double z) { return !Double.isNaN(g.top(x, z, 0, top - .4, top + .6)); }

    /** 下车位置：站台上离边沿约一格、与座位平齐处，站不下就沿站台前后找。 */
    public Vector3d exit(Ground g, Pose car, double z) {
        for (double out : new double[]{.9, 1.5, 2.2}) for (double dz : new double[]{0, .8, -.8, 1.6, -1.6, 2.6, -2.6, 4, -4}) {
            Vector3d p = car.world(side * (edge + out), 1, z + dz); double y = g.stand(p.x, p.z, top - .4, top + .6); if (!Double.isNaN(y)) return new Vector3d(p.x, y, p.z);
        }
        return null;
    }
}
