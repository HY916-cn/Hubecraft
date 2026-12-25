package mod;

import lobby.*;

/** 海滨与沙滩的沿路小景：沿滨海大道每隔二三十格一处，海侧与陆侧交替。小件的坐标架见 SceneProps。 */
public final class SceneShore {
    static G g; static Terrain t; static Pen w;
    static final String RED = "red_wool", WHITE = "white_wool", TEAL = "cyan_wool", YELLOW = "yellow_wool", CORAL = "pink_terracotta", OAK = "stripped_dark_oak_wood", PINE = "stripped_spruce_wood", BIRCH = "stripped_birch_wood";
    static final String BRASS = "gold_block", COPPER = "waxed_copper_block", GREEN = "waxed_oxidized_copper", ROOF = "waxed_oxidized_cut_copper", QUARTZ = "smooth_quartz", BLACK = "black_concrete";
    public static void build(G gg, Terrain tt) {
        g = gg; t = tt; w = SeaKit.world(g); luggage(); bicycle(); flamingo(); surfboards(); shell(); boat(); hammock(); dinghy();
        puppets(); weather(); bell(); pots(); telescope(); easel(); gull(); bonfire(); footwash(); swing(); lemonade(); angler(); kite(); shower();
    }

    // ---------- 公用 ----------
    static SceneProps rig(double x, double y, double z, double yaw) { return new SceneProps(g, x, y, z, yaw); }
    /** 船舷：k 为左右，自 s0 平直到 s1，再收向船头 s2；b 为半宽，up、h 为板高，roll 为外倾。 */
    static void strake(SceneProps q, int k, double s0, double s1, double s2, double b, double up, double h, double roll, String block) {
        double a = Math.atan2(b, s2 - s1); q.shift((s0 + s1) / 2, up, k * b, 90).put(0, 0, 0, .07, h, s1 - s0 + .03, k * roll, block); q.shift((s1 + s2) / 2, up, k * b / 2, 90 + k * Math.toDegrees(a)).put(0, 0, 0, .07, h, Math.hypot(b, s2 - s1) + .04, k * roll, block);
    }
    /** 折凳：布面与一对交叉的木腿。 */
    static SceneProps stool(SceneProps q, String cloth) { return q.put(0, .47, 0, .44, .05, .4, 0, cloth).put(0, .23, 0, .05, .54, .34, 38, PINE).put(0, .23, 0, .05, .54, .34, -38, PINE); }
    /** 核对空地并登记，外圈 m 格不长树木高草。 */
    static boolean spot(String n, int x0, int z0, int x1, int z1, int h, int slope, int m) { if (!SceneKit.fits(g, t, n, x0, z0, x1, z1, h, slope, false)) return false; SceneKit.claim(g, x0, z0, x1, z1, m); return true; }
    /** 核对已建平台上的空处：平台整片登记为建筑，核对时暂时撤下登记，其余条件与空地相同。 */
    static boolean deck(String n, int x0, int z0, int x1, int z1, int h) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) g.occ[G.col(x, z)] &= ~G.BUILD; boolean ok = SceneKit.fits(g, t, n, x0, z0, x1, z1, h, 1, true); SceneKit.claim(g, x0, z0, x1, z1, 0); return ok;
    }
    /** 核对水面上的栈桥桥面：桥面高 y、上方 h 格无物，不在预留区，不贴牌面、不挡牌前视线。 */
    static boolean pier(int x0, int z0, int x1, int z1, int y, int h) {
        for (int[] b : Board.cells()) if (b[0] >= x0 - 1 && b[0] <= x1 + 1 && b[2] >= z0 - 1 && b[2] <= z1 + 1) return false; for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { if (SceneKit.reserved(x, z) || !g.get(x, y, z).isSolidRender()) return false; for (int v = y + 1; v <= y + h; v++) if (!g.air(x, v, z) || Board.faces(x, v, z)) return false; } SceneKit.claim(g, x0, z0, x1, z1, 0); return true;
    }
    /** 把沙面整平到 y。 */
    static void flat(int x0, int z0, int x1, int z1, int y) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) SeaBeach.level(w, x, z, y); }

    // ---------- 酒店与沙滩站 ----------
    /** 酒店门前的行李推车：黄铜鸟笼架上叠着皮箱与圆帽盒，旁边是门童的迎宾小讲台。 */
    static void luggage() {
        if (!deck("行李推车", -141, 119, -136, 120, 4)) return; w.set(-136, 70, 120, "lectern[facing=north]");
        SceneProps q = rig(-138.7, 70, 119.95, 172).put(0, .3, 0, 1.74, .09, .84, 0, "dark_oak_planks").put(0, 1.92, 0, 1.6, .05, .05, 0, BRASS);
        for (int k : new int[]{-1, 1}) q.put(.58 * k, .13, 0, .26, .17, .66, 0, "gray_concrete").put(.58 * k, .13, 0, .17, .26, .66, 0, "gray_concrete").put(.8 * k, 1.12, .36, .05, 1.6, .05, 0, BRASS).put(.8 * k, 1.12, -.36, .05, 1.6, .05, 0, BRASS).put(.8 * k, 1.92, 0, .06, .06, .77, 0, BRASS);
        q.put(-.26, .62, 0, .94, .54, .56, 0, "barrel").put(-.3, 1.06, 0, .66, .34, .42, 0, ROOF); q.shift(.5, 0, .04, 0).disc(.48, .22, .26, QUARTZ).disc(.54, .226, .05, CORAL);
    }
    /** 靠在酒店花篱前的单车：珊瑚铜色车架，车头的藤篮里插着刚买的花。 */
    static void bicycle() { if (deck("花篮单车", -132, 120, -129, 120, 3)) rig(-130.4, 70, 120.46, 184).bike(COPPER, true); }
    /** 泳池边的火烈鸟泳圈：刚拖上岸，旁边卷着两条浴巾。 */
    static void flamingo() {
        if (!deck("火烈鸟泳圈", -141, 151, -139, 153, 3)) return; String p = "pink_wool"; SceneProps q = rig(-139.7, 70, 152.3, 205).disc(.17, .7, .34, p).disc(.35, .31, .02, "smooth_sandstone");
        q.put(.58, .66, 0, .2, .78, .2, -10, p).put(.6, 1.14, 0, .18, .42, .18, 24, p).put(.64, 1.38, 0, .36, .24, .24, 0, p).put(.86, 1.32, 0, .17, .13, .16, -30, WHITE).put(.93, 1.22, 0, .1, .13, .14, -20, BLACK).put(-.68, .46, 0, .32, .26, .36, 32, p);
        rig(-140.6, 70, 151.4, 20).put(0, .1, 0, .56, .2, .2, 0, WHITE).put(0, .1, .24, .56, .2, .2, 0, TEAL);
    }
    /** 沙滩站西侧的冲浪板架：三块板晾在营地路口，旁边木桶里插着收好的沙滩伞。 */
    static void surfboards() {
        for (int x = -142; x <= -139; x++) for (int z = 99; z <= 100; z++) SeaKit.ground(g, x, z, 70, "cut_sandstone", "air", "dirt"); SeaKit.ground(g, -139, 98, 69, "grass_block", "air", "dirt"); if (!spot("冲浪板架", -142, 99, -139, 100, 4, 0, 0)) return;
        w.fill(-141, 71, 99, -139, 71, 99, "pale_oak_fence"); w.set(-142, 71, 99, "composter"); String[][] c = {{TEAL, WHITE}, {YELLOW, TEAL}, {WHITE, RED}};
        for (int i = 0; i < 3; i++) rig(-140.52 + i * 1.02, 71, 100.02, -4 + i * 3).put(0, 1.02, 0, .52, 1.9, .07, 0, c[i][0]).put(0, 1.97, 0, .37, .37, .068, 45, c[i][0]).put(0, 1.06, 0, .11, 2.1, .08, 0, c[i][1]);
        rig(-141.5, 71, 99.5, 0).put(-.13, .85, .06, .13, 1.35, .13, 9, RED).put(.12, .8, -.1, .13, 1.25, .13, -10, TEAL).put(.05, .9, .15, .13, 1.45, .13, -3, YELLOW);
    }

    // ---------- 小沙湾 ----------
    /** 大贝壳座椅与老式相机：贝壳背海、正对沙滩台阶，两角放着提灯，相机架在取景处。 */
    static void shell() {
        flat(-116, 131, -109, 139, 63); if (!spot("大贝壳座椅", -115, 135, -111, 139, 4, 0, 1)) return;
        SceneProps q = rig(-112.5, 64, 138.1, 180); for (int i = 0; i < 7; i++) { double a = (i - 3) * 24, r = Math.toRadians(a); q.put(-Math.sin(r) * 1.4, .3 + Math.cos(r) * 1.36, Math.abs(i - 3) * .08, 1.02, 2.7, .12, a, i % 2 == 0 ? QUARTZ : "cherry_planks"); }
        for (int x = -115; x <= -111; x++) for (int z = 135; z <= 137; z++) if (z > 135 || Math.abs(x + 113) < 2) w.set(x, 64, z, z > 135 && Math.abs(x + 113) < 2 ? "pink_wool_slab" : "smooth_quartz_slab"); w.set(-115, 64, 135, "lantern"); w.set(-111, 64, 135, "lantern");
        SceneProps b = q.shift(1.9, .7, 1.1, 45); Txt.block(g, "lobby_scene", b.x(), b.y(), b.z(), .4, .4, .4, b.yaw(), 0, "pearlescent_froglight", "brightness:{sky:15,block:15},");
        SceneProps c = rig(-112.5, 64, 131.7, 180); for (int k = -1; k <= 1; k++) c.turn(k * 120).put(.26, .62, 0, .05, 1.3, .05, 22, OAK); c.put(0, 1.42, .1, .36, .36, .2, 0, OAK).put(0, 1.42, -.1, .26, .26, .22, 0, "black_wool").put(0, 1.42, -.25, .14, .14, .1, 0, BRASS);
    }
    /** 旧木船花坛：搁在沙上的小艇，船舱里填了土，开满花。 */
    static void boat() {
        flat(-123, 131, -116, 137, 63); if (!spot("旧木船花坛", -122, 133, -117, 135, 4, 0, 1)) return; SceneProps b = rig(-119, 64, 134.5, 7);
        for (int k : new int[]{-1, 1}) { strake(b, k, -2, 1, 2.3, .7, .27, .56, 12, PINE); strake(b, k, -2, 1, 2.42, .83, .79, .56, 12, "warped_planks"); } b.put(-1.98, .54, 0, .08, 1.04, 1.58, 0, PINE).put(2.42, .62, 0, .13, 1.3, .13, -6, OAK).put(-.45, .98, 0, 3.05, .06, 1.5, 0, "coarse_dirt"); b.shift(1.35, 1, 0, 45).put(0, 0, 0, .98, .06, .98, 0, PINE);
        for (int x = -121; x <= -119; x++) w.set(x, 64, 134, "rooted_dirt"); w.set(-121, 65, 134, "rose_bush[half=lower]"); w.set(-121, 66, 134, "rose_bush[half=upper]"); w.set(-120, 65, 134, "peony[half=lower]"); w.set(-120, 66, 134, "peony[half=upper]"); w.set(-119, 65, 134, "oxeye_daisy");
    }
    /** 棕榈树间的吊床：珊瑚与象牙白相间，留着枕头和扣着的书；树下沙面整平，树根垫实。 */
    static void hammock() {
        flat(-108, 129, -105, 132, 63); w.set(-105, 64, 128, "sand"); if (!spot("棕榈吊床", -107, 129, -105, 132, 3, 0, 0)) return; double len = Math.hypot(2, 4); int n = 8; SceneProps q = rig(-104.5, 64, 129, -116.57); double[] u = new double[n + 1], v = new double[n + 1]; for (int i = 0; i <= n; i++) { u[i] = len * i / n; v[i] = 1.6 - 3.4 * i / n * (1 - i / (double) n); }
        for (int i = 0; i < n; i++) { double du = u[i + 1] - u[i], dv = v[i + 1] - v[i]; boolean rope = i == 0 || i == n - 1; q.put((u[i] + u[i + 1]) / 2, (v[i] + v[i + 1]) / 2, 0, Math.hypot(du, dv) + .02, .05, rope ? .1 : .95, Math.toDegrees(Math.atan2(dv, du)), rope ? "stripped_oak_wood" : i % 2 == 0 ? WHITE : CORAL); }
        q.put(1.05, 1.1, 0, .3, .14, .66, -30, TEAL).put(2.5, .83, .1, .3, .05, .22, 0, "blue_wool");
    }
    /** 拉上河口沙滩的单桅小艇：白帆半张，船尾沙上留着一盏提灯。 */
    static void dinghy() {
        flat(-80, 137, -75, 142, 63); if (!spot("单桅小艇", -80, 138, -75, 141, 4, 0, 1)) return; SceneProps b = rig(-77.4, 64, 139.6, 14); for (int k : new int[]{-1, 1}) strake(b, k, -1.55, .75, 1.95, .64, .32, .56, 13, QUARTZ);
        b.put(-1.52, .34, 0, .07, .54, 1.24, 0, OAK).put(-.35, .42, 0, 2.35, .05, 1.16, 0, PINE).put(.55, 2.7, 0, .08, 4.7, .08, 0, PINE).put(-.4, 1.02, 0, 1.95, .06, .06, 0, PINE); b.shift(1.05, .5, 0, 45).put(0, 0, 0, .8, .05, .8, 0, PINE); w.set(-79, 64, 138, "lantern");
        double x = .5, y = 1.08; b.put(x - .35, y + 1.13, 0, .7, 2.27, .03, 0, WHITE).put(x - .65, y + .57, 0, 1.3, 1.14, .034, 0, WHITE).put(x - .15, y + 1.55, 0, .3, 2.95, .038, 0, WHITE).put(x - .915, y + 1.55, 0, 3.3, .3, .042, 62.2, CORAL);
    }

    // ---------- 大道陆侧与墙头 ----------
    /** 木偶戏台：红白条纹小戏台，幕前是木偶与鳄鱼，草地上摆着两排矮凳。 */
    static void puppets() {
        for (int x = -80; x <= -73; x++) for (int z = 104; z <= 111; z++) if (g.hi(x, z) < 67) SeaKit.ground(g, x, z, 67, "grass_block", "air", "dirt"); if (!spot("木偶戏台", -78, 105, -74, 110, 5, 0, 1)) return;
        for (int x = -77; x <= -75; x++) for (int z = 105; z <= 106; z++) { String c = (x + z & 1) != 0 ? RED : WHITE; w.fill(x, 68, z, x, 69, z, c); if (z == 105) w.set(x, 70, z, "light_blue_wool"); w.set(x, 71, z, x == -76 ? WHITE : RED + "_stairs[facing=" + (x == -77 ? "east" : "west") + "]"); } w.set(-76, 70, 106, "lantern[hanging=true]");
        SceneProps q = rig(-75.5, 70, 106.5, 0).put(0, -.02, .16, 3.16, .08, .9, 0, "dark_oak_planks").put(-1.41, .5, .1, .17, .98, .7, 0, RED).put(1.41, .5, .1, .17, .98, .7, 0, RED);
        q.put(-.72, .24, .2, .42, .44, .26, 0, "blue_wool").put(-.72, .6, .2, .33, .3, .28, 0, "white_terracotta").put(-.72, .8, .2, .26, .26, .22, 45, RED).put(-.52, .58, .2, .16, .1, .1, -12, CORAL).put(.82, .24, .2, .38, .46, .26, 0, "lime_wool").put(.62, .62, .2, .66, .14, .24, -16, "lime_wool").put(.6, .45, .2, .58, .1, .22, 6, "lime_wool").put(.84, .76, .2, .11, .11, .27, 0, WHITE);
        w.fill(-77, 68, 108, -75, 68, 108, "spruce_slab"); w.fill(-78, 68, 110, -76, 68, 110, "spruce_slab");
    }
    /** 气象柱：石座上的白柱嵌着圆钟与温度计，铜绿顶上立着鱼形风向标。 */
    static void weather() {
        if (!spot("气象柱", 37, 107, 39, 109, 5, 0, 0)) return; w.fill(37, 68, 107, 39, 68, 109, "smooth_sandstone_slab"); w.set(38, 68, 108, "cut_sandstone"); w.fill(38, 69, 108, 38, 70, 108, QUARTZ); w.set(38, 71, 108, ROOF + "_slab"); Txt.frame(w, 38, 70, 109, "south", "{id:\"minecraft:clock\",count:1}", true);
        SceneProps q = rig(38.5, 69, 108.5, 0).put(0, 2.02, 0, 1.36, .1, 1.36, 0, ROOF).put(0, .5, .51, .24, .84, .05, 0, BRASS).put(0, .5, .53, .15, .73, .05, 0, WHITE).put(0, .37, .55, .05, .42, .04, 0, "red_concrete").put(0, 2.85, 0, .05, .8, .05, 0, BRASS);
        q.shift(0, 3.2, 0, 35).put(0, 0, 0, .7, .22, .06, 0, GREEN).put(.42, 0, 0, .2, .2, .062, 45, GREEN).put(-.42, 0, 0, .24, .24, .062, 45, GREEN);
    }
    /** 船钟：石台上的铜绿小檐下挂着一口铜钟，垂着打了红结的拉绳，过路的孩子都要敲一下。 */
    static void bell() {
        if (!spot("船钟", -27, 107, -25, 108, 4, 0, 1)) return; for (int x = -27; x <= -25; x++) for (int z = 107; z <= 108; z++) SeaKit.ground(g, x, z, 67, "cut_sandstone", "air", "dirt"); for (int x : new int[]{-27, -25}) { w.fill(x, 68, 107, x, 69, 107, "pale_oak_fence"); w.set(x, 70, 107, ROOF + "_stairs[facing=" + (x == -27 ? "east" : "west") + "]"); } w.set(-26, 70, 107, ROOF); w.set(-26, 71, 107, ROOF + "_slab"); w.set(-26, 69, 107, "bell[attachment=ceiling,facing=south]"); rig(-25.5, 68, 107.5, 0).bar(0, 1.7, 0, .6, 0, .03, WHITE).put(0, .56, 0, .1, .13, .1, 0, RED);
    }
    /** 海堤墙头的盆花：两三盆一处，花色各不相同。 */
    static void pots() {
        String[][] c = {{"-40", "123", "pink_tulip", "azure_bluet"}, {"-15", "122", "poppy", "oxeye_daisy"}, {"31", "122", "orange_tulip", "white_tulip"}, {"44", "122", "allium", "pink_tulip", "azure_bluet"}, {"74", "122", "red_tulip", "oxeye_daisy"}};
        for (String[] q : c) for (int i = 2, z = Integer.parseInt(q[1]); i < q.length; i++) for (int x = Integer.parseInt(q[0]) + i - 1, y = 68; y <= 69; y++) if (G.name(g.get(x, y, z)).equals("sandstone_wall") && g.air(x, y + 1, z) && !Board.faces(x, y + 1, z)) w.set(x, y + 1, z, "potted_" + q[i]);
    }

    // ---------- 观海凸台 ----------
    /** 黄铜望远镜：立在凸台栏前，对准摩天轮。 */
    static void telescope() {
        if (!deck("黄铜望远镜", -71, 124, -69, 125, 4)) return; double r = 10.5, c = Math.cos(Math.toRadians(r)), s = Math.sin(Math.toRadians(r)), u = 1.4;
        SceneProps q = rig(-69.5, 68, 125.3, -48.8).disc(.05, .32, .1, ROOF).disc(.14, .19, .08, ROOF).put(0, .62, 0, .14, 1.02, .14, 0, GREEN).put(0, 1.18, 0, .24, .12, .3, 0, BRASS);
        for (int k : new int[]{-1, 1}) q.put(0, 1.34, .16 * k, .14, .3, .05, 0, GREEN); double[][] a = {{.16, .78, .25}, {.56, .1, .32}, {-.24, .07, .3}, {-.46, .4, .16}, {-.69, .08, .22}}; String[] m = {COPPER, BRASS, BRASS, BRASS, BLACK};
        for (int i = 0; i < 5; i++) q.put(a[i][0] * c, u + a[i][0] * s, 0, a[i][1], a[i][2], a[i][2], r, m[i]);
    }
    /** 画家的写生架：画的是海湾里的摩天轮，调色板搁在小凳上。 */
    static void easel() {
        if (!deck("画家写生架", -51, 123, -49, 125, 3)) return;
        SceneProps q = rig(-49.35, 68, 124.75, -142).put(-.27, .85, .02, .05, 1.72, .05, -8, PINE).put(.27, .85, .02, .05, 1.72, .05, 8, PINE).put(0, 1.17, .07, .96, .8, .04, 0, WHITE).put(0, 1.29, .094, .84, .44, .012, 0, "light_blue_wool").put(0, .93, .095, .84, .26, .012, 0, TEAL);
        q.turn(90).put(.3, .8, 0, .05, 1.7, .05, 19, PINE); q.put(.1, 1.24, .1, .34, .34, .012, 0, "pink_wool").put(.1, 1.24, .101, .34, .34, .013, 45, "pink_wool").put(.1, 1.24, .102, .2, .2, .016, 22, "light_blue_wool"); stool(rig(-50.3, 68, 123.6, 30), CORAL).disc(.51, .17, .03, BIRCH);
    }
    /** 海鸥偷薯条：椅背上翻倒的纸筒，海鸥站在一旁低头打量。 */
    static void gull() {
        for (int x = 81; x <= 82; x++) if (!G.name(g.get(x, 68, 123)).endsWith("_stairs") || !g.air(x, 69, 123) || Board.faces(x, 69, 123)) return; rig(81.5, 69, 123.25, 12).gull();
        rig(82.38, 69, 123.27, 194).put(0, .07, 0, .22, .14, .14, 0, RED).put(-.07, .07, 0, .07, .145, .145, 0, WHITE).put(.17, .05, .03, .16, .03, .03, 6, YELLOW).put(.2, .09, -.03, .16, .03, .03, -12, YELLOW);
    }

    // ---------- 沙滩与栈桥 ----------
    /** 沙滩篝火：三根浮木围着火堆，吉他靠在木头上，还有一条披过的毯子。 */
    static void bonfire() {
        if (!spot("沙滩篝火", -41, 145, -35, 148, 3, 0, 1)) return; w.set(-38, 62, 147, "gravel"); w.set(-38, 63, 147, "campfire[lit=true,signal_fire=false]"); w.set(-41, 63, 145, "lantern"); String a = "stripped_acacia_wood";
        rig(-37.4, 63, 145.35, 3).put(0, .19, 0, 2.7, .38, .38, 0, PINE).put(.55, .22, 0, .62, .42, .44, 0, TEAL); rig(-40.2, 63, 147.4, 80).put(0, .18, 0, 2, .36, .36, 0, PINE); rig(-35.3, 63, 147.3, 101).put(0, .17, 0, 1.7, .34, .34, 0, PINE);
        rig(-38.2, 63, 145.6, -8).put(0, .22, .1, .42, .36, .1, 0, a).put(0, .5, .1, .32, .26, .1, 0, a).put(0, .36, .155, .12, .12, .012, 45, BLACK).put(0, .9, .1, .07, .66, .05, 0, OAK).put(0, 1.27, .1, .13, .14, .05, 0, OAK);
    }
    /** 冲脚池：沙滩台阶旁的石柱上伸出两只铜水龙头，八边小池接着水，池前铺木踏板，摆着拖鞋，柱上搭着毛巾，池边一盏提灯。 */
    static void footwash() {
        flat(-22, 129, -20, 131, 64); if (!spot("冲脚池", -22, 129, -20, 131, 3, 0, 0)) return; w.fill(-22, 64, 129, -20, 64, 131, "smooth_sandstone"); w.set(-21, 65, 130, "sandstone_wall"); w.set(-20, 65, 129, "lantern");
        SceneProps q = rig(-20.5, 65, 130.5, -90).disc(.08, .7, .16, "cut_sandstone").disc(.162, .57, .02, "light_blue_concrete_powder").disc(1.04, .36, .09, ROOF); for (int i = 0; i < 4; i++) q.put(0, .03, .84 + i * .19, 1.7, .05, .15, 0, PINE);
        for (int i = 0; i < 2; i++) q.turn(i * 90).put(0, .66, .34, .06, .06, .2, 0, COPPER).put(0, .59, .42, .055, .16, .055, 0, COPPER).put(0, .72, .34, .18, .035, .035, 0, COPPER); q.put(0, .34, .42, .025, .36, .025, 0, "light_blue_stained_glass").put(-.3, .72, 0, .04, .56, .36, 0, CORAL);
        q.shift(1.12, 0, 1.1, 12).put(-.07, .025, 0, .1, .04, .27, 0, TEAL).put(.08, .025, .04, .1, .04, .27, 0, TEAL);
    }
    /** 观海秋千椅：青白条纹顶篷下的双人椅，靠垫还歪着。 */
    static void swing() {
        if (!spot("观海秋千椅", -10, 135, -6, 137, 5, 0, 0)) return; for (int x : new int[]{-10, -6}) w.fill(x, 64, 136, x, 66, 136, "pale_oak_fence"); for (int x = -10; x <= -6; x++) for (int z = 135; z <= 137; z++) w.set(x, 67, z, (x & 1) == 0 ? "white_wool_slab" : "cyan_wool_slab");
        SceneProps q = rig(-7.5, 64, 136.5, 0).put(0, .5, 0, 2.3, .08, .62, 0, PINE).put(0, .86, -.3, 2.3, .5, .06, 0, PINE); for (int k : new int[]{-1, 1}) q.put(1.1 * k, 1.75, .26, .04, 2.5, .04, 0, WHITE).put(1.1 * k, 1.75, -.28, .04, 2.5, .04, 0, WHITE).put(.62 * k, .76, -.17, .5, .42, .15, 8 * k, k < 0 ? TEAL : CORAL);
    }
    /** 栈桥口的柠檬水推车：左右两只木辐条轮架着车身，黄白条纹顶篷，台面摆着柠檬水罐和一筐柠檬。 */
    static void lemonade() {
        if (!deck("柠檬水推车", 5, 125, 8, 126, 4)) return; for (int x = 5; x <= 7; x++) w.set(x, 68, 125, (x & 1) != 0 ? "yellow_wool_slab" : "white_wool_slab");
        SceneProps q = rig(6.5, 66, 125.72, 0).put(0, .8, 0, 1.62, .52, .74, 0, QUARTZ).put(0, .93, 0, 1.64, .13, .76, 0, YELLOW).put(0, 1.09, 0, 1.92, .06, .9, 0, BIRCH).put(0, .47, 0, 1.78, .06, .06, 0, OAK);
        for (int k : new int[]{-1, 1}) { q.shift(.88 * k, 0, 0, 90).wheel(0, .47, 0, .47, .08, .07, "dark_oak_planks", "stripped_oak_wood", COPPER); q.put(.72 * k, 1.56, -.08, .06, .9, .06, 0, OAK).put(.55 * k, .28, -.28, .07, .56, .07, 0, OAK).put(.5 * k, .98, -.52, .05, .05, .3, 0, OAK); }
        q.put(-.45, 1.31, .1, .25, .38, .25, 0, "yellow_stained_glass").put(.38, 1.17, .12, .5, .1, .36, 0, PINE).put(.38, 1.22, .12, .42, .1, .28, 0, YELLOW);
    }
    /** 栈桥上的钓鱼位：鱼竿搭在栏杆上，折凳与渔具箱还在，一只海鸥落在栏杆上盯着水桶。凳桶所在的桥面留一层微光，冬日版不积雪。 */
    static void angler() {
        if (!pier(2, 154, 3, 156, 65, 4)) return; w.fill(2, 66, 154, 3, 66, 156, "light[level=8]"); SceneProps q = rig(2.75, 66, 155.4, 0); stool(q, RED).put(1.45, 1.4, 0, 3.3, .035, .035, 36, OAK).put(2.78, -.25, 0, .012, 5.2, .012, 0, WHITE).put(2.78, -2.96, 0, .11, .14, .11, 0, "red_concrete").put(.45, .1, -.85, .44, .2, .26, 0, "waxed_weathered_copper").put(.45, .28, -.97, .44, .22, .03, 0, "waxed_weathered_copper");
        q.shift(.55, 0, .95, 0).disc(.17, .17, .34, "iron_block").disc(.345, .14, .02, "light_blue_concrete_powder"); if (G.name(g.get(4, 66, 157)).endsWith("_fence") && g.air(4, 67, 157)) rig(4.5, 67, 157.5, 136).gull();
    }
    /** 鱼形风筝与沙堡：黄鱼风筝拖着三条长彩尾，线系在沙堡旁的小桶上，铲子丢在一边，沙里插着几支蜡烛。 */
    static void kite() {
        if (!spot("鱼形风筝与沙堡", 12, 138, 15, 142, 4, 0, 0)) return; w.set(15, 64, 141, "candle[candles=3,lit=true]"); SceneProps s = rig(13.2, 64, 140.2, 15).castle(), b = s.shift(1.35, 0, .55, 0).disc(.13, .14, .26, RED).disc(.27, .17, .04, WHITE); s.put(-.45, .03, 1.3, .5, .04, .05, 0, YELLOW).put(-.67, .04, 1.3, .2, .05, .17, 0, YELLOW);
        double dx = 17 - b.x(), dz = 133 - b.z(), dy = 72.4 - b.y() - .29, h = Math.hypot(dx, dz), yaw = Math.toDegrees(Math.atan2(-dz, dx)), a = Math.toRadians(28), c = Math.cos(a), e = Math.sin(a); rig(b.x(), b.y() + .29, b.z(), yaw).bar(0, 0, h, dy, 0, .016, WHITE);
        SceneProps k = rig(17, 72.4, 133, yaw - 90); double[][] p = {{0, 0, 1.2, .74, .03, 0}, {.6, 0, .523, .523, .032, 45}, {-.6, 0, .523, .523, .034, 45}, {.03, 0, .83, .83, .02, 45}, {-1.24, .17, .63, .23, .024, -32}, {-1.24, -.17, .63, .23, .026, 32}, {.14, 0, .2, .74, .046, 0}, {.67, .08, .13, .13, .07, 0}}; String[] m = {YELLOW, YELLOW, YELLOW, RED, RED, RED, WHITE, BLACK}, tail = {TEAL, WHITE, RED};
        for (int i = 0; i < 8; i++) k.put(p[i][0] * c - p[i][1] * e, p[i][0] * e + p[i][1] * c, 0, p[i][2], p[i][3], p[i][4], 28 + p[i][5], m[i]);
        for (int i = 0; i < 3; i++) { double l = 2.6 - i * .4, d = Math.toRadians(10 + i * 14); k.bar(-1.27 * c, -1.27 * e, -1.27 * c - l * Math.sin(d), -1.27 * e - l * Math.cos(d), i * .03, .09, tail[i]); }
    }
    /** 沙滩淋浴：白木格栅前立着铜管花洒，挂着两条浴巾，脚下是木踏板。 */
    static void shower() {
        flat(55, 126, 56, 130, 64); if (!spot("沙滩淋浴", 55, 127, 56, 129, 4, 0, 0)) return; w.fill(55, 64, 127, 56, 64, 129, "stripped_pale_oak_log[axis=x]"); for (int z = 127; z <= 129; z++) for (int y = 65; y <= 66; y++) w.flap(55, y, z, "pale_oak", "east");
        rig(55.25, 65, 128.5, 90).put(0, 1.2, 0, .07, 2.4, .07, 0, COPPER).put(0, 2.38, .3, .06, .06, .62, 0, COPPER).put(0, 1.05, .08, .16, .16, .05, 45, RED).put(-1, 1.62, 0, .5, .66, .05, 0, TEAL).put(1, 1.56, 0, .5, .78, .05, 0, WHITE); rig(55.85, 65, 128.5, 90).disc(2.3, .17, .06, COPPER);
    }
}
