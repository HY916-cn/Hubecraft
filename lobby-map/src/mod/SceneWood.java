package mod;

import lobby.*;

/** 森林营地与林谷的小景：沿林荫河谷路、营地路与西岸南路，每隔二三十格一处。大件用真实方块，小件用方块展示实体（标签 lobby_scene）。 */
public final class SceneWood {
    final G g; final Terrain t; final Pen w;
    private SceneWood(G g, Terrain t) { this.g = g; this.t = t; w = new Pen(g, 0, 0, 0); }

    public static void build(G g, Terrain t) {
        SceneWood s = new SceneWood(g, t); s.village(); s.deer(); s.spring(); s.hives(); s.hikers(); s.mushrooms(); s.fox(); s.story(); s.treehouse(); s.stars(); s.fletcher(); s.carver(); s.woodpile(); s.cart(); s.glazes(); s.kite(); s.angler(); s.swing(); s.books(); s.ring(); s.feeder();
    }

    /** 树木花草种完之后执行：营地路下段的挡墙。 */
    public static void after(G g, Terrain t) { new SceneWood(g, t).bank(); }

    // ---------- 公用 ----------
    /** 小件的坐标架：原点 (x,y,z)，a 沿 yaw 所指方向（0 东、90 北、180 西、270 南），u 向上，s 向右手侧；roll 为正时前端抬起。 */
    record Rig(G g, double x, double y, double z, double yaw) {
        Rig put(double a, double u, double s, double w, double h, double d, double roll, String id) { return add(a, u, s, w, h, d, roll, id, "view_range:0.7f,"); }
        /** 自发光的小件：亮着的小窗。 */
        Rig lit(double a, double u, double s, double w, double h, double d, String id) { return add(a, u, s, w, h, d, 0, id, "brightness:{sky:15,block:15},"); }
        private Rig add(double a, double u, double s, double w, double h, double d, double roll, String id, String more) { double r = Math.toRadians(yaw), c = Math.cos(r), n = Math.sin(r); Txt.block(g, "lobby_scene", x + a * c + s * n, y + u, z - a * n + s * c, w, h, d, yaw, roll, id, more); return this; }
        Rig turn(double by) { return new Rig(g, x, y, z, yaw + by); }
    }
    Rig rig(double x, double y, double z, double yaw) { return new Rig(g, x, y, z, yaw); }
    /** 立面内自 (s0,u0) 斜到 (s1,u1) 的一片板，宽 h、厚 d：帆布、撑杆、鹿颈与鹿腿都用它。 */
    static SceneProps lean(SceneProps p, double s0, double u0, double s1, double u1, double out, double h, double d, String b) { return p.put((s0 + s1) / 2, (u0 + u1) / 2, out, Math.hypot(s1 - s0, u1 - u0), h, d, Math.toDegrees(Math.atan2(u1 - u0, s1 - s0)), b); }
    /** 选位、除去原有花草、整平到 y 并登记占地，外圈 m 格不长树木高草；返回能否摆放。 */
    boolean site(String name, int x0, int z0, int x1, int z1, int h, int y, int m) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int k = 2; k > 0; k--) if (g.get(x, SceneKit.ground(g, x, z) + k, z).getBlock() instanceof net.minecraft.world.level.block.VegetationBlock) g.set(x, SceneKit.ground(g, x, z) + k, z, G.AIR);
        if (!SceneKit.fits(g, t, name, x0, z0, x1, z1, h, 3, false)) return false; new WildLand(g, t, x0 - 6, z0 - 6, x1 + 6, z1 + 6).level(WildLand.rect(x0, z0, x1, z1, 1.6), y, .8, .8).apply(); SceneKit.claim(g, x0, z0, x1, z1, m); return true;
    }
    /** 物件上方第一格空气的 y。 */
    int top(int x, int z) { return SceneKit.ground(g, x, z) + 1; }
    /** 在草地与苔藓的空格上按密度撒低矮花草。 */
    void sow(int x0, int z0, int x1, int z1, double dens, String plants) { Mix m = Mix.of(plants); for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { int y = top(x, z); if ((g.occ(x, z) & (G.ROAD | G.RAIL | G.WATER)) == 0 && G.rnd(x, 3, z, 7301) < dens && g.air(x, y, z) && G.name(g.get(x, y - 1, z)).matches("grass_block|moss_block")) g.set(x, y, z, m.at(x, y, z)); } }
    /** 小景朝路的一侧留成矮草坡，不让高草与树干挡住视线。 */
    void glade(int x0, int z0, int x1, int z1, double dens) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if ((g.occ(x, z) & SceneKit.BUSY) == 0) w.mark(x, z, G.KEEP); sow(x0, z0, x1, z1, dens, "short_grass*5|fern|leaf_litter[segment_amount=2]|wildflowers[flower_amount=2]"); }
    /** 就地换一格地面。 */
    void soil(String s, int... xz) { for (int i = 0; i < xz.length; i += 2) { int y = top(xz[i], xz[i + 1]) - 1; g.set(xz[i], y, xz[i + 1], Mix.of(s).at(xz[i], y, xz[i + 1])); } }
    /** 藏灯：地里埋一块磷光，上面盖苔藓毯，夜里只见草地微亮。 */
    void glow(int x, int z) { int y = top(x, z); w.set(x, y - 1, z, "ochre_froglight").set(x, y, z, "moss_carpet"); }
    /** 平放在台面或地上的一件物品。 */
    void item(int x, int y, int z, String id) { Txt.frame(w, x, y, z, "up", "{id:\"minecraft:" + id + "\",count:1}", true); }

    // ---------- 林荫河谷路 ----------
    /** 树根小人国：老橡树根上开着小门，旁边一高一矮两座蘑菇屋，窗里亮着灯，小路接到各家门口；草里落着一只看小人用的望远镜。 */
    void village() {
        if (!site("树根小人国", -109, -9, -104, -3, 5, 79, 2)) return; int y = 80; Flora.oak(g, -105, 79, -7, 1.3); w.fill(-106, y, -7, -106, y + 1, -7, "oak_wood"); w.set(-105, y, -6, "oak_wood"); w.set(-106, y, -8, "oak_wood"); w.set(-105, y + 1, -6, "moss_carpet"); w.set(-106, y + 1, -8, "moss_carpet");
        soil("~moss_block*4|grass_block*3|podzol", -109, -9, -108, -9, -107, -9, -106, -9, -107, -8, -108, -8, -109, -8, -104, -5, -105, -5, -106, -4, -105, -4, -106, -3, -107, -3, -105, -3, -109, -3, -104, -4, -106, -5, -109, -4, -110, -8); soil("~packed_mud*3|rooted_dirt", -107, -7, -108, -7, -108, -6, -109, -6, -109, -7, -108, -5, -109, -5, -110, -5);
        rig(-106.03, y, -6.5, 180).put(0, .34, 0, .06, .66, .42, 0, "spruce_planks").put(.03, .36, .13, .05, .06, .06, 0, "gold_block").lit(0, 1.25, 0, .05, .26, .26, "ochre_froglight");
        w.set(-107, y, -4, "mushroom_stem"); rig(-106.5, y, -3.5, 180).put(0, 1.2, 0, 1.75, .42, 1.75, 0, "red_mushroom_block").put(0, 1.55, 0, 1.2, .3, 1.2, 0, "red_mushroom_block").put(.52, .3, .16, .05, .58, .34, 0, "dark_oak_planks").lit(.52, .52, -.24, .05, .22, .22, "ochre_froglight").put(-.35, 1.85, .3, .16, .4, .16, 0, "bricks");
        rig(-107.4, y, -8.3, 215).put(0, .34, 0, .66, .68, .66, 0, "mushroom_stem").put(0, .8, 0, 1.2, .28, 1.2, 0, "brown_mushroom_block").put(0, 1.02, 0, .76, .18, .76, 0, "brown_mushroom_block").put(.34, .22, .1, .04, .42, .24, 0, "dark_oak_planks").lit(.34, .42, -.17, .04, .16, .16, "ochre_froglight");
        w.set(-109, y, -4, "candle[candles=1,lit=true]"); w.set(-109, y, -8, "candle[candles=1,lit=true]"); w.set(-105, y, -4, "red_mushroom"); w.set(-106, y, -9, "brown_mushroom"); w.set(-104, y, -4, "fern"); item(-111, y, -6, "spyglass"); glow(-107, -6);
        sow(-113, -11, -102, -1, .3, "short_grass*3|fern|moss_carpet*3|leaf_litter[segment_amount=3]*2|wildflowers[flower_amount=2]");
    }
    /** 木雕母鹿与小鹿：母鹿弯下脖子去碰卧在草里的小鹿，肩背上一排浅斑，短尾翘着；背后是河谷，有人在旁边留了苹果和胡萝卜。 */
    void deer() {
        if (!site("木雕母鹿", -122, -20, -118, -16, 4, 80, 2)) return; int y = 81; String b = "stripped_oak_wood", d = "stripped_spruce_wood", c = "stripped_pale_oak_wood", k = "black_terracotta";
        SceneProps p = new SceneProps(g, -119.6, y, -18.9, -90).put(.3, .8, 0, .44, .44, .34, -3, b).put(-.06, .84, 0, .5, .34, .3, 0, b).put(-.42, .83, 0, .42, .44, .33, 4, b); lean(p, .34, .86, .66, 1.1, 0, .25, .2, b); lean(p, .58, 1.04, .86, 1.26, 0, .17, .15, b); lean(p, -.6, .97, -.7, 1.13, 0, .08, .1, b); lean(p, -.64, .95, -.74, 1.1, 0, .03, .08, c);
        p.put(.93, 1.22, 0, .28, .18, .17, -35, b).put(1.11, 1.085, 0, .2, .11, .11, -35, b).put(1.2, 1.02, 0, .05, .08, .09, -35, k).put(.955, 1.245, 0, .045, .05, .184, -35, k); ears(p.shift(.84, 1.3, 0, 90), .07, 1, b, c);
        for (double[] l : new double[][]{{.36, .4, .39, .14, .105}, {.3, .28, .22, .14, -.105}, {-.42, -.53, -.46, .18, .112}, {-.4, -.47, -.38, .18, -.112}}) { lean(p, l[0], .74, l[1], .38, l[4], l[3], .12, b); lean(p, l[1], .4, l[2], 0, l[4], .075, .07, d); }
        for (int i = 0; i < 5; i++) p.put(.34 - i * .2, .95 - i % 2 * .035, 0, .05, .05, i == 2 ? .312 : .352, 0, c);
        p = new SceneProps(g, -119.7, y, -16.9, 90).put(.17, .21, 0, .26, .29, .25, 0, b).put(-.04, .19, 0, .26, .25, .27, 0, b).put(-.26, .2, 0, .28, .29, .26, 0, b).put(-.42, .3, 0, .05, .12, .07, 20, c); lean(p, .24, .28, .36, .6, 0, .13, .12, b); ears(p.shift(.36, .7, 0, 90), .05, .7, b, c);
        p.put(.42, .65, 0, .19, .13, .13, 12, b).put(.55, .665, 0, .12, .08, .08, 12, b).put(.61, .68, 0, .03, .055, .065, 12, k).put(.44, .68, 0, .035, .04, .142, 12, k); for (int i = -1; i <= 1; i += 2) p.put(.32, .05, i * .08, .36, .07, .07, 0, d).put(-.2, .09, i * .15, .34, .13, .07, 8, b); for (int i = 0; i < 4; i++) p.put(.2 - i * .16, .29 - i % 2 * .03, 0, .04, .04, .284, 0, c);
        item(-121, y, -17, "apple"); item(-121, y, -16, "carrot"); sow(-125, -22, -115, -14, .3, "short_grass*4|azure_bluet|wildflowers[flower_amount=3]*2|oxeye_daisy|fern");
    }
    /** 一对斜竖的耳朵，内侧浅色；p 的 side 为左右方向，w 为两耳根间距的一半，k 为大小。 */
    static void ears(SceneProps p, double w, double k, String b, String in) { for (int i = -1; i <= 1; i += 2) p.put(i * (w + .09 * k), .06 * k, 0, .22 * k, .1 * k, .035, i * 35, b).put(i * (w + .1 * k), .066 * k, .02, .14 * k, .05 * k, .01, i * 35, in); }
    /** 许愿泉：岔口绿篱前的一眼山泉，岩石环抱一汪清水，石上点着蜡烛，水底几枚金币；旁边木架上挂着一排许愿木牌。 */
    void spring() {
        if (!site("许愿泉", -130, -36, -125, -32, 5, 81, 2)) return; int y = 82; String rock = "~mossy_cobblestone*3|stone*2|andesite*2|moss_block";
        soil(rock, -130, -35, -129, -35, -128, -35, -127, -35, -130, -34, -130, -33, -129, -32, -128, -32, -127, -32); w.fill(-129, 80, -34, -127, 80, -33, "mossy_cobblestone|stone"); w.fill(-129, 81, -34, -127, 81, -33, "water");
        w.fill(-126, y, -35, -125, y, -32, rock); w.fill(-126, y + 1, -34, -125, y + 1, -33, rock); w.set(-125, y + 1, -35, rock); w.set(-125, y + 2, -34, "moss_block"); w.set(-126, y + 2, -34, "mossy_cobblestone_slab"); w.set(-125, y + 2, -33, "mossy_cobblestone_slab"); w.set(-126, y + 1, -32, "andesite_slab"); w.set(-125, y + 3, -34, "fern"); w.set(-127, y, -32, "mossy_cobblestone_slab"); w.set(-130, y, -34, "andesite_slab");
        w.set(-126, y + 1, -35, "candle[candles=4,lit=true]"); w.set(-126, y + 2, -33, "candle[candles=3,lit=true]"); w.set(-129, y, -35, "candle[candles=2,lit=true]"); w.set(-129, y, -34, "lily_pad"); item(-129, y, -32, "gold_nugget");
        rig(-127.5, 81, -33, 25).put(-.7, .04, .3, .17, .04, .17, 0, "gold_block").put(.2, .04, -.5, .17, .04, .17, 0, "gold_block").put(.45, .04, .4, .17, .04, .17, 0, "gold_block").put(-.4, .04, -.4, .17, .04, .17, 0, "gold_block");
        for (int x : new int[]{-130, -127}) w.fill(x, y, -36, x, y + 1, -36, "spruce_fence"); Rig r = rig(-128, y, -35.5, 0).put(0, 1.84, 0, 3.4, .1, .14, 0, "stripped_spruce_wood"); String[] k = {"birch_planks", "stripped_oak_wood", "birch_planks", "waxed_weathered_copper", "birch_planks"}; for (int i = 0; i < 5; i++) r.put(-1 + i * .5, 1.42 - i % 2 * .08, .05, .3, .38, .04, i % 3 * 4 - 4, k[i]);
        sow(-133, -38, -122, -29, .25, "short_grass*3|fern|moss_carpet*3|azure_bluet|lily_of_the_valley");
    }
    /** 蜂箱与野花坡：两座木蜂箱之间的小桌上放着一只草编蜂窝，树墩上搁着熏烟壶与蜜罐，草帽挂在桩头；四周是矢车菊与雏菊。 */
    void hives() {
        if (!site("蜂箱花坡", -147, -57, -143, -51, 5, 81, 2)) return; int y = 82; String h = "beehive[facing=east,honey_level=5]";
        w.set(-147, y, -56, h); w.set(-147, y + 1, -56, "dark_oak_slab"); w.set(-146, y, -52, h); w.set(-146, y + 1, -52, "beehive[facing=east,honey_level=0]"); w.set(-146, y + 2, -52, "dark_oak_slab"); Kit.table(w, -145, y, -54, "spruce");
        rig(-144.5, y + 1.06, -53.5, 0).put(0, .2, 0, .8, .4, .8, 0, "hay_block").put(0, .52, 0, .62, .26, .62, 0, "hay_block").put(0, .72, 0, .36, .16, .36, 0, "hay_block").put(.41, .1, 0, .03, .14, .2, 0, "dark_oak_planks");
        w.set(-144, y, -57, "spruce_log"); rig(-143.5, y + 1, -56.5, 20).put(-.2, .15, -.15, .2, .3, .2, 0, "honeycomb_block").put(-.2, .32, -.15, .22, .05, .22, 0, "birch_planks").put(.15, .14, .15, .2, .28, .2, 0, "iron_block").put(.19, .33, .15, .1, .14, .1, -35, "iron_block").put(-.03, .15, .15, .1, .24, .18, 0, "brown_terracotta");
        w.set(-144, y, -51, "spruce_fence"); rig(-143.5, y + 1, -50.5, 0).put(0, .03, 0, .66, .05, .66, 7, "hay_block").put(-.01, .14, 0, .34, .2, .34, 7, "hay_block");
        soil("mossy_cobblestone|andesite|stone", -142, -54, -143, -54, -143, -55); glow(-145, -55); sow(-150, -61, -142, -47, .5, "short_grass*5|cornflower*3|oxeye_daisy*3|azure_bluet*2|dandelion|poppy|wildflowers[flower_amount=4]*2");
    }
    // ---------- 林谷站 ----------
    /** 登山客歇脚处：挂物架下靠着背包与手杖，炉子上坐着铜壶，树墩上留着两只杯子。 */
    void hikers() {
        if (!site("登山客歇脚处", -136, -15, -131, -10, 4, 80, 1)) return; int y = 81; soil("~packed_mud*3|coarse_dirt|gravel", -135, -14, -135, -13, -135, -12, -134, -14, -134, -13, -134, -12, -133, -14, -133, -13, -133, -12, -132, -13, -132, -12, -134, -11, -133, -11, -135, -11);
        for (int z : new int[]{-15, -11}) w.fill(-136, y, z, -136, y + 1, z, "stripped_spruce_log"); for (int z = -15; z <= -11; z++) { w.set(-136, y + 2, z, "dark_oak_slab"); w.set(-135, y + 2, z, "dark_oak_slab"); } for (int z = -14; z <= -12; z++) { w.set(-136, y, z, "spruce_stairs[facing=west]"); w.set(-136, y + 1, z, "spruce_fence"); }
        w.set(-135, y + 1, -13, "lantern[hanging=true]");
        rig(-134.6, y, -13.9, 20).put(0, .32, 0, .26, .6, .44, 8, "green_terracotta").put(-.05, .67, 0, .3, .12, .46, 8, "brown_terracotta").put(.18, .24, 0, .1, .26, .3, 8, "brown_terracotta").put(-.09, .82, 0, .17, .17, .6, 8, "white_wool");
        for (int i = 0; i < 3; i++) rig(-134.72 + i * .06, y, -10.9 + i * .3, 180).put(0, .66, 0, .045, 1.32, .045, -6 - i * 3, i == 1 ? "stripped_birch_wood" : "stripped_spruce_wood"); rig(-134.66, y, -10.6, 180).put(.11, 1.33, 0, .07, .12, .07, -9, "brown_terracotta");
        w.set(-132, y, -15, "furnace[facing=south,lit=true]"); w.set(-131, y, -15, "cobblestone_slab"); rig(-131.5, y + 1, -14.5, 240).put(0, .13, 0, .32, .24, .32, 0, "copper_block").put(.22, .17, 0, .18, .06, .07, 35, "copper_block").put(0, .28, 0, .1, .07, .1, 0, "dark_oak_planks");
        rig(-132.9, y, -12.4, 40).put(0, .26, 0, .66, .52, .66, 0, "spruce_log").put(.14, .59, .12, .12, .14, .12, 0, "white_terracotta").put(-.16, .59, -.1, .12, .14, .12, 0, "green_terracotta");
        sow(-138, -18, -129, -8, .22, "short_grass*3|fern*2|moss_carpet*2|leaf_litter[segment_amount=2]");
    }

    // ---------- 森林营地路 ----------
    /** 采蘑菇的倒木：长满苔藓的倒木上搁着藤篮，篮里装了半篮牛肝菌，小刀还插在木头上；树皮上层层叠着木耳，脚边冒出新菇。 */
    void mushrooms() {
        if (!site("采蘑菇的倒木", -174, -19, -170, -14, 3, 85, 2)) return; int y = 86; soil("~podzol*2|moss_block*3|rooted_dirt", -173, -18, -173, -17, -173, -16, -173, -15, -172, -19, -171, -19, -170, -18, -170, -17, -170, -16, -174, -16, -174, -17, -172, -14, -171, -14);
        w.fill(-172, y, -18, -172, y, -14, "spruce_log[axis=z]"); w.set(-171, y, -18, "spruce_log"); w.set(-171, y + 1, -18, "moss_carpet"); w.set(-172, y + 1, -18, "moss_carpet"); w.set(-172, y + 1, -17, "lantern"); w.set(-172, y + 1, -15, "moss_carpet"); w.set(-172, y + 1, -14, "moss_carpet"); w.set(-173, y, -18, "brown_mushroom"); w.set(-173, y, -15, "red_mushroom"); w.set(-174, y, -16, "brown_mushroom"); w.set(-171, y, -15, "brown_mushroom"); w.set(-170, y, -17, "fern"); w.set(-173, y, -19, "fern");
        Rig r = rig(-172, y, -16, 180); r.put(.09, .72, 1.3, .2, .07, .36, 0, "brown_mushroom_block").put(.11, .5, .95, .24, .07, .42, 0, "brown_mushroom_block").put(.08, .32, 1.35, .18, .07, .3, 0, "brown_mushroom_block");
        r = rig(-171.5, y + 1, -16.1, 80).put(0, .14, 0, .56, .28, .4, 0, "stripped_bamboo_block").put(-.27, .42, 0, .03, .3, .06, 0, "stripped_spruce_wood").put(.27, .42, 0, .03, .3, .06, 0, "stripped_spruce_wood").put(0, .58, 0, .57, .04, .06, 0, "stripped_spruce_wood"); double[][] c = {{-.15, .08}, {.05, -.09}, {.17, .1}, {-.05, .1}}; for (double[] q : c) r.put(q[0], .33, q[1], .17, .1, .17, 0, q[0] == .05 ? "mushroom_stem" : "brown_mushroom_block");
        rig(-171.5, y + 1, -14.75, 200).put(0, .1, 0, .03, .2, .05, -12, "iron_block").put(.035, .26, 0, .05, .14, .06, -12, "dark_oak_planks");
        sow(-176, -21, -168, -12, .35, "short_grass*3|fern*2|moss_carpet*2|leaf_litter[segment_amount=3]*2");
    }
    /** 木雕狐狸：坐在下坡路旁的石头上，望着从山上走下来的人，身后是整片度假岛。 */
    void fox() {
        if (!site("木雕狐狸", -167, 64, -165, 66, 3, 80, 2)) return; int y = 81; w.set(-166, y, 65, "mossy_cobblestone"); w.set(-166, y, 66, "mossy_cobblestone_slab"); w.set(-165, y, 65, "andesite_slab"); String o = "acacia_planks", c = "stripped_birch_wood";
        rig(-165.5, y + 1, 65.5, 145).put(-.18, .23, 0, .52, .46, .5, 0, o).put(.04, .5, 0, .3, .7, .32, 16, o).put(.2, .5, 0, .06, .5, .2, 16, c).put(.29, .16, .1, .1, .32, .11, 0, "dark_oak_wood").put(.29, .16, -.1, .1, .32, .11, 0, "dark_oak_wood").put(.12, 1, 0, .36, .3, .46, 0, o).put(.2, .9, 0, .3, .14, .4, 0, c).put(.41, .93, 0, .22, .13, .16, 0, c).put(.06, 1.25, .16, .08, .24, .13, 0, "dark_oak_wood").put(.06, 1.25, -.16, .08, .24, .13, 0, "dark_oak_wood").put(-.16, .13, .4, .72, .26, .26, 0, o).put(.27, .12, .4, .18, .22, .22, 0, c);
        sow(-169, 62, -163, 69, .3, "short_grass*4|fern|wildflowers[flower_amount=3]|oxeye_daisy");
    }
    /** 树桩故事圈：一把老树根凿成的讲故事椅，椅上摊着书；六只树桩围成半圈，布偶熊还坐在它的位子上听。 */
    void story() {
        if (!site("树桩故事圈", -187, -2, -180, 5, 4, 87, 2)) return; int y = 88; soil("~packed_mud*2|coarse_dirt*2|podzol", -184, 0, -184, 1, -184, 2, -185, 1, -183, 0, -183, 1, -183, 2, -182, 1, -185, 2, -185, 0, -184, -1, -184, 3, -183, 3, -183, -1);
        w.set(-181, y, 1, "spruce_stairs[facing=east]"); w.fill(-180, y, 0, -180, y + 1, 2, "spruce_log"); w.set(-180, y + 2, 1, "spruce_log"); w.set(-180, y + 2, 0, "moss_carpet"); w.set(-180, y + 3, 1, "moss_carpet"); w.set(-180, y + 2, 2, "lantern"); w.set(-181, y, 0, "spruce_trapdoor[facing=north,open=true]"); w.set(-181, y, 2, "spruce_trapdoor[facing=south,open=true]"); w.set(-184, y, 1, "lantern");
        rig(-180.62, y + .5, 1.5, 184).put(0, .02, 0, .34, .03, .44, 0, "brown_terracotta").put(0, .05, 0, .3, .03, .4, 0, "white_wool");
        String[] k = {"oak_log", "birch_log", "spruce_log", "oak_log", "spruce_log", "birch_log"}; for (int i = 0; i < 6; i++) { double a = Math.toRadians(75 + i * 42), h = .42 + i % 3 * .05; rig(-183.5 + 2.7 * Math.cos(a), y, 1.5 - 2.7 * Math.sin(a), i * 17).put(0, h / 2, 0, .56, h, .56, 0, k[i]); }
        double a = Math.toRadians(75 + 42 * 4); new SceneProps(g, -183.5 + 2.7 * Math.cos(a), y + .47, 1.5 - 2.7 * Math.sin(a), 120).teddy("brown_wool", "smooth_sandstone", "red_wool");
        sow(-189, -4, -178, 7, .25, "short_grass*3|fern*2|moss_carpet*2|leaf_litter[segment_amount=3]*2|wildflowers[flower_amount=2]");
    }
    /** 观鸟树屋：绕着老橡树搭的一圈木台，梯子可上；朝南的栏杆上放着双筒望远镜，对着射箭场与风车；栏杆角上立着两只鸟屋，梁头垂下一只吊篮。 */
    void treehouse() {
        if (!site("观鸟树屋", -206, 11, -200, 17, 5, 89, 1)) return; int y = 90, f = 94; Flora.oak(g, -203, 94, 14, 1.3); for (int x = -209; x <= -197; x += 3) for (int z = 21; z <= 26; z++) w.mark(x, z, G.KEEP);
        w.clear(-209, y, 8, -197, f + 3, 21); w.fill(-203, y, 14, -203, f + 5, 14, "oak_wood"); w.set(-204, y, 14, "oak_wood"); w.set(-203, y, 15, "oak_wood"); w.set(-204, y + 1, 14, "moss_carpet"); w.set(-203, y + 1, 15, "moss_carpet");
        w.fill(-205, f, 12, -201, f, 16, "spruce_slab[type=top]"); for (int z : new int[]{13, 15}) w.fill(-205, f - 1, z, -201, f - 1, z, "stripped_spruce_log[axis=x]"); w.fill(-203, f - 1, 14, -203, f, 14, "oak_wood"); w.ring(-205, f + 1, 12, -201, 16, "spruce_fence"); w.fill(-202, y, 14, -202, f, 14, "ladder[facing=east]");
        w.set(-201, f - 2, 13, "lantern[hanging=true]"); w.set(-205, f - 2, 15, "lantern[hanging=true]"); w.set(-205, f + 1, 13, "spruce_stairs[facing=west]"); w.set(-205, f + 1, 14, "spruce_stairs[facing=west]"); w.set(-205, f + 1, 15, "spruce_stairs[facing=west]");
        rig(-203.6, f + 2, 16.5, 270).put(0, .09, -.07, .26, .1, .11, 0, "dark_oak_planks").put(0, .09, .07, .26, .1, .11, 0, "dark_oak_planks").put(-.02, .1, 0, .08, .05, .06, 0, "gold_block");
        rig(-201.5, f + 2, 16.5, 20).put(0, .21, 0, .36, .42, .36, 0, "birch_planks").put(0, .45, 0, .5, .08, .5, 0, "waxed_oxidized_cut_copper").put(.185, .26, 0, .02, .12, .12, 0, "dark_oak_wood"); rig(-201.5, f + 2, 12.5, -15).put(0, .16, 0, .32, .32, .32, 0, "stripped_spruce_wood").put(0, .35, 0, .46, .08, .46, 0, "white_terracotta").put(.165, .19, 0, .02, .1, .1, 0, "dark_oak_wood");
        w.fill(-201, f - 3, 15, -201, f - 2, 15, "iron_chain"); rig(-200.5, f - 3.3, 15.5, 30).put(0, 0, 0, .42, .3, .42, 0, "stripped_bamboo_block").put(.05, .17, .03, .2, .1, .2, 0, "hay_block");
        sow(-208, 9, -198, 19, .3, "short_grass*3|fern*2|moss_carpet*2|leaf_litter[segment_amount=3]*2");
    }
    /** 观星营：林间空地上一顶米白帆布帐，交叉撑杆托着脊杆，门帘卷向两侧，里面铺着毯子、亮着灯；帐前架着一台镶黄铜的天文望远镜，毯子上搁着枕头、星图与热茶。
     * 帆布里侧立两格高的屏障挡人，屏障顶上各压一格微光，冬日版才不会在半空积雪。 */
    void stars() {
        if (!site("观星营", -186, 14, -178, 20, 5, 89, 3)) return; int y = 90; String c = "mushroom_stem", m = "stripped_spruce_wood"; SceneProps p = new SceneProps(g, -179.4, y, 17, -90).put(0, 3.06, 0, .11, .11, 4.7, 0, m);
        for (int k = -1; k <= 1; k += 2) {
            lean(p, k * 1.95, -.066, k * .16, 2.462, 1.86 + k * .003, .28, .05, c); lean(p, k * 1.632, .077, k * .475, 1.708, 1.86, .13, .12, "smooth_quartz"); lean(p, k * 1.08, .855, k * 1.03, .925, 1.86, .15, .14, "brown_wool"); lean(p, k * 1.88, -.116, -k * .116, 2.698, -1.86 + k * .003, .44, .05, c);
            for (int o = -1; o <= 1; o += 2) { lean(p, 0, 3, k * .97, 1.52, o * .95, .06, 1.9, c); lean(p, k * .94, 1.56, k * 2.1, .04, o * .95, .058, 1.9, c); lean(p, k * 2.13, 0, -k * .21, 3.36, o * 1.96 + k * .045, .09, .09, m); p.shift(k * 2.9, 0, o * 2.8, Math.toDegrees(Math.atan2(o * .8, -k * 2.9))).bar(0, .16, 3, 3.1, 0, .022, "stripped_birch_wood").put(-.01, .12, 0, .06, .32, .06, 15, "dark_oak_planks"); }
        }
        p.put(0, .36, -1.86, 3.12, .72, .04, 0, c).put(0, 1.06, -1.86, 2.1, .68, .04, 0, c).put(0, 1.775, -1.86, 1.1, .87, .034, 0, c).put(0, 2.84, -1.86, .16, .22, .034, 0, c).put(-.55, .1, -.1, .78, .13, 1.8, 0, "green_wool").put(-.55, .2, -.8, .6, .13, .34, 0, "white_wool");
        w.fill(-181, y, 16, -179, y, 17, "brown_carpet"); w.set(-179, y, 17, "lantern"); w.fill(-181, y, 15, -178, y + 1, 15, "barrier"); w.fill(-181, y, 18, -178, y + 1, 18, "barrier"); w.fill(-178, y, 16, -178, y + 1, 17, "barrier"); w.fill(-181, y + 2, 15, -178, y + 2, 15, "light[level=4]"); w.fill(-181, y + 2, 18, -178, y + 2, 18, "light[level=4]"); w.fill(-178, y + 2, 16, -178, y + 2, 17, "light[level=4]");
        Rig r = rig(-184.3, y, 19.2, 50).put(.1, 1.22, 0, 1.25, .19, .19, 36, "smooth_sandstone").put(.6, 1.58, 0, .12, .24, .24, 36, "waxed_copper_block").put(-.47, .81, 0, .2, .1, .1, 36, "waxed_copper_block").put(-.06, 1.27, .13, .4, .06, .06, 36, "waxed_copper_block").put(.08, 1.02, 0, .13, .22, .13, 0, "waxed_copper_block"); for (int i = 0; i < 3; i++) r.turn(i * 120).put(.24, .46, 0, .05, 1, .05, 25, "stripped_spruce_wood");
        w.fill(-186, y, 15, -185, y, 16, "brown_carpet"); rig(-184.6, y, 14.9, 0).put(0, .13, 0, .3, .14, .5, 0, "white_wool"); rig(-185.2, y + .06, 16.3, 25).put(0, .03, 0, .32, .03, .44, 0, "blue_terracotta").put(0, .06, 0, .28, .03, .4, 0, "white_wool"); rig(-183.6, y, 15.8, 0).put(0, .16, 0, .13, .32, .13, 0, "waxed_oxidized_copper").put(.05, .07, .24, .11, .14, .11, 0, "white_terracotta");
        glade(-191, 11, -175, 23, .1);
    }
    /** 修箭台与备用靶：射箭场路对面，制箭台上摊着羽毛与箭杆，架上挂着弓弩，箭袋靠在木桶边，换下来的靶子斜倚着草捆。 */
    void fletcher() {
        if (!site("修箭台", -179, 35, -174, 40, 4, 87, 2)) return; int y = 88; soil("~packed_mud*2|coarse_dirt|gravel", -177, 36, -177, 37, -177, 38, -178, 37, -178, 38, -176, 36, -176, 39, -177, 39, -178, 36);
        for (int z : new int[]{36, 39}) w.fill(-174, y, z, -174, y + 2, z, "spruce_fence"); w.fill(-174, y, 37, -174, y, 38, "hay_block"); Txt.shelf(w, -174, y + 1, 37, "west", "spruce", "bow", "arrow", "bow"); Txt.shelf(w, -174, y + 1, 38, "west", "spruce", "arrow", "crossbow", "arrow"); w.fill(-174, y + 2, 37, -174, y + 2, 38, "dark_oak_slab"); w.set(-174, y + 3, 36, "lantern");
        w.set(-176, y, 37, "fletching_table"); w.set(-176, y, 38, "barrel[facing=up]"); item(-176, y + 1, 37, "feather"); Rig r = rig(-175.5, y + 1, 38.5, 0); for (int i = 0; i < 3; i++) r.turn(i * 70).put(.1, .24, .12, .035, .52, .035, 6 + i * 5, "stripped_birch_wood");
        w.set(-175, y, 35, "spruce_fence"); w.set(-175, y + 1, 35, "target"); w.set(-176, y, 40, "hay_block"); rig(-176.4, y, 40.5, 0).put(0, .5, 0, .2, .96, .96, -17, "target").put(-.3, .62, .12, .46, .035, .035, 6, "stripped_birch_wood").put(-.5, .6, .12, .1, .09, .09, 6, "white_wool").put(-.28, .42, -.2, .46, .035, .035, -4, "stripped_birch_wood").put(-.48, .43, -.2, .1, .09, .09, -4, "red_wool");
        rig(-176.2, y, 38.95, 180).put(0, .3, 0, .18, .58, .18, -9, "brown_terracotta").put(.06, .66, 0, .13, .16, .13, -9, "white_wool"); rig(-177.6, y, 37.4, 35).put(0, .23, 0, .54, .46, .54, 0, "oak_log").put(.05, .475, .02, .5, .03, .03, 0, "stripped_birch_wood");
        glade(-185, 33, -172, 42, .18);
    }
    /** 木雕师的工作角：树桩上的猫头鹰刚凿出头和翅膀，下半截还是树皮；斧头、木槌与一地木花留在旁边。 */
    void carver() {
        if (!site("木雕师的工作角", -175, 50, -171, 54, 4, 84, 2)) return; int y = 85; String b = "stripped_oak_wood"; soil("~coarse_dirt*2|packed_mud*2|podzol", -174, 51, -174, 52, -174, 53, -173, 51, -173, 53, -172, 52, -175, 52);
        w.set(-173, y, 52, "spruce_log"); rig(-172.5, y + 1, 52.5, 168).put(0, .28, 0, .46, .56, .5, 0, b).put(-.02, .3, .27, .36, .46, .07, 8, "spruce_wood").put(-.02, .3, -.27, .36, .46, .07, 8, "spruce_wood").put(.02, .73, 0, .44, .36, .5, 0, b).put(.25, .74, 0, .03, .26, .42, 0, "stripped_birch_wood").put(.275, .78, .11, .02, .12, .12, 0, "gold_block").put(.275, .78, -.11, .02, .12, .12, 0, "gold_block").put(.29, .67, 0, .05, .1, .07, 0, "dark_oak_wood").put(.06, .95, .19, .1, .12, .1, 0, "spruce_wood").put(.06, .95, -.19, .1, .12, .1, 0, "spruce_wood");
        w.set(-172, y, 50, "oak_log[axis=x]"); w.set(-171, y, 50, "oak_log[axis=x]"); w.set(-171, y + 1, 50, "lantern"); w.set(-173, y, 54, "spruce_slab"); w.set(-172, y, 54, "spruce_slab"); rig(-172.6, y + .5, 54.5, 20).put(-.1, .08, 0, .18, .16, .3, 0, "oak_log").put(.18, .04, 0, .42, .05, .05, 0, "stripped_birch_wood"); item(-174, y, 51, "iron_axe");
        rig(-173.3, y, 53.3, 30).put(0, .015, 0, .4, .02, .26, 0, "birch_planks").put(.35, .02, -.5, .3, .02, .34, 0, "birch_planks");
        glade(-178, 48, -169, 56, .22);
    }
    /** 劈柴墩：木屋东墙柴堆旁，斧头还嵌在墩子上，劈开的柴散落一圈。 */
    void woodpile() {
        if (!site("劈柴墩", -195, -36, -192, -33, 2, 91, 0)) return; int y = 92; soil("~coarse_dirt*2|podzol|packed_mud", -194, -36, -193, -36, -194, -35, -193, -35, -195, -35, -194, -34, -193, -34); w.set(-192, y, -34, "lantern");
        rig(-193.4, y, -34.6, 20).put(0, .25, 0, .72, .5, .72, 0, "oak_log").put(-.2, .82, 0, .06, .72, .06, 32, "stripped_birch_wood").put(.05, .54, 0, .26, .14, .05, 32, "iron_block"); double[][] q = {{-194.4, -35.5, 10}, {-194.1, -34.2, 75}, {-192.6, -35.6, 130}, {-193.4, -35.8, 50}}; for (double[] k : q) rig(k[0], y, k[1], k[2]).put(0, .09, 0, .18, .5, .18, 90, k[2] > 60 ? "birch_log" : "oak_log");
    }

    // ---------- 西岸南路与河谷 ----------
    /** 谷物车与面粉袋：水磨坊场院一角，手推车上还压着麦捆，两袋扎好口的面粉靠在墙根。 */
    void cart() {
        if (!site("谷物车", -106, 27, -104, 28, 2, 75, 0)) return; int y = 76; Rig r = rig(-105, y, 28.1, 350).put(0, .62, 0, 1.4, .08, .86, 0, "spruce_planks").put(-.15, .87, .05, 1, .42, .7, 0, "hay_block"); for (int k = -1; k <= 1; k += 2) { r.put(0, .78, .42 * k, 1.4, .26, .05, 0, "stripped_spruce_wood").put(1.02, .64, .34 * k, .8, .06, .06, -4, "stripped_spruce_wood").put(.62, .29, .34 * k, .06, .58, .06, 0, "stripped_spruce_wood"); new SceneProps(g, -105, y, 28.1, 350).wheel(-.12, .4, .5 * k, .4, .075, .07, "dark_oak_planks", "stripped_oak_wood", "waxed_copper_block"); }
        rig(-103.6, y, 27.26, 80).put(0, .3, 0, .36, .6, .46, 0, "white_wool").put(0, .66, 0, .18, .16, .2, 0, "white_wool"); rig(-103.08, y, 27.32, 112).put(0, .26, 0, .36, .52, .46, -7, "white_wool").put(-.05, .58, 0, .18, .16, .2, -7, "white_wool");
    }
    /** 釉色试片架：陶土坊墙外斜靠一块木板，九片花砖试色排成方阵；脚下散着碎陶片，一只没摔坏的大罐还立着。 */
    void glazes() {
        if (!site("釉色试片架", -108, 73, -103, 77, 4, 71, 2)) return; int y = 72; for (int z : new int[]{74, 76}) w.fill(-104, y, z, -104, y + 1, z, "spruce_fence"); w.set(-104, y + 2, 74, "lantern"); Rig r = rig(-104.05, y, 75.5, 180).put(0, 1, 0, .07, 1.7, 1.9, 9, "spruce_planks");
        String[] k = {"white", "yellow", "orange", "light_blue", "cyan", "green", "blue", "brown", "pink"}; for (int i = 0; i < 9; i++) { int a = i % 3 - 1, b = 1 - i / 3; r.put(.05 - b * .08, 1.03 + b * .52, a * .56, .04, .42, .42, 9, k[i] + "_glazed_terracotta"); }
        w.set(-104, y, 73, "decorated_pot"); w.set(-105, y, 73, "flower_pot"); w.set(-107, y, 74, "flower_pot"); w.set(-106, y, 77, "flower_pot"); soil("~coarse_dirt|packed_mud|gravel", -106, 76, -106, 75, -107, 76, -105, 76, -105, 75, -106, 74, -105, 74, -107, 75);
        double[][] q = {{-106.2, 76.1, 20, 14}, {-105.6, 76.6, 110, -18}, {-106.6, 75.5, 200, 24}, {-105.7, 75.9, 300, 10}}; for (int i = 0; i < 4; i++) rig(q[i][0], y, q[i][1], q[i][2]).put(0, .08, 0, .42, .07, .3, q[i][3], new String[]{"terracotta", "orange_terracotta", "white_terracotta", "cyan_terracotta"}[i]);
        sow(-111, 70, -100, 80, .3, "short_grass*4|fern|oxeye_daisy|wildflowers[flower_amount=2]");
    }
    /** 风筝与野餐毯：风车脚下的花田边铺着条纹毯，藤篮、苹果与杯子还在，线轴压在毯角，风筝正乘着风停在花田上空。 */
    void kite() {
        if (!site("风筝野餐", -184, 76, -180, 80, 4, 82, 0)) return; int y = 83; for (int x = -183; x <= -181; x++) for (int z = 77; z <= 79; z++) w.set(x, y, z, z == 78 ? "cyan_carpet" : "white_carpet"); w.set(-182, 82, 78, "ochre_froglight");
        rig(-182.4, y + .06, 77.6, 20).put(0, .15, 0, .56, .3, .38, 0, "stripped_bamboo_block").put(-.2, .42, 0, .5, .04, .38, 62, "stripped_bamboo_block"); rig(-181.5, y + .06, 78.3, 0).put(0, .08, 0, .15, .16, .15, 0, "smooth_quartz").put(.1, .07, .5, .15, .14, .15, 30, "red_wool").put(-.55, .08, .35, .15, .16, .15, 0, "smooth_quartz").put(.4, .1, .75, .3, .12, .12, 0, "stripped_spruce_wood");
        rig(-183.6, y + 2.75, 77.55, 151.4).put(0, 0, 0, 8.2, .02, .02, 39.5, "white_wool"); Rig r = rig(-186.4, y + 5.35, 76.02, 241.4); String[] c = {"orange_wool", "white_wool"}; for (int i = 0; i < 4; i++) r.put(i < 2 ? .37 - i * .74 : 0, i < 2 ? 0 : 1.85 - i * .74, 0, .52, .52, .04, 45, c[i / 2]); for (int i = 0; i < 3; i++) r.put(.12 - i % 2 * .24, -1 - i * .36, 0, .24, .11, .03, 18 - i * 16, c[i % 2]);
    }
    /** 河边钓凳：汀步穿过草坪通到水边的小木台，折凳前架着鱼竿，浮漂停在水面，水桶与藤编鱼篓放在手边。 */
    void angler() {
        if (!site("河边钓凳", -92, 82, -90, 84, 3, 67, 1)) return; for (int x = -89; x <= -86; x++) for (int z = 82; z <= 83; z++) { w.set(x, 67, z, "spruce_slab"); if (x % 3 == 1 || x == -86) for (int k = 66; k > 62 && g.get(x, k, z).is(net.minecraft.world.level.block.Blocks.WATER); k--) w.set(x, k, z, "spruce_fence[waterlogged=true]"); w.mark(x, z, G.BUILD); }
        double y = 67.5; rig(-87.3, y, 82.7, 20).put(0, .46, 0, .42, .06, .4, 0, "green_wool").put(0, .23, 0, .04, .56, .36, 38, "stripped_spruce_wood").put(0, .23, 0, .04, .56, .36, -38, "stripped_spruce_wood"); rig(-86.6, y, 82.45, 12).put(1, .82, 0, 2.3, .035, .035, 22, "stripped_birch_wood").put(.05, .3, 0, .05, .6, .05, 0, "stripped_spruce_wood").put(2.07, .32, 0, .012, 1.8, .012, 0, "white_wool").put(2.07, -.58, 0, .08, .1, .08, 0, "red_wool");
        rig(-87.4, y, 83.6, 0).put(0, .16, 0, .3, .32, .3, 0, "iron_block").put(0, .325, 0, .24, .02, .24, 0, "light_blue_terracotta").put(-.7, .14, 0, .42, .28, .26, 0, "stripped_bamboo_block"); w.set(-90, 68, 84, "spruce_fence"); w.set(-90, 69, 84, "lantern");
        for (int x = -112; x <= -91; x += 2) soil("mossy_cobblestone|andesite|cobblestone", x, 80 + (x + 112) / 8 + (x >> 1 & 1)); glade(-99, 80, -90, 86, .1);
    }

    // ---------- 路边点缀 ----------
    /** 树下秋千：射箭场路对面的老橡树上垂着一架木板秋千，脚下的草地已经磨出了泥。 */
    void swing() {
        if (!site("树下秋千", -180, 26, -175, 30, 5, 87, 1)) return; int y = 88; Flora.oak(g, -175, 87, 28, 1.3); soil("~coarse_dirt*2|packed_mud|rooted_dirt", -178, 28, -178, 27, -179, 28, -177, 28, -178, 29, -179, 27);
        rig(-177.5, y, 28.4, 180).put(0, .56, 0, .36, .07, 1.1, 0, "stripped_spruce_wood").put(0, 3.1, .46, .05, 5.1, .05, 0, "stripped_birch_wood").put(0, 3.1, -.46, .05, 5.1, .05, 0, "stripped_birch_wood");
        glade(-187, 23, -172, 33, .2); glow(-176, 30);
    }
    /** 漂流书箱：岔口木桩上的小书柜，路过的人可以换一本带走。 */
    void books() {
        if (!site("漂流书箱", -141, -31, -140, -31, 3, 81, 0)) return; w.set(-141, 82, -31, "spruce_fence"); Txt.books(w, -141, 83, -31, "north"); w.set(-141, 84, -31, "dark_oak_slab"); w.set(-140, 82, -31, "lantern");
    }
    /** 蘑菇圈：林下苔地上一圈红褐相间的蘑菇，圈心的苔石透出微光。 */
    void ring() {
        if (!site("蘑菇圈", -129, -7, -125, -3, 3, 81, 0)) return; for (int i = 0; i < 9; i++) { int x = (int) Math.round(-127 + 2.2 * Math.cos(i * .698)), z = (int) Math.round(-5 + 2.2 * Math.sin(i * .698)); soil("podzol", x, z); w.set(x, 82, z, i % 3 == 0 ? "red_mushroom" : "brown_mushroom"); } glow(-127, -5); soil("moss_block", -126, -5, -128, -5, -127, -4, -127, -6);
    }
    /** 喂鸟台：木桩托着一只浅盘，盘里撒着谷粒。 */
    void feeder() {
        if (!site("喂鸟台", -117, -27, -117, -27, 3, 81, 0)) return; w.set(-117, 82, -27, "spruce_fence"); w.set(-117, 83, -27, "spruce_trapdoor[half=bottom]"); rig(-116.5, 83.19, -26.5, 25).put(0, .03, 0, .5, .06, .42, 0, "hay_block").put(.1, .1, .05, .2, .08, .16, 30, "hay_block");
    }

    // ---------- 营地路下段挡墙 ----------
    /** 挡墙添色：素石墙面间杂苔石与粗石，每隔五六格垂下一片藤，两只木花箱朝路开着花，中段一盏壁灯；对面路肩的土坎用苔石、粗石砌成矮坎。藤蔓止于路面以上两格。 */
    void bank() {
        for (int z = 74; z <= 92; z++) {
            int x = -150; while ((g.occ(x, z) & G.ROAD) == 0) x--; int e = x + 1; while ((g.occ(x - 1, z) & G.ROAD) != 0) x--; int lo = SceneKit.ground(g, x, z) + 1, hi = lo; while (g.get(x - 1, hi, z).isSolidRender()) hi++;
            for (int y = lo; y < hi; y++) if (G.name(g.get(x - 1, y, z)).equals("stone") && G.rnd(x, y, z, 7311) < .6 - .12 * (y - lo)) g.set(x - 1, y, z, Mix.of("mossy_cobblestone*3|cobblestone*2|andesite*2").at(x, y, z));
            int n = ".12..32....23..243.".charAt(z - 74) - '0'; for (int y = hi - 1; n-- > 0 && y >= lo + 2; y--) if (g.air(x, y, z)) g.set(x, y, z, "vine[west=true,south=" + g.get(x, y, z + 1).isSolidRender() + "]");
            lo = SceneKit.ground(g, e - 1, z) + 1; hi = SceneKit.ground(g, e, z); if (hi > lo && (g.occ(e, z) & G.KEEP) == 0) for (int y = lo; y <= hi; y++) if (!G.name(g.get(e, y, z)).equals("moss_block")) g.set(e, y, z, Mix.of(y == hi ? "moss_block" : "mossy_cobblestone*4|cobblestone*2|andesite").at(e, y, z));
        }
        trough(-167, 80.05, 78, "oxeye_daisy", "azure_bluet", "white_tulip", "oxeye_daisy"); trough(-160, 78.05, 88, "pink_tulip", "white_tulip", "allium", "pink_tulip"); Kit.sconce(Pen.site(g, -166, 80, 81, "east"), 0, 0, 0, "lantern");
    }
    /** 挂在朝东墙面上的木花箱：两只托脚、一圈箱沿，叶丛里开着四株花；(x,y,z) 为箱底贴墙处中点。 */
    void trough(double x, double y, double z, String... f) {
        SceneProps p = new SceneProps(g, x, y, z, 90).put(0, .16, .19, 1.6, .32, .34, 0, "spruce_planks").put(0, .3, .375, 1.68, .08, .04, 0, "stripped_spruce_wood").put(0, .35, .19, 1.5, .16, .28, 0, "azalea_leaves"); for (int k = -1; k <= 1; k += 2) p.put(k * .55, -.07, .1, .08, .16, .16, 0, "dark_oak_planks"); for (int i = 0; i < 4; i++) p.shift(-.57 + i * .38, .38, .19, i * 25).put(0, .3, 0, .6, .6, .6, 0, f[i]);
    }
}
