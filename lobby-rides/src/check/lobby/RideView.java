package lobby;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.resources.model.cuboid.*;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.*;
import rides.core.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.Math;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;

/**
 * 载具预览：用官方代码解析资源包里的模型，按客户端的变换与光照公式画出来，再按深度叠到地图画面上。
 */
final class RideView {
    /** 官方面片：四个顶点（模型坐标，单位为格）、贴图区域、法线方向与自发光等级。 */
    record Face(Vector3f[] v, int[] px, int w, int h, Vector3f n, int glow) {}
    /** 世界中的一个面。 */
    record Quad(double[] o, double[] u, double[] v, int[] px, int w, int h, float r, float g, float b) { /** 含半透明像素。 */ boolean clear() { for (int c : px) if (c >>> 24 >= 26 && c >>> 24 < 250) return true; return false; } }

    static final Map<String, List<Face>> CACHE = new HashMap<>(); static Path pack = Path.of(System.getProperty("pack", "."));
    /** 一件物品的全部面：组合模型的各部分先按各自的展示变换摆好。 */
    static List<Face> model(String name) {
        return CACHE.computeIfAbsent(name, k -> { try { List<Face> o = new ArrayList<>(); var p = java.util.regex.Pattern.compile("hubecraft:block/(\\w+)").matcher(Files.readString(pack.resolve("assets/hubecraft/items/" + k + ".json"))); while (p.find()) o.addAll(load(p.group(1))); return o; } catch (IOException e) { throw new UncheckedIOException(e); } });
    }
    private static List<Face> load(String k) throws IOException {
        try (Reader in = Files.newBufferedReader(pack.resolve("assets/hubecraft/models/block/" + k + ".json"), StandardCharsets.UTF_8)) {
            BufferedImage im = ImageIO.read(pack.resolve("assets/hubecraft/textures/block/" + k + ".png").toFile()); List<Face> o = new ArrayList<>(); CuboidModel model = CuboidModel.fromStream(in); PoseStack.Pose at = new PoseStack().last(); at.translate(.5f, .5f, .5f); (model.transforms() == null ? ItemTransform.NO_TRANSFORM : model.transforms().getTransform(ItemDisplayContext.FIXED)).apply(false, at);
            for (CuboidModelElement e : ((UnbakedCuboidGeometry) model.geometry()).elements()) for (var f : e.faces().entrySet()) {
                Vector3f[] v = new Vector3f[4]; for (int i = 0; i < 4; i++) { v[i] = FaceInfo.fromFacing(f.getKey()).getVertexInfo(i).select(e.from(), e.to()).div(16); if (e.rotation() != null) { v[i].sub(e.rotation().origin()); e.rotation().transform().transformPosition(v[i]); v[i].add(e.rotation().origin()); } }
                CuboidFace.UVs uv = f.getValue().uvs(); int x0 = Math.round(uv.minU() * im.getWidth() / 16), y0 = Math.round(uv.minV() * im.getHeight() / 16), w = Math.round(uv.maxU() * im.getWidth() / 16) - x0, h = Math.round(uv.maxV() * im.getHeight() / 16) - y0;
                Vector3f n = new Vector3f(); GeometryUtils.normal(v[0], v[1], v[2], n); Direction best = Direction.UP; float m = 0; for (Direction d : Direction.values()) { float q = n.dot(d.getUnitVec3f()); if (q > m) { m = q; best = d; } } for (Vector3f q : v) at.pose().transformPosition(q);
                o.add(new Face(v, im.getRGB(x0, y0, w, h, null, 0, w), w, h, at.transformNormal(best.getUnitVec3f(), new Vector3f()), e.lightEmission()));
            }
            return o;
        }
    }

    final Render r; final List<Quad> quads = new ArrayList<>();
    RideView(Render r) { this.r = r; }

    static final Vector3f L0 = new Vector3f(.2f, 1, -.7f).normalize(), L1 = new Vector3f(-.2f, 1, .7f).normalize();
    static float diffuse(Vector3f n) { return Math.min(1, (Math.max(0, L0.dot(n)) + Math.max(0, L1.dot(n))) * .6f + .4f); }
    static float level(float l) { float f = l / 15; return f / (4 - 3 * f); }
    /** 光照图：天空光与方块光合成的三色系数。 */
    float[] light(double x, double y, double z, int glow) {
        int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); float s = level(Math.max(glow, r.lvl(a, b, c, 4))) * (r.night ? .2f : 1), k = level(Math.max(glow, r.lvl(a, b, c, 0))) * 1.4f; float[] o = {(r.night ? s * .75f : s) + k, (r.night ? s * .8f : s) + k * ((k * .6f + .4f) * .6f + .4f), s + k * (k * k * .6f + .4f)}; for (int i = 0; i < 3; i++) { o[i] = Math.min(1, o[i] * .96f + .04f); float q = 1 - o[i]; o[i] = o[i] * .75f + (1 - q * q * q * q) * .25f; } return o;
    }

    /** 摆放一个展示实体：part 在载具坐标里的位置由 pose 换算，模型随载具转动。 */
    void part(Pose pose, Layout.Part p, double twist) { part(pose, p, twist, new Vector3f(1)); }
    /** size 为沿载具三个方向的缩放。 */
    void part(Pose pose, Layout.Part p, double twist, Vector3f size) { entity(p.model(), pose.world(p.x() * size.x, p.y() * size.y, p.z() * size.z), new Quaternionf(pose.rot()).rotateY((float) twist), p.size().mul(size), p.low()); }
    /** low 为实体比模型原点低多少，亮度取实体所在位置。 */
    void entity(String model, Vector3d at, Quaternionf rot, Vector3f scale, double low) {
        Matrix4f m = new Matrix4f().rotate(rot).scale(scale).rotateY((float) Math.PI).translate(-.5f, -.5f, -.5f); Matrix3f nm = new Matrix3f().rotate(rot).rotateY((float) Math.PI); double lit = at.y + low; float[] base = light(at.x, lit, at.z, 0), full = light(at.x, lit, at.z, 15);
        for (Face f : model(model)) { Vector3f[] v = new Vector3f[4]; for (int i = 0; i < 4; i++) v[i] = m.transformPosition(new Vector3f(f.v[i])); float d = diffuse(nm.transform(new Vector3f(f.n))); float[] l = f.glow == 0 ? base : f.glow == 15 ? full : light(at.x, lit, at.z, f.glow); quads.add(new Quad(new double[]{at.x + v[0].x, at.y + v[0].y, at.z + v[0].z}, sub(v[3], v[0]), sub(v[1], v[0]), f.px, f.w, f.h, d * l[0], d * l[1], d * l[2])); }
    }
    static double[] sub(Vector3f a, Vector3f b) { return new double[]{a.x - b.x, a.y - b.y, a.z - b.z}; }
    /** 面上一点沿两条边各走了多少：与返回的两个向量点乘即得。压扁过的斜面两条边不垂直，也适用。 */
    static double[][] dual(double[] u, double[] v) { double a = Props.dot(u, u), b = Props.dot(v, v), c = Props.dot(u, v), d = a * b - c * c; double[][] o = new double[2][3]; for (int i = 0; i < 3; i++) { o[0][i] = (u[i] * b - v[i] * c) / d; o[1][i] = (v[i] * a - u[i] * c) / d; } return o; }

    // ---------- 乘客 ----------
    static final String[] SKINS = {"steve", "alex", "ari", "efe", "kai", "makena", "noor", "sunny", "zuri"};
    /** 坐姿或站姿的玩家：at 为坐垫顶面或脚底，yaw 为朝向。 */
    void player(Vector3d at, double yaw, boolean seated, int skin) {
        BufferedImage im = Props.img("entity/player/wide/" + SKINS[Math.floorMod(skin, SKINS.length)]); double k = .9375 / 16; Quaternionf q = new Quaternionf().rotationY((float) Math.toRadians(-yaw)); double y = seated ? at.y - .6 : at.y;
        // 每块：中心下端、尺寸、贴图、绕髋或肩的前倾角与转轴高度
        double[][] part = {{2, 0, 4, 12, 4, 0, 16, seated ? -81 : 0, 12, 9}, {-2, 0, 4, 12, 4, 16, 48, seated ? -81 : 0, 12, -9}, {0, 12, 8, 12, 4, 16, 16, 0, 0, 0}, {6, 12, 4, 12, 4, 40, 16, seated ? -36 : 0, 22, 0}, {-6, 12, 4, 12, 4, 32, 48, seated ? -36 : 0, 22, 0}, {0, 24, 8, 8, 8, 0, 0, 0, 0, 0}}; float[] l = light(at.x, y + 1, at.z, 0);
        for (double[] p : part) { Matrix4f m = new Matrix4f().translate((float) at.x, (float) y, (float) at.z).rotate(q).scale((float) k).translate((float) -p[0], (float) p[8], 0).rotateY((float) Math.toRadians(seated ? -p[9] : 0)).rotateX((float) Math.toRadians(p[7])).translate(0, (float) (p[1] - p[8]), 0); box(m, p[2], p[3], p[4], im, (int) p[5], (int) p[6], l); }
    }
    void box(Matrix4f m, double w, double h, double d, BufferedImage im, int u, int v, float[] l) {
        float a = (float) w / 2, b = (float) h, c = (float) d / 2; int W = (int) w, H = (int) h, D = (int) d; float[][][] f = {{{-a, b, c}, {a, b, c}, {-a, 0, c}}, {{a, b, -c}, {-a, b, -c}, {a, 0, -c}}, {{a, b, c}, {a, b, -c}, {a, 0, c}}, {{-a, b, -c}, {-a, b, c}, {-a, 0, -c}}, {{-a, b, -c}, {a, b, -c}, {-a, b, c}}, {{-a, 0, c}, {a, 0, c}, {-a, 0, -c}}}; int[][] t = {{u + D, v + D, W, H}, {u + 2 * D + W, v + D, W, H}, {u + D + W, v + D, D, H}, {u, v + D, D, H}, {u + D, v, W, D}, {u + D + W, v, W, D}};
        for (int i = 0; i < 6; i++) { Vector3f o = m.transformPosition(new Vector3f(f[i][0])), x = m.transformPosition(new Vector3f(f[i][1])), y = m.transformPosition(new Vector3f(f[i][2])); double[] U = sub(x, o), V = sub(y, o); Vector3f n = new Vector3f((float) (V[1] * U[2] - V[2] * U[1]), (float) (V[2] * U[0] - V[0] * U[2]), (float) (V[0] * U[1] - V[1] * U[0])).normalize(); float s = diffuse(n); int[] px = new int[t[i][2] * t[i][3]]; for (int j = 0; j < px.length; j++) px[j] = Models.rgb(im, t[i][0] + j % t[i][2], t[i][1] + j / t[i][2]); quads.add(new Quad(new double[]{o.x, o.y, o.z}, U, V, px, t[i][2], t[i][3], s * l[0], s * l[1], s * l[2])); }
    }

    // ---------- 合成 ----------
    static final int S = 3;
    /** 不透明的面按远近取最前的一层，带半透明像素的面随后由远及近叠色，与客户端的绘制顺序一致。 */
    BufferedImage shot(double ex, double ey, double ez, double yaw, double pitch, double fov, int W, int H) {
        BufferedImage im = r.persp(ex, ey, ez, yaw, pitch, fov, W, H); double[][] b = Render.basis(yaw, pitch); double tv = Math.tan(Math.toRadians(fov / 2)), th = tv * W / H; double[] eye = {ex, ey, ez}; int w = W * S, h = H * S; float[] dep = new float[w * h], near = new float[w * h], sheer = new float[w * h * 4]; Arrays.fill(dep, 1e9f); Arrays.fill(near, 1e9f); int[] col = new int[w * h]; Object[] lock = new Object[256]; Arrays.setAll(lock, i -> new Object());
        java.util.function.Consumer<Quad> draw = q -> {
            double[] n = {q.v[1] * q.u[2] - q.v[2] * q.u[1], q.v[2] * q.u[0] - q.v[0] * q.u[2], q.v[0] * q.u[1] - q.v[1] * q.u[0]}, rel = {q.o[0] - ex, q.o[1] - ey, q.o[2] - ez}; double on = Props.dot(rel, n); if (on >= 0) return; double[][] g = dual(q.u, q.v); double x0 = 9e9, y0 = 9e9, x1 = -9e9, y1 = -9e9; int behind = 0; boolean clear = q.clear();
            for (int c = 0; c < 4; c++) { double[] d = new double[3]; for (int i = 0; i < 3; i++) d[i] = rel[i] + q.u[i] * (c & 1) + q.v[i] * (c >> 1); double z = Props.dot(d, b[0]); if (z < .05) { behind++; continue; } double sx = (Props.dot(d, b[1]) / z / th + 1) / 2 * w, sy = (1 - Props.dot(d, b[2]) / z / tv) / 2 * h; x0 = Math.min(x0, sx); x1 = Math.max(x1, sx); y0 = Math.min(y0, sy); y1 = Math.max(y1, sy); } if (behind == 4) return; if (behind > 0) { x0 = y0 = 0; x1 = w; y1 = h; }
            int ax = (int) Math.max(0, x0 - 1), bx = (int) Math.min(w - 1, x1 + 1), ay = (int) Math.max(0, y0 - 1), by = (int) Math.min(h - 1, y1 + 1);
            for (int y = ay; y <= by; y++) { double cv = (1 - (y + .5) / h * 2) * tv; for (int x = ax; x <= bx; x++) {
                double cu = ((x + .5) / w * 2 - 1) * th, dx = b[0][0] + b[1][0] * cu + b[2][0] * cv, dy = b[0][1] + b[1][1] * cu + b[2][1] * cv, dz = b[0][2] + b[1][2] * cu + b[2][2] * cv, dn = dx * n[0] + dy * n[1] + dz * n[2]; if (dn >= -1e-12) continue; double t = on / dn; int k = y * w + x; if (t < .05 || t >= dep[k]) continue; double hx = dx * t - rel[0], hy = dy * t - rel[1], hz = dz * t - rel[2], u = hx * g[0][0] + hy * g[0][1] + hz * g[0][2], v = hx * g[1][0] + hy * g[1][1] + hz * g[1][2]; if (u < 0 || v < 0 || u >= 1 || v >= 1) continue; int c = q.px[(int) (v * q.h) * q.w + (int) (u * q.w)]; if (c >>> 24 < 26) continue;
                if (clear) { float a = (c >>> 24) / 255f; int m = k * 4; sheer[m] = (float) ((c >> 16 & 255) * q.r * a) + sheer[m] * (1 - a); sheer[m + 1] = (float) ((c >> 8 & 255) * q.g * a) + sheer[m + 1] * (1 - a); sheer[m + 2] = (float) ((c & 255) * q.b * a) + sheer[m + 2] * (1 - a); sheer[m + 3] = a + sheer[m + 3] * (1 - a); near[k] = Math.min(near[k], (float) t); continue; }
                int o = Mix.ch((c >> 16 & 255) * q.r) << 16 | Mix.ch((c >> 8 & 255) * q.g) << 8 | Mix.ch((c & 255) * q.b); synchronized (lock[k & 255]) { if (t < dep[k]) { dep[k] = (float) t; col[k] = q.r < 0 ? 0 : 0xff000000 | o; } }
            } }
        };
        // 地图里的展示实体已经画在底图上，这里只用来挡住后面的载具与乘客
        r.props.fixed.parallelStream().filter(q -> { double d = 0; for (int i = 0; i < 3; i++) { double e = q.o()[i] + (q.u()[i] + q.v()[i]) / 2 - eye[i]; d += e * e; } return d <= q.range() * q.range(); }).map(q -> new Quad(q.o(), q.u(), q.v(), q.px(), q.w(), q.h(), -1, 0, 0)).filter(q -> !q.clear()).forEach(draw);
        quads.parallelStream().filter(q -> !q.clear()).forEach(draw); quads.stream().filter(Quad::clear).sorted(Comparator.comparingDouble(q -> { double d = 0; for (int i = 0; i < 3; i++) { double e = q.o[i] + (q.u[i] + q.v[i]) / 2 - eye[i]; d -= e * e; } return d; })).forEach(draw);
        IntStream.range(0, H).parallel().forEach(y -> { Render.Hit hit = new Render.Hit(); float[] sk = new float[3]; for (int x = 0; x < W; x++) {
            double R = 0, G = 0, B = 0; int a = 0, o = im.getRGB(x, y);
            for (int s = 0; s < S * S; s++) {
                int X = x * S + s % S, Y = y * S + s / S, k = Y * w + X; if (col[k] == 0 && sheer[k * 4 + 3] == 0) continue; double cu = ((X + .5) / w * 2 - 1) * th, cv = (1 - (Y + .5) / h * 2) * tv, dx = b[0][0] + b[1][0] * cu + b[2][0] * cv, dy = b[0][1] + b[1][1] * cu + b[2][1] * cv, dz = b[0][2] + b[1][2] * cu + b[2][2] * cv, len = Math.sqrt(dx * dx + dy * dy + dz * dz), far = dep[k] * len; java.util.function.DoublePredicate open = l -> !r.cast(hit, eye[0], eye[1], eye[2], dx / len + 1e-9, dy / len + 1e-9, dz / len + 1e-9, l - .004, true, true, 0);
                boolean solid = col[k] != 0 && open.test(far), veil = sheer[k * 4 + 3] > 0 && (solid || open.test(near[k] * len)); if (!solid && !veil) continue; double cr = o >> 16 & 255, cg = o >> 8 & 255, cb = o & 255; if (solid) { cr = col[k] >> 16 & 255; cg = col[k] >> 8 & 255; cb = col[k] & 255; }
                if (veil) { double q = 1 - sheer[k * 4 + 3]; cr = sheer[k * 4] + cr * q; cg = sheer[k * 4 + 1] + cg * q; cb = sheer[k * 4 + 2] + cb * q; }
                if (solid && far > 60) { double f = 1 - Math.exp(-(far - 60) * r.haze); r.sky(dx / len, .03, dz / len, sk, false); cr += (Render.enc(sk[0], r.expo) - cr) * f; cg += (Render.enc(sk[1], r.expo) - cg) * f; cb += (Render.enc(sk[2], r.expo) - cb) * f; } R += cr; G += cg; B += cb; a++;
            }
            if (a == 0) continue; double k = a / (double) (S * S); im.setRGB(x, y, Props.mix(o >> 16 & 255, R / a, k) << 16 | Props.mix(o >> 8 & 255, G / a, k) << 8 | Props.mix(o & 255, B / a, k));
        } });
        return im;
    }
    static final class Mix { static int ch(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int) (v + .5); } }
}
