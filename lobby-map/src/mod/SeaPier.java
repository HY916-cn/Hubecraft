package mod;

import lobby.*;

/** 中轴栈桥：桥头广场自滨海大道下三级台阶，木栈桥跨过沙滩伸入海中，连接摩天轮平台。 */
final class SeaPier {
    static final int Y = 65, Z0 = 124, HEAD = 133, Z1 = 192;

    static void build(G g, Terrain t) { Pen w = SeaKit.world(g); head(g, w); deck(g, w); bays(w); }

    /** 桥头广场：面宽 19，东西两侧有台阶通往沙滩。 */
    static void head(G g, Pen w) {
        for (int x = -12; x <= 12; x++) { int a = Math.abs(x); w.set(x, 67, 121, "polished_andesite"); g.h[G.col(x, 121)] = 67; if (a > 9) continue;
            for (int z = 122; z <= HEAD; z++) { w.fill(x, 61, z, x, Y - 1, z, SeaKit.WALL); w.clear(x, Y + 1, z, x, Y + 7, z); boolean edge = a == 9 || z == HEAD; w.set(x, Y, z, edge ? "cut_sandstone" : a == 6 || z == 125 || z == HEAD - 2 ? "polished_andesite" : "~smooth_sandstone*5|cut_sandstone*2|sandstone*.6"); g.h[G.col(x, z)] = Y; w.mark(x, z, G.BUILD); } }
        for (int x = -6; x <= 6; x++) for (int i = 0; i < 2; i++) { w.fill(x, Y, 122 + i, x, 66 - i, 122 + i, "smooth_sandstone"); w.set(x, 67 - i, 122 + i, "smooth_sandstone_stairs[facing=north]"); }
        for (int s : new int[]{-1, 1}) {
            // 阶侧花池与灯塔柱
            w.fill(s * 7, Y, 122, s * 9, 67, 124, "cut_sandstone"); w.set(s * 8, 67, 123, "grass_block"); for (int x = 7; x <= 9; x++) for (int z = 122; z <= 124; z++) if (x != 8 || z != 123) w.set(s * x, 67, z, "smooth_sandstone"); Flora.bush(w.g, s * 8, 67, 123, 1.6, SeaBeach.HEDGE);
            for (int z = 123; z <= 124; z++) { w.fill(s * 10, 62, z, s * 10, 66, z, "cut_sandstone"); w.set(s * 10, 67, z, SeaBeach.HEDGE.at(s * 10, 67, z)); w.mark(s * 10, z, G.BUILD); }
            // 通往沙滩的台阶
            for (int z = 126; z <= 130; z++) { w.set(s * 10, 65, z, "smooth_sandstone_stairs[facing=" + (s < 0 ? "east" : "west") + "]"); w.fill(s * 10, 62, z, s * 10, 64, z, "smooth_sandstone"); w.clear(s * 10, 66, z, s * 12, 69, z); w.set(s * 11, 64, z, "smooth_sandstone_stairs[facing=" + (s < 0 ? "east" : "west") + "]"); w.set(s * 11, 63, z, "smooth_sandstone"); w.mark(s * 10, z, G.BUILD); w.mark(s * 11, z, G.BUILD); }
            for (int z : new int[]{125, 131}) { w.fill(s * 10, 62, z, s * 10, 65, z, "cut_sandstone"); w.set(s * 11, 63, z, "cut_sandstone"); w.set(s * 11, 64, z, "cut_sandstone"); w.set(s * 10, 66, z, "smooth_sandstone_slab"); w.set(s * 11, 65, z, "smooth_sandstone_slab"); w.mark(s * 10, z, G.BUILD); w.mark(s * 11, z, G.BUILD); }
            for (int z : new int[]{125, 131, 132, 133}) w.set(s * 9, 66, z, z == 125 || z == 131 || z == 133 ? "cut_sandstone" : "sandstone_wall"); for (int x = 6; x <= 8; x++) w.set(s * x, 66, HEAD, "sandstone_wall"); w.set(s * 9, 67, 125, "lantern"); w.set(s * 9, 67, 131, "lantern"); w.set(s * 9, 67, HEAD, "smooth_sandstone_slab");
            pylon(w, s * 5, HEAD, s);
        }
        Txt.stand(w, -7, Y + 1, 127, "north", "pale_oak", "black", true, "海湾栈桥", "↑ 摩天轮", "← → 沙滩"); Kit.bench(w, 6, Y + 1, 130, 2, "north", "pale_oak"); Kit.bench(w, -7, Y + 1, 130, 2, "north", "pale_oak");
    }
    /** 桥头灯柱：石英方柱、铜帽与旗帜。 */
    static void pylon(Pen w, int x, int z, int s) { w.fill(x, Y, z, x, Y + 1, z, "chiseled_quartz_block"); w.fill(x, Y + 2, z, x, Y + 5, z, "quartz_pillar"); w.set(x, Y + 6, z, "ochre_froglight"); w.set(x, Y + 7, z, "waxed_oxidized_cut_copper_slab"); w.set(x, Y + 8, z, "waxed_oxidized_lightning_rod"); Txt.banner(w, x, Y + 5, z - 1, "north", "cyan", "gradient_up:light_blue", "stripe_center:white", "border:white"); for (String[] d : new String[][]{{"1", "east"}, {"-1", "west"}}) w.set(x + Integer.parseInt(d[0]), Y + 6, z, "waxed_oxidized_copper_trapdoor[facing=" + d[1] + ",open=true]"); w.set(x, Y + 6, z + 1, "waxed_oxidized_copper_trapdoor[facing=south,open=true]"); w.set(x, Y + 6, z - 1, "waxed_oxidized_copper_trapdoor[facing=north,open=true]"); }

    static boolean gap(int z) { return z >= 142 && z <= 145; }
    static void deck(G g, Pen w) {
        for (int z = HEAD + 1; z <= Z1 + 1; z++) for (int x = -4; x <= 4; x++) {
            if (Math.hypot(x, z - SeaWheel.CZ) < 13.4) continue; int a = Math.abs(x); boolean e = a == 4, tie = (z - HEAD) % 6 == 0; w.set(x, Y, z, e ? "stripped_spruce_wood[axis=z]" : tie ? "stripped_spruce_wood[axis=x]" : "spruce_planks"); w.clear(x, Y + 1, z, x, Y + 5, z); w.set(x, Y - 1, z, a == 3 ? "spruce_wood[axis=z]" : tie ? "spruce_wood[axis=x]" : g.get(x, Y - 1, z).isAir() ? "air" : "sand"); w.mark(x, z, G.BUILD); if (e && !gap(z)) w.set(x, Y + 1, z, "pale_oak_fence"); }
        for (int z = HEAD + 6; z < Z1; z += 6) for (int x : new int[]{-3, 3}) SeaKit.pile(w, x, Y - 2, z, "spruce_wood");
        for (int z = HEAD + 6; z < Z1 - 4; z += 12) if (z != 169) for (int s : new int[]{-1, 1}) lamp(w, s * 4, Y + 1, z, false);
        // 近水处通往沙滩的木阶
        for (int s : new int[]{-1, 1}) { String hi = s < 0 ? "east" : "west"; for (int z = 142; z <= 145; z++) { w.set(s * 5, 65, z, "spruce_stairs[facing=" + hi + "]"); w.set(s * 5, 64, z, "spruce_planks"); w.set(s * 6, 64, z, "spruce_stairs[facing=" + hi + "]"); for (int x = 5; x <= 7; x++) { w.clear(s * x, 66, z, s * x, 69, z); w.mark(s * x, z, G.BUILD); } } for (int z : new int[]{141, 146}) { w.set(s * 4, 66, z, "stripped_pale_oak_wood"); w.set(s * 4, 67, z, "lantern"); } }
    }
    /** 路灯：白木灯柱、对称灯臂。alongX 为灯臂方向。 */
    static void lamp(Pen w, int x, int y, int z, boolean alongX) { w.set(x, y, z, "stripped_pale_oak_wood"); w.fill(x, y + 1, z, x, y + 4, z, "pale_oak_fence"); w.set(x, y + 5, z, "waxed_oxidized_lightning_rod"); for (int s : new int[]{-1, 1}) { int a = alongX ? x + s : x, b = alongX ? z : z + s; w.set(a, y + 4, b, "pale_oak_fence"); w.set(a, y + 3, b, "lantern[hanging=true]"); } }
    /** 栈桥中段两侧外挑的观海台。 */
    static void bays(Pen w) {
        for (int s : new int[]{-1, 1}) { for (int x = 4; x <= 8; x++) for (int z = 163; z <= 175; z++) { int c = Math.min(z - 163, 175 - z); if (x - 4 > c + 1 || x == 4 && (z == 163 || z == 175)) continue; boolean e = x == 8 || x - 4 > c; w.set(s * x, Y, z, e || x == 4 ? "stripped_spruce_wood[axis=z]" : "spruce_planks"); w.set(s * x, Y - 1, z, e ? "spruce_wood[axis=z]" : "spruce_planks"); w.clear(s * x, Y + 1, z, s * x, Y + 5, z); w.mark(s * x, z, G.BUILD); if (e) w.set(s * x, Y + 1, z, "pale_oak_fence"); }
            Kit.bench(w, s * 7, Y + 1, 168, 3, s < 0 ? "west" : "east", "pale_oak"); for (int z : new int[]{165, 173}) { w.set(s * 6, Y + 1, z, "composter[level=8]"); w.set(s * 6, Y + 2, z, "flowering_azalea_leaves"); SeaKit.pile(w, s * 7, Y - 2, z + (z < 169 ? 1 : -1), "spruce_wood"); } for (int z : new int[]{164, 174}) { w.set(s * 4, Y + 1, z - (z < 169 ? 1 : -1), "stripped_pale_oak_wood"); w.set(s * 4, Y + 2, z - (z < 169 ? 1 : -1), "lantern"); } SeaKit.scope(w, s * 7, Y + 1, 171, s < 0 ? "west" : "east"); }
    }
}
