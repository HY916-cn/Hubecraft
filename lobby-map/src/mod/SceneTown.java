package mod;

import java.util.*;
import lobby.*;

/** 集市小镇与山坡街的小景：沿路的生活场面、店门前的靠墙小物与几处零星点缀。 */
public final class SceneTown {
    static G g; static Terrain t; static Pen w; static final List<int[]> SITES = new ArrayList<>();
    public static void build(G gg, Terrain tt) {
        g = gg; t = tt; w = new Pen(g, 0, 0, 0);
        pump(); garden(); cello(); steps(); kennel(); corners(); easel(); laundry(); gramophone(); oven(); citrus(); drying();
        inn(); bicycle(); cafe(); pottery(); books(); horse(); tiler(); still(); shrine(); for (int[] s : SITES) bank(s[0] - 2, s[1] - 2, s[2] + 2, s[3] + 2);
    }

    // ---------- 公用 ----------
    /** 展示实体的摆放基点：side 向看者右手、up 向上、out 朝 yaw 所指方向（0 南、90 东、180 北、-90 西），k 为整体放大倍数。 */
    record Prop(double x, double y, double z, double yaw, double k) {
        Prop(double x, double y, double z, double yaw) { this(x, y, z, yaw, 1); }
        Prop put(double side, double up, double out, double a, double b, double c, double roll, String s) { return turn(side, up, out, a, b, c, 0, roll, s); }
        /** 同 put，另绕竖轴多转 more 度；more 为 90 时 a 沿进深、c 沿左右，roll 为负则板面后仰。 */
        Prop turn(double side, double up, double out, double a, double b, double c, double more, double roll, String s) { double u = Math.toRadians(yaw); Txt.block(g, "lobby_scene", x + (Math.cos(u) * side + Math.sin(u) * out) * k, y + up * k, z + (Math.cos(u) * out - Math.sin(u) * side) * k, a * k, b * k, c * k, yaw + more, roll, s, ""); return this; }
        /** 铜喷壶：壶身、长嘴与提梁。 */
        Prop can() { return put(0, .15, 0, .26, .28, .24, 0, "waxed_copper_block").put(.24, .22, 0, .3, .05, .05, 38, "waxed_copper_block").put(-.03, .34, 0, .24, .035, .04, 0, "waxed_exposed_copper"); }
    }
    /** 共用精细件：猫、透空车轮、圆盘。 */
    static SceneProps fine(double x, double y, double z, double yaw) { return new SceneProps(g, x, y, z, yaw); }
    /** 核对并登记一处场地。 */
    static boolean site(String n, int x0, int z0, int x1, int z1, int h, int slope) { if (!SceneKit.fits(g, t, n, x0, z0, x1, z1, h, slope, true)) return false; SceneKit.claim(g, x0, z0, x1, z1, 1); SITES.add(new int[]{x0, z0, x1, z1}); return true; }
    /** 草坎换成苔藓：邻格更低、会露出土侧面的草方块都换掉。 */
    static void bank(int x0, int z0, int x1, int z1) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { int y = g.hi(x, z); if (G.name(g.get(x, y, z)).equals("grass_block")) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g.hi(x + d[0], z + d[1]) < y && !g.get(x + d[0], y, z + d[1]).isSolidRender()) w.set(x, y, z, "moss_block"); } }
    /** 整平到 y 并铺面。 */
    static void floor(int x0, int z0, int x1, int z1, int y, String top) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) MarketKit.ground(g, x, z, y, top); }
    /** 草地上的踏脚石，逐格核对。 */
    static void path(String n, String top, int... xz) { for (int i = 0; i < xz.length; i += 2) if (SceneKit.fits(g, t, n + "小径", xz[i], xz[i + 1], xz[i], xz[i + 1], 2, 0, true)) { g.set(xz[i], g.hi(xz[i], xz[i + 1]), xz[i + 1], top); g.mark(xz[i], xz[i + 1], G.KEEP); } }
    /** 到最近车行路缘的距离。 */
    static double kerb(int x, int z) { double d = 99; for (int i = 0; i < Plan.ROADS.length; i++) d = Math.min(d, t.roadF[i].dist[G.col(x, z)] - Plan.ROADS[i].w / 2); return d; }
    /** 铺装上可摆物的第一格：半砖之上算半格高，仍归半砖那一格。 */
    /** 是否在牌前视线里；一格的小吊牌只看近处十格。 */
    static boolean faces(int x, int y, int z) { if (!Board.faces(x, y, z)) return false; for (Board.Placed b : Board.PLACED) if (b.w() == 1 && Math.abs(b.x() - x) < 2 && Math.abs(b.y() - y) < 4 && Math.abs(b.z() - z) > 10 && Math.abs(b.z() - z) < 13) return false; return true; }
    static int step(int x, int z) { return (int) Math.ceil(g.h(x, z) - .01) + 1; }
    /**
     * 店门前靠墙小物的核对：离路缘一格半以上，贴墙进深不超过两格，不在门前与门两侧一格内，不进牌前视线，离海报柱、方向牌与圆章两格以上，
     * 上方为空，外侧仍有两格能走的铺装。face 为朝街方向；不满足时打印原因并跳过。
     */
    static boolean shop(String n, int x0, int z0, int x1, int z1, int h, String face) {
        int[] a = Board.ahead(face); String why = (a[0] != 0 ? x1 - x0 : z1 - z0) > 1 ? "进深超过两格" : null;
        for (int x = x0; x <= x1 && why == null; x++) for (int z = z0; z <= z1 && why == null; z++) {
            int y = step(x, z), k = 1; if ((g.occ(x, z) & (SceneKit.BUSY & ~G.ROAD)) != 0 || SceneKit.reserved(x, z)) why = "占地"; else if (kerb(x, z) <= 1.5) why = "离路缘过近"; else if (g.h(x, z) != g.h(x0, z0)) why = "地面不平";
            if (why == null && g.h(x, z) > Math.floor(g.h(x, z)) && !G.name(g.get(x, y - 1, z)).endsWith("_slab")) why = "已有陈设"; for (int v = 0; v < h && why == null; v++) if (!g.air(x, y + v, z)) why = "上方有物"; else if (faces(x, y + v, z)) why = "挡住牌前视线";
            while (k < 3 && (g.occ(x - a[0] * k, z - a[1] * k) & G.BUILD) == 0) k++; if (why == null && k > 2) why = "不靠墙";
            for (Board.Placed b : Board.PLACED) if (why == null && b.kind().matches("海报|方向|圆章") && Math.abs(b.x() - x) < 3 && Math.abs(b.y() - y) < 4 && Math.abs(b.z() - z) < 3) why = "离" + b.kind() + "过近";
            for (int i = 1; i < 4 && why == null; i++) for (int s = -1; s < 2; s++) for (int v = -1; v < 2; v++) if (G.name(g.get(x - a[0] * i + a[1] * s, y + v, z - a[1] * i + a[0] * s)).endsWith("_door")) why = "在门前";
            for (int i = 1, X = a[0] > 0 ? x1 : a[0] < 0 ? x0 : x, Z = a[1] > 0 ? z1 : a[1] < 0 ? z0 : z; i < 3 && why == null; i++) { int p = X + a[0] * i, q = Z + a[1] * i; if ((g.occ(p, q) & (G.ROAD | G.PLAZA)) == 0 || (g.occ(p, q) & G.BUILD) != 0 || kerb(p, q) <= 0 || Math.abs(g.h(p, q) - g.h(x, z)) > .6 || !g.air(p, step(p, q), q) || !g.air(p, step(p, q) + 1, q)) why = "外侧铺装不足两格"; }
            if (why != null) why += " " + x + "," + z;
        }
        if (why != null) { System.err.println("  店前未放 " + n + "：" + why); return false; } SceneKit.claim(g, x0, z0, x1, z1, 0); SITES.add(new int[]{x0, z0, x1, z1}); return true;
    }

    // ---------- 山坡街 ----------
    /** 街口手压泵：白石矮墙与花砖、铜绿泵身，清水落进木槽，石板小径通到街边。 */
    static void pump() {
        if (!site("手压泵", 58, -33, 62, -29, 4, 0)) return; floor(58, -33, 62, -29, 79, "~stone_bricks*3|cobblestone*2|mossy_cobblestone|andesite*2"); for (int x : new int[]{58, 62}) g.set(x, 79, -33, "grass_block"); path("手压泵", "~cobblestone|andesite|mossy_cobblestone", 60, -34, 60, -35);
        w.fill(59, 80, -29, 61, 81, -29, "~smooth_sandstone*3|cut_sandstone").set(60, 81, -29, "light_blue_glazed_terracotta[facing=north]").fill(59, 82, -29, 61, 82, -29, "waxed_oxidized_cut_copper_slab").fill(58, 80, -29, 58, 80, -29, "sandstone_wall").set(58, 81, -29, "potted_azure_bluet").set(62, 80, -29, "sandstone_wall").set(62, 81, -29, "lantern").set(59, 80, -30, "potted_fern").set(61, 80, -30, "potted_pink_tulip");
        Prop p = new Prop(60.5, 80, -29.36, 180).put(0, .6, 0, .21, 1.2, .21, 0, "waxed_oxidized_copper").put(0, 1.22, 0, .31, .09, .31, 0, "waxed_copper_block").put(0, 1.4, 0, .17, .28, .17, 0, "waxed_oxidized_copper").put(0, 1.57, 0, .25, .08, .25, 0, "waxed_copper_block").put(0, 1, .33, .1, .1, .5, 0, "waxed_oxidized_copper").put(0, .93, .56, .12, .18, .12, 0, "waxed_copper_block").put(-.36, 1.45, 0, .74, .06, .06, 24, "waxed_oxidized_copper").put(-.74, 1.28, 0, .2, .09, .09, 24, "stripped_spruce_wood");
        for (int s = -1; s < 2; s += 2) p.put(0, .25, .84 + s * .34, 1.5, .5, .08, 0, "stripped_spruce_wood").put(s * .71, .25, .84, .08, .5, .6, 0, "stripped_spruce_wood"); p.put(0, .38, .84, 1.34, .03, .6, 0, "light_blue_stained_glass");
    }
    /** 街坊菜园：路下低处的两畦菜，后排番茄攀着竹架，前排生菜与香草，草帽扣在竹竿头上。 */
    static void garden() {
        if (!site("街坊菜园", 73, -43, 81, -40, 3, 0)) return; floor(73, -43, 81, -40, 79, "~rooted_dirt*2|coarse_dirt*3"); w.fill(77, 79, -43, 77, 79, -40, "~gravel*2|andesite|cobblestone").fill(73, 79, -42, 81, 79, -42, "~gravel*2|andesite|cobblestone");
        for (int x = 73; x <= 76; x++) { w.set(x, 80, -43, "azalea_leaves[persistent=true]"); if (x != 75) w.set(x, 81, -43, "oak_leaves[persistent=true]"); } w.fill(75, 81, -43, 75, 81, -43, "bamboo_fence"); for (int x : new int[]{73, 76}) w.set(x, 82, -43, "bamboo_fence");
        MarketKit.tall(w, 79, 80, -43, "sunflower"); MarketKit.tall(w, 81, 80, -43, "sunflower"); w.set(78, 80, -43, "orange_tulip").set(80, 80, -43, "orange_tulip"); for (int x = 78; x <= 81; x++) { w.set(x, 80, -41, "fern"); w.set(x, 80, -40, x % 2 == 0 ? "allium" : "azure_bluet"); } for (int x = 73; x <= 76; x++) w.set(x, 80, -40, "wildflowers");
        Prop p = new Prop(75, 80, -42, 0); double[][] red = {{-1.4, .5}, {-.55, 1.3}, {.2, .7}, {1.2, 1.25}, {1.55, .55}}; for (int i = 0; i < red.length; i++) p.put(red[i][0], red[i][1], .06, .17, .17, .17, 0, i == 2 ? "orange_wool" : "red_wool"); for (int i = 0; i < 4; i++) p.turn(-1.5 + i, .14, 1.5, .44, .3, .44, 20 + i * 31, 0, "azalea_leaves");
        bank(66, -46, 88, -35); fine(75.5, 82, -42.5, 15).disc(.03, .36, .05, "hay_block").disc(.08, .19, .07, "red_terracotta").disc(.17, .18, .16, "hay_block");
    }
    /** 音乐厅廊柱旁：大提琴靠着椅子歇下，琴弓横在椅上，谱架上的谱子还没收。 */
    static void cello() {
        if (!shop("大提琴与谱架", 87, -23, 88, -22, 2, "north")) return; w.set(88, 84, -22, "spruce_stairs[facing=south]"); Prop p = new Prop(87.55, 84, -21.75, 172);
        p.put(.05, .4, 0, .62, .5, .19, 7, "stripped_mangrove_wood").put(.01, .72, 0, .4, .22, .17, 7, "stripped_mangrove_wood").put(-.03, .98, 0, .5, .36, .19, 7, "stripped_mangrove_wood").put(-.09, 1.42, .02, .07, .86, .08, 7, "stripped_dark_oak_wood").put(-.145, 1.86, .02, .13, .11, .12, 7, "stripped_dark_oak_wood").put(-.03, .98, .105, .06, .4, .02, 7, "black_terracotta").put(.045, .42, .105, .1, .24, .02, 7, "black_terracotta").put(.015, .64, .105, .2, .04, .03, 7, "stripped_birch_wood");
        new Prop(88.5, 84.5, -21.74, 180).turn(0, .03, 0, .84, .03, .05, 9, 0, "stripped_birch_wood"); Prop q = new Prop(88.45, 84, -22.95, 190); q.put(0, .55, 0, .035, 1.1, .035, 0, "waxed_oxidized_copper").put(0, .02, 0, .34, .04, .34, 0, "waxed_oxidized_copper").turn(0, 1.12, 0, .34, .03, .5, 90, -50, "waxed_oxidized_copper").turn(0, 1.14, -.02, .3, .02, .4, 90, -50, "white_wool");
    }
    /** 石阶花径：从山坡街抄近路下到台阶巷的几级石阶，坡上层层种着花草，石沿摆着陶盆与铜喷壶，黑白猫蹲在上头的长椅背上。（109, -16）不登记占地，冬日花门在那里落柱。 */
    static void steps() {
        // 两排踏步（z 为 -13 与 -14，x 自 101 起）：w、e、n 为朝西、朝东、朝北上行的台阶，o 为墙下花池，空格不动；lv 为高出 80 的格数
        String[] up = {"w.w..oo.e.e.e", "w. ...e.e. n "}, lv = {"2110001122334", "2100001122040"}; for (int r = 0; r < 2; r++) for (int i = 0; i < 13; i++) if ("wen.".indexOf(up[r].charAt(i)) >= 0 && !SceneKit.fits(g, t, "石阶花径", 101 + i, -13 - r, 101 + i, -13 - r, 3, 0, true)) return;
        for (int z = -20; z <= -15; z++) for (int x = 102; x <= 112; x++) {
            int y = g.hi(x, z), low = y; if ((g.occ(x, z) & SceneKit.BUSY) != 0 || !g.air(x, y + 1, z) || !g.air(x, y + 2, z)) continue; for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, 1}, {0, -1}}) low = Math.min(low, g.hi(x + d[0], z + d[1]));
            boolean edge = z == -15 && x > 105; for (int q = Math.min(low + 1, y); q <= y; q++) w.set(x, q, z, edge ? "~stone_bricks*3|mossy_stone_bricks*2|cobblestone" : low < y ? "moss_block" : "grass_block"); if (x != 109 || z != -16) g.mark(x, z, G.BUILD); if (!edge) w.set(x, y + 1, z, y > 82 ? "allium*4|azure_bluet" : y > 81 ? "allium*2|oxeye_daisy*2|short_grass" : "azure_bluet*2|lily_of_the_valley|fern");
        }
        for (int r = 0; r < 2; r++) for (int i = 0; i < 13; i++) { char c = up[r].charAt(i); if (c == ' ') continue; int x = 101 + i, z = -13 - r, y = 80 + lv[r].charAt(i) - '0'; String f = "[facing=" + (c == 'w' ? "west]" : c == 'e' ? "east]" : "north]"); if (c == 'o') w.set(x, y, z, "moss_block"); else MarketKit.ground(g, x, z, y, c == '.' ? "~stone_bricks*3|cobblestone*2|mossy_stone_bricks*2|andesite" : "~stone_brick_stairs" + f + "*3|mossy_stone_brick_stairs" + f); g.mark(x, z, G.BUILD); }
        bank(99, -22, 113, -11); w.set(106, 82, -15, "potted_white_tulip").set(109, 84, -15, "potted_allium").set(107, 82, -15, "potted_fern"); new Prop(110.45, 84, -14.45, 20).can(); if (G.name(g.get(112, 85, -12)).endsWith("_stairs") && g.air(112, 86, -12)) fine(112.4, 86, -11.74, 160).cat("black_wool", "gray_wool", "white_wool");
    }
    /** 街坊的狗屋：白板墙、铜绿坡顶，白狗搭着前爪从门洞里探出头，水碗和红球就在鼻子前面。 */
    static void kennel() {
        if (!site("狗屋", 122, 2, 126, 5, 3, 0)) return; w.set(123, 84, 4, "pale_oak_planks").fill(123, 83, 3, 125, 83, 3, "dirt_path").fill(124, 83, 2, 125, 83, 2, "dirt_path").set(122, 84, 5, "potted_oxeye_daisy").set(126, 84, 5, "lantern");
        Prop p = new Prop(123.5, 84, 4.5, 180).put(0, 1.01, 0, .7, .7, .96, 45, "pale_oak_planks").put(.34, 1.2, 0, .98, .07, 1.3, -45, "waxed_oxidized_copper").put(-.34, 1.2, 0, .98, .07, 1.3, 45, "waxed_oxidized_copper").put(0, .3, .51, .5, .6, .03, 0, "brown_terracotta").put(0, .58, .51, .35, .35, .028, 45, "brown_terracotta");
        p.put(0, .3, .66, .3, .25, .27, 0, "white_wool").put(0, .24, .83, .17, .14, .14, 0, "white_wool").put(0, .29, .905, .08, .055, .03, 0, "black_wool"); for (int s = -1; s < 2; s += 2) p.put(s * .175, .31, .66, .07, .24, .17, s * 14, "terracotta").put(s * .08, .345, .797, .045, .05, .01, 0, "black_wool").put(s * .13, .045, .74, .11, .09, .3, 0, "white_wool");
        fine(124.25, 84, 3, 180).disc(.05, .18, .1, "light_blue_wool").disc(.102, .13, .012, "packed_ice").shift(-.3, 0, .55, 0).disc(.075, .085, .15, "red_wool");
    }
    /** 两处屋角：铜绿雨链从檐口垂进接水的铁缸，缸边是等着浇的盆花；下一户门边的石墩上蹲着白棕猫，身后是两盆花。 */
    static void corners() {
        if (site("雨链水缸", 139, 8, 142, 8, 1, 0)) { w.fill(140, 84, 8, 142, 84, 8, "moss_block").set(139, 84, 8, "cut_sandstone").set(139, 85, 8, "water_cauldron[level=3]").set(140, 85, 8, "potted_fern").set(141, 85, 8, "potted_blue_orchid"); for (int y = 86; y < 93 && g.air(139, y, 8); y++) w.set(139, y, 8, "waxed_oxidized_copper_chain[axis=y]"); }
        if (site("门边石墩", 143, 19, 146, 19, 1, 0)) { w.fill(144, 83, 19, 146, 83, 19, "moss_block").set(143, 83, 19, "cut_sandstone").set(144, 84, 19, "potted_red_tulip").set(145, 84, 19, "potted_flowering_azalea_bush"); fine(143.45, 84, 19.5, -75).cat("white_wool", "brown_wool", "smooth_quartz"); }
    }
    /** 画廊北角：一幅海湾灯塔装好金框立在架上，绷好的空画布斜靠在花池边。 */
    static void easel() {
        if (!shop("画廊新画", 129, 16, 130, 16, 2, "north")) return; Prop p = new Prop(129.3, 84, 16.4, 115);
        p.put(-.24, .8, 0, .05, 1.65, .05, -7, "stripped_oak_wood").put(.24, .8, 0, .05, 1.65, .05, 7, "stripped_oak_wood").turn(0, .75, -.28, .05, 1.6, .05, 90, 18, "stripped_oak_wood").put(0, .72, .07, .8, .04, .1, 0, "stripped_oak_wood").put(0, 1.1, .05, .98, .74, .04, 0, "gold_block").put(0, 1.24, .072, .84, .32, .01, 0, "light_blue_wool").put(0, .98, .072, .84, .2, .01, 0, "cyan_terracotta").put(0, .83, .072, .84, .1, .01, 0, "smooth_sandstone").put(.17, 1.1, .08, .075, .3, .01, 0, "smooth_quartz").put(.17, 1.28, .08, .1, .07, .012, 0, "red_wool"); new Prop(130.45, 84, 16.86, 180).turn(0, .3, 0, .05, .6, .74, 90, -13, "stripped_birch_wood").turn(0, .3, .012, .045, .46, .6, 90, -13, "white_wool");
    }
    /** 跨街晾衣绳：从石屋二楼拉到对面黄屋窗边，床单、衬衣与小短裤在街心上空晾着。 */
    static void laundry() {
        double ax = 134.02, az = 35.5, bx = 144.98, bz = 38.5, len = Math.hypot(bx - ax, bz - az) / 2; if (!g.get(133, 88, 35).isSolidRender() || !g.get(145, 88, 38).isSolidRender()) return;
        for (int i = 0; i <= 44; i++) for (int v = 85; v <= 88; v++) { int cx = (int) Math.floor(ax + (bx - ax) * i / 44), cz = (int) Math.floor(az + (bz - az) * i / 44); if (!g.air(cx, v, cz) || Board.faces(cx, v, cz)) { System.err.println("  小景未放 晾衣绳：" + cx + "," + v + "," + cz); return; } }
        Prop p = new Prop((ax + bx) / 2, 88, (az + bz) / 2, Math.toDegrees(Math.atan2(az - bz, bx - ax))); for (int s = -1; s < 2; s += 2) p.put(s * len / 2, -.2, 0, len + .03, .04, .04, s * Math.toDegrees(Math.atan2(.4, len)), "white_wool");
        p.turn(-3.75, -.84, 0, 1.7, 1.4, .03, 4, 1.5, "white_wool").turn(-2.25, -.8, 0, .8, 1.1, .03, -5, 1, "light_blue_wool").turn(-.85, -.77, 0, .66, .8, .07, 6, 0, "white_wool").turn(-1.28, -.57, .04, .4, .24, .06, 6, 38, "white_wool").turn(-.42, -.57, -.04, .4, .24, .06, 6, -38, "white_wool").turn(.72, -.52, 0, .58, .26, .07, -4, 0, "pink_terracotta").turn(.57, -.8, 0, .25, .36, .06, -4, 0, "pink_terracotta").turn(.87, -.8, 0, .25, .36, .06, -4, 0, "pink_terracotta").turn(1.62, -.5, 0, .13, .38, .06, 8, 0, "white_wool").turn(1.9, -.48, 0, .13, .38, .06, 3, 0, "white_wool").turn(3.2, -.72, 0, 1.2, 1.2, .03, 5, -1.5, "smooth_sandstone");
    }
    /** 屋间小院：木桶铺了白桌布，留声机还在转，酒刚开了一瓶，灰猫占了其中一把椅子听得入神。 */
    static void gramophone() {
        if (!site("屋间小院", 129, 41, 133, 42, 3, 0)) return; floor(129, 41, 133, 42, 79, "~grass_block*3|moss_block"); bank(124, 40, 131, 40); w.set(131, 80, 41, "barrel[facing=up]").set(131, 81, 41, "white_carpet").set(129, 80, 42, "birch_stairs[facing=west]").set(132, 80, 42, "birch_stairs[facing=south]").set(130, 80, 41, "lantern");
        Prop p = new Prop(131.4, 81.06, 41.42, 65).put(0, .12, 0, .5, .24, .5, 0, "stripped_dark_oak_wood").put(0, .265, 0, .1, .012, .1, 0, "red_terracotta").put(-.2, .42, -.22, .07, .36, .07, 0, "waxed_copper_block").put(-.2, .62, -.08, .15, .15, .34, 0, "waxed_copper_block"); for (int i = 0; i < 4; i++) p.put(-.2, .64, .16, .58, .24, .1 + i * .004, i * 45, "waxed_copper_block"); p.put(-.2, .64, .215, .36, .36, .02, 22, "brown_terracotta");
        fine(131.4, 81.06, 41.42, 65).disc(.25, .2, .02, "black_wool"); fine(132.5, 80.5, 42.26, 78).cat("light_gray_wool", "gray_wool", "white_wool");
        new Prop(131.82, 81.06, 41.8, 0).put(0, .17, 0, .11, .34, .11, 0, "green_stained_glass").put(0, .4, 0, .045, .13, .045, 0, "green_stained_glass");
    }
    /** 街坊公用的面包窑：白灰圆顶、砖砌火口，窑膛里炭火正红，木铲靠在一边，窑旁石台上晾着刚出炉的面包。 */
    static void oven() {
        if (!site("面包窑", 122, 57, 125, 60, 4, 0)) return; floor(122, 57, 125, 60, 75, "~cobblestone*2|andesite*2|stone_bricks*2|mossy_cobblestone");
        w.fill(122, 76, 57, 124, 76, 59, "~smooth_sandstone*3|cut_sandstone").set(124, 76, 58, "spruce_log[axis=x]").set(124, 76, 57, "white_glazed_terracotta[facing=east]").set(124, 76, 59, "white_glazed_terracotta[facing=south]").fill(122, 77, 57, 124, 77, 59, "barrier");
        fine(123.5, 77, 58.5, 90).disc(.38, 1.38, .76, "smooth_quartz").disc(1.25, .62, .22, "smooth_quartz").turn(22.5).disc(.95, 1.08, .4, "smooth_quartz");
        new Prop(123.5, 77, 58.5, 90).put(0, .4, 1.36, .94, .8, .12, 0, "bricks").put(1.2, .1, 1.62, .05, 2.1, .05, 14, "stripped_oak_wood").put(.96, 1.2, 1.62, .36, .46, .04, 14, "stripped_oak_wood"); Txt.block(g, "lobby_scene", 124.94, 77.34, 58.5, .6, .52, .02, 90, 0, "shroomlight", "brightness:{sky:15,block:15},");
        w.fill(123, 76, 60, 124, 76, 60, "spruce_trapdoor[facing=north,half=top,open=false]"); for (int x = 123; x < 125; x++) Txt.frame(w, x, 77, 60, "up", "{id:\"minecraft:bread\",count:1}", true);
    }
    /** 柑橘换盆：大陶盆里的柑橘挂满果，跟前小的一株刚起出土球，新陶罐已经备好，铁锹还插在土堆上。 */
    static void citrus() {
        if (!site("柑橘换盆", 130, 65, 134, 67, 4, 1)) return; HarborKit.pot(w, 132, 76, 66, "jungle_leaves[persistent=true]"); w.set(132, 78, 66, "jungle_leaves[persistent=true]"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) w.set(132 + d[0], 77, 66 + d[1], "jungle_leaves[persistent=true]");
        w.set(130, 76, 67, "rooted_dirt").set(130, 77, 67, "jungle_leaves[persistent=true]").set(131, 76, 67, "decorated_pot").set(131, 75, 65, "coarse_dirt").set(131, 75, 66, "coarse_dirt");
        double[][] o = {{130.95, 77.3, 66.28}, {130.95, 77.7, 66.74}, {131.95, 78.4, 66.35}, {131.95, 77.35, 65.45}, {132.4, 78.65, 65.95}, {129.95, 77.35, 67.68}, {130.35, 77.7, 66.95}}; for (double[] a : o) new Prop(a[0], a[1], a[2], 0).put(0, 0, 0, .19, .19, .19, 0, "orange_wool");
        new Prop(131.5, 76, 65.5, -60).turn(0, .1, 0, .7, .2, .6, 20, 0, "coarse_dirt").put(.05, .75, 0, .05, 1.1, .05, 12, "stripped_oak_wood").put(.17, .24, 0, .22, .26, .04, 12, "iron_block");
    }
    /** 晒果干：木架上三只斜放的竹匾，番茄、杏片与无花果趁着太阳正好。 */
    static void drying() {
        if (!site("晒果干", 111, 67, 115, 68, 3, 0)) return; for (int x = 111; x < 116; x += 2) w.set(x, 72, 67, "spruce_fence"); String[] f = {"nether_wart_block", "honeycomb_block", "purple_terracotta"};
        Prop p = new Prop(113.5, 73, 67.5, 0).put(0, .05, -.4, 4.9, .08, .08, 0, "stripped_spruce_wood").put(0, -.2, .4, 4.9, .08, .08, 0, "stripped_spruce_wood"); for (int i = 0; i < 3; i++) p.turn(-1.65 + i * 1.65, 0, 0, 1.05, .06, 1.45, 90, 17, "stripped_birch_wood").turn(-1.65 + i * 1.65, .02, 0, .92, .07, 1.32, 90, 17, f[i]);
    }

    // ---------- 集市弯街 ----------
    /** 客栈后院的拴马栏：骑马客人刚到，鞍毯搭在栏上，旅行箱和一捆草料靠着墙脚。 */
    static void inn() {
        if (!site("拴马栏", 48, 30, 53, 32, 3, 0)) return; w.fill(49, 76, 31, 52, 76, 31, "spruce_fence").set(52, 77, 31, "lantern").set(53, 76, 30, "chest[facing=south]").set(48, 76, 30, "hay_block[axis=x]");
        new Prop(50.5, 76, 31.5, 0).put(0, 1.03, 0, .8, .06, .4, 0, "light_blue_wool").put(0, .76, .21, .8, .5, .04, 0, "light_blue_wool").put(0, .76, -.21, .8, .5, .04, 0, "light_blue_wool").put(0, 1.12, 0, .56, .12, .38, 0, "stripped_dark_oak_wood").put(-.26, 1.24, 0, .08, .16, .32, 0, "stripped_dark_oak_wood").put(.25, 1.25, 0, .08, .2, .13, 0, "stripped_dark_oak_wood").put(0, .84, .25, .34, .4, .04, 0, "stripped_dark_oak_wood").put(0, .5, .26, .2, .06, .07, 0, "iron_block");
        new Prop(53.5, 76.88, 30.5, 8).put(0, .14, 0, .66, .27, .34, 0, "terracotta").put(-.18, .14, 0, .06, .28, .35, 0, "stripped_dark_oak_wood").put(.18, .14, 0, .06, .28, .35, 0, "stripped_dark_oak_wood");
    }
    /** 咖啡馆左邻的墙边：客人把带花篮的单车靠墙停着，进去喝咖啡了。 */
    static void bicycle() { if (shop("靠墙单车", 65, 5, 67, 5, 2, "south")) fine(66.1, g.h(66, 5) + 1, 5.34, 0).bike("stripped_cherry_wood", true); }
    /** 咖啡馆右侧墙角：铜脚小圆桌与两把椅子，咖啡还没喝完，报纸压在杯边。 */
    static void cafe() {
        if (!shop("咖啡馆小圆桌", 79, 7, 79, 8, 1, "south")) return; Prop p = new Prop(79.5, 79, 8, 0);
        fine(79.5, 79, 8, 0).disc(.74, .29, .04, "smooth_quartz").disc(.02, .16, .04, "waxed_oxidized_copper"); p.put(0, .37, 0, .06, .72, .06, 0, "waxed_oxidized_copper").put(-.12, .8, .05, .09, .08, .09, 0, "white_terracotta").turn(.1, .77, -.08, .3, .015, .2, 25, 0, "birch_planks");
        for (int s = -1; s < 2; s += 2) p.put(0, .46, s * .62, .38, .05, .36, 0, "stripped_oak_wood").put(0, .74, s * .8, .38, .4, .04, 0, "stripped_oak_wood").put(-.17, .23, s * .62, .03, .44, .34, 0, "waxed_oxidized_copper").put(.17, .23, s * .62, .03, .44, .34, 0, "waxed_oxidized_copper");
    }
    /** 陶艺坊北墙：架上晾着一排素坯，拉坯轮上的罐子刚收了口，湿泥还堆在脚边。 */
    static void pottery() {
        if (!site("晾坯架", 81, 36, 84, 40, 3, 0)) return; floor(81, 36, 84, 39, 75, "~packed_mud*3|coarse_dirt|gravel"); String[][] it = {{"flower_pot", "decorated_pot", "flower_pot"}, {"decorated_pot", "bowl", "decorated_pot"}, {"bowl", "flower_pot", "brick"}}; for (int x = 82; x <= 84; x++) for (int v = 0; v < 2; v++) Txt.shelf(w, x, 76 + v, 40, "north", "spruce", it[(x + v) % 3]);
        new Prop(82.6, 76, 37.7, 150).put(0, .3, 0, .74, .6, .74, 0, "stripped_spruce_wood").turn(0, .82, 0, .3, .24, .3, 10, 0, "terracotta").turn(0, 1.02, 0, .22, .16, .22, 30, 0, "terracotta").turn(0, 1.13, 0, .3, .06, .3, 10, 0, "terracotta").turn(1.1, .12, .1, .5, .24, .42, 15, 0, "clay").turn(1.06, .32, .08, .3, .18, .26, 40, 0, "clay"); fine(82.6, 76, 37.7, 150).disc(.66, .36, .08, "smooth_stone");
    }
    /** 书店橱窗下的旧书推车：木轮小车上一箱旧书摆得满满，几本抽出来随手搁着，招牌上那只橘猫就睡在书堆顶上。 */
    static void books() {
        if (!shop("旧书推车", 93, 31, 93, 32, 1, "west")) return; Prop p = new Prop(93.5, g.h(93, 31) + 1, 32, -90);
        p.put(-.1, .5, 0, 1.4, .06, .62, 0, "spruce_planks").put(-.1, .6, .3, 1.4, .18, .04, 0, "stripped_spruce_wood").put(-.35, .3, 0, .06, .06, .7, 0, "stripped_dark_oak_wood").put(.45, .25, 0, .07, .5, .5, 0, "stripped_spruce_wood").put(.78, .56, 0, .42, .05, .5, 0, "stripped_spruce_wood");
        p.put(-.32, .72, -.05, .8, .38, .4, 0, "bookshelf").put(.18, .69, -.05, .07, .32, .24, -10, "red_terracotta").put(.45, .56, .02, .26, .06, .34, 0, "green_terracotta").turn(.45, .62, .02, .24, .05, .32, 14, 0, "yellow_terracotta");
        SceneProps q = fine(93.5, g.h(93, 31) + 1, 32, -90); for (int o = -1; o < 2; o += 2) q.wheel(-.35, .3, o * .36, .3, .065, .06, "dark_oak_planks", "stripped_oak_wood", "waxed_copper_block"); fine(93.55, g.h(93, 31) + 1.91, 31.68, -90).nap("orange_wool", "orange_terracotta", "white_wool");
    }
    /** 玩具店对面的草地：一匹白木马停在红摇板上，身下的草早被磨秃了，像是孩子刚跳下来。 */
    static void horse() {
        if (!site("木马", 93, 58, 96, 60, 3, 0)) return; w.fill(94, 71, 59, 95, 71, 60, "dirt_path").set(94, 71, 58, "dirt_path").set(96, 71, 60, "dirt_path"); Prop p = new Prop(94.8, 72, 59.8, 125, 1.15); for (int s = -1; s < 2; s += 2) p.put(0, .06, s * .24, 1, .09, .09, 0, "red_wool").put(s * .66, .13, 0, .4, .08, .57, s * 22, "red_wool").put(s * .32, .36, 0, .15, .56, .36, s * 10, "white_wool");
        p.put(0, .74, 0, .9, .36, .38, 0, "white_wool").put(0, .95, 0, .36, .1, .42, 0, "light_blue_wool").put(-.5, 1.1, 0, .28, .62, .26, 28, "white_wool").put(-.72, 1.38, 0, .5, .22, .24, 18, "white_wool").put(-.36, 1.2, 0, .1, .6, .12, 28, "stripped_spruce_wood").put(.54, .68, 0, .12, .5, .12, 22, "stripped_spruce_wood").put(-.52, 1.28, 0, .06, .06, .62, 0, "stripped_spruce_wood");
    }
    /** 花砖匠的工作台：泥砖矮墙上贴着一方样板，木台斜板上的花砖拼到一半，毛笔搁在蓝釉罐旁、灯还点着，墙根靠着刚出窑的几摞砖，老橄榄树遮着荫。 */
    static void tiler() {
        if (!site("花砖匠的工作台", 94, 66, 99, 71, 4, 0)) return; floor(94, 66, 99, 71, 71, "~packed_mud*2|coarse_dirt*2|gravel|grass_block*2"); Flora.olive(g, 94, 71, 66); String[] f = {"north", "west", "east", "south"};
        w.fill(95, 72, 66, 95, 73, 69, "mud_bricks").fill(95, 74, 66, 95, 74, 69, "mud_brick_slab"); for (int i = 0; i < 4; i++) w.set(95, 73 - i / 2, 68 - i % 2, "white_glazed_terracotta[facing=" + f[i] + "]");
        w.set(96, 72, 70, "spruce_stairs[facing=west,half=top]").set(97, 72, 70, "spruce_slab[type=top]").set(98, 72, 70, "spruce_stairs[facing=east,half=top]").set(98, 73, 70, "lantern").set(99, 72, 70, "potted_cornflower").set(99, 72, 71, "potted_azure_bluet");
        Prop p = new Prop(97.5, 73, 70.5, 180).turn(.4, .26, 0, 1, .05, 1.44, 90, 25, "stripped_spruce_wood").put(.4, .2, -.42, 1.3, .4, .05, 0, "stripped_spruce_wood"); double c = Math.cos(Math.toRadians(25)), e = Math.sin(Math.toRadians(25));
        for (int i = 0; i < 5; i++) { double d = (i / 3 - .5) * .42; p.turn(.4 + (i % 3 - 1) * .42, .26 + d * e + .045 * c, .045 * e - d * c, .4, .04, .4, 90, 25, (i & 1) == 0 ? "light_blue_glazed_terracotta" : "white_glazed_terracotta"); }
        p.turn(-.86, .02, .36, .34, .035, .035, 12, 0, "stripped_birch_wood").turn(-.64, .02, .31, .11, .045, .05, 12, 0, "blue_wool"); fine(98.06, 73, 70.62, 0).disc(.15, .14, .3, "white_terracotta").disc(.302, .11, .012, "lapis_block"); fine(97.6, 72, 68.7, 20).disc(.24, .21, .48, "stripped_oak_log");
        double[][] q = {{69.3, .36}, {66.45, .24}}; for (double[] a : q) new Prop(96.36, 72, a[0], 90).turn(0, a[1] / 2, 0, .42, a[1], .42, 8, 0, "bricks").turn(0, a[1] + .025, 0, .42, .05, .42, 17, 0, "white_glazed_terracotta"); new Prop(96.16, 72, 69.78, 90).turn(0, .22, 0, .04, .44, .44, 90, -12, "light_blue_glazed_terracotta");
    }
    /** 薰衣草坡北缘：铜蒸馏锅架在砖灶上，弯管通进接油的木桶，刚割的一束花搁在桶盖上，旁边木箱里还开着一丛。 */
    static void still() {
        if (!site("薰衣草蒸馏锅", 64, 79, 68, 83, 4, 0)) return; floor(64, 79, 68, 83, 67, "~coarse_dirt*2|gravel|rooted_dirt"); w.set(65, 68, 81, "mud_bricks").set(67, 68, 81, "barrel[facing=up]");
        fine(65.5, 69, 81.5, 0).disc(.36, .52, .72, "waxed_copper_block").disc(.84, .37, .26, "waxed_copper_block"); new Prop(66.5, 69, 81.5, 0).put(-1, 1.12, 0, .24, .34, .24, 0, "waxed_copper_block").put(-.15, 1.2, 0, 1.45, .12, .12, -14, "waxed_copper_block").put(.55, .5, 0, .12, 1.1, .12, 0, "waxed_copper_block"); Txt.block(g, "lobby_scene", 66.01, 68.34, 81.5, .5, .38, .03, 90, 0, "shroomlight", "brightness:{sky:15,block:15},");
        w.set(67, 68, 83, "moss_block").set(67, 69, 83, "allium").set(66, 68, 83, "spruce_trapdoor[facing=west,open=true]").set(68, 68, 83, "spruce_trapdoor[facing=east,open=true]").set(67, 68, 82, "spruce_trapdoor[facing=north,open=true]").set(67, 68, 84, "spruce_trapdoor[facing=south,open=true]"); new Prop(67.5, 69, 81.62, 30).put(-.1, .07, .1, .5, .1, .17, 0, "moss_block").put(.28, .08, .1, .34, .16, .24, 0, "amethyst_block");
    }

    // ---------- 台阶巷 ----------
    /** 挡墙壁龛：石拱里供着一条还愿小帆船，烛光长明，路过的人留下花。 */
    static void shrine() {
        if (!site("挡墙壁龛", 103, -9, 104, -8, 4, 0)) return; floor(103, -9, 104, -8, 79, "~stone_bricks|andesite|mossy_stone_bricks");
        w.fill(104, 80, -9, 104, 80, -8, "smooth_sandstone").set(104, 81, -9, "white_candle[candles=3,lit=true]").set(104, 82, -9, "smooth_sandstone_stairs[facing=north,half=top]").set(104, 82, -8, "smooth_sandstone_stairs[facing=south,half=top]").fill(104, 83, -9, 104, 83, -8, "waxed_oxidized_cut_copper_stairs[facing=east]").set(103, 80, -9, "smooth_sandstone_slab").set(103, 80, -8, "potted_pink_tulip");
        Prop p = new Prop(104.5, 81, -8, -90); for (int s = -1; s < 2; s += 2) p.put(s * .94, .5, 0, .12, 1, .9, 0, "smooth_sandstone").put(s * .44, .5, -.47, .88, .98, .04, 0, "light_blue_glazed_terracotta");
        p.put(.42, .12, 0, .62, .13, .19, 0, "stripped_dark_oak_wood").put(.42, .42, 0, .025, .6, .025, 0, "stripped_birch_wood").put(.29, .46, 0, .24, .34, .02, 0, "white_wool").put(.56, .4, 0, .2, .24, .02, 0, "white_wool");
    }
}
