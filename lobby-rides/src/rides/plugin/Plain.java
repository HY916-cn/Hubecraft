package rides.plugin;

import org.bukkit.util.Transformation;
import org.joml.*;
import rides.core.Layout;
import rides.core.Pose;
import java.lang.Math;
import java.util.*;

/** 没加载资源包的玩家看到的简化外形：每块是一个拉伸的原版方块，坐标同载具坐标，可绕载具原点的 y 或 z 轴转 deg 度。 */
record Plain(String block, double x0, double y0, double z0, double x1, double y1, double z1, char axis, double deg) {
    /** anchor 为实体所在的部件位置。 */
    Transformation shape(Pose p, Layout.Part anchor) {
        Quaternionf r = new Quaternionf(); float a = (float) Math.toRadians(deg); if (axis == 'y') r.rotateY(a); else r.rotateZ(a);
        Vector3f min = r.transform(new Vector3f((float) x0, (float) y0, (float) z0)).sub((float) anchor.x(), (float) anchor.y(), (float) anchor.z());
        return new Transformation(p.rot().transform(min), new Quaternionf(p.rot()).mul(r), new Vector3f((float) (x1 - x0), (float) (y1 - y0), (float) (z1 - z0)), new Quaternionf());
    }

    static Plain box(String block, double x0, double y0, double z0, double x1, double y1, double z1) { return new Plain("minecraft:" + block, x0, y0, z0, x1, y1, z1, 'y', 0); }
    Plain turn(char axis, double deg) { return new Plain(block, x0, y0, z0, x1, y1, z1, axis, deg); }

    static List<Plain> car(boolean motor) {
        List<Plain> l = new ArrayList<>(List.of(box("blue_concrete", -1.6, .42, -3.95, 1.6, 1.06, 3.95), box("spruce_planks", -1.6, 1.06, -3.95, 1.6, 1.13, 3.95), box("stripped_oak_wood", -1.42, 1.13, -3.55, 1.42, 1.54, motor ? 2.85 : 3.05), box("oxidized_cut_copper", -1.75, 3.3, -4, 1.75, 3.46, 4)));
        for (int x : new int[]{1, -1}) for (int z : new int[]{1, -1}) l.add(box("white_concrete", x * 1.5 - .05, 1.13, z * 3.8 - .05, x * 1.5 + .05, 3.3, z * 3.8 + .05));
        if (motor) { l.add(box("blue_concrete", -1.6, 1.13, 3.87, 1.6, 2, 3.95)); l.add(box("ochre_froglight", -.2, 1.36, 3.95, .2, 1.76, 4.03)); }
        return l;
    }
    static List<Plain> plank() { return List.of(box("spruce_planks", 0, -.05, -Layout.PLANK_HALF, Layout.PLANK, 0, Layout.PLANK_HALF)); }
    static List<Plain> wheel() {
        List<Plain> l = new ArrayList<>(List.of(box("oxidized_copper", -1.7, -1.7, -2.6, 1.7, 1.7, 2.6), box("oxidized_copper", -1.7, -1.7, -2.58, 1.7, 1.7, 2.58).turn('z', 45)));
        for (int s : new int[]{1, -1}) for (int i = 0; i < 12; i++) { l.add(box("white_concrete", -4.4, 15.6, s * 2.1 - .3, 4.4, 16.5, s * 2.1 + .3).turn('z', 30 * i)); if (i < 6) l.add(box("white_concrete", -.2, -15.6, s * 2.1 - .15 - .01 * i, .2, 15.6, s * 2.1 + .15 + .01 * i).turn('z', 30 * i)); }
        return l;
    }
    static List<Plain> cabin(String color) {
        String c = color + "_concrete"; List<Plain> l = new ArrayList<>(List.of(box("spruce_planks", -1.36, -3.44, -1.5, 1.36, -3.36, 1.5), box(c, -1.45, -1, -1.55, 1.45, -.85, 1.55), box("gray_concrete", -.08, -.85, -1.7, .08, .08, 1.7)));
        for (int s : new int[]{1, -1}) { l.add(box(c, s > 0 ? .7 : -1.36, -3.36, -1.5, s > 0 ? 1.36 : -.7, -2.88, 1.5)); l.add(box("white_concrete", s * 1.31 - .05, -2.88, -.06, s * 1.31 + .05, -1, .06)); }
        return l;
    }
    static List<Plain> balloon(String[] colors) {
        List<Plain> l = new ArrayList<>(List.of(box("spruce_planks", -1.7, 0, -1.7, 1.7, .12, 1.7), box("bamboo_mosaic", -1.7, .12, -1.7, 1.7, 1.1, -1.56), box("waxed_copper_block", -.4, 3.4, -.3, .4, 4.1, .3)));
        for (int s : new int[]{1, -1}) { l.add(box("bamboo_mosaic", s * 1.63 - .07, .12, -1.56, s * 1.63 + .07, 1.1, 1.7)); l.add(box("bamboo_mosaic", s > 0 ? .66 : -1.56, .12, 1.56, s > 0 ? 1.56 : -.66, 1.1, 1.7)); for (int e : new int[]{1, -1}) l.add(box("dark_oak_planks", s * 1.62 - .06, 1.1, e * 1.62 - .06, s * 1.62 + .06, 7.4, e * 1.62 + .06)); }
        double[][] ring = {{6.8, 9.3, 3.6}, {9.3, 12.3, 6.2}, {12.3, 19.7, 8}, {19.7, 22.2, 6.2}, {22.2, 24.2, 3.4}};
        for (int i = 0; i < ring.length; i++) for (int k = 0; k < 4; k++) { double r = ring[i][2], t = r * Math.tan(Math.PI / 8), e = .01 * k; l.add(box(colors[i % 4] + "_wool", -r, ring[i][0] + e, -t, r, ring[i][1] - e, t).turn('y', 45 * k)); }
        return l;
    }
}
