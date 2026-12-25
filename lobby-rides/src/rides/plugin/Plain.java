package rides.plugin;

import org.bukkit.util.Transformation;
import org.joml.*;
import rides.core.Layout;
import rides.core.Pose;
import java.lang.Math;
import java.util.*;

/** 没加载资源包的玩家看到的简化外形：每块是一个拉伸的原版方块，坐标同载具坐标，可绕载具原点的 y 或 z 轴转 deg 度。 */
record Plain(String block, double x0, double y0, double z0, double x1, double y1, double z1, char axis, double deg) {
    /** anchor 为实体所在的部件位置，size 为整件沿载具三个方向的缩放。 */
    Transformation shape(Pose p, Layout.Part anchor, Vector3f size) {
        Quaternionf r = new Quaternionf(); float a = (float) Math.toRadians(deg); if (axis == 'y') r.rotateY(a); else r.rotateZ(a);
        Vector3f min = r.transform(new Vector3f((float) x0, (float) y0, (float) z0)).sub((float) anchor.x(), (float) anchor.y(), (float) anchor.z()).mul(size);
        return new Transformation(p.rot().transform(min), new Quaternionf(p.rot()).mul(r), new Vector3f((float) (x1 - x0), (float) (y1 - y0), (float) (z1 - z0)).mul(size), new Quaternionf());
    }

    /** 每种颜色取一种最接近的方块：藏蓝、奶白、黄铜、莓粉、沙金、藤编；木料用橡木板。 */
    private static final String NAVY = "blue_concrete", CREAM = "smooth_quartz", BRASS = "yellow_terracotta", BERRY = "magenta_terracotta", SAND = "smooth_sandstone", WICKER = "brown_wool", WOOD = "oak_planks";
    static Plain box(String block, double x0, double y0, double z0, double x1, double y1, double z1) { return new Plain("minecraft:" + block, Math.min(x0, x1), y0, Math.min(z0, z1), Math.max(x0, x1), y1, Math.max(z0, z1), 'y', 0); }
    Plain turn(char axis, double deg) { return new Plain(block, x0, y0, z0, x1, y1, z1, axis, deg); }

    static List<Plain> car(int i) {
        boolean nose = Layout.car(i) == Layout.MOTOR_PART; int e = Layout.twist(i) == 0 ? 1 : -1; double b = Layout.BAYS * Layout.BAY / 2, z = nose ? 4.3 : b;
        List<Plain> l = new ArrayList<>(List.of(box(NAVY, -1.2, .34, -3.7, 1.2, .98, 3.7), box(WOOD, -1.6, .98, -e * b, 1.6, Layout.FLOOR, e * z), box(CREAM, -1.5, 3.66, -e * b, 1.5, 4, e * z), box(CREAM, -1.1, 4, -e * 3.6, 1.1, 4.14, e * (z - .24)), box(CREAM, -1.5, Layout.FLOOR, -e * b, 1.5, 3.66, -e * (b - .06))));
        l.add(box(WOOD, -.6, Layout.FLOOR, -e * 3.7, .6, 1.58, e * (nose ? 2.4 : 3.7))); l.add(box(WOOD, -.12, 1.58, -e * 3.7, .12, 2.12, e * (nose ? 2.4 : 3.7)));
        if (!nose) { l.add(box(CREAM, -1.5, Layout.FLOOR, b - .06, 1.5, 3.66, b)); return l; }
        l.add(box(WOOD, -1, Layout.FLOOR, e * 2.75, 1, 1.58, e * 3.15)); l.add(box(CREAM, -1.6, .8, e * b, 1.6, 1.97, e * z)); l.add(box(BRASS, -1.61, 1.44, e * b, 1.61, 1.88, e * (z + .01))); l.add(box(NAVY, -1.62, 1.5, e * b, 1.62, 1.82, e * (z + .02)));
        l.add(box("ochre_froglight", -.25, .88, e * z, .25, 1.38, e * (z + .06))); l.add(box(CREAM, -.04, 1.97, e * 4.22, .04, 3.66, e * z)); for (int s : new int[]{1, -1}) { l.add(box("red_concrete", s * .8, .98, e * z, s * 1.1, 1.28, e * (z + .05))); l.add(box(CREAM, s * 1.4, 1.97, e * b, s * 1.5, 3.66, e * z)); }
        return l;
    }
    /** 车厢两侧窗下的侧板，停站时由踏板代替。 */
    static List<Plain> sides(int... side) { List<Plain> l = new ArrayList<>(); double b = Layout.BAYS * Layout.BAY / 2; for (int s : side) { l.add(box(CREAM, s * 1.54, Layout.HINGE_Y, -b, s * 1.6, 1.97, b)); l.add(box(BRASS, s * 1.6, 1.44, -b, s * 1.61, 1.88, b)); l.add(box(NAVY, s * 1.6, 1.5, -b, s * 1.62, 1.82, b)); } return l; }
    static List<Plain> plank() { return List.of(box(WOOD, 0, -.05, -Layout.BAY / 2, Layout.PLANK, 0, Layout.BAY / 2)); }
    static List<Plain> wheel() {
        List<Plain> l = new ArrayList<>(List.of(box(BERRY, -1.6, -1.6, -1.1, 1.6, 1.6, 1.1), box(BERRY, -1.6, -1.6, -1.08, 1.6, 1.6, 1.08).turn('z', 45), box(SAND, -.6, -.6, -2, .6, .6, 2)));
        for (int i = 0; i < 12; i++) { l.add(box(BERRY, -2.7, 16.4, -.6, 2.7, 17.4, .6).turn('z', 30 * i + 15)); if (i < 6) for (int s : new int[]{1, -1}) l.add(box(CREAM, -.13, -15.6, s * .46, .13, 15.6, s * .66).turn('z', 30 * i)); }
        return l;
    }
    static List<Plain> cabin(String color) {
        List<Plain> l = new ArrayList<>(List.of(box(WOOD, -.8, -1.6, -1.2, .8, Layout.CABIN_FLOOR, 1.2), box(WOOD, -.9, Layout.CABIN_FLOOR, -.64, .9, -1.2, -.2), box(CREAM, -.9, Layout.CABIN_FLOOR, .5, .9, -.4, 1)));
        // 下半截彩色，上半截奶白；左右两面只留前后窗框
        String low = color.equals("cyan") ? "diamond_block" : SAND;
        for (int k : new int[]{0, 1, -1, 3, -3, 4}) l.add(box(Math.abs(k) < 2 ? low : CREAM, -.72, -Layout.POD, -Layout.DEEP, .72, -1.6, Layout.DEEP).turn('z', 45 * k));
        for (int k : new int[]{2, -2}) for (int e : new int[]{1, -1}) l.add(box(low, -.72, -Layout.POD, e * (Layout.DEEP - .2), .72, -1.6, e * Layout.DEEP).turn('z', 45 * k));
        return l;
    }
    static List<Plain> balloon(String color) {
        String low = color.equals("teal") ? "stripped_warped_hyphae" : "orange_wool"; double w = Layout.BASKET, f = Layout.BASKET_FLOOR, r = Layout.BASKET_RIM; List<Plain> l = new ArrayList<>(List.of(box(WOOD, .1 - w, .1, .1 - w, w - .1, f, w - .1), box(WICKER, -w, .1, -w, w, 1.3, .1 - w), box(CREAM, -w - .03, 1.3, -w - .03, w + .03, r, .13 - w), box(WOOD, -1.27, f, -1.27, 1.27, .94, 1.27), box(WOOD, -.74, .94, -.74, .74, 1.5, .74), box(low, -.55, 3.4, -.25, .55, 4.1, .25)));
        for (int s : new int[]{1, -1}) {
            l.add(box(WICKER, s * (w - .1), .1, .1 - w, s * w, 1.3, w - .1)); l.add(box(CREAM, s * (w - .13), 1.3, .13 - w, s * (w + .03), r, w - .13)); l.add(box(WICKER, s * Layout.GATE, .1, w - .1, s * w, 1.3, w)); l.add(box(CREAM, s * Layout.GATE, 1.3, w - .13, s * (w + .03), r, w + .03));
            for (int e : new int[]{1, -1}) l.add(box(CREAM, s * 1.57, r, e * 1.57, s * 1.68, 6.9, e * 1.68));
        }
        double[][] ring = {{6, 6.6, 2.5}, {6.6, 8.8, 3.4}, {8.8, 12, 6}, {12, 19.6, 8.1}, {19.6, 22.2, 6.2}, {22.2, 24.2, 3.4}};
        for (double[] q : ring) for (int k = 0; k < 4; k++) { double t = q[2] * Math.tan(Math.PI / 8), e = .01 * k; l.add(box(q == ring[0] ? SAND : k % 2 == 1 ? low : "white_wool", -q[2], q[0] + e, -t, q[2], q[1] - e, t).turn('y', 45 * k)); }
        return l;
    }
}
