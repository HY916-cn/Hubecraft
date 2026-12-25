package lobby;

import org.joml.*;
import rides.core.*;
import rides.plugin.PlainView;
import rides.plugin.Settings;
import java.io.*;
import java.lang.Math;
import java.nio.file.*;
import java.util.*;

/**
 * 从玩家视角出图。参数：<网格.bin> 选项… 图片.png:x,y,z,yaw,pitch,fov:宽x高 …
 * 选项：clear 撤下静态占位；dusk 黄昏；ao=<采样数>；plain 画没加载资源包时的简化外形；
 * train=<里程>；stop=<站序号> 停站并放下踏板；wheel=<秒>；balloon=<0|1>,<进度 0~1>,<go|back>[,f 点火]；model=<模型名>,x,y,z,yaw,倍数。
 */
final class RideShot {
    static G load(String bin) throws Exception { World.Data d = World.load(bin); G g = new G(); System.arraycopy(d.v, 0, g.v, 0, g.v.length); System.arraycopy(d.biome, 0, g.biome, 0, g.biome.length); g.be.putAll(d.be); g.ents.addAll(d.ents); MapArt.MAPS.putAll(d.maps); MapArt.palette(); return g; }
    /** 按占位清单撤下静态造型。 */
    static void clear(G g) throws IOException { Map<String, String> pal = new HashMap<>(); for (String l : Files.readAllLines(Path.of(System.getProperty("statics")))) { String[] p = l.split(" "); if (p[0].equals("=")) pal.put(p[1], p[2]); else if (!p[0].equals("#")) g.set(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), pal.get(p[6]).replace("minecraft:", "")); } }
    boolean near(Vector3d at) { return eyes.stream().anyMatch(e -> e.distance(at) < .7); }
    static boolean sits(int i) { return (i * 7919 + 13) % 11 < 4; }

    final G g; final Settings set; final Route route; final boolean plain; final List<Vector3d> eyes = new ArrayList<>(); RideView v;
    RideShot(G g, Settings set, Route route, boolean plain) { this.g = g; this.set = set; this.route = route; this.plain = plain; }

    /** v 为空时只登记简化外形（要赶在读取地图实体之前），不为空时画模型与乘客。 */
    void scene(String s) {
        String k = s.substring(0, Math.max(0, s.indexOf('='))), q = s.substring(s.indexOf('=') + 1); String[] a = q.split(",");
        switch (k) {
            case "train" -> train(Double.parseDouble(q), 2);
            case "stop" -> { Settings.Station st = set.train().stations().get(Integer.parseInt(q)); train(st.stop(), st.side()); for (int i = 0; i < Layout.CARS; i++) for (Dock d : Dock.find(new RideGrid(g), route.car(st.stop() + (1 - i) * Layout.PITCH), st.side())) for (int j = 0; j < Layout.BAYS; j++) { Dock.Plank b = d.planks().get(j); boolean o = b.laid() != null; Vector3f z = new Vector3f((float) ((o ? b.length() : Layout.FLAP) / Layout.PLANK), 1, o ? (float) (b.width() / Layout.BAY) : 1); Pose p = o ? b.laid() : b.shut(); if (v == null) { if (plain) g.ents.addAll(PlainView.plank(p, z)); } else if (!plain) v.part(p, Layout.plank(j), 0, z); } }
            case "wheel" -> {
                double t = Double.parseDouble(q) * 20; Wheel w = set.wheel().wheel(); for (int i = 0; i < 3; i++) put(w.rim(t, i), Layout.RIM_PART, i == 0 ? PlainView.wheel(w.rim(t, 0)) : List.of()); put(w.rim(t, 0), Layout.HUB_PART, List.of()); put(w.hub(), Layout.CREST_PART, List.of());
                for (int i = 0; i < Wheel.CABINS; i++) { Pose p = w.cabin(t, i); double o = w.open(t, i); put(p, Layout.cabinPart(i, o > 0), PlainView.cabin(p, i)); if (o > 0) { put(Layout.lid(p, o), Layout.lidPart(i), List.of()); put(Layout.door(p, o), Layout.doorPart(i), List.of()); } sit(p, Layout.CABIN, i * 40); }
            }
            case "balloon" -> {
                int b = Integer.parseInt(a[0]); Pose p = set.balloon().path().at(Double.parseDouble(a[1]), a.length > 2 && a[2].equals("back")); boolean open = Double.parseDouble(a[1]) % 1 == 0 && a.length < 4; put(p, open ? Layout.BASKET_OPEN : Layout.BASKET_PART, PlainView.balloon(p, b)); if (open) put(Layout.gate(p, 1), Layout.GATE_PART, List.of()); sit(p, Layout.BASKET_SEATS, b * 40); if (v == null || plain) return;
                for (int i = 0; i < 4; i++) { v.part(p, Layout.gorePart(b, i), Math.PI * i / 8); v.part(p, Layout.conePart(b, i), Math.PI * i / 8); } if (a.length > 3) v.part(p, Layout.FLAME_PART, 0);
            }
            case "model" -> { if (v != null) v.entity(a[0], new Vector3d(Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3])), new Quaternionf().rotationY((float) Math.toRadians(-Double.parseDouble(a[4]))), new Vector3f(Float.parseFloat(a[5])), 0); }
            default -> throw new IllegalArgumentException(s);
        }
    }
    /** open 为放下侧板的一边：1 左、-1 右、0 两边都放，2 为行驶中全部收起。 */
    void train(double s, int open) { for (int i = 0; i < Layout.CARS; i++) { Pose p = route.car(s + (1 - i) * Layout.PITCH); put(p, Layout.car(i), Layout.twist(i), PlainView.car(p, i)); if (open == 2) put(p, Layout.SIDES_PART, 0, PlainView.sides(p, 1, -1)); else for (int e : new int[]{1, -1}) if (open == 0 || open == e) put(Layout.wing(p, e, 1), Layout.WING_PART, List.of()); else put(p, Layout.SIDE_PART, e > 0 ? 0 : Math.PI, PlainView.sides(p, e)); sit(p, Layout.seats(i), i * 40); } }
    void put(Pose p, Layout.Part part, List<String> simple) { put(p, part, 0, simple); }
    void put(Pose p, Layout.Part part, double twist, List<String> simple) { if (v == null) { if (plain) g.ents.addAll(simple); } else if (!plain) v.part(p, part, twist); }
    /** 随意坐几位乘客，镜头所在的座位空着。 */
    void sit(Pose p, Layout.Seat[] seats, int seed) { if (v != null) for (int i = 0; i < seats.length; i++) if (sits(seed + i) && !near(p.world(seats[i].x(), seats[i].y() + 1.02, seats[i].z()))) v.player(p.world(seats[i].x(), seats[i].y(), seats[i].z()), p.yaw(seats[i].yaw()), true, seed + i); }

    public static void main(String[] a) throws Exception {
        RideGrid.boot(); Path assets = Path.of(System.getProperty("assets")); Tint.load(assets); Tags.bind(assets); List<String> on = List.of(a).subList(1, a.length); G g = load(a[0]); if (on.contains("clear")) clear(g);
        Settings set; try (Reader in = Files.newBufferedReader(Path.of(System.getProperty("config")))) { set = Settings.load(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(in)); } Route route; try (InputStream in = Files.newInputStream(Path.of(System.getProperty("route")))) { route = Route.load(in); }
        RideShot s = new RideShot(g, set, route, on.contains("plain")); for (String q : on) if (q.contains(":")) { double[] c = Arrays.stream(q.split(":")[1].split(",")).mapToDouble(Double::parseDouble).toArray(); s.eyes.add(new Vector3d(c[0], c[1], c[2])); } List<String> scenes = on.stream().filter(q -> q.contains("=") && !q.startsWith("ao=")).toList(); scenes.forEach(s::scene); Render r = new Render(g, new Models(assets)); r.ao = 8; for (String q : on) { if (q.startsWith("ao=")) r.ao = Integer.parseInt(q.substring(3)); if (q.equals("dusk")) r.dusk(); }
        s.v = new RideView(r); scenes.forEach(s::scene);
        for (String q : on) { if (!q.contains(":")) continue; String[] p = q.split(":"); double[] c = Arrays.stream(p[1].split(",")).mapToDouble(Double::parseDouble).toArray(); String[] wh = p[2].split("x"); long t = System.currentTimeMillis(); Render.save(s.v.shot(c[0], c[1], c[2], c[3], c[4], c[5], Integer.parseInt(wh[0]), Integer.parseInt(wh[1])), p[0]); System.out.println(p[0] + " " + (System.currentTimeMillis() - t) + "ms"); }
        System.exit(0);
    }
}
