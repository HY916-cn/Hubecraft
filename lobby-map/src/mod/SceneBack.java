package mod;

import lobby.*;

/** 后山花园与热气球山路的沿路小景：花园径、后院、瀑布与温室、山丘盘道、热气球起终点，每隔二三十格一处。 */
public final class SceneBack {
    static final String TAG = "lobby_scene", STONE = "~mossy_cobblestone*3|mossy_stone_bricks*3|stone_bricks*2|cobblestone", ROSE = "flowering_azalea_leaves*4|cherry_leaves*3|azalea_leaves*2"; static G g; static Terrain t; static Pen w;

    /** 细件支架：原点 (x,y,z)，朝 yaw 度（0 南、90 东）。 */
    static SceneProps rig(double x, double y, double z, double yaw) { return new SceneProps(g, x, y, z, yaw); }
    /** 自发光的细件，参数同 SceneProps.put。 */
    static SceneProps lit(SceneProps r, double s, double u, double o, double w, double h, double d, double roll, String b) { double a = Math.toRadians(r.yaw()), c = Math.cos(a), n = Math.sin(a); Txt.block(g, TAG, r.x() + s * c + o * n, r.y() + u, r.z() - s * n + o * c, w, h, d, r.yaw(), roll, b, "brightness:{sky:15,block:15},"); return r; }
    /** 平放或挂起的物品：facing 为 up 时平放在下方方块顶面，rot 为顺时针 45 度的倍数。 */
    static void item(int x, int y, int z, String facing, String id, int rot) { Txt.frame(w, x, y, z, facing, "{id:\"minecraft:" + id + "\",count:1},ItemRotation:" + rot + "b", true); }
    static void tall(int x, int y, int z, String n) { w.set(x, y, z, n + "[half=lower]").set(x, y + 1, z, n + "[half=upper]"); }
    /** 割去一格草地上的花草。 */
    static void mow(int x, int z) { int y = g.hi(x, z); for (int v = y + 2; v > y; v--) if (!g.air(x, v, z) && !g.get(x, v, z).isSolidRender() && !G.name(g.get(x, v, z)).matches(".*(leaves|wood|log|lantern|wall|fence).*")) g.set(x, v, z, "air"); }
    /** 清草、核对、整平到 y 并登记一块场地；上坡侧露出的土壁换成苔石挡墙，下坡侧用同样的石料垫脚，背景坡面的土色断面换成苔藓。 */
    static boolean plot(String n, int x0, int z0, int x1, int z1, int y, int h) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) mow(x, z); if (!SceneKit.fits(g, t, n, x0, z0, x1, z1, h, 4, false)) return false;
        for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) { int c = g.hi(x, z); if (x < x0 || x > x1 || z < z0 || z > z1) { if ((g.occ(x, z) & SceneKit.BUSY) == 0) { for (int v = y + 1; v < c; v++) w.set(x, v, z, STONE); if (c > y && g.get(x, c, z).isSolidRender()) g.set(x, c, z, "moss_block"); } continue; } for (int v = y + 1; v <= c; v++) g.set(x, v, z, "air"); for (int v = c; v < y; v++) w.set(x, v, z, STONE); g.set(x, y, z, "grass_block"); g.h[G.col(x, z)] = y; }
        for (int x = x0 - 6; x <= x1 + 6; x++) for (int z = z0 - 6; z <= z1 + 6; z++) if ((g.occ(x, z) & SceneKit.BUSY) == 0) { int c = g.hi(x, z); for (int v = c; v > c - 4; v--) if (G.name(g.get(x, v, z)).matches("grass_block|.*dirt") && !(g.get(x - 1, v, z).isSolidRender() && g.get(x + 1, v, z).isSolidRender() && g.get(x, v, z - 1).isSolidRender() && g.get(x, v, z + 1).isSolidRender())) g.set(x, v, z, "moss_block"); }
        SceneKit.claim(g, x0, z0, x1, z1, 1); return true;
    }
    /** 在草地上按密度种花。 */
    static void sow(int x0, int z0, int x1, int z1, double p, String mix) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { int y = g.hi(x, z) + 1; if (g.air(x, y, z) && G.name(g.get(x, y - 1, z)).matches("grass_block|moss_block|rooted_dirt|podzol") && G.rnd(x, y, z, 611) < p) w.set(x, y, z, mix); } }

    public static void build(G gg, Terrain tt) {
        g = gg; t = tt; w = new Pen(g, 0, 0, 0);
        gardener(); ribbons(); chimes(); flamingo(); belvedere(); pots(); swing(); weiqi(); spring(); peacock(); cats(); sundial(); florist(); parked();
        vista(); birdbath(); seedlings(); feeder();
        stall(); trough(); cairn(); pavilion(); hives(); butterflies(); crew(); lounge(); landing();
    }

    // ---------- 后山花园径 ----------
    /** 园丁角：工具板上挂着铲、锄与剪刀，手推车装着待种的花丛，花床只翻了一半，草帽搁在矮凳上。 */
    static void gardener() {
        if (!plot("园丁角", -65, -109, -61, -105, 82, 4)) return;
        w.set(-65, 83, -109, "spruce_fence").set(-65, 83, -107, "spruce_fence").set(-65, 83, -108, "decorated_pot").fill(-65, 84, -109, -65, 84, -107, "spruce_planks").fill(-65, 85, -109, -65, 85, -107, "dark_oak_slab"); String[] tool = {"iron_shovel", "shears", "iron_hoe"}; for (int i = 0; i < 3; i++) item(-64, 84, -109 + i, "east", tool[i], i == 1 ? 0 : 7);
        w.fill(-65, 82, -106, -62, 82, -105, "rooted_dirt*2|coarse_dirt").set(-65, 83, -106, "white_tulip").set(-65, 83, -105, "pink_tulip").set(-64, 83, -105, "white_tulip").set(-64, 83, -106, "pink_tulip").set(-63, 83, -105, "pink_tulip").set(-61, 83, -105, "potted_pink_tulip").set(-62, 83, -105, "potted_white_tulip").set(-64, 83, -109, "spruce_slab");
        rig(-62.1, 83, -107.6, -48).put(0, .56, 0, .96, .32, .66, 0, "waxed_oxidized_copper").put(0, .73, 0, .86, .04, .56, 0, "podzol").put(.05, .96, 0, .56, .46, .5, 0, "flowering_azalea_leaves").wheel(.76, .21, 0, .21, .05, .07, "dark_oak_planks", "stripped_oak_wood", "waxed_copper_block").put(-.2, .46, .29, 1.9, .06, .06, -7, "stripped_spruce_log").put(-.2, .46, -.29, 1.9, .06, .06, -7, "stripped_spruce_log").put(-.42, .2, 0, .06, .4, .56, 0, "stripped_spruce_log");
        rig(-63.5, 83.5, -108.5, 20).put(0, .02, 0, .54, .03, .54, 0, "hay_block").put(0, .11, 0, .28, .15, .28, 0, "hay_block");
        rig(-60.9, 83, -106.1, -30).put(0, .15, 0, .28, .3, .24, 0, "waxed_copper_block").put(.27, .24, 0, .38, .055, .055, 42, "waxed_copper_block");
    }
    /** 许愿桥：跨铁路的石桥栏杆上系着几条彩色丝带。 */
    static void ribbons() { String[] c = {"pink", "white", "light_blue", "yellow", "lime"}; double[] a = {-127.8, -127.45, -126.9, -126.5, -125.7}; for (int i = 0; i < 5; i++) rig(-59.8, 90.88, a[i], -90).put(0, -.22 - .06 * (i * 5 % 4), 0, .1, .44 + .12 * (i * 5 % 4), .03, i * 7 % 15 - 7, c[i] + "_wool"); }
    /** 许愿风铃树：浅色树干、粉白树冠，枝上垂着会发亮的琉璃珠、铜灯和一口可以敲响的小铜钟，树下一圈长椅。 */
    static void chimes() {
        if (!plot("风铃树", -45, -151, -41, -147, 92, 6)) return; Flora.broad(g, -43, 92, -149, .95, "birch_wood", Mix.of("cherry_leaves"), 1.1); new Pen(g, -43, 93, -149).stairRing(-1, 0, -1, 1, 1, "birch", "bottom"); sow(-46, -152, -40, -147, .5, "pink_petals[flower_amount=3]|pink_petals[flower_amount=2,facing=east]");
        String[] c = {"light_blue_concrete_powder", "pink_concrete_powder", "ochre_froglight", "amethyst_block"}; int[][] at = {{-45, -147}, {-41, -147}, {-46, -149}, {-40, -149}, {-43, -147}, {-44, -151}, {-41, -151}}; for (int i = 0; i < at.length; i++) { int x = at[i][0], z = at[i][1], y = 95; while (y < 102 && !G.name(g.get(x, y, z)).endsWith("leaves")) y++; if (y > 101) continue; g.set(x, y - 1, z, "iron_chain"); if (i > 3) { w.set(x, y - 2, z, i == 4 ? "bell[attachment=ceiling,facing=east]" : "waxed_copper_lantern[hanging=true]"); continue; } lit(lit(rig(x + .5, y - 1, z + .5, i * 37 - 60), 0, -.22, 0, .34, .34, .1, 45, c[i]), 0, -.62, 0, .2, .2, .08, 45, c[(i + 2) % 4]); }
    }
    /** 火烈鸟花雕：粉花扎成的火烈鸟单脚立在蓝色花湖里，还差几刀没修完，踏凳上搁着大剪刀。 */
    static void flamingo() {
        if (!plot("火烈鸟花雕", -37, -153, -31, -150, 93, 6)) return; w.fill(-37, 93, -150, -31, 93, -150, STONE); String l = "cherry_leaves", k = "stripped_cherry_log";
        rig(-34.2, 94, -151.4, 0).put(.12, .62, .1, .08, 1.3, .08, 0, k).put(.42, 1.0, -.12, .08, .62, .08, 32, k).put(.36, .72, -.12, .08, .5, .08, -62, k).put(.2, 1.62, 0, 1.3, .84, .86, -10, l).put(.42, 1.76, 0, 1.0, .62, 1.0, -16, l).put(1.05, 1.45, 0, .56, .36, .52, -30, l).put(-.56, 1.98, 0, .44, .74, .44, 48, l).put(-.82, 2.42, 0, .36, .62, .36, 4, l).put(-.72, 2.88, 0, .32, .6, .32, -26, l).put(-.62, 3.3, 0, .3, .46, .3, 10, l).put(-.8, 3.52, 0, .48, .32, .32, 14, l).put(-1.1, 3.38, 0, .28, .15, .19, 34, "smooth_quartz").put(-1.22, 3.24, 0, .15, .13, .15, 62, "black_concrete").put(-.86, 3.58, 0, .07, .07, .34, 0, "black_concrete");
        w.set(-32, 94, -151, "spruce_stairs[facing=north]").set(-31, 94, -153, "composter[level=6]"); item(-33, 94, -150, "up", "shears", 1); sow(-37, -153, -31, -151, 1, "cornflower*5|blue_orchid*4|azure_bluet*2");
    }
    /** 观景台：东侧墩上的黄铜望远镜对着热气球，西侧墩上摊着画了一半的速写本与咖啡。 */
    static void belvedere() {
        if (SceneKit.fits(g, t, "望远镜", 7, -142, 7, -142, 2, 0, false)) rig(7.5, 94, -141.5, -8).put(0, .03, 0, .5, .06, .5, 0, "waxed_oxidized_cut_copper").put(0, .24, 0, .1, .42, .1, 0, "waxed_copper_block").put(-.08, .55, 0, .78, .2, .2, 9, "waxed_copper_block").put(.45, .634, 0, .3, .27, .27, 9, "waxed_oxidized_copper").put(.27, .605, 0, .07, .25, .25, 9, "gold_block").put(-.44, .493, 0, .07, .25, .25, 9, "gold_block").put(-.6, .468, 0, .26, .11, .11, 9, "polished_blackstone");
        if (SceneKit.fits(g, t, "速写本", -7, -142, -7, -142, 2, 0, false)) { rig(-6.5, 94, -141.5, -78).put(0, .02, 0, .64, .02, .44, 0, "cyan_terracotta").put(-.155, .045, 0, .29, .02, .4, -4, "smooth_quartz").put(.155, .045, 0, .29, .02, .4, 4, "smooth_quartz").put(.155, .06, -.09, .2, .01, .07, 4, "light_blue_terracotta").put(.18, .065, .1, .08, .01, .1, 4, "orange_terracotta").turn(25).put(-.1, .07, .1, .24, .02, .02, 0, "yellow_terracotta"); rig(-6.2, 94, -141.8, 0).put(0, .08, 0, .13, .16, .13, 0, "smooth_quartz").put(0, .16, 0, .1, .01, .1, 0, "brown_terracotta"); }
    }
    /** 换盆角：斜坡下堆着大大小小的陶盆，木桶里是拌好的花土，几盆换好的花先摆在前面。 */
    static void pots() {
        if (!plot("换盆角", -16, -153, -13, -152, 92, 4)) return; Kit.plant(w, -16, 93, -153, 0); w.set(-15, 93, -153, "barrel[facing=up,open=true]").set(-14, 93, -153, "decorated_pot").set(-14, 94, -153, "flower_pot").set(-13, 93, -153, "flower_pot").set(-16, 93, -152, "potted_allium").set(-14, 93, -152, "potted_pink_tulip").set(-13, 93, -152, "potted_flowering_azalea_bush"); item(-15, 94, -153, "up", "iron_shovel", 0);
    }
    /** 玫瑰秋千：灰白木架爬满蔷薇，双人椅上留着靠垫、搭毯和读到一半的书，椅前草皮被脚蹭秃。 */
    static void swing() {
        if (!plot("玫瑰秋千", 14, -156, 22, -151, 92, 6)) return; Pen p = Pen.site(g, 18, 93, -154, "south"); String o = "pale_oak"; for (int a = -3; a <= 3; a += 6) p.fill(a, 0, -1, a, 2, 1, o + "_fence").fill(a, 3, -1, a, 3, 1, o + "_stairs[facing=" + (a < 0 ? "east" : "west") + "]"); p.fill(-2, 3, -1, 2, 3, 1, o + "_slab[type=top]");
        for (int a = -4; a <= 4; a++) for (int b = -2; b <= 2; b++) for (int v = 0; v <= 4; v++) { int e = Math.abs(a), f = Math.abs(b); double q = v == 4 && f < 2 ? a == -3 ? .95 : a == -2 ? .85 : a == 2 ? .6 : a < 0 ? .5 : a == 3 ? .5 : .2 : e == 4 && f < 2 ? a < 0 ? .85 - v * .1 : .7 - v * .2 : f == 2 && e < 4 ? v == 3 ? b > 0 ? a < -1 ? .9 : a == 3 ? .6 : 0 : .5 : v == 2 && a == -3 && b > 0 ? .8 : 0 : 0; if (p.air(a, v, b) && G.rnd(a, v, b, 612) < q) p.set(a, v, b, ROSE); }
        p.set(-3, 0, 0, ROSE).set(3, 0, 0, ROSE).set(3, 0, -1, ROSE).set(0, 2, -1, "waxed_copper_lantern[hanging=true]").fill(-1, -1, 0, 1, -1, 1, "rooted_dirt*2|coarse_dirt").set(0, -1, 2, "stone_bricks").set(1, -1, 3, "mossy_stone_bricks").set(0, -1, 3, "stone_bricks").set(-1, -1, 2, "mossy_stone_bricks"); tall(14, 93, -152, "rose_bush"); tall(15, 93, -152, "peony"); tall(22, 93, -152, "peony"); tall(21, 93, -152, "rose_bush"); sow(14, -156, 22, -152, .4, "pink_petals[flower_amount=2]|white_tulip|pink_tulip|lily_of_the_valley");
        SceneProps r = rig(18.5, 93, -153.5, 0); for (int a = -1; a <= 1; a += 2) r.put(a * 1.06, 1.99, 0, .05, 3.0, .05, 0, "stripped_birch_log").put(a * 1.06, .78, 0, .07, .06, .66, 0, "stripped_cherry_log"); r.put(0, .47, 0, 2.3, .07, .66, 0, "cherry_planks").put(0, .84, -.31, 2.2, .54, .06, 0, "cherry_planks").put(-.74, .7, -.17, .4, .38, .14, 14, "pink_wool").put(.72, .52, .01, .5, .03, .7, 0, "lime_terracotta").put(.72, .34, .36, .5, .38, .03, 0, "lime_terracotta").put(.18, .53, .06, .26, .05, .18, 0, "red_terracotta");
    }
    /** 石桌残局：竹影下的石桌石凳，黑白子落到一半，棋罐敞着盖，竹根下留着一盏灯。 */
    static void weiqi() {
        if (!plot("石桌残局", 43, -152, 47, -150, 92, 5)) return; w.fill(43, 92, -152, 47, 92, -150, "~moss_block*3|andesite|stone_bricks").fill(44, 92, -151, 46, 92, -150, "~mossy_stone_bricks*2|stone_bricks").set(45, 93, -151, "smooth_stone_slab[type=top]").set(43, 93, -151, "lantern"); for (int[] b : new int[][]{{43, 4}, {44, 5}, {46, 3}, {47, 5}}) for (int i = 0; i < b[1]; i++) w.set(b[0], 93 + i, -152, "bamboo[age=1,leaves=" + (i == b[1] - 1 ? "large" : i == b[1] - 2 ? "small" : "none") + "]");
        SceneProps r = rig(45.5, 94, -150.5, 0).put(0, -.74, 0, .4, .52, .4, 0, "stone_bricks").put(0, .05, 0, .72, .1, .72, 0, "bamboo_mosaic"); double[][] s = {{-.21, -.1}, {-.1, .1}, {.12, .12}, {.02, 0}, {.22, -.2}}; for (int i = 0; i < s.length; i++) r.put(s[i][0], .115, s[i][1], .1, .04, .1, 0, i % 2 == 0 ? "black_concrete" : "smooth_quartz"); r.put(-.43, .07, .3, .14, .14, .14, 0, "dark_oak_planks").put(.43, .07, -.3, .14, .14, .14, 0, "dark_oak_planks"); rig(44.35, 93, -150.4, 30).put(0, .24, 0, .56, .48, .56, 0, "polished_andesite"); rig(46.7, 93, -150.2, -12).put(0, .24, 0, .56, .48, .56, 0, "polished_andesite");
    }
    /** 石砌小泉：拱龛里伸出铜嘴，细流落进与地面齐平的浅池；水上漂着木盘，镇着两只柑橘，池边石沿搁着竹勺与铜杯。 */
    static void spring() {
        if (!plot("石砌小泉", 55, -151, 59, -148, 92, 5)) return; Pen p = Pen.site(g, 57, 93, -151, "south");
        for (int a = -2; a <= 2; a += 4) p.fill(a, 0, 0, a, 2, 0, "~stone_bricks*3|mossy_stone_bricks*2").set(a / 2, 2, 0, "stone_brick_stairs[facing=" + (a < 0 ? "west" : "east") + ",half=top]").set(a, 0, 1, "stone_brick_slab").set(a, 0, 2, "mossy_stone_brick_slab").set(a, 3, 0, "stone_brick_slab"); p.fill(-1, 3, 0, 1, 3, 0, "stone_bricks").set(0, 3, 0, "chiseled_stone_bricks").fill(-1, 4, 0, 1, 4, 0, "mossy_stone_brick_slab").fill(-1, -1, -1, 1, 3, -1, "~mossy_cobblestone*3|mossy_stone_bricks*2|moss_block");
        p.fill(-1, -2, 0, 1, -2, 2, "mossy_cobblestone").fill(-1, -1, 0, 1, -1, 2, "water").fill(-2, -1, 3, 2, -1, 3, "~stone_bricks*2|mossy_stone_bricks*2|moss_block").fill(-2, -1, 1, -2, -1, 2, "stone_bricks").fill(2, -1, 1, 2, -1, 2, "stone_bricks").set(-1, 1, 0, "vine[north=true]").set(1, 1, 0, "glow_lichen[north=true]").set(-2, 1, 1, "potted_fern"); tall(55, 93, -147, "large_fern");
        SceneProps r = lit(rig(57.5, 92, -149.5, 0), 0, 1.75, -.72, .11, 1.7, .09, 0, "light_blue_stained_glass").put(0, 2.62, -1.1, .16, .16, .8, 0, "waxed_copper_block").put(-.6, .93, .35, .74, .05, .46, 0, "bamboo_mosaic").put(1.85, 1.58, -.1, .14, .17, .14, 0, "waxed_copper_block"); rig(56.72, 93.04, -149.17, 20).put(0, 0, 0, .19, .19, .19, 0, "orange_concrete_powder"); rig(56.98, 93.04, -149.08, 55).put(0, 0, 0, .19, .19, .19, 0, "orange_concrete_powder"); r.turn(-62).put(-.02, 1.53, 1.9, .7, .04, .04, 0, "stripped_bamboo_block").put(.38, 1.56, 1.9, .16, .12, .16, 0, "stripped_bamboo_block");
    }
    /** 孔雀树雕：蓝颈孔雀迎着小径开屏，扇形的屏用绿叶修成，嵌着两圈翎眼。 */
    static void peacock() {
        if (!plot("孔雀树雕", 95, -124, 97, -118, 88, 6)) return; Pen p = Pen.site(g, 97, 89, -121, "west"); String e = "lapis_block";
        for (int a = -3; a <= 3; a++) for (int v = 0; v <= 3; v++) { double d = Math.hypot(a, v); int b = Math.abs(a) / 3; if (d > 3.2) continue; if (b > 0) p.set(a, v, 0, "azalea_leaves"); p.set(a, v, b, d < 2.3 ? "azalea_leaves" : "flowering_azalea_leaves"); if (d > 1.9) Txt.frame(p, a, v, b + 1, "south", "{id:\"minecraft:ender_eye\",count:1}", true); }
        rig(96.1, 88.72, -120.5, -90).put(0, .82, -.05, .7, .66, .66, 0, "cyan_wool").put(0, .86, 0, .62, .62, .66, 45, e).put(0, 1.42, .1, .28, .7, .3, 0, e).put(0, 1.86, .15, .32, .28, .36, 0, e).put(0, 1.89, .16, .33, .06, .36, 0, "smooth_quartz").put(0, 1.8, .39, .1, .08, .16, 0, "honeycomb_block").put(0, 2.14, .1, .22, .22, .03, 45, "light_blue_wool");
        sow(95, -124, 96, -118, .7, "pink_tulip|white_tulip|azure_bluet*3|pink_petals[flower_amount=3]*2");
    }

    /** 墙头双猫：橘猫端坐在石柱上看路，花猫蜷在旁边矮墙上打盹。 */
    static void cats() {
        if (SceneKit.fits(g, t, "坐猫", 69, -138, 69, -138, 0, 0, false) && g.air(69, 94, -138)) rig(69.5, 93.5, -137.5, 135).cat("orange_wool", "orange_terracotta", "white_wool"); if (SceneKit.fits(g, t, "睡猫", 68, -138, 68, -138, 0, 0, false) && g.air(68, 93, -138)) rig(68.45, 92.875, -137.52, 180).nap("white_wool", "brown_wool", "smooth_quartz");
    }

    // ---------- 主楼后院 ----------
    /** 花钟日晷：石柱托着铜晷盘，外圈十二格各种一样时花；其中一格刚挖开，小铲和等着补种的盆花还搁在旁边。 */
    static void sundial() {
        if (!plot("花钟日晷", 63, -119, 69, -113, 82, 5)) return; Pen p = new Pen(g, 66, 82, -116); p.fill(-1, 0, -1, 1, 0, 1, "~smooth_sandstone*3|cut_sandstone").set(0, 1, 0, "chiseled_quartz_block"); String[] f = {"dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", null, "orange_tulip", "white_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley"};
        for (int i = 0; i < 12; i++) { int q = i / 3, m = i % 3 - 1, x = q == 0 ? m : q == 1 ? 2 : q == 2 ? -m : -2, z = q == 0 ? -2 : q == 1 ? m : q == 2 ? 2 : -m; p.set(x, 0, z, "rooted_dirt"); if (f[i] != null) p.set(x, 1, z, f[i]); } for (int a = -2; a <= 2; a += 4) for (int b = -2; b <= 2; b += 4) p.set(a, 1, b, "sandstone_slab"); p.set(3, 1, 2, "potted_pink_tulip"); item(69, 83, -115, "up", "iron_shovel", 2);
        SceneProps r = rig(66.5, 84, -115.5, 90).put(0, .03, 0, .84, .06, .84, 0, "waxed_copper_block").put(.02, .3, 0, .82, .05, .05, 38, "gold_block").put(.3, .28, 0, .05, .5, .05, 0, "gold_block"); r.turn(45).put(0, .025, 0, .84, .06, .84, 0, "waxed_copper_block"); r.turn(-38).put(-.02, .065, .0, .6, .01, .05, 0, "gray_terracotta");
    }
    /** 花艺台：白木花架上倒挂着花束，台面摊着刚剪的花枝、剪刀和丝带卷。 */
    static void florist() {
        if (!plot("花艺台", 79, -123, 83, -121, 84, 5)) return; String o = "pale_oak";
        for (int x = 79; x <= 83; x += 4) w.fill(x, 85, -123, x, 87, -123, o + "_fence"); w.fill(79, 88, -123, 83, 88, -123, o + "_slab").fill(80, 86, -123, 82, 87, -123, o + "_trapdoor[facing=south,open=true]").fill(80, 85, -121, 82, 85, -121, o + "_trapdoor[facing=south,half=top]"); String[] h = {"allium", "pink_tulip", "lilac", "peony", "cornflower", "rose_bush"}; for (int i = 0; i < 6; i++) item(80 + i % 3, 87 - i / 3, -122, "south", h[i], 4);
        item(80, 86, -121, "up", "pink_tulip", 1); item(81, 86, -121, "up", "peony", 7); item(82, 86, -121, "up", "shears", 2); w.set(79, 85, -121, "potted_flowering_azalea_bush").set(83, 85, -121, "potted_pink_tulip"); rig(81.5, 85, -120.5, 0).put(-1.4, .4, 0, .09, .8, .7, 0, "stripped_pale_oak_log").put(1.4, .4, 0, .09, .8, .7, 0, "stripped_pale_oak_log").put(1.3, 1.07, .3, .14, .14, .1, 0, "pink_wool").put(1.12, 1.06, .34, .12, .12, .1, 0, "light_blue_wool");
    }
    /** 站旁单车：赶火车的人把带花篮的单车停在站台西侧草地上，野餐篮就搁在车边。 */
    static void parked() {
        if (!plot("站旁单车", 19, -125, 23, -124, 82, 3)) return; sow(19, -125, 23, -125, .8, "red_tulip|cornflower|azure_bluet*2"); rig(21.2, 83, -123.75, 4).bike("cherry_planks", true);
        rig(19.7, 83, -123.6, -18).put(0, .14, 0, .5, .28, .34, 0, "bamboo_mosaic").put(.04, .285, 0, .4, .03, .36, 0, "white_wool").put(-.13, .38, -.04, .1, .34, .1, 16, "green_terracotta");
    }

    // ---------- 瀑布、温室与林荫路 ----------
    /** 瀑布相框：白木细框，四角铜绿包边，左柱攀着粉花与藤叶，框脚各摆一盆花，旁边搁一盏提灯；两人并肩站进去，背后正好是整道瀑布。 */
    static void vista() {
        for (int x = -119; x <= -108; x++) for (int z = -142; z <= -124; z++) g.mark(x, z, G.KEEP); if (!plot("瀑布相框", -117, -129, -112, -126, 90, 5)) return; String o = "stripped_pale_oak_wood"; SceneProps r = rig(-114.5, 91, -127.5, 0).put(0, 3.4, 0, 4.8, .17, .15, 0, o).put(0, .1, 0, 4.8, .17, .15, 0, o);
        for (int i = -1; i <= 1; i += 2) r.put(i * 2.31, 1.75, 0, .17, 3.2, .15, 0, o).put(i * 2.31, .1, 0, .34, .34, .19, 0, "waxed_oxidized_copper").put(i * 2.31, 3.4, 0, .34, .34, .19, 0, "waxed_oxidized_copper");
        r.put(-2.36, .72, .02, .5, .56, .46, 12, "azalea_leaves").put(-2.22, 1.5, 0, .4, .6, .42, -14, "flowering_azalea_leaves").put(-2.4, 2.3, .02, .44, .62, .42, 16, "azalea_leaves").put(-2.24, 3.12, .02, .64, .6, .5, -12, "flowering_azalea_leaves").put(-1.56, 3.42, .03, .74, .38, .4, 7, "cherry_leaves");
        w.set(-117, 91, -127, "potted_flowering_azalea_bush").set(-113, 91, -127, "potted_pink_tulip").set(-112, 91, -127, "lantern").fill(-116, 90, -127, -114, 90, -126, "~mossy_cobblestone|stone_bricks|andesite*2").fill(-116, 90, -125, -115, 90, -125, "~stone_brick_slab|andesite_slab"); sow(-117, -129, -112, -126, .45, "azure_bluet|pink_petals[flower_amount=3]*2");
    }
    /** 石鸟浴盆：下潭的路边，细石柱托着一只浅圆盘，盘里盛着清水，沿上落了一只知更鸟，脚边还留着一把鸟食。 */
    static void birdbath() {
        if (!plot("石鸟浴盆", -115, -142, -114, -141, 85, 3)) return; SceneProps r = rig(-114, 86, -140.95, -50); r.disc(.06, .34, .12, "stone_bricks").put(0, .5, 0, .19, .8, .19, 0, "stone"); r.disc(.93, .52, .14, "smooth_stone").disc(.995, .42, .03, "packed_ice"); w.set(-115, 86, -142, "fern"); item(-115, 86, -141, "up", "wheat_seeds", 1);
        rig(-113.83, 87, -140.6, -45).put(0, .1, 0, .22, .14, .14, 12, "brown_wool").put(.08, .1, 0, .12, .13, .15, 12, "orange_wool").put(.11, .21, 0, .12, .11, .12, 0, "brown_wool").put(.19, .2, 0, .06, .03, .03, 0, "honeycomb_block").put(-.16, .13, 0, .14, .03, .08, 18, "brown_wool");
    }
    /** 温室外的育苗角：木台上排着盆苗，阳畦掀着一扇玻璃盖，台边搁着刚拆开的种子。 */
    static void seedlings() {
        if (!plot("育苗角", -122, -81, -120, -78, 84, 4)) return; w.set(-120, 85, -81, "spruce_stairs[facing=north,half=top]").set(-120, 85, -80, "spruce_slab[type=top]").set(-120, 85, -79, "spruce_stairs[facing=south,half=top]").set(-120, 86, -81, "potted_fern").set(-120, 86, -80, "potted_blue_orchid").set(-121, 85, -81, "flower_pot").set(-121, 85, -80, "potted_azalea_bush").set(-122, 85, -81, "potted_oak_sapling"); item(-120, 86, -79, "up", "wheat_seeds", 0);
        w.fill(-122, 84, -78, -121, 84, -78, "farmland[moisture=7]").set(-122, 85, -78, "beetroots[age=2]").set(-121, 85, -78, "torchflower_crop[age=1]"); SceneProps r = rig(-121, 85, -77.5, 180); r.put(0, .16, .48, 2.0, .32, .06, 0, "stripped_oak_log").put(0, .28, -.46, 2.0, .56, .06, 0, "stripped_oak_log"); r.turn(90).put(0, .43, -.5, 1.04, .03, .96, 14, "glass").put(-.12, .72, .5, 1.04, .03, .96, 50, "glass");
    }
    /** 林间喂鸟屋：路旁木柱上的铜顶小鸟屋，檐下停着一只蓝鸟。 */
    static void feeder() {
        if (!plot("喂鸟屋", -143, -62, -142, -61, 82, 4)) return; w.fill(-143, 83, -62, -143, 84, -62, "spruce_fence"); sow(-143, -62, -142, -61, .8, "fern|lily_of_the_valley*2");
        rig(-142.5, 85, -61.5, 90).put(0, .04, .06, .7, .06, .66, 0, "stripped_spruce_log").put(0, .32, 0, .42, .5, .42, 0, "stripped_birch_log").put(0, .36, .215, .13, .13, .02, 0, "black_concrete").put(-.17, .66, .02, .46, .06, .62, 36, "waxed_oxidized_copper").put(.17, .66, .02, .46, .06, .62, -36, "waxed_oxidized_copper").put(.26, .15, .24, .2, .13, .12, 14, "light_blue_wool").put(.36, .24, .24, .11, .1, .1, 0, "light_blue_wool").put(.43, .23, .24, .05, .03, .03, 0, "orange_terracotta");
    }

    // ---------- 山丘盘道 ----------
    /** 无人柑橘摊：橙白条篷下摆着一筐新摘的橘子，架上是几罐蜜，投币罐搁在台角；有一只橘子滚到了台面上。 */
    static void stall() {
        if (!plot("柑橘小摊", 142, -78, 144, -76, 87, 5)) return; Pen p = Pen.site(g, 143, 88, -77, "south"); for (int a = -1; a <= 1; a++) { String c = a == 0 ? "white" : "orange"; p.set(a, 0, 0, a == 0 ? "birch_slab[type=top]" : "barrel[facing=south]").set(a, 3, -1, c + "_wool_slab[type=top]").set(a, 3, 0, c + "_wool_slab[type=bottom]").set(a, 2, 1, c + "_wool_slab[type=top]"); if (a != 0) p.fill(a, 0, -1, a, 2, -1, "birch_fence"); } p.set(0, 2, 0, "lantern[hanging=true]"); Txt.shelf(p, 0, 1, -1, "south", "birch", "honey_bottle", "glow_berries", "honey_bottle");
        rig(143.5, 89, -76.5, 0).put(-.9, .07, .02, .72, .14, .5, 0, "bamboo_mosaic").put(.98, .13, .1, .22, .26, .22, 0, "glass").put(.98, .06, .1, .17, .1, .17, 0, "gold_block"); double[][] o = {{142.38, .19, -76.37, 12}, {142.61, .19, -76.36, 50}, {142.84, .19, -76.38, 28}, {142.48, .19, -76.6, 38}, {142.74, .19, -76.61, 5}, {143.32, .095, -76.3, 33}}; for (double[] v : o) rig(v[0], 89 + v[1], v[2], v[3]).put(0, 0, 0, .19, .19, .19, 0, "orange_concrete_powder");
    }
    /** 登山饮水处：石墙上嵌着一小块蓝白花砖，弯颈铜龙头往石槽里滴着山泉，铜杯挂在旁边的钩上；有人把提灯、背包和登山杖搁在两侧。 */
    static void trough() {
        if (!plot("山泉饮水处", 173, -74, 177, -71, 92, 4)) return; w.fill(174, 93, -74, 176, 93, -74, "~stone_bricks*3|mossy_stone_bricks*2").set(174, 94, -74, "stone_brick_stairs[facing=east]").set(175, 94, -74, "stone_bricks").set(176, 94, -74, "stone_brick_stairs[facing=west]").set(175, 95, -74, "stone_brick_slab").fill(174, 92, -73, 176, 92, -72, "~mossy_stone_bricks*2|stone_bricks*2").fill(174, 92, -71, 176, 92, -71, "~stone_brick_stairs[facing=north]*2|mossy_stone_brick_stairs[facing=north]").set(173, 93, -74, "fern").set(173, 93, -72, "lantern"); tall(177, 93, -74, "large_fern"); String c = "waxed_copper_block";
        rig(175.5, 93, -72.6, 0).put(0, 1.52, -.39, .58, .58, .03, 0, "smooth_quartz").put(0, 1.52, -.38, .48, .48, .04, 0, "light_blue_glazed_terracotta").put(0, 1.04, -.2, .09, .09, .44, 0, c).put(0, .96, .0, .09, .25, .09, 0, c).put(0, .83, 0, .13, .05, .13, 0, "waxed_cut_copper").put(0, 1.12, -.22, .24, .04, .04, 0, c).put(0, .6, 0, .05, .42, .05, 0, "light_blue_stained_glass").put(0, .2, 0, 1.9, .4, .7, 0, "polished_andesite").put(0, .395, 0, 1.68, .03, .48, 0, "packed_ice").put(.72, 1.33, -.34, .03, .03, .14, 0, "polished_blackstone").put(.72, 1.2, -.3, .14, .18, .14, 0, c);
        rig(177.2, 93, -72.5, 14).put(0, .3, 0, .46, .56, .28, 0, "orange_terracotta").put(0, .66, 0, .56, .17, .18, 0, "white_wool").put(-.4, .62, -.05, .04, 1.3, .04, -14, "stripped_spruce_log");
    }
    /** 石堆路标：过路的登山客一人添一块，垒成一大一小两座石堆，旁边插着系了橙巾的木杖。 */
    static void cairn() {
        if (!plot("石堆路标", 193, -81, 196, -78, 96, 4)) return; double[][] a = {{1.5, .46, 0}, {1.18, .42, 35}, {.9, .36, 12}, {.62, .3, 50}, {.36, .24, 20}}; String[] m = {"stone", "diorite", "andesite", "calcite", "granite"}; double y = 97; for (int i = 0; i < 5; i++) { rig(194.7 + i % 2 * .07, y, -79.3 - i % 3 * .05, a[i][2]).put(0, a[i][1] / 2, 0, a[i][0], a[i][1], a[i][0] * .86, i % 3 - 1, m[i]); y += a[i][1] - .01; }
        for (int i = 0; i < 2; i++) rig(193.4, 97 + i * .2, -77.6, i * 40).put(0, .11, 0, .6 - i * .22, .22 - i * .02, .52 - i * .18, 0, m[i * 2 + 1]); rig(195.9, 97, -78.0, -80).put(0, .9, 0, .05, 1.8, .05, 5, "stripped_spruce_log").put(.17, 1.52, 0, .44, .26, .03, -12, "orange_wool"); w.set(196, 97, -81, "fern").set(193, 97, -81, "fern");
    }
    /** 避雨小亭：弯道内侧的木柱石亭，坐在长凳上能望见城镇和海；西侧矮墙边靠着一把还在滴水的伞，凳上留着保温壶。 */
    static void pavilion() {
        for (int i = 1; i <= 10; i++) for (int x = 173 - 3 - i; x <= 175 + i / 3; x++) if ((g.occ(x, -84 + i) & SceneKit.BUSY) == 0) g.mark(x, -84 + i, G.KEEP); if (!plot("避雨小亭", 171, -88, 175, -85, 99, 6)) return;
        w.fill(171, 99, -88, 175, 99, -85, "~stone_bricks*3|mossy_stone_bricks*2|andesite"); for (int x = 171; x <= 175; x += 4) for (int z = -88; z <= -85; z += 3) w.set(x, 100, z, "mossy_cobblestone").fill(x, 101, z, x, 102, z, "spruce_fence"); Kit.lowHip(w, 171, -88, 175, -85, 103, new Kit.Tile("spruce*3|dark_oak"), 1); w.fill(172, 100, -88, 174, 100, -88, "mossy_cobblestone_wall").fill(171, 100, -87, 171, 100, -86, "mossy_cobblestone_wall").fill(172, 100, -85, 174, 100, -85, "spruce_fence"); Kit.bench(w, 172, 100, -87, 3, "south", "spruce"); w.set(173, 102, -86, "lantern[hanging=true]");
        rig(172.0, 100, -85.55, 0).put(-.01, .66, 0, .14, .74, .14, 9, "orange_wool").put(0, .58, 0, .035, 1.16, .035, 9, "stripped_spruce_log").put(.12, .01, 0, .5, .015, .4, 0, "light_blue_stained_glass"); rig(172.6, 100.5, -86.4, 0).put(0, .15, 0, .13, .3, .13, 0, "waxed_oxidized_copper").put(0, .33, 0, .11, .07, .11, 0, "smooth_quartz").put(.24, .06, .04, .11, .12, .11, 0, "smooth_quartz");
    }
    /** 林边蜂箱：三只铜顶蜂箱立在野花里，石墩上放着熏烟壶和一罐新蜜。 */
    static void hives() {
        if (!plot("林边蜂箱", 165, -106, 168, -103, 104, 4)) return; int[][] h = {{167, -106, 1}, {168, -104, 2}, {166, -103, 1}}; String[] lid = {"waxed_oxidized_cut_copper", "waxed_cut_copper", "smooth_quartz"}; for (int i = 0; i < 3; i++) w.set(h[i][0], 105, h[i][1], h[i][2] > 1 ? "stripped_birch_wood" : "beehive[facing=west,honey_level=5]").set(h[i][0], 105 + h[i][2] - 1, h[i][1], "beehive[facing=west,honey_level=5]").set(h[i][0], 105 + h[i][2], h[i][1], lid[i] + "_slab"); w.set(165, 105, -105, "stripped_spruce_log");
        rig(165.5, 106, -104.5, -60).put(-.14, .14, 0, .2, .28, .2, 0, "light_gray_concrete").put(-.02, .3, 0, .16, .08, .1, 35, "light_gray_concrete").put(-.29, .16, 0, .08, .24, .2, 8, "brown_terracotta").put(.24, .12, .1, .19, .24, .19, 0, "honey_block").put(.24, .26, .1, .2, .05, .2, 0, "waxed_copper_block"); sow(165, -106, 168, -103, 1, "allium*2|dandelion*2|cornflower*2|oxeye_daisy*2|golden_dandelion");
    }
    /** 蝴蝶标本箱：林边树桩上摊开一只旅行标本箱，白绒布上别着几只蝴蝶，捕虫网还靠在桩边。 */
    static void butterflies() {
        if (!plot("蝴蝶标本箱", 178, -138, 179, -137, 111, 4)) return; w.set(178, 112, -137, "stripped_dark_oak_log").set(178, 112, -138, "fern").set(179, 112, -138, "lily_of_the_valley"); String o = "stripped_spruce_wood"; SceneProps r = rig(178.5, 113, -136.5, 10).put(0, .06, .13, .88, .12, .5, 0, o).put(0, .4, -.14, .88, .66, .06, 0, o).put(0, .4, -.105, .78, .56, .02, 0, "white_wool");
        double[][] at = {{-.22, .5}, {.18, .46}, {-.02, .26}}; String[] c = {"orange_wool", "light_blue_wool", "yellow_wool"}; for (int i = 0; i < 3; i++) r.put(at[i][0] - .065, at[i][1] + .02, -.09, .11, .17, .012, 28, c[i]).put(at[i][0] + .065, at[i][1] + .02, -.09, .11, .17, .012, -28, c[i]).put(at[i][0], at[i][1], -.085, .022, .16, .016, 0, "black_concrete");
        r.put(.78, -.28, .1, .04, 1.5, .04, -16, "stripped_birch_wood").put(.985, .47, .1, .28, .42, .28, -16, "cobweb");
    }

    // ---------- 热气球起点与终点 ----------
    /** 地勤角：拖车上捆着叠好的备用气囊，旁边立着燃气罐，沙袋随手码在轮边，脚下搁着一盏提灯。 */
    static void crew() {
        if (!plot("地勤角", 200, -124, 203, -121, 112, 4)) return; w.set(200, 113, -121, "lantern"); SceneProps r = rig(201.6, 113, -122.6, -40); r.put(0, .42, 0, 1.7, .09, .95, 0, "spruce_planks").wheel(-.1, .25, .5, .25, .06, .06, "dark_oak_planks", "stripped_oak_wood", "waxed_copper_block").put(0, .57, 0, 1.4, .2, .84, 0, "white_wool").put(.03, .75, 0, 1.3, .17, .78, 0, "orange_wool").put(-.02, .91, 0, 1.2, .15, .72, 0, "cyan_wool").put(.3, .72, 0, .09, .57, .88, 0, "brown_terracotta").put(1.0, .74, 0, .06, .84, .62, -22, "stripped_spruce_log");
        r.put(-1.3, .4, -.5, .34, .8, .34, 0, "smooth_quartz").put(-1.3, .86, -.5, .16, .13, .16, 0, "waxed_copper_block").put(-1.25, .13, .35, .56, .26, .4, 0, "packed_mud").put(-1.2, .37, .35, .5, .24, .36, 6, "packed_mud");
    }
    /** 候机藤椅：两把竹编椅对着山下的海，毛毯搭在椅背，矮几上是柠檬水和小望远镜。 */
    static void lounge() {
        if (!plot("候机藤椅", 179, -108, 183, -106, 112, 3)) return; w.set(180, 113, -107, "bamboo_mosaic_stairs[facing=north]").set(182, 113, -107, "bamboo_mosaic_stairs[facing=north]"); for (int x = 179; x <= 183; x++) w.set(x, 113, -106, (x % 2 == 0 ? "white" : "orange") + "_carpet");
        SceneProps r = rig(181.5, 113, -106.5, 0).put(0, .42, 0, .1, .84, .1, 0, "stripped_bamboo_block"); r.disc(.86, .42, .06, "stripped_pale_oak_wood").put(-.2, 1.04, -.08, .17, .28, .17, 0, "yellow_stained_glass").put(-.2, .98, -.08, .13, .16, .13, 0, "ochre_froglight").put(.03, .96, .2, .09, .14, .09, 0, "ochre_froglight").put(.24, .94, -.06, .16, .09, .2, 0, "black_concrete").put(-1.0, .8, .03, .84, .5, .05, 0, "orange_wool").put(-1.0, 1.025, -.25, .84, .05, .58, 0, "orange_wool").put(-1.0, .82, -.53, .84, .42, .05, 0, "orange_wool").put(1.05, .54, .22, .7, .07, .46, 0, "cyan_wool");
    }
    /** 落地合影：竹编备用吊篮撑起彩色小篷，供刚落地的客人站进去拍照；旁边小圆桌上冰着庆祝用的香槟，两只高脚杯已经斟好。 */
    static void landing() {
        if (!plot("落地合影", -196, 137, -191, 141, 88, 6)) return; Pen p = Pen.site(g, -192, 89, 139, "west"); p.ring(-1, 0, -1, 1, 1, "bamboo_mosaic").set(0, 0, 1, "air"); for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) p.fill(a, 1, b, a, 2, b, "bamboo_fence"); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) p.set(a, 3, b, (a * b != 0 ? "orange" : a == 0 && b == 0 ? "cyan" : "white") + "_wool_slab[type=" + (a == 0 && b == 0 ? "top" : "bottom") + "]"); p.set(0, 4, 0, "cyan_wool_slab").set(0, 2, 0, "lantern[hanging=true]");
        rig(-194.5, 89, 140.5, 0).disc(.03, .27, .06, "smooth_quartz").put(0, .48, 0, .08, .9, .08, 0, "gold_block").disc(.94, .47, .06, "smooth_quartz"); rig(-194.62, 89.97, 140.36, 0).disc(.11, .115, .22, "waxed_oxidized_copper").put(.03, .3, 0, .085, .3, .085, -14, "green_terracotta").put(.085, .5, 0, .05, .14, .05, -14, "gold_block");
        for (double[] v : new double[][]{{-194.3, 140.6}, {-194.52, 140.78}}) rig(v[0], 89.97, v[1], 0).put(0, .005, 0, .09, .01, .09, 0, "smooth_quartz").put(0, .06, 0, .016, .11, .016, 0, "smooth_quartz").put(0, .2, 0, .065, .18, .065, 0, "ochre_froglight"); for (int i = -1; i <= 1; i += 2) rig(-193.05, 89, 139.5 + i * 1.1, -90).put(0, .62, .03, .26, .34, .16, 0, "packed_mud");
    }
}
