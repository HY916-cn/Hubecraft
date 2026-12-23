package mod;

import java.util.Locale;
import lobby.*;

/** 两间只看橱窗的手艺铺：M10 裁缝铺「针脚」与 M11 陶艺坊「泥与火」。 */
final class MarketCraft {
    static final String SUIT = "light_gray_terracotta", Q = "smooth_quartz", MG = "mangrove";

    /** 裁缝铺：条纹呢料般的墙面、线轴立柱、山墙上的大纽扣。局部坐标：x -4..4，z -10..0，地面 y=0。 */
    static void tailor(Pen p) {
        MarketKit.lot(p, -4, -10, 4, 0, 24, "polished_andesite*2|stone_bricks", null);
        for (int y = 1; y <= 9; y++) { for (int x = -4; x <= 4; x++) for (int z : new int[]{-10, 0}) p.set(x, y, z, Math.abs(x) == 4 || Math.abs(x) == 1 ? Q : SUIT); for (int z = -9; z <= -1; z++) for (int x : new int[]{-4, 4}) p.set(x, y, z, z % 3 == 0 ? Q : SUIT); } p.walls(-4, 1, -10, 4, 1, 0, "polished_andesite*2|stone_bricks");
        // 屋顶与阶梯山墙
        Kit.Tile roof = new Kit.Tile("cinnabar_brick*3|polished_cinnabar|mangrove*2"); Kit.cornice(p, -4, -10, 4, 0, 9, Q); Kit.gable(p, -4, -10, 4, 0, 10, roof, false, 1, Q); p.clear(-5, 10, 1, 5, 17, 1);
        for (int x = -4; x <= 4; x++) { int a = Math.abs(x), t = a >= 3 ? 12 : a == 0 ? 16 : 15; for (int y = 10; y < t; y++) p.set(x, y, 0, a == 4 || a == 1 ? Q : SUIT); p.set(x, t, 0, Q + "_slab"); }
        for (int s : new int[]{-1, 1}) { p.set(s * 4, 12, 0, "stripped_spruce_wood"); p.set(s * 4, 13, 0, s < 0 ? "red_wool" : "blue_wool"); p.set(s * 4, 14, 0, "spruce_slab"); }
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(a) + Math.abs(b) < 4) { boolean hole = Math.abs(a) == 1 && Math.abs(b) == 1; p.set(a, 12 + b, 0, hole ? "gray_concrete" : "polished_cinnabar"); if (!hole) p.set(a, 12 + b, 1, "polished_cinnabar"); } Kit.chimney(p, 2, 12, -8, 4, "bricks*3|granite");
        // 门脸：线轴立柱、门、招牌带
        String[] th = {"red", "yellow", "light_blue", "lime"}; for (int i = 0; i < 4; i++) { int x = new int[]{-4, -1, 1, 4}[i]; p.set(x, 1, 0, "stripped_spruce_wood"); p.fill(x, 2, 0, x, 3, 0, th[i] + "_wool"); p.set(x, 4, 0, "stripped_spruce_wood"); }
        p.fill(-1, 1, -2, 1, 5, -1, MG + "_planks"); Kit.door(p, 0, 1, 0, 1, MG, false); p.fill(0, 3, 0, 0, 4, 0, "glass_pane"); p.set(0, 3, -1, "ochre_froglight"); p.set(0, 4, -1, "ochre_froglight"); p.fill(-4, 5, 0, 4, 5, 0, MG + "_planks");
        for (int s : new int[]{-1, 1}) { for (int i = 2; i <= 3; i++) { p.set(s * i, 1, 0, MG + "_planks"); p.fill(s * i, 2, 0, s * i, 4, 0, "glass_pane"); } for (int i = 2; i <= 4; i++) p.set(s * i, 5, 1, (i & 1) == 0 ? "gray_wool_stairs[facing=north]" : "white_wool_stairs[facing=north]"); p.set(s, 5, 1, "dark_oak_fence"); MarketKit.lantern(p, s, 4, 1); }
        Txt.wall(p, 0, 5, 1, "south", MG, "white", true, "", "针脚裁缝铺"); Txt.wallHang(p, 4, 7, 1, "east", MG, "white", true, "", "针脚", "量体裁衣");
        // 橱窗：身后是一墙布匹
        String[] bolt = {"red", "orange", "yellow", "lime", "cyan", "light_blue", "purple", "magenta", "pink", "white"}; for (int s : new int[]{-1, 1}) for (int i = 2; i <= 3; i++) { int x = s * i; p.fill(x, 1, -2, x, 1, -1, "spruce_planks"); p.fill(x, 2, -2, x, 4, -1, "air"); p.fill(x, 5, -2, x, 5, -1, "spruce_planks"); for (int y = 1; y <= 5; y++) p.set(x, y, -3, y == 1 || y == 5 ? "spruce_planks" : bolt[(y * 4 + (s < 0 ? i : i + 4)) % 10] + "_wool"); MarketKit.lantern(p, s * 2, 4, -1); }
        dress(p, -3, 2, -1, 15, 0xB33A4A, 0x6B2737); dress(p, -2, 2, -2, -10, 0x4F7CAC, 0xE8E0CF); dress(p, 3, 2, -1, -15, 0xE0B252, 0x4B6B4A); p.set(2, 2, -2, "loom[facing=south]"); p.set(2, 2, -1, "pink_carpet"); p.set(3, 2, -2, "white_wool"); p.set(-3, 2, -2, "purple_wool");
        // 二层：挑窗与两侧窄窗
        for (int x : new int[]{-3, 3}) Kit.window(p, x, 7, 0, 1, 2, MG, true, Q);
        for (int x = -1; x <= 1; x++) { p.set(x, 6, 1, MG + "_stairs[facing=north,half=top]"); p.fill(x, 7, 1, x, 8, 1, "glass_pane"); p.set(x, 9, 1, MG + "_planks"); p.fill(x, 7, 0, x, 8, 0, "air"); p.fill(x, 6, -1, x, 9, -1, "white_terracotta"); p.set(x, 6, 0, MG + "_planks"); p.set(x, 9, 0, MG + "_planks"); } for (int x = -2; x <= 2; x++) p.set(x, 9, 2, MG + "_slab[type=top]"); p.set(-2, 9, 1, MG + "_slab[type=top]"); p.set(2, 9, 1, MG + "_slab[type=top]"); p.set(-1, 7, 0, "loom[facing=south]"); p.set(0, 8, 0, "lantern[hanging=true]"); p.set(1, 7, 0, "yellow_wool"); p.set(1, 8, 0, "potted_pink_tulip");
        for (int s : new int[]{-1, 1}) { Pen q = p.at(s * 4, 0, 0).turn(s < 0 ? 1 : 3); for (int z : new int[]{4, 7}) for (int y : new int[]{3, 7}) Kit.window(q, s < 0 ? -z - 1 : z, y, 0, 1, 2, MG, y == 7, Q); } Pen n = p.at(0, 0, -10).turn(2); for (int x : new int[]{-2, 2}) for (int y : new int[]{3, 7}) Kit.window(n, x, y, 0, 1, 2, MG, x > 0, Q);
        p.set(-3, 1, 1, "moss_block"); p.set(-3, 2, 1, "flowering_azalea"); p.set(3, 1, 1, "moss_block"); p.set(3, 2, 1, "flowering_azalea"); for (int s : new int[]{-1, 1}) { p.flap(s * 3, 1, 2, MG, "south"); p.flap(s * 3 + 1, 1, 1, MG, "east"); p.flap(s * 3 - 1, 1, 1, MG, "west"); }
    }
    /** 橱窗人台：盔甲架着染色皮衣。 */
    static void dress(Pen p, int x, int y, int z, double turn, int top, int low) {
        double yaw = switch (p.dir("south")) { case "south" -> 0; case "west" -> 90; case "north" -> 180; default -> 270; } + turn; String[] k = {"chest", "chestplate", "legs", "leggings", "feet", "boots"}; StringBuilder e = new StringBuilder(); for (int i = 0; i < 6; i += 2) e.append(i > 0 ? "," : "").append(k[i]).append(":{id:\"minecraft:leather_").append(k[i + 1]).append("\",count:1,components:{\"minecraft:dyed_color\":").append(i == 0 ? top : low).append("}}");
        p.g.ents.add(String.format(Locale.ROOT, "{id:\"minecraft:armor_stand\",Pos:[%.1fd,%dd,%.1fd],Rotation:[%.1ff,0f],Tags:[\"lobby_statue\"],Invulnerable:1b,NoGravity:1b,ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,equipment:{%s}}", p.wx(x, z) + .5, p.wy(y), p.wz(x, z) + .5, yaw, e));
    }

    /** 陶艺坊：赭土墙、彩釉饰带、露头木梁与平顶晒台，右前角是冒烟的蜂巢窑。局部坐标：x -5..5，z -10..0，地面 y=0。 */
    static void pottery(Pen p) {
        String W = "~terracotta*4|orange_terracotta*.8|packed_mud*.8", T = "smooth_sandstone", CU = "waxed_oxidized_copper", K = "mud_bricks*3|bricks*2|packed_mud";
        MarketKit.lot(p, -5, -10, 5, 0, 20, "stone_bricks*2|andesite", null); p.clear(2, 1, -4, 5, 20, 0); p.fill(2, 0, -4, 5, 0, 0, "mud_bricks*2|packed_mud");
        p.walls(-5, 1, -10, 1, 8, 0, W); p.walls(-5, 1, -10, 5, 8, -5, W); p.fill(-4, 1, -9, 0, 7, -5, "air"); p.walls(-5, 1, -10, 1, 1, 0, "mud_bricks*3|packed_mud"); p.walls(1, 1, -10, 5, 1, -5, "mud_bricks*3|packed_mud"); p.fill(-4, 7, -9, 0, 7, -1, "spruce_planks"); p.fill(1, 7, -9, 4, 7, -6, "spruce_planks");
        // 彩釉饰带、女儿墙与木梁头
        for (int x = -5; x <= 1; x++) { p.set(x, 6, 0, (x & 1) == 0 ? "light_blue_glazed_terracotta" : "white_glazed_terracotta"); p.set(x, 9, 0, "mud_brick_slab"); } for (int z = -10; z <= 0; z++) { p.set(-5, 6, z, (z & 1) == 0 ? "light_blue_glazed_terracotta" : "white_glazed_terracotta"); p.set(-5, 9, z, "mud_brick_slab"); if (z <= -5) { p.set(5, 6, z, (z & 1) == 0 ? "light_blue_glazed_terracotta" : "white_glazed_terracotta"); p.set(5, 9, z, "mud_brick_slab"); } else p.set(1, 9, z, "mud_brick_slab"); } for (int x = -4; x <= 4; x++) { p.set(x, 9, -10, "mud_brick_slab"); p.set(x, 6, -10, (x & 1) == 0 ? "light_blue_glazed_terracotta" : "white_glazed_terracotta"); if (x > 1) p.set(x, 9, -5, "mud_brick_slab"); }
        for (int x = -4; x <= 0; x += 2) p.set(x, 7, 1, "stripped_oak_log[axis=z]"); for (int z = -9; z <= -1; z += 2) p.set(-6, 7, z, "stripped_oak_log[axis=x]");
        // 蜂巢窑
        double[] r = {2.5, 2.5, 2.5, 2.3, 2, 1.5, 1.1, 1, 1, 1}; for (int y = 1; y <= 10; y++) p.disc(3, y, -2, r[y - 1], K); p.clear(3, 1, 0, 3, 2, 0); p.set(3, 1, -1, "campfire[facing=south]"); p.set(3, 2, -1, "air"); p.set(3, 3, 0, "chiseled_copper"); p.set(3, 0, 0, "bricks"); for (int s : new int[]{-1, 1}) p.fill(3 + s, 1, 0, 3 + s, 3, 0, "bricks"); p.set(3, 11, -2, "campfire"); for (int[] c : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) p.set(3 + c[0], 11, -2 + c[1], "mud_brick_slab"); for (int[] c : new int[][]{{5, 0}, {5, -4}}) if (p.air(c[0], 1, c[1])) { p.set(c[0], 1, c[1], "stripped_oak_log[axis=x]"); p.set(c[0], 2, c[1], "stripped_oak_log[axis=x]"); }
        // 拱窗与门
        p.fill(-4, 1, 0, -2, 1, 0, T); p.fill(-5, 2, 0, -1, 5, 0, T); p.fill(-4, 2, 0, -2, 4, 0, "glass_pane"); p.set(-4, 4, 0, T + "_stairs[facing=west,half=top]"); p.set(-2, 4, 0, T + "_stairs[facing=east,half=top]"); p.fill(0, 1, -1, 0, 4, -1, "stripped_dark_oak_wood"); Kit.door(p, 0, 1, 0, 1, CU, false); p.set(0, 3, 0, T); p.fill(1, 1, 0, 1, 4, 0, T); p.fill(-1, 1, 0, -1, 4, 0, T); Kit.sconce(p, -1, 5, 0, "lantern"); Txt.wall(p, 0, 4, 1, "south", "spruce", "yellow", true, "", "泥与火", "陶艺坊"); Txt.wallHang(p, -5, 5, 1, "west", "spruce", "yellow", true, "", "泥与火", "手作陶器");
        // 橱窗：拉坯台、泥料与成品架
        p.fill(-4, 1, -2, -1, 1, -1, "spruce_planks"); p.fill(-4, 2, -2, -2, 4, -1, "air"); p.fill(-4, 5, -2, -1, 5, -1, "spruce_planks"); p.fill(-1, 2, -2, -1, 4, -1, "white_terracotta"); p.fill(-4, 1, -3, -1, 5, -3, "white_terracotta"); for (int x = -4; x <= -2; x++) for (int y = 3; y <= 4; y++) Txt.shelf(p, x, y, -2, "south", "oak", new String[][]{{"flower_pot", "bowl", "flower_pot"}, {"brick", "decorated_pot", "brick"}, {"heart_pottery_sherd", "archer_pottery_sherd", "howl_pottery_sherd"}}[(x + y + 9) % 3]);
        p.set(-3, 2, -1, "stonecutter[facing=south]"); jar(p, -3, 3, -1, "flow", "heart"); p.set(-4, 2, -1, "clay"); jar(p, -2, 2, -1, "burn", "friend"); p.set(-4, 2, -2, "barrel[facing=up]"); p.set(-2, 2, -2, "composter[level=8]"); MarketKit.lantern(p, -4, 4, -1);
        // 门外的陶罐
        p.set(-4, 1, 1, "spruce_stairs[facing=west,half=top]"); p.set(-3, 1, 1, "spruce_slab[type=top]"); p.set(-2, 1, 1, "spruce_stairs[facing=east,half=top]"); jar(p, -4, 2, 1, "scrape", "flow"); p.set(-3, 2, 1, "potted_cactus"); jar(p, -2, 2, 1, "heart", "howl"); jar(p, 1, 1, 1, "sheaf", "sheaf");
        // 晒台：成排的陶罐与遮阳布
        p.fill(-4, 8, -9, 0, 8, -1, "~packed_mud*3|mud_bricks"); p.fill(1, 8, -9, 4, 8, -6, "~packed_mud*3|mud_bricks"); for (int x = -4; x <= 0; x += 2) { jar(p, x, 9, -1, "plenty", "miner"); p.set(x, 9, -3, "terracotta"); p.set(x, 10, -3, "flower_pot"); } for (int x : new int[]{-4, 0}) for (int z : new int[]{-8, -5}) p.fill(x, 9, z, x, 11, z, "oak_fence"); for (int x = -4; x <= 0; x++) for (int z = -8; z <= -5; z++) p.set(x, 12, z, (x & 1) == 0 ? "white_wool_slab" : "orange_wool_slab"); p.set(2, 9, -7, "potted_cactus"); jar(p, 3, 9, -8, "danger", "snort");
        // 侧面与背面的窗
        Pen w = p.at(-5, 0, 0).turn(1), n = p.at(0, 0, -10).turn(2), e = p.at(5, 0, 0).turn(3); for (int z : new int[]{-9, -6}) Kit.window(w, z, 3, 0, 2, 2, CU, z == -6, W); for (int x : new int[]{-4, 0, 3}) Kit.window(n, x, 3, 0, 1, 2, CU, x == 0, W); Kit.window(e, 7, 3, 0, 1, 2, CU, true, W);
    }
    /** 带纹样的陶罐。 */
    static void jar(Pen p, int x, int y, int z, String a, String b) { p.set(x, y, z, "decorated_pot[facing=south]"); StringBuilder q = new StringBuilder("{id:\"minecraft:decorated_pot\",sherds:{"); for (String k : new String[]{"back", "left", "right", "front"}) q.append(k.equals("back") ? "" : ",").append(k).append(":{id:\"minecraft:").append(k.equals("back") || k.equals("front") ? a : b).append("_pottery_sherd\",count:1}"); p.nbt(x, y, z, q.append("}}").toString()); }
}
