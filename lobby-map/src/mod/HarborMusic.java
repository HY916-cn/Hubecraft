package mod;

import lobby.*;

/** 音乐厅：圆拱门面、筒拱大厅，尽端为管风琴舞台。 */
final class HarborMusic {
    static final int W = 5, B = -11, V = 7; static final double RISE = 4.5; // 半宽、后墙、起拱层、拱高
    static void build(G g, Plan.Plot q) {
        Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); p.clear(-W, 1, B, W, 16, 0); p.fill(-W, -4, B, W, 0, 0, "stone_bricks*3|andesite"); p.markRect(-W, B, W, 0, G.BUILD);
        shell(p); front(p); hall(p); stage(p);
        Meta.add("shop", "音乐厅", p.wx(0, -4) + .5, p.wy(1), p.wz(0, -4) + .5, 0, "山坡上街的小音乐厅，管风琴舞台与音符盒台阶");
    }

    static void shell(Pen p) {
        p.walls(-W, 1, B, W, V - 1, -1, "smooth_quartz"); p.ring(-W, 1, B, W, -1, "polished_andesite"); p.fill(-W + 1, 0, B + 1, W - 1, 0, -2, "dark_oak_planks"); HarborKit.vaultWall(p, -W, W, B, V, RISE, "smooth_quartz"); HarborKit.barrel(p, -W, W, B + 1, 0, V, RISE, Kit.TEAL, "stripped_oak_wood"); HarborKit.barrel(p, -W, W, B, B, V, RISE, Kit.TEAL, "smooth_sandstone");
        // 檐口线脚与壁柱
        for (int s : new int[]{-1, 1}) for (int z = B; z <= 0; z++) { p.set(s * (W + 1), V - 1, z, "smooth_sandstone_stairs[facing=" + (s < 0 ? "east" : "west") + ",half=top]"); p.set(s * (W + 1), V, z, Kit.TEAL.slab("bottom")); }
        for (int z : new int[]{B, -8, -5, -2}) for (int s : new int[]{-1, 1}) p.fill(s * W, 1, z, s * W, V - 1, z, "cut_sandstone");
        for (int s : new int[]{-1, 1}) p.fill(s * W, 1, 0, s * W, V - 1, 0, "smooth_sandstone");
        // 后墙：青绿拱龛，室内一侧作管风琴背板
        for (int x = -W; x <= W; x++) p.set(x, V - 1, B - 1, "smooth_sandstone_stairs[facing=south,half=top]"); p.fill(-W + 1, 1, B, W - 1, V - 1, B, "dark_prismarine"); HarborKit.vaultWall(p, -W + 1, W - 1, B, V, RISE - 1, "dark_prismarine"); for (int x : new int[]{-2, 2}) p.fill(x, 1, B - 1, x, V - 2, B - 1, "sandstone_wall"); p.ring(-W, 1, B, W, B, "polished_andesite");
        // 东侧临巷高窗
        for (int z : new int[]{-3, -6, -9}) { p.fill(-W, 2, z, -W, 4, z, "light_blue_stained_glass_pane"); p.set(-W, 5, z, "smooth_sandstone"); p.fill(-W, 2, z - 1, -W, 4, z - 1, "light_blue_stained_glass_pane"); p.set(-W, 5, z - 1, "smooth_sandstone"); }
    }

    static void front(Pen p) {
        // 内凹门面
        p.fill(-W + 1, 1, -1, W - 1, V - 1, -1, "smooth_quartz"); HarborKit.vaultWall(p, -W, W, -1, V, RISE, "quartz_bricks"); p.fill(-W + 1, 1, -1, W - 1, 1, -1, "polished_andesite"); p.fill(-W + 1, 0, 0, W - 1, 0, 0, "polished_andesite"); p.fill(-1, 0, 0, 1, 0, 0, "smooth_sandstone"); p.fill(-1, 0, -1, 1, 0, -1, "polished_andesite");
        HarborKit.lunette(p, 0, V, -1, 3, "cyan_stained_glass", "light_blue_stained_glass", "yellow_stained_glass", "orange_stained_glass", "yellow_stained_glass", "light_blue_stained_glass", "cyan_stained_glass");
        // 外拱圈
        HarborKit.barrel(p, -W, W, 1, 1, V, RISE + .5, HarborKit.CREAM, "smooth_sandstone"); HarborKit.barrel(p, -W, W, 0, 0, V, RISE, Kit.TEAL, "smooth_quartz");
        for (int s : new int[]{-1, 1}) { p.set(s * W, 1, 1, "stone_bricks"); p.fill(s * W, 2, 1, s * W, V - 2, 1, "sandstone_wall"); p.set(s * W, V - 1, 1, "chiseled_sandstone"); }
        // 门洞与边窗
        HarborKit.archway(p, -1, 1, -1, 3, 3, "air", "smooth_quartz"); p.set(0, 4, -1, "yellow_stained_glass"); for (int j = 0; j < 2; j++) { String h = j == 0 ? "lower" : "upper"; p.set(-1, 1 + j, -1, "dark_oak_door[facing=north,half=" + h + ",hinge=left,open=true]"); p.set(1, 1 + j, -1, "dark_oak_door[facing=north,half=" + h + ",hinge=right,open=true]"); }
        for (int s : new int[]{-3, 3}) { p.fill(s, 2, -1, s, 3, -1, "yellow_stained_glass_pane"); p.set(s, 4, -1, "smooth_quartz_slab[type=top]"); p.set(s, 1, 0, "flowering_azalea_leaves"); p.set(s < 0 ? -4 : 4, 1, 0, "azalea_leaves"); } for (int s : new int[]{-1, 1}) { p.set(s, 4, 0, "lantern[hanging=true]"); p.set(s * 4, 5, 0, "lantern[hanging=true]"); p.set(s * 4, 6, 0, "iron_chain"); }
        p.fill(-W + 1, V - 1, -1, W - 1, V - 1, -1, "cut_sandstone"); for (int s : new int[]{-2, 2}) { p.set(s, 1, 0, "chiseled_quartz_block"); p.fill(s, 2, 0, s, 4, 0, "quartz_pillar"); } p.fill(-2, 5, 0, 2, 5, 0, "smooth_quartz"); p.set(-3, 5, 0, "smooth_quartz_stairs[facing=east,half=top]"); p.set(3, 5, 0, "smooth_quartz_stairs[facing=west,half=top]"); for (int x = -3; x <= 3; x++) p.set(x, 6, 0, "smooth_quartz_slab[type=bottom]");
        Txt.wall(p, 0, 5, 1, "south", "dark_oak", "white", true, "", "音乐厅"); Txt.wall(p, -1, 5, 1, "south", "dark_oak", "yellow", true, "", "♪"); Txt.wall(p, 1, 5, 1, "south", "dark_oak", "yellow", true, "", "♫"); Txt.wall(p, -4, 3, 0, "south", "dark_oak", "yellow", true, "今日曲目", "海风圆舞曲"); Txt.wall(p, 4, 3, 0, "south", "dark_oak", "yellow", true, "演出时间", "日落之后");
        p.set(0, V + 6, 0, "waxed_lightning_rod");
    }

    static void hall(Pen p) {
        // 墙裙与地毯
        for (int z = B + 1; z <= -2; z++) { p.set(-W, 1, z, "polished_andesite"); p.set(W, 1, z, "dark_oak_planks"); } p.fill(-1, 1, -6, 1, 1, -2, "red_carpet");
        for (int z : new int[]{-3, -5}) for (int s : new int[]{-1, 1}) { for (int x = 2; x <= 4; x++) Kit.chair(p, s * x, 1, z, "north", "red_wool"); }
        for (int s : new int[]{-1, 1}) { HarborKit.pot(p, s * 4, 1, -2, s < 0 ? "flowering_azalea_leaves" : "azalea_leaves"); Txt.banner(p, s * 2, 5, -2, "north", "red", "border:yellow", "circle:yellow"); }
        // 乐谱墙：五线谱与嵌墙音符
        for (int y = 2; y <= 6; y++) for (int z = B + 2; z <= -2; z++) p.set(W - 1, y, z, "iron_chain[axis=z]"); int[] tune = {2, 2, 3, 4, 4, 3, 2, 1}; // 欢乐颂起句
        for (int i = 0; i < 8; i++) p.set(W, 2 + tune[i], -2 - i, "note_block");
        // 拱肋与灯
        double[] h = HarborKit.vault(-W, W, RISE); int[] lo = HarborKit.vaultLow(h); for (int z : new int[]{-2, -5, -8}) for (int i = 0; i < h.length; i++) { int x = -W + i, o = i < W ? i - 1 : i + 1; int in0 = o < 0 || o >= h.length ? 0 : lo[o]; for (int k = Math.min(lo[i], in0 + 1) - 1; k < lo[i]; k++) if (k >= 0) p.set(x, V + k, z, "stripped_dark_oak_wood"); }
        for (int z : new int[]{-3, -4, -6, -7}) for (int s : new int[]{-1, 1}) p.set(s * 2, V + lo[W + 2] - 1, z, "ochre_froglight");
        Kit.chandelier(p, 0, V + lo[W] - 2, -4, 2, "dark_oak", 1);
    }

    static void stage(Pen p) {
        p.fill(-W + 1, 1, B + 1, W - 1, 1, -8, "oak_planks"); int[] sc = {6, 8, 10, 11, 13, 15, 17, 18, 20}; for (int i = 0; i < 9; i++) p.set(-W + 1 + i, 1, -7, "note_block[note=" + sc[i] + "]"); p.fill(-W + 1, 1, -6, W - 1, 1, -6, "dark_oak_slab[type=bottom]");
        // 管风琴
        int z = B + 1; int[] top = {9, 7, 8, 6, 7}; for (int x = -4; x <= 4; x++) { int a = Math.abs(x); p.set(x, 2, z, "dark_oak_planks"); p.set(x, 3, z, "dark_oak_trapdoor[facing=south,half=bottom,open=true]"); for (int y = 3; y <= top[a]; y++) p.set(x, y, z, "waxed_lightning_rod"); }
        // 白色三角钢琴与琴凳
        p.set(-3, 2, -8, "dark_oak_stairs[facing=west]"); for (int k : new int[]{-8, -9}) { p.set(-2, 2, k, "smooth_quartz_slab[type=top]"); p.set(-2, 3, k, "polished_blackstone_button[face=floor,facing=south]"); }
        for (int x = -1; x <= 1; x++) for (int k : new int[]{-8, -9}) if (!(x == 1 && k == -8)) p.set(x, 2, k, x == -1 || x == 1 ? "smooth_quartz_stairs[half=top,facing=" + (x < 0 ? "west" : "east") + "]" : "smooth_quartz_slab[type=top]");
        for (int x = -1; x <= 1; x++) p.set(x, 3, -9, "pale_oak_trapdoor[facing=south,open=true]"); p.set(-1, 3, -8, "candle[candles=2,lit=true]");
        // 谱架与琴手座
        p.set(3, 2, -8, "lectern[facing=north,has_book=true]"); p.set(3, 2, -9, "dark_oak_stairs[facing=north]");
    }
}
