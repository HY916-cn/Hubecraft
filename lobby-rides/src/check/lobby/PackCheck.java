package lobby;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.resources.model.cuboid.*;
import net.minecraft.server.packs.metadata.pack.*;
import rides.core.Layout;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** 用 26.3 客户端的官方代码读一遍资源包，并核对 1.21.6 起各版本共同的模型限制。参数：<资源包.zip> */
final class PackCheck {
    static int bad; static void check(boolean ok, String what) { if (!ok) bad++; System.out.println("  " + (ok ? "通过" : "不通过") + "  " + what); }
    static JsonObject json(Path p) throws IOException { return JsonParser.parseString(Files.readString(p)).getAsJsonObject(); }

    public static void main(String[] a) throws Exception {
        RideGrid.boot(); ItemModels.bootstrap(); System.out.println("资源包");
        try (FileSystem zip = FileSystems.newFileSystem(Path.of(a[0]))) {
            var meta = PackMetadataSection.CLIENT_TYPE.codec().parse(JsonOps.INSTANCE, json(zip.getPath("pack.mcmeta")).get("pack")); var range = meta.result().map(PackMetadataSection::supportedFormats).orElse(null); check(range != null && range.isValueInRange(PackFormat.of(63)) && range.isValueInRange(PackFormat.of(97, 1)), "pack.mcmeta 适用格式 " + (range == null ? meta.error() : range.minInclusive() + "～" + range.maxInclusive()));
            Path base = zip.getPath("assets/hubecraft"); Set<String> names = new TreeSet<>(), models = new TreeSet<>(), files = new TreeSet<>(); List<String> no = new ArrayList<>(); int boxes = 0, panes = 0;
            try (DirectoryStream<Path> l = Files.newDirectoryStream(base.resolve("items"))) { for (Path p : l) names.add(p.getFileName().toString().replace(".json", "")); }
            try (DirectoryStream<Path> l = Files.newDirectoryStream(base.resolve("models/block"))) { for (Path p : l) files.add(p.getFileName().toString().replace(".json", "")); }
            for (String n : names) { Path p = base.resolve("items/" + n + ".json"); if (ClientItem.CODEC.parse(JsonOps.INSTANCE, json(p)).result().isEmpty()) no.add(n + " 物品定义"); var q = java.util.regex.Pattern.compile("hubecraft:block/(\\w+)").matcher(Files.readString(p)); while (q.find()) models.add(q.group(1)); }
            if (!models.equals(files)) no.add("物品定义用到的模型与模型文件不一致");
            for (String n : files) {
                JsonObject model = json(base.resolve("models/block/" + n + ".json")); try (Reader in = Files.newBufferedReader(base.resolve("models/block/" + n + ".json"), StandardCharsets.UTF_8)) { CuboidModel.fromStream(in); } catch (RuntimeException e) { no.add(n + " " + e); }
                for (JsonElement e : model.getAsJsonArray("elements")) {
                    JsonObject o = e.getAsJsonObject(); boxes++; for (String k : new String[]{"from", "to"}) for (JsonElement v : o.getAsJsonArray(k)) if (v.getAsDouble() < -16 || v.getAsDouble() > 32) no.add(n + " 坐标 " + v);
                    if (o.has("rotation")) { JsonObject r = o.getAsJsonObject("rotation"); double q = r.get("angle").getAsDouble(); if (!r.has("axis") || Math.abs(q) > 45 || q % 22.5 != 0) no.add(n + " 转角 " + r); }
                    for (var f : o.getAsJsonObject("faces").entrySet()) for (JsonElement v : f.getValue().getAsJsonObject().getAsJsonArray("uv")) if (v.getAsDouble() < 0 || v.getAsDouble() > 16) no.add(n + " 贴图坐标 " + v);
                }
                BufferedImage im; try (InputStream in = Files.newInputStream(base.resolve("textures/block/" + n + ".png"))) { im = ImageIO.read(in); } if (Integer.bitCount(im.getWidth()) != 1 || Integer.bitCount(im.getHeight()) != 1 || im.getWidth() > 1024 || im.getHeight() > 1024) no.add(n + " 贴图尺寸 " + im.getWidth() + "×" + im.getHeight());
                // 半透明只用在玻璃上，并且单独成面：客户端把含半透明像素的面放到最后画
                for (JsonElement e : model.getAsJsonArray("elements")) for (var f : e.getAsJsonObject().getAsJsonObject("faces").entrySet()) {
                    JsonArray uv = f.getValue().getAsJsonObject().getAsJsonArray("uv"); int[] c = new int[4]; for (int i = 0; i < 4; i++) c[i] = (int) Math.round(uv.get(i).getAsDouble() * (i % 2 == 0 ? im.getWidth() : im.getHeight()) / 16); int x = Math.min(c[0], c[2]), y = Math.min(c[1], c[3]), w = Math.abs(c[2] - c[0]), h = Math.abs(c[3] - c[1]);
                    int[] px = im.getRGB(x, y, w, h, null, 0, w); if (Arrays.stream(px).noneMatch(q -> q >>> 24 != 0 && q >>> 24 != 255)) continue; panes++; if (Arrays.stream(px).anyMatch(q -> q >>> 24 == 255)) no.add(n + " 玻璃与不透明的部分在同一面上");
                }
            }
            check(no.isEmpty(), names.size() + " 件物品、" + files.size() + " 个模型、" + boxes + " 个长方体都能由官方代码读取，坐标、转角与贴图在各版本允许的范围内" + (no.isEmpty() ? "" : "：" + no.subList(0, Math.min(8, no.size()))));
            check(panes > 0, "玻璃 " + panes + " 面，半透明像素只出现在玻璃上");
            List<Layout.Part> parts = new ArrayList<>(List.of(Layout.MOTOR_PART, Layout.COACH_PART, Layout.SIDES_PART, Layout.SIDE_PART, Layout.WING_PART, Layout.PLANK_PART, Layout.PLANK_BADGE, Layout.RIM_PART, Layout.HUB_PART, Layout.CREST_PART, Layout.BASKET_PART, Layout.BASKET_OPEN, Layout.GATE_PART, Layout.FLAME_PART));
            for (int i = 0; i < 12; i++) parts.addAll(List.of(Layout.cabinPart(i, false), Layout.cabinPart(i, true), Layout.lidPart(i), Layout.doorPart(i))); for (int b = 0; b < 2; b++) for (int i = 0; i < 4; i++) parts.addAll(List.of(Layout.gorePart(b, i), Layout.conePart(b, i)));
            Set<String> used = new TreeSet<>(); for (Layout.Part p : parts) used.add(p.model()); check(used.equals(names), "插件用到的模型与资源包里的物品一一对应");
        }
        System.out.println(bad == 0 ? "资源包：全部通过" : "资源包：" + bad + " 项不通过"); System.exit(bad == 0 ? 0 : 1);
    }
}
