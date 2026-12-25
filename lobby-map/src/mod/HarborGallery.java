package mod;

import lobby.*;

/** 画廊：白墙展厅，三面墙各挂一幅大画，屋顶采光亭照亮展厅，中轴留空。 */
final class HarborGallery {
    static final int W = 5, B = -11, H = 7; // 半宽、后墙、天花层
    static void build(G g, Plan.Plot q) {
        Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); p.clear(-W, 1, B, W, 14, 0); p.fill(-W, -4, B, W, 0, 0, "stone_bricks*3|andesite"); p.markRect(-W - 1, B, W + 1, 0, G.BUILD);
        shell(p); front(p); art(p);
        Meta.add("shop", "画廊", p.wx(0, -2) + .5, p.wy(1), p.wz(0, -2) + .5, 90, "白墙展厅，三面墙各挂一幅大画");
    }

    static void shell(Pen p) {
        p.fill(-W, 1, B, W, H - 1, 0, "smooth_quartz"); p.clear(-3, 1, -8, 3, H - 1, -1); p.fill(-3, 0, -8, 3, 0, -1, "birch_planks"); p.ring(-3, 0, -8, 3, -1, "stripped_birch_wood"); p.ring(-W, 1, B, W, 0, "polished_andesite"); Kit.quoins(p, -W, B, W, 0, 1, H - 1, "cut_sandstone");
        // 天花、瓦檐与中央采光亭
        p.fill(-W + 1, H, B + 1, W - 1, H, -1, "smooth_quartz"); Kit.cornice(p, -W, B, W, 0, H - 1, "smooth_sandstone"); int x1 = -W - 1, z1 = B - 1;
        for (int i = 0; i < 4; i++) { p.ring(x1 + i, H + i / 2, z1 + i, -x1 - i, 1 - i, i % 2 == 0 ? Kit.TEAL.slab("bottom") : Kit.TEAL.full()); if (i == 2) p.ring(x1 + i, H, z1 + i, -x1 - i, 1 - i, "smooth_quartz"); }
        p.clear(-2, H, -8, 2, H + 4, -3); p.ring(-3, H, -9, 3, -2, "smooth_quartz"); p.ring(-3, H + 1, -9, 3, -2, "smooth_quartz"); p.walls(-3, H + 2, -9, 3, H + 3, -2, "white_stained_glass_pane"); for (int x : new int[]{-3, 0, 3}) for (int z : new int[]{-9, -2}) p.fill(x, H + 2, z, x, H + 3, z, "smooth_quartz"); for (int x : new int[]{-3, 3}) for (int z : new int[]{-5, -6}) p.fill(x, H + 2, z, x, H + 3, z, "smooth_quartz");
        Kit.lowHip(p, -3, -9, 3, -2, H + 4, Kit.TEAL, 1); p.fill(-2, H + 4, -8, 2, H + 4, -3, "smooth_quartz"); for (int x : new int[]{-1, 1}) for (int z : new int[]{-4, -7}) p.set(x, H + 4, z, "ochre_froglight"); for (int z : new int[]{-5, -6}) p.set(0, H + 7, z, "waxed_lightning_rod");
        for (int s : new int[]{-3, 3}) for (int z : new int[]{-1, -8}) p.set(s, H - 1, z, "end_rod[facing=down]");
        // 背立面壁柱与攀援；两侧夹道绿篱
        for (int x : new int[]{-W, 0, W}) p.fill(x, -3, B - 1, x, H - 2, B - 1, "cut_sandstone"); for (int x = -W; x <= W; x++) if (x % W != 0) Kit.ivy(p, x, H - 2, B - 1, 2 + G.hash(p.wx(x, 0), 1, p.wz(x, B), 3) % 6, "south");
        for (int s : new int[]{-1, 1}) { p.fill(s * (W + 1), 0, -10, s * (W + 1), 0, -1, "grass_block"); Kit.hedge(p, s * (W + 1), -10, s * (W + 1), -1, 1, 5); }
    }

    static void front(Pen p) {
        // 通透落地窗、釉陶砖楣与石英门楣
        p.fill(-3, 1, 0, 3, 4, 0, "glass_pane"); for (int s : new int[]{-1, 1}) { p.fill(s * 4, 1, 0, s * 4, 5, 0, "smooth_quartz"); p.fill(s * 2, 1, 0, s * 2, 4, 0, "stripped_birch_wood"); p.set(s * 3, 1, 0, "smooth_quartz"); }
        String[] tl = {"light_blue", "white", "blue", "white"}, fc = {"north", "east", "south", "west"}; for (int x = -4; x <= 4; x++) p.set(x, 5, 0, tl[Math.floorMod(x, 4)] + "_glazed_terracotta[facing=" + fc[Math.floorMod(x, 4)] + "]");
        p.clear(-1, 1, 0, 1, 3, 0); p.fill(-1, 4, 0, 1, 4, 0, "stripped_birch_wood[axis=x]"); for (int j = 0; j < 2; j++) { String h = j == 0 ? "lower" : "upper"; p.set(-1, 1 + j, 0, "birch_door[facing=north,half=" + h + ",hinge=left,open=true]"); p.set(1, 1 + j, 0, "birch_door[facing=north,half=" + h + ",hinge=right,open=true]"); }
        for (int x = -2; x <= 2; x++) p.set(x, 4, 1, "smooth_quartz_slab[type=top]"); for (int s : new int[]{-2, 2}) p.set(s, 3, 1, "lantern[hanging=true]"); p.fill(-2, 5, 1, 2, 6, 1, "smooth_quartz"); Board.at(p.g, 130, 86, 25, "east", "招牌", "画廊", 5, 3);
    }

    /** 左右墙各一幅 4×4，正墙一幅 3×3，画上方嵌铜灯。 */
    static void art(Pen p) {
        painting(p, -3, 2, -3, "east", 4, 4, "unpacked"); painting(p, 3, 2, -6, "west", 4, 4, "pigscene"); painting(p, -1, 2, -8, "south", 3, 3, "tides");
        for (int s : new int[]{-1, 1}) for (int z : new int[]{-5, -4}) p.set(s * 4, H - 1, z, "waxed_copper_bulb[lit=true]"); p.set(0, H - 1, -9, "waxed_copper_bulb[lit=true]");
    }
    /** 原版画作 art，宽 w 高 h：(x,y,z) 为面向画看时左下角的一格，facing 为画面朝向，背后须是整面墙。 */
    static void painting(Pen p, int x, int y, int z, String facing, int w, int h, String art) {
        int d = java.util.List.of("south", "west", "north", "east").indexOf(p.dir(facing)), rx = d == 0 ? 1 : d == 2 ? -1 : 0, rz = d == 1 ? 1 : d == 3 ? -1 : 0, X = p.wx(x, z) + rx * ((w - 1) / 2), Y = p.wy(y) + (h - 1) / 2, Z = p.wz(x, z) + rz * ((w - 1) / 2); double a = w % 2 == 0 ? .5 : 0, b = h % 2 == 0 ? .5 : 0;
        p.g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:painting\",Pos:[%.5fd,%.5fd,%.5fd],block_pos:[I;%d,%d,%d],Rotation:[%df,0f],facing:%db,variant:\"minecraft:%s\",Invulnerable:1b}", X + .5 + rx * a + rz * .46875, Y + .5 + b, Z + .5 + rz * a - rx * .46875, X, Y, Z, d * 90, d, art));
    }
}
