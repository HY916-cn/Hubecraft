package rides.plugin;

import lobby.RideGrid;
import org.bukkit.configuration.file.YamlConfiguration;
import org.joml.*;
import rides.core.*;
import rides.core.Layout.Part;
import rides.plugin.Settings.Spot;
import java.io.*;
import java.lang.Math;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.*;
import java.util.stream.IntStream;

/** 用一版地图网格核对载具。参数：<名称> <网格.bin> <statics.txt> <config.yml> <route.csv> */
public final class RideCheck {
    static int bad; static String map; /** 有部分超出可视范围的模型；客户端判断时各边再放宽半格。 */ static final Set<String> unseen = java.util.concurrent.ConcurrentHashMap.newKeySet();
    static void check(boolean ok, String what) { if (!ok) bad++; System.out.println("  " + (ok ? "通过" : "不通过") + "  " + what); }
    static double[] range(double[] r, double v) { r[0] = Math.min(r[0], v); r[1] = Math.max(r[1], v); return r; }
    static double[] range() { return new double[]{1e9, -1e9}; }

    final RideGrid g; final Settings set; final Route route; final Path list;
    RideCheck(RideGrid g, Settings set, Route route, Path list) { this.g = g; this.set = set; this.route = route; this.list = list; }

    public static void main(String[] a) throws Exception {
        RideGrid.boot(); map = a[0]; Settings set; try (Reader r = Files.newBufferedReader(Path.of(a[3]))) { set = Settings.load(YamlConfiguration.loadConfiguration(r)); } Route route; try (InputStream in = Files.newInputStream(Path.of(a[4]))) { route = Route.load(in); }
        RideCheck c = new RideCheck(RideGrid.load(a[1]), set, route, Path.of(a[2])); System.out.println(map); c.statics(); c.spots(); c.docks(); c.sweep(); System.out.println(bad == 0 ? map + "：全部通过" : map + "：" + bad + " 项不通过"); System.exit(bad == 0 ? 0 : 1);
    }

    // ---------- 静态占位 ----------
    void statics() throws IOException {
        Path dir = Files.createTempDirectory("rides"), file = dir.resolve("hubecraft-rides.txt"); char[] before = g.copy();
        Statics.Blocks blocks = new Statics.Blocks() { @Override public String get(int x, int y, int z) { return g.get(x, y, z); } @Override public void set(int x, int y, int z, String s) { g.set(x, y, z, s); } @Override public void save() {} };
        Supplier<Statics> open = () -> { try (InputStream in = Files.newInputStream(list)) { return new Statics(in, blocks, file); } catch (IOException e) { throw new UncheckedIOException(e); } };
        Statics s = open.get(); System.out.println("  " + s.clear()); check(s.cleared() && s.cells.stream().allMatch(c -> g.get(c.x(), c.y(), c.z()).equals(c.after())), "撤下后每格都符合清单"); check(s.clear().contains("已经撤下"), "重复撤下不改动");
        for (int i = 0; i < 500; i++) { Statics.Cell c = s.cells.get(i * 6); g.set(c.x(), c.y(), c.z(), map.equals("冬日版") ? c.win() : c.std()); } int n = open.get().resume(); check(n > 400 && s.cells.stream().allMatch(c -> g.get(c.x(), c.y(), c.z()).equals(c.after())), "撤下后没来得及存盘，重启时补撤 " + n + " 格");
        System.out.println("  " + open.get().restore()); check(g.changed(before) == 0 && !s.cleared(), "恢复后整张地图与撤下前逐格一致");
        Statics.Cell odd = s.cells.get(700); g.set(odd.x(), odd.y(), odd.z(), "minecraft:gold_block"); char[] edited = g.copy(); s.clear(); s.restore(); check(g.changed(edited) == 0, "占位范围内改动过的方块也能照现状放回"); g.set(odd.x(), odd.y(), odd.z(), map.equals("冬日版") ? odd.win() : odd.std());
        for (int i = 0; i < 400; i++) { Statics.Cell c = s.cells.get(i * 8); g.set(c.x(), c.y(), c.z(), "minecraft:stone"); } char[] other = g.copy(); String no = s.clear(); check(no.contains("不符") && g.changed(other) == 0 && !s.cleared(), "地图不符时拒绝撤下，不改动方块"); System.arraycopy(before, 0, g.raw(), 0, before.length); s.clear();
        Files.deleteIfExists(file); Files.delete(dir);
    }

    // ---------- 落脚点与站台 ----------
    void spots() {
        Map<String, Spot> l = new LinkedHashMap<>(); set.train().stations().forEach(s -> l.put(s.name(), s.safe())); l.put("摩天轮", set.wheel().safe()); l.put("热气球起点", set.balloon().start().safe()); l.put("热气球终点", set.balloon().finish().safe());
        List<String> no = new ArrayList<>(); l.forEach((k, s) -> { double y = g.stand(s.x(), s.z(), s.y() - .2, s.y() + .3); if (Double.isNaN(y) || !g.fits(s.x(), s.y(), s.z())) no.add(k); }); check(no.isEmpty(), "安全位置 " + l.size() + " 处都能站人" + (no.isEmpty() ? "" : "：" + no));
    }
    void docks() {
        double[] edge = range(), tilt = range(), inner = range(); int seats = 0, planks = 0; List<String> no = new ArrayList<>(); List<Vector3f> hull = RideGrid.hull("gangplank", Layout.PLANK_PART.scale(), .1); Set<String> hit = new TreeSet<>();
        for (Settings.Station st : set.train().stations()) for (int k = 0; k < Layout.CARS; k++) {
            Pose c = route.car(st.stop() + (1 - k) * Layout.PITCH); List<Dock> l = Dock.find(g, c, st.side()); if (l.isEmpty()) no.add(st.name() + " 第 " + (k + 1) + " 节没有找到站台");
            for (Dock d : l) {
                planks++; range(edge, d.edge()); Vector3d dir = d.laid().rot().transform(new Vector3d(1, 0, 0)); range(tilt, Math.toDegrees(Math.asin(dir.y))); Vector3d o = c.local(d.laid().pos().x, d.laid().pos().y, d.laid().pos().z); range(inner, Math.abs(o.x));
                for (int q = 0; q <= 8; q++) { double t = q / 8.0; Pose p = new Pose(new Vector3d(d.stowed().pos()).lerp(d.laid().pos(), t), new Quaternionf(d.stowed().rot()).slerp(d.laid().rot(), (float) t)); Set<String> h = new TreeSet<>(); sweep(hull, p, Layout.PLANK_PART, 0, h); for (String e : h) hit.add(st.name() + (k + 1) + "@" + q + " " + e); }
                for (Layout.Seat s : k == 0 ? Layout.MOTOR : Layout.COACH) { seats++; Vector3d e = d.exit(g, c, s.z()); if (e == null) { no.add(st.name() + " 第 " + (k + 1) + " 节有座位找不到下车处"); continue; } Vector3d q = c.local(e.x, e.y, e.z); if (Math.abs(q.x) < d.edge() + .5 || !g.fits(e.x, e.y, e.z) || Double.isNaN(g.stand(e.x, e.z, e.y - .01, e.y + .01))) no.add(st.name() + " 下车处不稳妥 " + e); }
            }
        }
        check(no.isEmpty(), String.format(Locale.ROOT, "六站 %d 块踏板、%d 个座位的下车处都在站台上；边沿到中线 %.2f~%.2f 格，踏板倾角 %.1f~%.1f 度，内端离中线 %.2f~%.2f 格 %s", planks, seats, edge[0], edge[1], tilt[0], tilt[1], inner[0], inner[1], no.isEmpty() ? "" : no)); check(hit.isEmpty(), "踏板伸缩全程不穿方块 " + (hit.isEmpty() ? "" : hit));
    }

    // ---------- 扫过的空间 ----------
    static void sweep(List<Vector3f> hull, Pose p, Part part, double twist, Set<String> out, RideGrid g) {
        Vector3d at = p.world(part.x(), part.y(), part.z()); Quaternionf r = new Quaternionf(p.rot()).rotateY((float) twist); Vector3f q = new Vector3f(); for (Vector3f v : hull) { r.transform(v, q); if (part.wide() > 0 && (Math.abs(q.x) > part.wide() + .5 || Math.abs(q.z) > part.wide() + .5 || q.y < part.low() - .5 || q.y > part.high() + .5)) unseen.add(part.model()); String h = g.hit(at.x + q.x, at.y + q.y, at.z + q.z); if (h != null) out.add(h); }
    }
    void sweep(List<Vector3f> hull, Pose p, Part part, double twist, Set<String> out) { sweep(hull, p, part, twist, out, g); }
    /** 沿 n 个位置移动外形，返回碰到的方块与第一次碰到的位置。 */
    Map<String, Integer> path(int n, IntFunction<Pose> pose, Part part, double twist, double step, double grow) {
        List<Vector3f> hull = RideGrid.hull(part.model(), (float) (part.scale() * grow), step); Map<String, Integer> o = new ConcurrentSkipListMap<>(); IntStream.range(0, n).parallel().forEach(i -> { Set<String> h = new HashSet<>(); sweep(hull, pose.apply(i), part, twist, h); for (String s : h) o.merge(s, i, Math::min); }); return o;
    }
    void riders(int n, IntFunction<Pose> pose, Layout.Seat[] seats, String what) {
        Set<String> o = new TreeSet<>(); for (int i = 0; i < n; i++) { Pose p = pose.apply(i); for (Layout.Seat s : seats) { Vector3d w = p.world(s.x(), s.y(), s.z()); String h = g.overlap(w.x - .3, w.y - .25, w.z - .3, w.x + .3, w.y + 1.2, w.z + .3); if (h != null) o.add(h); } } check(o.isEmpty(), what + " " + (o.isEmpty() ? "" : first(o)));
    }
    static String first(Collection<?> c) { List<?> l = List.copyOf(c); return l.size() + " 处，如 " + l.subList(0, Math.min(6, l.size())); }
    void clean(Map<String, Integer> o, String what) { check(o.isEmpty(), what + (o.isEmpty() ? "" : "：" + first(o.entrySet()))); }

    void sweep() {
        int n = (int) (route.length / .25); IntFunction<Pose> car = i -> route.car(i * .25);
        for (Part p : new Part[]{Layout.MOTOR_PART, Layout.COACH_PART}) { Map<String, Integer> o = path(n, car, p, 0, .12, 1); int all = o.size(); o.keySet().removeIf(k -> k.endsWith("snow[layers=1]")); clean(o, (p == Layout.MOTOR_PART ? "动力车" : "观光车厢") + "绕行一圈不穿方块" + (all > o.size() ? "（车轮压过平交道口 " + (all - o.size()) + " 格一层厚的薄雪）" : "")); } riders(n, car, Layout.COACH, "观光车厢 15 个座位绕行一圈不碰方块"); riders(n, car, Layout.MOTOR, "动力车 14 个座位绕行一圈不碰方块");
        Wheel w = set.wheel().wheel(); double turn = w.period; clean(path(360, i -> w.rim(turn * i / 1440, 0), Layout.RIM_PART, 0, .25, 1), "轮圈转动不穿方块"); clean(path(90, i -> w.rim(turn * i / 720, 0), Layout.HUB_PART, 0, .15, 1), "轮毂转动不穿方块"); clean(path(2880, i -> w.cabin(turn * i / 2880, 0), Layout.cabinPart(0), 0, .1, 1), "轿厢转一圈不穿方块"); riders(2880, i -> w.cabin(turn * i / 2880, 0), Layout.CABIN, "轿厢 4 个座位转一圈不碰方块");
        Flight f = set.balloon().path(); int m = (int) (f.length / .4); double[] gap = range(), top = range(), dive = range();
        for (boolean back : new boolean[]{false, true}) {
            IntFunction<Pose> fly = i -> f.at(i / (double) m, back); String way = back ? "终点飞往起点" : "起点飞往终点"; Map<String, Integer> o = new TreeMap<>(); for (int i = 0; i < 4; i++) o.putAll(path(m + 1, fly, Layout.gorePart(0, i), Math.PI * i / 8, .4, 1.04)); clean(o, "热气球球囊（外扩 4%）从" + way + "不穿方块"); clean(path(m + 1, fly, Layout.BASKET_PART, 0, .15, 1), "吊篮与吊索从" + way + "不穿方块"); riders(m + 1, fly, Layout.BASKET_SEATS, "吊篮 6 个座位从" + way + "不碰方块");
        }
        check(unseen.isEmpty(), "各模型在任何姿态下都在给客户端的可视范围内 " + (unseen.isEmpty() ? "" : unseen)); for (int i = 0; i <= m; i++) { double u = i / (double) m; Vector3d p = f.at(u, false).pos(), q = f.at(u, true).pos(); range(gap, p.distance(q)); range(top, p.y); } check(gap[0] > 18, String.format(Locale.ROOT, "两只热气球对飞，球心最近相距 %.1f 格（球囊直径 17.2 格）", gap[0])); System.out.printf(Locale.ROOT, "  航线长 %.0f 格，吊篮高度 %.1f~%.1f%n", f.length, top[0], top[1]);
    }
}
