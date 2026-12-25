package rides.pack;

import rides.core.Layout;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;

/** 生成资源包目录与列车行驶线。用法：PackBuilder <环岛轨道中心线.csv> <资源包目录> <route.csv> */
public final class PackBuilder {
    /** 资源包格式号：1.21.6 起；上限留给后续版本。 */
    static final int MIN = 63, OLD = 64, MAX = 999;

    static List<Mesh> models() {
        List<Mesh> l = new ArrayList<>(List.of(TrainModels.motor(), TrainModels.coach(), TrainModels.sides(true), TrainModels.sides(false), TrainModels.wing(), TrainModels.gangplank(false), TrainModels.gangplank(true), WheelModels.rim(), WheelModels.hub(), WheelModels.crest(), BalloonModels.basket(false), BalloonModels.basket(true), BalloonModels.gate(), BalloonModels.flame()));
        for (String c : Layout.CABIN_COLORS) l.addAll(List.of(WheelModels.cabin(c, false), WheelModels.cabin(c, true), WheelModels.lid(c), WheelModels.door(c))); for (String c : new String[]{"crown", "cream", Layout.GORES[0], Layout.GORES[1]}) { l.add(BalloonModels.envelope(c)); if (!c.equals("crown")) l.add(BalloonModels.cone(c)); }
        return l;
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[1]); Files.writeString(Path.of(a[2]), RouteBuilder.build(Path.of(a[0])));
        write(out.resolve("pack.mcmeta"), "{\"pack\":{\"description\":\"Hubecraft 大厅载具\",\"pack_format\":" + MIN + ",\"supported_formats\":[" + MIN + "," + OLD + "],\"min_format\":" + MIN + ",\"max_format\":" + MAX + "}}\n"); BufferedImage icon = Mat.icon("wheel"), small = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB); for (int y = 0; y < 128; y++) for (int x = 0; x < 128; x++) small.setRGB(x, y, Mat.area(icon, (x + .5) / 128, (y + .5) / 128, 1 / 128.0)); ImageIO.write(small, "png", out.resolve("pack.png").toFile());
        int elements = 0, quads = 0; List<String> bad = new ArrayList<>(); List<Mesh> items = models(); Path base = out.resolve("assets/hubecraft");
        for (Mesh m : items) write(base.resolve("items/" + m.name + ".json"), "{\"model\":" + (m.more.isEmpty() ? item(m) : "{\"type\":\"minecraft:composite\",\"models\":[" + Stream.concat(Stream.of(m), m.more.stream()).map(PackBuilder::item).collect(Collectors.joining(",")) + "]}") + "}\n");
        for (Bake b : items.stream().flatMap(m -> Stream.concat(Stream.of(m), m.more.stream())).distinct().toList().parallelStream().map(Bake::new).toList()) {
            String n = b.m.name; write(base.resolve("models/block/" + n + ".json"), b.json("hubecraft:block/" + n)); Path t = base.resolve("textures/block/" + n + ".png"); Files.createDirectories(t.getParent()); ImageIO.write(b.image, "png", t.toFile());
            elements += b.m.boxes.size(); quads += b.faces.size(); bad.addAll(b.flicker()); System.out.printf(Locale.ROOT, "  %-26s 长方体 %3d  面 %4d  贴图 %d×%d%n", n, b.m.boxes.size(), b.faces.size(), b.W, b.H);
        }
        System.out.printf("  合计 %d 个长方体，%d 个面%n", elements, quads); if (!bad.isEmpty()) { bad.forEach(s -> System.out.println("  重叠面：" + s)); System.exit(1); }
    }
    static String item(Mesh m) { return "{\"type\":\"minecraft:model\",\"model\":\"hubecraft:block/" + m.name + "\"}"; }
    static void write(Path p, String s) throws IOException { Files.createDirectories(p.getParent()); Files.write(p, s.getBytes(StandardCharsets.UTF_8)); }
}
