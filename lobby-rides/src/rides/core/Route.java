package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3d;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** 环岛列车的行驶线：每半格一个采样点，高度是车轮底面的行驶高度。 */
public final class Route {
    /** 采样点间距（格）。 */
    public static final double STEP = .5;
    final double[] x, y, z;
    public final double length;

    public Route(double[] x, double[] y, double[] z) { this.x = x; this.y = y; this.z = z; length = x.length * STEP; }

    /** 读取构建时生成的 route.csv，每行“x,y,z”。 */
    public static Route load(InputStream in) throws IOException {
        List<double[]> l = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String s; (s = r.readLine()) != null; ) if (!s.isBlank()) l.add(Arrays.stream(s.split(",")).mapToDouble(Double::parseDouble).toArray());
        }
        double[][] p = new double[3][l.size()];
        for (int i = 0; i < l.size(); i++) for (int k = 0; k < 3; k++) p[k][i] = l.get(i)[k];
        return new Route(p[0], p[1], p[2]);
    }

    public double wrap(double s) { s %= length; return s < 0 ? s + length : s; }

    public Vector3d at(double s) {
        double q = wrap(s) / STEP; int i = (int) q % x.length, j = (i + 1) % x.length; double f = q - Math.floor(q);
        return new Vector3d(x[i] + (x[j] - x[i]) * f, y[i] + (y[j] - y[i]) * f, z[i] + (z[j] - z[i]) * f);
    }

    /** 离给定位置最近的里程。 */
    public double nearest(double px, double pz) {
        int b = 0; double d = Double.MAX_VALUE;
        for (int i = 0; i < x.length; i++) { double q = (x[i] - px) * (x[i] - px) + (z[i] - pz) * (z[i] - pz); if (q < d) { d = q; b = i; } }
        return b * STEP;
    }

    /** 车厢姿态：前后两个转向架落在行驶线上，车身取两点连线。 */
    public Pose car(double s) {
        Vector3d a = at(s + Layout.BOGIE), b = at(s - Layout.BOGIE), f = new Vector3d(a).sub(b).normalize();
        double yaw = Math.atan2(f.x, f.z), pitch = Math.asin(f.y);
        return new Pose(a.add(b).mul(.5), new Quaternionf().rotationY((float) yaw).rotateX((float) -pitch));
    }
}
