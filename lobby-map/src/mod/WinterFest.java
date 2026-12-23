package mod;

import lobby.*;

/** 冬日节庆草坪：中央圣诞树、环形冬日市集、礼物堆与雪橇。沿用节庆草坪的环道与舞台。 */
final class WinterFest {
    static G g; static Pen w; static final int Y = 83, CX = 102, CZ = -74;
    static void put(int x, int y, int z, String s) { g.set(x, y, z, s); }

    static void build(G gg) {
        g = gg; w = new Pen(g, 0, 0, 0); clear(); tree(); int i = 0; for (int x : new int[]{91, 102, 113}) chalet(Pen.site(g, x, Y, -88, "south"), i++); for (int z : new int[]{-82, -66}) chalet(Pen.site(g, 119, Y, z, "west"), i++); for (int x : new int[]{114, 105, 96}) chalet(Pen.site(g, x, Y, -60, "north"), i++);
        stage(); sleigh(Pen.site(g, 116, 108, -57, "west")); int k = 0; for (double a = 20; a < 360; a += 32, k++) { double r = 7.6 + (k % 3) * .8; gift((int) Math.round(CX + Math.cos(Math.toRadians(a)) * r), Y + 1, (int) Math.round(CZ + Math.sin(Math.toRadians(a)) * r), k); }
        Meta.add("festival", "圣诞树广场", 102.5, 84, -61.5, 180, "树高 40 格，树下礼物可换成插件领奖点"); Meta.add("shop", "冬日市集", 102.5, 84, -64.5, 0, "八间木屋摊位环绕圣诞树");
    }
    /** 草坪内圈铺成压实雪地。 */
    static void clear() { for (int x = CX - 24; x <= CX + 24; x++) for (int z = CZ - 21; z <= CZ + 21; z++) { double d = Festival.d(x, z), r = Math.hypot(x - CX, z - CZ); if (d > -2.2) continue; put(x, Y + 1, z, "air"); put(x, Y, z, r < 14.2 ? "~snow_block*5|packed_ice|white_concrete_powder" : "snow_block"); if (r >= 14.2 && G.noise(x * .2, z * .2, 520) > -.1) put(x, Y + 1, z, "snow[layers=1]"); } }

    // ---------- 圣诞树 ----------
    static double radius(double t) { double tier = (t * 6) % 1; return (1 - t) * 10.2 + 1.1 + (.5 - tier) * 2.3 * (1 - t * .6); }
    static void tree() {
        int b = Y + 6, H = 32; for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double r = Math.hypot(x, z); if (r > 6.4) continue; put(CX + x, Y + 1, CZ + z, r > 5.5 ? "smooth_quartz" : "snow_block"); if (r > 5.5) put(CX + x, Y + 2, CZ + z, (x + z & 1) == 0 ? "red_wool_slab" : "white_wool_slab"); }
        for (int y = Y + 1; y <= b + 26; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < (y < b + 4 ? 1.9 : 1.2)) put(CX + x, y, CZ + z, "spruce_log[axis=y]");
        String[] orn = {"red_concrete", "gold_block", "ochre_froglight", "red_concrete", "light_blue_concrete", "pearlescent_froglight", "gold_block", "white_concrete"};
        for (int i = 0; i <= H; i++) { double R = radius(i / (H + 1.0)); int y = b + i; for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) { double r = Math.hypot(x, z) + G.noise(x * .7, y * .7, z * .7, 521) * .5; if (r > R || g.get(CX + x, y, CZ + z).toString().contains("log")) continue; double a = Math.atan2(z, x), h = ((a / (Math.PI * 2) + i * .155) % 1 + 1) % 1; boolean shell = r > R - 1.1; String s = "spruce_leaves"; if (shell && h < .5 / Math.max(2.2, R)) s = i % 2 == 0 ? "ochre_froglight" : "gold_block"; else if (shell && G.rnd(x, y, z, 522) < .075) s = orn[G.hash(x, y, z, 523) % orn.length]; put(CX + x, y, CZ + z, s); } }
        for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) for (int y = b; y <= b + H; y++) if (G.name(g.get(CX + x, y, CZ + z)).equals("spruce_leaves") && g.air(CX + x, y + 1, CZ + z) && G.rnd(x, y, z, 524) < .72) put(CX + x, y + 1, CZ + z, "snow[layers=" + (1 + G.hash(x, y, z, 525) % 2) + "]");
        String[] star = {"...G...", "...G...", "GGGLGGG", ".GGGGG.", "..GGG..", ".GG.GG.", ".G...G."}; int top = b + H + 7; for (int r = 0; r < 7; r++) for (int c = 0; c < 7; c++) { char q = star[r].charAt(c); if (q == '.') continue; String s = q == 'L' || r == 3 && c == 3 ? "ochre_froglight" : "gold_block"; put(CX + c - 3, top - r, CZ, s); put(CX, top - r, CZ + c - 3, s); }
    }
    /** 小圣诞树：y 为所立地面，h 为树高，R 为底层半径。 */
    static void pine(int x, int y, int z, int h, double R) {
        for (int i = 1; i < h; i++) put(x, y + i, z, "spruce_log[axis=y]"); int n = (int) Math.ceil(R + 1); for (int i = 0; i <= h - 3; i++) { double t = i / (h - 2.0), tier = (t * 3) % 1, r = (1 - t) * R + .7 + (.5 - tier) * .9 * (1 - t); for (int a = -n; a <= n; a++) for (int b = -n; b <= n; b++) { double d = Math.hypot(a, b); if (d > r || a == 0 && b == 0) continue; double q = G.rnd(x + a, y + i, z + b, 526); put(x + a, y + 2 + i, z + b, d > r - 1.1 && q < .24 ? q < .1 ? "ochre_froglight" : q < .17 ? "gold_block" : "red_concrete" : "spruce_leaves"); } }
        put(x, y + h, z, "spruce_leaves"); put(x, y + h + 1, z, "ochre_froglight"); for (int a = -n; a <= n; a++) for (int b = -n; b <= n; b++) for (int i = 2; i < h; i++) if (G.name(g.get(x + a, y + i, z + b)).equals("spruce_leaves") && g.air(x + a, y + i + 1, z + b) && G.rnd(a, i, b, 527) < .5) put(x + a, y + i + 1, z + b, "snow[layers=1]");
    }
    /** 礼物盒：两色彩纸与十字丝带。 */
    static void gift(int x, int y, int z, int k) {
        String[][] c = {{"red_wool", "white_wool"}, {"green_wool", "red_wool"}, {"white_wool", "red_wool"}, {"light_blue_wool", "white_wool"}, {"yellow_wool", "green_wool"}, {"lime_wool", "yellow_wool"}, {"magenta_wool", "white_wool"}}; String[] p = c[k % c.length]; int n = k % 3 == 0 ? 3 : 2, h = k % 4 == 1 ? 3 : 2;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) for (int i = 0; i < h; i++) { boolean rib = n == 3 ? a == 1 || b == 1 : a == 0; put(x + a, y + i, z + b, rib ? p[1] : p[0]); } if (n == 3) { put(x + 1, y + h, z + 1, p[1]); for (int[] d : new int[][]{{0, 1}, {2, 1}}) put(x + d[0], y + h, z + d[1], p[1] + "_stairs[facing=" + (d[0] == 0 ? "east" : "west") + "]"); } else put(x, y + h, z + (k & 1), p[1] + "_slab");
    }

    // ---------- 市集木屋 ----------
    static final String[][] SHOP = {{"热可可", "brown_mushroom|", "honey_bottle", "cocoa_beans", "milk_bucket"}, {"姜饼屋", "cake", "cookie", "pumpkin_pie", "cookie"}, {"玻璃彩球", "", "red_stained_glass", "glow_ink_sac", "light_blue_stained_glass"}, {"围巾手套", "", "red_wool", "leather_boots", "white_wool"}, {"木作玩具", "", "oak_boat", "wooden_sword", "music_disc_cat"}, {"糖果铺", "", "sweet_berries", "sugar", "glow_berries"}, {"烤栗子", "", "baked_potato", "bread", "charcoal"}, {"许愿卡", "", "paper", "name_tag", "writable_book"}};
    static void chalet(Pen p, int i) {
        String a = new String[]{"red", "green", "light_blue", "red", "green", "red", "green", "light_blue"}[i]; for (int x = -3; x <= 3; x++) for (int z = -4; z <= 1; z++) for (int y = 1; y <= 7; y++) p.set(x, y, z, "air"); for (int x = -2; x <= 2; x++) for (int z = -3; z <= 0; z++) p.set(x, 0, z, "spruce_planks");
        for (int x : new int[]{-2, 2}) for (int z : new int[]{-3, 0}) p.fill(x, 1, z, x, 3, z, "stripped_dark_oak_log[axis=y]"); p.fill(-1, 1, -3, 1, 3, -3, "spruce_planks"); for (int s = -1; s <= 1; s += 2) { p.fill(2 * s, 1, -2, 2 * s, 1, -1, "spruce_planks"); p.fill(2 * s, 2, -2, 2 * s, 2, -1, "spruce_fence"); p.fill(2 * s, 3, -2, 2 * s, 3, -1, "spruce_slab[type=top]"); }
        p.fill(-1, 1, 0, 0, 1, 0, "barrel[facing=south]"); p.set(1, 1, 0, "spruce_fence_gate[facing=south]"); p.fill(-2, 4, 0, 2, 4, 0, "stripped_dark_oak_log[axis=x]"); p.fill(-2, 4, -3, 2, 4, -3, "stripped_dark_oak_log[axis=x]"); for (int s = -1; s <= 1; s += 2) { p.fill(2 * s, 4, -2, 2 * s, 4, -1, "spruce_planks"); p.set(2 * s, 5, -2, "spruce_planks"); p.set(2 * s, 5, -1, "spruce_planks"); }
        for (int x = -3; x <= 3; x++) { String f = (x & 1) == 0 ? a : "white"; p.set(x, 4, 1, f + "_wool_stairs[facing=north]"); p.set(x, 5, 0, f + "_wool_stairs[facing=north]"); p.set(x, 6, -1, "white_wool_stairs[facing=north]"); p.set(x, 6, -2, "white_wool_stairs[facing=south]"); p.set(x, 5, -3, "white_wool_stairs[facing=south]"); p.set(x, 4, -4, "white_wool_stairs[facing=south]"); }
        for (int x : new int[]{-1, 1}) p.set(x, 3, 0, "lantern[hanging=true]"); p.set(0, 4, -1, "ochre_froglight"); p.set(0, 4, -2, "spruce_planks"); String[] q = SHOP[i]; Txt.shelf(p, 0, 2, -2, "south", "spruce", q[2], q[3], q[4]); p.set(-1, 2, -2, "spruce_slab[type=top]"); p.set(-1, 1, -2, "barrel[facing=up]"); p.set(-1, 3, -2, "potted_spruce_sapling"); p.set(1, 1, -2, "spruce_leaves"); p.set(1, 2, -2, "end_rod");
        switch (i) { case 0 -> { p.set(-1, 2, 0, "cauldron"); p.set(0, 2, 0, "decorated_pot"); } case 1 -> { p.set(-1, 2, 0, "cake"); p.set(0, 2, 0, "cake[bites=2]"); } case 2 -> { p.set(-1, 2, 0, "red_stained_glass"); p.set(0, 2, 0, "sea_pickle[pickles=3,waterlogged=false]"); } case 3 -> { p.set(-1, 2, 0, "red_wool"); p.set(0, 2, 0, "white_carpet"); } case 4 -> { p.set(-1, 2, 0, "waxed_copper_golem_statue[facing=south]"); p.set(0, 2, 0, "spruce_trapdoor[facing=south]"); } case 5 -> { p.set(-1, 2, 0, "pink_candle[candles=3,lit=true]"); p.set(0, 2, 0, "red_candle[candles=4,lit=true]"); } case 6 -> { p.set(-1, 2, 0, "campfire[lit=true]"); p.set(0, 2, 0, "spruce_trapdoor[facing=south]"); } default -> { p.set(-1, 2, 0, "lectern[facing=south]"); p.set(0, 2, 0, "white_candle[candles=2,lit=true]"); } }
        Txt.wall(p, -1, 1, 1, "south", "spruce", "yellow", true, "", q[0], "欢迎光临"); for (int s = -1; s <= 1; s += 2) { p.set(3 * s, 1, 0, "red_glazed_terracotta"); p.set(3 * s, 2, 0, "spruce_leaves"); p.set(3 * s, 3, 0, "end_rod"); } p.markRect(-3, -4, 3, 1, G.BUILD);
    }

    /** 舞台花环与雪花。 */
    static void stage() { Pen p = Pen.site(g, 77, Y, -74, "east"); for (int k = 0; k < 28; k++) { double a = Math.PI * 2 * k / 28; int x = (int) Math.round(Math.cos(a) * 2.6), y = 8 + (int) Math.round(Math.sin(a) * 2.6); if (p.air(x, y, -7)) p.set(x, y, -7, k % 7 == 3 ? "red_concrete" : k % 7 == 0 ? "ochre_froglight" : "spruce_leaves"); } for (int s = -1; s <= 1; s++) p.set(s, 6, -7, s == 0 ? "gold_block" : "red_wool"); }

    /** 绕树飞行的雪橇与两对驯鹿，朝向画笔正面，前方渐高，身后拖着雪云。 */
    static void sleigh(Pen p) {
        for (int x : new int[]{-1, 1}) for (int z = -3; z <= 3; z++) p.set(x, 1, z, z == 3 ? "gold_block" : "waxed_cut_copper_slab"); for (int z = -3; z <= 2; z++) for (int x = -1; x <= 1; x++) { p.set(x, 2, z, x == 0 ? "red_wool" : "red_concrete"); boolean side = Math.abs(x) == 1; if (z == -3) { p.set(x, 3, z, "red_concrete"); p.set(x, 4, z, side ? "gold_block" : "red_concrete"); } else if (side && z < 2) p.set(x, 3, z, z == 1 ? "red_concrete_slab" : "red_concrete"); } p.set(0, 3, 2, "red_concrete_stairs[facing=north]"); for (int x : new int[]{-1, 1}) p.set(x, 3, 2, "gold_block"); p.set(0, 3, -2, "red_wool_stairs[facing=north]"); p.set(0, 3, 0, "brown_wool"); p.set(0, 4, 0, "brown_wool_slab"); p.set(0, 3, -1, "air"); for (int x : new int[]{-1, 1}) p.set(x, 1, 4, "gold_block");
        for (int k = 0; k < 2; k++) for (int x : new int[]{-1, 1}) { int z = 6 + k * 4, h = 1 + k; for (int q = 0; q <= 1; q++) { p.set(x, h + 1, z + q, "dark_oak_fence"); p.set(x, h + 2, z + q, "brown_terracotta"); } p.set(x, h + 3, z + 1, "brown_terracotta"); p.set(x, h + 4, z + 1, "brown_wool"); p.set(x, h + 5, z + 1, "spruce_fence"); p.set(x, h + 4, z + 2, k == 1 && x == 1 ? "red_wool_slab[type=top]" : "brown_wool_slab[type=top]"); } for (int z = 5; z <= 10; z++) p.set(0, z < 8 ? 3 : 4, z, "iron_chain[axis=z]");
        for (int z = -4; z >= -15; z--) for (int x = -2; x <= 2; x++) for (int y = -1; y <= 2; y++) { double q = Math.hypot(x, y - .5 + (z + 4) * .12) / (2.4 + z * .09); if (q < 1 && G.rnd(p.wx(x, z), y, p.wz(x, z), 528) < .62 + z * .025) p.set(x, y + Math.floorDiv(z + 4, 4), z, G.rnd(x, y, z, 529) < .12 ? "pearlescent_froglight" : "snow_block"); }
    }
}
