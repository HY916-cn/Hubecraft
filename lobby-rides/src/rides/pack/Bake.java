package rides.pack;

import java.awt.image.BufferedImage;
import java.util.*;
import java.util.stream.IntStream;

/** 把模型的每个面画进一张贴图，并把相互遮挡的明暗烘焙进去；同时写出官方格式的模型 JSON。 */
final class Bake {
    /** 一个面在贴图里的位置（像素）。 */
    static final class Face { Mesh.Box box; int f, seed, w, h, x, y; double fw, fh; int[] px; Face same; }
    final Mesh m; final List<Face> faces = new ArrayList<>(); int W, H; BufferedImage image;

    Bake(Mesh m) {
        this.m = m; List<Mesh.Box> solid = m.boxes.stream().filter(b -> !b.ghost).toList(); double[][] dirs = dirs(40);
        for (Mesh.Box b : m.boxes) for (int f = 0; f < 6; f++) { if (b.mat[f] == null) continue; Face q = new Face(); q.box = b; q.f = f; double[] d = {b.b[0] - b.a[0], b.b[1] - b.a[1], b.b[2] - b.a[2]}; q.fw = f < 2 ? d[2] : d[0]; q.fh = f == 2 || f == 3 ? d[2] : d[1]; q.w = Math.max(1, (int) Math.round(q.fw * b.density)); q.h = Math.max(1, (int) Math.round(q.fh * b.density * b.tall)); if (q.fw < 1e-6 || q.fh < 1e-6) continue; q.seed = q.w * 977 + q.h; faces.add(q); }
        faces.parallelStream().forEach(q -> paint(q, solid, dirs)); faces.removeIf(q -> q.px == null); pack();
    }

    /** 面上一点的模型坐标：u 向右、v 向下，从外侧看。 */
    static double[] point(Mesh.Box b, int f, double u, double v) {
        double[] a = b.a, c = b.b;
        return switch (f) { case 0 -> new double[]{a[0], c[1] - v, a[2] + u}; case 1 -> new double[]{c[0], c[1] - v, c[2] - u}; case 2 -> new double[]{c[0] - u, a[1], a[2] + v}; case 3 -> new double[]{c[0] - u, c[1], c[2] - v}; case 4 -> new double[]{c[0] - u, c[1] - v, a[2]}; default -> new double[]{a[0] + u, c[1] - v, c[2]}; };
    }
    static double[] normal(int f) { double[] n = new double[3]; n[f / 2] = (f & 1) == 0 ? -1 : 1; return n; }

    /** 长方体外接球：球心与半径。 */
    static double[] ball(Mesh.Box b) { double[] c = {(b.a[0] + b.b[0]) / 2, (b.a[1] + b.b[1]) / 2, (b.a[2] + b.b[2]) / 2}; c = b.turn(c, 1); return new double[]{c[0], c[1], c[2], Math.sqrt(sq(b.b[0] - b.a[0]) + sq(b.b[1] - b.a[1]) + sq(b.b[2] - b.a[2])) / 2}; }
    static double sq(double v) { return v * v; }

    void paint(Face q, List<Mesh.Box> all, double[][] dirs) {
        Mesh.Box b = q.box; double[] at = ball(b); List<Mesh.Box> solid = all.stream().filter(s -> { double[] c = ball(s); return s != b && (b.part == null || s.part != b.part) && Math.sqrt(sq(c[0] - at[0]) + sq(c[1] - at[1]) + sq(c[2] - at[2])) < c[3] + at[3] + m.reach; }).toList(); int[] px = new int[q.w * q.h]; Mat.P p = new Mat.P(); p.f = q.f; p.w = q.fw; p.h = q.fh; p.px = 1 / b.density; p.seed = q.seed; p.plain = b.part != null; double[] n = b.turnDir(normal(q.f), 1); boolean seen = false; double[] shade = new double[q.w * q.h];
        double[] t = Math.abs(n[1]) > .9 ? new double[]{1, 0, 0} : new double[]{0, 1, 0}, bx = norm(cross(n, t)); t = cross(bx, n);
        for (int j = 0; j < q.h; j++) for (int i = 0; i < q.w; i++) {
            p.i = i; p.j = j; p.u = (i + .5) / q.w * q.fw; p.v = (j + .5) / q.h * q.fh; double[] e = point(b, q.f, p.u, p.v); p.x = e[0]; p.y = e[1]; p.z = e[2]; double[] g = b.turn(e, 1); p.X = g[0]; p.Y = g[1]; p.Z = g[2]; int c = b.mat[q.f].at(p); double x = g[0] + n[0] * .004, y = g[1] + n[1] * .004, z = g[2] + n[2] * .004;
            double open = open(solid, dirs, bx, t, n, x, y, z); if (open > SEEN) seen = true; px[j * q.w + i] = c; shade[j * q.w + i] = open;
        }
        // 像素中心都被压住的面，可能还露着一道比像素更窄的边
        if (!seen && !b.ghost) { double best = 0; int nu = (int) Math.ceil(q.fw / .01), nv = (int) Math.ceil(q.fh / .01); for (int j = 0; j <= nv && best <= SEEN; j++) for (int i = 0; i <= nu && best <= SEEN; i++) { double[] g = b.turn(point(b, q.f, EDGE + (q.fw - 2 * EDGE) * i / nu, EDGE + (q.fh - 2 * EDGE) * j / nv), 1); best = open(solid, dirs, bx, t, n, g[0] + n[0] * .004, g[1] + n[1] * .004, g[2] + n[2] * .004); } if (best > SEEN) { seen = true; Arrays.fill(shade, best); } }
        spread(shade, q.w, q.h); if (b.glow < 15) for (int k = 0; k < px.length; k++) if (px[k] >>> 24 > 200) px[k] = Mat.mul(px[k], b.tone - m.depth * Math.pow(1 - shade[k], 1.35));
        if (seen || b.ghost) q.px = px;
    }
    /** 判为看得见的最低开阔程度；查找窄边时离面的边沿多远。 */
    static final double SEEN = .012, EDGE = .0015;
    /** 一点朝外有多开阔：0 为完全围住，1 为没有遮挡，压在别的零件里面为 -1。 */
    double open(List<Mesh.Box> solid, double[][] dirs, double[] bx, double[] t, double[] n, double x, double y, double z) {
        for (Mesh.Box s : solid) if (inside(s, x, y, z)) return -1; double open = 0;
        for (double[] d : dirs) { double dx = bx[0] * d[0] + t[0] * d[1] + n[0] * d[2], dy = bx[1] * d[0] + t[1] * d[1] + n[1] * d[2], dz = bx[2] * d[0] + t[2] * d[1] + n[2] * d[2], hit = m.reach; for (Mesh.Box s : solid) { double h = ray(s, x, y, z, dx, dy, dz, hit); if (h < hit) hit = h; } open += hit >= m.reach ? 1 : Math.pow(hit / m.reach, .8) * .9; }
        return open / dirs.length;
    }
    /** 压在别的零件里面的像素（-1）沿用相邻可见像素的明暗。 */
    static void spread(double[] a, int w, int h) {
        for (boolean more = true; more; ) {
            more = false; double[] o = a.clone();
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) { if (o[j * w + i] >= 0) continue; double t = 0; int n = 0; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int x = i + d[0], y = j + d[1]; if (x >= 0 && y >= 0 && x < w && y < h && o[y * w + x] >= 0) { t += o[y * w + x]; n++; } } if (n > 0) { a[j * w + i] = t / n; more = true; } }
        }
        for (int i = 0; i < a.length; i++) if (a[i] < 0) a[i] = 0;
    }
    static double[][] dirs(int n) { double[][] o = new double[n][]; for (int i = 0; i < n; i++) { double u = (i + .5) / n, r = Math.sqrt(u), a = i * 2.399963229728653; o[i] = new double[]{r * Math.cos(a), r * Math.sin(a), Math.sqrt(1 - u)}; } return o; }
    static double[] cross(double[] a, double[] b) { return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    static double[] norm(double[] a) { double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]); return new double[]{a[0] / l, a[1] / l, a[2] / l}; }
    static boolean inside(Mesh.Box s, double x, double y, double z) { double[] p = s.turn(new double[]{x, y, z}, -1); return p[0] > s.a[0] && p[0] < s.b[0] && p[1] > s.a[1] && p[1] < s.b[1] && p[2] > s.a[2] && p[2] < s.b[2]; }
    static double ray(Mesh.Box s, double x, double y, double z, double dx, double dy, double dz, double max) {
        double[] p = {x, y, z}, d = {dx, dy, dz}; if (s.axis != 0) { p = s.turn(p, -1); d = s.turnDir(d, -1); } double t0 = 0, t1 = max;
        for (int k = 0; k < 3; k++) { if (Math.abs(d[k]) < 1e-9) { if (p[k] <= s.a[k] || p[k] >= s.b[k]) return max; continue; } double a = (s.a[k] - p[k]) / d[k], b = (s.b[k] - p[k]) / d[k]; if (a > b) { double q = a; a = b; b = q; } t0 = Math.max(t0, a); t1 = Math.min(t1, b); if (t0 >= t1) return max; }
        return t0;
    }

    /** 按高度排成若干行，四周各留一像素并延展边缘颜色，避免远看时互相渗色。 */
    void pack() {
        List<Face> l = new ArrayList<>(); for (Face q : faces) { q.same = null; for (Face o : l) if (alike(q, o)) { q.same = o; break; } if (q.same == null) l.add(q); } l.sort(Comparator.comparingInt((Face q) -> -q.h).thenComparingInt(q -> -q.w)); int[][] sizes = {{64, 32}, {64, 64}, {128, 64}, {128, 128}, {256, 128}, {256, 256}, {512, 256}, {512, 512}, {1024, 512}};
        for (int[] s : sizes) if (place(l, s[0], s[1])) { W = s[0]; H = s[1]; break; } if (W == 0) throw new IllegalStateException(m.name + " 贴图放不下");
        long r = 0, g = 0, b = 0, n = 0; for (Face q : l) for (int c : q.px) if (c >>> 24 > 200) { r += c >> 16 & 255; g += c >> 8 & 255; b += c & 255; n++; } int avg = n == 0 ? 0xff808080 : 0xff000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        image = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB); for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) image.setRGB(x, y, avg);
        for (Face q : l) for (int j = -1; j <= q.h; j++) for (int i = -1; i <= q.w; i++) image.setRGB(q.x + i, q.y + j, q.px[Math.max(0, Math.min(q.h - 1, j)) * q.w + Math.max(0, Math.min(q.w - 1, i))]);
    }
    /** 两个面的画面几乎一致时共用同一块贴图。 */
    static boolean alike(Face a, Face b) {
        if (a.w != b.w || a.h != b.h) return false; for (int i = 0; i < a.px.length; i++) for (int s = 0; s <= 24; s += 8) if (Math.abs((a.px[i] >>> s & 255) - (b.px[i] >>> s & 255)) > 6) return false; return true;
    }
    static boolean place(List<Face> l, int w, int h) {
        int x = 0, y = 0, row = 0; for (Face q : l) { if (q.w + 2 > w) return false; if (x + q.w + 2 > w) { x = 0; y += row; row = 0; } if (y + q.h + 2 > h) return false; q.x = x + 1; q.y = y + 1; x += q.w + 2; row = Math.max(row, q.h + 2); } return true;
    }

    // ---------- 官方模型 JSON ----------
    /** 物品展示实体会先把模型绕 y 轴转 180 度，这里预先抵消，因此 x、z 取反。 */
    static final String[] FACE = {"east", "west", "down", "up", "south", "north"};
    String json(String texture) {
        double k = 16 / m.scale; StringBuilder s = new StringBuilder("{\n" + (m.spin == 0 ? "" : "\"display\":{\"fixed\":{\"rotation\":" + arr(m.about == 'y' ? new double[]{0, m.spin, 0} : new double[]{0, 0, -m.spin}) + "}},\n") + "\"textures\":{\"0\":\"" + texture + "\",\"particle\":\"" + texture + "\"},\n\"elements\":[\n"); Map<Mesh.Box, List<Face>> by = new LinkedHashMap<>(); for (Mesh.Box b : m.boxes) by.put(b, new ArrayList<>()); for (Face q : faces) by.get(q.box).add(q); boolean first = true;
        for (var e : by.entrySet()) {
            Mesh.Box b = e.getKey(); if (e.getValue().isEmpty()) continue; if (!first) s.append(",\n"); first = false; double[] f = {8 - (b.b[0] - m.ox) * k, 8 + (b.a[1] - m.oy) * k, 8 - (b.b[2] - m.oz) * k}, t = {8 - (b.a[0] - m.ox) * k, 8 + (b.b[1] - m.oy) * k, 8 - (b.a[2] - m.oz) * k};
            for (int i = 0; i < 3; i++) if (f[i] < -16 || t[i] > 32) throw new IllegalStateException(m.name + " 超出模型范围：" + Arrays.toString(f) + Arrays.toString(t));
            s.append("{\"from\":").append(arr(f)).append(",\"to\":").append(arr(t)); if (b.axis != 0) s.append(",\"rotation\":{\"angle\":").append(num(b.axis == 'y' ? b.deg : -b.deg)).append(",\"axis\":\"").append(b.axis).append("\",\"origin\":").append(arr(new double[]{8 - (b.o[0] - m.ox) * k, 8 + (b.o[1] - m.oy) * k, 8 - (b.o[2] - m.oz) * k})).append('}'); if (b.glow > 0) s.append(",\"light_emission\":").append(b.glow); s.append(",\"faces\":{"); boolean c = false;
            for (Face o : e.getValue()) { Face q = o.same == null ? o : o.same; if (c) s.append(','); c = true; s.append('"').append(FACE[o.f]).append("\":{\"uv\":").append(arr(new double[]{q.x * 16.0 / W, q.y * 16.0 / H, (q.x + q.w) * 16.0 / W, (q.y + q.h) * 16.0 / H})).append(",\"texture\":\"#0\"}"); }
            s.append("}}");
        }
        return s.append("\n]}\n").toString();
    }
    static String arr(double[] v) { StringBuilder s = new StringBuilder("["); for (int i = 0; i < v.length; i++) { if (i > 0) s.append(','); s.append(num(v[i])); } return s.append(']').toString(); }
    static String num(double v) { String s = String.format(Locale.ROOT, "%.4f", v); s = s.contains(".") ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s; return s.equals("-0") ? "0" : s; }

    /** 查找同向共面又相互重叠的可见面，这样的面在游戏里会闪烁。在两个面里较小的一个上取样，窄条也不会漏过。 */
    List<String> flicker() {
        List<String> o = new ArrayList<>();
        for (int i = 0; i < faces.size(); i++) for (int j = i + 1; j < faces.size(); j++) {
            Face p = faces.get(i), q = faces.get(j); if (p.fw * p.fh > q.fw * q.fh) { Face c = p; p = q; q = c; } if (p.box == q.box || p.box.part != null && p.box.part == q.box.part) continue; double[] n = p.box.turnDir(normal(p.f), 1), k = q.box.turnDir(normal(q.f), 1); if (n[0] * k[0] + n[1] * k[1] + n[2] * k[2] < .9999) continue; double[] a = p.box.turn(point(p.box, p.f, p.fw / 2, p.fh / 2), 1), b = q.box.turn(point(q.box, q.f, q.fw / 2, q.fh / 2), 1); double d = (a[0] - b[0]) * n[0] + (a[1] - b[1]) * n[1] + (a[2] - b[2]) * n[2]; if (Math.abs(d) > .0025 * m.scale / 3) continue;
            int in = 0; for (int u = 0; u < 12; u++) for (int v = 0; v < 12; v++) { double[] c = q.box.turn(p.box.turn(point(p.box, p.f, (u + .5) / 12 * p.fw, (v + .5) / 12 * p.fh), 1), -1); boolean ok = true; for (int x = 0; x < 3; x++) if (x != q.f / 2 && (c[x] <= q.box.a[x] + 1e-4 || c[x] >= q.box.b[x] - 1e-4)) ok = false; if (ok) in++; }
            double area = in / 144.0 * p.fw * p.fh; if (area > .004 * m.scale) o.add(String.format(Locale.ROOT, "%s 面 %d/%d 重叠 %.3f 格² 于 (%.2f,%.2f,%.2f)", m.name, p.f, q.f, area, a[0], a[1], a[2]));
        }
        return o;
    }
}
