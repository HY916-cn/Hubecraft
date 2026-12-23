package lobby;

import java.util.*;

/** 沿街地块自动排布（仅规划阶段使用，确定后写入 Plan.PLOTS）。 */
final class Plots {
    record P(String street, int x, int z, String face, int w, int d, double y) {}
    static int[][] corners(P p) { int hw = p.w / 2; int[][] r = new int[4][]; int i = 0; for (int[] q : new int[][]{{-hw, 0}, {p.w - 1 - hw, 0}, {-hw, -(p.d - 1)}, {p.w - 1 - hw, -(p.d - 1)}}) { int x = q[0], z = q[1]; int rr = Pen.rot(p.face); int[] o = switch (rr) { case 0 -> new int[]{x, z}; case 1 -> new int[]{-z, x}; case 2 -> new int[]{-x, -z}; default -> new int[]{z, -x}; }; r[i++] = new int[]{p.x + o[0], p.z + o[1]}; } return r; }
    static int[] rect(P p) { int[][] c = corners(p); int x0 = 999, x1 = -999, z0 = 999, z1 = -999; for (int[] q : c) { x0 = Math.min(x0, q[0]); x1 = Math.max(x1, q[0]); z0 = Math.min(z0, q[1]); z1 = Math.max(z1, q[1]); } return new int[]{x0, z0, x1, z1}; }
    static boolean clash(P a, P b, int gap) { int[] p = rect(a), q = rect(b); return p[0] - gap <= q[2] && q[0] - gap <= p[2] && p[1] - gap <= q[3] && q[1] - gap <= p[3]; }
    static List<P> pack(Terrain t, String road, int side, double s0, double s1, int[] ws, int[] ds, List<P> all, int seed) {
        Plan.Road r = Arrays.stream(Plan.ROADS).filter(q -> q.id.equals(road)).findFirst().get(); Spline sp = r.sp; List<P> out = new ArrayList<>(); int wi = seed; double s = s0;
        while (s < s1) { boolean ok = false; int w = ws[Math.floorMod(wi, ws.length)], d = ds[Math.floorMod(wi * 3 + 1, ds.length)]; int k = (int) Math.min(sp.n - 1, (s + w / 2.0) * 2); double nx = -sp.dz[k] * side, nz = sp.dx[k] * side; // side=1 右侧
            String face = Math.abs(nx) > Math.abs(nz) ? (nx > 0 ? "west" : "east") : (nz > 0 ? "north" : "south");
            for (double off = r.w / 2 + 2; off < r.w / 2 + 9 && !ok; off += .5) { P p = new P(road, (int) Math.round(sp.x[k] + nx * off), (int) Math.round(sp.z[k] + nz * off), face, w, d, Math.round(sp.y[k])); int[] q = rect(p); boolean bad = false;
                for (int x = q[0] - 1; x <= q[2] + 1 && !bad; x++) for (int z = q[1] - 1; z <= q[3] + 1 && !bad; z++) { int c = G.col(x, z); if (t.coast[c] < 3 || (t.g.occ[c] & (G.ROAD | G.RAIL | G.WATER | G.BRIDGE | G.TUNNEL)) != 0) bad = true; if (t.railF.dist[c] < 5) bad = true; for (Plan.Pad pd : Plan.PADS) if (!pd.id().startsWith("axis") && pd.dist(x, z) < 1) bad = true; } if (bad) continue;
                for (P o : all) if (clash(p, o, 1)) { bad = true; break; } if (!bad) { all.add(p); out.add(p); ok = true; } }
            s += ok ? w * .92 : 1.5; if (ok) wi++; } return out;
    }
    static List<P> town(Terrain t) { List<P> all = new ArrayList<>(); int[] w = {11, 9, 13, 9, 11, 10}, d = {11, 12, 10, 13};
        pack(t, "market", -1, 8, 118, w, d, all, 0); pack(t, "market", 1, 10, 100, w, d, all, 2); pack(t, "upper", 1, 24, 140, w, d, all, 1); pack(t, "upper", -1, 10, 130, w, d, all, 4); return all; }
}
