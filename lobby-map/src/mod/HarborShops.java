package mod;

import lobby.*;

/** 潜水用品店、渔市棚与船具行：只开橱窗或半开放，不设室内动线。 */
final class HarborShops {
    static void build(G g) { dive(g, Upper.plot("H2")); fish(g); chandler(g, Upper.plot("H6")); }

    // ---------- 潜水用品店 ----------
    static void dive(G g, Plan.Plot q) {
        House b = new House(g, q, new House.Style("smooth_quartz*4|white_concrete", "prismarine_brick", "dark_prismarine", Kit.TERRA, "waxed_oxidized_copper", "light_blue", "white"), 2, false); b.body().shopFront(null, "glass").windows().roof(1); Pen p = b.p;
        // 左橱窗：珊瑚水箱
        p.fill(-5, 1, -1, -2, 4, -1, "smooth_sandstone"); p.fill(-6, 1, -2, -1, 4, -2, "light_blue_concrete"); p.fill(-1, 1, -1, -1, 4, -1, "smooth_quartz"); p.fill(-5, 2, -1, -2, 3, -1, "water"); p.fill(-5, 4, -1, -2, 4, -1, "sea_lantern");
        p.set(-5, 2, -1, "brain_coral_block"); p.set(-5, 3, -1, "brain_coral_fan[waterlogged=true]"); p.set(-4, 2, -1, "sea_pickle[pickles=4,waterlogged=true]"); p.set(-3, 2, -1, "fire_coral[waterlogged=true]"); p.set(-2, 2, -1, "tube_coral_block"); p.set(-2, 3, -1, "bubble_coral[waterlogged=true]");
        // 右橱窗：装备陈列
        p.fill(2, 1, -2, 5, 4, -2, "dark_prismarine"); p.fill(2, 1, -1, 2, 4, -1, "smooth_quartz"); p.fill(3, 1, -1, 4, 1, -1, "smooth_quartz"); p.fill(3, 4, -1, 4, 4, -1, "ochre_froglight"); Txt.shelf(p, 3, 2, -1, "south", "warped", "turtle_helmet", "spyglass", "trident"); Txt.shelf(p, 4, 2, -1, "south", "warped", "nautilus_shell", "heart_of_the_sea", "compass"); p.set(3, 3, -1, "conduit[waterlogged=false]"); p.set(4, 3, -1, "decorated_pot");
        // 楼上正中的铜潜水头盔：球形盔体、金圈面窗、两侧小窗与领座
        p.fill(-4, 6, 0, 3, 10, 0, "smooth_quartz"); p.clear(-5, 6, 1, 4, 12, 3); double cx = -.5; for (int x = -4; x <= 3; x++) for (int y = 6; y <= 12; y++) for (int z = 0; z <= 3; z++) if (Math.sqrt((x - cx) * (x - cx) + (y - 8.5) * (y - 8.5) + z * z * 1.5) <= 3.65) p.set(x, y, z, "waxed_copper_block");
        for (int x = -2; x <= 1; x++) for (int y = 7; y <= 10; y++) { boolean c = (x == -2 || x == 1) && (y == 7 || y == 10), in = x > -2 && x < 1 && y > 7 && y < 10; if (c) continue; p.set(x, y, 3, in ? "air" : "gold_block"); if (in) { p.set(x, y, 2, "light_blue_stained_glass"); p.set(x, y, 1, "sea_lantern"); } } for (int x = -4; x <= 3; x++) p.set(x, 5, 1, "waxed_exposed_cut_copper"); for (int x = -3; x <= 2; x++) p.set(x, 5, 2, "waxed_exposed_cut_copper");
        for (int x : new int[]{-4, 3}) { p.fill(x, 8, 1, x, 9, 1, "waxed_exposed_copper"); } p.set(-1, 12, 1, "waxed_lightning_rod"); p.set(0, 12, 1, "waxed_lightning_rod");
        for (int x : new int[]{-5, 4}) Txt.banner(p, x, 9, 1, "south", "red", "stripe_downright:white");
        Txt.wall(p, -1, 3, 1, "south", "warped", "white", true, "", "潜水用品店"); Txt.wall(p, 2, 3, 1, "south", "warped", "yellow", true, "出海中", "傍晚归店");
        p.set(-4, 1, 1, "barrel[facing=up]"); p.set(-4, 2, 1, "lantern"); p.set(-5, 1, 1, "barrel[facing=south]"); p.set(3, 1, 1, "decorated_pot"); p.set(3, 2, 1, "azalea_leaves");
        Meta.add("poi", "潜水用品店", p.wx(-1, 3) + .5, 68, p.wz(-1, 3) + .5, 180, "橱窗里有珊瑚水箱，楼上挂着铜潜水头盔");
    }

    // ---------- 渔市棚 ----------
    static void fish(G g) {
        for (int z = 109; z <= 110; z++) { g.set(120, 67, z, "grass_block"); g.h[G.col(120, z)] = 67; } Pen p = Pen.site(g, 128, 67, 111, "south"); p.clear(-6, 1, -4, 6, 7, 0); p.fill(-6, -2, -4, 6, -1, 0, "stone_bricks"); p.fill(-6, 0, -4, 6, 0, 0, "~stone_bricks*3|polished_andesite*2|andesite"); p.markRect(-7, -4, 7, 0, G.BUILD);
        for (int x = -6; x <= 6; x += 4) { for (int z : new int[]{0, -4}) { p.set(x, 1, z, "chiseled_stone_bricks"); p.fill(x, 2, z, x, z == 0 ? 4 : 5, z, "stripped_spruce_log"); } p.set(x, 4, -2, "stripped_spruce_log[axis=z]"); p.set(x, 4, -1, "stripped_spruce_log[axis=z]"); p.set(x, 4, -3, "stripped_spruce_log[axis=z]"); if (x < 6) { p.set(x + 1, 4, 0, "spruce_stairs[facing=west,half=top]"); p.set(x + 3, 4, 0, "spruce_stairs[facing=east,half=top]"); } }
        p.fill(-6, 5, 0, 6, 5, 0, "stripped_spruce_log[axis=x]"); for (int x = -7; x <= 7; x++) { p.set(x, 5, 1, Kit.TEAL.slab("bottom")); p.set(x, 5, 0, Kit.TEAL.slab("top")); p.set(x, 6, -1, Kit.TEAL.slab("bottom")); p.set(x, 5, -1, Kit.TEAL.slab("top")); p.set(x, 6, -2, Kit.TEAL.slab("top")); p.set(x, 6, -3, Kit.TEAL.slab("top")); p.set(x, 7, -3, Kit.TEAL.slab("bottom")); p.set(x, 7, -4, Kit.TEAL.slab("bottom")); p.set(x, 6, -4, "stripped_spruce_log[axis=x]"); }
        // 后墙与陈列架
        for (int x = -6; x <= 6; x++) if ((x + 6) % 4 != 0) { p.fill(x, 1, -4, x, 5, -4, "spruce_planks"); p.set(x, 1, -4, "stone_bricks"); } String[][] it = {{"cod", "cod", "salmon"}, {"tropical_fish", "pufferfish", "tropical_fish"}, {"salmon", "cod", "salmon"}, {"nautilus_shell", "turtle_scute", "nautilus_shell"}, {"cooked_cod", "bread", "cooked_salmon"}, {"kelp", "dried_kelp", "sea_pickle"}}; int k = 0; for (int x : new int[]{-5, -3, -1, 1, 3, 5}) Txt.shelf(p, x, 3, -3, "south", "spruce", it[k++]);
        // 冰台：碎冰、贝类与铜秤
        for (int x = -5; x <= 5; x++) { if (x == -2 || x == 2) continue; p.set(x, 1, -1, Math.abs(x) % 2 == 1 ? "packed_ice" : "snow_block"); p.set(x, 1, 0, Math.abs(x) == 2 ? "air" : "waxed_oxidized_copper_trapdoor[facing=south,open=true]"); }
        String[] top = {"dead_brain_coral_fan[waterlogged=false]", null, "sea_pickle[pickles=3,waterlogged=false]", null, null, "heavy_weighted_pressure_plate", null, null, "dead_horn_coral_fan[waterlogged=false]", null, "sea_pickle[pickles=4,waterlogged=false]"}; for (int x = -5; x <= 5; x++) if (top[x + 5] != null && x != -2 && x != 2) p.set(x, 2, -1, top[x + 5]);
        Txt.frame(p, -4, 2, -1, "up", "{id:\"minecraft:salmon\",count:1}", true); Txt.frame(p, -1, 2, -1, "up", "{id:\"minecraft:cod\",count:1}", true); Txt.frame(p, 1, 2, -1, "up", "{id:\"minecraft:tropical_fish\",count:1}", true); Txt.frame(p, 4, 2, -1, "up", "{id:\"minecraft:salmon\",count:1}", true);
        for (int x : new int[]{-4, 0, 4}) { p.set(x, 4, -2, x == 0 ? "stripped_spruce_log[axis=x]" : "stripped_spruce_log[axis=x]"); p.set(x, 3, -2, "lantern[hanging=true]"); } p.set(-6, 1, -2, "barrel[facing=up]"); p.set(-6, 1, -3, "barrel[facing=up]"); p.set(-6, 2, -3, "barrel[facing=south]"); p.set(6, 1, -3, "barrel[facing=up]"); p.set(6, 1, -2, "composter[level=8]");
        for (int x : new int[]{-3, 1, 5}) if (x < 5) Txt.hang(p, x + 1, 3, 0, "south", "spruce", "white", true, "", x == -3 ? "鲜鱼" : "贝类"); p.set(-2, 3, 0, "air"); p.set(2, 3, 0, "air"); HarborKit.title(p, 0, 5.6, 1, 2, "white", "港湾渔市");
        Meta.add("poi", "港湾渔市", p.wx(0, 2) + .5, 68, p.wz(0, 2) + .5, 180, "半开放的鱼摊棚，冰台上摆着当天的渔获");
    }

    // ---------- 船具行 ----------
    static void chandler(G g, Plan.Plot q) {
        House b = new House(g, q, new House.Style("~stripped_oak_wood*3|oak_planks*2", "smooth_sandstone", "cobblestone*2|stone_bricks*2|andesite", Kit.CLAY, "spruce", "red", "white"), 2, false); b.body().shopFront(null, "glass").windows().roof(1); Pen p = b.p;
        // 橱窗：缆绳、船灯与航海图
        for (int s : new int[]{-1, 1}) { p.fill(s * 2, 1, -2, s * 4, 4, -2, "dark_oak_planks"); p.fill(s * 2, 1, -1, s * 4, 1, -1, "spruce_planks"); p.fill(s * 2, 4, -1, s * 4, 4, -1, "ochre_froglight"); p.clear(s * 2, 2, -1, s * 4, 3, -1); }
        p.set(-4, 2, -1, "stripped_bamboo_block"); p.set(-3, 2, -1, "lantern"); p.set(-2, 2, -1, "stripped_bamboo_block"); Txt.shelf(p, 2, 2, -1, "south", "spruce", "compass", "spyglass", "clock"); Txt.shelf(p, 3, 2, -1, "south", "spruce", "lead", "filled_map", "bundle"); Txt.shelf(p, 4, 2, -1, "south", "spruce", "goat_horn", "iron_chain", "fishing_rod");
        // 楼上船舵
        p.fill(-3, 6, 0, 3, 10, 0, "smooth_sandstone"); p.clear(-3, 6, 1, 3, 11, 2); for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) { double d = Math.hypot(x, y); boolean ax = x == 0 || y == 0; if (d == 0) p.set(x, 8, 1, "gold_block"); else if (d > 1.9 && d < 2.6) p.set(x, 8 + y, 1, ax ? "stripped_dark_oak_wood" : "stripped_spruce_wood"); else if (ax) p.set(x, 8 + y, 1, y == 0 ? "stripped_dark_oak_log[axis=x]" : "stripped_dark_oak_log"); else if (Math.abs(x) == 2 && Math.abs(y) == 2) p.set(x, 8 + y, 1, "dark_oak_fence"); }
        Txt.wall(p, -1, 3, 1, "south", "spruce", "yellow", true, "", "船具行"); Txt.wall(p, 1, 3, 1, "south", "spruce", "white", true, "掌柜出海", "明早开门");
        // 门前木桶与铁锚
        p.set(-4, 1, 1, "barrel[facing=up]"); p.set(-4, 2, 1, "lantern"); p.set(-3, 1, 1, "stripped_bamboo_block"); p.set(3, 1, 1, "barrel[facing=south]"); p.set(4, 1, 1, "barrel[facing=up]"); p.set(4, 2, 1, "potted_fern");
        Meta.add("poi", "船具行", p.wx(0, 3) + .5, 68, p.wz(0, 3) + .5, 180, "缆绳、船灯与航海图，门脸挂着老船舵");
    }
}
