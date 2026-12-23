package lobby;

import java.util.*;

/** 建筑构件库：屋顶、门窗、阳台、遮阳篷、家具与街道设施。全部使用 Pen 局部坐标（正面朝 +Z）。 */
public final class Kit {
    // ---------- 瓦材 ----------
    /** 由多种同色系材料混合的瓦面，如 "acacia*4|waxed_cut_copper*2"。 */
    public static final class Tile {
        final String[] n; final String[] w; final Map<String, String> c = new HashMap<>();
        public Tile(String spec) { String[] p = spec.split("\\|"); n = new String[p.length]; w = new String[p.length]; for (int i = 0; i < p.length; i++) { int s = p[i].indexOf('*'); n[i] = s < 0 ? p[i] : p[i].substring(0, s); w[i] = s < 0 ? "" : p[i].substring(s); } }
        String mk(String key, java.util.function.Function<String, String> f) { return c.computeIfAbsent(key, k -> { StringBuilder b = new StringBuilder(n.length > 1 ? "~" : ""); for (int i = 0; i < n.length; i++) b.append(i > 0 ? "|" : "").append(f.apply(n[i])).append(n.length > 1 ? w[i] : ""); return b.toString(); }); }
        public String stair(String facing, boolean top) { return mk("s" + facing + top, q -> q + "_stairs[facing=" + facing + (top ? ",half=top]" : "]")); }
        public String slab(String type) { return mk("l" + type, q -> q + "_slab[type=" + type + "]"); }
        public String full() { return mk("f", Kit::full); }
    }
    /** 台阶/楼梯基名对应的完整方块名。 */
    public static String full(String b) { for (String q : new String[]{b, b + "s", b + "_planks", b + "_block"}) if (G.exists(q)) return q; throw new IllegalArgumentException(b); }
    public static final Tile TERRA = new Tile("acacia*4|waxed_cut_copper*2.4|granite"), RUST = new Tile("waxed_cut_copper*3|brick*2|acacia*1.5"), CLAY = new Tile("brick*3|granite*2|mangrove"), TEAL = new Tile("waxed_oxidized_cut_copper*4|waxed_weathered_cut_copper"), SLATE = new Tile("deepslate_tile*3|polished_deepslate"), THATCH = new Tile("spruce*3|dark_oak"), PINK = new Tile("cherry*3|polished_granite");

    // ---------- 屋顶 ----------
    /** 坡屋顶。墙体外轮廓 x1..x2, z1..z2，y 为墙顶之上第一层；alongX=true 时屋脊沿 x 方向；ov 为出檐；wall 为山墙材料（null 不砌）。 */
    public static void gable(Pen p, int x1, int z1, int x2, int z2, int y, Tile t, boolean alongX, int ov, String wall) {
        int a1 = alongX ? z1 : x1, a2 = alongX ? z2 : x2, b1 = (alongX ? x1 : z1) - ov, b2 = (alongX ? x2 : z2) + ov;
        for (int i = -ov; ; i++) { int lo = a1 + i, hi = a2 - i; if (lo > hi) break; for (int b = b1; b <= b2; b++) { if (lo == hi) { put(p, alongX, b, y + i, lo, t.slab("bottom")); put(p, alongX, b, y + i - 1, lo, t.full()); } else { put(p, alongX, b, y + i, lo, t.stair(alongX ? "south" : "east", false)); put(p, alongX, b, y + i, hi, t.stair(alongX ? "north" : "west", false)); if (hi - lo == 1) { } } }
            if (wall != null && i >= 0) for (int b : new int[]{b1 + ov, b2 - ov}) for (int a = lo + 1; a < hi; a++) put(p, alongX, b, y + i, a, wall); }
    }
    static void put(Pen p, boolean alongX, int b, int y, int a, String s) { if (alongX) p.set(b, y, a, s); else p.set(a, y, b, s); }
    /** 四坡屋顶，layers 限制层数（到顶后收为平台）。返回顶层 y。 */
    public static int hip(Pen p, int x1, int z1, int x2, int z2, int y, Tile t, int ov, int layers) {
        int i = -ov; for (; i < layers; i++) { int ax = x1 + i, bx = x2 - i, az = z1 + i, bz = z2 - i; if (ax > bx || az > bz) return y + i - 1; if (ax == bx || az == bz) { p.fill(ax, y + i - 1, az, bx, y + i - 1, bz, t.full()); p.fill(ax, y + i, az, bx, y + i, bz, t.slab("bottom")); return y + i; } for (int x = ax; x <= bx; x++) { p.set(x, y + i, az, t.stair("south", false)); p.set(x, y + i, bz, t.stair("north", false)); } for (int z = az + 1; z < bz; z++) { p.set(ax, y + i, z, t.stair("east", false)); p.set(bx, y + i, z, t.stair("west", false)); } }
        if (x1 + i <= x2 - i && z1 + i <= z2 - i) p.fill(x1 + i, y + i - 1, z1 + i, x2 - i, y + i - 1, z2 - i, t.full()); return y + i - 1;
    }
    /** 半砖缓坡四坡顶（每格升 0.5）。 */
    public static int lowHip(Pen p, int x1, int z1, int x2, int z2, int y, Tile t, int ov) {
        for (int i = 0; ; i++) { int ax = x1 - ov + i, bx = x2 + ov - i, az = z1 - ov + i, bz = z2 + ov - i; if (ax > bx || az > bz) return y + (i - 1) / 2; boolean half = i % 2 == 0; String s = half ? t.slab("bottom") : t.full(); if (ax == bx || az == bz) { p.fill(ax, y + i / 2, az, bx, y + i / 2, bz, s); return y + i / 2; } p.ring(ax, y + i / 2, az, bx, bz, s); if (half && i > 0) p.ring(ax, y + i / 2 - 1, az, bx, bz, t.full()); }
    }
    /** 单坡顶：自 z1（高）向 z2（低）下降。 */
    public static void shed(Pen p, int x1, int z1, int x2, int z2, int yHigh, Tile t) { for (int z = z1; z <= z2; z++) for (int x = x1; x <= x2; x++) { int i = z - z1; p.set(x, yHigh - i / 2, z, i % 2 == 0 ? t.full() : t.slab("bottom")); if (i % 2 == 1) p.set(x, yHigh - i / 2 - 1, z, t.slab("top")); } }
    /** 圆锥尖顶。 */
    public static void spire(Pen p, double cx, double cz, double r, int y, int h, Tile t, String tip) {
        for (int i = 0; i <= h; i++) { double f = (double) i / h, rr = r * Math.pow(1 - f, 1.12), r2 = r * Math.pow(Math.max(0, 1 - (i + 1.0) / h), 1.12); if (rr < .35) rr = .35; p.tube(cx, y + i, y + i, cz, Math.max(0, r2 - .9), rr, t.full()); }
        if (tip != null) for (int i = 1; i <= 2; i++) p.set((int) Math.round(cx), y + h + i, (int) Math.round(cz), tip);
    }
    /** 半球穹顶。rib 为肋条材料与数量；eye 为顶部开口半径（0 表示封顶）。 */
    public static void dome(Pen p, double cx, int y, double cz, double r, double h, String mat, String rib, int ribs, double eye) {
        int R = (int) Math.ceil(r); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double d = Math.hypot(x, z); if (d > r + .3 || d < eye) continue; for (int i = 0; i <= (int) Math.ceil(h); i++) { double q = Math.sqrt(d * d / (r * r) + (double) i * i / (h * h)), in = Math.sqrt(d * d / ((r - 1.15) * (r - 1.15)) + (double) i * i / ((h - 1.1) * (h - 1.1))); if (q <= 1.02 && in > 1) { double a = Math.atan2(z, x) / Math.PI * ribs / 2, w = Math.abs(a - Math.round(a)) * Math.PI * 2 / ribs * d; p.set((int) Math.round(cx) + x, y + i, (int) Math.round(cz) + z, rib != null && w < (Math.abs(Math.abs(x) - Math.abs(z)) <= 1 && x != 0 && z != 0 ? .75 : .62) ? rib : mat); } } }
    }

    // ---------- 立面 ----------
    static final String LIT = "ochre_froglight";
    /** 普通窗：洞口左下角 (x,y)，宽 w 高 h，墙面 z。玻璃内退一格；back 为窗后衬色，lit 为透光。 */
    public static void window(Pen p, int x, int y, int z, int w, int h, String shutter, boolean lit, String frame) {
        for (int i = -1; i <= w; i++) for (int j = -1; j <= h; j++) { boolean in = i >= 0 && i < w && j >= 0 && j < h; if (in) { p.set(x + i, y + j, z, "air"); p.set(x + i, y + j, z - 1, "glass_pane"); p.set(x + i, y + j, z - 2, lit ? LIT : j == h - 1 ? "white_wool" : "gray_concrete"); } else p.set(x + i, y + j, z - 1, frame); }
        if (shutter != null) for (int j = 0; j < h; j++) { p.set(x - 1, y + j, z + 1, shutter + "_trapdoor[facing=south,open=true]"); p.set(x + w, y + j, z + 1, shutter + "_trapdoor[facing=south,open=true]"); }
    }
    /** 通透窗（可进入建筑）。 */
    public static void glazed(Pen p, int x, int y, int z, int w, int h, String glass) { p.fill(x, y, z, x + w - 1, y + h - 1, z, glass); }
    static final String[] POTS = {"potted_red_tulip", "potted_pink_tulip", "potted_azure_bluet", "potted_cornflower", "potted_allium", "potted_poppy", "potted_oxeye_daisy", "potted_flowering_azalea_bush", "potted_fern", "potted_orange_tulip"};
    /** 窗台花箱：托板 + 盆花。 */
    public static void sill(Pen p, int x, int y, int z, int w, String wood, int seed) { for (int i = 0; i < w; i++) { p.set(x + i, y - 1, z + 1, wood + "_trapdoor[facing=south,half=top]"); if (G.rnd(x + i, y, z + seed, 5) < .8) p.set(x + i, y, z + 1, POTS[G.hash(x + i, y, seed, 6) % POTS.length]); } }
    /** 落叶/攀援花箱：以杜鹃叶作花丛。 */
    public static void flowerBox(Pen p, int x, int y, int z, int w, String wood) { for (int i = 0; i < w; i++) { p.set(x + i, y, z + 1, "azalea_leaves*2|flowering_azalea_leaves*3"); } if (w > 0) for (int i = 0; i < w; i++) p.set(x + i, y, z + 2, wood + "_trapdoor[facing=south,open=true]"); }
    /** 阳台：板在 y（与楼面平齐），宽 x1..x2，外挑 dep。 */
    public static void balcony(Pen p, int x1, int x2, int y, int z, int dep, String slab, String rail) {
        for (int x = x1; x <= x2; x++) for (int q = 1; q <= dep; q++) p.set(x, y, z + q, slab + "_slab[type=top]"); for (int x : new int[]{x1, x2}) p.set(x, y - 1, z + 1, slab + "_stairs[facing=north,half=top]");
        for (int x = x1; x <= x2; x++) p.set(x, y + 1, z + dep, rail); for (int q = 1; q < dep; q++) { p.set(x1, y + 1, z + q, rail); p.set(x2, y + 1, z + q, rail); }
    }
    /** 条纹遮阳篷。y 为贴墙一侧高度。 */
    public static void awning(Pen p, int x1, int x2, int y, int z, int dep, String a, String b) {
        for (int x = x1; x <= x2; x++) { String c = Math.floorMod(x - x1, 2) == 0 ? a : b; if (dep == 1) { p.set(x, y, z + 1, c + "_wool_stairs[facing=north]"); continue; } for (int q = 1; q <= dep; q++) { int dy = (q - 1) / 2; p.set(x, y - dy, z + q, q % 2 == 1 ? c + "_wool_slab[type=top]" : c + "_wool_slab[type=bottom]"); } }
    }
    /** 普通门洞：宽 1 或 2，open=true 表示可进入（门扇敞开）。 */
    public static void door(Pen p, int x, int y, int z, int w, String wood, boolean open) {
        for (int i = 0; i < w; i++) { boolean right = w == 2 ? i == 1 : false; for (int j = 0; j < 2; j++) p.set(x + i, y + j, z, wood + "_door[facing=north,half=" + (j == 0 ? "lower" : "upper") + ",hinge=" + (right ? "right" : "left") + ",open=" + open + "]"); if (!open) for (int j = 0; j < 2; j++) p.set(x + i, y + j, z - 1, "stripped_dark_oak_wood"); }
    }
    /** 壁灯：托架下挂灯笼。 */
    public static void sconce(Pen p, int x, int y, int z, String lamp) { p.set(x, y, z + 1, "dark_oak_fence"); p.set(x, y - 1, z + 1, lamp + "[hanging=true]"); }
    /** 四角护角石与楼层线脚。 */
    public static void quoins(Pen p, int x1, int z1, int x2, int z2, int y1, int y2, String m) { for (int[] c : new int[][]{{x1, z1}, {x2, z1}, {x1, z2}, {x2, z2}}) p.fill(c[0], y1, c[1], c[0], y2, c[1], m); }
    /** 外挑线脚：墙外一圈倒置楼梯。 */
    public static void cornice(Pen p, int x1, int z1, int x2, int z2, int y, String mat) { p.stairRing(x1 - 1, y, z1 - 1, x2 + 1, z2 + 1, mat, "top"); }
    public static void chimney(Pen p, int x, int y, int z, int h, String m) { p.fill(x, y, z, x, y + h - 1, z, m); p.set(x, y + h, z, "campfire[lit=true,signal_fire=false]"); for (String[] d : new String[][]{{"1", "0", "east"}, {"-1", "0", "west"}, {"0", "1", "south"}, {"0", "-1", "north"}}) p.setIfAir(x + Integer.parseInt(d[0]), y + h, z + Integer.parseInt(d[1]), "dark_oak_trapdoor[facing=" + d[2] + ",open=true]"); }
    /** 爬藤：沿墙面随机垂挂。face 为藤蔓依附的墙所在方向。 */
    public static void ivy(Pen p, int x, int yTop, int z, int len, String face) { for (int i = 0; i < len; i++) if (p.air(x, yTop - i, z)) p.set(x, yTop - i, z, "vine[" + face + "=true]"); }

    // ---------- 家具 ----------
    static String opp(String f) { return switch (f) { case "south" -> "north"; case "north" -> "south"; case "east" -> "west"; default -> "east"; }; }
    /** 椅子，look 为就座者朝向。 */
    public static void chair(Pen p, int x, int y, int z, String look, String wood) { p.set(x, y, z, wood + "_stairs[facing=" + opp(look) + "]"); }
    /** 圆桌：柱脚 + 桌面，四周留座。 */
    public static void table(Pen p, int x, int y, int z, String wood) { p.set(x, y, z, wood + "_fence"); p.set(x, y + 1, z, wood + "_pressure_plate"); }
    /** 长桌：半砖桌面与两端桌脚。 */
    public static void longTable(Pen p, int x1, int x2, int y, int z, String wood) { for (int x = x1; x <= x2; x++) p.set(x, y, z, x == x1 || x == x2 ? wood + "_fence" : "air"); for (int x = x1; x <= x2; x++) p.set(x, y + (0), z, x == x1 || x == x2 ? wood + "_stairs[facing=" + (x == x1 ? "west" : "east") + ",half=top]" : wood + "_slab[type=top]"); }
    /** 沙发：x1..x2 一排，两端扶手。 */
    public static void sofa(Pen p, int x1, int x2, int y, int z, String look, String color, String wood) { for (int x = x1; x <= x2; x++) p.set(x, y, z, color + "_wool_stairs[facing=" + opp(look) + "]"); if (wood != null) { p.set(x1 - 1, y, z, wood + "_trapdoor[facing=west,open=true]"); p.set(x2 + 1, y, z, wood + "_trapdoor[facing=east,open=true]"); } }
    public static void rug(Pen p, int x1, int z1, int x2, int z2, int y, String edge, String in) { for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) p.set(x, y, z, (x == x1 || x == x2 || z == z1 || z == z2 ? edge : in) + "_carpet"); }
    /** 吊灯：链条 + 十字灯架。y 为天花板下第一格。 */
    public static void chandelier(Pen p, int x, int y, int z, int chain, String wood, int r) {
        for (int i = 0; i < chain; i++) p.set(x, y - i, z, "iron_chain"); int b = y - chain; p.set(x, b, z, wood + "_fence"); for (int q = 1; q <= r; q++) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { p.set(x + d[0] * q, b, z + d[1] * q, wood + "_fence"); } for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { p.set(x + d[0] * r, b - 1, z + d[1] * r, "lantern[hanging=true]"); p.set(x + d[0] * r, b + 1, z + d[1] * r, "candle[candles=3,lit=true]"); } p.set(x, b - 1, z, "lantern[hanging=true]");
    }
    /** 盆栽大植物。 */
    public static void plant(Pen p, int x, int y, int z, int kind) { switch (kind % 4) { case 0 -> { p.set(x, y, z, "decorated_pot"); p.set(x, y + 1, z, "azalea_leaves"); } case 1 -> { p.set(x, y, z, "composter[level=8]"); p.set(x, y + 1, z, "flowering_azalea_leaves"); p.set(x, y + 2, z, "azalea_leaves"); } case 2 -> { p.set(x, y, z, "mud_brick_wall"); p.set(x, y + 1, z, "potted_fern"); } default -> { p.set(x, y, z, "moss_block"); p.set(x, y + 1, z, "large_fern"); p.set(x, y + 2, z, "large_fern[half=upper]"); for (String[] d : new String[][]{{"1", "0", "east"}, {"-1", "0", "west"}, {"0", "1", "south"}, {"0", "-1", "north"}}) p.setIfAir(x + Integer.parseInt(d[0]), y, z + Integer.parseInt(d[1]), "spruce_trapdoor[facing=" + d[2] + ",open=true]"); } } }
    public static void bookcase(Pen p, int x1, int x2, int y1, int y2, int z) { p.fill(x1, y1, z, x2, y2, z, "bookshelf*5|chiseled_bookshelf[facing=south,slot_0_occupied=true,slot_1_occupied=true,slot_3_occupied=true,slot_4_occupied=true]*1.4"); }

    // ---------- 街道设施 ----------
    /** 路灯，style 0 单臂 1 双臂 2 庭院矮灯。 */
    public static void lamp(Pen p, int x, int y, int z, int style) {
        if (style == 2) { p.set(x, y, z, "cut_sandstone"); p.set(x, y + 1, z, "sandstone_wall"); p.set(x, y + 2, z, "lantern"); return; }
        p.set(x, y, z, "chiseled_stone_bricks"); p.fill(x, y + 1, z, x, y + 4, z, "dark_oak_fence"); p.set(x, y + 5, z, "dark_oak_fence"); if (style == 1) { p.set(x - 1, y + 5, z, "dark_oak_fence"); p.set(x + 1, y + 5, z, "dark_oak_fence"); p.set(x - 1, y + 4, z, "lantern[hanging=true]"); p.set(x + 1, y + 4, z, "lantern[hanging=true]"); p.set(x, y + 6, z, "waxed_oxidized_lightning_rod"); } else { p.set(x, y + 5, z + 1, "dark_oak_fence"); p.set(x, y + 4, z + 1, "lantern[hanging=true]"); }
    }
    /** 长椅，look 为就座朝向（south/north 沿 x 布置，east/west 沿 z 布置）。 */
    public static void bench(Pen p, int x, int y, int z, int len, String look, String wood) { boolean ax = look.equals("south") || look.equals("north"); for (int i = 0; i < len; i++) p.set(ax ? x + i : x, y, ax ? z : z + i, wood + "_stairs[facing=" + opp(look) + "]"); if (ax) { p.set(x - 1, y, z, wood + "_trapdoor[facing=west,open=true]"); p.set(x + len, y, z, wood + "_trapdoor[facing=east,open=true]"); } else { p.set(x, y, z - 1, wood + "_trapdoor[facing=north,open=true]"); p.set(x, y, z + len, wood + "_trapdoor[facing=south,open=true]"); } }
    /** 矩形花池：石砌边 + 植物，tall 时种小树。 */
    public static void planter(Pen p, int x1, int z1, int x2, int z2, int y, String edge, String plants) { for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { boolean e = x == x1 || x == x2 || z == z1 || z == z2; p.set(x, y, z, e ? edge : "grass_block"); if (!e && plants != null) p.set(x, y + 1, z, plants); } }
    /** 遮阳伞：a、b 两色，沿对角线分成四瓣。 */
    public static void parasol(Pen p, int x, int y, int z, int h, int r, String a, String b) { p.fill(x, y, z, x, y + h - 1, z, "spruce_fence"); for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++) { double d = Math.hypot(i, k); if (d > r + .4) continue; String c = Math.abs(i) >= Math.abs(k) ? a : b; p.set(x + i, y + h, z + k, c + (d > r - .7 ? "_wool_slab[type=bottom]" : "_wool_slab[type=top]")); } p.set(x, y + h, z, a + "_wool"); p.set(x, y + h + 1, z, "spruce_fence"); }
    /** 市集摊位：宽 w（面向 +Z），条纹顶篷，goods 为台面陈列。 */
    public static void stall(Pen p, int x, int y, int z, int w, String a, String b, String wood, String... goods) {
        for (int i : new int[]{0, w - 1}) for (int k : new int[]{0, -2}) p.fill(x + i, y, z + k, x + i, y + 2, z + k, wood + "_fence"); for (int i = 0; i < w; i++) { p.set(x + i, y, z, i == 0 || i == w - 1 ? wood + "_fence" : wood + "_slab[type=top]"); if (i > 0 && i < w - 1) { p.set(x + i, y, z, "barrel[facing=south]"); if (goods.length > 0) p.set(x + i, y + 1, z, goods[(i - 1) % goods.length]); } String c = i % 2 == 0 ? a : b; p.set(x + i, y + 3, z + 1, c + "_wool_slab[type=bottom]"); p.set(x + i, y + 3, z, c + "_wool_slab[type=top]"); p.set(x + i, y + 3, z - 1, c + "_wool"); p.set(x + i, y + 3, z - 2, c + "_wool_slab[type=top]"); p.set(x + i, y + 3, z - 3, c + "_wool_slab[type=bottom]"); } p.set(x + w / 2, y + 2, z - 1, "lantern[hanging=true]");
    }
    /** 绿篱。 */
    public static void hedge(Pen p, int x1, int z1, int x2, int z2, int y, int h) { p.fill(x1, y, z1, x2, y + h - 1, z2, "~azalea_leaves*5|flowering_azalea_leaves*2|oak_leaves*3"); }
}
