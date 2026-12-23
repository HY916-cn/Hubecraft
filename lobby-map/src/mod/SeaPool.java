package mod;

import lobby.*;

/** 酒店南侧泳池平台：临海挡墙、圆角泳池、伞下躺椅、凉棚与池畔吧台，东侧台阶下到小沙湾。 */
final class SeaPool {
    static final int X1 = -169, X2 = -134, Z1 = 138, Z2 = 155, Y = 69; static final double PX = -152, PZ = 145.5;
    static boolean wet(int x, int z) { return Math.pow(Math.abs(x - PX) / 9.7, 2.8) + Math.pow(Math.abs(z - PZ) / 4.2, 2.8) <= 1; }
    static boolean rim(int x, int z) { if (wet(x, z)) return false; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (wet(x + a, z + b)) return true; return false; }

    static void build(G g) {
        Pen w = SeaKit.world(g); for (int x = X1; x <= X2; x++) for (int z = Z1; z <= Z2; z++) { int top = g.hi(x, z), lo = Math.min(top, Y); boolean e = x == X1 || x == X2 || z == Z2, r = rim(x, z);
            w.fill(x, lo - 3, z, x, Y - 1, z, e ? SeaKit.WALL : "stone"); w.clear(x, Y + 1, z, x, Math.max(top + 3, Y + 9), z); if (r) w.fill(x, Y - 4, z, x, Y - 1, z, "prismarine_bricks"); w.set(x, Y, z, e || r ? Hotel.Q : Hotel.PAVE); g.h[G.col(x, z)] = Y; w.mark(x, z, G.BUILD);
            if (x == X1 && top > Y) { w.fill(x, Y + 1, z, x, Math.min(top, Y + 3), z, SeaKit.WALL); w.set(x, Math.min(top, Y + 3) + 1, z, SeaBeach.HEDGE.at(x, Y, z)); }
            if (wet(x, z)) { w.set(x, Y - 3, z, Math.floorMod(x, 5) == 3 && (z == 144 || z == 147) ? "sea_lantern" : rim(x + 1, z) || rim(x - 1, z) || rim(x, z + 1) || rim(x, z - 1) ? "prismarine_bricks" : "light_blue_concrete"); w.fill(x, Y - 2, z, x, Y, z, "water"); } }
        for (int z = 144; z <= 147; z++) for (int i = 0; i < 3; i++) { if (i > 0) w.fill(-143, Y - 2, z, -143, Y - 1, z, Hotel.Q); if (i == 1) w.set(-144, Y - 2, z, Hotel.Q); w.set(-143 - i, Y - i, z, Hotel.Q + "_stairs[facing=east,waterlogged=true]"); }
        face(g, w); edge(w); steps(g, w); furnish(w); bar(w); cabana(w);
    }
    /** 挡墙外观：壁柱、盲拱与压顶线脚。 */
    static void face(G g, Pen w) {
        for (int x = X1; x <= X2; x++) { int k = Math.floorMod(x - X1, 7), lo = Math.min(g.hi(x, Z2 + 1), 61); w.set(x, Y - 1, Z2 + 1, Hotel.Q + "_stairs[facing=north,half=top]"); if (k == 0) { w.fill(x, lo, Z2 + 1, x, Y - 2, Z2 + 1, "cut_sandstone"); w.set(x, Y - 1, Z2 + 1, "cut_sandstone"); } else if (k >= 2 && k <= 5 && x < X2 - 1) { w.fill(x, 63, Z2, x, 66, Z2, "air"); w.fill(x, 62, Z2 - 1, x, 67, Z2 - 1, "stone_bricks"); w.set(x, 62, Z2, "cut_sandstone"); if (k == 2 || k == 5) w.set(x, 66, Z2, "stone_brick_stairs[facing=" + (k == 2 ? "west" : "east") + ",half=top]"); if (k == 3) w.set(x, 63, Z2, "lantern"); } w.mark(x, Z2 + 1, G.BUILD); }
        for (int z = Z1; z <= Z2; z++) { boolean pil = Math.floorMod(z - Z2, 6) == 0; if (z < 139 || z > 144) { w.setIfAir(X2 + 1, Y - 1, z, pil ? "cut_sandstone" : Hotel.Q + "_stairs[facing=west,half=top]"); if (pil) for (int y = Y - 2; y > 58 && (w.air(X2 + 1, y, z) || SeaKit.liquid(g, X2 + 1, y, z)); y--) w.set(X2 + 1, y, z, "cut_sandstone"); } }
    }
    static void edge(Pen w) { Hotel.rail(w, X1, Z2, X2, Z2, Y + 1); Hotel.rail(w, X2, Z2, X2, 144, Y + 1); w.set(X2, Y + 1, 139, Hotel.Q); w.set(X2, Y + 2, 139, "lantern"); w.set(X2, Y + 1, 138, Hotel.RAIL); for (int z = 151; z <= 154; z++) w.set(X1, Y + 1, z, w.air(X1, Y + 1, z) ? Hotel.RAIL : SeaKit.WALL); }
    /** 东侧台阶：自平台下到小沙湾。 */
    static void steps(G g, Pen w) {
        for (int i = 0; i < 7; i++) for (int z = 139; z <= 144; z++) { int x = X2 + 1 + i, y = Y - i; boolean side = z == 139 || z == 144; w.fill(x, 58, z, x, y - 1, z, side ? SeaKit.WALL : "smooth_sandstone"); w.clear(x, y + 1, z, x, Y + 5, z); w.set(x, y, z, side ? SeaKit.CREAM : "smooth_sandstone_stairs[facing=west]"); if (side) w.set(x, y + 1, z, i % 3 == 0 ? "cut_sandstone" : "sandstone_wall"); if (side && i % 3 == 0) w.set(x, y + 2, z, "lantern"); g.h[G.col(x, z)] = y; w.mark(x, z, G.BUILD); }
    }
    static void pair(Pen w, int x, int z, String c) { Kit.parasol(w, x, Y + 1, z + 1, 3, 2, c, "white"); SeaKit.lounger(w, x - 1, Y + 1, z, "south", c); SeaKit.lounger(w, x + 1, Y + 1, z, "south", c); w.set(x, Y + 1, z, "spruce_trapdoor[facing=north,half=top]"); w.set(x, Y + 2, z, "lantern"); }
    static void furnish(Pen w) {
        for (int x : new int[]{-160, -156, -148, -144}) pair(w, x, 139, "cyan"); for (int x : new int[]{-160, -146}) pair(w, x, 152, "light_blue");
        Kit.bench(w, -154, Y + 1, 153, 4, "south", "pale_oak"); SeaKit.scope(w, -149, Y + 1, 154, "south"); for (int[] q : new int[][]{{-137, 153, 8}, {-166, 153, 7}}) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { boolean c = a == 0 && b == 0; w.set(q[0] + a, Y, q[1] + b, c ? "grass_block" : Hotel.Q); if (!c) w.set(q[0] + a, Y + 1, q[1] + b, a == 0 || b == 0 ? Hotel.Q + "_slab[type=bottom]" : "flowering_azalea_leaves"); } SeaKit.palm(w.g, q[0], Y, q[1], q[2]); }
    }
    /** 池畔吧：靠山一侧的铜顶敞棚，吧台朝向泳池。 */
    static void bar(Pen w) {
        Pen p = w.at(-165, Y, 146).turn(3); for (int x : new int[]{-4, 0, 4}) for (int z : new int[]{0, -3}) p.fill(x, 1, z, x, 3, z, "stripped_pale_oak_wood"); p.fill(-4, 1, -3, 4, 3, -3, "stripped_pale_oak_wood*3|pale_oak_planks*2"); for (int s : new int[]{-1, 1}) p.fill(s * 4, 1, -2, s * 4, 1, -1, "pale_oak_planks"); p.fill(-4, 4, -3, 4, 4, 0, "pale_oak_planks"); Kit.lowHip(p, -4, -3, 4, 0, 5, Kit.TEAL, 1); for (int x = -5; x <= 5; x++) p.set(x, 4, 1, (Math.floorMod(x, 2) == 0 ? "white" : "cyan") + "_wool_stairs[facing=north]");
        for (int x = -3; x <= 3; x++) { if (x == 0) continue; p.set(x, 1, 0, x % 2 == 0 ? "waxed_oxidized_cut_copper" : "smooth_quartz"); } p.set(0, 1, 0, "stripped_pale_oak_wood"); for (int x : new int[]{-3, -1, 1, 3}) { p.set(x, 1, 2, "pale_oak_fence"); p.set(x, 2, 2, "white_carpet"); } p.set(3, 1, 0, "air"); p.set(3, 1, 2, "air"); p.set(3, 2, 2, "air");
        for (int x : new int[]{-3, -1, 1, 3}) p.set(x, 1, -2, "barrel[facing=south]"); Txt.shelf(p, -2, 2, -2, "south", "pale_oak", "honey_bottle", "potion", "glass_bottle"); Txt.shelf(p, 2, 2, -2, "south", "pale_oak", "melon_slice", "sweet_berries", "glow_berries"); p.set(-2, 1, -2, "smoker[facing=south]"); p.set(-3, 2, 0, "potted_flowering_azalea_bush"); p.set(-1, 2, 0, "candle[candles=3,lit=true]"); p.set(2, 2, 0, "melon"); for (int x : new int[]{-2, 2}) p.set(x, 3, -1, "lantern[hanging=true]"); Txt.wall(p, 0, 3, 1, "south", "pale_oak", "black", true, "", "池畔吧"); Meta.add("shop", "池畔吧", -161.5, Y + 1, 145.5, 90, "铜顶敞棚下的泳池吧台");
    }
    /** 凉棚：白木立柱、纱帘与日光榻。 */
    static void cabana(Pen w) {
        int x1 = -140, x2 = -136, z1 = 145, z2 = 149; for (int x : new int[]{x1, x2}) for (int z : new int[]{z1, z2}) { w.fill(x, Y + 1, z, x, Y + 3, z, "stripped_pale_oak_wood"); } w.ring(x1, Y + 4, z1, x2, z2, "stripped_pale_oak_wood"); w.fill(x1 + 1, Y + 4, z1 + 1, x2 - 1, Y + 4, z2 - 1, "white_wool"); w.ring(x1 - 1, Y + 4, z1 - 1, x2 + 1, z2 + 1, "white_wool_slab[type=top]"); w.fill(x1 + 1, Y + 5, z1 + 1, x2 - 1, Y + 5, z2 - 1, "cyan_wool_slab[type=bottom]");
        for (int z : new int[]{z1, z2}) for (int x : new int[]{x1 + 1, x2 - 1}) w.fill(x, Y + 1, z, x, Y + 3, z, "white_stained_glass_pane"); for (int z = z1 + 1; z < z2; z++) { w.set(x2 - 1, Y + 1, z, "white_wool_stairs[facing=east]"); w.set(x2 - 2, Y + 1, z, "white_wool_slab[type=bottom]"); } w.set(x1 + 2, Y + 3, z1 + 2, "lantern[hanging=true]");
    }
}
