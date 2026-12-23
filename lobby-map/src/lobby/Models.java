package lobby;

import com.google.gson.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** 读取原版资源（方块状态、模型、贴图），转换成渲染用面片。 */
public final class Models {
    static final class Tex {
        int w, h; float[][] mip; int levels; boolean cut, trans; float ar, ag, ab; // 平均色（线性）
        String name;
    }
    static final class Shape {
        byte kind;            // 0 空 1 整方块 2 面片 3 水
        boolean opaque;       // 整方块且不透明
        boolean wet;          // 含水
        float[] q = new float[0]; int[] tex = new int[0]; int[] tint = new int[0]; int n;
        int[][] cube;         // 整方块：每个方向的面片下标（叠加层在前）
        float ar, ag, ab;     // 平均反照率
        int light;
        float bx0 = 0, by0 = 0, bz0 = 0, bx1 = 1, by1 = 1, bz1 = 1;
    }
    static final int F = 20; // 每面片浮点数
    static final String[] DIRS = {"down", "up", "north", "south", "west", "east"};
    static final float[][] DN = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};

    final Path root; final Map<String, JsonObject> models = new HashMap<>(), states = new HashMap<>();
    final Map<String, Integer> texId = new HashMap<>(); final List<Tex> tex = new ArrayList<>();
    final Shape[] shapes = new Shape[G.STATES.length];

    Models(Path root) { this.root = root; }

    static float lin(int c) { return (float) Math.pow(c / 255.0, 2.2); }

    int texture(String n) {
        n = n.replace("minecraft:", "");
        Integer i = texId.get(n); if (i != null) return i;
        Tex t = new Tex(); t.name = n;
        BufferedImage im;
        try { im = ImageIO.read(root.resolve("assets/minecraft/textures/" + n + ".png").toFile()); }
        catch (IOException e) { im = new BufferedImage(16, 16, 2); for (int a = 0; a < 256; a++) im.setRGB(a % 16, a / 16, 0xffff00ff); }
        int w = im.getWidth(), h = im.getHeight(); if (h > w && n.startsWith("block/") && h % w == 0) h = w;
        return add(n, im, w, h);
    }
    /** ImageIO 会把灰度图按线性灰度转换导致偏亮，这里直接取原始采样值。 */
    static int rgb(BufferedImage im, int x, int y) {
        var r = im.getRaster(); int nb = r.getNumBands(); if (im.getColorModel() instanceof java.awt.image.IndexColorModel || nb > 2) return im.getRGB(x, y);
        int bits = im.getColorModel().getComponentSize(0), mx = (1 << bits) - 1; int v = r.getSample(x, y, 0) * 255 / mx, a = nb == 2 ? r.getSample(x, y, 1) * 255 / ((1 << im.getColorModel().getComponentSize(1)) - 1) : im.getRGB(x, y) >>> 24; return a << 24 | v << 16 | v << 8 | v;
    }
    int add(String n, BufferedImage im, int w, int h) {
        Tex t = new Tex(); t.name = n; t.w = w; t.h = h; t.levels = 1; int s = Math.min(w, h); while (s > 1) { s >>= 1; t.levels++; }
        t.mip = new float[t.levels][]; float[] b = t.mip[0] = new float[w * h * 4];
        double sr = 0, sg = 0, sb = 0, sa = 0;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int c = rgb(im, x, y), a = c >>> 24, k = (y * w + x) * 4;
            b[k] = lin(c >> 16 & 255); b[k + 1] = lin(c >> 8 & 255); b[k + 2] = lin(c & 255); b[k + 3] = a / 255f;
            if (a < 250) t.cut = true; if (a > 12 && a < 243) t.trans = true;
            sr += b[k] * b[k + 3]; sg += b[k + 1] * b[k + 3]; sb += b[k + 2] * b[k + 3]; sa += b[k + 3];
        }
        if (sa > 0) { t.ar = (float) (sr / sa); t.ag = (float) (sg / sa); t.ab = (float) (sb / sa); }
        for (int l = 1; l < t.levels; l++) {
            int pw = Math.max(1, w >> (l - 1)), cw = Math.max(1, w >> l), ch = Math.max(1, h >> l); float[] p = t.mip[l - 1], q = t.mip[l] = new float[cw * ch * 4];
            for (int y = 0; y < ch; y++) for (int x = 0; x < cw; x++) {
                float r = 0, g = 0, bb = 0, a = 0;
                for (int d = 0; d < 4; d++) { int k = ((y * 2 + (d >> 1)) * pw + x * 2 + (d & 1)) * 4; if (k + 3 >= p.length) continue; float al = p[k + 3]; r += p[k] * al; g += p[k + 1] * al; bb += p[k + 2] * al; a += al; }
                int k = (y * cw + x) * 4; if (a > 0) { q[k] = r / a; q[k + 1] = g / a; q[k + 2] = bb / a; } else { q[k] = t.ar; q[k + 1] = t.ag; q[k + 2] = t.ab; } q[k + 3] = a / 4;
            }
        }
        tex.add(t); texId.put(n, tex.size() - 1); return tex.size() - 1;
    }

    JsonObject json(Map<String, JsonObject> c, String dir, String n) {
        n = n.replace("minecraft:", ""); String k = n;
        return c.computeIfAbsent(k, z -> { try (Reader r = Files.newBufferedReader(root.resolve("assets/minecraft/" + dir + "/" + z + ".json"))) { return JsonParser.parseReader(r).getAsJsonObject(); } catch (IOException e) { return new JsonObject(); } });
    }

    static boolean match(BlockState s, String key) {
        if (key.isEmpty()) return true;
        for (String kv : key.split(",")) { String[] p = kv.split("="); if (p.length < 2) continue; String v = G.prop(s, p[0]); if (v == null || !v.equals(p[1])) return false; }
        return true;
    }
    static boolean when(BlockState s, JsonObject w) {
        if (w.has("OR")) { for (JsonElement e : w.getAsJsonArray("OR")) if (when(s, e.getAsJsonObject())) return true; return false; }
        if (w.has("AND")) { for (JsonElement e : w.getAsJsonArray("AND")) if (!when(s, e.getAsJsonObject())) return false; return true; }
        for (var e : w.entrySet()) {
            String v = G.prop(s, e.getKey()); if (v == null) return false; String t = e.getValue().getAsString(); boolean neg = t.startsWith("!"); if (neg) t = t.substring(1);
            boolean any = false; for (String o : t.split("\\|")) if (o.equals(v)) any = true; if (any == neg) return false;
        }
        return true;
    }

    static final class B { List<float[]> q = new ArrayList<>(); List<Integer> tex = new ArrayList<>(), tint = new ArrayList<>(), face = new ArrayList<>(); }

    Shape shape(int id) {
        Shape s = shapes[id]; if (s != null) return s;
        synchronized (this) { if (shapes[id] == null) shapes[id] = make(G.STATES[id]); return shapes[id]; }
    }

    private Shape make(BlockState st) {
        Shape s = new Shape(); String name = G.name(st); s.light = st.getLightEmission();
        s.wet = !st.getFluidState().isEmpty() && !name.equals("lava");
        if (st.isAir() || name.equals("barrier") || name.equals("light") || name.equals("structure_void")) { s.kind = 0; return s; }
        if (name.equals("water") || name.equals("bubble_column")) { s.kind = 3; s.ar = .05f; s.ag = .2f; s.ab = .4f; return s; }
        B b = new B();
        if (!Special.build(this, st, name, b)) {
            if (name.equals("lava")) cubeModel(b, "block/lava_still");
            else {
                JsonObject bs = json(states, "blockstates", name);
                if (bs.has("variants")) { for (var e : bs.getAsJsonObject("variants").entrySet()) if (match(st, e.getKey())) { apply(b, e.getValue()); break; } }
                else if (bs.has("multipart")) for (JsonElement e : bs.getAsJsonArray("multipart")) { JsonObject o = e.getAsJsonObject(); if (!o.has("when") || when(st, o.getAsJsonObject("when"))) apply(b, o.get("apply")); }
            }
        }
        s.n = b.q.size(); if (s.n == 0) { s.kind = 0; return s; }
        s.q = new float[s.n * F]; s.tex = new int[s.n]; s.tint = new int[s.n]; int tm = Tint.mode(name);
        double r = 0, g = 0, bl = 0; int[] cnt = new int[6]; boolean full = true;
        float x0 = 9, y0 = 9, z0 = 9, x1 = -9, y1 = -9, z1 = -9;
        for (int i = 0; i < s.n; i++) {
            float[] q = b.q.get(i); System.arraycopy(q, 0, s.q, i * F, F); s.tex[i] = b.tex.get(i); s.tint[i] = b.tint.get(i) >= 0 ? tm : 0;
            Tex t = tex.get(s.tex[i]); float[] tc = Tint.color(s.tint[i], 2);
            r += t.ar * tc[0]; g += t.ag * tc[1]; bl += t.ab * tc[2];
            int f = b.face.get(i); if (f < 0) full = false; else cnt[f]++;
            for (int c = 0; c < 4; c++) { float a = (c & 1), d = c >> 1; float px = q[0] + q[3] * a + q[6] * d, py = q[1] + q[4] * a + q[7] * d, pz = q[2] + q[5] * a + q[8] * d; x0 = Math.min(x0, px); x1 = Math.max(x1, px); y0 = Math.min(y0, py); y1 = Math.max(y1, py); z0 = Math.min(z0, pz); z1 = Math.max(z1, pz); }
        }
        s.ar = (float) (r / s.n); s.ag = (float) (g / s.n); s.ab = (float) (bl / s.n);
        s.bx0 = x0 - .001f; s.bx1 = x1 + .001f; s.by0 = y0 - .001f; s.by1 = y1 + .001f; s.bz0 = z0 - .001f; s.bz1 = z1 + .001f;
        for (int c : cnt) if (c == 0) full = false;
        if (full) {
            s.kind = 1; s.cube = new int[6][]; s.opaque = true;
            for (int f = 0; f < 6; f++) { int[] l = new int[cnt[f]]; int k = cnt[f]; for (int i = 0; i < s.n; i++) if (b.face.get(i) == f) l[--k] = i; s.cube[f] = l; if (tex.get(s.tex[l[l.length - 1]]).cut) s.opaque = false; }
        } else s.kind = 2;
        return s;
    }

    void cubeModel(B b, String t) { box(b, 0, 0, 0, 16, 16, 16, t, 0, 0, 16, 16); }
    /** 简易长方体（特殊方块用），所有面共用一段贴图。 */
    void box(B b, double x0, double y0, double z0, double x1, double y1, double z1, String t, double u0, double v0, double u1, double v1) {
        int id = texture(t); Tex tx = tex.get(id); float sw = 16f / 16f;
        for (int f = 0; f < 6; f++) { float[] uv = {(float) u0, (float) v0, (float) u1, (float) v1}; quad(b, f, new float[]{(float) x0, (float) y0, (float) z0}, new float[]{(float) x1, (float) y1, (float) z1}, uv, 0, id, -1, null, 0, 0, 0, false); }
    }

    private void apply(B b, JsonElement e) {
        if (e.isJsonArray()) e = e.getAsJsonArray().get(0);
        JsonObject o = e.getAsJsonObject(); int rx = o.has("x") ? o.get("x").getAsInt() : 0, ry = o.has("y") ? o.get("y").getAsInt() : 0, rz = o.has("z") ? o.get("z").getAsInt() : 0;
        boolean lock = o.has("uvlock") && o.get("uvlock").getAsBoolean();
        model(b, o.get("model").getAsString(), rx, ry, rz, lock);
    }

    void model(B b, String name, int rx, int ry, int rz, boolean lock) {
        Map<String, String> tx = new HashMap<>(); JsonArray els = null; String n = name;
        while (n != null) {
            JsonObject m = json(models, "models", n); if (m.has("textures")) for (var t : m.getAsJsonObject("textures").entrySet()) { JsonElement v = t.getValue(); tx.putIfAbsent(t.getKey(), v.isJsonObject() ? v.getAsJsonObject().get("sprite").getAsString() : v.getAsString()); }
            if (els == null && m.has("elements")) els = m.getAsJsonArray("elements");
            n = m.has("parent") ? m.get("parent").getAsString() : null;
        }
        if (els == null) return;
        for (JsonElement ee : els) {
            JsonObject el = ee.getAsJsonObject(); float[] from = vec(el.getAsJsonArray("from")), to = vec(el.getAsJsonArray("to")); JsonObject rot = el.has("rotation") ? el.getAsJsonObject("rotation") : null;
            for (var fe : el.getAsJsonObject("faces").entrySet()) {
                int f = Arrays.asList(DIRS).indexOf(fe.getKey()); JsonObject fo = fe.getValue().getAsJsonObject(); String t = fo.get("texture").getAsString(); int guard = 0;
                while (t.startsWith("#") && guard++ < 10) t = tx.getOrDefault(t.substring(1), "block/missing"); if (!t.contains("/") ) t = "block/" + t;
                float[] uv = fo.has("uv") ? vec(fo.getAsJsonArray("uv")) : defUv(f, from, to); int ur = fo.has("rotation") ? fo.get("rotation").getAsInt() : 0;
                quad(b, f, from, to, uv, ur, texture(t), fo.has("tintindex") ? fo.get("tintindex").getAsInt() : -1, rot, rx, ry, rz, lock);
            }
        }
    }
    static float[] vec(JsonArray a) { float[] r = new float[a.size()]; for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsFloat(); return r; }
    static float[] defUv(int f, float[] a, float[] c) {
        return switch (f) { case 2 -> new float[]{16 - c[0], 16 - c[1], 16 - a[0], 16 - a[1]}; case 3 -> new float[]{a[0], 16 - c[1], c[0], 16 - a[1]}; case 4 -> new float[]{a[2], 16 - c[1], c[2], 16 - a[1]};
            case 5 -> new float[]{16 - c[2], 16 - c[1], 16 - a[2], 16 - a[1]}; case 1 -> new float[]{a[0], a[2], c[0], c[2]}; default -> new float[]{a[0], 16 - c[2], c[0], 16 - a[2]}; };
    }
    static float[] lockUv(int f, float x, float y, float z) {
        return switch (f) { case 2 -> new float[]{16 - x, 16 - y}; case 3 -> new float[]{x, 16 - y}; case 4 -> new float[]{z, 16 - y}; case 5 -> new float[]{16 - z, 16 - y}; case 1 -> new float[]{x, z}; default -> new float[]{x, 16 - z}; };
    }

    void quad(B b, int f, float[] a, float[] c, float[] uv, int ur, int tid, int tint, JsonObject rot, int rx, int ry, int rz, boolean lock) {
        float x0 = a[0], y0 = a[1], z0 = a[2], x1 = c[0], y1 = c[1], z1 = c[2];
        float[] tl, tr, bl;
        switch (f) {
            case 2 -> { tl = p(x1, y1, z0); tr = p(x0, y1, z0); bl = p(x1, y0, z0); }
            case 3 -> { tl = p(x0, y1, z1); tr = p(x1, y1, z1); bl = p(x0, y0, z1); }
            case 4 -> { tl = p(x0, y1, z0); tr = p(x0, y1, z1); bl = p(x0, y0, z0); }
            case 5 -> { tl = p(x1, y1, z1); tr = p(x1, y1, z0); bl = p(x1, y0, z1); }
            case 1 -> { tl = p(x0, y1, z0); tr = p(x1, y1, z0); bl = p(x0, y1, z1); }
            default -> { tl = p(x0, y0, z1); tr = p(x1, y0, z1); bl = p(x0, y0, z0); }
        }
        float[][] uvs = {{uv[0], uv[1]}, {uv[0], uv[3]}, {uv[2], uv[3]}, {uv[2], uv[1]}}; int k = (ur / 90) & 3;
        float[] uTL = uvs[k], uBL = uvs[(1 + k) & 3], uTR = uvs[(3 + k) & 3];
        boolean axis = true;
        if (rot != null) { elementRot(tl, rot); elementRot(tr, rot); elementRot(bl, rot); axis = !tilted(rot); }
        variantRot(tl, rx, ry, rz); variantRot(tr, rx, ry, rz); variantRot(bl, rx, ry, rz);
        float[] e1 = {tr[0] - tl[0], tr[1] - tl[1], tr[2] - tl[2]}, e2 = {bl[0] - tl[0], bl[1] - tl[1], bl[2] - tl[2]};
        // 外法线 = e2 x e1（TL->BL 叉 TL->TR）
        float nx = e2[1] * e1[2] - e2[2] * e1[1], ny = e2[2] * e1[0] - e2[0] * e1[2], nz = e2[0] * e1[1] - e2[1] * e1[0]; float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); if (len < 1e-6) return; nx /= len; ny /= len; nz /= len;
        int face = -1; if (axis) for (int i = 0; i < 6; i++) if (nx * DN[i][0] + ny * DN[i][1] + nz * DN[i][2] > .999) face = i;
        if (lock && face >= 0) { uTL = lockUv(face, tl[0], tl[1], tl[2]); uTR = lockUv(face, tr[0], tr[1], tr[2]); uBL = lockUv(face, bl[0], bl[1], bl[2]); }
        float s = 1 / 16f; float[] q = new float[F];
        q[0] = tl[0] * s; q[1] = tl[1] * s; q[2] = tl[2] * s; for (int i = 0; i < 3; i++) { q[3 + i] = e1[i] * s; q[6 + i] = e2[i] * s; }
        q[9] = nx; q[10] = ny; q[11] = nz; q[12] = uTL[0] * s; q[13] = uTL[1] * s; q[14] = (uTR[0] - uTL[0]) * s; q[15] = (uTR[1] - uTL[1]) * s; q[16] = (uBL[0] - uTL[0]) * s; q[17] = (uBL[1] - uTL[1]) * s;
        q[18] = 1 / (q[3] * q[3] + q[4] * q[4] + q[5] * q[5]); q[19] = 1 / (q[6] * q[6] + q[7] * q[7] + q[8] * q[8]);
        // 是否整面
        int full = -1; if (face >= 0) { float eps = .01f; float ww = Math.abs(q[3]) + Math.abs(q[4]) + Math.abs(q[5]), hh = Math.abs(q[6]) + Math.abs(q[7]) + Math.abs(q[8]); float pos = q[0] * DN[face][0] + q[1] * DN[face][1] + q[2] * DN[face][2]; boolean edge = (face & 1) == 1 || face == 3 || face == 5 ? Math.abs(pos - 1) < eps : Math.abs(pos) < eps; if (edge && Math.abs(ww - 1) < eps && Math.abs(hh - 1) < eps) full = face; }
        b.q.add(q); b.tex.add(tid); b.tint.add(tint); b.face.add(full);
    }
    static float[] p(float x, float y, float z) { return new float[]{x, y, z}; }
    static boolean tilted(JsonObject r) { if (r.has("angle")) return Math.abs(r.get("angle").getAsFloat() % 90) > .01; for (String k : new String[]{"x", "y", "z"}) if (r.has(k) && Math.abs(r.get(k).getAsFloat() % 90) > .01) return true; return false; }
    static void elementRot(float[] v, JsonObject r) {
        float[] o = r.has("origin") ? vec(r.getAsJsonArray("origin")) : new float[]{8, 8, 8}; boolean rs = r.has("rescale") && r.get("rescale").getAsBoolean();
        v[0] -= o[0]; v[1] -= o[1]; v[2] -= o[2];
        if (r.has("axis")) {
            String ax = r.get("axis").getAsString(); double an = Math.toRadians(r.get("angle").getAsFloat()); if (rs) { float sc = (float) (1 / Math.cos(an)); if (!ax.equals("x")) v[0] *= sc; if (!ax.equals("y")) v[1] *= sc; if (!ax.equals("z")) v[2] *= sc; } rotAx(v, ax, an);
        } else for (String ax : new String[]{"x", "y", "z"}) if (r.has(ax)) rotAx(v, ax, Math.toRadians(r.get(ax).getAsFloat()));
        v[0] += o[0]; v[1] += o[1]; v[2] += o[2];
    }
    static void rotAx(float[] v, String ax, double t) {
        double c = Math.cos(t), s = Math.sin(t), x = v[0], y = v[1], z = v[2];
        switch (ax) { case "x" -> { v[1] = (float) (y * c - z * s); v[2] = (float) (y * s + z * c); } case "y" -> { v[0] = (float) (x * c + z * s); v[2] = (float) (-x * s + z * c); } default -> { v[0] = (float) (x * c - y * s); v[1] = (float) (x * s + y * c); } }
    }
    static void variantRot(float[] v, int rx, int ry, int rz) {
        if (rx == 0 && ry == 0 && rz == 0) return; v[0] -= 8; v[1] -= 8; v[2] -= 8; if (rz != 0) rotAx(v, "z", -Math.toRadians(rz)); if (rx != 0) rotAx(v, "x", -Math.toRadians(rx)); if (ry != 0) rotAx(v, "y", -Math.toRadians(ry)); v[0] += 8; v[1] += 8; v[2] += 8;
    }
}
