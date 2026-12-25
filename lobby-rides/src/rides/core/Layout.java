package rides.core;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 各载具的尺寸与座位，模型、插件和离线核对共用。载具坐标：x 左、y 上、z 前，单位为格。 */
public final class Layout {
    private Layout() {}

    /** 座位：坐垫顶面中心与朝向（绕 y 轴的弧度，0 为正前）。 */
    public record Seat(double x, double y, double z, double yaw) {}
    /**
     * 展示实体：模型名、放大倍数、竖直方向另乘的倍数、模型原点在载具坐标里的位置。wide、low、high 为模型离原点的水平距离与上下界，
     * 客户端据此跳过不在视野里的载具；实体放在模型底部，再由变换把模型抬回原位。wide 为 0 时总是绘制。
     */
    public record Part(String model, float scale, float tall, double x, double y, double z, double wide, double low, double high) {
        Part(String model, float scale, double x, double y, double z, double wide, double low, double high) { this(model, scale, 1, x, y, z, wide, low, high); }
        Part(String model, float scale, double x, double y, double z) { this(model, scale, x, y, z, 0, 0, 0); }
        public Vector3f size() { return new Vector3f(scale, scale * tall, scale); }
    }

    // ---------- 环岛列车：原点在轨面、车厢正中 ----------
    /** 转向架到车厢中心的距离；相邻车厢中心距；车厢半长、半宽；地板高度。 */
    public static final double BOGIE = 2.45, PITCH = 8.6, HALF = 3.9, BODY = 1.6, FLOOR = 1.13;
    /** 三节编成：两头是动力车，车尾那节掉转方向。 */
    public static final int CARS = 3;
    static final double CUSHION = 1.58;
    /** 车厢两侧各分六格，每格一扇窗、一个朝外的座位。停站时窗下的侧板放下当踏板，整排车窗掀起当雨棚。 */
    public static final int BAYS = 6;
    public static final double BAY = 1.28, SIDE_X = .5, CAB_X = .56, CAB_Z = 2.95;
    public static final Seat[] COACH = sides(BAYS, 0), MOTOR = sides(BAYS - 1, 2), TAIL;
    static { MOTOR[0] = new Seat(CAB_X, CUSHION, CAB_Z, 0); MOTOR[1] = new Seat(-CAB_X, CUSHION, CAB_Z, 0); TAIL = new Seat[MOTOR.length]; for (int i = 0; i < TAIL.length; i++) TAIL[i] = new Seat(-MOTOR[i].x, MOTOR[i].y, -MOTOR[i].z, MOTOR[i].yaw + Math.PI); }
    /** 每格一座；挨着端墙的往里挪一点，端墙占的画面更少。 */
    static Seat[] sides(int n, int skip) { Seat[] s = new Seat[skip + n * 2]; for (int i = 0; i < n; i++) for (int k = 0; k < 2; k++) s[skip + i * 2 + k] = new Seat(k == 0 ? SIDE_X : -SIDE_X, CUSHION, bay(i) + (i == 0 ? .08 : i == BAYS - 1 ? -.08 : 0), k == 0 ? Math.PI / 2 : -Math.PI / 2); return s; }
    /** 第 i 格正中的 z，自车尾向车头数。 */
    public static double bay(int i) { return (i - (BAYS - 1) / 2.0) * BAY; }
    public static Seat[] seats(int car) { return car == 0 ? MOTOR : car == CARS - 1 ? TAIL : COACH; }
    public static final Part MOTOR_PART = new Part("motor", 3.2f, 0, 1.2, 0, 4.9, -1.2, 3.5), COACH_PART = new Part("coach", 3.2f, 0, 1.2, 0, 4.6, -1.2, 3);
    public static Part car(int i) { return i == 0 || i == CARS - 1 ? MOTOR_PART : COACH_PART; }
    public static double twist(int i) { return i == CARS - 1 ? Math.PI : 0; }

    /** 关着的车厢侧面，车窗连同侧板：两侧一起，或只有左侧。 */
    public static final Part SIDES_PART = new Part("train_sides", 2.7f, 0, 1.5, 0, 4.6, -.5, 2.3), SIDE_PART = new Part("train_side", 2.7f, 0, 1.5, 0, 4.6, -.5, 2.3);
    /** 掀起的整排车窗：原点在上沿的铰链处，关着时垂在 -y 方向，外侧朝 +x。铰链到中线的距离与高度，掀起的角度。以下各处的 open 为打开的程度，0 关着，1 全开。 */
    public static final double WING_X = 1.5, WING_Y = 3.64; public static final float WING = (float) Math.toRadians(101.25);
    public static final Part WING_PART = new Part("train_wing", 2.7f, 0, 0, 0, 4.4, -1.8, 1.8);
    /** 一侧车窗的位置，side 为 1 在左、-1 在右。 */
    public static Pose wing(Pose car, int side, double open) { return new Pose(car.world(side * WING_X, WING_Y, 0), new Quaternionf(car.rot()).rotateY(side < 0 ? (float) Math.PI : 0).rotateZ((float) open * WING)); }
    /** 侧板的铰链到中线的距离与高度；立起时的高度。 */
    public static final double HINGE_X = 1.555, HINGE_Y = 1.06, FLAP = .90625;
    /** 登车踏板：每格一段，就是放下来的侧板。模型长 PLANK、宽 BAY，原点在铰链处，向 +x 伸出，顶面为走道。 */
    public static final double PLANK = 3.55;
    public static final Part PLANK_PART = new Part("gangplank", 2.4f, 0, 0, 0), PLANK_BADGE = new Part("gangplank_badge", 2.4f, 0, 0, 0);
    /** 侧板外面挂圆章的两格：从两头数第二格。 */
    public static boolean badged(int i) { return i == 1 || i == BAYS - 2; }
    public static Part plank(int i) { return badged(i) ? PLANK_BADGE : PLANK_PART; }

    // ---------- 摩天轮：座舱原点在座舱中心 ----------
    /** 座舱的下半截浅青与沙金相间。 */
    public static final String[] CABIN_COLORS = {"cyan", "gold"};
    public static String cabinColor(int i) { return CABIN_COLORS[i % CABIN_COLORS.length]; }
    /** 轮圈上抱住座舱的圆环外半径；座舱外半径与半个进深。 */
    public static final double RING = 1.94, POD = 1.74, DEEP = 1.27, CABIN_FLOOR = -1.52;
    /** 前低后高两排，全部朝北。 */
    public static final Seat[] CABIN = {new Seat(.5, -1.2, -.42, Math.PI), new Seat(-.5, -1.2, -.42, Math.PI), new Seat(.5, -.4, .74, Math.PI), new Seat(-.5, -.4, .74, Math.PI)};
    public static Part cabinPart(int i, boolean open) { return new Part("cabin_" + cabinColor(i) + (open ? "_open" : ""), 1.3f, 0, 0, 0, 2.4, -1.7, 1.8); }
    /** 转到台座旁时北面打开：大窗掀起当雨棚，窗下的门放下当踏板。两条铰链的高度与打开的角度。 */
    public static final double LID_Y = 1.04, DOOR_Y = -1.36; public static final float LID = (float) Math.toRadians(120), DOOR = (float) Math.toRadians(-125);
    public static Part lidPart(int i) { return new Part("cabin_lid_" + cabinColor(i), 1.3f, 0, 0, 0); }
    public static Part doorPart(int i) { return new Part("cabin_door_" + cabinColor(i), 1, 0, 0, 0); }
    public static Pose lid(Pose cabin, double open) { return new Pose(cabin.world(0, LID_Y, -DEEP), new Quaternionf(cabin.rot()).rotateX((float) open * LID)); }
    public static Pose door(Pose cabin, double open) { return new Pose(cabin.world(0, DOOR_Y, -DEEP), new Quaternionf(cabin.rot()).rotateX((float) open * DOOR)); }
    /** 三片相同的轮圈各错开 30 度叠成整轮，另加轮毂。 */
    public static final Part RIM_PART = new Part("wheel_rim", 13.2f, 0, 0, 0, 19.6, -19.4, 19.5), HUB_PART = new Part("wheel_hub", 2.8f, 0, 0, 0, 3.9, -3.1, 3.1);
    /** 轮心圆盘：挂在支架顶端外侧，南北各一面，不随轮子转。CREST_Z 为支架外面到轮面的距离。 */
    public static final double CREST_Z = 4.5; public static final Part CREST_PART = new Part("wheel_crest", 3.3f, 0, 0, 0, 5.1, -2, 2);

    // ---------- 热气球：原点在吊篮底面中心，篮门朝 +z ----------
    /** 吊篮半宽；篮内地板高度；篮沿高度。 */
    public static final double BASKET = 1.9, BASKET_FLOOR = .5, BASKET_RIM = 1.44;
    public static final Seat[] BASKET_SEATS = around(1.08, .5, .94);
    static Seat[] around(double out, double side, double y) { Seat[] s = new Seat[8]; for (int i = 0; i < 8; i++) { double a = Math.PI / 2 * (i / 2), k = i % 2 == 0 ? side : -side; s[i] = new Seat(out * Math.sin(a) + k * Math.cos(a), y, out * Math.cos(a) - k * Math.sin(a), a); } return s; }
    public static final Part BASKET_PART = new Part("basket", 3.8f, 0, 3.5, 0, 4, -3.4, 4.9), BASKET_OPEN = new Part("basket_open", 3.8f, 0, 3.5, 0, 4, -3.4, 4.9), FLAME_PART = new Part("flame", 1.2f, 0, 4.4, 0);
    /** 篮门：停着时向外放下当踏板，原点在下沿的铰链处。铰链的高度、门的半宽与放下的角度。 */
    public static final double GATE_Y = .27, GATE = .5; static final float GATE_TURN = (float) Math.toRadians(100);
    public static final Part GATE_PART = new Part("basket_gate", 1, 0, 0, 0);
    public static Pose gate(Pose basket, double open) { return new Pose(basket.world(0, GATE_Y, BASKET), new Quaternionf(basket.rot()).rotateX((float) open * GATE_TURN)); }
    /** 两只气球的条纹颜色，铜绿与蜜橙，都与奶白相间；十六瓣分四组，每组四瓣，依次错开 22.5 度。 */
    public static final String[] GORES = {"teal", "amber"};
    /** 球心在吊篮底面以上的高度；球囊模型原点相对球心的高度。 */
    public static final double BALL = 16, ENVELOPE_Y = -.85; public static final float ENVELOPE_SCALE = 6.4f;
    public static Part gorePart(int balloon, int i) { return new Part("envelope_" + (i % 2 == 1 ? GORES[balloon] : i == 0 ? "crown" : "cream"), ENVELOPE_SCALE, 0, BALL + ENVELOPE_Y, 0, 8.6, -4, 9.4); }
    /**
     * 球囊下半截的收口。模型画成 22.5 度的斜面，再压扁到 CONE_TALL 倍，斜度正好是 45 度：客户端按模型里的朝向打光，
     * 画成 45 度会被当作朝下的面，暗得发黑。
     */
    public static final double CONE_Y = -7.3; public static final float CONE_SCALE = 5.2f, CONE_TALL = (float) Math.tan(Math.PI / 8);
    public static Part conePart(int balloon, int i) { return new Part("cone_" + (i % 2 == 1 ? GORES[balloon] : "cream"), CONE_SCALE, CONE_TALL, 0, BALL + CONE_Y, 0, 7.5, -3, 3); }
}
