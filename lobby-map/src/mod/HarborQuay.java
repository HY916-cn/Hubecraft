package mod;

import lobby.*;

/** 港湾广场与码头：石砌岸壁、亲水台阶、木栈桥、木吊与货堆、鱼市摊。世界坐标。 */
final class HarborQuay {
    static final int EDGE = 133, X0 = 91, X1 = 150; // 岸壁外缘、广场东西界
    static final String WALL = "~stone_bricks*5|andesite*2|polished_andesite*1.5|mossy_stone_bricks", LOW = "~mossy_stone_bricks*3|stone_bricks*2|prismarine", TC = "cut_sandstone", TR = "smooth_sandstone", LOG = "stripped_spruce_log", PILE = "stripped_dark_oak_log";
    static G g; static Pen w;

    static void build(G gg) {
        g = gg; w = new Pen(g, 0, 0, 0); ground(); steps(); rail();
        jetty(112, 116, 3, 148); jetty(94, 96, 4, 147); jetty(134, 136, 4, 147); head(); racePier(); ladder(111, 141, 64, "west"); ladder(97, 136, 63, "east"); ladder(137, 141, 63, "east"); ladder(141, 148, 63, "south"); square(); stalls(); crane(); cargo();
        Meta.add("poi", "港湾广场", 114.5, 68, 127.5, 0, "临海石铺广场，正对主栈桥与帆船"); Meta.add("poi", "亲水台阶", 104.5, 68, 127.5, 0, "一直铺到水下的宽台阶，游泳可由此上岸");
    }
    static void high(int x, int z, int y) { g.h[G.col(x, z)] = y; g.mark(x, z, G.BUILD); }

    // ---------- 地面与岸壁 ----------
    static void ground() {
        for (int x = X0; x <= X1; x++) for (int z = 121; z <= EDGE; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; if (z > 130 && x > 146 && g.hi(x, z) > 66) continue; for (int y = 68; y <= 78; y++) g.set(x, y, z, "air"); int lo = Math.min(g.hi(x, z), 66); for (int y = Math.max(50, lo - 1); y <= 66; y++) g.set(x, y, z, z == EDGE || x == X0 ? y <= 62 ? LOW : WALL : "stone_bricks"); g.set(x, 67, z, pave(x, z)); high(x, z, 67); }
        // 壁柱与护舷木
        for (int x = X0 + 2; x <= X1 - 2; x += 3) { if (x >= 99 && x <= 108 || x >= 111 && x <= 117 || x >= 93 && x <= 97 || x >= 133 && x <= 137) continue; boolean c = (x - X0 - 2) % 6 == 0; int lo = g.hi(x, EDGE + 1); for (int y = Math.max(50, lo); y <= 66; y++) g.set(x, y, EDGE + 1, c ? y <= 62 ? "mossy_stone_bricks" : TC : PILE); if (c) g.set(x, 67, EDGE + 1, TR + "_stairs[facing=north]"); high(x, EDGE + 1, 66); }
    }
    /** 铺面：灰石底、砂岩分格线，正中罗盘。 */
    static String pave(int x, int z) {
        if (z >= EDGE || x == X0) return TR; double d = Math.hypot(x - 114, z - 127); if (d < 5.5) { int a = Math.abs(x - 114), b = Math.abs(z - 127); if (d > 4.5) return "waxed_oxidized_cut_copper"; if (a == 0 && b == 0) return "gold_block"; if (a == 0 || b == 0) return "blue_concrete"; return a == b && a <= 2 ? "light_blue_concrete" : TR; }
        return z == 132 || Math.floorMod(x - 114, 8) == 0 || z == 127 ? TC : "~polished_andesite*4|andesite*3|stone_bricks*3";
    }
    /** 亲水台阶：自广场逐级没入水中。 */
    static void steps() {
        for (int x = 100; x <= 107; x++) for (int i = 0; i < 9; i++) { int z = 129 + i, y = 67 - i; if (z > EDGE && g.hi(x, z) >= y) break; for (int q = y + 1; q <= 72; q++) g.set(x, q, z, q <= 62 && z > EDGE ? "water" : "air"); for (int q = Math.min(g.hi(x, z), y) - 1; q < y; q++) g.set(x, q, z, "stone_bricks"); g.set(x, y, z, (i % 2 == 0 ? TR : "stone_brick") + "_stairs[facing=north" + (y <= 62 ? ",waterlogged=true]" : "]")); high(x, z, y); }
        for (int x : new int[]{99, 108}) for (int z = 129; z <= EDGE + 1; z++) { for (int y = Math.min(g.hi(x, z), 61) - 1; y <= 67; y++) g.set(x, y, z, z == EDGE + 1 && y == 67 ? TR : y <= 62 ? LOW : WALL); g.set(x, 67, z, TR); high(x, z, 67); g.set(x, 68, z, z == EDGE + 1 || z == 129 ? TC : "sandstone_wall"); if (z == EDGE + 1 || z == 129) g.set(x, 69, z, "lantern"); }
    }
    /** 岸边铜栏：砂岩柱间嵌铜花格，栈桥与台阶处断开。 */
    static void rail() {
        for (int x = X0; x <= X1; x++) { if (x >= 99 && x <= 108 || x >= 112 && x <= 116 || x >= 94 && x <= 96 || x >= 134 && x <= 136) continue; boolean post = Math.floorMod(x - 114, 4) == 3 || x == X0 || x == X1 || x == 93 || x == 97 || x == 133 || x == 137 || x == 117 || x == 109; g.set(x, 68, EDGE, post ? TC : "waxed_oxidized_copper_bars"); if (post) g.set(x, 69, EDGE, x == 111 || x == 117 || x == 93 || x == 97 || x == 133 || x == 137 || x % 8 == 7 ? "lantern" : TR + "_slab[type=bottom]"); }
        for (int z = 123; z < EDGE; z++) g.set(X0, 68, z, (z - 123) % 5 == 0 ? TC : "waxed_oxidized_copper_bars");
    }

    // ---------- 栈桥 ----------
    /** 自广场下 n 级台阶后伸向海面的木栈桥，桥面 y=67-n。 */
    static void jetty(int x1, int x2, int n, int z2) {
        int d = 67 - n; for (int x = x1; x <= x2; x++) for (int i = 0; i < n; i++) { int z = EDGE + 1 - n + i, y = 67 - i; for (int q = y + 1; q <= 72; q++) g.set(x, q, z, "air"); g.set(x, y, z, "spruce_stairs[facing=north]"); high(x, z, y); }
        for (int s : new int[]{x1 - 1, x2 + 1}) for (int z = EDGE + 1 - n; z < EDGE; z++) g.set(s, 68, z, "waxed_oxidized_copper_bars"); planks(x1, EDGE + 1, x2, z2, d); for (int x = x1; x <= x2; x++) for (int y = seabed(x, EDGE + 1); y < d; y++) g.set(x, y, EDGE + 1, LOW);
    }
    static void planks(int x1, int z1, int x2, int z2, int d) {
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) { boolean e = x == x1 || x == x2 || z == z2; g.set(x, d, z, e ? LOG + "[axis=" + (z == z2 ? "x" : "z") + "]" : "spruce_planks*4|oak_planks"); high(x, z, d); }
        for (int z = z1 + 1; z <= z2; z += 4) for (int x : new int[]{x1, x2}) pile(x, z, d);
    }
    static void pile(int x, int z, int d) { for (int y = seabed(x, z); y <= d + 1; y++) g.set(x, y, z, PILE); g.set(x, d + 2, z, (x + z) % 8 < 4 ? "lantern" : "dark_oak_pressure_plate"); }
    static int seabed(int x, int z) { int y = 61; while (y > 40 && !g.get(x, y, z).getFluidState().isEmpty()) y--; return y; }
    /** 上岸扶梯：贴桥侧立木，从水下直通桥面。 */
    static void ladder(int x, int z, int d, String face) { int a = face.equals("west") ? 1 : face.equals("east") ? -1 : 0, b = face.equals("south") ? -1 : 0; for (int y = 60; y <= d; y++) { if (y < d) g.set(x + a, y, z + b, PILE); g.set(x, y, z, "ladder[facing=" + face + (y <= 62 ? ",waterlogged=true]" : "]")); } }
    /** 主栈桥丁字形端头、登船跳板与系缆。 */
    static void head() {
        planks(104, 145, 126, 148, 64); for (int x = 112; x <= 116; x++) for (int z = 145; z <= 147; z++) g.set(x, 64, z, "spruce_planks*4|oak_planks"); for (int x : new int[]{104, 126}) for (int z = 145; z <= 148; z++) for (int y = 65; y <= 66; y++) g.set(x, y, z, "air"); for (int x : new int[]{104, 110, 118, 126}) { pile(x, 145, 64); if (x == 104 || x == 126) pile(x, 148, 64); }
        for (int x : new int[]{112, 116}) for (int y = 65; y <= 66; y++) g.set(x, y, 147, "air"); for (int x = 113; x <= 114; x++) { g.set(x, 65, 148, "spruce_slab[type=bottom]"); g.set(x, 65, 149, "spruce_slab[type=top]"); g.mark(x, 149, G.KEEP); } for (int x : new int[]{112, 115}) { g.set(x, 65, 148, LOG); g.set(x, 66, 148, "lantern"); }
        for (int[] q : new int[][]{{107, 151}, {123, 149}}) { g.set(q[0], 65, 148, "polished_blackstone_wall"); for (int z = 149; z <= q[1]; z++) g.set(q[0], 65, z, "iron_chain[axis=z]"); }
        Kit.bench(w, 119, 65, 146, 3, "south", "spruce"); Kit.bench(w, 107, 65, 146, 2, "south", "spruce"); w.set(124, 65, 146, "barrel[facing=up]"); w.set(125, 65, 146, "stripped_bamboo_block"); w.set(125, 65, 145, "barrel[facing=south]"); Txt.stand(w, 116, 65, 146, "north", "spruce", "white", true, "海风号", "双桅帆船", "欢迎登船参观", "请扶好栏杆");
    }
    /** 东栈桥向东折出，尽头是竞速起点。 */
    static void racePier() { planks(137, 145, 145, 147, 63); for (int z = 145; z <= 146; z++) g.set(136, 63, z, "spruce_planks"); for (int z = 145; z <= 147; z++) for (int y = 64; y <= 65; y++) g.set(137, y, z, "air"); g.set(136, 63, 147, LOG + "[axis=x]"); }

    // ---------- 广场陈设 ----------
    static void square() {
        for (int x : new int[]{107, 119}) { Kit.planter(w, x, 122, x + 2, 124, 68, TR, null); w.set(x + 1, 68, 123, "grass_block"); for (int[] c : new int[][]{{0, 0}, {2, 0}, {0, 2}, {2, 2}}) w.set(x + c[0], 69, 122 + c[1], "flowering_azalea_leaves"); Flora.palm(g, x + 1, 68, 123, 8); }
        for (int[] c : new int[][]{{98, 129}, {118, 131}, {110, 131}, {138, 131}}) Kit.lamp(w, c[0], 68, c[1], 1); Kit.lamp(w, 103, 68, 123, 1); Kit.lamp(w, 121, 68, 127, 1); Kit.lamp(w, 136, 68, 124, 1);
        Kit.bench(w, 120, 68, 131, 3, "south", "spruce"); Kit.bench(w, 104, 68, 127, 0, "south", "spruce"); w.set(103, 68, 127, "air"); w.set(104, 68, 127, "air");
        // 冰淇淋露天座
        int k = 0; for (int[] c : new int[][]{{94, 124}, {98, 125}, {94, 128}}) { Kit.parasol(w, c[0], 68, c[1], 3, 1, k++ % 2 == 0 ? "pink" : "light_blue", "white"); Kit.chair(w, c[0] - 1, 68, c[1], "east", "cherry"); Kit.chair(w, c[0] + 1, 68, c[1], "west", "cherry"); }
        // 广场指路牌
        w.fill(117, 68, 122, 117, 69, 122, LOG); Txt.stand(w, 117, 70, 122, "north", "spruce", "white", true, "港湾广场", "主栈桥 帆船 ↑", "划船竞速 ↖", "亲水台阶 ↗");
    }
    static void stalls() {
        Pen a = w.at(0, 0, 125); Kit.stall(a, 123, 68, 0, 5, "blue", "white", "spruce", "dead_brain_coral_fan[waterlogged=false]", "sea_pickle[pickles=4,waterlogged=false]", "decorated_pot"); Kit.stall(a, 129, 68, 0, 5, "red", "white", "spruce", "cake", "candle[candles=3]", "melon"); Pen b = new Pen(g, 0, 0, 129).turn(2);
        Kit.stall(b, -127, 68, 0, 5, "light_blue", "white", "spruce", "sea_pickle[pickles=3,waterlogged=false]", "decorated_pot", "dead_tube_coral_fan[waterlogged=false]"); Kit.stall(b, -133, 68, 0, 5, "orange", "white", "spruce", "pumpkin", "potted_red_tulip", "hay_block");
        for (int x : new int[]{124, 125}) w.set(x, 68, 125, "packed_ice"); Txt.shelf(w, 124, 69, 125, "south", "spruce", "cod", "salmon", "cod"); Txt.shelf(w, 125, 69, 125, "south", "spruce", "tropical_fish", "pufferfish", "salmon");
        String[][] nm = {{"当日鲜鱼"}, {"海盐点心"}, {"贝壳小物"}, {"热带水果"}}; Txt.wall(w, 125, 68, 126, "south", "spruce", "white", true, "", nm[0][0]); Txt.wall(w, 131, 68, 126, "south", "spruce", "white", true, "", nm[1][0]); Txt.wall(w, 125, 68, 128, "north", "spruce", "white", true, "", nm[2][0]); Txt.wall(w, 131, 68, 128, "north", "spruce", "white", true, "", nm[3][0]);
    }

    // ---------- 木吊与货场 ----------
    static void crane() {
        w.fill(142, 68, 129, 144, 68, 131, "stone_bricks"); w.fill(143, 69, 130, 143, 80, 130, PILE); for (int[] d : new int[][]{{142, 130}, {144, 130}, {143, 129}, {143, 131}}) w.fill(d[0], 69, d[1], d[0], 70, d[1], LOG);
        for (int i = 0; i <= 9; i++) { int y = 74 + (int) Math.round(i * .67), z = 131 + i; w.set(143, y, z, LOG + "[axis=z]"); if (i < 9 && (int) Math.round((i + 1) * .67) > (int) Math.round(i * .67)) w.set(143, y + 1, z, "spruce_slab[type=bottom]"); } for (int z = 131; z <= 139; z++) w.set(143, 81, z, "iron_chain[axis=z]"); w.set(143, 81, 130, "spruce_slab[type=bottom]"); w.set(143, 81, 140, LOG); w.set(143, 82, 140, "lantern"); w.set(143, 81, 130, PILE); w.set(143, 82, 130, "waxed_lightning_rod");
        for (int i = 1; i <= 4; i++) w.set(143, 80 - i * 2, 130 - i, "spruce_stairs[facing=south]"); for (int i = 1; i <= 4; i++) w.set(143, 79 - i * 2, 130 - i, "spruce_stairs[facing=north,half=top]"); w.fill(142, 69, 126, 144, 71, 127, "cobblestone*2|stone_bricks"); w.fill(142, 68, 126, 144, 68, 127, "stone_bricks"); w.fill(142, 72, 126, 144, 72, 127, "spruce_slab[type=bottom]");
        // 踏轮
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { double d = Math.hypot(a, b); if (d > 1.9 && d < 2.6) w.set(145, 71 + b, 130 + a, "spruce_planks"); else if (a == 0 || b == 0) w.set(145, 71 + b, 130 + a, a == 0 && b == 0 ? PILE + "[axis=x]" : "spruce_fence"); } w.set(144, 71, 130, PILE + "[axis=x]");
        // 吊索与货物
        for (int y = 72; y <= 79; y++) w.set(143, y, 140, "iron_chain"); w.fill(142, 70, 140, 144, 71, 141, "barrel[facing=up]"); w.fill(143, 70, 140, 143, 71, 141, "stripped_bamboo_block");
    }
    static void cargo() {
        crate(138, 126, 2); crate(140, 124, 1); crate(138, 129, 1); crate(147, 129, 2); crate(149, 128, 1); int[][] b = {{140, 126}, {141, 124}, {146, 128}, {148, 131}, {149, 130}, {139, 131}}; for (int[] q : b) w.set(q[0], 68, q[1], "barrel[facing=up]"); w.set(140, 69, 126, "lantern"); w.set(148, 69, 131, "lantern"); w.set(141, 68, 125, "stripped_bamboo_block"); w.set(147, 68, 131, "stripped_bamboo_block");
        // 渔网堆与晾网架
        w.fill(145, 68, 125, 147, 68, 126, "mangrove_roots[waterlogged=false]"); w.set(146, 69, 125, "mangrove_roots[waterlogged=false]"); w.set(147, 69, 126, "orange_concrete_slab[type=bottom]"); w.set(145, 69, 126, "white_concrete_slab[type=bottom]"); for (int x : new int[]{146, 150}) w.fill(x, 68, 127 - 4, x, 71, 123, LOG); w.fill(146, 71, 123, 150, 71, 123, LOG + "[axis=x]"); for (int x = 147; x <= 149; x++) { w.set(x, 70, 123, "pale_hanging_moss[tip=false]"); w.set(x, 69, 123, "pale_hanging_moss[tip=true]"); }
    }
    /** 木箱：木板箱体，四面钉活板门。 */
    static void crate(int x, int z, int n) { for (int i = 0; i < n; i++) w.set(x, 68 + i, z, i % 2 == 0 ? "stripped_spruce_wood" : "stripped_oak_wood"); for (String[] d : new String[][]{{"1", "0", "east"}, {"-1", "0", "west"}, {"0", "1", "south"}, {"0", "-1", "north"}}) for (int i = 0; i < n; i++) w.setIfAir(x + Integer.parseInt(d[0]), 68 + i, z + Integer.parseInt(d[1]), "spruce_trapdoor[facing=" + d[2] + ",open=true]"); w.set(x, 68 + n, z, "spruce_trapdoor[half=bottom]"); }
}
