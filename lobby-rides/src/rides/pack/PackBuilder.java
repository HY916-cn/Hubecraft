package rides.pack;

import rides.core.Layout;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/** 生成资源包目录与列车行驶线。用法：PackBuilder <环岛轨道中心线.csv> <资源包目录> <route.csv> */
public final class PackBuilder {
    /** 资源包格式号：1.21.6 起；上限留给后续版本。 */
    static final int MIN = 63, OLD = 64, MAX = 999;

    static List<Mesh> models() {
        List<Mesh> l = new ArrayList<>(List.of(TrainModels.motor(), TrainModels.coach(), TrainModels.gangplank(), WheelModels.rim(), WheelModels.hub(), BalloonModels.basket(), BalloonModels.flame()));
        for (String c : new TreeSet<>(Arrays.asList(Layout.CABIN_COLORS))) l.add(WheelModels.cabin(c));
        for (int b = 0; b < 2; b++) for (int i = 0; i < 4; i++) l.add(BalloonModels.envelope(Layout.BELTS[b], Layout.GORES[b][i], i));
        return l;
    }

    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[1]); Files.writeString(Path.of(a[2]), RouteBuilder.build(Path.of(a[0])));
        write(out.resolve("pack.mcmeta"), "{\"pack\":{\"description\":\"Hubecraft 大厅载具\",\"pack_format\":" + MIN + ",\"supported_formats\":[" + MIN + "," + OLD + "],\"min_format\":" + MIN + ",\"max_format\":" + MAX + "}}\n"); ImageIO.write(icon(), "png", out.resolve("pack.png").toFile());
        int elements = 0, quads = 0; List<String> bad = new ArrayList<>();
        for (Bake b : models().parallelStream().map(Bake::new).toList()) {
            String n = b.m.name; Path base = out.resolve("assets/hubecraft"); write(base.resolve("items/" + n + ".json"), "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"hubecraft:block/" + n + "\"}}\n"); write(base.resolve("models/block/" + n + ".json"), b.json("hubecraft:block/" + n)); Path t = base.resolve("textures/block/" + n + ".png"); Files.createDirectories(t.getParent()); ImageIO.write(b.image, "png", t.toFile());
            elements += b.m.boxes.size(); quads += b.faces.size(); bad.addAll(b.flicker()); System.out.printf(Locale.ROOT, "  %-26s 长方体 %3d  面 %4d  贴图 %d×%d%n", n, b.m.boxes.size(), b.faces.size(), b.W, b.H);
        }
        System.out.printf("  合计 %d 个长方体，%d 个面%n", elements, quads); if (!bad.isEmpty()) { bad.forEach(s -> System.out.println("  重叠面：" + s)); System.exit(1); }
    }
    static void write(Path p, String s) throws IOException { Files.createDirectories(p.getParent()); Files.write(p, s.getBytes(StandardCharsets.UTF_8)); }

    /** 资源包图标：海面上的摩天轮。 */
    static BufferedImage icon() {
        BufferedImage im = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB); Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(new Color(0x8fd0ea)); g.fillRect(0, 0, 128, 128); g.setColor(new Color(0x2f8fb8)); g.fillRect(0, 104, 128, 24);
        g.setColor(new Color(0xf0eee6)); g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Double(64, 60, 38, 112)); g.draw(new Line2D.Double(64, 60, 90, 112)); g.setStroke(new BasicStroke(2)); for (int i = 0; i < 12; i++) { double t = Math.toRadians(i * 30 + 15); g.draw(new Line2D.Double(64, 60, 64 + 42 * Math.sin(t), 60 - 42 * Math.cos(t))); } g.setStroke(new BasicStroke(5)); g.draw(new Ellipse2D.Double(22, 18, 84, 84));
        for (int i = 0; i < 12; i++) { double t = Math.toRadians(i * 30); g.setColor(new Color(Palette.concrete(Layout.CABIN_COLORS[i]))); g.fill(new RoundRectangle2D.Double(64 + 42 * Math.sin(t) - 7, 60 - 42 * Math.cos(t) - 2, 14, 14, 5, 5)); } g.setColor(new Color(TrainModels.COPPER)); g.fill(new Ellipse2D.Double(54, 50, 20, 20)); g.dispose(); return im;
    }
}
