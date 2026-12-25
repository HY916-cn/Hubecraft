package lobby;

import com.google.gson.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;

/** 透视预览的第二遍绘制：告示牌文字、悬浮文字、展示框、展示架物品、旗帜、船与人物。贴图面片按深度叠加到画面上，字形与游戏一致。 */
final class Props {
    /** 左上角 o，右向量 u，下向量 v（世界坐标）；px 为 ARGB；lit 为自发光；range 为可见距离。 */
    record Quad(double[] o, double[] u, double[] v, int[] px, int w, int h, boolean lit, double range, float shade) {}
    final Render r; final G g; final List<Quad> fixed = new ArrayList<>(); final List<CompoundTag> labels = new ArrayList<>();

    Props(Render r) {
        this.r = r; this.g = r.g; for (var e : g.be.entrySet()) { int[] p = G.unpack(e.getKey()); BlockState s = g.get(p[0], p[1], p[2]); String n = G.name(s); CompoundTag t = parse(e.getValue()); if (n.contains("sign")) sign(p, s, n, t); else if (n.endsWith("wall_banner")) banner(p, s, n, t); else if (n.endsWith("_shelf")) shelf(p, s, t); }
        for (String q : g.ents) { CompoundTag t = parse(q); String id = t.getStringOr("id", "").replace("minecraft:", ""); double[] p = pos(t); switch (id) { case "text_display" -> labels.add(t); case "item_frame", "glow_item_frame" -> frame(p, t, id.startsWith("glow")); case "block_display" -> display(p, t); case "painting" -> painting(p, t); case "mannequin", "armor_stand" -> person(p, yaw(t), t, id.equals("mannequin")); default -> { if (id.endsWith("_boat")) boat(p, yaw(t), id.replace("_boat", "")); } } }
    }
    static CompoundTag parse(String s) { try { return TagParser.parseCompoundFully(s); } catch (Exception e) { throw new IllegalArgumentException(s, e); } }
    static double[] pos(CompoundTag t) { ListTag l = t.getListOrEmpty("Pos"); return new double[]{l.getDoubleOr(0, 0), l.getDoubleOr(1, 0), l.getDoubleOr(2, 0)}; }
    static double yaw(CompoundTag t) { return t.getListOrEmpty("Rotation").getFloatOr(0, 0); }

    // ---------- 贴图与字形 ----------
    static final Map<String, BufferedImage> IMG = new HashMap<>();
    static BufferedImage img(String path) { return IMG.computeIfAbsent(path, k -> { try (InputStream in = Props.class.getResourceAsStream("/assets/minecraft/textures/" + k + ".png")) { return in == null ? null : ImageIO.read(in); } catch (IOException e) { return null; } }); }
    /** 每个字形：2 倍像素的点阵行，与前进宽度（字体像素）。 */
    record Glyph(int[] rows, int w, int adv) {}
    static final Map<Integer, Glyph> GLYPH = new HashMap<>(); static Map<Integer, String> HEX;
    static void bitmap() {
        try (Reader rd = new InputStreamReader(Props.class.getResourceAsStream("/assets/minecraft/font/include/default.json"), "UTF-8")) {
            for (JsonElement e : JsonParser.parseReader(rd).getAsJsonObject().getAsJsonArray("providers")) { JsonObject o = e.getAsJsonObject(); int hh = o.has("height") ? o.get("height").getAsInt() : 8, asc = o.get("ascent").getAsInt(); BufferedImage im = img(o.get("file").getAsString().replace("minecraft:", "").replace(".png", "")); JsonArray cs = o.getAsJsonArray("chars"); int n = cs.get(0).getAsString().codePointCount(0, cs.get(0).getAsString().length()), cw = im.getWidth() / n, ch = im.getHeight() / cs.size(); if (hh != 8) continue;
                for (int j = 0; j < cs.size(); j++) { int[] cp = cs.get(j).getAsString().codePoints().toArray(); for (int i = 0; i < cp.length; i++) { if (cp[i] == 0 || GLYPH.containsKey(cp[i])) continue; int[] rows = new int[20]; int w = 0; for (int y = 0; y < ch; y++) for (int x = 0; x < cw; x++) if ((Models.rgb(im, i * cw + x, j * ch + y) >>> 24) > 20) { w = Math.max(w, x + 1); for (int k = 0; k < 2; k++) { int ry = (y + 7 - asc) * 2 + k; if (ry >= 0 && ry < 20) rows[ry] |= 3 << (x * 2); } } GLYPH.put(cp[i], new Glyph(rows, w * 2, w + 1)); } } }
        } catch (IOException e) { throw new UncheckedIOException(e); } GLYPH.put((int) ' ', new Glyph(new int[20], 0, 4));
    }
    static synchronized Glyph glyph(int c) {
        if (HEX == null) { HEX = new HashMap<>(); bitmap(); String f = System.getProperty("unifont"); if (f != null) try (var z = new java.util.zip.ZipFile(f)) { for (var e : Collections.list(z.entries())) if (e.getName().endsWith(".hex")) new BufferedReader(new InputStreamReader(z.getInputStream(e))).lines().forEach(l -> { int i = l.indexOf(':'); HEX.put(Integer.parseInt(l.substring(0, i), 16), l.substring(i + 1)); }); } catch (IOException e) { throw new UncheckedIOException(e); } }
        return GLYPH.computeIfAbsent(c, k -> { int[] rows = new int[20]; String h = HEX.get(k); if (h == null) return awt(k); int n = h.length() / 16, bits = n * 4, lo = bits, hi = 0; for (int y = 0; y < 16; y++) { int v = Integer.parseInt(h.substring(y * n, y * n + n), 16); for (int x = 0; x < bits; x++) if ((v >> (bits - 1 - x) & 1) == 1) { rows[y] |= 1 << x; lo = Math.min(lo, x); hi = Math.max(hi, x); } } if (k >= 0x3001 && k <= 0x9fff || k >= 0xff01 && k <= 0xff5e) { lo = 0; hi = 15; } int l0 = lo; for (int y = 0; y < 16; y++) rows[y] >>= l0; return new Glyph(rows, hi - lo + 1, (hi - lo + 1) / 2 + 1); });
    }
    static Glyph awt(int c) { BufferedImage im = new BufferedImage(16, 20, BufferedImage.TYPE_BYTE_GRAY); var q = im.createGraphics(); q.setFont(new java.awt.Font("PingFang SC", java.awt.Font.PLAIN, 16)); q.drawString(new String(Character.toChars(c)), 0, 14); q.dispose(); int[] rows = new int[20]; for (int y = 0; y < 20; y++) for (int x = 0; x < 16; x++) if (im.getRaster().getSample(x, y, 0) > 110) rows[y] |= 1 << x; return new Glyph(rows, 16, 9); }
    static int width(String s) { return s.codePoints().map(c -> glyph(c).adv).sum(); }
    /** 排版：每行居中，画布宽 w（字体像素），行高 lh；glow 时加深色描边。返回 2 倍像素的 ARGB。 */
    static int[] text(String[] l, int w, int lh, int rgb, boolean glow, int bg) {
        int W = w * 2, H = l.length * lh * 2; int[] px = new int[W * H]; Arrays.fill(px, bg); int dark = 0xff000000 | (int) ((rgb >> 16 & 255) * .4) << 16 | (int) ((rgb >> 8 & 255) * .4) << 8 | (int) ((rgb & 255) * .4); int main = glow ? 0xff000000 | rgb : dark;
        for (int pass = glow ? 0 : 1; pass < 2; pass++) for (int i = 0; i < l.length; i++) { int x = w - width(l[i]); for (int c : l[i].codePoints().toArray()) { Glyph q = glyph(c); for (int y = 0; y < 20; y++) for (int k = 0; k < q.w; k++) if ((q.rows[y] >> k & 1) == 1) { int X = x + k, Y = i * lh * 2 + y + 2; if (pass == 1) dot(px, W, H, X, Y, main); else for (int a = -2; a <= 2; a += 2) for (int b = -2; b <= 2; b += 2) dot(px, W, H, X + a, Y + b, dark); } x += q.adv * 2; } } return px;
    }
    static void dot(int[] px, int w, int h, int x, int y, int c) { if (x >= 0 && y >= 0 && x < w && y < h) px[y * w + x] = c; }

    // ---------- 面片 ----------
    static double[] face(String f) { return switch (f) { case "south" -> new double[]{0, 1}; case "north" -> new double[]{0, -1}; case "east" -> new double[]{1, 0}; default -> new double[]{-1, 0}; }; }
    static double[] dir(double yaw) { double a = Math.toRadians(yaw); return new double[]{-Math.sin(a), Math.cos(a)}; }
    /** 竖直面片：中心 (x,y,z)，朝向 f，宽 w 高 h。 */
    static Quad wall(double x, double y, double z, double[] f, double w, double h, int[] px, int pw, int ph, boolean lit, double range, float shade) { double rx = f[1], rz = -f[0]; return new Quad(new double[]{x - rx * w / 2, y + h / 2, z - rz * w / 2}, new double[]{rx * w, 0, rz * w}, new double[]{0, -h, 0}, px, pw, ph, lit, range, shade); }
    static final Set<String> WIDE = new TreeSet<>();
    void sign(int[] p, BlockState s, String n, CompoundTag t) {
        boolean hang = n.contains("hanging"), wall = n.contains("wall"); String fc = G.prop(s, "facing"); double yaw = fc != null ? switch (fc) { case "south" -> 0; case "west" -> 90; case "north" -> 180; default -> 270; } : Integer.parseInt(G.prop(s, "rotation")) * 22.5;
        for (int k = 0; k < (wall && !hang ? 1 : 2); k++) {
            CompoundTag side = t.getCompoundOrEmpty(k == 0 ? "front_text" : "back_text"); ListTag m = side.getListOrEmpty("messages"); String[] l = new String[4]; boolean any = false; for (int i = 0; i < 4; i++) { l[i] = m.getStringOr(i, ""); any |= !l[i].isBlank(); if (width(l[i]) > (hang ? 60 : 90)) WIDE.add(p[0] + "," + p[1] + "," + p[2] + " " + l[i]); } if (!any) continue;
            double[] f = dir(yaw + k * 180), b = dir(yaw); int w = hang ? 64 : 94, lh = hang ? 9 : 10; double sc = .015625 * (hang ? .9 : 2 / 3.0); boolean glow = side.getBooleanOr("has_glowing_text", false); int[] px = text(l, w, lh, DyeColor.byName(side.getStringOr("color", "black"), DyeColor.BLACK).getTextColor(), glow, 0);
            double cy = hang ? .305 : wall ? .5208 : .8333, off = hang ? .073 : .0467, back = wall && !hang ? -.4375 : 0; fixed.add(wall(p[0] + .5 + b[0] * back + f[0] * off, p[1] + cy, p[2] + .5 + b[1] * back + f[1] * off, f, w * sc, 4 * lh * sc, px, w * 2, 4 * lh * 2, glow, 64, 1));
        }
    }
    void banner(int[] p, BlockState s, String n, CompoundTag t) {
        double[] f = face(G.prop(s, "facing")); int[] px = new int[800]; layer(px, "base", DyeColor.byName(n.replace("_wall_banner", ""), DyeColor.WHITE)); for (Tag q : t.getListOrEmpty("patterns")) { CompoundTag c = (CompoundTag) q; layer(px, c.getStringOr("pattern", "").replace("minecraft:", ""), DyeColor.byName(c.getStringOr("color", "white"), DyeColor.WHITE)); }
        fixed.add(wall(p[0] + .5 - f[0] * .36, p[1] + .0208, p[2] + .5 - f[1] * .36, f, .8333, 1.6667, px, 20, 40, false, 64, Math.abs(f[0]) > .5 ? .8f : .95f));
    }
    static void layer(int[] px, String name, DyeColor c) { BufferedImage im = img("entity/banner/" + name); if (im == null) return; int d = c.getTextureDiffuseColor(); for (int y = 0; y < 40; y++) for (int x = 0; x < 20; x++) { int q = Models.rgb(im, x + 1, y + 1), a = q >>> 24; if (a == 0) continue; int o = px[y * 20 + x], v = 0xff; for (int k = 16; k >= 0; k -= 8) { int n = (q >> k & 255) * (d >> k & 255) / 255; v = v << 8 | (n * a + (o >> k & 255) * (255 - a)) / 255; } px[y * 20 + x] = v; } }
    static final Set<String> MISS = new TreeSet<>();
    static int[] pixels(BufferedImage im, int x0, int y0, int w, int h, int tint) { int[] o = new int[w * h]; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { if (x0 + x >= im.getWidth() || y0 + y >= im.getHeight()) continue; int c = Models.rgb(im, x0 + x, y0 + y); if (tint != 0xffffff) c = c & 0xff000000 | (c >> 16 & 255) * (tint >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (tint >> 8 & 255) / 255 << 8 | (c & 255) * (tint & 255) / 255; o[y * w + x] = c; } return o; }
    static int[] icon(String id) { id = id.replace("minecraft:", ""); for (String k : new String[]{"item/" + id, "block/" + id, "item/" + id + "_00", "block/" + id + "_front", "block/" + id + "_side", "block/" + id + "_top", "item/" + id + "_standby"}) { BufferedImage im = img(k); if (im != null) return pixels(im, 0, 0, 16, 16, 0xffffff); } MISS.add(id); return null; }
    void painting(double[] p, CompoundTag t) { String v = t.getStringOr("variant", "").replace("minecraft:", ""); BufferedImage im = img("painting/" + v); if (im == null) { MISS.add(v); return; } double[] f = face(new String[]{"south", "west", "north", "east"}[t.getByteOr("facing", (byte) 0)]); int w = im.getWidth(), h = im.getHeight(); fixed.add(wall(p[0] + f[0] * .032, p[1], p[2] + f[1] * .032, f, w / 16.0, h / 16.0, pixels(im, 0, 0, w, h, 0xffffff), w, h, false, 160, .95f)); }
    void shelf(int[] p, BlockState s, CompoundTag t) { double[] f = face(G.prop(s, "facing")); for (Tag q : t.getListOrEmpty("Items")) { CompoundTag c = (CompoundTag) q; int[] px = icon(c.getStringOr("id", "")); if (px == null) continue; double o = (c.getByteOr("Slot", (byte) 0) - 1) * .3125; fixed.add(wall(p[0] + .5 + f[1] * o - f[0] * .14, p[1] + .42, p[2] + .5 - f[0] * o - f[1] * .14, f, .27, .27, px, 16, 16, false, 48, .95f)); } }
    void frame(double[] p, CompoundTag t, boolean glow) {
        int fc = t.getByteOr("Facing", (byte) 3); CompoundTag it = t.getCompoundOrEmpty("Item"); int[] px; int n = 16; double size = .5; String id = it.getStringOr("id", ""); double off = t.getByteOr("Invisible", (byte) 0) != 0 ? .492 : .43;
        if (id.endsWith("filled_map")) { byte[] m = MapArt.MAPS.get(it.getCompoundOrEmpty("components").getIntOr("minecraft:map_id", -1)); if (m == null) return; px = new int[16384]; for (int i = 0; i < px.length; i++) px[i] = m[i] == 0 ? 0 : 0xff000000 | MapArt.PAL[m[i] & 255]; n = 128; size = 1; } else px = icon(id); if (px == null) return;
        if (fc < 2) { int s = fc == 1 ? 1 : -1; fixed.add(new Quad(new double[]{p[0] - size / 2, p[1] - s * off, p[2] - s * size / 2}, new double[]{size, 0, 0}, new double[]{0, 0, s * size}, px, n, n, glow, 64, 1)); return; } double[] f = face(new String[]{"north", "south", "west", "east"}[fc - 2]); fixed.add(wall(p[0] - f[0] * off, p[1], p[2] - f[1] * off, f, size, size, px, n, n, glow, 64, .95f));
    }
    /** 长方体：底面中心 (x,y,z)，朝向 f，尺寸 w×h×d（格），贴图左上角 (u,v)，像素尺寸 pw×ph×pd。 */
    void box(double x, double y, double z, double[] f, double w, double h, double d, BufferedImage im, int u, int v, int pw, int ph, int pd, int tint) {
        double rx = -f[1], rz = f[0]; double[] back = {-f[0], -f[1]}, right = {rx, rz}, left = {-rx, -rz}; double cy = y + h / 2; fixed.add(wall(x + f[0] * d / 2, cy, z + f[1] * d / 2, f, w, h, pixels(im, u + pd, v + pd, pw, ph, tint), pw, ph, false, 64, .9f)); fixed.add(wall(x - f[0] * d / 2, cy, z - f[1] * d / 2, back, w, h, pixels(im, u + 2 * pd + pw, v + pd, pw, ph, tint), pw, ph, false, 64, .85f));
        fixed.add(wall(x + rx * w / 2, cy, z + rz * w / 2, right, d, h, pixels(im, u, v + pd, pd, ph, tint), pd, ph, false, 64, .7f)); fixed.add(wall(x - rx * w / 2, cy, z - rz * w / 2, left, d, h, pixels(im, u + pd + pw, v + pd, pd, ph, tint), pd, ph, false, 64, .7f));
        fixed.add(new Quad(new double[]{x + rx * w / 2 - f[0] * d / 2, y + h, z + rz * w / 2 - f[1] * d / 2}, new double[]{-rx * w, 0, -rz * w}, new double[]{f[0] * d, 0, f[1] * d}, pixels(im, u + pd, v, pw, pd, tint), pw, pd, false, 64, 1));
    }
    void person(double[] p, double yaw, CompoundTag t, boolean skin) {
        double[] f = dir(yaw); double k = .9375 / 16; BufferedImage s = img("entity/player/wide/steve"); double[][] part = {{2, 0, 4, 12, 4, 0, 16}, {-2, 0, 4, 12, 4, 0, 16}, {0, 12, 8, 12, 4, 16, 16}, {6, 12, 4, 12, 4, 40, 16}, {-6, 12, 4, 12, 4, 40, 16}, {0, 24, 8, 8, 8, 0, 0}};
        if (skin) for (double[] q : part) part(p, f, k, q, 0, s, 0xffffff); CompoundTag eq = t.getCompoundOrEmpty("equipment"); for (String slot : new String[]{"legs", "feet", "chest", "head"}) { CompoundTag it = eq.getCompoundOrEmpty(slot); String id = it.getStringOr("id", "").replace("minecraft:", ""); if (id.isEmpty()) continue; BufferedImage im = img((slot.equals("legs") ? "entity/equipment/humanoid_leggings/" : "entity/equipment/humanoid/") + id.substring(0, id.indexOf('_')).replace("golden", "gold")); if (im == null) { MISS.add(id); continue; } int tint = it.getCompoundOrEmpty("components").getIntOr("minecraft:dyed_color", 0xffffff); int[] use = switch (slot) { case "head" -> new int[]{5}; case "chest" -> new int[]{2, 3, 4}; case "legs" -> new int[]{0, 1, 2}; default -> new int[]{0, 1}; }; for (int i : use) part(p, f, k, part[i], slot.equals("legs") ? .5 : 1, im, tint); }
        String name = t.getCompoundOrEmpty("CustomName").getStringOr("text", ""); if (!name.isEmpty()) { CompoundTag l = new CompoundTag(); l.putString("name", name); l.putDouble("x", p[0]); l.putDouble("y", p[1] + 2.05); l.putDouble("z", p[2]); labels.add(l); }
    }
    void part(double[] p, double[] f, double k, double[] q, double grow, BufferedImage im, int tint) { double rx = -f[1], rz = f[0]; box(p[0] + rx * q[0] * k, p[1] + (q[1] - grow) * k, p[2] + rz * q[0] * k, f, (q[2] + 2 * grow) * k, (q[3] + 2 * grow) * k, (q[4] + 2 * grow) * k, im, (int) q[5], (int) q[6], (int) q[2], (int) q[3], (int) q[4], tint); }
    void boat(double[] p, double yaw, String wood) { BufferedImage im = img("block/" + wood + "_planks"); double[] f = dir(yaw); double rx = -f[1], rz = f[0]; box(p[0], p[1] + .05, p[2], f, 1, .19, 1.75, im, 0, 0, 16, 3, 16, 0xffffff); for (int s = -1; s <= 1; s += 2) { box(p[0] + rx * s * .56, p[1] + .1, p[2] + rz * s * .56, f, .125, .46, 1.75, im, 0, 0, 2, 7, 16, 0xdddddd); box(p[0] + f[0] * s * .94, p[1] + .1, p[2] + f[1] * s * .94, f, 1, .46, .125, im, 0, 0, 16, 7, 2, 0xdddddd); } }
    /** 悬浮文字与人物名牌；跟随类文字按相机朝向摆放。 */
    Quad label(CompoundTag t, double camYaw) {
        if (t.contains("name")) { String s = t.getStringOr("name", ""); int w = width(s) + 2; return wall(t.getDoubleOr("x", 0), t.getDoubleOr("y", 0) + .125, t.getDoubleOr("z", 0), dir(camYaw + 180), w * .025, .25, text(new String[]{s}, w, 10, 0xffaa00, true, 0x40000000), w * 2, 20, true, 64, 1); }
        double[] p = pos(t); double k = t.getCompoundOrEmpty("transformation").getListOrEmpty("scale").getFloatOr(0, 1); CompoundTag x = t.getCompoundOrEmpty("text"); String s = x.getStringOr("text", ""); var c = net.minecraft.network.chat.TextColor.parseColor(x.getStringOr("color", "white")).result().orElseThrow(); int w = width(s) + 2; boolean turn = t.getStringOr("billboard", "fixed").equals("vertical");
        int[] px = text(new String[]{s}, w, 10, c.getValue(), true, t.getIntOr("background", 0x40000000)); return wall(p[0], p[1] + .125 * k, p[2], dir(turn ? camYaw + 180 : yaw(t)), w * .025 * k, .25 * k, px, w * 2, 20, true, 64 * t.getFloatOr("view_range", 1), 1);
    }

    // ---------- 缩微方块 ----------
    /** 方块展示实体：单位立方体经右转、缩放、左转、平移后的六个面，仅支持整方块。 */
    void display(double[] p, CompoundTag t) {
        CompoundTag bs = t.getCompoundOrEmpty("block_state"), pr = bs.getCompoundOrEmpty("properties"); StringBuilder kv = new StringBuilder(); for (String k : pr.keySet()) kv.append(kv.length() > 0 ? "," : "").append(k).append("=").append(pr.getStringOr(k, "")); BlockState st = G.b(bs.getStringOr("id", "stone").replace("minecraft:", "") + (kv.length() > 0 ? "[" + kv + "]" : "")); Models.Shape s = r.m.shape(G.id(st)); if (s.kind != 1 && s.kind != 2) { MISS.add(G.name(st)); return; } CompoundTag f = t.getCompoundOrEmpty("transformation"); double[] l = nums(f, "left_rotation", 4), rt = nums(f, "right_rotation", 4), sc = nums(f, "scale", 3), tr = nums(f, "translation", 3); double range = 64 * t.getFloatOr("view_range", 1); boolean lit = t.contains("brightness");
        if (s.kind == 2) { // 花草、台阶、灯笼等：逐个面片按贴图坐标取样
            for (int k = 0; k < s.n; k++) { int o = k * Models.F; float[] q = s.q; double[][] v = new double[3][]; for (int i = 0; i < 3; i++) { int e = i == 0 ? -1 : i == 1 ? 3 : 6; double[] a = turn(rt, q[o] + (e < 0 ? 0 : q[o + e]), q[o + 1] + (e < 0 ? 0 : q[o + e + 1]), q[o + 2] + (e < 0 ? 0 : q[o + e + 2])); a = turn(l, a[0] * sc[0], a[1] * sc[1], a[2] * sc[2]); v[i] = new double[]{p[0] + tr[0] + a[0], p[1] + tr[1] + a[1], p[2] + tr[2] + a[2]}; }
                double[] u = {v[1][0] - v[0][0], v[1][1] - v[0][1], v[1][2] - v[0][2]}, w = {v[2][0] - v[0][0], v[2][1] - v[0][1], v[2][2] - v[0][2]}, n = {w[1] * u[2] - w[2] * u[1], w[2] * u[0] - w[0] * u[2], w[0] * u[1] - w[1] * u[0]}; double len = Math.sqrt(dot(n, n)); if (len < 1e-9) continue; Models.Tex x = r.m.tex.get(s.tex[k]); float[] tc = Tint.color(s.tint[k], 2); int[] px = new int[256];
                for (int j = 0; j < 16; j++) for (int i = 0; i < 16; i++) { double a = (i + .5) / 16, b = (j + .5) / 16; int tx = Math.floorMod((int) Math.floor((q[o + 12] + q[o + 14] * a + q[o + 16] * b) * x.w), x.w), ty = Math.floorMod((int) Math.floor((q[o + 13] + q[o + 15] * a + q[o + 17] * b) * x.h), x.h), m = (ty * x.w + tx) * 4; px[j * 16 + i] = (int) (x.mip[0][m + 3] * 255) << 24 | gam(x.mip[0][m] * tc[0]) << 16 | gam(x.mip[0][m + 1] * tc[1]) << 8 | gam(x.mip[0][m + 2] * tc[2]); }
                fixed.add(new Quad(v[0], u, w, px, 16, 16, lit, range, (float) (.74 + .24 * n[1] / len - .1 * Math.abs(n[0] / len)))); }
            return;
        }
        // 每个面：左上角、右、下三个角（从外侧看）
        int[][][] c = {{{0, 0, 1}, {1, 0, 1}, {0, 0, 0}}, {{0, 1, 0}, {1, 1, 0}, {0, 1, 1}}, {{1, 1, 0}, {0, 1, 0}, {1, 0, 0}}, {{0, 1, 1}, {1, 1, 1}, {0, 0, 1}}, {{0, 1, 0}, {0, 1, 1}, {0, 0, 0}}, {{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}};
        for (int k = 0; k < 6; k++) { double[][] v = new double[3][]; for (int i = 0; i < 3; i++) { double[] a = turn(rt, c[k][i][0], c[k][i][1], c[k][i][2]); a = turn(l, a[0] * sc[0], a[1] * sc[1], a[2] * sc[2]); v[i] = new double[]{p[0] + tr[0] + a[0], p[1] + tr[1] + a[1], p[2] + tr[2] + a[2]}; } double[] u = {v[1][0] - v[0][0], v[1][1] - v[0][1], v[1][2] - v[0][2]}, w = {v[2][0] - v[0][0], v[2][1] - v[0][1], v[2][2] - v[0][2]}; double[] n = {w[1] * u[2] - w[2] * u[1], w[2] * u[0] - w[0] * u[2], w[0] * u[1] - w[1] * u[0]}; double len = Math.sqrt(dot(n, n)); if (len < 1e-9) continue; int q = s.cube[k][s.cube[k].length - 1]; Models.Tex x = r.m.tex.get(s.tex[q]); int[] px = new int[x.w * x.h]; int tint = s.tint[q]; for (int i = 0; i < px.length; i++) { int o = i * 4; px[i] = (int) (x.mip[0][o + 3] * 255) << 24 | gam(x.mip[0][o]) << 16 | gam(x.mip[0][o + 1]) << 8 | gam(x.mip[0][o + 2]); } fixed.add(new Quad(v[0], u, w, px, x.w, x.h, lit, range, (float) (.74 + .24 * n[1] / len - .1 * Math.abs(n[0] / len)))); }
    }
    static int gam(float v) { return Math.max(0, Math.min(255, (int) Math.round(Math.pow(v, 1 / 2.2) * 255))); }
    static double[] nums(CompoundTag t, String k, int n) { ListTag l = t.getListOrEmpty(k); double[] o = new double[n]; for (int i = 0; i < n; i++) o[i] = l.getFloatOr(i, i == 3 ? 1 : 0); return o; }
    static double[] turn(double[] q, double x, double y, double z) { double tx = 2 * (q[1] * z - q[2] * y), ty = 2 * (q[2] * x - q[0] * z), tz = 2 * (q[0] * y - q[1] * x); return new double[]{x + q[3] * tx + q[1] * tz - q[2] * ty, y + q[3] * ty + q[2] * tx - q[0] * tz, z + q[3] * tz + q[0] * ty - q[1] * tx}; }

    // ---------- 合成 ----------
    void draw(BufferedImage im, double[] eye, double yaw, double[][] b, double th, double tv) {
        int W = im.getWidth(), H = im.getHeight(); List<Quad> qs = new ArrayList<>(fixed); for (CompoundTag l : labels) qs.add(label(l, yaw)); Map<Quad, Double> far = new IdentityHashMap<>(); double[] near = new double[W * H]; Arrays.fill(near, 1e9); qs.removeIf(q -> { double s = 0; for (int i = 0; i < 3; i++) { double c = q.o[i] + (q.u[i] + q.v[i]) / 2 - eye[i]; s += c * c; } far.put(q, s); return s > q.range * q.range; }); qs.sort((x, y) -> Double.compare(far.get(y), far.get(x)));
        for (Quad q : qs) {
            double x0 = 9e9, y0 = 9e9, x1 = -9e9, y1 = -9e9; int behind = 0; for (int c = 0; c < 4; c++) { double[] d = new double[3]; for (int i = 0; i < 3; i++) d[i] = q.o[i] + q.u[i] * (c & 1) + q.v[i] * (c >> 1) - eye[i]; double z = dot(d, b[0]); if (z < .05) { behind++; continue; } double sx = (dot(d, b[1]) / z / th + 1) / 2 * W, sy = (1 - dot(d, b[2]) / z / tv) / 2 * H; x0 = Math.min(x0, sx); x1 = Math.max(x1, sx); y0 = Math.min(y0, sy); y1 = Math.max(y1, sy); } if (behind == 4) continue; if (behind > 0) { x0 = 0; y0 = 0; x1 = W; y1 = H; }
            int ax = Math.max(0, (int) x0 - 1), bx = Math.min(W - 1, (int) x1 + 1), ay = Math.max(0, (int) y0 - 1), by = Math.min(H - 1, (int) y1 + 1); if (ax > bx || ay > by) continue; double[] n = {q.v[1] * q.u[2] - q.v[2] * q.u[1], q.v[2] * q.u[0] - q.v[0] * q.u[2], q.v[0] * q.u[1] - q.v[1] * q.u[0]}; double[] rel = {q.o[0] - eye[0], q.o[1] - eye[1], q.o[2] - eye[2]}; double on = dot(rel, n), uu = dot(q.u, q.u), vv = dot(q.v, q.v); if (on >= 0) continue; float bright = q.lit ? q.shade : q.shade * light(q);
            IntStream.rangeClosed(ay, by).parallel().forEach(y -> { Render.Hit h = new Render.Hit(); for (int x = ax; x <= bx; x++) { double R = 0, G2 = 0, B = 0, A = 0, Z = 1e9; for (int s = 0; s < 9; s++) { double cu = ((x + (s % 3 + .5) / 3) / W * 2 - 1) * th, cv = (1 - (y + (s / 3 + .5) / 3) / H * 2) * tv; double[] d = new double[3]; for (int i = 0; i < 3; i++) d[i] = b[0][i] + b[1][i] * cu + b[2][i] * cv; double dn = dot(d, n); if (dn >= -1e-9) continue; double t = on / dn; double[] hp = {d[0] * t - rel[0], d[1] * t - rel[1], d[2] * t - rel[2]}; double u = dot(hp, q.u) / uu, v = dot(hp, q.v) / vv; if (u < 0 || v < 0 || u >= 1 || v >= 1) continue; int c = q.px[(int) (v * q.h) * q.w + (int) (u * q.w)]; if (c >>> 24 == 0) continue; double len = Math.sqrt(dot(d, d)), far2 = t * len; if (r.cast(h, eye[0], eye[1], eye[2], d[0] / len + 1e-9, d[1] / len + 1e-9, d[2] / len + 1e-9, far2 - .012, true, true, 0)) continue; double a = (c >>> 24) / 255.0; R += (c >> 16 & 255) * a; G2 += (c >> 8 & 255) * a; B += (c & 255) * a; A += a; Z = Math.min(Z, far2); }
                if (A <= 0 || Z > near[y * W + x] + .004) continue; if (A > 5) near[y * W + x] = Z; int o = im.getRGB(x, y); double k = A / 9; im.setRGB(x, y, mix(o >> 16 & 255, R / A * bright, k) << 16 | mix(o >> 8 & 255, G2 / A * bright, k) << 8 | mix(o & 255, B / A * bright, k)); } });
        }
    }
    static int mix(int o, double n, double k) { return (int) Math.max(0, Math.min(255, o * (1 - k) + n * k)); }
    static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    float light(Quad q) { double[] n = {q.v[1] * q.u[2] - q.v[2] * q.u[1], q.v[2] * q.u[0] - q.v[0] * q.u[2], q.v[0] * q.u[1] - q.v[1] * q.u[0]}; double l = Math.sqrt(dot(n, n)); int[] p = new int[3]; for (int i = 0; i < 3; i++) p[i] = (int) Math.floor(q.o[i] + (q.u[i] + q.v[i]) / 2 + n[i] / l * .3); float s = r.lvl(p[0], p[1], p[2], 4) / 15f * (r.night ? .25f : 1), k = r.lvl(p[0], p[1], p[2], 0) / 15f; return .22f + .78f * Math.max(s, k * .9f); }
}
