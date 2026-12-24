package rides.core;

/** 各载具的尺寸与座位，模型、插件和离线核对共用。载具坐标：x 左、y 上、z 前，单位为格。 */
public final class Layout {
    private Layout() {}

    /** 座位：坐垫顶面中心与朝向（绕 y 轴的弧度，0 为正前）。 */
    public record Seat(double x, double y, double z, double yaw) {}
    /**
     * 展示实体：模型名、放大倍数、模型原点在载具坐标里的位置。wide、low、high 为模型离原点的水平距离与上下界，
     * 客户端据此跳过不在视野里的载具；实体放在模型底部，再由变换把模型抬回原位。wide 为 0 时总是绘制。
     */
    public record Part(String model, float scale, double x, double y, double z, double wide, double low, double high) {
        Part(String model, float scale, double x, double y, double z) { this(model, scale, x, y, z, 0, 0, 0); }
    }

    // ---------- 环岛列车：原点在轨面、车厢正中 ----------
    /** 转向架到车厢中心的距离；相邻车厢中心距；车厢半长、半宽；地板高度。 */
    public static final double BOGIE = 2.45, PITCH = 8.6, HALF = 3.95, BODY = 1.6, FLOOR = 1.13;
    public static final int CARS = 3;
    static final double CUSHION = 1.58;
    public static final double[] COACH_ROWS = {2.75, 1.25, -.25, -1.75, -3.25}, MOTOR_ROWS = {.75, -.6, -1.95, -3.25};
    public static final double CAB_ROW = 2.55, CAB_X = .62;
    public static final Seat[] COACH = rows(COACH_ROWS, 0), MOTOR = rows(MOTOR_ROWS, 2);
    public static final Part MOTOR_PART = new Part("motor", 3.2f, 0, 2.2, 0, 4.6, -2.15, 2.2), COACH_PART = new Part("coach", 3.2f, 0, 2.2, 0, 4.6, -2.15, 2.2);
    static { MOTOR[0] = new Seat(CAB_X, CUSHION, CAB_ROW, 0); MOTOR[1] = new Seat(-CAB_X, CUSHION, CAB_ROW, 0); }
    static Seat[] rows(double[] z, int skip) { Seat[] s = new Seat[skip + z.length * 3]; for (int i = 0; i < z.length; i++) for (int k = 0; k < 3; k++) s[skip + i * 3 + k] = new Seat((1 - k) * .95, CUSHION, z[i], 0); return s; }

    /** 登车踏板：长、半宽；收起时整块藏在地板下。原点在内端顶面，向 +x 伸出。 */
    public static final double PLANK = 3.3, PLANK_HALF = 1.1;
    public static final Part PLANK_PART = new Part("gangplank", 2.4f, PLANK / 2, 0, 0);

    // ---------- 摩天轮：轿厢原点在吊点 ----------
    public static final String[] CABIN_COLORS = {"red", "orange", "yellow", "lime", "cyan", "blue", "light_blue", "purple", "magenta", "pink", "yellow", "orange"};
    public static final double CABIN_FLOOR = -3.36, CABIN_X = 1.36, CABIN_Z = 1.5;
    public static final Seat[] CABIN = {new Seat(1, -2.86, .62, -Math.PI / 2), new Seat(-1, -2.86, -.62, Math.PI / 2), new Seat(1, -2.86, -.62, -Math.PI / 2), new Seat(-1, -2.86, .62, Math.PI / 2)};
    public static Part cabinPart(int i) { return new Part("cabin_" + CABIN_COLORS[i], 2.6f, 0, -1.6, 0, 2.2, -1.8, 1.8); }
    /** 三片相同的轮圈各错开 30 度叠成整轮，另加轮毂。 */
    public static final Part RIM_PART = new Part("wheel_rim", 11.6f, 0, 0, 0, 17, -17, 17), HUB_PART = new Part("wheel_hub", 2.8f, 0, 0, 0, 3.9, -3.1, 3.1);

    // ---------- 热气球：原点在吊篮底面中心，开口朝 +z ----------
    public static final double BASKET = 1.7, BASKET_FLOOR = .12;
    public static final Seat[] BASKET_SEATS = {new Seat(.55, .57, -1.2, 0), new Seat(-.55, .57, -1.2, 0), new Seat(1.2, .57, .05, -Math.PI / 2), new Seat(-1.2, .57, .05, Math.PI / 2), new Seat(1.2, .57, .85, -Math.PI / 2), new Seat(-1.2, .57, .85, Math.PI / 2)};
    public static final Part BASKET_PART = new Part("basket", 3.6f, 0, 3.3, 0, 4, -3.25, 4.9), FLAME_PART = new Part("flame", 1.2f, 0, 4.6, 0);
    /** 两只气球的球瓣颜色，每种颜色四瓣，依次错开 22.5 度。 */
    public static final String[][] GORES = {{"red", "orange", "yellow", "white"}, {"cyan", "white", "light_blue", "lime"}};
    public static final String[] BELTS = {"blue", "orange"};
    /** 球心在吊篮底面以上的高度；球囊模型原点相对球心的高度。 */
    public static final double BALL = 16, ENVELOPE_Y = -.85; public static final float ENVELOPE_SCALE = 6.4f;
    public static Part gorePart(int balloon, int i) { return new Part("envelope_" + BELTS[balloon] + "_" + GORES[balloon][i], ENVELOPE_SCALE, 0, BALL + ENVELOPE_Y, 0, 8.6, -9.2, 9.2); }
}
