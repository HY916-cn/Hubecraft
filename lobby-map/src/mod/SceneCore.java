package mod;

import lobby.*;

/** 中央广场、中轴花园、河岸步道与北园的沿路小景。每处先核对占地再摆放，细小物件为方块展示实体（标签 lobby_scene）。 */
public final class SceneCore {
    public static void build(G g, Terrain t) {
        Pen p = Pen.site(g, -36, 80, -6, "east"); if (ok(t, "鸽舍", p, -3, 0, 3, 4, 4, 0, true, 0)) pigeons(p);
        p = Pen.site(g, 35, 80, -9, "west"); if (ok(t, "花车", p, -2, -1, 2, 1, 4, 0, true, 0)) flowers(p);
        p = Pen.site(g, -25, 80, 31, "north"); if (ok(t, "街头钢琴", p, -3, 0, 1, 2, 3, 0, true, 0)) piano(p);
        p = Pen.site(g, 27, 80, 28, "north"); if (ok(t, "明信片亭", p, -1, -1, 2, 1, 4, 0, true, 0)) cards(p);
        p = Pen.site(g, -56, 80, -43, "east"); if (ok(t, "露天咖啡", p, -3, -1, 3, 5, 4, 0, true, 0)) cafe(p);
        p = Pen.site(g, 36, 80, -31, "south"); if (ok(t, "写生架", p, -1, -1, 4, 2, 4, 0, true, 0)) painter(p, 70);
        p = Pen.site(g, 16, 76, 67, "west"); if (ok(t, "行李车", p, -1, 0, 1, 0, 3, 0, true, 0)) luggage(p);
        p = Pen.site(g, 19, 72, 85, "east"); if (ok(t, "棋钟", p, -1, 0, 1, 1, 3, 0, false, 1)) clock(p);
        p = Pen.site(g, -25, 76, 48, "south"); if (ok(t, "滚球场", p, -4, -3, 4, 2, 3, 0, false, 1)) boules(p);
        p = Pen.site(g, -44, 76, 49, "south"); if (ok(t, "看火车的人", p, -2, -1, 1, 1, 3, 0, false, 1)) watcher(p);
        p = Pen.site(g, -52, 76, 33, "east"); if (ok(t, "柳荫水塘", p, -4, -4, 4, 4, 3, 1, false, 1)) pond(p);
        p = Pen.site(g, -31, 76, 67, "east"); if (ok(t, "露天电影", p, -3, 0, 3, 6, 3, 0, false, 1)) cinema(p);
        p = Pen.site(g, -50, 72, 92, "south"); if (ok(t, "晨练瑜伽", p, -2, -1, 2, 2, 3, 0, false, 2)) yoga(p);
        p = Pen.site(g, -59, 83, -80, "east"); if (ok(t, "漂流书箱", p, -1, 0, 3, 1, 3, 0, true, 0)) books(p);
        p = Pen.site(g, -59, 83, -74, "east"); if (ok(t, "单车", p, -1, 0, 1, 0, 2, 0, true, 0)) at(p, 0, 0, -.22, 0).kit().bike("red_terracotta", true);
        p = Pen.site(g, 59, 83, -88, "west"); if (ok(t, "电话亭", p, -1, 0, 1, 1, 3, 0, true, 0)) phone(p);
        p = Pen.site(g, 59, 83, -102, "west"); if (ok(t, "玫瑰园的求婚", p, -2, 0, 2, 0, 3, 0, true, 0)) proposal(p);
        p = Pen.site(g, 59, 83, -95, "west"); if (ok(t, "玫瑰推车", p, -1, 0, 1, 0, 3, 0, true, 0)) barrow(p);
        p = Pen.site(g, 57, 83, -74, "west"); if (ok(t, "跳房子", p, -3, -2, 3, 1, 3, 0, true, 0)) hopscotch(p);
        p = Pen.site(g, -38, 76, 69, "west"); if (ok(t, "纸风车", p, -1, -1, 1, 1, 2, 0, false, 2)) pinwheels(p);
        sails(new Pen(g, 0, 0, 0));
    }

    /** 核对并登记局部范围 (x0,z0)–(x1,z1)，外圈 m 格不长树木与高草；不能放时返回 false。 */
    static boolean ok(Terrain t, String name, Pen p, int x0, int z0, int x1, int z1, int h, int slope, boolean plaza, int m) {
        int a = p.wx(x0, z0), b = p.wx(x1, z1), c = p.wz(x0, z0), d = p.wz(x1, z1), ax = Math.min(a, b), bx = Math.max(a, b), az = Math.min(c, d), bz = Math.max(c, d); if (!SceneKit.fits(p.g, t, name, ax, az, bx, bz, h, slope, plaza)) return false; SceneKit.claim(p.g, ax, az, bx, bz, m); return true;
    }
    /** 展示实体的局部坐标：(x,y,z) 为原点，yaw 为正面朝向（0 南、90 东、180 北、-90 西）；side 向看者右手、up 向上、out 向正面前方。 */
    record At(G g, double x, double y, double z, double yaw) {
        At add(double side, double up, double out, double w, double h, double d, double turn, double roll, String b) { double a = Math.toRadians(yaw), s = Math.sin(a), c = Math.cos(a); Txt.block(g, "lobby_scene", x + c * side + s * out, y + up, z - s * side + c * out, w, h, d, yaw + turn, roll, b, ""); return this; }
        At put(double side, double up, double out, double w, double h, double d, double roll, String b) { return add(side, up, out, w, h, d, 0, roll, b); }
        /** 前后倾斜的板：宽 w、高 h、厚 d，上沿向后仰 tilt 度。 */
        At lean(double side, double up, double out, double w, double h, double d, double tilt, String b) { return add(side, up, out, d, h, w, 90, -tilt, b); }
        /** 立着的圆片（正八边形），rad 为半径。 */
        At dial(double side, double up, double out, double rad, double d, String b) { for (int i = 0; i < 4; i++) put(side, up, out, rad * 2, rad * .828, d, i * 45, b); return this; }
        /** 同一落脚处的共用精细件：车轮、圆盘、单车、猫、布偶熊与纸风车。 */
        SceneProps kit() { return new SceneProps(g, x, y, z, yaw); }
    }
    /** 画笔局部位置 (u,y,v) 处的展示实体坐标，格心为整数；yaw 相对画笔正面。 */
    static At at(Pen p, double u, double y, double v, double yaw) { double a = p.r == 0 ? u : p.r == 1 ? -v : p.r == 2 ? -u : v, b = p.r == 0 ? v : p.r == 1 ? u : p.r == 2 ? -v : -u; return new At(p.g, p.ox + .5 + a, p.oy + y, p.oz + .5 + b, yaw + new int[]{0, -90, 180, 90}[p.r]); }

    /** 鸽子：yaw 为头的朝向；peck 为真时低头啄食。 */
    static void pigeon(Pen p, double u, double y, double v, double yaw, boolean peck, String body, String wing) {
        At q = at(p, u, y, v, yaw - 90); if (peck) q.put(0, .2, 0, .34, .18, .19, -24, body).put(.2, .09, 0, .13, .17, .13, -40, body).put(-.21, .3, 0, .28, .05, .17, -24, wing); else q.put(0, .2, 0, .34, .18, .19, 32, body).put(.15, .41, 0, .13, .18, .13, 0, body).put(-.21, .12, 0, .3, .05, .17, 32, wing);
    }

    /** 鸽舍：白石小屋立在木柱上，铜绿尖顶、一圈歇脚木台；长椅前撒着面包，鸽子落在台上、椅背上和地上。 */
    static void pigeons(Pen p) {
        p.fill(2, 0, 2, 2, 1, 2, "pale_oak_fence"); at(p, 2, 0, 2, 0).kit().disc(.07, .48, .14, "smooth_quartz"); p.set(2, 2, 2, "smooth_quartz"); p.set(2, 3, 2, "waxed_oxidized_cut_copper"); p.set(1, 1, 2, "lantern[hanging=true]"); int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; String[] in = {"west", "east", "north", "south"}; for (int i = 0; i < 4; i++) { p.set(2 + d[i][0], 2, 2 + d[i][1], "pale_oak_trapdoor[half=bottom]"); p.set(2 + d[i][0], 3, 2 + d[i][1], "waxed_oxidized_cut_copper_stairs[facing=" + in[i] + "]"); }
        for (int s : new int[]{-1, 1}) at(p, 2, 2, 2.5, 0).put(s * .22, .52, 0, .22, .34, .03, 0, "black_concrete"); Kit.bench(p, -2, 0, 0, 3, "south", "birch"); Txt.frame(p, -1, 0, 2, "up", "{id:\"minecraft:bread\",count:1}", true);
        pigeon(p, -1.7, 0, 1.9, 70, true, "white_concrete", "light_gray_concrete"); pigeon(p, -.2, 0, 2.5, -130, true, "light_gray_concrete", "gray_concrete"); pigeon(p, 1.9, 2.19, 3.05, 40, false, "light_gray_concrete", "gray_concrete"); pigeon(p, -1.4, 1, -.22, 50, false, "white_concrete", "light_gray_concrete");
    }

    /** 花车：樱木独轮货车，粉白条篷下两层盆花，车把朝右。 */
    static void flowers(Pen p) {
        String[] a = {"pink_tulip", "azure_bluet", "red_tulip"}, b = {"allium", "white_tulip", "poppy"};
        for (int x = -1; x <= 1; x++) { p.set(x, 0, 0, "cherry_slab[type=top]"); p.set(x, 0, -1, "cherry_slab[type=top]"); p.set(x, 1, 0, "potted_" + a[x + 1]); p.set(x, 1, -1, "barrel[facing=south]"); p.set(x, 2, -1, "potted_" + b[x + 1]); }
        for (int s : new int[]{-2, 2}) p.fill(s, 0, -1, s, 2, -1, "cherry_fence"); Kit.awning(p, -2, 2, 3, -2, 3, "pink", "white"); p.set(-2, 0, 0, "potted_flowering_azalea_bush"); p.set(-2, 0, 1, "potted_orange_tulip"); p.set(1, 2, 0, "lantern[hanging=true]");
        at(p, 0, 0, .54, 0).kit().wheel(.2, .5, 0, .5, .09, .08, "dark_oak_planks", "stripped_oak_wood", "waxed_copper_block").put(-1.3, .25, -.2, .1, .5, .1, 0, "dark_oak_planks").put(1.9, .8, -.3, .95, .08, .08, 8, "dark_oak_planks").put(1.9, .8, -1.2, .95, .08, .08, 8, "dark_oak_planks");
    }

    /** 街头钢琴：花砖立式琴、红绒圆凳与摊开的琴谱，灰猫在琴顶打盹；旁边敞着小提琴盒，盒里有几枚硬币。 */
    static void piano(Pen p) {
        p.set(0, 0, 0, "light_blue_glazed_terracotta[facing=south]"); p.set(1, 0, 0, "light_blue_glazed_terracotta[facing=west]"); p.fill(0, 1, 0, 1, 1, 0, "smooth_quartz_slab[type=bottom]"); p.set(-1, 0, 0, "lantern"); at(p, .2, 1.5, .05, 0).kit().nap("light_gray_wool", "gray_wool", "white_wool");
        at(p, .5, 0, .5, 0).put(0, .74, .2, 1.96, .1, .42, 0, "dark_oak_planks").put(0, .81, .22, 1.8, .05, .3, 0, "smooth_quartz").put(-.62, .85, .16, .3, .04, .16, 0, "black_concrete").put(-.05, .85, .16, .44, .04, .16, 0, "black_concrete").put(.55, .85, .16, .3, .04, .16, 0, "black_concrete").lean(.1, 1.1, .08, .56, .38, .03, 10, "white_wool").put(.1, .26, .95, .09, .42, .09, 0, "dark_oak_planks"); at(p, .6, 0, 1.45, 0).kit().disc(.5, .25, .1, "red_wool").disc(.03, .17, .06, "dark_oak_planks");
        at(p, -2, 0, 1, 20).put(0, .06, 0, 1, .12, .4, 0, "gray_wool").put(0, .13, 0, .9, .02, .3, 0, "red_wool").lean(0, .28, -.24, 1, .4, .05, 14, "gray_wool").put(-.18, .17, 0, .4, .06, .2, 0, "acacia_planks").put(.2, .17, 0, .38, .05, .05, 0, "dark_oak_planks").put(.32, .16, .1, .07, .03, .07, 45, "gold_block");
    }

    /** 明信片亭：铜绿小亭，背板上插满花砖图案的明信片，台面摆着贝壳；一旁是海军蓝邮筒。 */
    static void cards(Pen p) {
        p.fill(-1, 0, 0, 1, 0, 0, "waxed_oxidized_cut_copper"); p.fill(-1, 0, -1, 1, 2, -1, "waxed_oxidized_copper"); Kit.awning(p, -1, 1, 2, -1, 2, "cyan", "white"); for (int x = -1; x <= 1; x++) p.set(x, 3, -1, "waxed_oxidized_cut_copper_slab[type=bottom]");
        p.set(-1, 1, 0, "lantern"); Txt.frame(p, 0, 1, 0, "up", "{id:\"minecraft:nautilus_shell\",count:1}", true); Txt.frame(p, 1, 1, 0, "up", "{id:\"minecraft:painting\",count:1}", true);
        String[] c = {"light_blue", "white", "yellow", "cyan", "orange", "blue", "lime", "pink"}; At q = at(p, 0, 0, -.5, 0); for (int i = 0; i < 8; i++) q.put(-1.05 + .7 * (i % 4), 1.32 + .4 * (i / 4), .03, .42, .3, .03, 0, c[i] + "_glazed_terracotta");
        p.set(2, 0, 0, "blue_concrete"); p.set(2, 1, 0, "blue_concrete_slab[type=bottom]"); at(p, 2, 0, .5, 0).put(0, 1.18, .02, .5, .07, .04, 0, "black_concrete").put(0, .98, 0, 1.04, .08, .06, 0, "gold_block").put(0, .6, .02, .24, .24, .04, 45, "gold_block");
    }

    /** 露天咖啡：小车上一台铜咖啡机，两张小桌留着喝到一半的咖啡和一本书。 */
    static void cafe(Pen p) {
        p.fill(-1, 0, 0, 1, 0, 0, "stripped_pale_oak_wood"); for (int s : new int[]{-2, 2}) p.fill(s, 0, -1, s, 2, -1, "dark_oak_fence"); Kit.awning(p, -2, 2, 3, -2, 3, "brown", "white"); p.set(-2, 0, 0, "barrel[facing=up]"); p.set(-2, 1, 0, "potted_fern"); p.set(-1, 2, 0, "lantern[hanging=true]");
        at(p, 0, 0, 0, 0).put(0, 1.03, 0, 3.1, .06, 1.1, 0, "dark_oak_planks").put(.6, 1.32, -.06, .7, .4, .44, 0, "waxed_copper_block").put(.6, 1.55, -.06, .78, .06, .52, 0, "gold_block").put(.6, 1.09, .3, .56, .05, .28, 0, "iron_block").put(.6, 1.34, .22, .16, .14, .16, 0, "iron_block").put(.6, 1.3, .4, .06, .06, .26, 0, "black_concrete").put(.42, 1.64, -.06, .13, .12, .13, 0, "white_concrete").put(.62, 1.64, -.06, .13, .12, .13, 0, "white_concrete").put(-.7, 1.21, .1, .26, .3, .26, 0, "brown_terracotta");
        for (int s : new int[]{-1, 1}) { Pen q = p.at(s * 2, 0, s < 0 ? 4 : 3); q.set(0, 0, 0, "dark_oak_fence"); at(q, 0, 0, 0, 0).kit().disc(1.03, .5, .06, "dark_oak_planks"); Kit.chair(q, s, 0, 0, s < 0 ? "east" : "west", "birch"); Kit.chair(q, 0, 0, 1, "north", "birch"); at(q, 0, 1.06, 0, s * 20).put(-.2, .01, .05, .26, .02, .26, 0, "white_concrete").put(-.2, .08, .05, .14, .12, .14, 0, "white_concrete"); }
    }

    /** 写生架：画布上是没画完的主楼，画者的凳子、调色板与颜料还在。 */
    static void painter(Pen p, double yaw) {
        Kit.parasol(p, 3, 0, 1, 3, 1, "white", "white"); at(p, 3, 0, 1, 0).kit().disc(.06, .4, .12, "smooth_quartz"); p.set(2, 0, -1, "lantern"); at(p, 1.7, 0, .7, yaw).put(0, .22, 0, .09, .4, .09, 0, "stripped_birch_wood").kit().disc(.46, .23, .08, "red_wool").disc(.03, .17, .06, "stripped_birch_wood"); double k = Math.toRadians(12), s = Math.sin(k), c = Math.cos(k); At q = at(p, 0, 0, 0, yaw); String[] m = {"white_wool", "light_blue_wool", "stone", "smooth_sandstone", "waxed_oxidized_copper", "white_terracotta", "waxed_oxidized_copper"}; double[][] v = {{0, .36, 1, .72, .04}, {0, .42, .9, .5, .05}, {0, .13, .9, .12, .05}, {0, .3, .74, .22, .06}, {0, .43, .78, .06, .07}, {0, .4, .2, .42, .08}, {0, .64, .24, .07, .09}};
        for (int i = 0; i < 7; i++) q.lean(v[i][0], .82 + v[i][1] * c + (v[i][4] - .04) / 2 * s, -v[i][1] * s + (v[i][4] - .04) / 2 * c, v[i][2], v[i][3], v[i][4], 12, m[i]);
        q.put(0, .8, .05, .9, .05, .14, 0, "stripped_birch_wood").add(-.36, .78, -.06, .06, 1.58, .06, 0, -6, "stripped_birch_wood").add(.36, .78, -.06, .06, 1.58, .06, 0, 6, "stripped_birch_wood").lean(0, .74, -.42, .06, 1.6, .05, -20, "stripped_birch_wood");
    }

    /** 行李车：列车公司的海军蓝箱车，象牙白包边、黄铜拉杆与透空小轮；顶上码着手提箱和帽盒，脚边立着一只珊瑚红小皮箱。 */
    static void luggage(Pen p) {
        String w = "smooth_quartz", b = "gold_block", r = "red_terracotta"; At q = at(p, -.25, 0, 0, 0).put(0, .6, 0, 1.66, .5, .76, 0, "blue_concrete").put(0, .36, 0, 1.74, .07, .84, 0, w).put(0, .86, 0, 1.74, .07, .84, 0, w).put(-.83, .61, 0, .08, .5, .82, 0, w).put(.83, .61, 0, .08, .5, .82, 0, w).put(0, .61, .39, .2, .2, .03, 45, b);
        q.kit().wheel(-.55, .2, .42, .2, .045, .05, "gray_concrete", b, b).wheel(.55, .2, .42, .2, .045, .05, "gray_concrete", b, b).bar(-.86, .4, -1.16, 1.04, 0, .05, b).put(-1.17, 1.06, 0, .05, .05, .46, 0, b); q.put(-.3, 1.06, 0, .82, .34, .46, 0, "smooth_sandstone").put(-.3, 1.06, 0, .08, .36, .48, 0, "stripped_dark_oak_wood"); at(p, .2, .9, 0, 0).kit().disc(.13, .24, .26, "blue_concrete").disc(.27, .26, .06, w);
        at(p, 1.05, 0, .12, -12).put(0, .24, 0, .58, .46, .2, 0, r).put(-.17, .24, .01, .05, .47, .21, 0, b).put(.17, .24, .01, .05, .47, .21, 0, b).put(0, .51, 0, .2, .05, .05, 0, b);
    }

    /** 大棋钟：深木钟壳镶浅色线脚，两面白盘各套黄铜细圈；左侧按钮已经按下，等着对手落子。 */
    static void clock(Pen p) {
        p.fill(-1, 0, 0, 1, 1, 0, "stripped_dark_oak_wood"); At q = at(p, 0, 0, .5, 0).put(0, .09, -.5, 3.12, .18, 1.12, 0, "stripped_birch_wood").put(0, 1.97, -.5, 3.1, .08, 1.1, 0, "stripped_birch_wood"); String k = "black_concrete", b = "gold_block";
        for (int s : new int[]{-1, 1}) { q.kit().wheel(s * .75, 1.06, 0, .64, .06, .05, b, b, b); q.dial(s * .75, 1.06, .04, .58, .06, "smooth_quartz").put(s * .75 + .08, 1.2, .09, .06, .32, .04, -30, k).put(s * .75 - (s > 0 ? .16 : -.12), 1.06 + (s > 0 ? .05 : .16), .09, .05, .42, .04, s > 0 ? 70 : -38, k); at(p, s * .75, 2, 0, 0).kit().disc(s > 0 ? .05 : .1, .12, s > 0 ? .06 : .18, b).disc(s > 0 ? .1 : .22, .22, .08, b); }
    }

    /** 滚球场：细沙场地围着原木边框，铁球与铜球散在小木球旁；木牌上用彩色木栓记分，长椅上留着外套和半杯橘汁；场地冬天不积雪。 */
    static void boules(Pen p) {
        for (int x = -4; x <= 4; x++) for (int z = -2; z <= 2; z++) { boolean e = Math.abs(x) == 4, f = Math.abs(z) == 2; p.set(x, -1, z, e ? "stripped_spruce_log[axis=z]" : f ? "stripped_spruce_log[axis=x]" : "~sand*3|smooth_sandstone|gravel"); if (!e && !f) p.set(x, 0, z, "light[level=0]"); }
        double[][] b = {{1.6, -.4}, {2.4, .3}, {1, .6}, {1.9, -.9}, {-.9, .2}, {2.9, -.3}}; At q = at(p, 0, 0, 0, 0); for (int i = 0; i < 6; i++) q.add(b[i][0], .09, b[i][1], .18, .18, .18, 17 + i * 23, 0, i % 2 == 0 ? "iron_block" : "waxed_copper_block"); q.add(1.95, .05, .1, .1, .1, .1, 30, 0, "yellow_wool");
        Kit.bench(p, 0, 0, -3, 3, "south", "spruce"); at(p, 2, .5, -3, 0).lean(.1, .3, -.02, .7, .62, .1, 12, "blue_wool"); at(p, 0, .5, -3, 0).put(0, .12, .25, .13, .24, .13, 0, "orange_terracotta");
        p.set(-2, 0, -3, "lantern"); p.set(-3, 0, -3, "spruce_fence"); q = at(p, -3, 0, -3, 0).put(0, 1.3, .1, .9, .56, .08, 0, "stripped_oak_wood"); for (int i = 0; i < 4; i++) q.put(i < 3 ? -.26 + i * .2 : -.26, i < 3 ? 1.42 : 1.18, .16, .1, .1, .1, 0, i < 3 ? "blue_concrete" : "red_terracotta");
    }

    /** 看火车的人：蓝布折椅、对准铁轨的三脚架相机，木箱上放着保温壶与一列小火车模型。 */
    static void watcher(Pen p) {
        p.set(0, 0, 0, "blue_wool_stairs[facing=north]"); p.set(-1, 0, 0, "spruce_slab[type=bottom]"); p.set(-2, 0, 0, "lantern");
        for (int i = 0; i < 3; i++) at(p, 1, 0, .6, i * 120).put(.17, .6, 0, .05, 1.26, .05, 16, "dark_oak_planks"); at(p, 1, 0, .6, 40).put(0, 1.3, 0, .3, .2, .16, 0, "black_concrete").put(0, 1.3, .16, .13, .13, .2, 0, "gray_concrete").put(0, 1.3, .27, .15, .15, .04, 0, "gold_block");
        at(p, -1, .5, 0, 0).put(-.28, .16, -.2, .14, .32, .14, 0, "waxed_oxidized_copper").put(-.28, .36, -.2, .1, .08, .1, 0, "white_concrete").add(.05, .1, .15, .62, .16, .15, 8, 0, "blue_concrete").add(.05, .1, .15, .64, .05, .17, 8, 0, "smooth_quartz").add(.05, .02, .15, .6, .04, .2, 8, 0, "black_concrete"); at(p, 0, .5, .25, 12).put(0, .02, 0, .34, .04, .26, 0, "red_terracotta");
    }

    /** 柳荫水塘：垂柳下一汪浅水，睡莲、芦苇与踏石，入夜水里透着微光；彩绘木鸭领着两只小鸭，铜人坐在对岸垂钓。 */
    static void pond(Pen p) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x / 3.7, z / 3.3) + .12 * G.noise(p.wx(x, z) * .4, p.wz(x, z) * .4, 901); if (d >= 1.3) continue; p.set(x, -1, z, d < 1 ? "water" : "moss_block*5|mossy_cobblestone*2|stone"); if (d < 1) p.set(x, -2, z, "~gravel*2|clay|sand"); else if (z < 0 && G.rnd(p.wx(x, z), 1, p.wz(x, z), 902) < .45) p.set(x, 0, z, "~sugar_cane|fern|large_fern"); }
        for (int[] q : new int[][]{{1, 3}, {-1, 2}, {-2, 1}}) p.set(q[0], -1, q[1], "mossy_cobblestone"); for (int[] q : new int[][]{{2, -1}, {-1, -2}, {-2, -1}}) p.set(q[0], 0, q[1], "lily_pad"); p.set(2, -1, -1, "light[level=14,waterlogged=true]"); Flora.willow(p.g, p.wx(4, -5), p.oy - 1, p.wz(4, -5), .8);
        at(p, .8, -.12, .1, -30).put(0, .13, 0, .54, .22, .3, 0, "stripped_spruce_wood").put(.21, .37, 0, .18, .26, .18, 0, "waxed_oxidized_copper").put(.35, .39, 0, .13, .05, .11, 0, "yellow_concrete"); for (int i = 0; i < 2; i++) at(p, .1 - i * .7, -.12, -.1 + i * .1, -40 - i * 20).put(0, .1, 0, .28, .15, .17, 0, "yellow_terracotta").put(.1, .23, 0, .12, .13, .12, 0, "yellow_terracotta");
        p.set(-2, -1, -3, "moss_block"); p.set(-2, 0, -3, "firefly_bush"); p.set(3, -1, -3, "mossy_cobblestone"); p.set(3, 0, -3, "lantern"); p.set(2, -1, -3, "mossy_cobblestone"); p.set(2, 0, -3, "waxed_oxidized_copper_golem_statue[copper_golem_pose=sitting,facing=south]"); at(p, 2, 0, -3, 0).lean(.2, .95, .95, .05, 1.7, .05, -58, "stripped_bamboo_block").put(.2, .62, 1.66, .02, 1.5, .02, 0, "white_wool").put(.2, -.08, 1.66, .1, .12, .1, 0, "red_terracotta");
    }

    /** 露天电影：樱花树下支起木背板白幕，放着那部月亮被火箭砸中眼睛的老片；三只软垫椅，放映机旁还有半桶爆米花。 */
    static void cinema(Pen p) {
        for (int s : new int[]{-3, 3}) { p.fill(s, 0, 0, s, 2, 0, "dark_oak_fence"); p.set(s, 2, 1, "dark_oak_fence"); p.set(s, 1, 1, "lantern[hanging=true]"); } p.fill(-3, 3, 0, 3, 3, 0, "dark_oak_fence"); p.fill(-2, 0, 0, 2, 2, 0, "spruce_trapdoor[open=true,facing=south]");
        At q = at(p, 0, 0, -.27, 0).put(0, 1.7, 0, 5.3, 2.6, .05, 0, "white_wool").put(0, 1.7, .03, 4.9, 2.2, .04, 0, "gray_wool").dial(-.3, 1.62, .06, .95, .04, "smooth_quartz").put(-.72, 1.86, .1, .24, .2, .04, 0, "gray_concrete").put(.3, 1.96, .12, .86, .36, .08, 32, "light_gray_concrete").put(.68, 2.2, .14, .12, .56, .08, 32, "iron_block").put(-.42, 1.14, .1, .46, .1, .04, -8, "gray_concrete");
        String[] c = {"cyan", "white", "light_blue"}; for (int i = 0; i < 3; i++) Kit.chair(p, i * 2 - 2, 0, 4 + i % 2, "north", c[i] + "_wool"); p.set(-1, 0, 4, "white_carpet"); Kit.table(p, 2, 0, 6, "dark_oak");
        at(p, 2, 1.06, 6, 180).put(0, .16, 0, .24, .3, .5, 0, "black_concrete").put(0, .18, .32, .13, .13, .16, 0, "gold_block"); at(p, 1, 0, 4, 15).put(0, .16, 0, .24, .32, .24, 0, "red_wool").put(0, .34, 0, .22, .08, .22, 0, "yellow_wool");
    }

    /** 晨练瑜伽：三张垫子朝着海铺开，一张还卷着，圆凳上叠着毛巾，旁边是喝了一半的水；垫子下的格子冬天不积雪。 */
    static void yoga(Pen p) {
        String[] c = {"cyan", "white", "pink"}; for (int i = 0; i < 3; i++) { for (int z = 0; z <= 1; z++) p.set(i * 2 - 2, 0, z, "light[level=5]"); at(p, i * 2 - 2, 0, .5, i * 3 - 3).put(0, .02, 0, .78, .04, 1.86, 0, c[i] + "_wool"); } p.set(1, 0, -1, "lantern");
        At q = at(p, 2, 0, -1, 0).put(0, .22, 0, .1, .36, .1, 0, "stripped_birch_wood"); q.kit().disc(.43, .34, .08, "birch_planks").disc(.04, .24, .08, "birch_planks"); for (int i = 0; i < 3; i++) q.add(0, .52 + i * .1, 0, .46, .09, .34, i * 7, 0, i == 1 ? "light_blue_wool" : "white_wool"); q = at(p, 0, .04, -.2, 88); for (int i = 0; i < 2; i++) q.put(0, .11, 0, .2, .2, .7, i * 45, "light_blue_wool");
        for (int i = 0; i < 2; i++) at(p, i * 2 - 1.75, .04, 1.1, 0).put(0, .13, 0, .09, .26, .09, 0, "light_blue_stained_glass").put(0, .28, 0, .06, .05, .06, 0, "white_concrete");
    }

    /** 漂流书箱：尖顶小屋形书箱立在长椅旁，椅上摊着一本书，橘猫端坐一头。 */
    static void books(Pen p) {
        p.set(-1, 0, 0, "dark_oak_fence"); at(p, -1, 0, 0, 0).kit().disc(.05, .4, .1, "smooth_sandstone"); Txt.books(p, -1, 1, 0, "south"); for (int s : new int[]{-1, 1}) at(p, -1, 2, 0, 0).put(s * .29, .2, 0, .82, .1, 1.24, -35 * s, "waxed_oxidized_copper");
        Kit.bench(p, 1, 0, 0, 2, "south", "spruce"); at(p, 1, .5, .24, 10).put(-.11, .03, 0, .22, .05, .3, 4, "white_wool").put(.11, .03, 0, .22, .05, .3, -4, "white_wool"); at(p, 2, .5, .2, -18).kit().cat("orange_wool", "orange_terracotta", "white_wool");
    }

    /** 电话亭：铜绿小亭顶着暖黄灯箱，听筒还悬在半空，伞忘在门边。 */
    static void phone(Pen p) {
        String b = "waxed_oxidized_copper_trapdoor[open=true,facing="; for (int y = 0; y < 2; y++) { p.set(-1, y, 0, b + "west]"); p.set(1, y, 0, b + "east]"); p.set(0, y, 0, b + "south]"); } p.set(0, 2, 0, "ochre_froglight"); p.set(-1, 2, 0, b + "west]"); p.set(1, 2, 0, b + "east]"); p.set(0, 2, 1, b + "south]"); at(p, 0, 3, 0, 0).put(0, .07, .05, 1.6, .14, 1.5, 0, "waxed_oxidized_cut_copper").put(0, .2, .05, 1.1, .14, 1, 0, "waxed_oxidized_cut_copper");
        at(p, 0, 0, -.28, 0).put(.12, 1.3, .03, .34, .46, .14, 0, "black_concrete").put(.12, 1.3, .12, .18, .18, .04, 45, "gold_block").put(-.18, .98, .05, .02, .5, .02, 0, "gray_concrete").put(-.18, .7, .05, .07, .3, .07, 14, "black_concrete").put(0, .82, .08, .7, .05, .26, 0, "stripped_dark_oak_wood").put(.12, .88, .1, .28, .07, .2, 5, "yellow_terracotta");
        at(p, 1, 0, .5, 0).put(-.1, .42, .02, .11, .66, .11, -10, "blue_wool").put(-.03, .85, .02, .04, .26, .04, -10, "stripped_dark_oak_wood"); p.set(-1, 0, 1, "potted_white_tulip");
    }

    /** 玫瑰园的求婚：小圆桌正对喷泉，戒指盒打开着，两杯香槟，瓶里插着刚剪的玫瑰，桌脚散落花瓣。 */
    static void proposal(Pen p) {
        p.set(0, 0, 0, "pale_oak_fence"); at(p, 0, 0, 0, 0).kit().disc(1.03, .56, .06, "white_wool").disc(.05, .34, .1, "pale_oak_planks"); for (int s : new int[]{-1, 1}) { Kit.chair(p, s, 0, 0, s < 0 ? "east" : "west", "pale_oak"); p.set(s * 2, 0, 0, "lantern"); }
        at(p, 0, 1.06, 0, 0).put(.02, .04, .3, .18, .08, .14, 0, "red_terracotta").lean(.02, .13, .2, .18, .15, .04, 16, "red_terracotta").put(.02, .11, .3, .05, .05, .05, 45, "gold_block").put(-.3, .12, .12, .07, .24, .07, 0, "yellow_stained_glass").put(.32, .12, .1, .07, .24, .07, 0, "yellow_stained_glass").put(.16, .13, -.22, .26, .26, .26, 0, "iron_block").put(.2, .36, -.22, .1, .4, .1, -16, "green_terracotta").put(-.2, .09, -.2, .13, .18, .13, 0, "light_blue_stained_glass").put(-.2, .42, -.2, .6, .6, .6, 0, "poppy");
        double[][] d = {{-.4, .9}, {.2, 1.2}, {.7, .85}}; for (int i = 0; i < 3; i++) at(p, d[i][0], 0, d[i][1], i * 40).put(0, .01, 0, .14, .02, .1, 0, i % 2 == 0 ? "red_wool" : "pink_wool");
    }

    /** 玫瑰推车：橡木独轮车上堆着刚从园里剪下的玫瑰，车把朝右。 */
    static void barrow(Pen p) {
        String o = "stripped_oak_wood", k = "dark_oak_planks"; At q = at(p, -.1, 0, .05, 8); q.kit().wheel(-.8, .26, 0, .26, .05, .07, k, o, "waxed_copper_block"); q.put(.05, .56, 0, 1, .3, .6, 0, o).put(.05, .73, 0, .9, .1, .5, 0, "flowering_azalea_leaves").put(.16, .42, .33, 1.95, .06, .06, 7, k).put(.16, .42, -.33, 1.95, .06, .06, 7, k).put(.42, .2, 0, .07, .4, .6, 0, k);
        for (int i = 0; i < 3; i++) q.put(-.24 + i * .29, 1.05 + i % 2 * .05, .08 - i % 2 * .16, .66, .66, .66, 0, "rose_bush[half=upper]");
    }

    /** 跳房子：单格白、双格粉，一路跳到头；布偶熊坐在矮凳上迎着来人。 */
    static void hopscotch(Pen p) {
        int[][] q = {{-3, 0}, {-2, 0}, {-1, -1}, {-1, 1}, {0, 0}, {1, -1}, {1, 1}, {2, 0}}; for (int i = 0; i < 8; i++) p.set(q[i][0], 0, q[i][1], q[i][1] == 0 ? "white_carpet" : "pink_carpet");
        p.set(3, 0, -1, "birch_slab[type=bottom]"); p.set(3, 0, -2, "lantern"); at(p, 3, .5, -1, 25).kit().teddy("brown_wool", "smooth_sandstone", "red_wool");
    }

    /** 纸风车：道口草地上插着三支，高低错落，等火车带起的风；脚边开着一丛小白花。 */
    static void pinwheels(Pen p) {
        String[] c = {"cyan", "pink", "yellow"}, f = {"azure_bluet", "white_tulip", "azure_bluet"}; double[] h = {1.05, 1.5, .85};
        for (int i = 0; i < 3; i++) { p.set(i - 1, 0, -1, f[i]); at(p, i - 1, 0, i == 1 ? -.75 : -.1, i * 14 - 14).put(0, h[i] / 2, -.03, .04, h[i], .04, 0, "stripped_birch_wood").kit().pinwheel(0, h[i], 0, i == 1 ? .42 : .35, c[i] + "_wool", "white_wool"); } p.set(0, 0, 0, "oxeye_daisy");
    }

    /** 静水园的小帆船：三只模型船浮在长水池里，撑船的长竿横在池沿。 */
    static void sails(Pen p) {
        double[][] b = {{-43.6, -102.6, 20}, {-41, -100.8, -15}, {-38.3, -102.8, 35}}; String[] c = {"red_terracotta", "blue_concrete", "waxed_oxidized_copper"};
        for (int i = 0; i < 3; i++) if (G.name(p.g.get((int) Math.floor(b[i][0]), 82, (int) Math.floor(b[i][1]))).equals("water")) at(p, b[i][0] - .5, 82.86, b[i][1] - .5, b[i][2]).put(0, .09, 0, 1.1, .22, .34, 0, c[i]).put(.08, .78, 0, .05, 1.3, .05, 0, "stripped_birch_wood").put(-.23, .56, 0, .54, .52, .03, 0, "smooth_quartz").put(-.09, 1.05, 0, .27, .46, .03, 0, "smooth_quartz");
        at(p, -46, 83, -99, 0).put(0, .03, 0, 2.6, .05, .05, 0, "stripped_bamboo_block");
    }
}
