package mod;

import lobby.*;

/** 主楼外形：玻璃拱顶中庭、两翼展厅、转角观景塔、中央塔楼与后侧温室。局部坐标原点 (0,82,-48)，正面朝南。 */
public final class Hall {
    static G g; static Pen p;
    static final String W = "smooth_quartz", TR = "smooth_sandstone", TC = "cut_sandstone", PL = "polished_andesite", CU = "waxed_oxidized_cut_copper", GL = "glass", RAIL = "warped_fence";
    static final int F2 = 7, EAVE = 15, BACK = -58;

    public static void build(G gg, Terrain t) {
        g = gg; p = Pen.site(g, 0, 82, -48, "south"); site(); atrium(); vault(); tower();
        for (Pen q : new Pen[]{p, p.flip()}) { wing(q); corner(q); portico(q); }
        front(); apse(); HallIn.build(g, p);
    }

    // ---------- 基座 ----------
    static void site() {
        p.clear(-59, 1, -70, 59, 72, 0); p.fill(-59, -3, -68, 59, -1, 0, "stone"); p.fill(-59, 0, -68, 59, 0, 0, "~smooth_stone*4|polished_andesite*4|andesite"); p.markRect(-59, -68, 59, 0, G.PLAZA);
        for (int x = -59; x <= 59; x++) { p.fill(x, -3, 0, x, -1, 0, Math.floorMod(x, 6) == 0 ? "smooth_sandstone" : "~stone_bricks*4|polished_andesite|andesite"); p.set(x, 0, 0, TC); if (Math.abs(x) > 15) { boolean post = Math.floorMod(Math.abs(x) - 17, 6) == 0; p.set(x, 1, 0, post ? TC : "sandstone_wall"); if (post) p.set(x, 2, 0, "lantern"); } }
        for (int i = 0; i < 3; i++) for (int x = -14; x <= 14; x++) { int z = 3 - i, y = i - 2; p.fill(x, -3, z, x, y - 1, z, "stone_bricks"); p.set(x, y, z, (Math.abs(x) == 14 ? PL : Math.abs(x) <= 2 ? CU : TR) + "_stairs[facing=north]"); g.mark(p.wx(x, z), p.wz(x, z), G.PLAZA); }
        for (int s = -1; s <= 1; s += 2) { p.fill(15 * s, -2, 0, 15 * s, 0, 3, TC); p.fill(16 * s, -2, 0, 16 * s, 0, 3, TC); for (int z = 0; z <= 3; z += 3) { p.set(15 * s, 1, z, TC); p.set(16 * s, 1, z, TC); } p.fill(15 * s, 1, 1, 16 * s, 1, 2, "smooth_sandstone_slab"); p.set(15 * s, 2, 3, "lantern"); p.set(15 * s, 2, 0, TC); p.set(16 * s, 2, 0, TC); p.set(15 * s, 3, 0, "lantern"); }
    }

    // ---------- 中庭墙体与拱顶 ----------
    static final int CY = 14; static final double R = 17.4;
    static void atrium() {
        for (int s = -1; s <= 1; s += 2) { p.fill(17 * s, 1, -6, 17 * s, EAVE, BACK, W); p.fill(17 * s, 1, -6, 17 * s, 1, BACK, PL); p.fill(17 * s, F2, -6, 17 * s, F2, BACK, TR); p.fill(17 * s, EAVE, -6, 17 * s, EAVE, BACK, TR);
            for (int z = -6; z >= BACK; z -= 6) { boolean out = z > -10 || z < -42; if (out) { p.fill(18 * s, 1, z, 18 * s, EAVE - 1, z, "quartz_pillar"); p.set(18 * s, 1, z, "chiseled_quartz_block"); p.set(18 * s, EAVE - 1, z, "chiseled_quartz_block"); } }
            for (int z = BACK; z <= -6; z++) if (z > -9 || z < -41) p.set(18 * s, EAVE, z, "smooth_sandstone_stairs[half=top,facing=" + (s > 0 ? "west" : "east") + "]");
            for (int z = -45; z >= -57; z -= 6) for (int y0 : new int[]{2, 9}) arch(p.at(17 * s, 0, z).turn(s > 0 ? 3 : 1), 0, y0, 1, 4, "glass_pane", TR); }
    }
    /** 圆拱窗洞：中心 c、窗台 y、半宽 hw、直边高 h；局部 z=0 为墙面。 */
    static void arch(Pen q, int c, int y, int hw, int h, String glass, String trim) {
        for (int x = -hw - 1; x <= hw + 1; x++) for (int v = -1; v <= h + hw + 1; v++) { double d = v < h ? Math.abs(x) : Math.hypot(x, v - h); boolean in = v >= 0 && d <= hw + .35, rim = !in && (v < 0 ? Math.abs(x) <= hw + 1 : d <= hw + 1.4); if (in) q.set(c + x, y + v, 0, glass); else if (rim) q.set(c + x, y + v, 0, v < 0 ? TC : trim); }
        for (int x = -hw - 1; x <= hw + 1; x++) if (q.air(c + x, y - 1, 1)) q.set(c + x, y - 1, 1, "smooth_sandstone_slab[type=top]");
    }
    static void vault() {
        for (int z = BACK; z <= -6; z++) { boolean end = z == BACK || z == -6, rib = Math.floorMod(-z - 6, 6) == 0 || end; for (int x = -20; x <= 20; x++) for (int y = CY; y <= CY + 20; y++) { double r = Math.hypot(x, y - CY); if (r < R - .95 || r > R + 1.6) continue; boolean shell = r <= R + .1, out = r > R + .1 && r <= R + 1.15; double an = Math.toDegrees(Math.atan2(y - CY, x)), lat = Math.abs(90 - an); boolean low = lat > 66, mull = Math.abs(lat % 16.5 - 8.2) < 1.55;
                if (end) { if (r <= R + 1.6) p.set(x, y, z, r > R + .5 ? TR : W); continue; } if (shell) p.set(x, y, z, rib ? W : low || mull ? CU : GL); else if (out && (rib || low)) p.set(x, y, z, rib ? low ? TR : CU : CU); } }
        for (int z = BACK; z <= -6; z++) { p.set(0, CY + 18, z, CU); p.set(0, CY + 19, z, Math.floorMod(-z - 6, 6) == 0 ? "gold_block" : CU + "_slab"); if (Math.floorMod(-z - 6, 6) == 0) p.set(0, CY + 20, z, "waxed_oxidized_lightning_rod"); }
    }
    /** 正立面：三联拱门、扇形大窗与钟面。 */
    static void front() {
        int z = -6; for (int x = -17; x <= 17; x++) for (int y = 1; y <= CY + 18; y++) { double r = Math.hypot(x, y - CY); boolean in = y < CY || r < R + .5; if (!in) continue; p.set(x, y, z, y == 1 ? PL : y == F2 || y == F2 + 1 ? TR : W); }
        // 扇形窗
        for (int x = -13; x <= 13; x++) for (int y = F2 + 3; y <= CY + 14; y++) { double dy = y - CY - 1, r = dy < 0 ? Math.abs(x) : Math.hypot(x, dy); if (r > 13.4) continue; double an = Math.toDegrees(Math.atan2(dy, x)); boolean rim = r > 12.4 || y == F2 + 3, ray = dy < 0 ? Math.floorMod(x, 4) == 2 && r > 5.4 || Math.abs(x) == 6 : Math.abs(x) < .5 || Math.abs(Math.abs(x) - dy) < .5 || Math.abs(Math.abs(x) - 2 * dy) < .9 && dy > 0 || Math.abs(2 * Math.abs(x) - dy) < .9, ring = Math.abs(r - 9.4) < .5 && dy >= 0; p.set(x, y, z, rim ? TR : r < 6.2 && dy >= -6 && Math.hypot(x, dy) < 6.2 ? W : ray || ring ? W : "light_blue_stained_glass"); }
        clock(p, 0, CY + 1, z, 5.4);
        // 门洞
        for (int c : new int[]{0, -9, 9}) { int hw = c == 0 ? 3 : 2, h = 3; for (int x = -hw - 1; x <= hw + 1; x++) for (int v = 0; v <= h + hw + 1; v++) { double d = v < h ? Math.abs(x) : Math.hypot(x, (v - h) * (hw == 3 ? 1.35 : 1.1)); int y = 1 + v; if (y > F2 - 1) continue; if (d <= hw + .35) p.set(c + x, y, z, "air"); else if (d <= hw + 1.35) p.set(c + x, y, z, TC); } }
    }
    static void clock(Pen q, int cx, int cy, int z, double r) {
        int n = (int) Math.ceil(r); for (int x = -n; x <= n; x++) for (int y = -n; y <= n; y++) { double d = Math.hypot(x, y); if (d > r + .3) continue; q.set(cx + x, cy + y, z, d > r - .75 ? "gold_block" : d > r - 1.7 ? W : "white_concrete"); q.set(cx + x, cy + y, z - 1, d > r - .75 ? "gold_block" : "sea_lantern"); } for (int i = 0; i < 12; i++) { double a = Math.toRadians(i * 30); for (int k = 0; k < 2; k++) q.set(cx + (int) Math.round(Math.sin(a) * (r - 1.35)), cy + (int) Math.round(Math.cos(a) * (r - 1.35)), z - k, i % 3 == 0 ? "polished_blackstone" : "gray_concrete"); }
        for (int k = 0; k < 2; k++) { q.set(cx, cy, z - k, "gold_block"); q.fill(cx, cy + 1, z - k, cx, cy + 3, z - k, "polished_blackstone"); q.fill(cx + 1, cy + 1, z - k, cx + 2, cy + 1, z - k, "polished_blackstone"); }
    }

    // ---------- 两翼（东翼坐标，西翼镜像） ----------
    static void wing(Pen q) {
        int x0 = 18, x1 = 48, z0 = -10, z1 = -40; q.fill(x0, 1, z0, x1, EAVE, z0, W); q.fill(x0, 1, z1, x1, EAVE, z1, W); q.fill(x1, 1, z1, x1, EAVE, z0, W);
        for (int y : new int[]{1, F2, EAVE}) { String m = y == 1 ? PL : TR; q.fill(x0, y, z0, x1, y, z0, m); q.fill(x0, y, z1, x1, y, z1, m); q.fill(x1, y, z1, x1, y, z0, m); }
        for (int k = 0; k <= 5; k++) { int x = x0 + k * 6, z = z0 - k * 6; pil(q, x, z0 + 1); pil(q, x, z1 - 1); pil(q, x1 + 1, z); }
        for (int k = 0; k < 5; k++) { int x = x0 + 3 + k * 6, z = z0 - 3 - k * 6; for (int y0 : new int[]{2, 9}) { arch(q.at(x, 0, z0), 0, y0, 1, 3, "light_blue_stained_glass_pane", TC); arch(q.at(x, 0, z1).turn(2), 0, y0, 1, 3, "light_blue_stained_glass_pane", TC); arch(q.at(x1, 0, z).turn(3), 0, y0, 1, 3, "light_blue_stained_glass_pane", TC); } }
        // 檐口与屋顶
        for (int x = x0; x <= x1 + 1; x++) { q.set(x, EAVE, z0 + 1, "smooth_sandstone_stairs[half=top,facing=north]"); q.set(x, EAVE, z1 - 1, "smooth_sandstone_stairs[half=top,facing=south]"); } for (int z = z1; z <= z0; z++) q.set(x1 + 1, EAVE, z, "smooth_sandstone_stairs[half=top,facing=west]");
        int top = EAVE + 1; for (int i = -1; i < 9; i++) { int bx = x1 - i, az = z1 + i, bz = z0 - i; for (int x = x0; x <= bx; x++) { q.set(x, top + i, az, Kit.TEAL.stair("south", false)); q.set(x, top + i, bz, Kit.TEAL.stair("north", false)); } for (int z = az + 1; z < bz; z++) q.set(bx, top + i, z, Kit.TEAL.stair("west", false)); } int ty = top + 8; q.fill(x0, ty, z1 + 9, x1 - 9, ty, z0 - 9, Kit.TEAL.full());
        // 屋顶采光亭
        int cx = 33, cz = -25; q.clear(cx - 4, ty, cz - 4, cx + 4, ty, cz + 4); for (int y = EAVE; y <= ty + 4; y++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { boolean e = Math.abs(x) == 5 || Math.abs(z) == 5; if (!e) continue; if (y < ty) { q.set(cx + x, y, cz + z, W); continue; } boolean post = Math.abs(x) == 5 && Math.abs(z) == 5 || (Math.abs(x) == 5 ? Math.floorMod(z, 5) == 0 : Math.floorMod(x, 5) == 0); q.set(cx + x, y, cz + z, y == ty || y == ty + 4 ? TR : post ? W : GL); } Kit.hip(q, cx - 5, cz - 5, cx + 5, cz + 5, ty + 5, Kit.TEAL, 1, 99); for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { int r = Math.max(Math.abs(x), Math.abs(z)); if (r > 0 && Math.abs(x) != Math.abs(z)) q.set(cx + x, ty + 10 - r, cz + z, "glass"); } q.set(cx, ty + 12, cz, "gold_block"); q.set(cx, ty + 13, cz, "waxed_oxidized_lightning_rod");
        // 屋面老虎窗
        for (int k = 0; k < 4; k++) { int x = 24 + k * 6; dormer(q.at(x, top + 2, z0 - 2)); }
    }
    static void pil(Pen q, int x, int z) { q.fill(x, 2, z, x, EAVE - 2, z, "quartz_pillar"); q.set(x, 1, z, "chiseled_quartz_block"); q.set(x, F2, z, "chiseled_quartz_block"); q.set(x, EAVE - 1, z, "chiseled_quartz_block"); }
    static void dormer(Pen q) { q.fill(-1, 0, 0, 1, 2, -1, W); q.set(0, 0, 0, "light_blue_stained_glass"); q.set(0, 1, 0, "light_blue_stained_glass"); q.set(0, 0, -1, "ochre_froglight"); q.set(0, 1, -1, "ochre_froglight"); for (int k = 1; k >= -3; k--) { q.set(-1, 3, k, Kit.TEAL.stair("east", false)); q.set(1, 3, k, Kit.TEAL.stair("west", false)); q.set(0, 3, k, Kit.TEAL.full()); q.set(0, 4, k, Kit.TEAL.slab("bottom")); q.set(-2, 2, k, Kit.TEAL.stair("east", false)); q.set(2, 2, k, Kit.TEAL.stair("west", false)); } }

    // ---------- 转角观景塔 ----------
    static final int TX = 52, TZ = -13;
    static void corner(Pen q) {
        int top = 27; q.tube(TX, 1, top, TZ, 4.6, 5.6, W); q.tube(TX, 1, 2, TZ, 4.6, 5.6, PL); for (int y : new int[]{F2, EAVE, 22}) { q.tube(TX, y, y, TZ, 4.6, 5.6, TR); } q.tube(TX, EAVE + 1, EAVE + 1, TZ, 5.7, 6.5, "smooth_sandstone_slab"); q.cyl(TX, 1, top, TZ, 4.5, "air"); q.disc(TX, 0, TZ, 4.5, "polished_diorite");
        for (int k = 0; k < 8; k++) { double a = Math.toRadians(k * 45); int x = TX + (int) Math.round(Math.sin(a) * 5.2), z = TZ + (int) Math.round(Math.cos(a) * 5.2); for (int y0 : new int[]{3, 10, 17}) { if (x < 48 && z < -10 && y0 < 17) continue; q.fill(x, y0, z, x, y0 + 2, z, "light_blue_stained_glass"); } }
        // 观景廊
        q.tube(TX, 22, 22, TZ, 3.4, 7.4, TR); q.tube(TX, 21, 21, TZ, 5.7, 6.6, "smooth_quartz_slab[type=top]"); for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { double r = Math.hypot(x, z); if (r > 7.41 && r < 7.85) q.set(TX + x, 22, TZ + z, TR); if (r < 7.85 && (r > 7.41 || Math.hypot(Math.abs(x) + 1, z) > 7.41 || Math.hypot(x, Math.abs(z) + 1) > 7.41)) q.set(TX + x, 23, TZ + z, RAIL); } // 护栏沿圆周逐格相接
        q.tube(TX, 23, 27, TZ, 4.6, 5.6, "air"); for (int k = 0; k < 8; k++) { double a = Math.toRadians(k * 45 + 22.5); int x = TX + (int) Math.round(Math.sin(a) * 5), z = TZ + (int) Math.round(Math.cos(a) * 5); q.fill(x, 23, z, x, 26, z, "quartz_pillar"); q.set(x, 27, z, "chiseled_quartz_block"); }
        q.tube(TX, 28, 28, TZ, 4.2, 6.6, W); q.tube(TX, 29, 29, TZ, 5.4, 7.3, "smooth_sandstone_slab"); Kit.dome(q, TX, 29, TZ, 6.2, 7, "~waxed_oxidized_cut_copper*4|waxed_oxidized_copper*1.5", "gold_block", 8, 0); q.fill(TX, 36, TZ, TX, 38, TZ, "gold_block"); q.set(TX, 39, TZ, "waxed_oxidized_lightning_rod"); q.set(TX, 40, TZ, "waxed_oxidized_lightning_rod");
        q.disc(TX, 28, TZ, 4.3, W); q.set(TX, 27, TZ, "iron_chain"); q.set(TX, 26, TZ, "lantern[hanging=true]");
    }

    // ---------- 柱廊 ----------
    static void portico(Pen q) {
        // 中央高柱廊（一半）与上层露台
        for (int x : new int[]{5, 11, 16}) { q.fill(x, 1, -1, x, 6, -1, "quartz_pillar"); q.set(x, 1, -1, "chiseled_quartz_block"); q.set(x, 6, -1, "chiseled_quartz_block"); for (String[] d : new String[][]{{"1", "0", "west"}, {"-1", "0", "east"}, {"0", "1", "north"}, {"0", "-1", "south"}}) q.set(x + Integer.parseInt(d[0]), 6, -1 + Integer.parseInt(d[1]), "smooth_quartz_stairs[half=top,facing=" + d[2] + "]"); }
        q.fill(0, F2, -5, 17, F2, 0, W); q.fill(0, F2, 0, 17, F2, 0, TR); q.fill(17, F2, -5, 17, F2, 0, TR); q.fill(0, F2 + 1, 0, 17, F2 + 1, 0, RAIL); q.fill(17, F2 + 1, -5, 17, F2 + 1, 0, RAIL); Kit.bench(q, 7, F2 + 1, -5, 3, "south", "birch"); for (int x : new int[]{5, 11, 17}) { q.set(x, F2 + 1, 0, TC); q.set(x, F2 + 2, 0, "lantern"); } q.fill(0, F2 - 1, 0, 4, F2 - 1, 0, "smooth_quartz_slab[type=top]"); for (int x : new int[]{2, 8, 14}) { q.set(x, 6, -3, "iron_chain"); q.set(x, 5, -3, "lantern[hanging=true]"); }
        // 两翼步廊
        for (int x = 18; x <= 46; x++) { q.set(x, 6, -6, TR); q.set(x, 7, -5, Kit.TEAL.stair("north", false)); q.set(x, 7, -6, Kit.TEAL.full()); q.set(x, 8, -6, Kit.TEAL.stair("north", false)); q.set(x, 8, -7, Kit.TEAL.full()); q.set(x, 8, -8, Kit.TEAL.full()); q.set(x, 9, -7, Kit.TEAL.slab("bottom")); q.set(x, 9, -8, Kit.TEAL.slab("bottom")); q.set(x, 8, -9, Kit.TEAL.full()); q.set(x, 7, -7, W); q.set(x, 7, -8, W); q.set(x, 7, -9, W); if ((x - 18) % 4 == 2) { q.fill(x, 1, -6, x, 5, -6, "quartz_pillar"); q.set(x, 1, -6, "chiseled_quartz_block"); q.set(x + 1, 5, -6, "smooth_quartz_stairs[half=top,facing=west]"); q.set(x - 1, 5, -6, "smooth_quartz_stairs[half=top,facing=east]"); } if ((x - 18) % 8 == 4) q.set(x, 6, -8, "lantern[hanging=true]"); }
        // 前廊花箱
        for (int x = 20; x <= 44; x += 8) { q.fill(x, 1, -3, x + 4, 1, -2, "smooth_sandstone"); for (int i = 0; i <= 4; i++) for (int z = -3; z <= -2; z++) { q.set(x + i, 1, z, i == 0 || i == 4 ? TC : "grass_block"); if (i > 0 && i < 4) q.set(x + i, 2, z, "~flowering_azalea_leaves*3|azalea_leaves*2|cornflower|oxeye_daisy"); } }
    }

    // ---------- 中央塔楼 ----------
    static final int SZ = -33;
    static void tower() {
        for (int y = 27; y <= 36; y++) for (int x = -8; x <= 8; x++) for (int z = SZ - 8; z <= SZ + 8; z++) { boolean e = Math.abs(x) == 8 || Math.abs(z - SZ) == 8; double r = Math.hypot(x, y - CY); if (e) { if (r > R - 1.2) p.set(x, y, z, y >= 35 ? TR : Math.abs(x) == 8 && Math.abs(z - SZ) == 8 ? TC : W); } else p.set(x, y, z, "air"); }
        for (int k = 0; k < 4; k++) { Pen q = p.at(0, 0, SZ).turn(k); arch(q.at(0, 0, 8), -4, 33 - 1, 1, 1, "light_blue_stained_glass", TC); arch(q.at(0, 0, 8), 4, 32, 1, 1, "light_blue_stained_glass", TC); q.fill(-9, 37, 9, 9, 37, 9, "smooth_sandstone_slab"); q.fill(-8, 37, 8, 8, 37, 8, TR); q.fill(-8, 38, 8, 8, 38, 8, "sandstone_wall"); q.set(-8, 38, 8, TC); q.set(8, 38, 8, TC); q.set(-8, 39, 8, "lantern"); q.set(8, 39, 8, "lantern"); }
        for (int x = -7; x <= 7; x++) for (int z = SZ - 7; z <= SZ + 7; z++) { double d = Math.hypot(x, z - SZ); if (d > 6.9) p.set(x, 37, z, PL); }
        p.tube(0, 36, 50, SZ, 6.0, 7.1, W); p.tube(0, 37, 37, SZ, 6, 7.1, TR); for (int k = 0; k < 8; k++) { double a = Math.toRadians(k * 45); int x = (int) Math.round(Math.sin(a) * 6.6), z = SZ + (int) Math.round(Math.cos(a) * 6.6); boolean ax = k % 2 == 0; for (int o = -1; o <= 1; o++) { int xx = x + (k % 4 == 0 ? o : 0), zz = z + (k % 4 == 2 ? o : 0); if (!ax && o != 0) continue; for (int y = 40; y <= (ax ? 46 - Math.abs(o) : 45); y++) for (double r = 6.0; r <= 7.1; r += .5) p.set(ax ? xx : (int) Math.round(Math.sin(a) * r), y, ax ? k % 4 == 0 ? SZ + (int) Math.signum(z - SZ) * (int) Math.round(Math.sqrt(Math.max(0, 44 - o * o))) : zz : SZ + (int) Math.round(Math.cos(a) * r), "light_blue_stained_glass"); } }
        for (int k = 0; k < 8; k++) { double a = Math.toRadians(k * 45 + 22.5); int x = (int) Math.round(Math.sin(a) * 7.6), z = SZ + (int) Math.round(Math.cos(a) * 7.6); p.fill(x, 38, z, x, 49, z, "quartz_pillar"); p.set(x, 50, z, "chiseled_quartz_block"); }
        p.tube(0, 50, 50, SZ, 6, 8.3, TR); p.tube(0, 51, 51, SZ, 6, 9.0, "smooth_sandstone_slab"); Kit.dome(p, 0, 51, SZ, 7.8, 9, "~waxed_oxidized_cut_copper*4|waxed_oxidized_copper*1.5", "gold_block", 8, 1.6);
        p.tube(0, 60, 60, SZ, 0, 2.6, TR); for (int k = 0; k < 8; k++) { double a = Math.toRadians(k * 45); int x = (int) Math.round(Math.sin(a) * 2.1), z = SZ + (int) Math.round(Math.cos(a) * 2.1); p.fill(x, 61, z, x, 63, z, "quartz_pillar"); } p.fill(0, 61, SZ, 0, 63, SZ, "sea_lantern"); p.disc(0, 64, SZ, 2.7, CU); p.disc(0, 65, SZ, 1.8, CU); p.disc(0, 66, SZ, 1, CU); p.fill(0, 67, SZ, 0, 68, SZ, "gold_block"); p.set(0, 69, SZ, "waxed_oxidized_lightning_rod"); p.set(0, 70, SZ, "waxed_oxidized_lightning_rod");
    }

    // ---------- 后侧温室 ----------
    static void apse() {
        int z = BACK; for (int x = -16; x <= 16; x++) for (int y = 1; y <= CY + 17; y++) { double r = Math.hypot(x, y - CY); if (y >= CY && r > R - .5) continue; double q = y < CY + 1 ? Math.abs(x) : Math.hypot(x, y - CY - 1); boolean win = y > F2 + 1 && q < 12.4, rim = y > F2 && q < 13.5; double an = Math.toDegrees(Math.atan2(y - CY - 1, x)); boolean mull = y <= CY ? Math.floorMod(x, 4) == 2 : Math.abs(((an + 11.25) % 22.5) - 11.25) * Math.PI / 180 * q < .56 || Math.abs(q - 6.5) < .5; p.set(x, y, z, win ? mull ? W : GL : rim ? TR : y == 1 ? PL : y == F2 || y == F2 + 1 ? TR : W); }
        // 半圆玻璃花厅
        double rr = 9.6; for (int x = -11; x <= 11; x++) for (int zz = z - 11; zz < z; zz++) { double d = Math.hypot(x, zz - z); if (d > rr + 1) continue; if (d > rr - .55 && d <= rr + .5) { double a = Math.toDegrees(Math.atan2(x, z - zz)); boolean rib = Math.abs(((a + 90 + 9) % 18) - 9) * Math.PI / 180 * d < .62; for (int y = 1; y <= 6; y++) p.set(x, y, zz, y == 1 ? TC : y == 6 ? CU : rib ? W : GL); } p.set(x, 0, zz, d <= rr + .5 ? "~polished_diorite*2|calcite" : "smooth_stone"); }
        for (int x = -11; x <= 11; x++) for (int zz = z - 11; zz < z; zz++) for (int y = 0; y <= 7; y++) { double d = Math.sqrt(x * x + (zz - z) * (zz - z) + y * y * 2.1); if (d > rr + .5 || d < rr - .75) continue; double a = Math.toDegrees(Math.atan2(x, z - zz)); boolean rib = Math.abs(((a + 90 + 9) % 18) - 9) * Math.PI / 180 * Math.hypot(x, zz - z) < .6; p.set(x, 7 + y, zz, rib ? CU : GL); }
        // 通向后院的门
        for (int s = -1; s <= 1; s += 2) for (int y = 1; y <= 4; y++) for (int x = 12; x <= 14; x++) p.set(x * s, y, z, "air"); for (int y = 1; y <= 5; y++) for (int x = -3; x <= 3; x++) p.set(x, y, z, "air"); for (int y = 1; y <= 4; y++) for (int x = -1; x <= 1; x++) for (int zz = z - 11; zz <= z - 9; zz++) p.set(x, y, zz, "air"); for (int x = -2; x <= 2; x++) p.set(x, 5, z - 10, TC); for (int y = 1; y <= 4; y++) for (int s = -1; s <= 1; s += 2) p.set(2 * s, y, z - 9, TC); for (int x = -2; x <= 2; x++) p.set(x, 0, z - 11, Math.abs(x) == 2 ? TC : Garden.PAVE); // 门外一格铺装，与后院横路相接
    }
}
