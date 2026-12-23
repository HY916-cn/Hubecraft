package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
import java.util.stream.IntStream;

/** 地形：控制点高度场 → 山体/丘陵噪声 → 水力侵蚀 → 海岸与岛屿 → 场地、河道、道路、铁路整形 → 写入方块。 */
public final class Terrain {
    static final int N = G.SX * G.SZ;
    public final G g;
    /** 距海岸线距离，内正外负。 */
    public float[] coast;
    /** 沙滩程度、自然程度（城区为 0）。 */
    public final float[] sand = new float[N], wild = new float[N];
    /** 0 自然 1 城区 2 沙滩 3 海 4 山地 5 岛屿。 */
    public final byte[] region = new byte[N];
    /** 河溪水面高度，0 表示该列没有河水。 */
    public final short[] water = new short[N];
    public Spline.Field railF, riverF; public final Spline.Field[] roadF = new Spline.Field[Plan.ROADS.length];
    /** 道路采样点是否架桥。 */
    public final boolean[][] span = new boolean[Plan.ROADS.length][];
    /** 铁路逐采样点形式：0 地面 1 高架 2 隧道 3 路堑。 */
    public byte[] railKind;
    /** 沿街铺装：道路序号+1。 */
    public final byte[] walk = new byte[N];

    public Terrain(G g) { this.g = g; }

    interface Cell { void at(int x, int z, int c); }
    static void each(Cell f) { IntStream.range(0, G.SZ).parallel().forEach(j -> { for (int i = 0; i < G.SX; i++) f.at(i + G.X0, j + G.Z0, j * G.SX + i); }); }
    static double lerp(double t, double a, double b) { return a + (b - a) * t; }

    // ---------- 控制点插值 ----------
    static double[] tps; static float[] grid; static final int GS = 4, GW = G.SX / GS + 4;
    static double U(double x, double z) { double r = x * x + z * z; return r < 1e-9 ? 0 : .5 * r * Math.log(r); }
    static void bake() {
        double[][] p = Plan.HGT; int n = p.length, m = n + 3; double[][] a = new double[m][m + 1];
        for (int i = 0; i < n; i++) { for (int j = 0; j < n; j++) a[i][j] = U(p[i][0] - p[j][0], p[i][1] - p[j][1]); a[i][i] += 60; a[i][n] = 1; a[i][n + 1] = p[i][0]; a[i][n + 2] = p[i][1]; a[i][m] = p[i][2]; a[n][i] = 1; a[n + 1][i] = p[i][0]; a[n + 2][i] = p[i][1]; }
        for (int c = 0; c < m; c++) { int b = c; for (int r = c; r < m; r++) if (Math.abs(a[r][c]) > Math.abs(a[b][c])) b = r; double[] t = a[c]; a[c] = a[b]; a[b] = t; for (int r = 0; r < m; r++) if (r != c) { double f = a[r][c] / a[c][c]; if (f != 0) for (int k = c; k <= m; k++) a[r][k] -= f * a[c][k]; } }
        tps = new double[m]; for (int i = 0; i < m; i++) tps[i] = a[i][m] / a[i][i];
        grid = new float[GW * GW]; IntStream.range(0, GW).parallel().forEach(j -> { for (int i = 0; i < GW; i++) { double x = G.X0 + (i - 1) * GS, z = G.Z0 + (j - 1) * GS, s = tps[n] + tps[n + 1] * x + tps[n + 2] * z; for (int q = 0; q < n; q++) s += tps[q] * U(x - p[q][0], z - p[q][1]); grid[j * GW + i] = (float) s; } });
    }
    static double cub(int a, double t) { return switch (a) { case -1 -> t * (-.5 + t * (1 - .5 * t)); case 0 -> 1 + t * t * (-2.5 + 1.5 * t); case 1 -> t * (.5 + t * (2 - 1.5 * t)); default -> t * t * (-.5 + .5 * t); }; }
    static double base(double x, double z) {
        double u = (x - G.X0) / GS + 1, w = (z - G.Z0) / GS + 1; int i = Math.max(1, Math.min(GW - 3, (int) Math.floor(u))), j = Math.max(1, Math.min(GW - 3, (int) Math.floor(w))); u -= i; w -= j; double r = 0;
        for (int b = -1; b <= 2; b++) { double q = 0; for (int a = -1; a <= 2; a++) q += grid[(j + b) * GW + i + a] * cub(a, u); r += q * cub(b, w); } return r;
    }

    // ---------- 分区 ----------
    static double urban(double x, double z) { double a = G.smooth(-66, -52, x) * (1 - G.smooth(146, 162, x)) * G.smooth(-124, -108, z); if (z < -40) a *= 1 - G.smooth(128, 142, x); return a; }
    /** 沙滩与港湾一带岸线平顺，其余岸线曲折。 */
    static double calm(double x, double z) {
        double a = G.smooth(-190, -160, x) * (1 - G.smooth(146, 178, x)) * G.smooth(92, 110, z);
        for (Plan.Pad p : Plan.PADS) if (p.id().equals("light") || p.id().equals("landing")) a = Math.max(a, .8 * (1 - G.smooth(2, 26, p.dist(x, z)))); return a;
    }
    static double beach(double x, double z) { double w = 26 * G.fbm(x * .035, z * .035, 3, 34); return G.smooth(108, 121, z) * G.smooth(-156, -128, x + w) * (1 - G.smooth(44, 104, x + w)); }

    // ---------- 海岸 ----------
    static BitSet mask;
    static void fillMask() {
        mask = new BitSet(N); Spline c = Plan.coast();
        for (int zi = 0; zi < G.SZ; zi++) { double z = zi + G.Z0 + .5; double[] xs = new double[24]; int n = 0; for (int i = 0; i < c.n; i++) { int j = (i + 1) % c.n; if ((c.z[i] > z) != (c.z[j] > z)) xs[n++] = c.x[i] + (c.x[j] - c.x[i]) * (z - c.z[i]) / (c.z[j] - c.z[i]); } Arrays.sort(xs, 0, n); for (int k = 0; k + 1 < n; k += 2) mask.set(zi * G.SX + (int) Math.ceil(xs[k] - .5) - G.X0, zi * G.SX + (int) Math.ceil(xs[k + 1] - .5) - G.X0); }
    }
    void coastline() {
        fillMask(); boolean[] in = new boolean[N];
        each((x, z, c) -> { double a = 1 - .93 * calm(x, z); double wx = (G.fbm(x * .015, z * .015, 3, 81) * 44 + G.noise(x * .08, z * .08, 83) * 5) * a, wz = (G.fbm(x * .015, z * .015, 3, 82) * 44 + G.noise(x * .08, z * .08, 84) * 5) * a; int px = (int) Math.floor(x + .5 + wx), pz = (int) Math.floor(z + .5 + wz); in[c] = G.in(px, pz) && mask.get(G.col(px, pz)); });
        float[] a = distance(in, true), b = distance(in, false); coast = new float[N]; for (int c = 0; c < N; c++) coast[c] = in[c] ? a[c] - .5f : .5f - b[c];
    }
    /** 精确欧氏距离变换：值为 v 的格子到最近异值格子的距离。 */
    static float[] distance(boolean[] m, boolean v) {
        int W = G.SX, H = G.SZ; float[] f = new float[N]; for (int c = 0; c < N; c++) f[c] = m[c] == v ? 1e9f : 0;
        IntStream.range(0, W).parallel().forEach(x -> { float[] a = new float[H]; for (int z = 0; z < H; z++) a[z] = f[z * W + x]; a = edt1(a); for (int z = 0; z < H; z++) f[z * W + x] = a[z]; });
        IntStream.range(0, H).parallel().forEach(z -> { float[] a = edt1(Arrays.copyOfRange(f, z * W, z * W + W)); for (int x = 0; x < W; x++) f[z * W + x] = (float) Math.sqrt(a[x]); }); return f;
    }
    static float[] edt1(float[] f) {
        int n = f.length, k = 0; int[] v = new int[n]; double[] z = new double[n + 1]; float[] d = new float[n]; z[0] = -1e18; z[1] = 1e18;
        for (int q = 1; q < n; q++) { double s; while (true) { s = ((f[q] + (double) q * q) - (f[v[k]] + (double) v[k] * v[k])) / (2.0 * q - 2.0 * v[k]); if (s <= z[k] && k > 0) k--; else break; } if (s <= z[k]) { v[k] = q; z[k + 1] = 1e18; continue; } k++; v[k] = q; z[k] = s; z[k + 1] = 1e18; }
        k = 0; for (int q = 0; q < n; q++) { while (z[k + 1] < q) k++; d[q] = (float) Math.min(1e9, (q - v[k]) * (double) (q - v[k]) + f[v[k]]); } return d;
    }

    // ---------- 陆地与海底 ----------
    /** 城区台地：在标高阶梯间以陡坎过渡。 */
    static double terrace(double h) { double[] L = Plan.LEVELS; if (h <= L[0]) return h; for (int i = 0; i < L.length - 1; i++) if (h < L[i + 1]) return L[i] + (L[i + 1] - L[i]) * G.smooth(.95, 1, (h - L[i]) / (L[i + 1] - L[i])); return h; }
    static double ridge(double x, double z) { double s = 0, a = 1, n = 0, prev = 1, f = .0125; for (int i = 0; i < 6; i++) { double r = 1 - Math.min(1, Math.abs(G.noise(x * f, z * f, 210 + i)) * 1.9); s += Math.pow(r, 1.35) * a * prev; n += a; prev = .3 + .7 * r; a *= .56; f *= 2.05; } return s / n; }
    static double land(double x, double z, double nat) {
        if (nat <= 0) return terrace(base(x + .5, z + .5));
        double b = base(x + .5 + G.fbm(x * .02, z * .02, 2, 91) * 26 * nat, z + .5 + G.fbm(x * .02, z * .02, 2, 92) * 26 * nat);
        double h = b + G.fbm(x * .013, z * .013, 4, 11) * 15 + G.fbm(x * .05, z * .05, 3, 12) * 4;
        double m = G.smooth(98, 138, b); if (m > 0) { double qx = x + G.fbm(x * .012, z * .012, 2, 71) * 34, qz = z + G.fbm(x * .012, z * .012, 2, 72) * 34; h += m * (ridge(qx, qz) - .47) * 58; }
        // 断崖：层位随位置漂移，只在局部出现
        double cl = G.smooth(.0, .28, G.noise(x * .014, z * .014, 14)) * .85, S = 11 + 4 * G.noise(x * .006, z * .006, 16), off = G.fbm(x * .017, z * .017, 3, 15) * 26, u = (h + off) / S, fl = Math.floor(u), t = u - fl;
        h = lerp(cl, h, (fl + .3 * t + .7 * G.smooth(.6, .82, t)) * S - off);
        if (h > 160) h = 160 + 36 * Math.tanh((h - 160) / 44); return nat >= 1 ? h : lerp(nat, terrace(base(x + .5, z + .5)), h);
    }
    /** 岸边高度上限：岩岸陡峭，小湾平缓，主沙滩缓坡。 */
    double shore(int x, int z, double d, double by) {
        double cove = G.smooth(.1, .38, G.noise(x * .017, z * .017, 32)), cliff = 61.2 + d * (1.5 + 1.2 * G.noise(x * .04, z * .04, 37)) + G.fbm(x * .12, z * .12, 2, 33) * 4, bay = 61.8 + d * .34 + Math.max(0, d - 9) * .9 + G.noise(x * .09, z * .09, 36) * .8, flat = 62.15 + d * .145 + G.fbm(x * .05, z * .05, 2, 31) * 1.1 + (d > 30 ? (d - 30) * .5 : 0);
        return lerp(by, lerp(cove, cliff, bay), flat);
    }
    double sea(int x, int z, double d) {
        double shelf = G.smooth(-210, -110, x) * (1 - G.smooth(40, 130, x)) * G.smooth(60, 130, z), deep = 46 + G.fbm(x * .018, z * .018, 3, 41) * 7;
        double gentle = 61.6 - d * .055 - Math.max(0, d - 45) * .13, steep = 61.2 - d * .5 + G.fbm(x * .07, z * .07, 2, 42) * 3.4; double v = Math.max(lerp(shelf, steep, gentle), deep + (d < 24 ? (24 - d) * .12 : 0));
        // 近岸礁石
        double rk = G.noise(x * .115, z * .115, 45) + .35 * G.noise(x * .3, z * .3, 46); if (shelf < .4 && d > 2 && d < 26) v = Math.max(v, 58 + (rk - .42 - d * .006) * 30 * (1 - shelf / .4));
        for (Plan.Isle i : Plan.ISLES) { double R = Math.max(i.rx(), i.rz()); v = Math.max(v, isle(i, x, z) - 24 * G.smooth(R * 1.7 + 6, R * 2.4 + 13, Math.hypot(x + .5 - i.x(), z + .5 - i.z()))); }
        double edge = Math.min(Math.min(x - G.X0, G.X1 - x), Math.min(z - G.Z0, G.Z1 - z)); return edge < 40 ? lerp(G.smooth(2, 40, edge), 46, v) : v;
    }
    static double isle(Plan.Isle i, double x, double z) {
        double dx = x + .5 - i.x(), dz = z + .5 - i.z(), R = Math.max(i.rx(), i.rz()); if (Math.abs(dx) > R * 2.4 + 14 || Math.abs(dz) > R * 2.4 + 14) return -99;
        double a = Math.toRadians(i.rot()), u = (dx * Math.cos(a) + dz * Math.sin(a)) / i.rx(), w = (-dx * Math.sin(a) + dz * Math.cos(a)) / i.rz(), q = Math.sqrt(u * u + w * w); int sd = (int) (i.x() * 7 + i.z() * 13); double fr = 2.4 / R;
        q += G.fbm(x * fr, z * fr, 3, 300 + (sd & 63)) * .75; double e = (1 - q) * Math.min(i.rx(), i.rz()); // e: 距岛岸的近似距离
        switch (i.kind()) {
            case "hill": { if (e < 0) return 61.4 + e * .2 - e * e * .0052; double side = .5 + .5 * Math.sin(Math.atan2(dz, dx) + sd), k = G.smooth(0, .75, 1 - q), h = 62 + i.h() * k + G.fbm(x * .07, z * .07, 3, 47) * 7 * k; double cl = 61.4 + e * lerp(side, .42, 2.6) + G.noise(x * .15, z * .15, 48) * 1.6; return Math.min(h, cl); }
            case "stack": { if (e < 0) return 60.5 + e * 1.4 - e * e * .05; double top = 62 + i.h() + G.noise(x * .2, z * .2, 49) * 3 - Math.max(0, q - .35) * 5; return Math.min(top, 61.5 + e * (5 + 3 * G.noise(x * .25, z * .25, 50))); }
            case "bar": return e < 0 ? 61.6 + e * .08 - e * e * .0085 : Math.min(62 + i.h(), 61.9 + e * .3 + G.noise(x * .12, z * .12, 51) * .5);
            case "atoll": { double ring = 1 - Math.abs(q - .74) / .2, gap = G.smooth(.45, .75, Math.cos(Math.atan2(w, u) - 1.2)); if (q > 1.05) { double o = (q - 1.05) * R; return 61.4 - o * .08 - o * o * .0085; } if (ring > 0) return 61.5 + (i.h() + 1.2 * G.noise(x * .1, z * .1, 53)) * Math.min(1, ring * 1.8) * (1 - gap) - gap * 1.6; return 60.6 - G.smooth(.55, .1, q) * 2.4; }
            default: { double n = G.noise(x * .17, z * .17, 54) + .4 * G.noise(x * .41, z * .41, 55); return e < 0 ? 59 + e * .5 : 57.5 + Math.min(1, e / 4) * (n + .12) * (9 + i.h() * 2); }
        }
    }

    /** 液滴水力侵蚀，生成沟壑、冲积扇与山脊。k 为各格可侵蚀程度。 */
    static void erode(float[] h, float[] k, int drops) {
        int W = G.SX, H = G.SZ; float SC = 1 / 48f; float[] a = new float[N]; for (int c = 0; c < N; c++) a[c] = h[c] * SC; SplittableRandom r = new SplittableRandom(26); int[][] br = new int[21][]; float[] bw = new float[21]; int n = 0; float sum = 0; for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double d = Math.hypot(x, z); if (d > 2.3) continue; br[n] = new int[]{x, z}; bw[n] = (float) (2.6 - d); sum += bw[n++]; }
        for (int i = 0; i < drops; i++) {
            double x = 4 + r.nextDouble() * (W - 9), z = 4 + r.nextDouble() * (H - 9); if (k[(int) z * W + (int) x] < .3f) continue; double vx = 0, vz = 0, sp = 1, wa = 1, sed = 0;
            for (int st = 0; st < 56; st++) {
                int ix = (int) x, iz = (int) z, c = iz * W + ix; double u = x - ix, w = z - iz, u0 = u, w0 = w; float h00 = a[c], h10 = a[c + 1], h01 = a[c + W], h11 = a[c + W + 1]; double gx = (h10 - h00) * (1 - w) + (h11 - h01) * w, gz = (h01 - h00) * (1 - u) + (h11 - h10) * u, hh = h00 * (1 - u) * (1 - w) + h10 * u * (1 - w) + h01 * (1 - u) * w + h11 * u * w;
                vx = vx * .08 - gx * .92; vz = vz * .08 - gz * .92; double l = Math.hypot(vx, vz); if (l < 1e-9) break; vx /= l; vz /= l; x += vx; z += vz; if (x < 4 || z < 4 || x > W - 5 || z > H - 5) break;
                ix = (int) x; iz = (int) z; int c2 = iz * W + ix; u = x - ix; w = z - iz; double nh = a[c2] * (1 - u) * (1 - w) + a[c2 + 1] * u * (1 - w) + a[c2 + W] * (1 - u) * w + a[c2 + W + 1] * u * w, dh = nh - hh, cap = Math.max(-dh, .004) * sp * wa * 5; if (nh < 62 * SC) break;
                if (sed > cap || dh > 0) { double dep = dh > 0 ? Math.min(dh, sed) : (sed - cap) * .25; sed -= dep; dep *= k[c]; a[c] += dep * (1 - u0) * (1 - w0); a[c + 1] += dep * u0 * (1 - w0); a[c + W] += dep * (1 - u0) * w0; a[c + W + 1] += dep * u0 * w0; }
                else { double er = Math.min((cap - sed) * .3, -dh); for (int q = 0; q < n; q++) { int cc = c + br[q][1] * W + br[q][0]; double e = er * bw[q] / sum * k[cc]; a[cc] -= e; sed += e; } }
                sp = Math.sqrt(Math.max(0, sp * sp - dh * 5)); wa *= .985;
            }
        }
        for (int c = 0; c < N; c++) h[c] = a[c] / SC;
    }

    public void shape() {
        Plan.grades(); bake(); Main.log(" bake"); coastline(); Main.log(" coast"); railF = Plan.rail().field(16); riverF = Plan.river().field(46); for (int i = 0; i < roadF.length; i++) roadF[i] = Plan.ROADS[i].sp.field(Plan.ROADS[i].w / 2 + 14);
        Main.log(" fields"); float[] k = new float[N];
        each((x, z, c) -> { double d = coast[c], nat = 1 - urban(x, z), by = beach(x, z); wild[c] = (float) nat; sand[c] = (float) by; g.h[c] = (float) (d > 0 ? land(x, z, nat) : 58); k[c] = d > 0 ? (float) (nat * (1 - by)) : 0; });
        Main.log(" land"); erode(g.h, k, 260000); Main.log(" erode");
        each((x, z, c) -> { double d = coast[c]; g.h[c] = (float) (d > 0 ? Math.min(g.h[c] + G.noise(x * .19, z * .19, 13) * .9 * wild[c], shore(x, z, d, sand[c])) : sea(x, z, -d));
            region[c] = (byte) (d <= 0 ? g.h[c] >= 62.5 ? 5 : 3 : sand[c] > .5 && z > 112 && g.h[c] < 66.6 ? 2 : wild[c] < .5 ? 1 : g.h[c] > 118 ? 4 : 0); });
        Main.log(" shore"); pads(); river(); Main.log(" river"); roads(); plots(); rail(); Main.log(" works");
        for (int c = 0; c < N; c++) { float v = g.h[c]; g.h[c] = (g.occ[c] & G.ROAD) != 0 ? Math.round(v * 2) / 2f : Math.round(v); }
        contain(); drain(); int hi = 0; for (int c = 0; c < N; c++) if (g.h[c] > g.h[hi]) hi = c; Main.log(" 最高点 " + x(hi) + "," + z(hi) + " y=" + g.h[hi]);
    }

    /** 陡坡改为错落的崖面与窄平台，层位随噪声起伏。 */
    void crags() {
        float[] o = g.h.clone();
        each((x, z, c) -> { if (coast[c] < 2 || (g.occ[c] & (G.PAD | G.WATER)) != 0 || wild[c] < .9 || x < G.X0 + 4 || z < G.Z0 + 4 || x > G.X1 - 4 || z > G.Z1 - 4) return; double gx = (o[c + 2] - o[c - 2]) / 4, gz = (o[c + 2 * G.SX] - o[c - 2 * G.SX]) / 4, st = Math.hypot(gx, gz), k = G.smooth(.95, 1.9, st); if (k <= 0) return;
            double S = 8 + 5 * G.noise(x * .021, z * .021, 17), off = G.fbm(x * .055, z * .055, 3, 18) * 15, u = (o[c] + off) / S, fl = Math.floor(u), t = u - fl; double h = (fl + .22 * t + .78 * G.smooth(.32, .6, t)) * S - off + G.noise(x * .31, z * .31, 19) * 1.6; g.h[c] = (float) Math.max(coast[c] < 6 ? 62 : 64, lerp(k * .95, o[c], h)); });
        for (int c = 0; c < N; c++) if ((g.occ[c] & G.WATER) == 0 && riverF.i[c] >= 0 && riverF.dist[c] < 20 && g.h[c] < o[c] && g.h[c] < Plan.river().y[riverF.i[c]]) g.h[c] = o[c];
    }

    // ---------- 场地 ----------
    void pads() {
        for (Plan.Pad p : Plan.PADS) { int m = p.soft() ? 26 : 12; for (int z = (int) (p.z() - p.hd() - m); z <= p.z() + p.hd() + m; z++) for (int x = (int) (p.x() - p.hw() - m); x <= p.x() + p.hw() + m; x++) {
            if (!G.in(x, z)) continue; int c = G.col(x, z); double d = p.dist(x + .5, z + .5);
            if (d <= 0) { if (coast[c] > -1 || p.id().equals("harbor")) { g.h[c] = (float) p.y(); g.occ[c] |= p.soft() ? G.PAD | G.SOFT : G.PAD; } continue; } if ((g.occ[c] & G.PAD) != 0 || coast[c] < 0) continue;
            if (p.soft()) { double t = G.smooth(0, p.feather() * (1 + .5 * G.noise(x * .07, z * .07, 61)), d - .5); if (coast[c] > 5) g.h[c] = (float) lerp(t, p.y(), g.h[c]); }
            else if (d < p.feather() + 6) g.h[c] = (float) G.clamp(g.h[c], p.y() - 1.0 - Math.max(0, d - p.feather()) * 9, p.y() + Math.max(0, d - p.feather() + 1) * 1.1 + 3);
        } }
    }

    // ---------- 河流 ----------
    void river() { channel(Plan.creek(), Plan.creek().field(26), false); channel(Plan.river(), riverF, true); }
    /** 转弯强度，正值向右转。 */
    static double[] bend(Spline r) { double[] b = new double[r.n]; for (int k = 0; k < r.n; k++) { int a = Math.max(0, k - 12), e = Math.min(r.n - 1, k + 12); double s = r.dx[a] * r.dz[e] - r.dz[a] * r.dx[e]; b[k] = G.clamp(s * 1.5, -1, 1); } return b; }
    double half(Spline r, int k, boolean main) {
        if (!main) return 2.6 + .6 * Math.sin(k * .11) + 2.4 * G.smooth(-190, -178, r.z[k]); double s = r.s[k], z = r.z[k]; double w = 6 + 2.6 * G.noise(s * .021, 7.3, 56) + 1.2 * G.noise(s * .07, 1.7, 57); if (z < -138) w = lerp(G.smooth(-138, -156, z), w, 12.5); if (z > 118) w += (z - 118) * .16; return w;
    }
    void channel(Spline r, Spline.Field f, boolean main) {
        double[] bd = bend(r);
        each((x, z, c) -> {
            int k = f.i[c]; if (k < 0 || coast[c] < 0) return; double d = f.dist[c], side = r.side(k, x + .5, z + .5) > 0 ? 1 : -1, b = Math.abs(bd[k]); boolean inner = side * bd[k] > 0;
            int ks = (int) G.clamp(k + G.noise(x * .13, z * .13, 52) * 13, 0, r.n - 1), wl = (int) Math.round(r.y[ks]); double hw = half(r, k, main) + b * (inner ? 1.2 : .8) + G.noise(x * .12, z * .12, 51) * 1.7, e = d - hw; boolean fixed = (g.occ[c] & G.PAD) != 0;
            if (e < 0 && !fixed) { double t = d / hw, dep = main ? (.9 + 2.5 * (1 - t * t)) * (inner ? 1 - .6 * b : 1 + .25 * b) : 1.2; if (r.z[k] < -150 && main) dep = 1.2 + 5 * (1 - t * t); g.h[c] = (float) (wl - Math.max(.8, dep)); g.occ[c] |= G.WATER; water[c] = (short) wl; return; }
            if (fixed) return; double sl = lerp(.5 + .9 * G.noise(x * .028, z * .028, 53), .3, 1.05) * (inner ? 1 - .45 * b : 1 + .3 * b); if (main) sl *= 1 + 4.5 * G.smooth(-156, -172, z + 7 * G.noise(x * .09, z * .09, 59)); else sl = 1.1 + 1.6 * Math.max(0, G.noise(x * .06, z * .06, 58)); e = Math.max(0, e);
            double up = wl + .2 + Math.max(0, e - 1.4) * sl + Math.max(0, e - 9) * .5, lo = e < 2.5 ? wl : wl - (e - 2.5) * .9; g.h[c] = (float) Math.max(Math.min(g.h[c], up), lo);
        });
    }
    /** 水边陆地不低于相邻水面。 */
    void contain() { for (int pass = 0; pass < 2; pass++) for (int c = G.SX + 1; c < N - G.SX - 1; c++) if (water[c] > 0) for (int o : new int[]{1, -1, G.SX, -G.SX}) if (water[c + o] == 0 && coast[c + o] > 0 && (g.occ[c + o] & G.WATER) == 0 && g.h[c + o] < water[c]) if (falls(c, c + o) == false) g.h[c + o] = water[c]; }
    boolean falls(int c, int o) { return false; }
    /** 填平封闭洼地：自海面、河溪、道路与场地向上淹没，自然地面不低于其最低出口，保证处处能走出来。 */
    void drain() {
        it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue[] q = new it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue[512]; for (int i = 0; i < q.length; i++) q[i] = new it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue(); BitSet seen = new BitSet(N);
        for (int c = 0; c < N; c++) if (coast[c] <= 0 || water[c] > 0 || (g.occ[c] & (G.ROAD | G.RAIL | G.PAD | G.BRIDGE)) != 0) { seen.set(c); q[Math.round(Math.max(g.h[c], water[c]) * 2)].enqueue(c); }
        for (int b = 0; b < q.length; b++) while (!q[b].isEmpty()) { int c = q[b].dequeueInt(), i = c % G.SX, j = c / G.SX; for (int k = 0; k < 4; k++) { int x = i + (k == 0 ? 1 : k == 1 ? -1 : 0), z = j + (k == 2 ? 1 : k == 3 ? -1 : 0); if (x < 0 || z < 0 || x >= G.SX || z >= G.SZ) continue; int n = z * G.SX + x; if (seen.get(n)) continue; seen.set(n); if (g.h[n] * 2 < b - 2) g.h[n] = (float) Math.floor(b / 2.0); q[Math.max(b, Math.round(g.h[n] * 2))].enqueue(n); } }
    }

    // ---------- 道路 ----------
    void roads() {
        for (int i = 0; i < roadF.length; i++) { Plan.Road r = Plan.ROADS[i]; Spline sp = r.sp; boolean[] low = new boolean[sp.n], sel = new boolean[sp.n]; List<Integer> wet = new ArrayList<>();
            for (int k = 0; k < sp.n; k++) { int c = G.col((int) Math.floor(sp.x[k]), (int) Math.floor(sp.z[k])); if (water[c] > 0) wet.add(k); low[k] = water[c] > 0 || (g.occ[c] & G.PAD) == 0 && g.h[c] < sp.y[k] - 1.7; }
            for (int k : wet) { for (int q = k; q >= 0 && low[q] && !sel[q]; q--) sel[q] = true; for (int q = k + 1; q < sp.n && low[q] && !sel[q]; q++) sel[q] = true; } span[i] = sel; }
        for (int i = 0; i < roadF.length; i++) { Plan.Road r = Plan.ROADS[i]; Spline.Field f = roadF[i]; boolean[] sel = span[i];
            for (int c = 0; c < N; c++) { if (f.i[c] < 0) continue; double d = f.dist[c], y = r.sp.y[f.i[c]], hw = r.w / 2; boolean wet = (g.occ[c] & G.WATER) != 0, pad = (g.occ[c] & G.PAD) != 0; if (sel[f.i[c]]) { if (d <= hw) g.occ[c] |= G.BRIDGE; continue; }
                if (d <= hw) { if (wet) { g.occ[c] |= G.BRIDGE; continue; } if (pad && Math.abs(g.h[c] - y) < 1.2) y = g.h[c]; if ((g.occ[c] & G.ROAD) != 0) y = (g.h[c] + y) / 2; g.h[c] = (float) y; g.occ[c] |= G.ROAD; }
                else if (!wet && !pad && (g.occ[c] & G.ROAD) == 0) { double e = d - hw, df = Math.abs(g.h[c] - y), F = Math.min(14, 2 + df * 1.5); if (wild[c] > .5) g.h[c] = (float) lerp(G.smooth(0, F, e - .6 + G.noise(x(c) * .15, z(c) * .15, 62)), y, g.h[c]); else g.h[c] = (float) G.clamp(g.h[c], y - .3 - e * .9, y + e * .75 + .3); } } }
    }
    static int x(int c) { return c % G.SX + G.X0; } static int z(int c) { return c / G.SX + G.Z0; }
    void plots() {
        for (Plan.Plot p : Plan.PLOTS) { int ri = 0; for (int i = 0; i < Plan.ROADS.length; i++) if (Plan.ROADS[i].id.equals(p.street())) ri = i; Spline sp = Plan.ROADS[ri].sp; int[] r = p.rect(); Pen q = Pen.site(g, p.x(), p.y(), p.z(), p.face()); int hw = p.w() / 2;
            for (int x = r[0] - 1; x <= r[2] + 1; x++) for (int z = r[1] - 1; z <= r[3] + 1; z++) { int c = G.col(x, z); boolean core = x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]; if ((g.occ[c] & G.ROAD) != 0) continue; g.h[c] = p.y(); g.occ[c] |= core ? G.BUILD | G.PAD : G.PAD; }
            for (int lx = -hw - 1; lx <= p.w() - hw; lx++) for (int lz = 1; lz <= 9; lz++) { int x = q.wx(lx, lz), z = q.wz(lx, lz), c = G.col(x, z); if ((g.occ[c] & G.ROAD) != 0 && walk[c] == 0) break; if ((g.occ[c] & (G.BUILD | G.RAIL | G.WATER)) != 0) break; int k = roadF[ri].i[c]; if (k < 0) k = sp.nearest(x + .5, z + .5); g.h[c] = (float) sp.y[k]; g.occ[c] |= G.ROAD; walk[c] = (byte) (ri + 1); } }
    }

    // ---------- 铁路 ----------
    void rail() {
        Spline r = Plan.rail(); int n = r.n; double[] t = new double[n]; for (int i = 0; i < n; i++) { double s = 0; int q = 0; for (int o = -2; o <= 2; o++) { int c = G.col((int) Math.floor(r.x[i] - r.dz[i] * o), (int) Math.floor(r.z[i] + r.dx[i] * o)); s += (g.occ[c] & G.WATER) != 0 ? 60 : g.h[c]; q++; } t[i] = s / q; }
        double[] a = new double[n]; for (int i = 0; i < n; i++) { double s = 0; for (int o = -10; o <= 10; o++) s += t[Math.floorMod(i + o, n)]; a[i] = s / 21; }
        railKind = new byte[n]; for (int i = 0; i < n; i++) { double df = a[i] - r.y[i]; railKind[i] = (byte) (df > 8.5 ? 2 : df > 2.5 ? 3 : df < -1.8 ? 1 : 0); }
        for (int pass = 0; pass < 3; pass++) for (int i = 0; i < n; i++) { int j = i; while (j - i < n && railKind[j % n] == railKind[i]) j++; if (j - i < 30 && i > 0) { byte k = railKind[(i - 1 + n) % n]; for (int q = i; q < j; q++) railKind[q % n] = k; } i = j - 1; }
        for (int c = 0; c < N; c++) { if (railF.i[c] < 0) continue; double d = railF.dist[c]; int k = railF.i[c], kd = railKind[k]; double y = r.y[k];
            if (d <= 3.6) { g.occ[c] |= kd == 2 ? G.TUNNEL : kd == 1 ? G.BRIDGE | G.RAIL : G.RAIL; if ((kd == 0 || kd == 3) && (g.occ[c] & G.WATER) == 0) g.h[c] = (float) y; }
            else if ((kd == 0 || kd == 3) && (g.occ[c] & (G.WATER | G.ROAD | G.PAD)) == 0 && d < 15) { double e = d - 3.6, df = Math.abs(g.h[c] - y); if (wild[c] > .5) g.h[c] = (float) lerp(G.smooth(0, Math.min(12, 2 + df * 1.2), e - .8 + G.noise(x(c) * .15, z(c) * .15, 63)), y, g.h[c]); else g.h[c] = (float) G.clamp(g.h[c], y - e * .9, y + e * .8 + (kd == 3 ? 1.5 : 0)); } }
    }

    // ---------- 写入方块 ----------
    static final Mix ROCK = Mix.of("~stone*6|andesite*3|tuff*1.6|cobblestone*.8|mossy_cobblestone*.6"), HIGH = Mix.of("~stone*7|andesite*4|tuff"), DIRT = Mix.of("dirt*5|coarse_dirt|rooted_dirt"), LUSH = Mix.of("~moss_block*8|mossy_cobblestone|stone|rooted_dirt*.6"), GRASS = Mix.of("~grass_block*7|moss_block*3"), EDGE = Mix.of("moss_block*7|grass_block*2"), BED = Mix.of("~gravel*6|stone|cobblestone*.6|andesite|sand*.8"), SHORE = Mix.of("~gravel*2|sand*2|coarse_dirt|grass_block*2"), SEABED = Mix.of("~sand*7|gravel|sandstone*.5"), SCREE = Mix.of("~gravel*2|cobblestone|stone|andesite|grass_block");
    static final BlockState STONE = G.b("stone"), WATER = G.b("water"), SAND = G.b("sand"), SANDSTONE = G.b("sandstone");

    public void paint() {
        each((x, z, c) -> {
            int hy = g.hi(x, z), rg = region[c]; float low = Math.min(Math.min(g.h(x + 1, z), g.h(x - 1, z)), Math.min(g.h(x, z + 1), g.h(x, z - 1))), high = Math.max(Math.max(g.h(x + 1, z), g.h(x - 1, z)), Math.max(g.h(x, z + 1), g.h(x, z - 1)));
            double sl = hy - low; boolean wet = water[c] > 0, sea = coast[c] <= 0 || !wet && hy < G.SEA; Mix rock = hy > 126 ? HIGH : ROCK; double n = G.noise(x * .06, z * .06, 64);
            // 较大尺度的坡度决定裸岩
            double steep = 0; for (int[] o : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) steep = Math.max(steep, hy - g.h(x + o[0], z + o[1])); steep /= 3;
            boolean bare = sl >= 4 || steep > 1.5 + .5 * n || sl >= 3 && steep > 1.1;
            for (int y = G.Y0; y <= hy; y++) {
                int dep = hy - y; BlockState s;
                if (sea && hy < 63) s = hy >= 59 && shelfRock(x, z, sl) ? rock.at(x, y, z) : dep < 4 ? (sl >= 3 ? rock : SEABED).at(x, y, z) : STONE;
                else if (rg == 2) s = dep < 4 ? SAND : dep < 8 ? SANDSTONE : STONE;
                else if (rg == 5 || !wet && coast[c] < 7 && hy < 66 && !bare) s = bare ? rock.at(x, y, z) : hy < 64 || hy == 64 && n > 0 ? dep < 3 ? SAND : SANDSTONE : dep == 0 ? GRASS.at(x, y, z) : dep < 3 ? LUSH.at(x, y, z) : rock.at(x, y, z);
                else if (wet) s = dep < 2 ? BED.at(x, y, z) : STONE;
                else if (bare) s = dep == 0 && sl < 3 && n > .1 ? GRASS.at(x, y, z) : rock.at(x, y, z);
                else if (dep == 0) s = nearWater(x, z, hy) ? SHORE.at(x, y, z) : hy > 140 && n > -.12 ? rock.at(x, y, z) : high - hy > 5 && n > 0 ? SCREE.at(x, y, z) : (sl >= 1 && rg != 1 ? EDGE : GRASS).at(x, y, z);
                else if (dep < 4) s = (rg == 1 ? DIRT : LUSH).at(x, y, z); else s = y > 60 ? rock.at(x, y, z) : STONE;
                g.v[G.idx(x, y, z)] = (char) G.id(s);
            }
            if (wet) for (int y = hy + 1; y <= water[c]; y++) g.v[G.idx(x, y, z)] = (char) G.id(WATER); else if (sea) for (int y = hy + 1; y <= G.SEA; y++) g.v[G.idx(x, y, z)] = (char) G.id(WATER);
            g.biome[c] = (byte) (sea && rg == 3 ? 0 : wet ? 5 : rg == 2 ? 1 : 4);
        });
        riffles();
    }
    static boolean shelfRock(int x, int z, double sl) { return sl >= 2 || G.fbm(x * .06, z * .06, 3, 65) > .27; }
    boolean nearWater(int x, int z, int hy) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { if (!G.in(x + a, z + b)) continue; int w = water[G.col(x + a, z + b)]; if (w > 0 && hy - w <= 1) return true; } return false; }

    /** 跌水：高低水面相接处写入流动水；急流段散布石块。 */
    void riffles() {
        BlockState edge = G.b("water[level=1]"), fall = G.b("water[level=8]"); int[] D = {1, -1, G.SX, -G.SX};
        for (int c = 0; c < N; c++) { if (water[c] == 0) continue; int x = x(c), z = z(c), up = 0; boolean rapid = false; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { int o = G.col(x + a, z + b); if (water[o] > 0 && water[o] != water[c]) rapid = true; } for (int o : D) up = Math.max(up, water[c + o]);
            if (up > water[c]) { g.set(x, up, z, edge); for (int y = water[c] + 1; y < up; y++) g.set(x, y, z, fall); }
            double r = G.noise(x * .24, z * .24, 66) + .35 * G.noise(x * .6, z * .6, 67) + .08; if (rapid && r > .36 || !rapid && r > .58) { int top = Math.max(water[c], up) - (r > .5 || !rapid ? 0 : 1); for (int y = g.hi(x, z); y <= top; y++) g.set(x, y, z, Mix.of("~stone*2|andesite*2|mossy_cobblestone*2|cobblestone|tuff").at(x, y, z)); if (r > .66 && rapid) g.set(x, top + 1, z, "moss_carpet"); } }
    }
}
