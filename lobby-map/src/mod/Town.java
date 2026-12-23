package mod;

import lobby.*;

/** 小镇街区民居；店铺等有名称的建筑由各自模块建造。 */
public final class Town {
    static final House.Style[] ST = {House.WHITE, House.PEACH, House.CREAM, House.ROSE, House.WHITE, House.RUSSET, House.CREAM, House.OCHRE, House.LILAC, House.STONE};
    public static void build(G g, Terrain t) {
        int i = 0; for (Plan.Plot q : Plan.PLOTS) { i++; if (!q.use().equals("民居")) continue; int h = Math.floorMod(q.id().hashCode() * 31 + q.x() * 7 + q.z(), 1000);
            House.Style s = ST[i % ST.length]; int floors = q.w() * q.d() > 125 ? 3 : 2; int roof = new int[]{0, 2, 1, 3, 4, 0, 1, 2}[(h / 7) % 8]; new House(g, q, s, floors, false).body().homeFront().windows().roof(roof);
            int[] r = q.rect(); for (int x = r[0]; x <= r[2]; x++) for (int z = r[1]; z <= r[3]; z++) { int c = G.col(x, z); if ((g.occ[c] & G.ROAD) != 0) { g.occ[c] &= ~G.ROAD; g.h[c] = q.y(); } } // 室内不计入路面
            step(g, q); }
    }
    /** 门前落脚处：路面高出门槛半格时压平到门槛，三格以内的窄条整段压平，门檐下挂灯的留两格深；低一整格时垫一级半砖。 */
    static void step(G g, Plan.Plot q) {
        Pen p = Pen.site(g, q.x(), q.y(), q.z(), q.face()); int hw = q.w() / 2; for (int d = -hw; d < q.w() - hw; d++) if (G.name(p.get(d, 1, 0)).endsWith("_door")) {
            for (int x = d - 1; x <= d + 1; x++) { int n = 0; while (n < 4 && high(g, p, q, x, n + 1)) n++; if (n > 3) n = G.name(p.get(d, 4, 1)).endsWith("_stairs") ? 2 : 1; for (int z = 1; z <= n; z++) flat(g, p, q, x, z);
                int c = G.col(p.wx(x, 1), p.wz(x, 1)); if ((g.occ[c] & G.ROAD) != 0 && g.h[c] == q.y() - 1) { p.set(x, 0, 1, "polished_andesite_slab"); g.h[c] = q.y() - .5f; } }
            for (int x : new int[]{d - 2, d + 2}) if (high(g, p, q, x, 1) && !high(g, p, q, x - 1, 1) && !high(g, p, q, x + 1, 1) && !high(g, p, q, x, 2)) flat(g, p, q, x, 1); }
    }
    static boolean high(G g, Pen p, Plan.Plot q, int x, int z) { int c = G.col(p.wx(x, z), p.wz(x, z)); return (g.occ[c] & G.ROAD) != 0 && g.h[c] == q.y() + .5f && G.name(p.get(x, 1, z)).endsWith("_slab"); }
    static void flat(G g, Pen p, Plan.Plot q, int x, int z) { p.set(x, 1, z, "air"); g.h[G.col(p.wx(x, z), p.wz(x, z))] = q.y(); }
}
