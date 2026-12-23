package mod;

import lobby.*;

/** 外岛小景：礁湖沉船、蓝顶海神龛、海盗宝箱、沙洲营火与灯标，各设小码头。 */
public final class Isles {
    static final String DECK = "~spruce_planks*3|stripped_spruce_wood*2|oak_planks", OLD = "~spruce_planks*4|dark_oak_planks*2|stripped_spruce_wood*2|oak_planks", SAND = "~sand*4|smooth_sandstone|sandstone";

    public static void build(G g, Terrain t) { Pen w = WildKit.world(g); wreck(g, t, w); shrine(g, t, w); pirates(g, t, w); sandbar(g, w); }

    /** 小码头：p 原点为岸端中心、朝海；桥面 y=63 半砖，木桩入海床，末端系一条小艇；岸端立一根灯柱。 */
    static void dock(Pen p, int len) {
        for (int z = 0; z <= len; z++) for (int x = -1; x <= 1; x++) { int gy = p.g.hi(p.wx(x, z), p.wz(x, z)); if (gy >= 64) continue; p.clear(x, 63, z, x, 67, z); p.set(x, 63, z, "spruce_slab*4|oak_slab"); p.mark(x, z, G.ROAD); if (gy < 62 && z % 3 == 1 && x != 0) { p.fill(x, gy, z, x, 62, z, "stripped_spruce_log"); } }
        for (int z = 1; z <= len; z += 3) for (int x : new int[]{-2, 2}) { if (x == 2 && z >= len - 5 && z < len) continue; int gy = p.g.hi(p.wx(x, z), p.wz(x, z)); if (gy >= 63) continue; p.fill(x, gy, z, x, 63, z, "stripped_spruce_log"); p.set(x, 64, z, z == 1 && x < 0 || z + 3 > len ? "lantern" : "spruce_slab"); p.mark(x, z, G.KEEP); }
        for (int i = 0; i < 5; i++) { int z = len - 5 + i; for (int x = 2; x <= 3; x++) { p.set(x, 62, z, "spruce_planks"); p.set(x, 63, z, i == 0 || i == 4 ? "spruce_slab" : x == 2 ? "air" : "spruce_trapdoor[facing=west,open=true]"); p.mark(x, z, G.KEEP); } } // 小艇
        p.set(-2, 64, 1, "stripped_spruce_log"); p.set(-2, 65, 1, "lantern");
    }

    // ---------- 礁湖沉船 ----------
    static void wreck(G g, Terrain t, Pen w) {
        int cx = -40, cz = 252; Mix old = Mix.of(OLD);
        for (int x = -10; x <= 10; x++) { double q = Math.abs(x) / 11.0, hw = 3.6 * Math.sqrt(1 - Math.pow(q, x > 0 ? 2 : 4)); int lift = (int) Math.round(x * .24), keel = 57 + lift + (x > 6 ? x - 6 : 0), deck = 63 + lift;
            for (int z = -4; z <= 4; z++) { double m = Math.abs(z); if (m > hw + .3) continue; int list = (int) Math.round(z * .22); for (int y = keel; y <= deck + 1; y++) { double wide = hw * (.42 + .58 * Math.min(1, (y - keel + 1) / 4.0)); if (m > wide + .3) continue; boolean skin = m > wide - .75 || y == keel || Math.abs(x) == 10, top = y == deck; int wx = cx + x, wy = y - list, wz = cz + z; double n = G.noise(wx * .33, wy * .4, wz * .33, 531); if (y == deck + 1 && !(skin && y != keel)) { g.set(wx, wy, wz, wy <= 62 ? "water" : "air"); continue; } boolean hole = n > .3 && !(top && m < 1.6) || top && x < -2 && x > -6 && m < 2;
                if ((skin || top) && !hole) g.set(wx, wy, wz, y == deck + 1 ? G.b("dark_oak_slab" + (wy <= 62 ? "[waterlogged=true]" : "")) : (y == deck - 1 && skin ? Mix.of("stripped_dark_oak_wood") : old).at(wx, wy, wz)); else g.set(wx, wy, wz, wy <= 62 ? "water" : "air"); } g.mark(cx + x, cz + z, G.KEEP); } }
        for (int z = -2; z <= 2; z++) w.setIfAir(cx + 2, 64 - (int) Math.round(z * .22), cz + z, "dark_oak_slab"); for (int x = -40; x <= -39; x++) w.setIfAir(x, 64, 251, "dark_oak_slab"); // 甲板起翘处垫半砖
        for (int x = cx + 5; x <= cx + 7; x++) for (int z = cz - 4; z <= cz - 2; z++) for (int y = 61; y <= (z == cz - 2 ? 64 : 67); y++) if (y > g.hi(x, z)) w.set(x, y, z, y <= 62 ? "water" : "air"); // 船首破口，可游出
        // 断桅、残帆与艉楼
        for (int y = 60; y <= 71; y++) w.set(cx + 2, y, cz, "stripped_spruce_wood"); for (int z = -3; z <= 3; z++) w.set(cx + 2, 69, cz + z, "stripped_dark_oak_log[axis=z]"); for (int z = -3; z <= 2; z++) for (int y = 0; y < (Math.abs(z) < 2 ? 1 : 3 - Math.floorMod(z * 5, 3)); y++) w.set(cx + 3, 68 - y, cz + z, y == 0 ? "white_wool" : "white_wool*2|light_gray_wool"); w.set(cx + 2, 72, cz, "spruce_fence"); w.set(cx + 2, 66, cz + 1, "ladder[facing=south]");
        for (int i = 0; i < 4; i++) for (int k = 3; k <= 4; k++) w.set(cx - 1, 64 - i, cz + i + k, "stripped_spruce_log[axis=z]"); for (int x = -9; x <= -6; x++) for (int z = -3; z <= 3; z++) for (int y = 62; y <= 65; y++) { boolean e = x == -6 || Math.abs(z) == 3 || x == -9; double n = G.noise(x * .5, y * .6, z * .5, 532); if (e && n < .22 && !(x == -6 && Math.abs(z) < 1 && y < 65)) w.set(cx + x, y, cz + z, y == 64 && Math.abs(z) == 1 ? "glass_pane" : y == 65 ? "stripped_dark_oak_wood" : OLD); else if (!e && y > 62) w.set(cx + x, y, cz + z, "air"); }
        w.set(cx + 6, 65, cz, "chest[facing=west]"); w.set(cx + 6, 65, cz + 1, "barrel[facing=up]"); w.set(cx + 6, 66, cz + 1, "lantern"); w.set(cx + 4, 65, cz + 2, "barrel[facing=west]"); w.set(cx - 7, 62, cz, "spruce_planks"); w.set(cx - 7, 63, cz, "lantern"); for (int[] c : new int[][]{{-3, 58, -1}, {1, 58, 1}, {4, 59, 0}, {-6, 57, 1}}) { w.set(cx + c[0], c[1], cz + c[2], "sea_lantern"); w.set(cx + c[0], c[1] + 1, cz + c[2], "sea_pickle[pickles=3,waterlogged=true]"); }
        // 跳板接北侧礁沙
        for (int z = 238; z <= 250; z++) for (int x = -40; x <= -39; x++) { boolean over = g.hi(x, z) < 63; if (z < 249 && !over && g.hi(x, z) > 63) continue; int y = z < 243 ? 63 : 64; boolean half = z == 241 || z == 243 || z < 241 && over; if (z >= 249 && !g.air(x, 65, z)) w.set(x, 65, z, "air"); w.clear(x, y + 1, z, x, y + 3, z); w.set(x, y, z, half ? "spruce_slab" : DECK); if (z % 4 == 1 && g.hi(x, z) < 62) w.fill(x, g.hi(x, z), z, x, y - 1, z, "stripped_spruce_log"); w.mark(x, z, G.ROAD); }
        WildKit.path(g, t, 2.4, WildKit.SAND, new double[]{-42, 234.5, 63}, new double[]{-41.5, 237, 63.3}, new double[]{-39.5, 240, 63}); dock(Pen.site(g, -42, 0, 234, "north"), 9); for (int[] c : new int[][]{{-47, 238}, {-33, 237}, {-60, 252}, {-22, 246}, {-58, 268}}) palm(g, c[0], c[1], 6 + G.hash(c[0], 1, c[1], 533) % 3); Meta.add("treasure", "礁湖沉船", cx + 4.5, 65, cz + .5, -90, "船头木箱，需划船前往");
    }
    static void palm(G g, int x, int z, int h) { int y = g.hi(x, z); if (y < 62 || (g.occ(x, z) & (G.ROAD | G.BUILD | G.KEEP)) != 0) return; Flora.palm(g, x, y, z, h); g.mark(x, z, G.KEEP); }

    // ---------- 蓝顶海神龛 ----------
    static void shrine(G g, Terrain t, Pen w) {
        int cx = -96, cz = 223, y = 71; new WildLand(g, t, cx - 12, cz - 11, cx + 12, cz + 12).level(WildLand.disc(cx + .5, cz + .5, 4.6), y, .8, 1.3).apply(); Pen p = Pen.site(g, cx, y, cz, "south"); String wh = "smooth_quartz*3|calcite*2|white_concrete";
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double d = Math.hypot(x, z); if (d <= 4.7) { p.set(x, 0, z, d > 3.8 ? "calcite|smooth_quartz" : "~smooth_sandstone*2|sandstone|calcite"); p.clear(x, 1, z, x, 10, z); p.mark(x, z, G.KEEP); } } p.tube(0, 5, 5, 0, 2.3, 3.4, "smooth_quartz_slab"); Kit.dome(p, 0, 5, 0, 2.6, 3.2, "light_blue_concrete", null, 0, 0); p.set(0, 9, 0, "smooth_quartz"); p.set(0, 10, 0, "lightning_rod");
        // 四柱圆顶亭：三面敞开，北面一堵海晶石屏，正中供着三叉戟
        for (int x : new int[]{-2, 2}) for (int z : new int[]{-2, 2}) { p.set(x, 1, z, "chiseled_quartz_block"); p.fill(x, 2, z, x, 3, z, "quartz_pillar"); } p.ring(-2, 4, -2, 2, 2, "smooth_quartz"); p.fill(-1, 1, -2, 1, 3, -2, "dark_prismarine"); p.fill(0, 1, -2, 0, 3, -2, "prismarine_bricks"); for (int x : new int[]{-1, 1}) p.set(x, 1, -2, "sea_lantern"); Txt.frame(p, 0, 2, -1, "south", "{id:\"minecraft:trident\",count:1}", true);
        p.set(0, 0, 0, "blue_glazed_terracotta"); for (int k = 8; k > 4; k--) if (p.air(0, k, 0)) p.set(0, k, 0, "iron_chain"); p.set(0, 4, 0, "lantern[hanging=true]");
        // 钟架、花丛
        for (int x : new int[]{3, 5}) p.fill(x, 0, 4, x, 3, 4, "smooth_quartz"); p.fill(3, 4, 4, 5, 4, 4, "smooth_quartz_slab"); p.set(4, 4, 4, "smooth_quartz"); p.set(4, 3, 4, "bell[attachment=ceiling]"); p.fill(4, -1, 4, 4, 0, 4, "smooth_sandstone"); p.fill(-3, 1, 2, -3, 3, 2, "flowering_azalea_leaves*3|azalea_leaves"); Flora.olive(g, cx - 5, g.hi(cx - 5, cz - 3), cz - 3); Flora.cypress(g, cx + 4, g.hi(cx + 4, cz - 3), cz - 3, 8);
        // 自码头正对神龛的白石长阶
        for (int i = 0; i <= 8; i++) { int z = 236 - i, h = 63 + i; for (int x = cx - 2; x <= cx + 2; x++) { boolean side = Math.abs(x - cx) == 2; w.clear(x, h + 1, z, x, h + 4, z); w.fill(x, Math.min(g.hi(x, z), h) - 1, z, x, h - 1, z, "~smooth_sandstone*2|sandstone|calcite"); w.set(x, h, z, side ? wh : (G.hash(x, 1, z, 534) % 3 > 0 ? "smooth_quartz_stairs" : "smooth_sandstone_stairs") + "[facing=north]"); if (side && i % 3 == 1) w.set(x, h + 1, z, "lantern"); g.h[G.col(x, z)] = h; w.mark(x, z, side ? G.KEEP : G.ROAD); } }
        dock(Pen.site(g, cx, 0, 237, "south"), 7); Meta.add("treasure", "蓝顶海神龛", cx + .5, y + 1, cz + 3.5, 180, "岛顶神龛，需划船前往");
    }

    // ---------- 海盗宝箱 ----------
    static void pirates(G g, Terrain t, Pen w) {
        new WildLand(g, t, 100, 222, 130, 258).level(WildLand.rect(108, 232, 121, 247, 3), 64, .9, .7).apply(); for (int x = 104; x <= 124; x++) for (int z = 228; z <= 250; z++) if (g.hi(x, z) == 64 && (g.occ(x, z) & G.WATER) == 0) { w.set(x, 64, z, SAND); w.set(x, 63, z, "sandstone"); g.mark(x, z, G.KEEP); }
        // 巨型宝箱：正面朝东，箱盖后仰
        Pen p = Pen.site(g, 113, 64, 240, "east"); String wd = "~spruce_planks*4|dark_oak_planks*2|stripped_spruce_wood", au = "gold_block*3|raw_gold_block"; p.markRect(-5, -7, 5, 1, G.BUILD); p.clear(-5, 1, -8, 5, 12, 1);
        for (int x = -4; x <= 4; x++) for (int z = -5; z <= 0; z++) for (int y = 0; y <= 4; y++) { boolean e = Math.abs(x) == 4 || z == -5 || z == 0; if (e) p.set(x, y, z, (Math.abs(x) == 4 && (z == -5 || z == 0)) || y == 4 ? "stripped_dark_oak_wood" : Math.abs(x) == 2 && z == 0 || Math.abs(x) == 2 && z == -5 ? "waxed_cut_copper" : wd); else p.set(x, y, z, y < 4 ? "yellow_terracotta" : au); }
        for (int x = -3; x <= 3; x++) for (int z = -4; z <= -1; z++) { double h = 1.9 - Math.hypot(x * .5, (z + 2.6) * .8) + .8 * G.noise(x * .8, z * .8, 541); for (int y = 5; y < 5 + h; y++) p.set(x, y, z, "gold_block*4|raw_gold_block*2|emerald_block*.5|lapis_block*.4|ochre_froglight*1.4"); double r = G.rnd(x, 7, z, 542); int y = 5 + (int) Math.ceil(Math.max(0, h)); if (r < .3 && !p.air(x, y - 1, z)) p.set(x, y, z, r < .12 ? "amethyst_cluster[facing=up]" : "yellow_carpet"); }
        for (int x = -4; x <= 4; x++) for (int k = 0; k < 6; k++) { int y = 4 + k; boolean band = Math.abs(x) == 2, e = Math.abs(x) == 4 || k == 5; p.set(x, y, -6, e ? "stripped_dark_oak_wood" : band ? "waxed_cut_copper" : wd); if (k > 0 && k < 5) p.set(x, y, -7, band ? "waxed_cut_copper" : e ? "stripped_dark_oak_wood" : wd); if (k == 5) p.set(x, y, -5, e && Math.abs(x) == 4 ? "stripped_dark_oak_wood" : band ? "waxed_cut_copper" : wd); }
        p.fill(-1, 3, 1, 1, 4, 1, "gold_block"); p.set(0, 3, 1, "polished_deepslate"); p.set(0, 2, 1, "gold_block"); for (int[] c : new int[][]{{-4, 2}, {-3, 2}, {4, 2}, {3, 3}, {5, 1}}) p.set(c[0], 1, c[1], c[0] == 3 ? "yellow_carpet" : c[0] < -3 ? "raw_gold_block" : "gold_block"); p.set(2, 1, 2, "chest[facing=south]"); p.set(1, 1, 2, "lantern");
        // 营火、酒桶、骷髅旗
        w.set(118, 64, 246, "stone"); w.set(118, 65, 246, "campfire[lit=true]"); for (int[] c : new int[][]{{116, 246}, {118, 248}, {120, 247}, {117, 244}}) w.set(c[0], 65, c[1], c[1] == 246 ? "stripped_spruce_log[axis=z]" : c[1] == 248 ? "stripped_spruce_log[axis=x]" : "barrel[facing=up]"); w.set(120, 65, 248, "barrel[facing=up]"); w.set(120, 66, 248, "skeleton_skull[rotation=14]"); w.set(114, 65, 247, "barrel[facing=east]"); w.set(114, 65, 248, "barrel[facing=up]"); w.set(114, 66, 248, "lantern"); w.set(120, 65, 233, "stone"); w.fill(120, 66, 233, 120, 75, 233, "stripped_spruce_log"); w.set(120, 76, 233, "lantern"); for (int x = 121; x <= 125; x++) for (int y = 72; y <= 74; y++) if (!(x == 125 && y == 73)) w.set(x, y, 233, x == 123 && y == 73 ? "white_wool" : "black_wool"); w.fill(119, 65, 233, 119, 65, 234, "barrel[facing=up]");
        for (int[] c : new int[][]{{107, 230}, {122, 245}, {106, 249}, {110, 251}, {123, 230}}) palm(g, c[0], c[1], 7 + G.hash(c[0], 1, c[1], 543) % 3); WildKit.path(g, t, 2.4, WildKit.SAND, new double[]{126.5, 239.5, 63}, new double[]{123, 239.5, 63.6}, new double[]{118, 240, 64}); dock(Pen.site(g, 126, 0, 239, "east"), 8); for (int x = 122; x <= 130; x++) for (int z = 234; z <= 244; z++) { int y = g.hi(x, z); if (y < 61 || y > 63 || (g.occ(x, z) & G.ROAD) != 0 || Math.hypot(x - 126, z - 239) > 4.4 + .9 * G.noise(x * .5, z * .5, 544) || !G.name(g.get(x, y, z)).matches("grass_block|moss_block|dirt|rooted_dirt|stone|andesite|tuff|cobblestone|mossy_cobblestone")) continue; w.set(x, y, z, "sand"); w.set(x, y - 1, z, "sandstone"); g.mark(x, z, G.KEEP); } // 码头两侧的小沙滩
        Meta.add("treasure", "海盗宝箱", 121.5, 65, 239.5, 90, "滩头宝箱，需划船前往");
    }

    // ---------- 沙洲营火与灯标 ----------
    static void sandbar(G g, Pen w) {
        for (int x = -108; x <= -84; x++) for (int z = 296; z <= 308; z++) { if (g.hi(x, z) < 63) continue; int y = g.hi(x, z); if (Math.hypot((x + 97) / 9.0, (z - 302) / 4.4) < 1) { for (int k = 65; k <= 68; k++) if (!g.air(x, k, z)) w.set(x, k, z, "air"); if (y < 64) { w.set(x, 64, z, "smooth_sandstone_slab"); g.h[G.col(x, z)] = 63.5f; } else w.set(x, 64, z, SAND); w.set(x, 63, z, "sandstone"); g.mark(x, z, G.KEEP); } }
        w.set(-97, 64, 302, "hay_block"); w.set(-97, 65, 302, "campfire[lit=true,signal_fire=true]"); for (int[] d : WildKit.D4) w.set(-97 + d[0], 65, 302 + d[1], "cobblestone_slab|andesite_slab"); for (int i = -1; i <= 1; i++) { w.set(-100, 65, 302 + i, "stripped_oak_log[axis=z]"); w.set(-94, 65, 302 + i, "stripped_oak_log[axis=z]"); } w.set(-97, 65, 305, "stripped_spruce_log[axis=x]"); w.set(-96, 65, 305, "stripped_spruce_log[axis=x]"); for (int x = -97; x <= -95; x++) { w.set(x, 64, 298, "air"); g.h[G.col(x, 298)] = 63; w.set(x, 64, 299, "smooth_sandstone_slab"); g.h[G.col(x, 299)] = 63.5f; } // 码头上岸处每格抬升半级
        w.set(-94, 65, 304, "barrel[facing=up]"); w.set(-94, 66, 304, "lantern");
        // 吊床系于两株棕榈之间
        for (int x : new int[]{-107, -102}) { int y = g.hi(x, 304); w.fill(x, y + 1, 304, x, y + 3, 304, "oak_wood"); Flora.palm(g, x, y, 304, 7); g.mark(x, 304, G.KEEP); } String[] c = {"light_blue", "white", "white", "light_blue"}; for (int i = 0; i < 4; i++) { w.set(-106 + i, 66, 304, c[i] + "_wool_slab[type=" + (i % 3 == 0 ? "top" : "bottom") + "]"); g.mark(-106 + i, 304, G.KEEP); }
        Kit.parasol(w, -90, g.hi(-90, 302) + 1, 302, 3, 2, "yellow", "white"); for (int z : new int[]{300, 304}) { int y = g.hi(-91, z) + 1; w.set(-91, y, z, "white_wool_stairs[facing=west]"); w.set(-90, y, z, "white_wool_slab"); }
        // 灯标
        int bx = -123, bz = 299; Pen b = w.at(bx, 62, bz); b.cyl(0, -4, 1, 0, 2.6, "~stone_bricks*2|cobblestone*2|mossy_cobblestone|andesite"); for (int y = 2; y <= 8; y++) b.disc(0, y, 0, y < 5 ? 1.5 : 1, ((y - 2) / 2) % 2 == 0 ? "red_concrete" : "white_concrete"); b.disc(0, 9, 0, 1.5, "smooth_stone_slab[type=top]"); b.set(0, 10, 0, "ochre_froglight"); b.set(0, 11, 0, "ochre_froglight"); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) b.fill(x, 10, z, x, 11, z, "iron_bars"); b.disc(0, 12, 0, 1.5, "red_concrete_slab"); b.set(0, 12, 0, "red_concrete"); b.set(0, 13, 0, "lightning_rod"); b.markRect(-2, -2, 2, 2, G.BUILD);
        dock(Pen.site(g, -96, 0, 297, "north"), 9); for (int[] q : new int[][]{{-86, 305}, {-110, 300}, {-114, 301}}) palm(g, q[0], q[1], 6); Meta.add("treasure", "沙洲营火", -96.5, 65, 300.5, 180, "吊床与灯标，需划船前往");
    }
}
