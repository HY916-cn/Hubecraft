package mod;

import lobby.*;

/** 画廊：白墙厚壁展厅，壁龛里是方块拼成的立体画，中央采光亭下立着铜色双螺旋。 */
final class HarborGallery {
    static final int W = 5, B = -11, H = 7; // 半宽、后墙、天花层
    static void build(G g, Plan.Plot q) {
        Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); p.clear(-W, 1, B, W, 14, 0); p.fill(-W, -4, B, W, 0, 0, "stone_bricks*3|andesite"); p.markRect(-W - 1, B, W + 1, 0, G.BUILD);
        shell(p); front(p); art(p);
        Meta.add("shop", "画廊", p.wx(0, -2) + .5, p.wy(1), p.wz(0, -2) + .5, 90, "白墙展厅：热气球、火车、海湾等立体拼贴画与中央铜雕");
    }

    static void shell(Pen p) {
        p.fill(-W, 1, B, W, H - 1, 0, "smooth_quartz"); p.clear(-3, 1, -8, 3, H - 1, -1); p.fill(-3, 0, -8, 3, 0, -1, "birch_planks"); p.ring(-3, 0, -8, 3, -1, "stripped_birch_wood"); p.ring(-W, 1, B, W, 0, "polished_andesite"); Kit.quoins(p, -W, B, W, 0, 1, H - 1, "cut_sandstone");
        // 天花、瓦檐与中央采光亭
        p.fill(-W + 1, H, B + 1, W - 1, H, -1, "smooth_quartz"); Kit.cornice(p, -W, B, W, 0, H - 1, "smooth_sandstone"); int x1 = -W - 1, z1 = B - 1;
        for (int i = 0; i < 4; i++) { p.ring(x1 + i, H + i / 2, z1 + i, -x1 - i, 1 - i, i % 2 == 0 ? Kit.TEAL.slab("bottom") : Kit.TEAL.full()); if (i == 2) p.ring(x1 + i, H, z1 + i, -x1 - i, 1 - i, "smooth_quartz"); }
        p.clear(-2, H, -8, 2, H + 4, -3); p.ring(-3, H, -9, 3, -2, "smooth_quartz"); p.ring(-3, H + 1, -9, 3, -2, "smooth_quartz"); p.walls(-3, H + 2, -9, 3, H + 3, -2, "white_stained_glass_pane"); for (int x : new int[]{-3, 0, 3}) for (int z : new int[]{-9, -2}) p.fill(x, H + 2, z, x, H + 3, z, "smooth_quartz"); for (int x : new int[]{-3, 3}) for (int z : new int[]{-5, -6}) p.fill(x, H + 2, z, x, H + 3, z, "smooth_quartz");
        Kit.lowHip(p, -3, -9, 3, -2, H + 4, Kit.TEAL, 1); p.fill(-2, H + 4, -8, 2, H + 4, -3, "smooth_quartz"); for (int x : new int[]{-1, 1}) for (int z : new int[]{-4, -7}) p.set(x, H + 4, z, "ochre_froglight"); for (int z : new int[]{-5, -6}) p.set(0, H + 7, z, "waxed_lightning_rod");
        for (int s : new int[]{-3, 3}) for (int z : new int[]{-1, -5}) p.set(s, H - 1, z, "end_rod[facing=down]");
        // 背立面壁柱与攀援；两侧夹道绿篱
        for (int x : new int[]{-W, 0, W}) p.fill(x, -3, B - 1, x, H - 2, B - 1, "cut_sandstone"); for (int x = -W; x <= W; x++) if (x % W != 0) Kit.ivy(p, x, H - 2, B - 1, 2 + G.hash(p.wx(x, 0), 1, p.wz(x, B), 3) % 6, "south");
        for (int s : new int[]{-1, 1}) { p.fill(s * (W + 1), 0, -10, s * (W + 1), 0, -1, "grass_block"); Kit.hedge(p, s * (W + 1), -10, s * (W + 1), -1, 1, 5); }
    }

    static void front(Pen p) {
        // 通透落地窗与釉陶砖楣
        p.fill(-3, 1, 0, 3, 4, 0, "glass_pane"); for (int s : new int[]{-1, 1}) { p.fill(s * 4, 1, 0, s * 4, 5, 0, "smooth_quartz"); p.fill(s * 2, 1, 0, s * 2, 4, 0, "stripped_birch_wood"); p.set(s * 3, 1, 0, "smooth_quartz"); }
        String[] tl = {"light_blue", "white", "blue", "white"}, fc = {"north", "east", "south", "west"}; for (int x = -4; x <= 4; x++) p.set(x, 5, 0, tl[Math.floorMod(x, 4)] + "_glazed_terracotta[facing=" + fc[Math.floorMod(x, 4)] + "]");
        p.clear(-1, 1, 0, 1, 3, 0); p.fill(-1, 4, 0, 1, 4, 0, "stripped_birch_wood[axis=x]"); for (int j = 0; j < 2; j++) { String h = j == 0 ? "lower" : "upper"; p.set(-1, 1 + j, 0, "birch_door[facing=north,half=" + h + ",hinge=left,open=true]"); p.set(1, 1 + j, 0, "birch_door[facing=north,half=" + h + ",hinge=right,open=true]"); }
        for (int x = -2; x <= 2; x++) p.set(x, 4, 1, "smooth_quartz_slab[type=top]"); for (int s : new int[]{-2, 2}) p.set(s, 3, 1, "lantern[hanging=true]"); Txt.wall(p, 0, 5, 1, "south", "birch", "black", true, "", "画廊");
        for (int s : new int[]{-1, 1}) { p.set(s * 4, 1, 1, "decorated_pot"); p.set(s * 4, 2, 1, "flowering_azalea_leaves"); p.set(s * 4, 3, 1, "azalea_leaves"); }
    }

    /** 壁龛立体画：f 的 z=0 为龛口平面，z=-1 为背景；rows 自上而下逐格指定背景色，龛口上方嵌铜灯。 */
    static Pen niche(Pen f, int w, String... back) {
        for (int j = 0; j < 3; j++) { String[] c = back[j].split(" "); for (int i = 0; i < w; i++) { f.set(i - w / 2, 4 - j, -1, c[Math.min(i, c.length - 1)]); f.set(i - w / 2, 4 - j, 0, "air"); } }
        for (int i = 0; i < w; i += Math.max(2, w - 1)) f.set(w == 3 ? 0 : i - w / 2, 5, 0, "waxed_copper_bulb[lit=true]"); return f;
    }
    static void art(Pen p) {
        Pen l = p.at(-W + 1, 0, 0).turn(3), r = p.at(W - 1, 0, 0).turn(1);
        // 热气球
        Pen a = niche(l.at(3, 0, 0), 3, "light_blue_concrete", "light_blue_concrete", "light_blue_concrete");
        a.set(-1, 4, 0, "red_concrete_stairs[facing=east]"); a.set(0, 4, 0, "yellow_concrete"); a.set(1, 4, 0, "red_concrete_stairs[facing=west]"); a.set(-1, 3, 0, "red_concrete_stairs[facing=east,half=top]"); a.set(0, 3, 0, "yellow_concrete"); a.set(1, 3, 0, "red_concrete_stairs[facing=west,half=top]"); a.set(0, 2, 0, "lantern[hanging=true]"); a.set(-1, 2, 0, "white_wool_slab[type=bottom]"); a.set(1, 2, 0, "white_wool_stairs[facing=east]");
        // 环岛列车
        Pen b = niche(l.at(7, 0, 0), 3, "light_blue_concrete", "light_blue_concrete", "lime_concrete"); b.set(-1, 2, 0, "black_concrete_stairs[facing=east]"); b.set(0, 2, 0, "black_concrete"); b.set(1, 2, 0, "polished_cinnabar"); b.set(-1, 3, 0, "white_wool_slab[type=top]"); b.set(0, 3, 0, "polished_blackstone_wall"); b.set(1, 3, 0, "polished_cinnabar_stairs[facing=east]"); b.set(0, 4, 0, "white_wool_stairs[facing=west]"); b.set(1, 4, 0, "white_wool_slab[type=bottom]");
        for (int x = 0; x <= 1; x++) b.set(x, 2, 1, "waxed_copper_trapdoor[facing=south,open=true]"); b.set(0, 2, 1, "polished_blackstone_button[facing=south]"); b.set(1, 2, 1, "polished_blackstone_button[facing=south]");
        // 几何色块
        Pen c = niche(r.at(-3, 0, 0), 3, "yellow_concrete white_concrete red_concrete", "white_concrete blue_concrete white_concrete", "red_concrete yellow_concrete light_blue_concrete"); c.set(-1, 4, 0, "blue_concrete_stairs[facing=west,half=top]"); c.set(1, 3, 0, "yellow_concrete_stairs[facing=east]"); c.set(0, 2, 0, "red_concrete_slab[type=bottom]"); c.set(1, 2, 0, "white_concrete_stairs[facing=east]"); c.set(-1, 2, 0, "light_blue_concrete_slab[type=bottom]");
        // 花束
        Pen d = niche(r.at(-7, 0, 0), 3, "pink_concrete", "pink_concrete white_concrete pink_concrete", "white_concrete"); d.set(0, 2, 0, "decorated_pot"); d.set(0, 3, 0, "flowering_azalea_leaves"); d.set(-1, 3, 0, "cherry_leaves"); d.set(1, 3, 0, "yellow_poplar_leaves"); d.set(0, 4, 0, "cherry_leaves"); d.set(-1, 2, 0, "white_concrete_slab[type=bottom]"); d.set(1, 2, 0, "white_concrete_slab[type=bottom]");
        // 日落海湾（正对大门）
        Pen e = niche(p.at(0, 0, B + 2), 5, "orange_concrete orange_concrete yellow_concrete yellow_concrete orange_concrete", "pink_concrete orange_concrete yellow_concrete ochre_froglight yellow_concrete", "blue_concrete cyan_concrete light_blue_concrete yellow_concrete cyan_concrete");
        e.set(-2, 2, 0, "blue_concrete_stairs[facing=west]"); e.set(-1, 2, 0, "cyan_concrete_slab[type=bottom]"); e.set(0, 2, 0, "cyan_concrete_slab[type=bottom]"); e.set(1, 2, 0, "cyan_concrete_slab[type=bottom]"); e.set(2, 2, 0, "blue_concrete_stairs[facing=east]"); e.set(-1, 3, 0, "red_concrete_stairs[facing=east,half=top]"); e.set(0, 3, 0, "red_concrete_stairs[facing=west,half=top]"); e.set(-1, 4, 0, "white_concrete_stairs[facing=east]"); e.set(0, 4, 0, "white_concrete_stairs[facing=west]");
        // 双螺旋铜雕
        int z = -5; p.fill(-1, 1, z - 1, 1, 1, z + 1, "smooth_quartz_slab[type=bottom]"); p.set(0, 1, z, "smooth_quartz"); int[][] o = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}}; String[] ox = {"waxed_cut_copper", "waxed_exposed_cut_copper", "waxed_weathered_cut_copper", "waxed_oxidized_cut_copper"};
        for (int i = 0; i < 17; i++) for (int k = 0; k < 8; k += 4) { int[] u = o[(i + k) % 8]; p.set(u[0], 2 + i / 2, z + u[1], ox[Math.min(3, i / 4)] + "_slab[type=" + (i % 2 == 0 ? "bottom" : "top") + "]"); } for (int y = 2; y <= 9; y++) p.set(0, y, z, "end_rod[facing=up]");
        // 名牌与导览台
        Txt.wall(l, 5, 3, 1, "south", "birch", "black", false, "云上", "热气球"); Txt.wall(l, 9, 3, 1, "south", "birch", "black", false, "环岛列车"); Txt.wall(r, -5, 3, 1, "south", "birch", "black", false, "几何练习"); Txt.wall(p, 3, 3, B + 3, "south", "birch", "black", false, "日落海湾"); p.set(3, 1, -1, "lectern[facing=west,has_book=true]");
    }
}
