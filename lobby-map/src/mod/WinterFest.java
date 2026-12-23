package mod;

import lobby.*;

/** 冬日市集：草坪中央的圣诞树与四件礼物，三面对称的六间木屋摊位，以及天上的雪橇。沿用节庆草坪的环道与舞台。 */
final class WinterFest {
    static G g; static final int Y = 83, CX = 102, CZ = -74;
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }

    static void build(G gg) {
        g = gg; clear(); tree(); for (int s = 0; s < 2; s++) { chalet(Pen.site(g, CX - 7 + 14 * s, Y, CZ - 12, "south"), "red", s); chalet(Pen.site(g, CX + 15, Y, CZ - 5 + 10 * s, "west"), "green", 2 + s); chalet(Pen.site(g, CX - 7 + 14 * s, Y, CZ + 12, "north"), "light_blue", 4 + s); } sleigh(Pen.site(g, 118, 108, -56, "north"));
        Meta.add("festival", "圣诞树广场", 84.5, 84, -73.5, -90, "树高 40 格，树下礼物可换成插件领奖点"); Meta.add("shop", "冬日市集", 102.5, 84, -52.5, 180, "六间木屋摊位环绕圣诞树");
    }
    /** 环道以内铺成平整的雪地。 */
    static void clear() { for (int x = CX - 24; x <= CX + 24; x++) for (int z = CZ - 21; z <= CZ + 21; z++) if (Festival.d(x, z) <= -2.2) { put(x, Y + 1, z, "air"); put(x, Y, z, "snow_block"); } }

    // ---------- 圣诞树 ----------
    static double radius(double t) { double tier = (t * 6) % 1; return (1 - t) * 7.8 + 1 + (.5 - tier) * 2.2 * (1 - t * .6); }
    static void tree() {
        int b = Y + 6, H = 32; for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double r = Math.hypot(x, z); if (r > 6.7) continue; put(CX + x, Y + 1, CZ + z, r > 5.7 ? "smooth_quartz" : "snow_block"); if (r > 5.7) put(CX + x, Y + 2, CZ + z, (Math.round(Math.toDegrees(Math.atan2(z, x)) / 15) & 1) == 0 ? "red_wool_slab" : "white_wool_slab"); }
        for (int y = Y + 1; y <= b + 26; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < (y < b + 4 ? 1.9 : 1.2)) put(CX + x, y, CZ + z, "spruce_log[axis=y]");
        String[] orn = {"red_concrete", "gold_block", "ochre_froglight", "red_concrete", "light_blue_concrete", "pearlescent_froglight", "gold_block", "white_concrete"};
        for (int i = 0; i <= H; i++) { double R = radius(i / (H + 1.0)); int y = b + i; for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double r = Math.hypot(x, z) + G.noise(x * .7, y * .7, z * .7, 521) * .5; if (r > R || g.get(CX + x, y, CZ + z).toString().contains("log")) continue; double a = Math.atan2(z, x), h = ((a / (Math.PI * 2) + i * .155) % 1 + 1) % 1; boolean shell = r > R - 1.1; String s = "spruce_leaves"; if (shell && h < .5 / Math.max(2.2, R)) s = i % 2 == 0 ? "ochre_froglight" : "gold_block"; else if (shell && G.rnd(x, y, z, 522) < .075) s = orn[G.hash(x, y, z, 523) % orn.length]; put(CX + x, y, CZ + z, s); } }
        for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) for (int y = b; y <= b + H; y++) if (G.name(g.get(CX + x, y, CZ + z)).equals("spruce_leaves") && g.air(CX + x, y + 1, CZ + z) && G.rnd(x, y, z, 524) < .72) put(CX + x, y + 1, CZ + z, "snow[layers=" + (1 + G.hash(x, y, z, 525) % 2) + "]");
        String[] star = {"...G...", "...G...", "GGGLGGG", ".GGGGG.", "..GGG..", ".GG.GG.", ".G...G."}; int top = b + H + 7; for (int r = 0; r < 7; r++) for (int c = 0; c < 7; c++) { char q = star[r].charAt(c); if (q == '.') continue; String s = q == 'L' || r == 3 && c == 3 ? "ochre_froglight" : "gold_block"; put(CX + c - 3, top - r, CZ, s); put(CX, top - r, CZ + c - 3, s); }
        // 树下：四角各一件礼物，底层枝条垂下八盏灯
        for (int k = 0; k < 4; k++) gift(CX + (k < 2 ? -3 : 3), Y + 2, CZ + (k % 2 == 0 ? -3 : 3), k % 3 == 0 ? "red_wool" : "green_wool", "white_wool", k % 3 == 0 ? 3 : 2); for (int k = 0; k < 8; k++) { double a = Math.toRadians(22.5 + 45 * k); int x = CX + (int) Math.round(Math.cos(a) * 7.4), z = CZ + (int) Math.round(Math.sin(a) * 7.4); put(x, b, z, "gold_block"); put(x, b - 1, z, "lantern[hanging=true]"); }
    }
    /** 小圣诞树：y 为所立地面，r 为自下而上每层枝叶的半径。每段伞沿四面亮灯、四角挂红球，左右前后都对称。 */
    static void pine(int x, int y, int z, double... r) {
        int h = r.length + 2; for (int i = 1; i < h; i++) put(x, y + i, z, "spruce_log[axis=y]"); for (int i = 0; i < r.length; i++) { int n = (int) r[i]; boolean rim = i == 0 || r[i] > r[i - 1]; for (int a = -n; a <= n; a++) for (int b = -n; b <= n; b++) { int p = Math.max(Math.abs(a), Math.abs(b)), q = Math.min(Math.abs(a), Math.abs(b)); if (p == 0 || Math.hypot(a, b) > r[i]) continue; put(x + a, y + 2 + i, z + b, rim && q == 0 && p == n ? "ochre_froglight" : rim && p == q && Math.hypot(p + 1, p + 1) > r[i] ? "red_concrete" : "spruce_leaves"); if (i == r.length - 1 || Math.hypot(a, b) > r[i + 1]) put(x + a, y + 3 + i, z + b, "snow[layers=1]"); } }
        put(x, y + h, z, "gold_block"); put(x, y + h + 1, z, "ochre_froglight");
    }
    /** 礼物盒：三格见方，十字丝带与蝴蝶结；(x, z) 为中心。 */
    static void gift(int x, int y, int z, String box, String rib, int h) {
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int i = 0; i < h; i++) put(x + a, y + i, z + b, a == 0 || b == 0 ? rib : box); put(x, y + h, z, rib); for (int s = -1; s <= 1; s += 2) put(x + s, y + h, z, rib + "_stairs[facing=" + (s < 0 ? "east" : "west") + "]");
    }

    // ---------- 市集木屋 ----------
    /** 每间只卖一种货，每面台面摆三件。 */
    static final String[] SHOP = {"cake|cake|cake", "waxed_copper_golem_statue[facing=south]|waxed_copper_golem_statue[facing=south]|waxed_copper_golem_statue[facing=south]", "red_candle[candles=4,lit=true]|white_candle[candles=4,lit=true]|green_candle[candles=4,lit=true]", "lantern|soul_lantern|lantern", "red_wool_slab|white_wool_slab|green_wool_slab", "potted_spruce_sapling|potted_spruce_sapling|potted_spruce_sapling"};
    /** 木屋摊位：宽五深四，前后两面都是整条台面与条纹篷，从环道和从圣诞树下看去一样；c 为篷布颜色，四个檐角各挂一盏灯。 */
    static void chalet(Pen p, String c, int i) {
        for (int x = -3; x <= 3; x++) for (int z = -4; z <= 1; z++) for (int y = 1; y <= 7; y++) p.set(x, y, z, "air"); p.fill(-2, 0, -3, 2, 0, 0, "spruce_planks"); for (int x : new int[]{-2, 2}) { for (int z : new int[]{-3, 0}) p.fill(x, 1, z, x, 3, z, "stripped_dark_oak_log[axis=y]"); p.fill(x, 1, -2, x, 5, -1, "spruce_planks"); } p.fill(-1, 1, -3, 1, 1, 0, "stripped_spruce_log[axis=x]"); for (int z : new int[]{-3, 0}) p.fill(-2, 4, z, 2, 4, z, "stripped_dark_oak_log[axis=x]");
        for (int x = -3; x <= 3; x++) { String f = (x & 1) == 0 ? c : "white"; p.set(x, 4, 1, f + "_wool_stairs[facing=north]"); p.set(x, 5, 0, f + "_wool_stairs[facing=north]"); p.set(x, 6, -1, "white_wool_stairs[facing=north]"); p.set(x, 6, -2, "white_wool_stairs[facing=south]"); p.set(x, 5, -3, f + "_wool_stairs[facing=south]"); p.set(x, 4, -4, f + "_wool_stairs[facing=south]"); }
        for (int z = -2; z <= -1; z++) p.set(0, 4, z, "ochre_froglight"); for (int s = -1; s <= 1; s += 2) for (int z : new int[]{-4, 1}) p.set(2 * s, 3, z, "lantern[hanging=true]"); String[] t = SHOP[i].split("\\|"); for (int x = -1; x <= 1; x++) { p.set(x, 2, 0, t[x + 1]); p.set(x, 2, -3, t[x + 1].replace("south", "north")); } p.markRect(-3, -4, 3, 1, G.BUILD);
    }

    /** 绕树飞行的雪橇与两对驯鹿，朝向画笔正面，前方渐高，身后拖着雪云。 */
    static void sleigh(Pen p) {
        for (int x : new int[]{-1, 1}) for (int z = -3; z <= 3; z++) p.set(x, 1, z, z == 3 ? "gold_block" : "waxed_cut_copper_slab"); for (int z = -3; z <= 2; z++) for (int x = -1; x <= 1; x++) { p.set(x, 2, z, x == 0 ? "red_wool" : "red_concrete"); boolean side = Math.abs(x) == 1; if (z == -3) { p.set(x, 3, z, "red_concrete"); p.set(x, 4, z, side ? "gold_block" : "red_concrete"); } else if (side && z < 2) p.set(x, 3, z, z == 1 ? "red_concrete_slab" : "red_concrete"); } p.set(0, 3, 2, "red_concrete_stairs[facing=north]"); for (int x : new int[]{-1, 1}) p.set(x, 3, 2, "gold_block"); p.set(0, 3, -2, "red_wool_stairs[facing=north]"); p.set(0, 3, 0, "brown_wool"); p.set(0, 4, 0, "brown_wool_slab"); p.set(0, 3, -1, "air"); for (int x : new int[]{-1, 1}) p.set(x, 1, 4, "gold_block");
        for (int k = 0; k < 2; k++) for (int x : new int[]{-1, 1}) { int z = 6 + k * 4, h = 1 + k; for (int q = 0; q <= 1; q++) { p.set(x, h + 1, z + q, "dark_oak_fence"); p.set(x, h + 2, z + q, "brown_terracotta"); } p.set(x, h + 3, z + 1, "brown_terracotta"); p.set(x, h + 4, z + 1, "brown_wool"); p.set(x, h + 5, z + 1, "spruce_fence"); p.set(x, h + 4, z + 2, k == 1 && x == 1 ? "red_wool_slab[type=top]" : "brown_wool_slab[type=top]"); } for (int z = 5; z <= 10; z++) p.set(0, z < 8 ? 3 : 4, z, "iron_chain[axis=z]");
        for (int z = -4; z >= -15; z--) for (int x = -2; x <= 2; x++) for (int y = -1; y <= 2; y++) { double q = Math.hypot(x, y - .5 + (z + 4) * .12) / (2.4 + z * .09); if (q < 1 && G.rnd(p.wx(x, z), y, p.wz(x, z), 528) < .62 + z * .025) p.set(x, y + Math.floorDiv(z + 4, 4), z, G.rnd(x, y, z, 529) < .12 ? "pearlescent_froglight" : "snow_block"); }
    }
}
