package lobby;

import java.util.*;

/** 总平面规划：海岸线、河道、铁路、道路、台地、站点。平面图与地图生成共用。坐标 {x, z, y}，y 为地面方块顶层高度。 */
public final class Plan {
    /** 海岸线（顺时针，自北起）。 */
    public static final double[][] COAST = {
        {0, -262}, {70, -268}, {140, -252}, {200, -218}, {242, -162}, {258, -95}, {250, -25}, {238, 40}, {234, 90}, {244, 135}, {240, 178}, {214, 202}, {188, 190}, {172, 164}, {160, 142}, {140, 131}, {116, 131}, {92, 134}, {66, 144}, {24, 151}, {-20, 152}, {-60, 149}, {-98, 146}, {-134, 142}, {-158, 152}, {-178, 174}, {-204, 184}, {-232, 166}, {-248, 125}, {-252, 70}, {-264, 10}, {-258, -60}, {-240, -130}, {-206, -190}, {-150, -236}, {-75, -258}};

    /** 地形高度控制点（薄板样条插值）。 */
    public static final double[][] HGT = {
        {0, 150, 63}, {0, 125, 66}, {0, 110, 67}, {0, 95, 70}, {0, 75, 74.5}, {0, 55, 75}, {0, 30, 79}, {0, 0, 79}, {0, -30, 79}, {0, -60, 82}, {0, -90, 82}, {0, -122, 83}, {0, -140, 91}, {0, -154, 97}, {0, -176, 118}, {0, -200, 146}, {0, -226, 160}, {0, -255, 104},
        {60, 0, 79}, {60, 50, 75.5}, {60, 90, 69}, {60, 115, 67}, {60, 145, 63}, {100, 0, 81}, {100, 40, 76}, {100, 80, 71}, {100, 112, 66.5}, {130, 0, 84}, {135, 40, 80}, {140, 78, 74}, {140, 116, 67}, {165, -18, 80}, {159, -46, 81}, {173, 14, 79.5}, {175, 45, 78.5}, {166, 74, 77}, {172, 120, 73}, {204, 0, 95}, {212, 50, 92}, {218, 100, 86}, {208, 150, 81}, {210, 178, 79}, {246, 0, 84}, {240, 100, 80},
        {95, -70, 83}, {130, -70, 85}, {186, -60, 94}, {188, -118, 111}, {208, -88, 107}, {152, -112, 100}, {120, -124, 96}, {80, -130, 90}, {230, -55, 100}, {242, -110, 96}, {220, -150, 112}, {184, -180, 138}, {132, -196, 160}, {82, -210, 172}, {150, -226, 140}, {90, -246, 124}, {40, -164, 108},
        {-40, -138, 92}, {-60, -164, 110}, {-52, -200, 152}, {-104, -212, 166}, {-142, -222, 174}, {-180, -198, 156}, {-206, -160, 126}, {-154, -152, 112}, {-130, -114, 88}, {-90, -242, 132}, {-165, -234, 128},
        {-55, 0, 79}, {-60, 50, 75}, {-60, 90, 69}, {-60, 115, 67}, {-60, 145, 63}, {-110, 0, 78.5}, {-110, -60, 82}, {-110, 50, 75}, {-110, 90, 69}, {-112, 116, 67}, {-120, 142, 63}, {-159, -10, 81.5}, {-157, -43, 82}, {-147, -73, 83}, {-155, 24, 80.5}, {-148, 54, 78.5}, {-139, 82, 74}, {-152, 122, 70}, {-196, 0, 91}, {-200, -60, 102}, {-192, 60, 87}, {-186, 100, 82}, {-202, 135, 89}, {-216, 152, 87}, {-230, 0, 99}, {-238, 60, 93}, {-234, -85, 108}, {-240, 120, 84}};
    /** 台地标高阶梯。 */
    public static final double[] LEVELS = {60, 63, 67, 71, 75, 79, 83, 88, 94, 100, 106, 112, 120, 128, 137, 146, 156, 166, 178, 190};

    /** 河道中心线 {x, z, 水面高度}；相邻两点水面不同时，在其间以 1 格一级的乱石浅滩逐级下降。 */
    public static final double[][] RIVER = {{-107, -163, 77}, {-103, -147, 77}, {-91, -135, 77}, {-88, -121, 77}, {-94, -109, 76}, {-90, -97, 75}, {-78, -87, 75}, {-73, -73, 75}, {-77, -59, 75}, {-86, -46, 74}, {-84, -31, 73}, {-71, -19, 73}, {-64, -5, 73}, {-66, 9, 73}, {-77, 22, 72}, {-85, 36, 71}, {-80, 51, 70}, {-73, 65, 69}, {-77, 80, 67}, {-89, 93, 65}, {-98, 106, 63}, {-96, 121, 62}, {-91, 136, 62}, {-95, 152, 62}, {-101, 180, 62}};
    /** 山上来水：溪流到崖口，跌入瀑布潭。 */
    public static final double[][] CREEK = {{-132, -222, 140}, {-126, -211, 138}, {-116, -203, 134}, {-112, -194, 128}, {-107, -186, 122}, {-107, -176, 121}};

    /** 环形铁路轨面（逆时针，y 为轨道面方块）。 */
    public static final double[][] RAIL = {
        {-34, 58, 75}, {10, 58, 75}, {48, 58, 75}, {75, 65, 75}, {97, 82, 75}, {120, 97, 75}, {146, 93, 75}, {165, 74, 76}, {174, 45, 77}, {172, 14, 78}, {165, -18, 79}, {159, -46, 80}, {157, -76, 81}, {148, -102, 82}, {126, -121, 82}, {96, -130, 82}, {55, -131, 82}, {0, -131, 82}, {-42, -130, 82}, {-72, -124, 82}, {-100, -112, 82}, {-127, -96, 82}, {-147, -73, 82}, {-157, -43, 81}, {-159, -10, 81}, {-155, 24, 80}, {-148, 54, 78}, {-139, 80, 77}, {-122, 101, 76}, {-99, 108, 75}, {-78, 98, 75}, {-63, 79, 75}, {-50, 64, 75}};

    public static final class Road { public final String id, name; public final double w; public final Spline sp; public final double[][] pts; Road(String id, String name, double w, double[][] p) { this.id = id; this.name = name; this.w = w; this.pts = p; this.sp = new Spline(p, false); } }
    public static final Road[] ROADS = {
        new Road("market", "集市弯街", 7, new double[][]{{36, 8, 79}, {56, 11, 79}, {74, 20, 78}, {89, 35, 75.5}, {100, 54, 73}, {107, 75, 70.5}, {112, 94, 68}, {114, 116, 67}}),
        new Road("upper", "山坡街", 6, new double[][]{{54, -40, 80}, {66, -36, 81}, {86, -31, 82.5}, {108, -21, 84}, {128, -2, 84.5}, {139, 22, 82}, {137, 46, 78.5}, {126, 66, 74}, {108, 76, 70.5}}),
        new Road("promenade", "滨海大道", 9, new double[][]{{-202, 138, 88}, {-190, 122, 84}, {-172, 113, 78}, {-152, 112, 72}, {-134, 114, 68}, {-112, 116, 67}, {-80, 118, 67}, {-40, 118, 67}, {0, 117, 67}, {45, 118, 67}, {90, 117, 67}, {128, 117, 67}, {148, 121, 68}, {168, 133, 72}, {186, 150, 77}, {204, 170, 80}}),
        new Road("west", "林荫河谷路", 6, new double[][]{{-36, 8, 79}, {-54, 9, 79}, {-68, 9, 79}, {-94, 8, 79}, {-108, 3, 79}, {-123, -12, 80}, {-135, -34, 81}, {-137, -60, 83}, {-126, -82, 85}, {-116, -96, 87}, {-112, -110, 88}, {-122, -128, 90}}),
        new Road("westS", "西岸南路", 5, new double[][]{{-106, 5, 79}, {-112, 28, 77}, {-114, 55, 74}, {-116, 85, 70}, {-114, 113, 67}}),
        new Road("river", "河岸步道", 4, new double[][]{{-32, 26, 79}, {-46, 40, 76}, {-50, 49, 75}, {-49, 57, 75}, {-46, 65, 75}, {-46, 72, 75}, {-53, 80, 74}, {-60, 89, 73}, {-62, 97, 71.5}, {-60, 114, 67}}),
        new Road("garden", "后山花园径", 4, new double[][]{{-52, -106, 82}, {-62, -114, 85.5}, {-62, -127, 88.5}, {-54, -139, 91}, {-24, -147, 92}, {20, -148, 92}, {58, -144, 92}, {80, -134, 90}, {90, -122, 88}, {94, -110, 85}, {92, -100, 83}}),
        new Road("hill", "山丘盘道", 5, new double[][]{{128.5, -73.5, 83.5}, {138, -72, 86}, {150, -70, 88}, {166, -66, 89}, {184, -70, 93}, {190, -84, 97}, {176, -92, 100}, {162, -100, 103}, {164, -118, 107}, {172, -132, 110}, {182, -132, 111.5}, {186, -124, 112}}),
        new Road("eastlink", "轨旁步道", 4, new double[][]{{128, -2, 84.5}, {144, -14, 83}, {150, -34, 82}, {148, -54, 82}, {140, -70, 86}}),
        new Road("camp", "森林营地路", 4, new double[][]{{-135, -34, 81}, {-150, -34, 81}, {-164, -30, 82}, {-182, -14, 87}, {-192, 10, 89}, {-188, 36, 87}, {-174, 60, 82}, {-162, 82, 76}, {-146, 100, 71}, {-128, 112, 67.5}}),
        new Road("alley", "台阶巷", 4, new double[][]{{88, 32, 75.8}, {91, 24, 77.5}, {92, 16, 79.5}, {95, 8, 80}, {98, -2, 80}, {99, -10, 81.5}, {100, -24, 83.5}}),
        new Road("backE", "后院东径", 4, new double[][]{{60, -121, 82}, {70, -120.5, 82.3}, {80, -117, 84}, {93, -112, 85.6}})};
    /** 小径穿过轨道的平交道口：{x1, z1, x2, z2, 半宽}。 */
    static final double[][] CROSSINGS = {{155, -33.5, 166, -33.5, 1.6}, {163, -5, 174, -4.4, 1.6}};
    static boolean crossing(double x, double z) { for (double[] c : CROSSINGS) { double dx = c[2] - c[0], dz = c[3] - c[1], q = G.clamp(((x - c[0]) * dx + (z - c[1]) * dz) / (dx * dx + dz * dz), 0, 1); if (Math.hypot(x - c[0] - q * dx, z - c[1] - q * dz) <= c[4]) return true; } return false; }

    public record Station(String id, String name, double x, double z, String note) {}
    public static final Station[] STATIONS = {
        new Station("central", "中央广场站", 30, 58, "出生广场南侧，地面站"), new Station("harbor", "港湾站", 121, 97, "高架站"), new Station("hill", "山丘站", 158, -60, "热气球起点"),
        new Station("garden", "后花园站", 40, -131, "主楼背后，节庆草坪北侧"), new Station("forest", "林谷站", -159, -14, "迷宫、射箭场、营地"), new Station("beach", "沙滩站", -124, 99, "高架站，酒店与沙滩")};

    /** 台地与场地（圆角矩形或圆）：{x, z, halfW, halfD, y, corner, feather}。 */
    public record Pad(String id, String name, double x, double z, double hw, double hd, double y, double corner, double feather) {
        /** 自然区场地：以缓坡接入周围地形，不砌挡墙。 */
        public boolean soft() { return feather > 5; }
        public double dist(double px, double pz) { double qx = Math.abs(px - x) - hw + corner, qz = Math.abs(pz - z) - hd + corner; return Math.hypot(Math.max(qx, 0), Math.max(qz, 0)) + Math.min(Math.max(qx, qz), 0) - corner; }
    }
    public static final Pad[] PADS = {
        new Pad("spawn", "中央广场", 0, 4, 45, 41, 79, 38, 1), new Pad("fore", "主楼前庭", 0, -40, 58, 14, 79, 6, 1), new Pad("main", "主楼", 0, -82, 60, 34, 82, 6, 1), new Pad("back", "主楼后院", 0, -122, 64, 14, 82, 6, 1),
        new Pad("festival", "节庆草坪", 97, -74, 31, 27, 83, 12, 3), new Pad("axisB", "铁路台地", 0, 58, 66, 14, 75, 6, 2), new Pad("axisA", "海阶台地", 0, 92, 52, 12, 71, 6, 2),
        new Pad("port", "热气球起点", 188, -118, 17, 17, 112, 17, 13), new Pad("landing", "热气球终点", -206, 142, 16, 16, 88, 16, 14), new Pad("light", "灯塔", 210, 180, 13, 13, 80, 13, 12),
        new Pad("harbor", "港湾广场", 122, 121, 31, 10, 67, 5, 2), new Pad("hotel", "海湾酒店", -152, 124, 25, 14, 69, 8, 3), new Pad("maze", "树篱迷宫", -114, -56, 20, 20, 82, 6, 9), new Pad("archery", "射箭场", -196, 48, 16, 22, 86, 7, 12), new Pad("camp", "森林营地", -206, -26, 15, 15, 91, 13, 12),
        new Pad("court", "泉庭", 96, 3, 9, 8, 80, 5, 1), new Pad("glass", "植物温室", -108, -86, 11, 8, 84, 4, 6), new Pad("mill", "水磨坊", -99, 25, 7, 7, 75, 4, 5), new Pad("windmill", "风车", -178, 90, 9, 9, 82, 9, 12)};

    /** 建筑地块：门面中心 (x,z)、朝向、面宽 w、进深 d、地坪 y。局部坐标见 Pen：z=0 为正立面，向内为负。 */
    public record Plot(String id, String street, int x, int z, String face, int w, int d, int y, String use) {
        public int[] rect() { return Plots.rect(new Plots.P(street, x, z, face, w, d, y)); }
    }
    public static final Plot[] PLOTS = {
        // 集市弯街 北/东侧
        new Plot("M0", "market", 52, 4, "south", 11, 12, 79, "花店（可进）"), new Plot("M1", "market", 63, 4, "south", 9, 11, 79, "民居"), new Plot("M2", "market", 75, 6, "south", 13, 13, 78, "面包咖啡馆（可进）"), new Plot("M3", "market", 84, 16, "south", 8, 9, 77, "民居"),
        new Plot("M4", "market", 95, 28, "west", 11, 12, 76, "书店（可进）"), new Plot("M5", "market", 100, 39, "west", 9, 11, 75, "民居"), new Plot("M6", "market", 106, 50, "west", 11, 12, 73, "玩具店（可进）"), new Plot("M7", "market", 110, 61, "west", 9, 10, 72, "民居"),
        // 集市弯街 南/西侧
        new Plot("M8", "market", 53, 17, "north", 12, 12, 79, "客栈（可进）"), new Plot("M9", "market", 65, 22, "north", 9, 10, 78, "民居"), new Plot("M10", "market", 73, 32, "north", 9, 11, 77, "裁缝铺（橱窗）"), new Plot("M11", "market", 86, 46, "east", 11, 11, 75, "陶艺坊（橱窗）"),
        // 山坡街 下侧
        new Plot("U0", "upper", 69, -28, "north", 9, 10, 81, "民居"), new Plot("U1", "upper", 80, -26, "north", 9, 11, 82, "民居"), new Plot("U2", "upper", 91, -21, "north", 11, 12, 83, "音乐厅（可进）"), new Plot("U4", "upper", 111, -3, "north", 11, 11, 84, "民居"), new Plot("U5", "upper", 127, 11, "east", 10, 11, 83, "民居"), new Plot("U6", "upper", 128, 23, "east", 11, 12, 82, "画廊（可进）"), new Plot("U7", "upper", 133, 35, "east", 9, 10, 80, "民居"), new Plot("U8", "upper", 129, 48, "east", 10, 9, 78, "民居"),
        // 山坡街 上侧
        new Plot("U9", "upper", 97, -34, "south", 11, 11, 83, "民居"), new Plot("U10", "upper", 109, -33, "south", 10, 11, 84, "民居"), new Plot("U11", "upper", 121, -23, "south", 11, 13, 84, "民居"), new Plot("U12", "upper", 139, 2, "west", 11, 11, 84, "民居"), new Plot("U13", "upper", 143, 14, "west", 9, 10, 83, "民居"), new Plot("U14", "upper", 145, 26, "west", 11, 12, 82, "民居"), new Plot("U15", "upper", 145, 38, "west", 9, 10, 80, "民居"), new Plot("U16", "upper", 142, 51, "west", 11, 11, 78, "民居"),
        // 三岔口与港湾
        new Plot("H0", "market", 119, 81, "west", 15, 13, 70, "游戏厅（可进）"), new Plot("H1", "promenade", 62, 111, "south", 11, 10, 67, "海鲜餐厅（可进）"), new Plot("H2", "promenade", 75, 111, "south", 12, 10, 67, "潜水店（橱窗）"), new Plot("H3", "promenade", 88, 111, "south", 11, 10, 67, "民居"), new Plot("H4", "promenade", 100, 111, "south", 9, 10, 67, "冰淇淋店（可进）"), new Plot("H5", "promenade", 128, 111, "south", 13, 9, 67, "渔市仓库"), new Plot("H6", "promenade", 142, 112, "south", 11, 10, 67, "船具行"),
        // 西岸村舍
        new Plot("W0", "westS", -117, 20, "east", 10, 10, 78, "村舍"), new Plot("W1", "westS", -119, 36, "east", 9, 10, 76, "村舍"), new Plot("W2", "westS", -120, 56, "east", 11, 10, 74, "村舍"), new Plot("W3", "westS", -107, 44, "west", 9, 9, 75, "村舍"), new Plot("W4", "westS", -109, 66, "west", 10, 9, 73, "陶土坊")};
    /** 外海岛屿。kind: hill 丘岛 / stack 海蚀柱 / bar 沙洲 / atoll 环礁 / reef 礁石群；rx、rz 半径，rot 旋转角，h 海面以上高度。 */
    public record Isle(String kind, double x, double z, double rx, double rz, double rot, double h) {}
    public static final Isle[] ISLES = {
        new Isle("hill", 98, 240, 27, 18, 20, 15), new Isle("stack", 131, 222, 6, 7, 0, 17), new Isle("stack", 140, 233, 4, 4, 0, 10), new Isle("atoll", -40, 254, 30, 21, -15, 3), new Isle("hill", -98, 226, 15, 11, 30, 9), new Isle("stack", -122, 213, 5, 6, 0, 13),
        new Isle("hill", -152, 248, 21, 14, -25, 17), new Isle("reef", 46, 208, 13, 9, 0, 3), new Isle("hill", 22, 306, 36, 23, 10, 21), new Isle("stack", 62, 288, 6, 5, 0, 14), new Isle("bar", -98, 302, 27, 9, 12, 2.2), new Isle("hill", -176, 316, 23, 19, 40, 13),
        new Isle("hill", 172, 266, 18, 12, -35, 12), new Isle("stack", 197, 238, 5, 6, 0, 19), new Isle("stack", 207, 230, 3, 4, 0, 9), new Isle("hill", 252, 266, 25, 16, 15, 18), new Isle("stack", 276, 222, 7, 6, 0, 22), new Isle("bar", 150, 322, 23, 10, -20, 2.4), new Isle("reef", -66, 208, 9, 7, 0, 2),
        new Isle("hill", -302, 132, 18, 27, 15, 15), new Isle("stack", -286, 98, 5, 6, 0, 14), new Isle("stack", -279, 111, 3, 3, 0, 8), new Isle("hill", -334, 22, 22, 31, -10, 20), new Isle("stack", -298, -18, 6, 7, 0, 18), new Isle("reef", -290, 58, 12, 15, 0, 3), new Isle("hill", -322, -120, 17, 21, 20, 12), new Isle("hill", -274, 218, 16, 23, -30, 14), new Isle("bar", -236, 240, 15, 7, 25, 2),
        new Isle("hill", 314, -40, 18, 29, 10, 17), new Isle("stack", 288, -86, 6, 7, 0, 20), new Isle("stack", 296, -73, 4, 4, 0, 12), new Isle("hill", 306, 92, 14, 21, -15, 11), new Isle("reef", 280, 62, 9, 13, 0, 3), new Isle("bar", 322, 176, 21, 9, 60, 2.2), new Isle("hill", 334, -176, 19, 22, 0, 15),
        new Isle("hill", -62, -334, 31, 18, 8, 16), new Isle("stack", 12, -308, 6, 6, 0, 21), new Isle("stack", 24, -317, 4, 5, 0, 13), new Isle("hill", 162, -326, 23, 16, -12, 14), new Isle("hill", -236, -302, 25, 18, 30, 19), new Isle("stack", -206, -280, 5, 5, 0, 16), new Isle("reef", 238, -258, 12, 12, 0, 4)};

    /** 道路纵坡：钉住台地、平交口、立交与路口的高度，其余路段坡度不超过每格 0.4，保证全程以半砖过渡。 */
    static void grades() {
        for (int i = 0; i < ROADS.length; i++) { Spline r = ROADS[i].sp; double[] pin = new double[r.n]; Arrays.fill(pin, -1); Spline q = rail();
            for (int k = 0; k < r.n; k++) { double px = r.x[k], pz = r.z[k], y = r.y[k]; for (Pad p : PADS) if (!p.soft() && p.dist(px, pz) <= .5 && Math.abs(p.y() - y) < 2.6) pin[k] = p.y(); int n = q.nearest(px, pz); double d = Math.hypot(q.x[n] - px, q.z[n] - pz), ry = Math.round(q.y[n] * 2) / 2.0; if (d < 4.6) { if (Math.abs(ry - y) < 2.6) pin[k] = ry; else if (y > ry) pin[k] = Math.max(y, ry + 6.5); else pin[k] = Math.min(y, ry - 6); }
                for (int j = 0; j < i; j++) { Spline o = ROADS[j].sp; int m = o.nearest(px, pz); if (Math.hypot(o.x[m] - px, o.z[m] - pz) < ROADS[j].w / 2 + .6 && Math.abs(o.y[m] - y) < 4) pin[k] = o.y[m]; } }
            double[] y = new double[r.n]; for (int k = 0; k < r.n; k++) { if (pin[k] >= 0) { y[k] = pin[k]; continue; } double lo = -1e9, hi = 1e9; for (int m = 0; m < r.n; m++) if (pin[m] >= 0) { double e = .2 * Math.abs(m - k); lo = Math.max(lo, pin[m] - e); hi = Math.min(hi, pin[m] + e); } y[k] = lo > hi ? (lo + hi) / 2 : G.clamp(r.y[k], lo, hi); } System.arraycopy(y, 0, r.y, 0, r.n); }
    }

    static Spline rail, river, coast, creek;
    public static Spline rail() { return rail == null ? rail = new Spline(RAIL, true) : rail; }
    public static Spline river() { return river == null ? river = new Spline(RIVER, false) : river; }
    public static Spline creek() { return creek == null ? creek = new Spline(CREEK, false) : creek; }
    public static Spline coast() { return coast == null ? coast = new Spline(COAST, true) : coast; }
}
