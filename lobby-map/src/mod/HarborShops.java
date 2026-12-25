package mod;

import java.util.Locale;
import lobby.*;

/** 潜水用品店与船具行的橱窗、半开放的渔市棚。 */
final class HarborShops {
    static void build(G g) { dive(g, Upper.plot("H2")); fish(g); chandler(g, Upper.plot("H6")); }

    // ---------- 潜水用品店 ----------
    static void dive(G g, Plan.Plot q) {
        House b = new House(g, q, new House.Style("smooth_quartz*4|white_concrete", "prismarine_brick", "dark_prismarine", Kit.TERRA, "waxed_oxidized_copper", "light_blue", "white"), 2, false); b.body().shopFront("glass").windows().roof(1); Pen p = b.p;
        // 通长三扇橱窗，以立面中线对称：正中珊瑚水箱，两侧各一套铜盔潜水服
        String t = "prismarine_bricks"; p.fill(-5, 1, 0, 4, 1, 0, t); p.fill(-5, 2, 0, 4, 3, 0, "glass"); for (int x : new int[]{-3, 2}) { p.fill(x, 1, 0, x, 3, 0, t); p.fill(x, 1, -2, x, 4, -1, "smooth_quartz"); }
        p.fill(-2, 1, -3, 1, 4, -3, "light_blue_concrete"); p.fill(-2, 1, -2, 1, 1, -1, "smooth_sandstone"); p.fill(-2, 2, -2, 1, 3, -1, "water"); p.fill(-2, 4, -2, 1, 4, -1, "sea_lantern");
        p.set(-2, 2, -1, "brain_coral_block"); p.set(-2, 3, -1, "brain_coral_fan[waterlogged=true]"); p.set(-1, 2, -1, "sea_pickle[pickles=4,waterlogged=true]"); p.set(0, 2, -1, "fire_coral[waterlogged=true]"); p.set(1, 2, -1, "tube_coral_block"); p.set(1, 3, -1, "bubble_coral[waterlogged=true]"); p.set(-1, 2, -2, "horn_coral_block"); p.set(-1, 3, -2, "horn_coral[waterlogged=true]"); p.set(0, 2, -2, "bubble_coral_block"); p.set(0, 3, -2, "tube_coral_fan[waterlogged=true]");
        for (int x : new int[]{-5, 3}) { p.fill(x, 1, -2, x + 1, 4, -2, "dark_prismarine"); p.fill(x, 1, -1, x + 1, 1, -1, "smooth_quartz"); p.fill(x, 2, -1, x + 1, 3, -1, "air"); p.fill(x, 4, -1, x + 1, 4, -1, "ochre_froglight"); suit(p, x, 2, -1); }
        // 楼上正中的铜潜水头盔：球形盔体、金圈面窗、两侧小窗与领座
        p.fill(-4, 6, 0, 3, 10, 0, "smooth_quartz"); p.clear(-5, 6, 1, 4, 12, 3); double cx = -.5; for (int x = -4; x <= 3; x++) for (int y = 6; y <= 12; y++) for (int z = 0; z <= 3; z++) if (Math.sqrt((x - cx) * (x - cx) + (y - 8.5) * (y - 8.5) + z * z * 1.5) <= 3.65) p.set(x, y, z, "waxed_copper_block");
        for (int x = -2; x <= 1; x++) for (int y = 7; y <= 10; y++) { boolean c = (x == -2 || x == 1) && (y == 7 || y == 10), in = x > -2 && x < 1 && y > 7 && y < 10; if (c) continue; p.set(x, y, 3, in ? "air" : "gold_block"); if (in) { p.set(x, y, 2, "light_blue_stained_glass"); p.set(x, y, 1, "sea_lantern"); } } for (int x = -4; x <= 3; x++) p.set(x, 5, 1, "waxed_exposed_cut_copper"); for (int x = -3; x <= 2; x++) p.set(x, 5, 2, "waxed_exposed_cut_copper");
        for (int x : new int[]{-4, 3}) { p.fill(x, 8, 1, x, 9, 1, "waxed_exposed_copper"); } p.set(-1, 12, 1, "waxed_lightning_rod"); p.set(0, 12, 1, "waxed_lightning_rod");
        Meta.add("poi", "潜水店", p.wx(-1, 3) + .5, 68, p.wz(-1, 3) + .5, 180, "橱窗里有珊瑚水箱与潜水服，楼上挂着铜潜水头盔");
    }
    /** 两格橱窗正中的潜水服：铜盔、深蓝衣裤与铜靴；x 为左边一格。 */
    static void suit(Pen p, int x, int y, int z) {
        String dye = "\",count:1,components:{\"minecraft:dyed_color\":2047886}}"; p.g.ents.add(String.format(Locale.ROOT, "{id:\"minecraft:armor_stand\",Pos:[%.1fd,%dd,%.1fd],Rotation:[%.1ff,0f],Tags:[\"lobby_statue\"],Invulnerable:1b,NoGravity:1b,ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,equipment:{head:{id:\"minecraft:copper_helmet\",count:1},chest:{id:\"minecraft:leather_chestplate%s,legs:{id:\"minecraft:leather_leggings%s,feet:{id:\"minecraft:copper_boots\",count:1}}}",
            (p.wx(x, z) + p.wx(x + 1, z)) / 2.0 + .5, p.wy(y), (p.wz(x, z) + p.wz(x + 1, z)) / 2.0 + .5, switch (p.dir("south")) { case "south" -> 0.0; case "west" -> 90.0; case "north" -> 180.0; default -> 270.0; }, dye, dye));
    }

    // ---------- 渔市棚 ----------
    static void fish(G g) {
        for (int z = 109; z <= 110; z++) { g.set(120, 67, z, "grass_block"); g.h[G.col(120, z)] = 67; } Pen p = Pen.site(g, 128, 67, 111, "south"); p.clear(-6, 1, -4, 6, 7, 0); p.fill(-6, -2, -4, 6, -1, 0, "stone_bricks"); p.fill(-6, 0, -4, 6, 0, 0, "~stone_bricks*3|polished_andesite*2|andesite"); p.markRect(-7, -4, 7, 0, G.BUILD);
        for (int x = -6; x <= 6; x += 4) { for (int z : new int[]{0, -4}) { p.set(x, 1, z, "chiseled_stone_bricks"); p.fill(x, 2, z, x, z == 0 ? 4 : 5, z, "stripped_spruce_log"); } p.set(x, 4, -2, "stripped_spruce_log[axis=z]"); p.set(x, 4, -1, "stripped_spruce_log[axis=z]"); p.set(x, 4, -3, "stripped_spruce_log[axis=z]"); if (x < 6) { p.set(x + 1, 4, 0, "spruce_stairs[facing=west,half=top]"); p.set(x + 3, 4, 0, "spruce_stairs[facing=east,half=top]"); } } p.fill(-1, 4, 0, 1, 4, 0, "stripped_spruce_log[axis=x]"); Board.at(p.g, 126, 71, 112, "south", "招牌", "渔市", 5, 1);
        p.fill(-6, 5, 0, 6, 5, 0, "stripped_spruce_log[axis=x]"); for (int x = -7; x <= 7; x++) { p.set(x, 5, 1, Kit.TEAL.slab("bottom")); p.set(x, 5, 0, Kit.TEAL.slab("top")); p.set(x, 6, -1, Kit.TEAL.slab("bottom")); p.set(x, 5, -1, Kit.TEAL.slab("top")); p.set(x, 6, -2, Kit.TEAL.slab("top")); p.set(x, 6, -3, Kit.TEAL.slab("top")); p.set(x, 7, -3, Kit.TEAL.slab("bottom")); p.set(x, 7, -4, Kit.TEAL.slab("bottom")); p.set(x, 6, -4, "stripped_spruce_log[axis=x]"); }
        // 每间一种鱼：冰台上平铺三条，身后木墙上再挂三条
        for (int x = -6; x <= 6; x++) if ((x + 6) % 4 != 0) { p.fill(x, 1, -4, x, 5, -4, "spruce_planks"); p.set(x, 1, -4, "stone_bricks"); String f = "{id:\"minecraft:" + (x < -2 ? "salmon" : x < 2 ? "cod" : "tropical_fish") + "\",count:1}"; p.set(x, 1, -1, "packed_ice"); p.set(x, 1, 0, "waxed_oxidized_copper_trapdoor[facing=south,open=true]"); Txt.frame(p, x, 2, -1, "up", f, true); Txt.frame(p, x, 3, -3, "south", f, true); }
        for (int x : new int[]{-4, 0, 4}) { p.set(x, 4, -2, "stripped_spruce_log[axis=x]"); p.set(x, 3, -2, "lantern[hanging=true]"); }
        Meta.add("poi", "渔市", p.wx(0, 2) + .5, 68, p.wz(0, 2) + .5, 180, "半开放的鱼摊棚，冰台上摆着当天的渔获");
    }

    // ---------- 船具行 ----------
    /** 大铁锚，立在三格宽、三格高的橱窗正中：锚环、横杆、锚柄与两只弯起的锚爪；(x,y,z) 为底边中间一格。 */
    static void anchor(Pen p, int x, int y, int z) {
        String t = "lobby_statue", m = "polished_blackstone"; double cx = p.wx(x, z) + .5, cy = p.wy(y), cz = p.wz(x, z) + .5, r = 1.02;
        Txt.block(p.g, t, cx, cy + 1.25, cz, .26, 2.1, .24, 0, 0, m, ""); Txt.block(p.g, t, cx, cy + 1.98, cz, 1.3, .2, .22, 0, 0, m, ""); for (int k : new int[]{-1, 1}) Txt.block(p.g, t, cx + k * .65, cy + 1.98, cz, .16, .32, .26, 0, 0, m, "");
        for (int i = 0; i < 8; i++) { double a = Math.PI / 4 * i; Txt.block(p.g, t, cx + .2 * Math.sin(a), cy + 2.52 - .2 * Math.cos(a), cz, .2, .09, .12, 0, 45 * i, m, ""); }
        for (int d = -60; d <= 60; d += 20) { double a = Math.toRadians(d); Txt.block(p.g, t, cx + r * Math.sin(a), cy + 1.3 - r * Math.cos(a), cz, .4, .26, .22, 0, d, m, ""); }
        for (int k : new int[]{-1, 1}) { double a = Math.toRadians(76); Txt.block(p.g, t, cx + k * r * Math.sin(a), cy + 1.3 - r * Math.cos(a), cz, .46, .46, .2, 0, k * 76 + 45, m, ""); }
    }
    static void chandler(G g, Plan.Plot q) {
        House b = new House(g, q, new House.Style("~stripped_oak_wood*3|oak_planks*2", "smooth_sandstone", "cobblestone*2|stone_bricks*2|andesite", Kit.CLAY, "spruce", "red", "white"), 2, false); b.body().shopFront("glass").windows().roof(1); Pen p = b.p;
        // 通长三扇橱窗：正中一只落地大铁锚，两侧架上是缆绳与航海仪器，上方挂船灯
        String t = "smooth_sandstone"; p.fill(-4, 1, 0, 4, 1, 0, t); p.fill(-4, 2, 0, 4, 3, 0, "glass"); p.fill(-1, 1, 0, 1, 3, 0, "glass"); for (int x : new int[]{-2, 2}) { p.fill(x, 1, 0, x, 3, 0, t); p.fill(x, 1, -1, x, 4, -1, "dark_oak_planks"); }
        p.fill(-1, 1, -2, 1, 4, -2, "white_concrete"); p.fill(-1, 1, -1, 1, 3, -1, "air"); p.fill(-1, 4, -1, 1, 4, -1, "ochre_froglight"); anchor(p, 0, 1, -1);
        for (int x : new int[]{-4, 3}) { p.fill(x, 1, -2, x + 1, 4, -2, "dark_oak_planks"); p.fill(x, 1, -1, x + 1, 1, -1, "spruce_planks"); p.fill(x, 4, -1, x + 1, 4, -1, "spruce_planks"); for (int i = 0; i < 2; i++) { p.set(x + i, 3, -1, "lantern[hanging=true]"); Txt.shelf(p, x + i, 2, -1, "south", "spruce", new String[][]{{"lead", "lead", "lead"}, {"fishing_rod", "tripwire_hook", "fishing_rod"}, {"compass", "spyglass", "clock"}, {"map", "goat_horn", "map"}}[(x < 0 ? 0 : 2) + i]); } }
        // 楼上船舵
        p.fill(-3, 6, 0, 3, 10, 0, "smooth_sandstone"); p.clear(-3, 6, 1, 3, 11, 2); for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) { double d = Math.hypot(x, y); boolean ax = x == 0 || y == 0; if (d == 0) p.set(x, 8, 1, "gold_block"); else if (d > 1.9 && d < 2.6) p.set(x, 8 + y, 1, ax ? "stripped_dark_oak_wood" : "stripped_spruce_wood"); else if (ax) p.set(x, 8 + y, 1, y == 0 ? "stripped_dark_oak_log[axis=x]" : "stripped_dark_oak_log"); else if (Math.abs(x) == 2 && Math.abs(y) == 2) p.set(x, 8 + y, 1, "dark_oak_fence"); }
        Meta.add("poi", "船具行", p.wx(0, 3) + .5, 68, p.wz(0, 3) + .5, 180, "橱窗里立着一只大铁锚，门脸挂着老船舵");
    }
}
