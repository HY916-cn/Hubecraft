package mod;

import lobby.*;

/** 海湾酒店：三、四、五层错落退台，白墙青绿铜顶；首层大堂前后贯通，南侧接拱廊与泳池平台。 */
public final class Hotel {
    static final int CX = -152, Y = 69, Z = 134, F1 = 6, F2 = 10, F3 = 14, F4 = 18, F5 = 22;
    static final String WALL = "smooth_quartz", Q = "smooth_quartz", CU = "waxed_oxidized_cut_copper", RAIL = "pale_oak_fence", PAVE = "~smooth_sandstone*5|cut_sandstone*2";

    public static void build(G g, Terrain t) {
        Pen p = Pen.site(g, CX, Y, Z, "south"); site(g); SeaPool.build(g); shell(p); sides(p); north(p); south(p); arcade(p); roofs(p); SeaLobby.build(p); porch(p); yard(g, p); SeaKit.clad(g, -176, 116, -127, 138, Y);
        Meta.add("poi", "海湾酒店", CX + .5, Y + 1, Z - 5.5, 0, "大堂有一面珊瑚水族墙，穿过拱廊就是泳池与大海"); Meta.add("view", "酒店泳池平台", CX + .5, Y + 1, SeaPool.Z2 - 1.5, 0, "临海泳池，远处是摩天轮与群岛");
    }

    /** 平整建筑周边，西侧保留山脚挡墙；门廊正对的坡脚收低，隔路也看得到地名牌。 */
    static void site(G g) { for (int x = -175; x <= -127; x++) for (int z = 116; z <= 138; z++) { if ((g.occ(x, z) & G.ROAD) != 0) continue; double h = g.hi(x, z); if (x < -174 && h > Y + 1 || z < 118 && h != Y) continue; SeaKit.ground(g, x, z, x == -153 && z == 116 ? Y + .5 : Y, z < 122 || x > -130 || x < -174 || z > 137 ? PAVE : "stone", "smooth_sandstone_slab", "stone"); g.mark(x, z, G.BUILD); } for (int z = 105; z <= 107; z++) { SeaKit.ground(g, CX, z, Y + 1, "moss_block", "smooth_sandstone_slab", "dirt"); g.mark(CX, z, G.KEEP); } }

    // ---------- 体量 ----------
    static void shell(Pen p) {
        box(p, -22, -12, 22, 0, 1, F3); box(p, -14, -12, 14, -4, F3 + 1, F4); box(p, -6, -12, 6, -4, F4 + 1, F5); for (int y : new int[]{F1, F2}) p.fill(-21, y, -11, 21, y, -1, Q); p.fill(-22, 0, -12, 22, 0, 0, Q);
        for (int x : new int[]{-22, -14, -6, 6, 14, 22}) { p.fill(x, 1, -12, x, F3 - 1, -12, "quartz_pillar"); p.fill(x, 1, 0, x, F3 - 1, 0, "quartz_pillar"); } for (int x : new int[]{-14, -6, 6, 14}) { p.fill(x, F3 + 1, -12, x, F4 - 1, -12, "quartz_pillar"); p.fill(x, F3 + 1, -4, x, F4 - 1, -4, "quartz_pillar"); } for (int x : new int[]{-6, 6}) { p.fill(x, F4 + 1, -12, x, F5 - 1, -12, "quartz_pillar"); p.fill(x, F4 + 1, -4, x, F5 - 1, -4, "quartz_pillar"); }
        for (int x = -21; x <= 21; x++) for (int z : new int[]{-12, 0}) if (Math.abs(x) % 8 != 6) p.fill(x, 1, z, x, F1 - 1, z, "quartz_bricks"); for (int z = -11; z <= -1; z++) for (int x : new int[]{-22, 22}) p.fill(x, 1, z, x, F1 - 1, z, "quartz_bricks");
        // 腰线与檐口
        p.stairRing(-23, F3, -13, 23, 1, Q, "top"); band(p, -23, -13, 23, 1, F3 + 1); p.stairRing(-15, F4, -13, 15, -3, Q, "top"); band(p, -15, -13, 15, -3, F4 + 1); for (int x = -23; x <= 23; x++) if (Math.abs(x) > 7) p.set(x, F1, -13, Q + "_stairs[facing=south,half=top]"); for (int z = -12; z <= 0; z++) { p.set(-23, F1, z, Q + "_stairs[facing=east,half=top]"); p.set(23, F1, z, Q + "_stairs[facing=west,half=top]"); }
    }
    static void box(Pen p, int x1, int z1, int x2, int z2, int y1, int y2) { p.clear(x1, y1, z1, x2, y2, z2); p.walls(x1, y1, z1, x2, y2, z2, WALL); p.fill(x1, y2, z1, x2, y2, z2, Q); }
    static void band(Pen p, int x1, int z1, int x2, int z2, int y) { p.ring(x1, y, z1, x2, z2, CU + "_slab[type=bottom]"); }

    // ---------- 门窗 ----------
    /** 窗：中心 c、楼面 y；w=1 为三格落地窗，w=0 为单格窗；arch 起拱。室内以帘幕与灯光作衬，贴近步道的一、二层都亮灯或拉帘。 */
    static void win(Pen q, int c, int y, int w, boolean arch, int seed) {
        int h = arch ? 3 : 2, a = q.wx(c, 0), b = q.wz(c, 0), mood = G.hash(a, y * 7 + seed, b, 431) % (y > F1 ? 5 : 3); for (int i = -w - 1; i <= w + 1; i++) for (int j = 0; j <= h + 1; j++) { boolean in = Math.abs(i) <= w && j >= 1 && j <= h; if (!in) { q.set(c + i, y + j, -1, Q); continue; }
            q.set(c + i, y + j, 0, "air"); q.set(c + i, y + j, -1, "glass_pane"); q.set(c + i, y + j, -2, mood < 2 ? (w > 0 && i != 0 && mood == 0 || j == 3 ? "white_wool" : "ochre_froglight") : mood == 2 ? (i == 0 ? "light_blue_wool" : "white_wool") : i == 0 ? "gray_concrete" : "white_wool"); }
        if (arch && w > 0) for (int s : new int[]{-1, 1}) q.set(c + s, y + h, 0, Q + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]");
    }
    static void shutters(Pen q, int c, int y) { for (int j = 1; j <= 2; j++) for (int s : new int[]{-1, 1}) q.set(c + s, y + j, 1, "waxed_oxidized_copper_trapdoor[facing=south,open=true]"); }
    static void lintel(Pen q, int c, int y) { for (int i = -1; i <= 1; i++) q.set(c + i, y + 3, 1, Q + (i == 0 ? "_slab[type=top]" : "_stairs[facing=" + (i < 0 ? "east" : "west") + ",half=top]")); }
    static void balcony(Pen q, int x1, int x2, int y, int dep) { Kit.balcony(q, x1, x2, y, 0, dep, Q, RAIL); for (int x = x1; x <= x2; x += 4) q.set(x, y - 1, 1, Q + "_stairs[facing=north,half=top]"); }

    static void south(Pen p) {
        for (int c = -20; c <= 20; c += 4) { if (Math.abs(c) > 14) win(p, c, 0, 1, true, 1); win(p, c, F1, 1, true, 1); win(p, c, F2, 1, false, 1); Kit.awning(p, c - 1, c + 1, F2 + 3, 0, 1, "cyan", "white"); }
        for (int[] b : new int[][]{{-21, -15}, {-13, -7}, {-5, 5}, {7, 13}, {15, 21}}) { balcony(p, b[0], b[1], F2, 2); for (int x = b[0] + 3; x < b[1]; x += 4) { p.set(x, F2 + 1, 1, "composter[level=8]"); p.set(x, F2 + 2, 1, "flowering_azalea_leaves"); } }
        Pen q = p.at(0, 0, -4); for (int c = -12; c <= 12; c += 4) win(q, c, F3, 1, true, 2); for (int c = -4; c <= 4; c += 4) win(q, c, F4, 1, true, 3); balcony(q, -5, 5, F4, 2); for (int c : new int[]{-12, -8, 8, 12}) Kit.awning(q, c - 1, c + 1, F3 + 3, 1, 1, "cyan", "white");
    }
    static void north(Pen p) {
        Pen q = p.at(0, 0, -12).turn(2); for (int c = -20; c <= 20; c += 4) { boolean mid = Math.abs(c) <= 4; if (Math.abs(c) > 14) { win(q, c, 0, 0, false, 4); shutters(q, c, 0); lintel(q, c, 0); } win(q, c, F1, mid ? 1 : 0, mid, 4); win(q, c, F2, mid ? 1 : 0, false, 4); if (!mid) { shutters(q, c, F1); lintel(q, c, F1); shutters(q, c, F2); Kit.sill(q, c, F2 + 1, 0, 1, "pale_oak", c); Kit.sill(q, c, F1 + 1, 0, 1, "pale_oak", c + 9); } }
        balcony(q, -5, 5, F2, 2); for (int c = -12; c <= 12; c += 4) { boolean mid = Math.abs(c) <= 4; win(q, c, F3, mid ? 1 : 0, mid, 5); if (!mid) shutters(q, c, F3); if (mid) win(q, c, F4, 1, true, 5); } balcony(q, -5, 5, F4, 1);
    }
    static void sides(Pen p) {
        for (int s : new int[]{-1, 1}) { Pen q = s > 0 ? p.at(22, 0, -6).turn(3) : p.at(-22, 0, -6).turn(1); for (int y : new int[]{0, F1, F2}) { win(q, 0, y, 1, y != F2, 6); for (int c : new int[]{-4, 4}) { win(q, c, y, 0, false, 6); shutters(q, c, y); } } for (int y : new int[]{F1, F2}) balcony(q, -2, 2, y, 2);
            Pen u = s > 0 ? p.at(14, 0, -8).turn(3) : p.at(-14, 0, -8).turn(1); win(u, 0, F3, 1, true, 7); Pen v = s > 0 ? p.at(6, 0, -8).turn(3) : p.at(-6, 0, -8).turn(1); win(v, 0, F4, 1, true, 8); }
    }

    // ---------- 拱廊 ----------
    static void arcade(Pen p) {
        p.markRect(-23, 1, 23, 4, G.BUILD); for (int x = -22; x <= 22; x++) for (int z = 1; z <= 3; z++) { p.set(x, 0, z, z == 3 || Math.floorMod(x + 22, 4) == 0 ? "polished_andesite" : "smooth_sandstone"); p.clear(x, 1, z, x, F1 - 1, z); p.set(x, F1, z, Q); }
        for (int x = -22; x <= 22; x += 4) { p.set(x, 1, 3, "chiseled_quartz_block"); p.fill(x, 2, 3, x, 4, 3, "quartz_pillar"); p.set(x, 5, 3, "chiseled_quartz_block"); p.fill(x, 5, 1, x, 5, 2, Q + "_slab[type=top]"); p.set(x, 5, 1, Q + "_stairs[facing=north,half=top]"); if (x == 22) break; for (int s : new int[]{-1, 1}) p.set(x + 2 + s, 5, 3, Q + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]"); p.set(x + 2, 5, 3, Q + "_slab[type=top]"); if ((x + 22) % 8 == 0) p.set(x + 2, 5, 2, "lantern[hanging=true]"); }
        for (int x = -23; x <= 23; x++) p.set(x, F1, 4, Q + "_stairs[facing=north,half=top]"); for (int s : new int[]{-1, 1}) { for (int z = 1; z <= 3; z++) p.set(s * 23, F1, z, Q + "_stairs[facing=" + (s < 0 ? "east" : "west") + ",half=top]"); for (int z = 1; z <= 2; z++) p.set(s * 22, F1 + 1, z, RAIL); }
        for (int x = -22; x <= 22; x++) p.set(x, F1 + 1, 3, Math.floorMod(x + 22, 4) == 0 ? Q : RAIL); for (int x = -22; x <= 22; x += 8) p.set(x, F1 + 2, 3, "lantern"); for (int x = -18; x <= 18; x += 8) p.set(x, F1 + 2, 3, "potted_flowering_azalea_bush");
        for (int s : new int[]{-1, 1}) { for (int x : new int[]{12, 20}) { Kit.table(p, s * x, 1, 1, "pale_oak"); Kit.chair(p, s * x - 1, 1, 1, "east", "pale_oak"); Kit.chair(p, s * x + 1, 1, 1, "west", "pale_oak"); } Kit.plant(p, s * 6, 1, 1, 1); Kit.plant(p, s * 16, 1, 1, 0); }
    }

    // ---------- 屋顶 ----------
    static void rail(Pen p, int x1, int z1, int x2, int z2, int y) { int n = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1)), dx = Integer.signum(x2 - x1), dz = Integer.signum(z2 - z1); for (int i = 0; i <= n; i++) { int x = x1 + dx * i, z = z1 + dz * i; boolean post = i % 4 == 0 || i == n; p.set(x, y, z, post ? Q : RAIL); if (post && i % 8 == 0) p.set(x, y + 1, z, "lantern"); } }
    static void roofs(Pen p) {
        // 主楼四坡铜顶与灯亭
        p.stairRing(-7, F5, -13, 7, -3, Q, "top"); Kit.hip(p, -6, -12, 6, -4, F5 + 1, Kit.TEAL, 1, 99); int y = F5 + 5; p.fill(-1, y - 2, -9, 1, y, -7, Q); for (int x = -1; x <= 1; x++) for (int z = -9; z <= -7; z++) p.fill(x, y + 1, z, x, y + 3, z, x != 0 && z != -8 ? "quartz_pillar" : x == 0 && z == -8 ? "ochre_froglight" : "glass_pane"); p.fill(-1, y + 4, -9, 1, y + 4, -7, Q); p.stairRing(-2, y + 4, -10, 2, -6, CU, "bottom"); p.stairRing(-1, y + 5, -9, 1, -7, CU, "bottom"); p.fill(0, y + 5, -8, 0, y + 6, -8, CU); p.fill(0, y + 7, -8, 0, y + 9, -8, "waxed_oxidized_lightning_rod");
        for (int s : new int[]{-1, 1}) for (int z : new int[]{-13, -3}) { p.set(s * 7, F5 + 1, z, Q); p.set(s * 7, F5 + 2, z, "lantern"); }
        // 退台平台
        p.fill(-21, F3, -3, 21, F3, -1, PAVE); rail(p, -22, 0, 22, 0, F3 + 1); for (int s : new int[]{-1, 1}) { p.fill(s * 15, F3, -11, s * 21, F3, -1, PAVE); rail(p, s * 22, 0, s * 22, -12, F3 + 1); rail(p, s * 15, -12, s * 22, -12, F3 + 1); p.fill(s * 7, F4, -11, s * 13, F4, -5, PAVE); rail(p, s * 14, -4, s * 14, -12, F4 + 1); rail(p, s * 7, -4, s * 14, -4, F4 + 1); rail(p, s * 7, -12, s * 14, -12, F4 + 1); garden(p, s); pergola(p, s); }
        for (int x = -10; x <= 10; x += 4) { p.set(x, F3 + 1, -3, "composter[level=8]"); p.set(x, F3 + 2, -3, x % 8 == 2 || x % 8 == -6 ? "flowering_azalea_leaves" : "azalea_leaves"); }
    }
    /** 四层屋顶花园：角亭、草坪花坛与伞座。 */
    static void garden(Pen p, int s) {
        int a = Math.min(s * 18, s * 22), b = Math.max(s * 18, s * 22), y = F3 + 1; for (int x : new int[]{a, b}) for (int z : new int[]{-12, -8}) p.fill(x, y, z, x, y + 3, z, "quartz_pillar"); p.ring(a, y + 3, -12, b, -8, Q); for (int x : new int[]{a + 1, b - 1}) for (int z : new int[]{-12, -8}) p.set(x, y + 2, z, Q + "_stairs[facing=" + (x == a + 1 ? "west" : "east") + ",half=top]"); for (int x : new int[]{a, b}) for (int z : new int[]{-11, -9}) p.set(x, y + 2, z, Q + "_stairs[facing=" + (z == -11 ? "north" : "south") + ",half=top]"); int top = Kit.hip(p, a, -12, b, -8, y + 4, Kit.TEAL, 1, 99); p.fill(a + 1, y + 3, -11, b - 1, y + 3, -9, Q); p.set(s * 20, top, -10, CU); p.set(s * 20, y + 2, -10, "lantern[hanging=true]"); p.set(s * 20, top + 1, -10, "waxed_oxidized_lightning_rod"); Kit.table(p, s * 20, y, -10, "pale_oak"); Kit.chair(p, s * 20 - 1, y, -10, "east", "pale_oak"); Kit.chair(p, s * 20 + 1, y, -10, "west", "pale_oak");
        int c = s * 19; for (int x = c - 1; x <= c + 1; x++) for (int z = -5; z <= -3; z++) { p.set(x, F3, z, "grass_block"); p.set(x, y, z, x == c && z == -4 ? "air" : "pink_tulip|azure_bluet|oxeye_daisy|allium"); } p.ring(c - 2, y, -6, c + 2, -2, Q + "_slab[type=bottom]"); Flora.olive(p.g, p.wx(c, -4), p.wy(F3), p.wz(c, -4));
    }
    /** 五层旁的藤架花园。 */
    static void pergola(Pen p, int s) {
        int a = Math.min(s * 8, s * 12), b = Math.max(s * 8, s * 12), y = F4 + 1; for (int x : new int[]{a, b}) for (int z : new int[]{-10, -6}) p.fill(x, y, z, x, y + 2, z, "stripped_pale_oak_wood"); for (int z = -11; z <= -5; z++) for (int x : new int[]{a, b}) p.set(x, y + 3, z, "stripped_pale_oak_wood[axis=z]"); for (int z = -11; z <= -5; z += 2) for (int x = a - 1; x <= b + 1; x++) p.set(x, y + 4, z, G.rnd(x, 1, z, 433) < .45 ? "flowering_azalea_leaves" : "pale_oak_slab[type=bottom]"); p.set(s * 10, y + 3, -7, "pale_oak_fence"); p.set(s * 10, y + 2, -7, "lantern[hanging=true]"); Kit.table(p, s * 10, y, -8, "pale_oak"); Kit.chair(p, s * 10 - 1, y, -8, "east", "pale_oak"); Kit.chair(p, s * 10 + 1, y, -8, "west", "pale_oak");
    }

    // ---------- 北侧入口 ----------
    static void porch(Pen p) {
        for (int x : new int[]{-6, -2, 2, 6}) { p.set(x, 1, -15, "chiseled_quartz_block"); p.fill(x, 2, -15, x, 4, -15, "quartz_pillar"); } p.fill(-6, 5, -15, 6, 5, -15, Q); for (int x : new int[]{-6, 6}) p.fill(x, 5, -14, x, 5, -13, Q); for (int c = -4; c <= 4; c += 4) for (int s : new int[]{-1, 1}) p.set(c + s, 4, -15, Q + "_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]"); p.fill(-5, 5, -14, 5, 5, -13, "stripped_pale_oak_wood[axis=x]"); Kit.lowHip(p, -6, -15, 6, -13, 6, Kit.TEAL, 1); p.fill(-7, 6, -12, 7, 6, -12, Q); for (int x : new int[]{-4, 0, 4}) p.set(x, 4, -14, "lantern[hanging=true]");
        p.fill(-3, 5, -16, 3, 6, -16, Q); Board.at(p.g, -149, 74, 117, "north", "招牌", "海湾酒店", 7, 2); // 雨棚檐口正中的白石门楣与地名牌
    }
    static void yard(G g, Pen p) {
        for (int s : new int[]{-1, 1}) { for (int x = 9; x <= 21; x++) { p.set(s * x, 0, -13, "grass_block"); if (x % 4 != 0) p.set(s * x, 1, -13, SeaBeach.HEDGE.at(p.wx(s * x, -13), Y + 1, p.wz(s * x, -13))); else p.set(s * x, 1, -13, "allium"); } Kit.plant(p, s * 8, 1, -13, 1); for (int x : new int[]{9, 19}) if ((g.occ(p.wx(s * x, -15), p.wz(s * x, -15)) & G.ROAD) == 0) SeaPier.lamp(p, s * x, 1, -15, true); }
        // 东侧步道临海一边的矮墙，至拱廊东端转角
        for (int z = -14; z <= 4; z++) { p.set(25, 1, z, Math.floorMod(z, 6) == 0 || z == 4 ? "cut_sandstone" : "sandstone_wall"); if (Math.floorMod(z, 6) == 0) p.set(25, 2, z, "lantern"); } p.fill(19, 1, 4, 24, 1, 4, "sandstone_wall");
    }
}
