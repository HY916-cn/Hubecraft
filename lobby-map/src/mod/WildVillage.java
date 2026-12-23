package mod;

import lobby.*;
import java.util.*;

/** 西岸村舍 W0~W4：石墙木构的农舍、长屋、磨坊主之家与陶土小院，以及屋前屋后的瓜田、果园和田垄。 */
final class WildVillage {
    static final String R = WildKit.RUBBLE, PL = WildKit.PLASTER, B = WildKit.BEAM; static final Kit.Tile STRAW = WildKit.STRAW, CLAY = WildKit.CLAY;
    static Plan.Plot plot(String id) { for (Plan.Plot q : Plan.PLOTS) if (q.id().equals(id)) return q; throw new IllegalArgumentException(id); }

    static void build(G g, Terrain t) {
        banks(g, t); farmhouse(site(g, "W0")); cottage(site(g, "W1")); longhouse(site(g, "W2")); miller(site(g, "W3")); pottery(site(g, "W4")); gardens(g, t); green(g, t); henhouse(g, t);
    }
    /** 屋后切坡放缓成草坡。 */
    static void banks(G g, Terrain t) { new WildLand(g, t, -148, 3, -108, 52).level(WildLand.rect(-127, 15, -117, 26, 0), 78, .8, 1).level(WildLand.rect(-129, 31, -119, 41, 0), 76, .8, 1).apply(); }
    /** 清场并铺基座，返回局部画笔。 */
    static Pen site(G g, String id) {
        Plan.Plot q = plot(id); Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); int x0 = -(q.w() / 2), x1 = x0 + q.w() - 1, z0 = -(q.d() - 1); p.clear(x0 - 1, 1, z0 - 1, x1 + 1, 18, 0); p.fill(x0, -4, z0, x1, -1, 0, R); p.fill(x0, 0, z0, x1, 0, 0, "grass_block"); p.markRect(x0, z0, x1, 0, G.BUILD); return p;
    }
    /** 石墙：首层满砌毛石，四角与勒脚用大块料石。 */
    static void stone(Pen p, int x1, int z1, int x2, int z2, int y1, int y2) { p.fill(x1, y1 - 1, z1, x2, y1 - 1, z2, R); p.walls(x1, y1, z1, x2, y2, z2, R); for (int x : new int[]{x1, x2}) for (int z : new int[]{z1, z2}) for (int y = y1; y <= y2; y++) p.set(x, y, z, y % 2 == 0 ? "stone_bricks" : "polished_andesite"); }
    static void win(Pen p, int x, int y, int z, int w, int h, boolean lit, String frame, boolean box, int seed) { Kit.window(p, x, y, z, w, h, "spruce", lit, frame); if (box) { Kit.flowerBox(p, x, y - 1, z, w, "spruce"); } else Kit.sill(p, x, y, z, w, "spruce", seed); }
    /** 三格宽老虎窗，正面在 z。 */
    static void dormer(Pen p, int cx, int y, int z, Kit.Tile t, String wall) {
        p.fill(cx - 1, y, z - 3, cx + 1, y + 1, z, wall); p.set(cx, y, z, "glass_pane"); p.set(cx, y + 1, z, "glass_pane"); p.set(cx, y, z - 1, "ochre_froglight"); p.set(cx, y + 1, z - 1, "ochre_froglight");
        for (int k = 1; k >= -4; k--) { p.set(cx - 2, y + 1, z + k, t.stair("east", false)); p.set(cx + 2, y + 1, z + k, t.stair("west", false)); p.set(cx - 1, y + 2, z + k, t.stair("east", false)); p.set(cx + 1, y + 2, z + k, t.stair("west", false)); p.set(cx, y + 2, z + k, t.full()); p.set(cx, y + 3, z + k, t.slab("bottom")); }
        for (int x : new int[]{cx - 2, cx + 2}) p.set(x, y + 1, z + 1, "air"); 
    }

    // ---------- W0 石墙农舍：山墙临街，木廊与柴棚 ----------
    static void farmhouse(Pen p) {
        stone(p, -5, -9, 1, -2, 1, 4); p.fill(-4, 0, -8, 0, 0, -3, "spruce_planks"); p.ring(-5, 5, -9, 1, -2, B + "[axis=x]"); for (int z = -8; z <= -3; z++) for (int x : new int[]{-5, 1}) p.set(x, 5, z, B + "[axis=z]");
        Kit.gable(p, -5, -9, 1, -2, 6, CLAY, false, 1, PL); p.set(-2, 6, -2, B); p.set(-4, 6, -2, B + "[axis=x]"); p.set(0, 6, -2, B + "[axis=x]"); p.set(-2, 8, -2, B); p.set(-2, 7, -2, "glass_pane"); p.set(-2, 7, -3, "ochre_froglight"); p.set(-2, 9, -1, "spruce_fence");
        // 木廊
        for (int x : new int[]{-5, -2, 1}) { p.fill(x, 1, 0, x, 2, 0, "stripped_spruce_log"); p.set(x, 3, 0, "spruce_stairs[facing=north,half=top]"); } for (int x = -6; x <= 2; x++) { p.set(x, 4, -1, CLAY.slab("top")); p.set(x, 4, 0, CLAY.slab("bottom")); p.set(x, 3, 1, CLAY.slab("top")); } p.fill(-5, 0, -1, 1, 0, 0, "~spruce_planks*3|stripped_spruce_log[axis=x]");
        Kit.door(p, 0, 1, -2, 1, "spruce", false); p.set(0, 3, -2, "stripped_dark_oak_log[axis=x]"); win(p, -4, 2, -2, 2, 2, true, R, false, 11); p.set(-4, 1, -1, "spruce_stairs[facing=north]"); p.set(-3, 1, -1, "spruce_stairs[facing=north]"); p.set(-5, 1, -1, "barrel[facing=up]"); p.set(-5, 2, -1, "potted_fern"); p.set(1, 1, -1, "decorated_pot"); p.set(-1, 4, -1, CLAY.full()); p.set(-1, 3, -1, "lantern[hanging=true]");
        for (int k = 0; k < 3; k++) p.set(-5, 1 + k, 0, k == 2 ? "spruce_stairs[facing=north,half=top]" : "stripped_spruce_log"); for (int i = 0; i < 2; i++) p.setIfAir(-6, 1 + i, 0, "vine[east=true]");
        // 柴棚
        p.fill(2, 0, -8, 4, 0, -3, WildKit.CLOD); for (int z : new int[]{-8, -5, -3}) p.fill(4, 1, z, 4, 2, z, "stripped_spruce_log"); for (int z = -9; z <= -2; z++) { p.set(2, 4, z, CLAY.stair("west", false)); p.set(3, 3, z, CLAY.stair("west", false)); p.set(3, 4, z, "air"); p.set(4, 3, z, CLAY.slab("bottom")); p.set(5, 2, z, CLAY.slab("top")); }
        for (int z = -8; z <= -4; z++) for (int y = 1; y <= 2; y++) p.set(2, y, z, (y == 1 || z != -4 ? "spruce_log" : "oak_log") + "[axis=x]"); p.set(3, 1, -8, "oak_log[axis=x]"); p.set(3, 1, -7, "spruce_log[axis=x]"); p.set(3, 1, -4, "stripped_oak_log"); p.set(4, 1, -4, "composter[level=4]");
        // 侧窗与烟囱
        Pen s = p.at(-5, 0, -5).turn(1); win(s, -2, 2, 0, 1, 2, false, R, false, 5); win(s, 1, 2, 0, 1, 2, true, R, false, 6); Kit.chimney(p, -4, 6, -7, 5, "cobblestone*2|stone_bricks|mossy_cobblestone"); p.fill(-5, 1, -8, -6, 3, -6, R); p.fill(-5, 4, -8, -6, 4, -6, "cobblestone_slab|mossy_cobblestone_slab");
    }

    // ---------- W1 茅草小屋：低檐、老虎窗与前庭花圃 ----------
    static void cottage(Pen p) {
        stone(p, -4, -8, 4, -2, 1, 1); WildKit.frame(p, -4, -8, 4, -2, 2, 4, PL, B, 4); p.walls(-4, 2, -8, 4, 2, -2, R); for (int x : new int[]{-4, 0, 4}) for (int z : new int[]{-8, -2}) p.fill(x, 2, z, x, 4, z, B); p.fill(-3, 0, -7, 3, 0, -3, "spruce_planks");
        WildKit.thatch(p, -4, -8, 4, -2, 5, STRAW, true, 2, 1, PL, "spruce"); dormer(p, 0, 5, -3, STRAW, PL);
        p.fill(-1, 2, -2, 1, 3, -2, PL); Kit.door(p, 0, 1, -2, 1, "spruce", false); for (int x : new int[]{-1, 1}) p.fill(x, 1, -2, x, 3, -2, B); p.set(0, 3, -2, B + "[axis=x]"); win(p, -3, 2, -2, 1, 2, true, PL, false, 3); win(p, 3, 2, -2, 1, 2, true, PL, false, 9);
        p.fill(-1, 0, -1, 1, 0, 0, "~cobblestone|mossy_cobblestone|andesite"); for (int x : new int[]{-4, -3, -2, 2, 3, 4}) for (int z = -1; z <= 0; z++) p.set(x, 1, z, z == -1 ? "~rose_bush|peony|lilac" : "~poppy|allium|oxeye_daisy|azure_bluet"); for (int x : new int[]{-4, -3, -2, 2, 3, 4}) { String n = G.name(p.get(x, 1, -1)); p.set(x, 2, -1, n + "[half=upper]"); }
        p.set(-1, 2, -1, "lantern[hanging=true]"); p.set(-1, 3, -1, "spruce_fence"); p.set(1, 1, -1, "barrel[facing=up]"); p.set(1, 2, -1, "potted_red_tulip");
        // 端墙石烟囱
        p.fill(4, 1, -6, 5, 3, -4, "cobblestone*3|stone_bricks|mossy_cobblestone"); p.fill(5, 4, -5, 5, 9, -5, "cobblestone*3|stone_bricks|mossy_cobblestone"); p.set(5, 4, -6, "cobblestone_stairs[facing=south]"); p.set(5, 4, -4, "cobblestone_stairs[facing=north]"); Kit.chimney(p, 5, 8, -5, 2, "stone_bricks"); Pen s = p.at(-4, 0, -5).turn(1); win(s, 0, 2, 0, 1, 2, true, PL, false, 7);
    }

    // ---------- W2 长屋：谷仓门、干草阁楼与住人的一端 ----------
    static void longhouse(Pen p) {
        stone(p, -5, -9, 5, -1, 1, 3); p.fill(-4, 0, -8, 4, 0, -2, "spruce_planks"); WildKit.thatch(p, -5, -9, 5, -1, 4, STRAW, true, 1, 2, PL, "spruce");
        p.fill(-5, 0, 0, 5, 0, 0, "~cobblestone*2|andesite|mossy_cobblestone"); // 门前石阶
        // 谷仓横山墙
        p.fill(-5, 4, -4, -1, 5, -1, PL); for (int x : new int[]{-5, -1}) p.fill(x, 4, -1, x, 5, -1, B); p.fill(-4, 6, -4, -2, 6, -1, PL); p.set(-3, 7, -1, PL); p.fill(-4, 4, -1, -2, 4, -1, B + "[axis=x]"); p.set(-3, 5, -1, "stripped_spruce_wood"); p.set(-3, 5, 0, "spruce_trapdoor[facing=south,open=true]"); p.set(-3, 6, -1, B + "[axis=x]");
        for (int k = 0; k >= -5; k--) { for (int i = -1; i <= 1; i++) { p.set(-5 + i, 6 + i, k, STRAW.stair("east", false)); p.set(-1 - i, 6 + i, k, STRAW.stair("west", false)); } p.set(-3, 7, k, STRAW.full()); p.set(-3, 8, k, "spruce_slab"); } p.set(-6, 5, 0, STRAW.stair("east", false)); p.set(-3, 7, 0, "stripped_dark_oak_log[axis=z]"); p.set(-3, 6, 0, "iron_chain"); p.set(-3, 5, 1, "air");
        p.fill(-4, 1, -1, -2, 3, -1, "stripped_spruce_wood"); for (int x = -4; x <= -2; x++) for (int y = 1; y <= 3; y++) p.set(x, y, 0, "spruce_trapdoor[facing=south,open=true]"); for (int x : new int[]{-5, -1}) p.fill(x, 1, -1, x, 3, -1, B);
        // 住人一端
        Kit.door(p, 2, 1, -1, 1, "dark_oak", false); p.set(2, 3, -1, B + "[axis=x]"); win(p, 0, 2, -1, 1, 2, true, R, false, 4); win(p, 4, 2, -1, 1, 2, true, R, false, 8); p.set(4, 1, 0, "~azalea_leaves|flowering_azalea_leaves"); p.set(5, 1, 0, "~azalea_leaves|flowering_azalea_leaves"); p.set(5, 2, 0, "flowering_azalea_leaves"); p.set(0, 1, 0, "spruce_stairs[facing=north]"); p.set(1, 1, 0, "lantern"); p.set(-6, 1, 0, "hay_block"); p.set(-6, 1, -1, "hay_block[axis=x]"); p.set(-6, 2, -1, "hay_block"); p.set(-6, 1, -2, "barrel[facing=up]");
        Pen s = p.at(5, 0, -5).turn(3); win(s, -2, 2, 0, 1, 2, false, R, false, 2); win(s, 1, 2, 0, 1, 2, true, R, false, 3); Kit.chimney(p, 3, 6, -5, 4, "cobblestone*2|stone_bricks|mossy_cobblestone");
    }

    // ---------- W3 磨坊主之家：石基、出挑木楼与临河阳台 ----------
    static void miller(Pen p) {
        stone(p, -4, -8, 4, -1, 1, 3); p.fill(-3, 0, -7, 3, 0, -2, "spruce_planks"); WildKit.frame(p, -4, -8, 4, 0, 4, 7, PL, B, 4); p.fill(-3, 4, -7, 3, 4, -1, "spruce_planks"); for (int x : new int[]{-4, 0, 4}) p.set(x, 3, 0, "dark_oak_stairs[facing=north,half=top]");
        Kit.gable(p, -4, -8, 4, 0, 8, CLAY, false, 1, PL); for (int z : new int[]{0, -8}) { p.fill(0, 8, z, 0, 11, z, B); p.fill(-2, 9, z, 2, 9, z, B + "[axis=x]"); for (int x : new int[]{-1, 1}) { p.set(x, 10, z, "glass_pane"); p.set(x, 10, z == 0 ? -1 : -7, "ochre_froglight"); } }
        Kit.door(p, -2, 1, -1, 1, "spruce", false); p.set(-2, 3, -1, "stone_bricks"); win(p, 1, 2, -1, 2, 2, true, R, false, 12); win(p, -3, 5, 0, 2, 2, true, PL, true, 5); win(p, 2, 5, 0, 2, 2, false, PL, true, 6); p.set(-4, 1, 0, "barrel[facing=up]"); p.set(-4, 2, 0, "potted_oxeye_daisy"); p.set(3, 1, 0, "~azalea_leaves|flowering_azalea_leaves"); p.set(4, 1, 0, "flowering_azalea_leaves"); p.set(4, 2, 0, "azalea_leaves"); p.set(0, 3, 0, B + "[axis=z]"); p.set(0, 2, 0, "lantern[hanging=true]");
        // 临河阳台
        Pen b = p.at(0, 0, -8).turn(2); for (int x = -3; x <= 3; x++) for (int z = 1; z <= 2; z++) b.set(x, 4, z, "spruce_slab[type=top]"); for (int x = -3; x <= 3; x++) b.set(x, 5, 2, "spruce_fence"); for (int x : new int[]{-3, 3}) { b.set(x, 5, 1, "spruce_fence"); b.set(x, 4, 2, "stripped_spruce_log"); b.set(x, 4, 1, "spruce_planks"); b.set(x, 3, 1, "spruce_stairs[facing=south,half=top]"); for (int y = 3; y >= -4 && b.air(x, y, 2); y--) b.set(x, y, 2, "stripped_spruce_log"); } b.set(-2, 6, 2, "potted_pink_tulip"); b.set(1, 6, 2, "potted_allium"); Kit.window(b, 0, 5, 0, 1, 2, null, true, PL); win(b, -3, 5, 0, 1, 2, false, PL, false, 3); win(b, 3, 5, 0, 1, 2, false, PL, false, 4); win(b, -1, 2, 0, 2, 1, true, R, false, 3);
        for (int q : new int[]{1, 3}) { Pen s = p.at(q == 1 ? -4 : 4, 0, -4).turn(q); win(s, -2, 5, 0, 1, 2, q == 3, PL, false, q); win(s, 2, 5, 0, 1, 2, q == 1, PL, false, q + 9); win(s, 0, 2, 0, 1, 1, true, R, false, 2); } Kit.chimney(p, 3, 9, -5, 5, "bricks*3|granite");
    }

    // ---------- W4 陶土小院：开放院落，土窑、辘轳与晾坯架 ----------
    static void pottery(Pen p) {
        p.fill(-5, 0, -8, 4, 0, 0, "~packed_mud*4|mud_bricks*2|terracotta|coarse_dirt"); String w = "mud_bricks*3|packed_mud", cap = "mud_brick_slab"; p.walls(-5, 1, -8, 4, 1, 0, w); for (int x = -5; x <= 4; x++) for (int z : new int[]{-8, 0}) p.set(x, 2, z, cap); for (int z = -7; z <= -1; z++) for (int x : new int[]{-5, 4}) p.set(x, 2, z, cap);
        // 门楼
        p.clear(-1, 1, 0, 0, 3, 0); for (int x : new int[]{-2, 1}) p.fill(x, 1, 0, x, 3, 0, "mud_bricks"); p.fill(-2, 4, 0, 1, 4, 0, "stripped_dark_oak_log[axis=x]"); for (int x = -3; x <= 2; x++) { p.set(x, 5, 0, CLAY.full()); p.set(x, 5, 1, CLAY.slab("bottom")); p.set(x, 5, -1, CLAY.slab("bottom")); p.set(x, 6, 0, CLAY.slab("bottom")); } Txt.hang(p, 0, 3, 0, "south", "dark_oak", "white", false, "", "陶土小院"); p.set(-1, 3, 0, "lantern[hanging=true]");
        // 工棚
        p.fill(0, 1, -8, 4, 3, -8, w); p.fill(4, 1, -8, 4, 3, -5, w); for (int x : new int[]{0, 4}) p.fill(x, 1, -5, x, 2, -5, "stripped_oak_log"); p.set(4, 3, -5, "stripped_oak_log"); p.fill(0, 3, -5, 4, 3, -5, "stripped_oak_log[axis=x]"); for (int x = -1; x <= 5; x++) { p.set(x, 5, -9, CLAY.slab("bottom")); p.set(x, 5, -8, CLAY.slab("bottom")); p.set(x, 4, -8, CLAY.full()); p.set(x, 4, -7, CLAY.full()); p.set(x, 4, -6, CLAY.slab("top")); p.set(x, 4, -5, CLAY.slab("bottom")); p.set(x, 3, -4, CLAY.slab("top")); }
        Txt.shelf(p, 1, 2, -7, "south", "spruce", "flower_pot", "decorated_pot", "flower_pot"); Txt.shelf(p, 2, 2, -7, "south", "spruce", "brick", "clay_ball", "brick"); Txt.shelf(p, 3, 2, -7, "south", "spruce", "decorated_pot", "flower_pot", "decorated_pot"); p.set(1, 1, -7, "clay"); p.set(2, 1, -7, "barrel[facing=up]"); p.set(3, 1, -7, "water_cauldron[level=3]"); p.set(2, 1, -5, "smooth_stone"); p.set(2, 2, -5, "light_gray_carpet"); p.set(2, 1, -6, "spruce_stairs[facing=north]"); p.set(3, 4, -6, CLAY.full()); p.set(3, 3, -6, "lantern[hanging=true]");
        // 土窑
        p.ball(-3, 1, -6, 2.1, 3.2, 2.1, "bricks*3|mud_bricks*2|packed_mud", false); p.fill(-5, 0, -8, -1, 0, -4, "~packed_mud*4|mud_bricks*2|terracotta|coarse_dirt"); p.clear(-3, 1, -6, -3, 2, -4); p.set(-3, 1, -6, "campfire[lit=true]"); p.set(-3, 3, -5, "mud_brick_stairs[facing=north,half=top]"); p.fill(-3, 4, -6, -3, 5, -6, "brick_wall"); p.set(-4, 1, -4, "mud_brick_stairs[facing=west]"); p.set(-2, 1, -4, "mud_brick_stairs[facing=east]"); WildKit.logs(p, -5 + 1, 1, -8, 1, 1); Meta.add("poi", "陶土小院", p.wx(0, -2) + .5, 74, p.wz(0, -2) + .5, -90, "土窑、辘轳与晾坯架");
        // 晾坯架与盆栽
        for (int x : new int[]{-4, -2}) p.set(x, 1, -2, "spruce_fence"); p.set(-3, 1, -2, "spruce_slab[type=top]"); p.set(-4, 2, -2, "flower_pot"); p.set(-3, 2, -2, "decorated_pot"); p.set(-2, 2, -2, "flower_pot"); p.set(2, 1, -2, "decorated_pot"); p.set(3, 1, -2, "decorated_pot"); p.set(3, 1, -1, "potted_allium"); for (int[] c : new int[][]{{-5, 0}, {-4, 0}, {3, 0}, {4, 0}, {-5, -3}, {-5, -5}}) p.set(c[0], 2, c[1], "mud_bricks"); p.set(-4, 3, 0, "potted_cactus"); p.set(3, 3, 0, "potted_red_tulip"); p.set(-5, 3, 0, "lantern"); p.set(4, 3, 0, "lantern"); for (int z : new int[]{-3, -5}) p.set(-5, 3, z, "potted_azure_bluet");
    }

    // ---------- 田园 ----------
    static void gardens(G g, Terrain t) {
        Pen w = WildKit.world(g);
        // 瓜田：W1 与 W2 之间
        new WildLand(g, t, -140, 36, -110, 56).level(WildLand.rect(-129, 43, -118, 48, 1.5), 75, 1, 1).apply();
        WildKit.bed(w, -126, 43, -120, 44, 75, "pumpkin", "melon"); WildKit.bed(w, -126, 47, -120, 48, 75, "melon", "pumpkin"); for (int x = -128; x <= -118; x++) { for (int z = 45; z <= 46; z++) { w.set(x, 75, z, WildKit.CLOD); w.mark(x, z, G.KEEP); } } w.fill(-126, 75, 45, -120, 75, 45, "water"); w.fill(-126, 74, 45, -120, 74, 45, "gravel"); w.set(-123, 76, 45, "spruce_trapdoor"); w.set(-123, 75, 45, "water");
        WildKit.scarecrow(w, -128, 76, 44, "east"); for (int z = 47; z <= 48; z++) { w.set(-128, 76, z, "bush"); w.set(-127, 76, z, "bush"); w.mark(-128, z, G.KEEP).mark(-127, z, G.KEEP); } w.set(-127, 76, 43, "pumpkin"); w.set(-128, 76, 43, "barrel[facing=up]"); w.mark(-127, 43, G.KEEP).mark(-128, 43, G.KEEP);
        WildKit.fence(g, "spruce_fence", WildKit.gaps(-118, 45, -118, 46), new int[]{-118, 42}, new int[]{-129, 42}, new int[]{-129, 49}, new int[]{-118, 49}, new int[]{-118, 42});
        for (int z : new int[]{43, 44, 47, 48}) { w.set(-123, 75, z, WildKit.CLOD); w.set(-123, 76, z, "air"); } w.set(-123, 76, 49, "spruce_fence_gate[facing=north,open=true]"); w.set(-123, 75, 50, "cobblestone_stairs[facing=north]"); // 瓜田正中的小径通向长屋屋侧
        // 收割后的麦田：W2 以南，草茬、草垛与一排向日葵
        new WildLand(g, t, -140, 60, -110, 86).level(WildLand.rect(-131, 65, -118, 78, 2), 71, 1, 1).apply();
        for (int x = -130; x <= -120; x++) for (int z = 66; z <= 77; z++) { boolean aisle = z == 71 || z == 72, hay = x <= -127 && z <= 69; w.mark(x, z, G.KEEP); if (aisle || hay || x == -120) { w.set(x, 71, z, WildKit.CLOD); continue; } w.set(x, 71, z, WildKit.CLOD); if (z == 77) { w.set(x, 72, z, "sunflower[half=lower]"); w.set(x, 73, z, "sunflower[half=upper]"); } else w.set(x, 72, z, z % 3 == 1 || WildKit.chance(x, z, 5, .2) ? "short_dry_grass" : "tall_dry_grass"); }
        WildKit.haystack(w, -129, 72, 67); w.set(-127, 72, 66, "hay_block[axis=x]"); w.set(-127, 72, 69, "hay_block[axis=z]"); w.set(-125, 71, 74, WildKit.CLOD); for (int x = -126; x <= -124; x++) { w.set(x, 71, 70, WildKit.CLOD); w.set(x, 72, 70, "air"); } WildKit.scarecrow(w, -125, 72, 74, "east"); WildKit.cart(w, -126, 72, 71, "hay_block", "hay_block", "hay_block"); 
        WildKit.fence(g, "spruce_fence", WildKit.gaps(-119, 71, -119, 72), new int[]{-119, 65}, new int[]{-131, 65}, new int[]{-131, 78}, new int[]{-119, 78}, new int[]{-119, 65});
    }
    /** 村口空地：水井、长椅、蜂箱与一株樱桃。 */
    static void green(G g, Terrain t) {
        Pen w = WildKit.world(g); new WildLand(g, t, -118, 28, -92, 44).level(WildLand.rect(-109, 34, -103, 37, 1), 76, 1, 1).apply();
        for (int x = -110; x <= -102; x++) for (int z = 33; z <= 38; z++) { double d = Math.hypot(x + 106, z - 35.3) + .7 * G.noise(x * .5, z * .5, 452); if (d > 3.5 || (g.occ(x, z) & G.ROAD) != 0 || g.hi(x, z) != 76) continue; w.set(x, 76, z, "~cobblestone*2|andesite*2|mossy_cobblestone*1.4|gravel"); w.mark(x, z, G.KEEP); }
        WildKit.well(w, -106, 77, 35, CLAY); w.set(-107, 78, 36, "lantern"); w.markRect(-107, 34, -105, 36, G.BUILD); Kit.bench(w, -102, 77, 34, 2, "west", "spruce"); for (int z = 33; z <= 36; z++) { w.set(-102, 76, z, "~cobblestone|andesite|mossy_cobblestone"); w.mark(-102, z, G.KEEP); }
        int hy = g.hi(-98, 35) + 1; for (int x = -99; x <= -97; x++) for (int z = 34; z <= 36; z++) { int y = g.hi(x, z); w.mark(x, z, G.KEEP); if (z != 35) w.set(x, y + 1, z, WildKit.chance(x, z, 7, .5) ? "cornflower|oxeye_daisy|allium" : "wildflowers[flower_amount=4]"); } for (int x = -99; x <= -97; x++) w.set(x, hy - 1, 35, "grass_block"); WildKit.hives(w, -99, hy, 35, 3); Flora.cherry(g, -111, 76, 37, .8); w.mark(-111, 37, G.KEEP);
    }
    /** 鸡舍：架空木屋、草窝与围栏小院。 */
    static void henhouse(G g, Terrain t) {
        Pen w = WildKit.world(g); new WildLand(g, t, -120, 44, -88, 66).level(WildLand.rect(-109, 50, -98, 59, 1), 74, 1, 1).apply(); for (int x = -108; x <= -99; x++) for (int z = 51; z <= 58; z++) { w.set(x, 74, z, "~grass_block*3|coarse_dirt*3|rooted_dirt|podzol"); w.mark(x, z, G.KEEP); if (WildKit.chance(x, z, 8, .16)) w.set(x, 75, z, "leaf_litter[segment_amount=2]|short_grass"); }
        WildKit.fence(g, "spruce_fence", WildKit.gaps(-109, 54, -109, 55), new int[]{-109, 50}, new int[]{-98, 50}, new int[]{-98, 59}, new int[]{-109, 59}, new int[]{-109, 50}); for (int z = 54; z <= 55; z++) { w.set(-109, 74, z, WildKit.CLOD); w.set(-109, 75, z, "spruce_fence_gate[facing=west,open=true]"); w.mark(-109, z, G.KEEP); for (int x = -111; x <= -110; x++) { w.set(x, g.hi(x, z), z, WildKit.CLOD); w.mark(x, z, G.KEEP); } } w.set(-109, 76, 53, "lantern"); w.set(-109, 76, 56, "lantern"); Txt.stand(w, -110, 75, 53, "west", "spruce", "white", true, "", "鸡舍"); w.mark(-110, 53, G.KEEP);
        Pen p = Pen.site(g, -103, 74, 54, "west"); String wd = "spruce_planks*4|stripped_spruce_wood*2|oak_planks", lg = "stripped_dark_oak_log"; for (int x : new int[]{-2, 2}) for (int z : new int[]{-3, 0}) p.fill(x, 1, z, x, 3, z, lg); for (int x = -2; x <= 2; x++) for (int z = -3; z <= 0; z++) { if (Math.abs(x) < 2 || z > -3 && z < 0) p.set(x, 1, z, "spruce_slab[type=top]"); if ((Math.abs(x) == 2) != (z == -3 || z == 0)) p.fill(x, 2, z, x, 3, z, wd); }
        WildKit.thatch(p, -2, -3, 2, 0, 4, STRAW, true, 1, 0, wd, null); p.set(0, 2, 0, "air"); p.set(0, 3, 0, "spruce_trapdoor[facing=south,half=top,open=true]"); for (int x : new int[]{-1, 1}) p.set(x, 3, 0, "spruce_fence"); p.set(0, 1, 1, "spruce_stairs[facing=north]"); for (int x = -1; x <= 1; x++) for (int z = -2; z <= -1; z++) p.set(x, 2, z, z == -2 ? "hay_block" : x == 0 ? "air" : "hay_block"); for (int x = -1; x <= 1; x++) p.set(x, 3, -2, x == 0 ? "lantern" : "turtle_egg[eggs=" + (x + 3) + "]");
        for (int z = -2; z <= -1; z++) { p.set(3, 1, z, lg + "[axis=z]"); p.set(3, 2, z, "hay_block"); p.set(3, 3, z, "spruce_trapdoor[facing=east,half=bottom]"); } p.set(-3, 1, -1, "hay_block"); p.set(-3, 1, -2, "barrel[facing=up]");
        w.set(-106, 75, 57, "water_cauldron[level=3]"); w.set(-104, 75, 58, "composter[level=3]"); w.set(-103, 75, 58, "hay_block[axis=x]"); Flora.oak(g, -100, 74, 57, .7);
    }
}
