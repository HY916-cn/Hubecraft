package mod;

import lobby.*;

/** 园路：沿曲线铺设、以半砖过渡的小径，补足路基、清出净空、修整两侧土坡，临空处加栏杆。 */
final class Trail {
    record Style(String full, String slab, String edge, String edgeSlab, String rail) {}
    static final Style TOWN = new Style("~polished_andesite*4|andesite*3|stone_bricks*3", "~polished_andesite_slab*4|andesite_slab*3|stone_brick_slab*3", "cut_sandstone", "cut_sandstone_slab", "sandstone_wall");
    static final Style WILD = new Style("~packed_mud*4|mud_bricks*3", "mud_brick_slab", "~mossy_cobblestone*2|cobblestone", "~mossy_cobblestone_slab*2|cobblestone_slab", "spruce_fence");

    /** pts 为 {x, z, y}，y 为地面方块顶层高度。 */
    static Spline lay(G g, double w, Style s, double[][] pts) { return lay(g, w, s, new Spline(pts, false)); }
    /** 顺应地形自动定坡：坡度不超过 m，首尾按给定高度钉住。 */
    static Spline graded(G g, double m, double[][] pts) {
        Spline sp = new Spline(pts, false); int n = sp.n; double[] h = new double[n]; for (int k = 0; k < n; k++) h[k] = g.hi((int) Math.floor(sp.x[k]), (int) Math.floor(sp.z[k])); h[0] = pts[0][2]; h[n - 1] = pts[pts.length - 1][2]; double[] y = new double[n];
        for (int k = 0; k < n; k++) { double lo = -1e9, hi = 1e9; for (int j = 0; j < n; j++) { double e = m * Math.abs(sp.s[j] - sp.s[k]); lo = Math.max(lo, h[j] - e); hi = Math.min(hi, h[j] + e); } double v = (lo + hi) / 2; for (int j : new int[]{0, n - 1}) { double e = m * Math.abs(sp.s[j] - sp.s[k]); v = G.clamp(v, h[j] - e, h[j] + e); } y[k] = v; } System.arraycopy(y, 0, sp.y, 0, n); return sp;
    }
    static Spline lay(G g, double w, Style s, Spline sp) { Spline.Field f = sp.field(w / 2 + 4); int X1 = (int) sp.x[0], X2 = X1, Z1 = (int) sp.z[0], Z2 = Z1; for (int k = 0; k < sp.n; k++) { X1 = Math.min(X1, (int) sp.x[k]); X2 = Math.max(X2, (int) sp.x[k]); Z1 = Math.min(Z1, (int) sp.z[k]); Z2 = Math.max(Z2, (int) sp.z[k]); }
        X1 -= 8; X2 += 8; Z1 -= 8; Z2 += 8; double hw = w / 2;
        for (int x = X1; x <= X2; x++) for (int z = Z1; z <= Z2; z++) { int c = G.col(x, z); if (f.i[c] < 0) continue; double d = f.dist[c], h = Math.round(sp.y[f.i[c]] * 2) / 2.0; int o = g.occ(x, z); if ((o & (G.ROAD | G.RAIL | G.BUILD | G.PLAZA)) != 0 && !(d <= hw && (o & G.PLAZA) != 0)) { if (d <= hw + .6) open(g, x, z); continue; } int fy = (int) Math.floor(h); boolean half = h - fy > .25;
            if (d <= hw) { boolean e = d > hw - 1; for (int y = fy - 1; y > fy - 14 && (g.air(x, y, z) || soft(g, x, y, z)); y--) g.set(x, y, z, "stone_bricks*4|andesite|tuff_bricks"); g.set(x, fy - 1, z, "stone"); g.set(x, fy, z, e ? s.edge : s.full); if (half) g.set(x, fy + 1, z, e ? s.edgeSlab : s.slab); for (int y = fy + (half ? 2 : 1); y <= fy + 5; y++) if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); for (int y = fy + 6, top = g.top(x, z); y <= top; y++) if (soft(g, x, y, z) || G.name(g.get(x, y, z)).matches("(grass|moss)_block|podzol|.*dirt|stone|andesite|tuff|gravel|(mossy_)?cobblestone|.*azalea")) g.set(x, y, z, G.AIR); g.h[c] = (float) h; g.mark(x, z, G.ROAD); }
            else if ((o & (G.WATER | G.KEEP | G.PAD)) == 0) { double q = d - hw; int hy = g.hi(x, z), hi = (int) Math.floor(h + q * 1.4), lo = (int) Math.floor(h - .2 - q * 1.5); if (hy > hi) { for (int y = hi + 1; y <= Math.max(hy, g.top(x, z)); y++) g.set(x, y, z, G.AIR); g.set(x, hi, z, "~grass_block*3|moss_block"); g.h[c] = hi; } else if (hy < lo && lo - hy < 9 && q < 3) { for (int y = hy; y < lo; y++) g.set(x, y, z, "dirt*3|coarse_dirt"); g.set(x, lo, z, "~grass_block*3|moss_block"); g.h[c] = lo; } } }
        // 临空栏杆
        for (int x = X1; x <= X2; x++) for (int z = Z1; z <= Z2; z++) { int c = G.col(x, z); if (f.i[c] < 0) continue; double d = f.dist[c]; if (d <= hw || d > hw + 1.05 || (g.occ(x, z) & (G.ROAD | G.RAIL | G.BUILD | G.PLAZA)) != 0) continue; double h = Math.round(sp.y[f.i[c]] * 2) / 2.0; int hy = g.hi(x, z); if (h - hy >= 2) { int fy = (int) Math.floor(h); for (int y = hy + 1; y <= fy; y++) g.set(x, y, z, "~stone_bricks*4|andesite|mossy_stone_bricks"); g.set(x, fy + 1, z, s.rail); g.h[c] = fy; g.mark(x, z, G.KEEP); } }
        return sp;
    }
    /** 小径接入道路处，撤去路缘上的栏杆。 */
    static void open(G g, int x, int z) { if ((g.occ(x, z) & G.ROAD) == 0) return; int y = (int) Math.ceil(g.h(x, z) - .01); for (int k = 1; k <= 3; k++) { String n = G.name(g.get(x, y + k, z)); if (n.endsWith("_fence") || n.endsWith("_wall") || n.equals("lantern") || n.equals("cut_sandstone") || n.equals("smooth_sandstone_slab")) g.set(x, y + k, z, G.AIR); } }
    static boolean soft(G g, int x, int y, int z) { String n = G.name(g.get(x, y, z)); return n.endsWith("leaves") || n.endsWith("grass") || n.contains("fern") || n.equals("water") || n.contains("flower") || n.contains("tulip") || n.endsWith("litter") || n.endsWith("carpet") || n.endsWith("petals"); }
    /** 沿线两侧交替布置路灯。 */
    static void lamps(G g, Spline sp, double off, double gap, int style) { Pen w = new Pen(g, 0, 0, 0); int n = 0; for (double s = gap / 2; s < sp.length; s += gap) { int k = Math.min(sp.n - 1, (int) (s * 2)); int sd = n++ % 2 == 0 ? 1 : -1; for (int t = 0; t < 2; t++, sd = -sd) { int x = (int) Math.floor(sp.x[k] - sp.dz[k] * off * sd), z = (int) Math.floor(sp.z[k] + sp.dx[k] * off * sd), y = g.hi(x, z); if ((g.occ(x, z) & (G.ROAD | G.RAIL | G.BUILD | G.WATER | G.BRIDGE)) != 0 || Math.abs(y - sp.y[k]) > 2 || !g.air(x, y + 2, z)) continue; Kit.lamp(w, x, y + 1, z, style); g.mark(x, z, G.KEEP); break; } } }
}
