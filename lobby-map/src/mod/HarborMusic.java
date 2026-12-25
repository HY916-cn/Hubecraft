package mod;

import lobby.*;

/** 音乐厅：圆拱门面、筒拱大厅，红毯正对舞台，台上一架黑色三角钢琴，背后是白色管风琴。 */
final class HarborMusic {
    static final int W = 5, B = -11, V = 7; static final double RISE = 4.5; // 半宽、后墙、起拱层、拱高
    static void build(G g, Plan.Plot q) {
        Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); p.clear(-W, 1, B, W, 16, 0); p.fill(-W, -4, B, W, 0, 0, "stone_bricks*3|andesite"); p.markRect(-W, B, W, 0, G.BUILD);
        shell(p); front(p); hall(p); stage(p);
        Meta.add("shop", "音乐厅", p.wx(0, -4) + .5, p.wy(1), p.wz(0, -4) + .5, 0, "山坡街的小音乐厅，舞台上是三角钢琴与管风琴");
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
        HarborKit.archway(p, -1, 1, -1, 3, 3, "air", "smooth_quartz"); for (int j = 0; j < 2; j++) { String h = j == 0 ? "lower" : "upper"; p.set(-1, 1 + j, -1, "dark_oak_door[facing=north,half=" + h + ",hinge=left,open=true]"); p.set(1, 1 + j, -1, "dark_oak_door[facing=north,half=" + h + ",hinge=right,open=true]"); }
        for (int s : new int[]{-3, 3}) { p.fill(s, 2, -1, s, 3, -1, "yellow_stained_glass_pane"); p.set(s, 4, -1, "smooth_quartz_slab[type=top]"); p.set(s, 1, 0, "flowering_azalea_leaves"); p.set(s < 0 ? -4 : 4, 1, 0, "azalea_leaves"); p.set(s, 4, 0, "lantern[hanging=true]"); }
        p.fill(-W + 1, V - 1, -1, W - 1, V - 1, -1, "cut_sandstone"); for (int s : new int[]{-2, 2}) { p.set(s, 1, 0, "chiseled_quartz_block"); p.fill(s, 2, 0, s, 4, 0, "quartz_pillar"); } p.fill(-3, 5, 0, 3, 6, 0, "smooth_quartz"); Board.at(p.g, 94, 88, -22, "north", "招牌", "音乐厅", 7, 2);
        p.set(0, V + 6, 0, "waxed_lightning_rod");
    }

    static void hall(Pen p) {
        // 地毯与座席
        p.fill(-1, 1, -5, 1, 1, -2, "red_carpet");
        for (int s : new int[]{-1, 1}) for (int x = 2; x <= 4; x++) Kit.chair(p, s * x, 1, -4, "north", "red_wool");
        for (int s : new int[]{-1, 1}) { HarborKit.pot(p, s * 4, 1, -2, "flowering_azalea_leaves"); Txt.banner(p, s * 2, 5, -2, "north", "red", "border:yellow", "circle:yellow"); }
        // 西墙与东窗对位的红旗
        for (int z : new int[]{-3, -4, -6, -7}) Txt.banner(p, W - 1, 4, z, "west", "red", "border:yellow");
        // 拱肋与灯
        double[] h = HarborKit.vault(-W, W, RISE); int[] lo = HarborKit.vaultLow(h); for (int z : new int[]{-2, -5, -8}) for (int i = 0; i < h.length; i++) { int x = -W + i, o = i < W ? i - 1 : i + 1; int in0 = o < 0 || o >= h.length ? 0 : lo[o]; for (int k = Math.min(lo[i], in0 + 1) - 1; k < lo[i]; k++) if (k >= 0) p.set(x, V + k, z, "stripped_dark_oak_wood"); }
        for (int z : new int[]{-3, -4, -6, -7}) for (int s : new int[]{-1, 1}) p.set(s * 2, V + lo[W + 2] - 1, z, "ochre_froglight");
        Kit.chandelier(p, 0, V + lo[W] - 2, -4, 2, "dark_oak", 1);
    }

    static void stage(Pen p) {
        int z = B + 1; p.fill(-W + 1, 1, z, W - 1, 1, -8, "oak_planks"); p.fill(-W + 1, 1, -7, W - 1, 1, -7, "dark_oak_planks"); for (int s : new int[]{-1, 1}) p.set(s * 3, 1, -7, "ochre_froglight"); p.fill(-1, 1, -6, 1, 1, -6, "dark_oak_slab[type=bottom]");
        // 台口两侧的红色幕布
        for (int s : new int[]{-1, 1}) p.fill(s * 4, 2, -8, s * 4, V - 1, -8, "red_wool");
        // 管风琴：木制琴箱上九根白色音管，自正中向两侧渐低，衬在深绿后墙上；音管为方块展示实体（标签 lobby_prop）
        p.fill(-3, 2, z, 3, 3, z, "stripped_oak_wood"); int ex = p.wx(1, z) - p.wx(0, z), ez = p.wz(1, z) - p.wz(0, z); for (int i = -4; i <= 4; i++) { double h = 4.7 - .55 * Math.abs(i), u = i * .76; Txt.block(p.g, "lobby_prop", p.wx(0, z) + .5 + ex * u, p.wy(4) + h / 2, p.wz(0, z) + .5 + ez * u, ex != 0 ? .6 : .5, h, ex != 0 ? .5 : .6, 0, 0, "smooth_quartz", ""); }
        // 黑色三角钢琴：琴凳在左，琴盖朝观众撑开
        for (int k : new int[]{-9, -8}) { p.set(-2, 2, k, "dark_oak_slab[type=bottom]"); p.set(-1, 2, k, "smooth_quartz_slab[type=top]"); p.set(-1, 3, k, "polished_blackstone_button[face=floor,facing=south]"); p.set(0, 2, k, "black_concrete_stairs[facing=west,half=top]"); p.set(1, 2, k, "black_concrete_slab[type=top]"); }
        p.set(2, 2, -9, "black_concrete_stairs[facing=east,half=top]"); p.set(2, 2, -8, "black_concrete_stairs[facing=north,half=top]"); p.fill(0, 3, -9, 1, 3, -9, "black_concrete"); p.set(2, 3, -9, "black_concrete_stairs[facing=west]"); p.set(0, 4, -9, "black_concrete_stairs[facing=west]");
    }
}
