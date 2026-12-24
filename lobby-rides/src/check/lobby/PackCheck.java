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
            Path base = zip.getPath("assets/hubecraft"); Set<String> names = new TreeSet<>(); List<String> no = new ArrayList<>(); int boxes = 0;
            try (DirectoryStream<Path> l = Files.newDirectoryStream(base.resolve("items"))) { for (Path p : l) names.add(p.getFileName().toString().replace(".json", "")); }
            for (String n : names) {
                JsonObject item = json(base.resolve("items/" + n + ".json")), model = json(base.resolve("models/block/" + n + ".json")); if (ClientItem.CODEC.parse(JsonOps.INSTANCE, item).result().isEmpty() || !item.getAsJsonObject("model").get("model").getAsString().equals("hubecraft:block/" + n)) no.add(n + " 物品定义");
                try (Reader in = Files.newBufferedReader(base.resolve("models/block/" + n + ".json"), StandardCharsets.UTF_8)) { CuboidModel.fromStream(in); } catch (RuntimeException e) { no.add(n + " " + e); }
                for (JsonElement e : model.getAsJsonArray("elements")) {
                    JsonObject o = e.getAsJsonObject(); boxes++; for (String k : new String[]{"from", "to"}) for (JsonElement v : o.getAsJsonArray(k)) if (v.getAsDouble() < -16 || v.getAsDouble() > 32) no.add(n + " 坐标 " + v);
                    if (o.has("rotation")) { JsonObject r = o.getAsJsonObject("rotation"); double q = r.get("angle").getAsDouble(); if (!r.has("axis") || Math.abs(q) > 45 || q % 22.5 != 0) no.add(n + " 转角 " + r); }
                    for (var f : o.getAsJsonObject("faces").entrySet()) for (JsonElement v : f.getValue().getAsJsonObject().getAsJsonArray("uv")) if (v.getAsDouble() < 0 || v.getAsDouble() > 16) no.add(n + " 贴图坐标 " + v);
                }
                BufferedImage im; try (InputStream in = Files.newInputStream(base.resolve("textures/block/" + n + ".png"))) { im = ImageIO.read(in); } if (Integer.bitCount(im.getWidth()) != 1 || Integer.bitCount(im.getHeight()) != 1 || im.getWidth() > 1024 || im.getHeight() > 1024) no.add(n + " 贴图尺寸 " + im.getWidth() + "×" + im.getHeight());
                for (int c : im.getRGB(0, 0, im.getWidth(), im.getHeight(), null, 0, im.getWidth())) if (c >>> 24 != 0 && c >>> 24 != 255) { no.add(n + " 有半透明像素"); break; }
            }
            check(no.isEmpty(), names.size() + " 个模型、" + boxes + " 个长方体都能由官方代码读取，坐标、转角与贴图在各版本允许的范围内" + (no.isEmpty() ? "" : "：" + no.subList(0, Math.min(8, no.size()))));
            Set<String> used = new TreeSet<>(); for (Layout.Part p : List.of(Layout.MOTOR_PART, Layout.COACH_PART, Layout.PLANK_PART, Layout.RIM_PART, Layout.HUB_PART, Layout.BASKET_PART, Layout.FLAME_PART)) used.add(p.model()); for (int i = 0; i < 12; i++) used.add(Layout.cabinPart(i).model()); for (int b = 0; b < 2; b++) for (int i = 0; i < 4; i++) used.add(Layout.gorePart(b, i).model()); check(used.equals(names), "插件用到的模型与资源包里的模型一一对应");
        }
        System.out.println(bad == 0 ? "资源包：全部通过" : "资源包：" + bad + " 项不通过"); System.exit(bad == 0 ? 0 : 1);
    }
}
