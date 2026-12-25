package mod;

import java.util.*;
import lobby.*;
import net.minecraft.world.level.block.VegetationBlock;

/** 港湾、灯塔、酒庄与山丘站的沿路小景。每处先核对占地再摆放；局部坐标正面朝 +Z，y=0 为地面上第一格，方块与展示实体共用一套坐标。 */
public final class ScenePort {
    static G g; static Terrain t; static Pen p; static String more = ""; static final Set<String> SHOP = new HashSet<>();
    static final String LIT = "brightness:{sky:15,block:12},", BARE = "light[level=0]", ROCK = "~mossy_cobblestone*3|cobblestone*3|andesite*2|mossy_stone_bricks", OAK = "stripped_spruce_wood";

    public static void build(G gg, Terrain tt) { g = gg; t = tt; SHOP.clear();
        shipModel(); dory(); sail(); pots(); guard(); angler(); rescue(); spring(); hullSeat(); chimes(); weather(); garden(); cannon(); laundry();
        press(); basket(); tasting(); mill(); still(); luggage(); signal(); handcar(); picnic();
    }

    // ---------- 核对与摆放 ----------
    /** 清去占地内的花草后按公用规则核对，通过即登记占地。 */
    static boolean ok(String n, int x0, int z0, int x1, int z1, int h, int slope) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { int y = SceneKit.ground(g, x, z); for (int v = y + 1; v <= y + h; v++) if (g.get(x, v, z).getBlock() instanceof VegetationBlock || G.name(g.get(x, v, z)).matches("leaf_litter|.*moss_carpet")) g.set(x, v, z, "air"); }
        if (!SceneKit.fits(g, t, n, x0, z0, x1, z1, h, slope, false)) return false; SceneKit.claim(g, x0, z0, x1, z1, 1); return true;
    }
    /**
     * 店门前与广场靠墙小物的核对，f 为背墙朝外的方向。须全部满足：每店一处；进深不超过 2 格；离路中线大于路宽一半再加 1.5 格；背后是实墙，不在门前及门两侧 1 格内；上方 h 格为空，
     * 不进牌前视线；外侧 2 格是同高能走的铺装，且仍在路面边缘以外；离海报柱、方向牌、小圆章 2 格以上；不在节庆预留区。不满足时打印原因并跳过。
     */
    static boolean wall(String shop, int x0, int z0, int x1, int z1, int h, String f) {
        int[] n = Board.ahead(f); boolean ew = n[0] != 0; int y = SceneKit.ground(g, x0, z0); String why = SHOP.contains(shop) ? "该店已有一处" : (ew ? x1 - x0 : z1 - z0) > 1 ? "进深超过 2 格" : null;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (SceneKit.ground(g, x, z) != y) why = "地面不平"; if (SceneKit.reserved(x, z)) why = "节庆预留区"; if (off(x, z) <= 1.5) why = "离路过近"; for (int v = y + 1; v <= y + h; v++) if (!g.air(x, v, z)) why = "上方有物"; else if (Board.faces(x, v, z)) why = "挡住牌前视线";
            for (Board.Placed b : Board.PLACED) if (b.kind().matches("海报|方向|圆章")) for (int i = 0; i < b.w(); i++) if (Math.max(Math.abs(b.x() + Board.right(b.f())[0] * i - x), Math.abs(b.z() + Board.right(b.f())[1] * i - z)) < 2) why = "紧贴" + b.kind();
        }
        for (int i = (ew ? z0 : x0) - 1; i <= (ew ? z1 : x1) + 1; i++) {
            int bx = ew ? n[0] < 0 ? x1 + 1 : x0 - 1 : i, bz = ew ? i : n[1] < 0 ? z1 + 1 : z0 - 1; boolean in = i >= (ew ? z0 : x0) && i <= (ew ? z1 : x1), open = g.air(bx, y + 1, bz) && g.air(bx, y + 2, bz);
            if (G.name(g.get(bx, y + 1, bz)).endsWith("_door") || open && !g.air(bx, y + 3, bz)) why = "靠近店门"; else if (in && open) why = "背后不是墙"; if (!in) continue;
            for (int k = 1; k <= 2; k++) { int ox = ew ? (n[0] < 0 ? x0 : x1) + n[0] * k : i, oz = ew ? i : (n[1] < 0 ? z0 : z1) + n[1] * k; if (SceneKit.ground(g, ox, oz) != y || !g.air(ox, y + 1, oz) || !g.air(ox, y + 2, oz) || off(ox, oz) <= 0) why = "外侧通道不足 2 格"; }
        }
        if (why != null) { System.err.println("  小景未放 " + shop + "：" + why); return false; } SHOP.add(shop); SceneKit.claim(g, x0, z0, x1, z1, 0); return true;
    }
    /** 格心到最近一条路路面边缘的距离，路面内为负。 */
    static double off(int x, int z) { double d = 99; for (Plan.Road r : Plan.ROADS) { int i = r.sp.nearest(x + .5, z + .5); d = Math.min(d, Math.hypot(r.sp.x[i] - x - .5, r.sp.z[i] - z - .5) - r.w / 2); } return d; }
    /** 栈桥桥面的核对：桥面同高、上方 h 格为空、不进牌前视线。 */
    static boolean deck(String n, int x0, int z0, int x1, int z1, int h) {
        int y = SceneKit.ground(g, x0, z0); String why = null; for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { if (SceneKit.ground(g, x, z) != y) why = "桥面不平"; for (int v = y + 1; v <= y + h; v++) if (!g.air(x, v, z)) why = "上方有 " + G.name(g.get(x, v, z)) + " " + x + "," + z; else if (Board.faces(x, v, z)) why = "挡住牌前视线"; }
        if (why != null) System.err.println("  小景未放 " + n + "：" + why); return why == null;
    }
    /** 换到新场地：(x,z) 为局部原点，y 为地面方块，正面朝 f。 */
    static void at(int x, int y, int z, String f) { p = Pen.site(g, x, y + 1, z, f); }
    static void s(int x, int y, int z, String b) { p.set(x, y, z, b); }
    /** 局部 (x,y,z) 处的精细件落脚点，yaw 为相对场地正面的转角。 */
    static SceneProps on(double x, double y, double z, double yaw) {
        double X = switch (p.r) { case 0 -> x; case 1 -> 1 - z; case 2 -> 1 - x; default -> z; }, Z = switch (p.r) { case 0 -> z; case 1 -> x; case 2 -> 1 - z; default -> 1 - x; };
        return new SceneProps(g, p.ox + X, p.oy + y, p.oz + Z, yaw + new int[]{0, -90, 180, 90}[p.r]);
    }
    /** 方块展示实体：(x,y,z) 为中心，w、h、d 沿局部 x、y、z；先绕进深轴转 roll，再绕竖轴转 yaw。more 为附加数据，柜内与逆光的小件用它提亮。 */
    static void e(double x, double y, double z, double w, double h, double d, double yaw, double roll, String b) { SceneProps o = on(x, y, z, yaw); Txt.block(g, "lobby_scene", o.x(), o.y(), o.z(), w, h, d, o.yaw(), roll, b, more); }
    /** 横卧的八棱柱：直径 d、长 h，轴线朝局部 +Z 再转 yaw 度。 */
    static void drum(double x, double y, double z, double d, double h, double yaw, String b) { for (int k = 0; k < 4; k++) e(x, y, z, d, d * .414, h, yaw, 45 * k, b); }
    /** 垫平：占地内低于场地的格子补到地面高度，高出的部分清走。 */
    static void base(int x0, int z0, int x1, int z1, String b) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { p.clear(x, 0, z, x, 3, z); for (int y = -1; y > -5 && (y == -1 || !p.get(x, y, z).isSolidRender()); y--) s(x, y, z, b); } }
    /** 展示实体拼成的大件里垫一层屏障，不让人穿过去；上面压一层 BARE（亮度为 0 的光源方块，看不见也不挡路），冬日版这里不积雪。 */
    static void solid(int x0, int y, int z0, int x1, int z1) { p.fill(x0, y, z0, x1, y, z1, "barrier"); p.fill(x0, y + 1, z0, x1, y + 1, z1, BARE); }
    /** 步道旁低一格的浅沟填平成草地，从路上可以直接走到小景跟前。 */
    static void level(int x0, int z0, int x1, int z1, int y) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (SceneKit.ground(g, x, z) == y - 1 && (g.occ(x, z) & G.ROAD) == 0) { g.set(x, y + 1, z, "air"); g.set(x, y - 1, z, "dirt"); g.set(x, y, z, "grass_block"); g.h[G.col(x, z)] = y; } }

    // ---------- 港湾 ----------
    /** 船模展柜：橡木台座托着玻璃柜，柜里一艘蓝壳白帆的双桅船；旁边的木桶上搁着做到一半的小船壳。 */
    static void shipModel() {
        if (!ok("船模展柜", 118, 104, 120, 107, 3, 0) || !ok("船模工作台", 118, 108, 119, 110, 3, 0)) return; at(119, 67, 106, "west");
        for (int x = -1; x <= 1; x++) { s(x, 0, 0, x == 0 ? "shroomlight" : "dark_oak_planks"); s(x, 0, 1, "dark_oak_trapdoor[facing=south,open=true]"); s(x, 0, -1, "dark_oak_trapdoor[facing=north,open=true]"); s(x, 1, 0, "glass"); s(x, 2, 0, "waxed_oxidized_cut_copper_slab"); } s(-2, 0, 0, "dark_oak_trapdoor[facing=west,open=true]"); s(2, 0, 0, "dark_oak_trapdoor[facing=east,open=true]");
        more = LIT; e(.5, 1.02, .5, 2.98, .04, .98, 0, 0, "dark_prismarine"); e(.45, 1.1, .5, 1.7, .12, .26, 0, 0, "mangrove_planks"); e(.45, 1.24, .5, 1.9, .18, .36, 0, 0, "blue_concrete"); e(1.4, 1.24, .5, .255, .18, .255, 45, 0, "blue_concrete"); e(.45, 1.335, .5, 1.94, .03, .38, 0, 0, "birch_planks"); e(1.68, 1.42, .5, .5, .035, .035, 0, 18, OAK);
        for (int i = 0; i < 2; i++) { e(i * .85, 1.64, .5, .04, .6, .04, 0, 0, OAK); e(i * .85, 1.55, .55, .66, .28, .02, 32, 0, "snow_block"); e(i * .85, 1.83, .54, .5, .2, .02, 32, 0, "snow_block"); } e(1.3, 1.6, .5, .62, .2, .02, 0, -38, "snow_block"); more = "";
        s(3, 0, 0, "barrel[facing=up]"); s(3, 1, 0, BARE); e(3.5, 1.07, .5, .62, .12, .2, 20, 0, "stripped_birch_wood"); s(4, 0, 0, "spruce_stairs[facing=east]");
    }
    /** 修船角：一只平底小艇搁在枕木上，白漆刚刷到一半，木桨横在座板上，漆桶搁在旁边的木桶上；背坡砌成干垒石墙。 */
    static void dory() {
        for (int z = 112; z <= 113; z++) { for (int y = 68; y <= 72; y++) g.set(152, y, z, "air"); g.h[G.col(152, z)] = 67; } if (!ok("待修的小艇", 150, 112, 152, 116, 3, 0)) return; at(151, 67, 114, "west");
        for (int z = 111; z <= 117; z++) for (int x = z == 111 ? 150 : 153; x <= 153; x++) for (int y = 68; y <= SceneKit.ground(g, x, z); y++) g.set(x, y, z, ROCK); p.fill(-2, -1, -1, 2, -1, 1, "~gravel*3|coarse_dirt*2|andesite");
        solid(-2, 0, -1, 2, 0); for (int x : new int[]{-1, 1}) p.fill(x, 0, -1, x, 0, 0, "spruce_slab"); String w = "pale_oak_planks", o = "oak_planks", n = "blue_concrete";
        e(-.35, .6, 0, 3.1, .1, .86, 0, 0, o); e(-1.1, .92, .585, .06, .69, 1.6, 90, 29, w); e(.45, .92, .585, .06, .69, 1.5, 90, 29, o); e(-.35, .92, -.585, .06, .69, 3.1, 90, -29, o); e(1.95, .92, .3, .06, .64, 1.68, 111.8, 22, o); e(1.95, .92, -.3, .06, .64, 1.68, 68.2, -22, o); e(-1.88, .92, 0, .07, .66, 1.24, 0, 0, w); for (int k = -1; k <= 1; k += 2) { e(-.35, 1.23, .77 * k, 3.14, .07, .09, 0, 0, n); e(-.2 + .75 * k, 1.02, 0, .26, .05, 1.2, 0, 0, OAK); } e(-.1, 1.12, .12, 3.1, .06, .06, 6, 0, "stripped_dark_oak_wood");
        s(-2, 0, 1, "barrel[facing=up]"); s(-2, 1, 1, BARE); s(2, 0, 1, "lantern"); e(-1.5, 1.16, 1.5, .3, .32, .3, 20, 0, "iron_block"); e(-1.5, 1.33, 1.5, .24, .02, .24, 20, 0, "bone_block");
    }
    /** 补帆：木杆上晾着一幅旧斜桁帆，蓝条下方刚缝上红补丁，叠好的帆布还在长椅上。 */
    static void sail() {
        if (!deck("补帆", 105, 145, 109, 145, 3)) return; at(107, 64, 145, "south"); for (int x : new int[]{-2, 2}) p.fill(x, 0, 0, x, 2, 0, "spruce_fence"); e(.5, 2.78, .5, 5.4, .13, .13, 0, 0, OAK);
        for (int i = 0; i < 4; i++) { double h = 1.72 - i * .24; e(-1.08 + i * 1.05, 2.72 - h / 2, .5 + .03 * (i % 2), 1.05, h, .04, 0, 0, "bone_block"); } e(.5, 2.42, .52, 4.2, .13, .1, 0, 0, "blue_concrete"); e(-.3, 1.75, .53, .42, .42, .1, 0, 9, "red_terracotta"); e(.4, .57, 1.65, .5, .12, .36, 12, 0, "bone_block");
    }
    /** 龙虾笼：桥头码着三只木底铜网笼，木柱上挂着各色浮标。 */
    static void pots() {
        if (!deck("龙虾笼", 122, 145, 125, 145, 3)) return; at(123, 64, 145, "south"); solid(-1, 0, 0, 1, 0);
        for (double[] q : new double[][]{{-.28, 0, 0}, {.76, 0, 0}, {.3, .55, 9}}) { e(q[0], q[1] + .03, .5, .98, .06, .74, q[2], 0, "spruce_planks"); e(q[0], q[1] + .29, .5, .9, .46, .66, q[2], 0, "waxed_weathered_copper_grate"); e(q[0], q[1] + .3, .5, .07, .5, .71, q[2], 0, OAK); }
        p.fill(2, 0, 0, 2, 2, 0, "spruce_fence"); String[] b = {"red_wool", "bone_block", "blue_wool"}; for (int i = 0; i < 3; i++) e(2.5 + .24 * Math.cos(i * 1.9 + 1), 2.3 - i * .45, .5 + .24 * Math.sin(i * 1.9 + 1), .2, .34, .2, 20 * i, i % 2 * 10 - 5, b[i]);
    }
    /** 渔获与看守：木桶里冰着一尾鲑鱼，狸花猫端坐在旁边的桶上守着；缆桩与栏杆墩上停着三只海鸥，各望一方。 */
    static void guard() {
        if (deck("渔获", 116, 137, 116, 138, 3)) { at(116, 64, 137, "west"); s(0, 0, 0, "barrel[facing=up]"); s(1, 0, 0, "barrel[facing=up,open=true]"); p.fill(0, 1, 0, 1, 1, 0, BARE); e(1.5, .982, .5, .74, .04, .74, 0, 0, "packed_ice"); Txt.frame(p, 1, 1, 0, "up", "{id:\"minecraft:salmon\",count:1}", true); on(.5, 1, .5, 30).cat("light_gray_wool", "gray_wool", "white_wool"); }
        for (double[] q : new double[][]{{116.5, 66.06, 139.5, 70}, {125.5, 69.5, 133.5, 205}, {94.5, 65.06, 143.5, -58}}) if (!Board.faces((int) q[0], (int) q[1], (int) q[2])) new SceneProps(g, q[0], q[1], q[2], q[3]).gull();
    }
    /** 垂钓座：西栈桥尽头的帆布凳与草帽，鱼竿架在桩旁，浮漂还在水面，桶里有一尾橙鱼。 */
    static void angler() {
        if (!deck("垂钓座", 95, 144, 96, 146, 2)) return; at(95, 63, 146, "south"); e(.85, 1.05, 1.7, 3.4, .045, .045, -90, 28, "stripped_dark_oak_wood"); e(.85, .36, .4, .5, .07, .07, -90, 28, "packed_mud"); e(.85, .37, 3.2, .015, 2.95, .015, 0, 0, "white_wool"); e(.85, -1.05, 3.2, .13, .18, .13, 45, 0, "red_wool");
        e(1.5, .44, -.5, .5, .05, .42, 0, 0, "blue_wool"); for (int k = -1; k <= 1; k += 2) e(1.5, .21, -.5, .05, .56, .36, 0, 42 * k, OAK); on(1.5, .47, -.5, 20).disc(.02, .25, .03, "stripped_bamboo_block").disc(.1, .14, .14, "stripped_bamboo_block");
        e(1.45, .16, .5, .3, .32, .3, 20, 0, "iron_block"); e(1.45, .33, .5, .22, .03, .08, 40, 0, "orange_terracotta");
    }
    /** 吊机石墩上挂着的救生圈。 */
    static void rescue() {
        if (!wall("吊机", 141, 126, 141, 127, 3, "west")) return; at(141, 67, 126, "west"); for (int i = 0; i < 8; i++) e(.6 + .36 * Math.cos(i * Math.PI / 4), 1.75 + .36 * Math.sin(i * Math.PI / 4), .1, .3, .14, .11, 0, i * 45 + 90, i % 2 == 0 ? "red_wool" : "bone_block");
    }

    // ---------- 滨海大道东段与灯塔路 ----------
    /** 山泉：苔石间伸出木水槽，清水落进石砌浅池；池边搁着打水的木桶，石沿可以坐下歇脚。 */
    static void spring() {
        if (!ok("山泉", 169, 125, 173, 127, 3, 1)) return; at(171, 72, 126, "south"); int[] top = {0, 1, 1, 1, 0}; for (int x = -2; x <= 2; x++) { p.clear(x, 0, -1, x, 3, -1); p.fill(x, -1, -1, x, top[x + 2], -1, ROCK); for (int y = 0; y < top[x + 2]; y++) p.setIfAir(x, y, -2, "moss_block"); for (int z = 0; z <= 2; z++) s(x, -1, z, ROCK); }
        for (int x = -1; x <= 1; x++) for (int z = 0; z <= 1; z++) s(x, -1, z, "stone_brick_slab[waterlogged=true]"); s(-1, 1, -1, "mossy_cobblestone_stairs[facing=east]"); s(1, 1, -1, "mossy_cobblestone_stairs[facing=west]"); s(0, 2, -1, "mossy_cobblestone_slab"); s(-2, 1, -1, "lantern"); s(2, 1, -1, "potted_fern"); s(-2, 0, 0, "mossy_stone_brick_slab"); s(2, 0, 0, "mossy_stone_brick_slab"); s(2, 0, 1, "mossy_stone_brick_slab");
        e(.5, 1.25, .25, .2, .06, .7, 0, 0, OAK); for (int k = -1; k <= 1; k += 2) e(.5 + .1 * k, 1.29, .25, .04, .12, .7, 0, 0, OAK); e(.5, .55, .55, .08, 1.36, .08, 20, 0, "light_blue_stained_glass"); e(-1.5, .67, .5, .32, .34, .32, 15, 0, "spruce_planks"); e(-1.5, .845, .5, .27, .01, .27, 15, 0, "light_blue_terracotta");
    }
    /** 船壳长椅：半截旧船竖起来做成避风的小亭，里面一张长椅，蓝毯上蜷着一只打盹的橘猫。 */
    static void hullSeat() {
        if (!ok("船壳长椅", 193, 145, 194, 149, 4, 2)) return; at(193, 77, 147, "west"); base(-2, -1, 2, 0, ROCK); String w = "pale_oak_planks", r = "mangrove_planks"; for (int z = -1; z <= 0; z++) { for (int k = -1; k <= 1; k += 2) { String f = k < 0 ? "east" : "west"; p.fill(2 * k, 0, z, 2 * k, 1, z, w); s(2 * k, 2, z, "pale_oak_stairs[facing=" + f + "]"); s(k, 3, z, "pale_oak_stairs[facing=" + f + "]"); } s(0, 3, z, w); } p.fill(-1, 0, -1, 1, 2, -1, w);
        for (int x = -1; x <= 1; x++) s(x, 0, 0, "spruce_stairs[facing=north]"); s(0, 2, 0, "lantern[hanging=true]"); for (int k = -1; k <= 1; k += 2) { e(.5 + 2.43 * k, 1.02, 1.02, .14, 2.05, .1, 0, 0, r); e(.5 + 2 * k, 2.5, 1.02, .14, 1.46, .1, 0, 45 * k, r); e(.5 + k, 3.5, 1.02, .14, 1.46, .1, 0, 45 * k, r); } e(.5, 4, .5, .8, .1, 1.1, 0, 0, r); e(.5, 2, -1.04, .16, 4, .1, 0, 0, r); e(-.45, .54, .45, .8, .06, .7, 0, 0, "blue_wool"); on(-.42, .57, .42, 15).nap("orange_wool", "orange_terracotta", "white_wool");
    }
    /** 漂流木风铃：海边拾来的枯木搭成架子，垂着一串串海玻璃，坐在木板上正对海湾。 */
    static void chimes() {
        if (!ok("漂流木风铃", 187, 160, 189, 164, 4, 1)) return; at(188, 78, 162, "east"); String w = "stripped_poplar_wood"; e(-1.4, 1.3, .5, .2, 2.7, .2, 10, 7, w); e(2.35, 1.25, .5, .22, 2.6, .2, -8, -6, w); e(.5, 2.55, .5, 4.5, .17, .17, 0, 3, w); String[] c = {"waxed_oxidized_copper", "sea_lantern", "light_blue_wool", "prismarine_bricks"}; double[] len = {1.1, 1.5, .9, 1.25};
        more = LIT; for (int i = 0; i < 4; i++) { double x = -.65 + i * .76, y = 2.48 + (x - .5) * .05; e(x, y - len[i] / 2, .5, .02, len[i], .02, 0, 0, "white_wool"); e(x, y - len[i], .5, .26, .26, .06, 25 * i, 45, c[i]); } more = ""; p.fill(-1, 0, 1, 0, 0, 1, "poplar_slab");
    }

    // ---------- 灯塔院 ----------
    /** 小气象站：白色百叶箱、风杯与风向标，记录簿摊在架上。 */
    static void weather() {
        if (!ok("小气象站", 219, 187, 222, 190, 4, 1)) return; at(220, 80, 188, "west"); base(-1, -2, 2, 1, "grass_block"); s(0, 0, -1, "pale_oak_fence"); s(0, 1, -1, "pale_oak_planks"); for (String[] d : new String[][]{{"1", "-1", "east"}, {"-1", "-1", "west"}, {"0", "0", "south"}, {"0", "-2", "north"}}) s(Integer.parseInt(d[0]), 1, Integer.parseInt(d[1]), "pale_oak_trapdoor[facing=" + d[2] + ",open=true]"); e(.5, 2.06, -.5, 1.56, .08, 1.56, 0, 5, "smooth_quartz");
        p.fill(2, 0, -1, 2, 2, -1, "pale_oak_fence"); for (int k = 0; k < 2; k++) e(2.5, 3.04, -.5, .74, .03, .03, 90 * k + 20, 0, "iron_block"); for (int k = 0; k < 4; k++) e(2.5 + .36 * Math.cos(Math.toRadians(90 * k + 20)), 3.04, -.5 - .36 * Math.sin(Math.toRadians(90 * k + 20)), .12, .12, .12, 20, 0, "waxed_copper_block"); e(2.5, 3.4, -.5, .04, .7, .04, 0, 0, "iron_block"); e(2.45, 3.6, -.5, .8, .04, .04, 0, 0, "mangrove_planks"); e(2.95, 3.6, -.5, .16, .16, .03, 0, 45, "mangrove_planks"); e(2.1, 3.6, -.5, .24, .24, .03, 0, 0, "mangrove_planks");
        s(1, 0, 1, "lectern[facing=south,has_book=true]"); for (int x = -1; x <= 1; x++) s(x, 0, -2, "pale_oak_fence");
    }
    /** 守塔人的菜地与躺椅：三垄菜，穿红白条纹衫的稻草人，垄边一缸浇菜的水；树下一张红垫躺椅朝着大海，小圆桌上搁着杯子。 */
    static void garden() {
        if (!ok("守塔人菜地", 222, 175, 225, 183, 3, 1)) return; at(222, 80, 175, "south"); base(0, 0, 3, 8, "grass_block"); for (int z = 0; z <= 4; z++) for (int x = 0; x <= 3; x++) s(x, -1, z, z == 0 || z == 4 ? "stripped_spruce_log[axis=x]" : x == 0 ? "stripped_spruce_log[axis=z]" : x == 2 && z == 2 ? "coarse_dirt" : "farmland[moisture=7]"); for (int x = 1; x <= 3; x++) { s(x, 0, 1, "carrots[age=7]"); s(x, 0, 3, "beetroots[age=3]"); if (x != 2) s(x, 0, 2, "potatoes[age=7]"); }
        s(2, 0, 2, "spruce_fence"); for (int i = 0; i < 3; i++) e(2.5, 1.12 + i * .2, 2.5, .44, .2, .26, 90, 0, i % 2 == 0 ? "red_wool" : "bone_block"); e(2.5, 1.5, 2.5, 1.5, .09, .09, 90, 3, OAK); e(2.5, 1.78, 2.5, .3, .3, .3, 90, 0, "hay_block"); on(2.5, 1.93, 2.5, 0).disc(.02, .34, .04, "stripped_bamboo_block").disc(.12, .17, .16, "stripped_bamboo_block"); s(0, 0, 5, "water_cauldron[level=3]");
        s(1, 0, 7, "pale_oak_stairs[facing=west]"); s(2, 0, 7, "pale_oak_slab"); s(3, 0, 7, "pale_oak_slab"); e(2.75, .53, 7.5, 2.4, .07, .74, 0, 0, "red_wool"); e(1.62, .82, 7.5, .16, .46, .6, 0, 14, "bone_block"); s(1, 0, 6, "pale_oak_fence"); on(1.5, 1, 6.5, 0).disc(.03, .42, .06, "pale_oak_planks"); e(1.4, 1.13, 6.6, .12, .14, .12, 0, 0, "bone_block");
    }
    /** 信号炮：石台上一门黄铜小炮架在红漆木轮上，对着港口，背后绳上挂着三面信号旗。 */
    static void cannon() {
        if (!ok("信号炮", 196, 172, 198, 175, 4, 1)) return; at(197, 80, 174, "west"); base(-2, -1, 1, 1, "grass_block"); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) s(x, 0, z, "stone_brick_slab"); String m = "mangrove_planks";
        drum(.5, 1.36, .05, .48, .9, 0, "yellow_terracotta"); drum(.5, 1.36, .98, .36, 1, 0, "yellow_terracotta"); e(.5, 1.36, 1.485, .2, .2, .01, 0, 0, "coal_block"); e(.5, 1.08, .25, .3, .18, .9, 0, 0, m); e(.5, .8, -.3, 1.35, .16, .22, 90, -20, m);
        solid(0, 1, 0, 0, 1); for (int k = -1; k <= 1; k += 2) on(.5, .5, .3, 90).wheel(0, .5, .42 * k, .5, .09, .08, m, "stripped_oak_wood", "yellow_terracotta");
        p.fill(-2, 0, -1, -2, 2, -1, "pale_oak_fence"); p.fill(1, 0, -1, 1, 2, -1, "pale_oak_fence"); String[] c = {"yellow_wool", "blue_wool", "red_wool"}; for (int i = 0; i < 3; i++) e(-.85 + i * .85, 2.62, -.5, .46, .36, .03, 0, i * 4 - 6, c[i]);
    }
    /** 小屋西墙：晾衣绳上挂着红白海魂衫与蓝毛巾，窗下码着柴火，路口立着红信箱。 */
    static void laundry() {
        if (ok("晾衣绳", 209, 163, 209, 167, 2, 1)) { at(209, 80, 165, "west"); p.fill(-2, -1, 0, -2, 1, 0, "pale_oak_fence"); p.fill(2, 0, 0, 2, 1, 0, "pale_oak_fence"); e(.5, 1.88, .5, 4.2, .03, .03, 0, 0, "bone_block"); e(-.35, 1.53, .5, .54, .68, .05, 0, 0, "bone_block"); e(-.35, 1.75, .5, .96, .2, .05, 0, 0, "bone_block"); for (int i = 0; i < 2; i++) e(-.35, 1.56 - i * .22, .5, .55, .1, .06, 0, 0, "red_wool"); e(1.35, 1.46, .5, .6, .82, .04, 0, 0, "blue_wool"); }
        if (ok("柴堆", 214, 167, 214, 169, 1, 1)) { at(214, 80, 168, "west"); WildKit.logs(p, -1, 0, 0, 3, 1); } if (ok("信箱", 209, 169, 209, 169, 2, 0)) { at(209, 80, 169, "west"); s(0, 0, 0, "pale_oak_fence"); e(.5, 1.12, .5, .32, .24, .5, 0, 0, "red_concrete"); e(.5, 1.24, .5, .226, .226, .5, 0, 45, "red_concrete"); e(.5, 1.17, .751, .2, .035, .01, 0, 0, "bone_block"); }
    }

    // ---------- 酒庄 ----------
    /** 前庭藤架下的采收筐与垫脚凳。 */
    static void basket() { if (!ok("采收筐", 205, 48, 205, 49, 1, 0)) return; at(205, 91, 49, "east"); s(0, 0, 0, "barrel[facing=up,open=true]"); s(0, 1, 0, BARE); e(.5, 1.02, .5, .74, .14, .74, 0, 0, "purple_wool"); s(1, 0, 0, "spruce_stairs[facing=east]"); }
    /** 压榨机与酒桶堆：南墙根码着五只橡木桶，螺杆压榨机下的木桶接着葡萄汁，一筐刚采的葡萄等着入榨。 */
    static void press() {
        if (!ok("酒桶堆", 210, 54, 212, 55, 2, 1) || !ok("压榨机", 213, 54, 214, 55, 3, 1) || !ok("葡萄筐", 215, 54, 216, 55, 2, 1)) return; at(213, 90, 54, "south"); base(-3, 0, 3, 1, "~coarse_dirt*2|packed_mud|gravel"); for (int x = -3; x <= -1; x++) s(x, 0, 0, "barrel[facing=south]"); s(0, 0, 0, "lantern"); for (int x = -2; x <= -1; x++) e(x, 1.49, .5, .98, .98, .98, 180, 0, "barrel");
        s(1, 0, 0, "composter"); for (int k = -1; k <= 1; k += 2) e(1.5 + .68 * k, 1.25, .5, .18, 2.5, .2, 0, 0, OAK); e(1.5, 2.42, .5, 1.7, .24, .28, 0, 0, OAK); e(1.5, 1.7, .5, .1, 1.3, .1, 0, 0, "iron_block"); e(1.5, 1.05, .5, .8, .12, .8, 0, 0, "stripped_oak_wood"); e(1.5, 1.85, .5, 1.5, .07, .07, 35, 0, "stripped_dark_oak_wood"); e(1.5, .2, 1.35, .34, .4, .34, 20, 0, "spruce_planks"); e(1.5, .41, 1.35, .27, .01, .27, 20, 0, "purple_terracotta"); s(3, 0, 0, "composter"); e(3.5, .98, .5, .74, .12, .74, 0, 0, "purple_wool");
    }
    /** 长桌小宴：葡萄架向东接出一间，长桌铺着紫边粗布桌旗，摆了面包、奶酪、一盘葡萄、一瓶酒与两只杯子，烛火已经点上，望得见海。 */
    static void tasting() {
        if (!ok("品酒长桌", 206, 23, 209, 29, 4, 4)) return; at(207, 91, 26, "west"); base(-3, -2, 3, 1, "~smooth_sandstone*4|sandstone*2|cut_sandstone"); for (int x = -3; x <= 3; x += 3) { p.fill(x, 0, -2, x, 2, -2, "spruce_fence"); } for (int x = -3; x <= 3; x++) s(x, -1, 2, "smooth_sandstone"); for (int x = -3; x <= 3; x++) { s(x, 3, -2, "stripped_spruce_log[axis=x]"); if (x % 3 != 0) s(x, 0, -2, "spruce_fence"); s(x, 3, 0, "stripped_spruce_log[axis=x]"); for (int z = -1; z <= 2; z++) p.setIfAir(x, 3, z, "~oak_leaves*3|azalea_leaves*3|flowering_azalea_leaves*.7"); }
        for (int[] q : new int[][]{{-3, 0}, {-2, -2}, {-1, 0}, {1, -2}, {2, 0}}) s(q[0], 2, q[1], q[0] % 2 == 0 ? "large_amethyst_bud[facing=down]" : "medium_amethyst_bud[facing=down]"); s(0, 2, 0, "lantern[hanging=true]"); Kit.longTable(p, -2, 2, 0, 0, "spruce"); p.fill(-1, 0, 1, 1, 0, 1, "spruce_slab"); p.fill(-1, 0, -1, 1, 0, -1, "spruce_slab"); s(0, 1, 0, "white_candle[candles=2,lit=true]");
        String c = "bone_block"; e(.5, .85, .5, 1.6, .34, 1.04, 0, 0, c); e(.5, .74, .5, 1.602, .05, 1.056, 0, 0, "purple_wool"); e(1.05, 1.2, .35, .12, .36, .12, 0, 0, "green_terracotta"); e(1.05, 1.45, .35, .05, .16, .05, 0, 0, "green_terracotta");
        for (int k = 0; k < 2; k++) { e(-.05 + 1.15 * k, 1.13, .78 - .1 * k, .11, .15, .11, 20, 0, "glass"); e(-.05 + 1.15 * k, 1.1, .78 - .1 * k, .08, .08, .08, 20, 0, "red_wool"); } e(-1, 1.02, .5, .86, .04, .5, 6, 0, "stripped_oak_wood"); e(-1.12, 1.11, .5, .46, .15, .18, 14, 0, "brown_mushroom_block"); e(-.74, 1.11, .4, .2, .14, .16, -25, 0, "end_stone"); on(2.2, 1, .5, 0).disc(.03, .24, .05, "stripped_oak_wood"); e(2.13, 1.125, .46, .22, .14, .2, 25, 0, "purple_wool"); e(2.3, 1.11, .58, .15, .11, .15, 55, 0, "purple_wool"); e(2.05, 1.205, .4, .14, .03, .11, 40, 0, "moss_block");
    }
    /** 橄榄石磨：立轮石磨连着推杆，石盘里还有青橄榄，旁边是满筐橄榄与一只油桶。 */
    static void mill() {
        if (!ok("橄榄石磨", 198, 54, 202, 58, 3, 2)) return; at(200, 87, 56, "east"); base(-2, -2, 2, 2, "~coarse_dirt*2|packed_mud*2|gravel"); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) s(x, 0, z, x == 0 && z == 0 ? "stone_bricks" : "stone_brick_slab"); p.fill(0, 1, 0, 0, 2, 0, "spruce_fence");
        drum(-.4, 1.06, .5, 1.12, .32, 90, "polished_andesite"); e(-.3, 1.12, .5, 3.4, .12, .12, 0, 0, "stripped_oak_wood"); e(1.1, .54, .5, .8, .08, 1.6, 0, 0, "green_terracotta"); s(2, 0, -2, "composter"); e(2.5, .98, -1.5, .74, .1, .74, 0, 0, "green_terracotta"); s(-2, 0, -2, "barrel[facing=up]");
    }
    /** 薰衣草蒸馏：炉上一把铜壶，鹅颈管弯进冷凝桶；木架上倒挂着扎好的花束。 */
    static void still() {
        if (!ok("薰衣草蒸馏", 206, 61, 208, 64, 3, 1)) return; at(207, 88, 62, "west"); base(-1, -1, 2, 1, "~coarse_dirt*2|packed_mud|gravel"); String c = "waxed_copper_block"; s(0, 0, 0, "smoker[facing=south,lit=true]"); for (int k = 0; k < 2; k++) e(.5, 1.34, .5, .62, .66, .62, 45 * k, 0, c); e(.5, 1.75, .5, .4, .18, .4, 22, 0, c); e(.5, 1.98, .5, .13, .4, .13, 0, 0, c); e(1.45, 1.72, .5, 2.1, .1, .1, 0, -27, c); s(2, 0, 0, "water_cauldron[level=3]");
        s(-1, 0, 0, "composter"); e(-.5, .98, .5, .74, .14, .74, 0, 0, "purple_wool"); for (int x : new int[]{-1, 2}) p.fill(x, 0, -1, x, 1, -1, "spruce_fence"); e(1, 1.92, -.5, 3.2, .08, .08, 0, 0, OAK); for (int i = 0; i < 2; i++) { e(-.05 + i * 2.2, 1.72, -.5, .1, .34, .1, 0, 0, "green_terracotta"); e(-.05 + i * 2.2, 1.4, -.5, .28, .36, .28, 30 * i, 0, "purple_wool"); }
    }

    // ---------- 山丘站 ----------
    /** 行李推车：红辐条大轮的月台推车，车上是海军蓝大箱、棕皮箱、珊瑚色小箱、帽盒与邮袋，等着装车。 */
    static void luggage() {
        level(140, -57, 146, -39, 82); if (!ok("行李推车", 143, -46, 146, -42, 3, 1)) return; at(144, 82, -44, "east"); base(-2, -1, 2, 2, "~stone_bricks*3|andesite*2|polished_andesite"); String n = "blue_concrete", w = "bone_block", b = "yellow_terracotta"; solid(-1, 0, 0, 1, 0); e(.5, .46, .5, 3, .1, .94, 0, 0, "dark_oak_planks"); e(-.8, .21, .5, .08, .42, .7, 0, 0, "dark_oak_planks"); for (int k = -1; k <= 1; k += 2) on(.5, 0, .5, 0).wheel(0, .42, .54 * k, .42, .08, .07, "red_terracotta", w, b); for (int k = 0; k < 2; k++) e(2.12, 1, .14 + .72 * k, .07, 1.3, .07, 0, -6, "waxed_copper_block"); e(2.19, 1.62, .5, .08, .08, .9, 0, 0, n);
        e(-.35, .86, .5, 1.1, .72, .72, 0, 0, n); for (int k = -1; k <= 1; k += 2) e(-.35 + .36 * k, .86, .5, .1, .75, .75, 0, 0, b); e(.95, .76, .5, .9, .52, .5, 4, 0, "stripped_dark_oak_wood"); e(-.35, 1.38, .5, .7, .32, .46, -8, 0, "red_terracotta"); e(.95, 1.16, .5, .4, .26, .4, 30, 0, w); e(.95, 1.16, .5, .42, .07, .42, 30, 0, n);
        e(-1.3, .27, 1.4, .52, .54, .42, 20, 0, "stripped_birch_wood"); e(-1.27, .6, 1.4, .24, .18, .2, 20, -10, "stripped_birch_wood"); s(2, 0, -1, "barrel[facing=up]"); s(2, 1, -1, "lantern");
    }
    /** 站长的小花园：白矮篱围着蓝、白、珊瑚三色花畦，园中立着一架老式臂板信号，制帽挂在篱上。 */
    static void signal() {
        if (!ok("站长小花园", 141, -54, 145, -50, 4, 1)) return; at(143, 82, -52, "east"); base(-2, -2, 2, 2, "grass_block"); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) == 2 || z == -2 || z == 2 && x != 0) s(x, 0, z, "pale_oak_fence"); else if (x != 0) s(x, 0, z, z == -1 ? "cornflower" : z == 0 ? "white_tulip" : "orange_tulip"); s(0, -1, 0, "andesite"); s(0, -1, 1, "andesite"); s(0, -1, 2, "andesite");
        e(.5, 2, -.4, .16, 4, .16, 0, 0, "pale_oak_planks"); e(.5, 4.05, -.4, .24, .1, .24, 45, 0, "waxed_copper_block"); e(1.2, 3.46, -.28, 1.3, .32, .05, 0, 14, "red_concrete"); e(1.58, 3.555, -.28, .14, .33, .07, 0, 14, "bone_block"); e(.3, 3.3, -.28, .2, .2, .05, 0, 14, "waxed_oxidized_copper"); e(-1.5, 1.08, 2.5, .3, .14, .3, 15, 0, "blue_concrete"); e(-1.5, 1.03, 2.68, .26, .03, .14, 15, 0, "coal_block");
    }
    /** 手摇轨道车：一小段枕木短轨上停着巡道的手摇车，压杆还停在半空，提灯搁在道砟上。 */
    static void handcar() {
        level(142, -31, 146, -19, 82); if (!ok("手摇轨道车", 140, -29, 144, -23, 3, 1)) return; at(142, 82, -26, "east"); base(-3, -1, 3, 1, "~gravel*3|andesite"); for (int x = -3; x <= 3; x++) { s(x, -1, 0, x % 2 == 0 ? "stripped_dark_oak_log[axis=z]" : "gravel"); s(x, 0, 0, "rail[shape=east_west]"); } String n = "blue_concrete", d = "stripped_dark_oak_wood";
        solid(-1, 0, 0, 1, 0); s(2, 0, 1, "lantern"); for (int x = -1; x <= 1; x++) e(x + .5, .5, .5, 1, 1, 1, 90, 0, "rail"); for (int i = -1; i <= 1; i += 2) for (int k = -1; k <= 1; k += 2) on(.5, 0, .5, 0).wheel(.65 * i, .34, .38 * k, .28, .06, .07, "iron_block", "iron_block", "yellow_terracotta");
        e(.5, .68, .5, 2.2, .12, 1.3, 0, 0, OAK); for (int k = -1; k <= 1; k += 2) e(.5 + .16 * k, 1.2, .5, .1, 1.1, .3, 0, 17 * k, n); e(.5, 1.7, .5, 2, .1, .1, 0, 9, d); for (int k = -1; k <= 1; k += 2) e(.5 + .98 * k, 1.7 + .155 * k, .5, .08, .08, .9, 0, 0, "yellow_terracotta");
    }
    /** 登山歇脚处：树荫下一条长凳，背包捆着铺盖卷搁在凳头，两根登山杖斜靠着；树桩上的藤篮掀开了盖，面包与水壶刚拿出来。 */
    static void picnic() {
        level(135, -19, 142, -13, 82); if (!ok("登山歇脚处", 135, -18, 138, -15, 3, 1)) return; at(136, 82, -17, "east"); base(-2, -1, 1, 2, "grass_block"); p.fill(-2, 0, -1, 0, 0, -1, "spruce_slab"); s(1, 0, -1, "oak_log"); s(1, 1, -1, BARE); s(1, 0, 0, "lantern"); String b = "bamboo_mosaic";
        e(-1.3, .8, -.5, .48, .6, .32, 10, 0, "green_terracotta"); e(-1.3, .7, -.28, .32, .28, .14, 10, 0, "brown_terracotta"); e(-1.3, 1.2, -.5, .62, .2, .2, 10, 0, "red_terracotta"); for (int k = 0; k < 2; k++) e(-.3 + .24 * k, .85, -.18, 1.9, .045, .045, 90, 63 - 4 * k, OAK);
        e(1.42, 1.14, -.55, .6, .28, .4, 12, 0, b); e(1.38, 1.44, -.77, .6, .36, .04, 12, 0, b); e(1.45, 1.32, -.52, .42, .13, .15, 30, 0, "brown_mushroom_block"); e(1.3, 1.2, -.34, .26, .2, .02, 12, 0, "bone_block"); e(1.86, 1.15, -.3, .11, .3, .11, 0, 0, "waxed_oxidized_copper");
    }
}
