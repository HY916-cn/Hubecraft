package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;
import java.util.*;
import static rides.core.Layout.*;

/**
 * 停站时车厢一侧的站台。side 为 1 在左、-1 在右；edge 为车厢中线到站台边沿最远处的距离，top 为台面高度；
 * planks 为沿车身并排的登车踏板，每格一段，自车尾向车头排。
 */
public record Dock(int side, double edge, double top, List<Plank> planks) {
    /** 一段踏板：shut 为立起来当侧板时的位置，laid 为搭上站台时的位置（原点在铰链，+x 朝站台），以及放下后的长与宽。这一格放不下时 laid 为空。 */
    public record Plank(Pose shut, Pose laid, double length, double width) {}

    /** 板厚。 */
    public static final double THICK = .045;
    /** 踏板搭在站台上的长度、板面高出台面的距离；沿车身取样的间距；台面高低相差不到 EVEN（薄雪）仍搭得上；短于 LEAST 的一段不放。 */
    static final double LAP = .18, OVER = .065, GRID = .08, EVEN = .2, LEAST = .35;

    /** only 为站台所在的一侧，0 为两侧都找。 */
    public static List<Dock> find(Ground world, Pose on, int only) {
        // 车厢随坡度略有俯仰，站台是平的，所以踏板只取车厢的朝向
        Ground g = new Seen(world, new HashMap<>()); Pose car = new Pose(on.pos(), new Quaternionf().rotationY((float) -Math.toRadians(on.yaw(0)))); List<Dock> l = new ArrayList<>(); int each = (int) Math.round(BAY / GRID), n = BAYS * each;
        for (int side : new int[]{1, -1}) {
            if (side == -only) continue;
            // 车厢正中要有一格多深的平整台面；栏杆顶、矮墙和树叶不算
            double mid = edge(g, car, side, 0), top = Double.isNaN(mid) ? Double.NaN : height(g, car, side * (mid + .25), 0); boolean ok = !Double.isNaN(top); for (double out = .25; out < 1.3 && ok; out += .5) for (double z : new double[]{-.9, 0, .9}) ok &= Math.abs(height(g, car, side * (Math.max(mid, edge(g, car, side, z)) + out), z) - top) < .3;
            if (!ok) continue;
            // 站台边沿往往是锯齿形：每隔 GRID 找一次，外端对齐到最远处
            double[] at = new double[n + 1]; double edge = 0; for (int i = 0; i <= n; i++) { double z = (i - n / 2.0) * GRID, d = edge(g, car, side, z); if (!Double.isNaN(d) && Math.abs(height(g, car, side * (d + .02), z) - top) < EVEN && open(g, car, side, d, z, top)) { at[i] = d; edge = Math.max(edge, d); } }
            // 踏板要盖住的台面上不能有灯柱、栏杆；skin 为这一处看得见的最高处，含薄雪
            double end = edge + LAP; boolean[] free = new boolean[n + 1]; double[] skin = new double[n + 1];
            for (int i = 0; i <= n; i++) { free[i] = at[i] > 0; for (double d = at[i] + .02; free[i] && d < end + GRID; d += GRID) { double z = (i - n / 2.0) * GRID, y = height(g, car, side * d, z); Vector3d p = car.world(side * d, 1, z); double s = g.sight(Ground.cell(p.x), Ground.cell(y + .01), Ground.cell(p.z)); free[i] = Math.abs(y - top) < EVEN && !(s - y >= .3); skin[i] = Math.max(skin[i], s > y ? s : y); } }
            List<Plank> planks = new ArrayList<>();
            for (int k = 0; k < BAYS; k++) {
                Pose shut = new Pose(on.world(side * HINGE_X, HINGE_Y, bay(k)), new Quaternionf(on.rot()).rotateY(side < 0 ? (float) Math.PI : 0).rotateZ((float) Math.PI / 2));
                int a = 0, b = -1; for (int i = k * each, s = i; i <= (k + 1) * each; i++) if (!free[i] || !free[Math.max(i - 1, 0)] || !free[Math.min(i + 1, n)]) s = i + 1; else if (i - s > b - a) { a = s; b = i; } double w = (b - a) * GRID, z = ((a + b) - n) / 2.0 * GRID; if (w < LEAST) { planks.add(new Plank(shut, null, 0, 0)); continue; }
                // 架在门槛的外沿上，外端落到台面，中间不埋进雪里；车身有俯仰时各段的内端高低不同
                double h = 0; for (int i = a; i <= b; i++) h = Math.max(h, skin[i]); Vector3d q = on.world(side * BODY, HINGE_Y, z); double hinge = car.local(q.x, q.y, q.z).y + THICK + .003, y = car.pos().y + hinge, slope = (h + OVER - y) / (end - BODY); for (int i = a; i <= b; i++) slope = Math.max(slope, (skin[i] + .02 - y) / (at[i] - .05 - BODY)); double t = Math.atan(slope);
                planks.add(new Plank(shut, new Pose(car.world(side * HINGE_X, hinge - (BODY - HINGE_X) * Math.tan(t), z), new Quaternionf(car.rot()).rotateY(side < 0 ? (float) Math.PI : 0).rotateZ((float) t)), (end - HINGE_X) / Math.cos(t), w));
            }
            if (planks.stream().anyMatch(p -> p.laid != null)) l.add(new Dock(side, edge, top, List.copyOf(planks)));
        }
        return l;
    }
    /** 找站台时同一格会查很多次，记下查过的方块。 */
    private record Seen(Ground world, Map<Long, List<double[]>> known) implements Ground {
        @Override public List<double[]> boxes(int x, int y, int z) { return known.computeIfAbsent((long) x << 40 ^ (long) (z & 0xfffff) << 16 ^ y & 0xffff, k -> world.boxes(x, y, z)); }
        @Override public double sight(int x, int y, int z) { return world.sight(x, y, z); }
    }

    /** 从车边向外找第一处台面。 */
    static double edge(Ground g, Pose car, int side, double z) { for (double d = 1.9; d < 5.3; d += .05) { double y = height(g, car, side * d, z); if (!Double.isNaN(y)) return d; } return Double.NaN; }
    /** 车边到站台边沿之间没有高出台面的灯柱、栏杆。 */
    static boolean open(Ground g, Pose car, int side, double edge, double z, double top) { for (double d = BODY + .1; d < edge; d += GRID) { Vector3d p = car.world(side * d, 1, z); if (!g.free(p.x - .04, top + EVEN + .05, p.z - .04, p.x + .04, top + 1, p.z + .04)) return false; } return true; }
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
