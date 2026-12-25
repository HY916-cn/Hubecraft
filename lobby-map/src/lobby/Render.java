package lobby;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.stream.IntStream;

/** 体素光线追踪预览：太阳阴影 + 天空环境光 + 一次反弹 + 方块光。 */
public final class Render {
    final G g; final Models m; final byte[] light; // 高 4 位天空光，低 4 位方块光
    public int cx0 = G.X0, cy0 = G.Y0, cz0 = G.Z0, cx1 = G.X1 + 1, cy1 = G.Y1 + 1, cz1 = G.Z1 + 1; // 裁剪盒
    public double[] sun = norm(-.55, .80, .52); public float sunI = 1.42f, ambI = .50f, blockI = .8f, expo = .92f; public boolean night = false, outside = true;
    public int ao = 12, ss = 1; final Models.Shape[] sh;

    public Render(G g, Models m) {
        this.g = g; this.m = m; this.sh = new Models.Shape[G.STATES.length];
        boolean[] used = new boolean[sh.length]; for (char c : g.v) used[c] = true;
        IntStream.range(0, sh.length).filter(i -> used[i]).forEach(i -> sh[i] = m.shape(i));
        light = new byte[g.v.length]; lightPass();
    }
    static double[] norm(double x, double y, double z) { double l = Math.sqrt(x * x + y * y + z * z); return new double[]{x / l, y / l, z / l}; }
    public Render sun(double az, double el) { double a = Math.toRadians(az), e = Math.toRadians(el); sun = new double[]{-Math.sin(a) * Math.cos(e), Math.sin(e), Math.cos(a) * Math.cos(e)}; return this; }
    public Render dusk() { sunI = .08f; ambI = .14f; blockI = 1.5f; expo = 1.15f; night = true; return this; }

    int damp(int id) { Models.Shape s = sh[id]; if (s.kind == 0) return 0; if (s.kind == 1) return s.opaque ? 15 : 1; if (s.kind == 3) return 1; return 0; }

    void lightPass() {
        int SX = G.SX, SZ = G.SZ, SY = G.SY, L = SX * SZ; int[] d = new int[sh.length]; for (int i = 0; i < sh.length; i++) if (sh[i] != null) d[i] = damp(i);
        IntStream.range(0, L).parallel().forEach(c -> { int s = 15; for (int y = SY - 1; y >= 0 && s > 0; y--) { int i = y * L + c, k = d[g.v[i]]; if (k >= 15) break; if (k > 0) s = Math.max(0, s - k); light[i] = (byte) (s << 4); } });
        int[] q = new int[1 << 22]; int[] dirs = {1, -1, SX, -SX, L, -L};
        for (int pass = 0; pass < 2; pass++) {
            int shift = pass == 0 ? 4 : 0, head = 0, tail = 0, mask;
            for (int y = 0; y < SY; y++) for (int z = 0; z < SZ; z++) for (int x = 0; x < SX; x++) {
                int i = (y * SZ + z) * SX + x;
                if (pass == 1) { int e = sh[g.v[i]].light; if (e > 0) { light[i] = (byte) (light[i] & 0xf0 | e); if (tail == q.length) q = Arrays.copyOf(q, q.length * 2); q[tail++] = i; } }
                else if ((light[i] >> 4 & 15) > 1) { int v = light[i] >> 4 & 15; boolean edge = false; if (x > 0 && (light[i - 1] >> 4 & 15) < v - 1 || x < SX - 1 && (light[i + 1] >> 4 & 15) < v - 1 || z > 0 && (light[i - SX] >> 4 & 15) < v - 1 || z < SZ - 1 && (light[i + SX] >> 4 & 15) < v - 1) edge = true; if (edge) { if (tail == q.length) q = Arrays.copyOf(q, q.length * 2); q[tail++] = i; } }
            }
            while (head < tail) {
                int i = q[head++], v = light[i] >> shift & 15; if (v <= 1) continue; int x = i % SX, z = (i / SX) % SZ, y = i / L;
                for (int k = 0; k < 6; k++) {
                    if (k == 0 && x == SX - 1 || k == 1 && x == 0 || k == 2 && z == SZ - 1 || k == 3 && z == 0 || k == 4 && y == SY - 1 || k == 5 && y == 0) continue;
                    int j = i + dirs[k], dd = d[g.v[j]]; if (dd >= 15) continue; int nv = v - Math.max(1, dd); if (nv > (light[j] >> shift & 15)) { light[j] = (byte) (light[j] & (shift == 4 ? 0x0f : 0xf0) | nv << shift); if (tail == q.length) { if (head > q.length / 2) { System.arraycopy(q, head, q, 0, tail - head); tail -= head; head = 0; } else q = Arrays.copyOf(q, q.length * 2); } q[tail++] = j; }
                }
            }
        }
    }

    static final class Hit { double t; float nx, ny, nz, r, g, b, a; int x, y, z, kind, id; long seed; }
    static final double EPS = 1e-4;

    boolean water(int id) { return sh[id].kind == 3 || sh[id].wet; }

    /** 返回是否命中。occl=true 时仅判断遮挡（半透明视为通过）。 */
    boolean cast(Hit h, double ox, double oy, double oz, double dx, double dy, double dz, double tmax, boolean occl, boolean inWater, double pix) {
        double ix = 1 / dx, iy = 1 / dy, iz = 1 / dz, t0 = 0, t1 = tmax; int face = -1;
        double a = (cx0 - ox) * ix, b = (cx1 - ox) * ix; if (a > b) { double s = a; a = b; b = s; } if (a > t0) { t0 = a; face = dx > 0 ? 4 : 5; } t1 = Math.min(t1, b);
        a = (cy0 - oy) * iy; b = (cy1 - oy) * iy; if (a > b) { double s = a; a = b; b = s; } if (a > t0) { t0 = a; face = dy > 0 ? 0 : 1; } t1 = Math.min(t1, b);
        a = (cz0 - oz) * iz; b = (cz1 - oz) * iz; if (a > b) { double s = a; a = b; b = s; } if (a > t0) { t0 = a; face = dz > 0 ? 2 : 3; } t1 = Math.min(t1, b);
        if (t0 >= t1) return false;
        double t = t0, px = ox + dx * (t + EPS), py = oy + dy * (t + EPS), pz = oz + dz * (t + EPS);
        int x = (int) Math.floor(px), y = (int) Math.floor(py), z = (int) Math.floor(pz);
        x = Math.max(cx0, Math.min(cx1 - 1, x)); y = Math.max(cy0, Math.min(cy1 - 1, y)); z = Math.max(cz0, Math.min(cz1 - 1, z));
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1; double tdx = Math.abs(ix), tdy = Math.abs(iy), tdz = Math.abs(iz);
        double tx = ((dx > 0 ? x + 1 : x) - ox) * ix, ty = ((dy > 0 ? y + 1 : y) - oy) * iy, tz = ((dz > 0 ? z + 1 : z) - oz) * iz;
        int L = G.SX * G.SZ, i = G.idx(x, y, z); char[] v = g.v;
        while (true) {
            int id = v[i]; double te = Math.min(tx, Math.min(ty, tz));
            if (id != 0) {
                Models.Shape s = sh[id];
                if (!inWater && !occl && (s.kind == 3 || s.wet)) {
                    double top = 1; boolean above = y + 1 <= G.Y1 && y + 1 < cy1 && water(v[i + L]); if (!above) { top = .8875; if (s.kind == 3) { String lv = G.prop(G.STATES[id], "level"); int l = lv == null ? 0 : Integer.parseInt(lv); if (l >= 1 && l <= 7) top = Math.max(.12, (8 - l) / 9.0); } }
                    double ye = oy + dy * t - y; double th = -1; int f = face;
                    if (ye <= top + 1e-6) th = t; else if (dy < 0) { double q = (y + top - oy) * iy; if (q <= te + EPS) { th = q; f = 1; } }
                    if (th >= 0 && f >= 0) { h.t = th; h.kind = 3; h.id = id; h.x = x; h.y = y; h.z = z; h.nx = Models.DN[f][0]; h.ny = Models.DN[f][1]; h.nz = Models.DN[f][2]; return true; }
                }
                if (s.kind == 1) {
                    if (occl && s.opaque) { h.id = id; h.x = x; h.y = y; h.z = z; h.t = t; h.kind = 1; return true; }
                    if (face >= 0) { int[] l = s.cube[face]; double hx = ox + dx * t - x, hy = oy + dy * t - y, hz = oz + dz * t - z; for (int k : l) if (sample(h, s, k, hx, hy, hz, pix < 0 ? -pix : pix * t, occl)) { h.t = t; h.id = id; h.x = x; h.y = y; h.z = z; h.kind = 1; return true; } }
                } else if (s.kind == 2) {
                    double lx = ox - x, ly = oy - y, lz = oz - z, best = Math.min(te + 1e-3, tmax); boolean ok = false; float[] q = s.q;
                    for (int k = 0; k < s.n; k++) {
                        int o = k * Models.F; double dn = q[o + 9] * dx + q[o + 10] * dy + q[o + 11] * dz; if (dn >= -1e-7) continue;
                        double tt = (q[o + 9] * (q[o] - lx) + q[o + 10] * (q[o + 1] - ly) + q[o + 11] * (q[o + 2] - lz)) / dn; if (tt < t - 1e-3 || tt < 1e-5 || tt >= best) continue;
                        double hx = lx + dx * tt, hy = ly + dy * tt, hz = lz + dz * tt; double rx = hx - q[o], ry = hy - q[o + 1], rz = hz - q[o + 2];
                        double u = (rx * q[o + 3] + ry * q[o + 4] + rz * q[o + 5]) * q[o + 18]; if (u < -1e-5 || u > 1.00001) continue; double w = (rx * q[o + 6] + ry * q[o + 7] + rz * q[o + 8]) * q[o + 19]; if (w < -1e-5 || w > 1.00001) continue;
                        if (sample(h, s, k, hx, hy, hz, pix < 0 ? -pix : pix * tt, occl)) { best = tt; ok = true; h.t = tt; }
                    }
                    if (ok) { h.id = id; h.x = x; h.y = y; h.z = z; h.kind = 2; return true; }
                }
            }
            if (te >= t1) return false;
            t = te;
            if (tx <= ty && tx <= tz) { x += sx; if (x < cx0 || x >= cx1) return false; tx += tdx; i += sx; face = sx > 0 ? 4 : 5; }
            else if (ty <= tz) { y += sy; if (y < cy0 || y >= cy1) return false; ty += tdy; i += sy * L; face = sy > 0 ? 0 : 1; }
            else { z += sz; if (z < cz0 || z >= cz1) return false; tz += tdz; i += sz * G.SX; face = sz > 0 ? 2 : 3; }
        }
    }

    boolean sample(Hit h, Models.Shape s, int k, double hx, double hy, double hz, double foot, boolean occl) {
        float[] q = s.q; int o = k * Models.F; double rx = hx - q[o], ry = hy - q[o + 1], rz = hz - q[o + 2];
        double u = (rx * q[o + 3] + ry * q[o + 4] + rz * q[o + 5]) * q[o + 18], w = (rx * q[o + 6] + ry * q[o + 7] + rz * q[o + 8]) * q[o + 19];
        double tu = q[o + 12] + q[o + 14] * u + q[o + 16] * w, tv = q[o + 13] + q[o + 15] * u + q[o + 17] * w; Models.Tex t = m.tex.get(s.tex[k]);
        int px = Math.floorMod((int) Math.floor(tu * t.w), t.w), py = Math.floorMod((int) Math.floor(tv * t.h), t.h); float[] b = t.mip[0]; int j = (py * t.w + px) * 4; float al = b[j + 3];
        if (al < .1f) return false; if (occl) return al > .95f || !t.trans && al >= .5f; if (!t.trans && al < .5f) return false;
        h.r = b[j]; h.g = b[j + 1]; h.b = b[j + 2]; h.a = t.trans ? al : 1;
        double fp = foot * 16; if (fp > 1 && t.levels > 1) { int l = Math.min(t.levels - 1, (int) (Math.log(fp) / Math.log(2) + .5)); if (l > 0) { int mw = Math.max(1, t.w >> l), mh = Math.max(1, t.h >> l); int mj = (Math.min(mh - 1, py >> l) * mw + Math.min(mw - 1, px >> l)) * 4; float[] mb = t.mip[l]; h.r = mb[mj]; h.g = mb[mj + 1]; h.b = mb[mj + 2]; } }
        h.nx = q[o + 9]; h.ny = q[o + 10]; h.nz = q[o + 11]; h.seed = s.tint[k]; return true;
    }

    void sky(double dx, double dy, double dz, float[] c, boolean disc) {
        double u = Math.max(0, dy); double k = Math.pow(1 - u, 3); float hr, hg, hb, zr, zg, zb;
        if (night) { hr = .12f; hg = .13f; hb = .24f; zr = .02f; zg = .03f; zb = .09f; } else { hr = .66f; hg = .80f; hb = .96f; zr = .16f; zg = .36f; zb = .80f; }
        c[0] = (float) (zr + (hr - zr) * k); c[1] = (float) (zg + (hg - zg) * k); c[2] = (float) (zb + (hb - zb) * k);
        if (disc && !night) { if (dy > .015) { double s = 1.6 / (dy + .06); double n = G.fbm(dx * s + 3.1, dz * s + 7.7, 4, 99); double cl = G.smooth(.06, .42, n) * G.smooth(.015, .2, dy) * .75; c[0] += (1.05f - c[0]) * cl; c[1] += (1.06f - c[1]) * cl; c[2] += (1.08f - c[2]) * cl; } }
        else if (disc && dy > 0) { int a = (int) (Math.atan2(dx, dz) * 220), b = (int) (dy * 260); if (G.rnd(a, b, 3, 5) > .9975) { c[0] += .6f; c[1] += .6f; c[2] += .7f; } }
    }

    float lvl(int x, int y, int z, int shift) { if (!G.in(x, y, z)) return shift == 4 ? 15 : 0; return light[G.idx(x, y, z)] >> shift & 15; }
    static float curve(float l) { double f = l / 15.0; return (float) (f * f * .85 + Math.pow(f, 6) * .5); }

    static double frac(double v) { return v - Math.floor(v); }

    /** 计算表面出射辐射。 */
    void shade(Hit h, double hx, double hy, double hz, float[] out, float r, float gg, float b, int aoN, long seed, boolean under) {
        float nx = h.nx, ny = h.ny, nz = h.nz; double px = hx + nx * 2e-3, py = hy + ny * 2e-3, pz = hz + nz * 2e-3; Hit o = new Hit();
        double nd = nx * sun[0] + ny * sun[1] + nz * sun[2]; Models.Shape s = sh[h.id]; boolean plant = h.kind == 2 && Math.abs(ny) < .1 && Math.abs(nx) > .1 && Math.abs(nz) > .1; if (plant) nd = Math.max(nd, .55);
        float sr = 0, sg = 0, sb = 0;
        if (nd > 0 && !cast(o, px, py, pz, sun[0], sun[1], sun[2], 400, true, true, 0)) { float k = (float) nd * sunI; sr = k * (night ? .55f : 1f); sg = k * (night ? .65f : .93f); sb = k * (night ? 1f : .80f); }
        float ar = 0, ag = 0, ab = 0; float[] sk = new float[3]; double rot = frac(Math.sin((seed & 0xffff) * 12.9898 + (seed >> 16 & 0xffff) * 78.233) * 43758.5453);
        // 正交基
        double txx, txy, txz; if (Math.abs(ny) > .9) { txx = 1; txy = 0; txz = 0; } else { txx = 0; txy = 1; txz = 0; } double bx = ny * txz - nz * txy, by = nz * txx - nx * txz, bz = nx * txy - ny * txx; double bl = Math.sqrt(bx * bx + by * by + bz * bz); bx /= bl; by /= bl; bz /= bl; txx = by * nz - bz * ny; txy = bz * nx - bx * nz; txz = bx * ny - by * nx;
        for (int i = 0; i < aoN; i++) {
            double u = (i + .5) / aoN, ph = 2 * Math.PI * frac(i * .61803398875 + rot), rr = Math.sqrt(u), up = Math.sqrt(1 - u), cx = Math.cos(ph) * rr, cy = Math.sin(ph) * rr; double dx = bx * cx + txx * cy + nx * up, dy = by * cx + txy * cy + ny * up, dz = bz * cx + txz * cy + nz * up;
            if (cast(o, px, py, pz, dx, dy, dz, 28, true, true, 0)) { Models.Shape q = sh[o.id]; int ax = (int) Math.floor(px + dx * o.t - dx * .3), ay = (int) Math.floor(py + dy * o.t - dy * .3), az = (int) Math.floor(pz + dz * o.t - dz * .3); float sl = lvl(ax, ay, az, 4) / 15f, bk = curve(lvl(ax, ay, az, 0)) * blockI; float e = sl * sl * .55f * (night ? .1f : 1f); ar += q.ar * (e + bk); ag += q.ag * (e + bk * .8f); ab += q.ab * (e + bk * .55f); if (q.light > 7) { ar += q.ar * .8f; ag += q.ag * .7f; ab += q.ab * .5f; } }
            else { sky(dx, dy, dz, sk, false); float f = dy < 0 ? .35f : 1f; ar += sk[0] * f; ag += sk[1] * f; ab += sk[2] * f; }
        }
        float k = ambI * (night ? 1.6f : .92f) / Math.max(1, aoN); ar *= k; ag *= k; ab *= k;
        // 方块光三线性插值
        double qx = hx + nx * .5 - .5, qy = hy + ny * .5 - .5, qz = hz + nz * .5 - .5; int ix = (int) Math.floor(qx), iy = (int) Math.floor(qy), iz = (int) Math.floor(qz); double fx = qx - ix, fy = qy - iy, fz = qz - iz, tot = 0, wt = 0;
        for (int c = 0; c < 8; c++) { int x = ix + (c & 1), y = iy + (c >> 1 & 1), z = iz + (c >> 2); double w = ((c & 1) == 1 ? fx : 1 - fx) * ((c >> 1 & 1) == 1 ? fy : 1 - fy) * ((c >> 2) == 1 ? fz : 1 - fz); if (w <= 0) continue; if (G.in(x, y, z) && damp(g.v[G.idx(x, y, z)]) >= 15) continue; tot += w * lvl(x, y, z, 0); wt += w; }
        float bk = wt > 0 ? curve((float) (tot / wt)) * blockI : 0; float er = bk, eg = bk * .80f, eb = bk * .56f;
        out[0] = r * (sr + ar + er); out[1] = gg * (sg + ag + eg); out[2] = b * (sb + ab + eb);
        if (s.light > 0) { float e = s.light / 15f * (night ? 1.5f : .75f); out[0] += r * e; out[1] += gg * e; out[2] += b * e; }
    }

    void tint(Hit h) { int md = (int) h.seed; if (md != 0) { float[] c = Tint.color(md, g.biome[G.col(h.x, h.z)]); h.r *= c[0]; h.g *= c[1]; h.b *= c[2]; } }

    void radiance(double ox, double oy, double oz, double dx, double dy, double dz, double pix, long seed, float[] out, int depth) {
        float tr = 1, tg = 1, tb = 1; out[0] = out[1] = out[2] = 0; Hit h = new Hit(); float[] c = new float[3]; boolean inW = false, tank = false; double base = 0; double wEnter = 0; float[] wc = null; float wl = 1;
        for (int it = 0; it < 12; it++) {
            double lim = 3000; if (outside && !inW && oy > 62.9 && dy < -.02) { double t = (62.9 - oy) / dy, qx = ox + dx * t, qz = oz + dz * t; if (qx < G.X0 + 2 || qx > G.X1 - 1 || qz < G.Z0 + 2 || qz > G.Z1 - 1) lim = t; }
            if (!cast(h, ox, oy, oz, dx, dy, dz, lim, false, inW, pix)) { if (lim < 3000) { sea(ox + dx * lim, oz + dz * lim, dx, dy, dz, pix, seed, c, base + lim); out[0] += tr * c[0]; out[1] += tg * c[1]; out[2] += tb * c[2]; return; } sky(dx, dy, dz, c, true); if (wc != null) { float k = 0; c[0] = c[0] * k + wc[0] * .5f; c[1] = wc[1] * .5f; c[2] = wc[2] * .5f; } out[0] += tr * c[0]; out[1] += tg * c[1]; out[2] += tb * c[2]; return; }
            double hx = ox + dx * h.t, hy = oy + dy * h.t, hz = oz + dz * h.t;
            if (h.kind == 3) {
                float[] w = Tint.water[g.biome[G.col(h.x, h.z)]]; float rnx = h.nx, rny = h.ny, rnz = h.nz; double cos = Math.abs(dx * rnx + dy * rny + dz * rnz), fr = .03 + .75 * Math.pow(1 - cos, 5);
                if (rny < .5f && G.name(g.get((int) Math.floor(hx + rnx * .5), (int) Math.floor(hy + rny * .5), (int) Math.floor(hz + rnz * .5))).endsWith("glass")) { Hit s = new Hit(); s.nx = rnx; s.ny = rny; s.nz = rnz; s.id = h.id; s.kind = 1; shade(s, hx, hy, hz, c, w[0] * .64f, w[1] * .64f, w[2] * .64f, 4, seed + 77, false); for (int i = 0; i < 3; i++) out[i] += (i == 0 ? tr : i == 1 ? tg : tb) * c[i] * .706f; tr *= .294f; tg *= .294f; tb *= .294f; inW = tank = true; wc = w; ox = hx + dx * 1e-4; oy = hy + dy * 1e-4; oz = hz + dz * 1e-4; base += h.t; continue; }
                Hit s = new Hit(); s.nx = rnx; s.ny = rny; s.nz = rnz; s.id = h.id; s.kind = 1; float rip = (float) (1 + .10 * G.noise(hx * .55, hy * 1.7, hz * .55, 17) + .05 * G.noise(hx * 2.3, hy * 4, hz * 2.3, 18)); boolean fall = rny < .5f; float wr = w[0] * rip, wg = w[1] * rip, wb = w[2] * rip; if (fall) { float f = (float) (.35 + .3 * G.noise(hx * 3.1, hy * .35, hz * 3.1, 19)); f = Math.max(0, f); wr += (.95f - wr) * f; wg += (.98f - wg) * f; wb += (1f - wb) * f; }
                shade(s, hx, hy, hz, c, wr, wg, wb, Math.max(4, ao / 2), seed + 77, false); float base2 = fall ? .72f : .30f; if (outside && base + h.t > 60) { float f = (float) (1 - Math.exp(-(base + h.t - 60) * haze)); float[] q = new float[3]; sky(dx, .03, dz, q, false); for (int i = 0; i < 3; i++) c[i] += (q[i] - c[i]) * f; } out[0] += tr * c[0] * base2; out[1] += tg * c[1] * base2; out[2] += tb * c[2] * base2;
                if (depth == 0 && rny > .5f && fr > .02) { double px = G.noise(hx * .9, hz * .9, 23) * .02, pz = G.noise(hx * .9, hz * .9, 29) * .02; float[] rc = new float[3]; radiance(hx, hy + 2e-3, hz, dx + px, -dy, dz + pz, pix * 2, seed + 5, rc, 1); out[0] += tr * rc[0] * (float) fr; out[1] += tg * rc[1] * (float) fr; out[2] += tb * rc[2] * (float) fr; }
                float k = (float) ((1 - base2) * (1 - fr)); tr *= k; tg *= k; tb *= k; inW = true; wc = w; ox = hx + dx * 1e-4; oy = hy + dy * 1e-4; oz = hz + dz * 1e-4; base += h.t; wEnter = 0; continue;
            }
            tint(h); shade(h, hx, hy, hz, c, h.r, h.g, h.b, depth == 0 ? ao : 4, seed + it * 131L, inW);
            if (inW && !tank) { float d = (float) (wEnter + h.t); float kr = (float) Math.exp(-.32 * d), kg = (float) Math.exp(-.10 * d), kb = (float) Math.exp(-.07 * d); float amb = (night ? .05f : 1f) * .42f; c[0] = c[0] * kr + wc[0] * amb * (1 - kr); c[1] = c[1] * kg + wc[1] * amb * (1 - kg); c[2] = c[2] * kb + wc[2] * amb * (1 - kb); }
            float a = h.a; double dist = base + h.t; if (outside && dist > 60) { float f = (float) (1 - Math.exp(-(dist - 60) * haze)); sky(dx, .03, dz, wlTmp(), false); float[] s = TMP.get(); c[0] += (s[0] - c[0]) * f; c[1] += (s[1] - c[1]) * f; c[2] += (s[2] - c[2]) * f; }
            out[0] += tr * a * c[0]; out[1] += tg * a * c[1]; out[2] += tb * a * c[2]; if (a > .98f) return; float q = 1 - a; tr *= q * (.55f + .45f * Math.min(1, h.r * 1.6f)); tg *= q * (.55f + .45f * Math.min(1, h.g * 1.6f)); tb *= q * (.55f + .45f * Math.min(1, h.b * 1.6f)); if (tr + tg + tb < .02) return;
            double adv = 1e-3; ox = hx + dx * adv; oy = hy + dy * adv; oz = hz + dz * adv; base += h.t; if (inW) wEnter += h.t;
        }
    }
    /** 大气透视强度。 */
    public double haze = .00042;
    static double edge(double v) { double m = G.X1 - 6, q = Math.abs(v) - m; if (q <= 0) return v; q = q % 14; return Math.signum(v) * (m - (q > 7 ? 14 - q : q)); }
    /** 该处四周是否为开阔水面；有浮冰等物体的边缘不向外重复，改用角落海域。 */
    boolean open(double x, double z) { int X = (int) Math.floor(x), Z = (int) Math.floor(z); for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) if (!g.air(X + i, G.SEA + 1, Z + j) || !G.name(g.get(X + i, G.SEA, Z + j)).equals("water")) return false; return true; }
    /** 网格以外的海面：以边缘海域镜像延伸，并按距离叠加大气透视。 */
    void sea(double x, double z, double dx, double dy, double dz, double pix, long seed, float[] c, double dist) { double b = 1.2 / -dy; if (b > 25) { sky(dx, .03, dz, c, false); return; } double ex = edge(x), ez = edge(z); if (!open(ex, ez)) { ex = edge(G.X1 + Math.floorMod((long) x, 14L)); ez = edge(G.Z1 + Math.floorMod((long) z, 14L)); } radiance(ex - dx * b, 64.1, ez - dz * b, dx, dy, dz, pix, seed, c, 1); float f = (float) (1 - Math.exp(-(dist - 60) * haze)); float[] s = new float[3]; sky(dx, .03, dz, s, false); for (int i = 0; i < 3; i++) c[i] += (s[i] - c[i]) * f; }
    static final ThreadLocal<float[]> TMP = ThreadLocal.withInitial(() -> new float[3]); float[] wlTmp() { return TMP.get(); }

    static int enc(float v, float e) { double c = v * e; if (c > .55) c = .55 + .45 * Math.tanh((c - .55) / .62); return (int) (255 * Math.pow(G.clamp(c, 0, 1), 1 / 2.2) + .5); }

    interface Ray { void at(double u, double v, double[] od); }
    BufferedImage run(int w, int h, double pix, Ray ray) {
        BufferedImage im = new BufferedImage(w, h, 1); int[] rgb = new int[w * h];
        IntStream.range(0, h).parallel().forEach(y -> {
            float[] c = new float[3]; double[] od = new double[6];
            for (int x = 0; x < w; x++) {
                float r = 0, gg = 0, b = 0; for (int s = 0; s < ss * ss; s++) { double u = (x + ((s % ss) + .5) / ss) / w * 2 - 1, v = 1 - (y + ((s / ss) + .5) / ss) / h * 2; ray.at(u, v, od); radiance(od[0], od[1], od[2], od[3], od[4], od[5], pix / ss, (long) (x * ss + s % ss) * 7919 + (long) (y * ss + s / ss) * 104729, c, 0); r += Math.min(c[0], 6); gg += Math.min(c[1], 6); b += Math.min(c[2], 6); }
                float k = 1f / (ss * ss); rgb[y * w + x] = enc(r * k, expo) << 16 | enc(gg * k, expo) << 8 | enc(b * k, expo);
            }
        });
        im.setRGB(0, 0, w, h, rgb, 0, w); return im;
    }
    static double[][] basis(double yaw, double pitch) { double a = Math.toRadians(yaw), p = Math.toRadians(pitch); double[] f = {-Math.sin(a) * Math.cos(p), -Math.sin(p), Math.cos(a) * Math.cos(p)}, r = {-Math.cos(a), 0, -Math.sin(a)}, u = {r[1] * f[2] - r[2] * f[1], r[2] * f[0] - r[0] * f[2], r[0] * f[1] - r[1] * f[0]}; return new double[][]{f, r, u}; }

    /** 透视相机：yaw/pitch 与游戏内一致（yaw 0 朝南，180 朝北；pitch 向下为正），fov 为竖直视角。 */
    public BufferedImage persp(double x, double y, double z, double yaw, double pitch, double fov, int w, int h) {
        double[][] b = basis(yaw, pitch); double tv = Math.tan(Math.toRadians(fov / 2)), th = tv * w / h;
        BufferedImage im = run(w, h, 2 * tv / h, (u, v, o) -> { double dx = b[0][0] + b[1][0] * u * th + b[2][0] * v * tv, dy = b[0][1] + b[1][1] * u * th + b[2][1] * v * tv, dz = b[0][2] + b[1][2] * u * th + b[2][2] * v * tv; double l = Math.sqrt(dx * dx + dy * dy + dz * dz); o[0] = x; o[1] = y; o[2] = z; o[3] = dx / l + 1e-9; o[4] = dy / l + 1e-9; o[5] = dz / l + 1e-9; });
        if (props == null) props = new Props(this); props.draw(im, new double[]{x, y, z}, yaw, b, th, tv); return im;
    }
    Props props;
    /** 正交相机：以 (x,y,z) 为画面中心，画面宽 span 格。 */
    public BufferedImage ortho(double x, double y, double z, double yaw, double pitch, double span, int w, int h) {
        double[][] b = basis(yaw, Math.min(pitch, 89.9999)); double hw = span / 2, hh = hw * h / w; boolean o1 = outside; outside = false; double px = span / w;
        BufferedImage im = run(w, h, -px, (u, v, o) -> { for (int i = 0; i < 3; i++) { o[i] = new double[]{x, y, z}[i] + b[1][i] * u * hw + b[2][i] * v * hh - b[0][i] * 600; o[3 + i] = b[0][i] + 1e-9; } });
        outside = o1; return im;
    }
    public static void save(BufferedImage im, String f) throws Exception { File o = new File(f); if (o.getParentFile() != null) o.getParentFile().mkdirs(); ImageIO.write(im, f.endsWith(".jpg") ? "jpg" : "png", o); }
}
