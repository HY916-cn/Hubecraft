package rides.plugin;

import lobby.RideGrid;
import lobby.RideSight;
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
import java.util.stream.*;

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
        RideCheck c = new RideCheck(RideGrid.load(a[1]), set, route, Path.of(a[2])); System.out.println(map); c.statics(); c.spots(); c.docks(); c.sweep(); if (!map.equals("冬日版")) c.sight(); System.out.println(bad == 0 ? map + "：全部通过" : map + "：" + bad + " 项不通过"); System.exit(bad == 0 ? 0 : 1);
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
        double[] edge = range(), tilt = range(), over = range(), sill = range(), step = range(); int seats = 0, planks = 0; double full = Layout.BAYS * Layout.BAY; List<String> no = new ArrayList<>(), part = new ArrayList<>(); List<Vector3f> hull = RideGrid.hull("gangplank", Layout.PLANK_PART.size(), .1), wing = RideGrid.hull("train_wing", Layout.WING_PART.size(), .1); Set<String> hit = new TreeSet<>(), roof = new TreeSet<>();
        for (Settings.Station st : set.train().stations()) for (int k = 0; k < Layout.CARS; k++) {
            Pose c = route.car(st.stop() + (1 - k) * Layout.PITCH), flat = new Pose(c.pos(), new Quaternionf().rotationY((float) -Math.toRadians(c.yaw(0)))); List<Dock> l = Dock.find(g, c, st.side()); String at = st.name() + "第" + (k + 1) + "节"; if (l.size() != (st.side() == 0 ? 2 : 1)) no.add(at + "没有找到站台");
            for (Dock d : l) {
                double sum = 0, last = Double.NaN, low = Double.NaN; range(edge, d.edge()); for (int t = 0; t <= 14; t++) { Set<String> h = new TreeSet<>(); sweep(wing, Layout.wing(c, d.side(), t / 14.0), Layout.WING_PART, 0, h); for (String e : h) roof.add(at + "@" + t + " " + e); }
                for (Dock.Plank q : d.planks()) {
                    if (q.laid() == null) { last = Double.NaN; continue; } planks++; sum += q.width(); Vector3d dir = q.laid().rot().transform(new Vector3d(1, 0, 0)); range(tilt, Math.toDegrees(Math.asin(dir.y))); double z = flat.local(q.laid().pos().x, q.laid().pos().y, q.laid().pos().z).z;
                    if (!Double.isNaN(last)) { if (z - q.width() / 2 - last > .02) no.add(String.format(Locale.ROOT, "%s踏板之间空出 %.2f 格", at, z - q.width() / 2 - last)); range(step, Math.abs(q.laid().pos().y - low)); } last = z + q.width() / 2; low = q.laid().pos().y;
                    // 外端贴着台面或台面上的薄雪，靠车一端贴着车门门槛，放下的每一刻都不碰方块
                    double rest = 9; for (double e = -.49; e < .5; e += .07) { Vector3d w = q.laid().world(q.length() - .03, -Dock.THICK, e * q.width()); double y = g.top(w.x, w.z, 0, d.top() - .4, d.top() + .4), s = g.sight((int) Math.floor(w.x), (int) Math.floor(y + .01), (int) Math.floor(w.z)); rest = Math.min(rest, w.y - (s > y ? s : y)); if (Double.isNaN(y)) no.add(at + "踏板外端悬空"); Vector3d in = q.laid().world(.12, -Dock.THICK, e * q.width()); range(sill, c.local(in.x, in.y, in.z).y - Layout.HINGE_Y); } range(over, rest);
                    // 薄雪会被板子压下去一点，但板面始终露在雪上
                    for (double x = .5; x < q.length(); x += .1) for (double e = -.49; e < .5; e += .07) { Vector3d w = q.laid().world(x, 0, e * q.width()); double s = g.sight((int) Math.floor(w.x), (int) Math.floor(w.y - .02), (int) Math.floor(w.z)); if (s > w.y) no.add(String.format(Locale.ROOT, "%s踏板埋进雪里 %.3f 格", at, s - w.y)); }
                    for (int t = 0; t <= 12; t++) { float u = t / 12f; Pose p = new Pose(new Vector3d(q.shut().pos()).lerp(q.laid().pos(), u), new Quaternionf(q.shut().rot()).slerp(q.laid().rot(), u)); Vector3f size = TrainRide.size(q, false).lerp(TrainRide.size(q, true), u); Set<String> h = new TreeSet<>(); sweep(hull, p, Layout.PLANK_PART, 0, size, h, g); for (String e : h) if (!e.contains(" snow[")) hit.add(at + "@" + t + " " + e); }
                }
                if (sum < full - .05) part.add(String.format(Locale.ROOT, "%s %.1f 格", at, sum));
                for (Layout.Seat s : Layout.seats(k)) { seats++; Vector3d e = d.exit(g, c, s.z()); if (e == null) { no.add(at + "有座位找不到下车处"); continue; } Vector3d q = c.local(e.x, e.y, e.z); if (Math.abs(q.x) < d.edge() + .5 || !g.fits(e.x, e.y, e.z) || Double.isNaN(g.stand(e.x, e.z, e.y - .01, e.y + .01))) no.add(at + "下车处不稳妥 " + e); }
            }
        }
        check(no.isEmpty(), String.format(Locale.ROOT, "六站 %d 段踏板、%d 个座位的下车处都在站台上；边沿到中线 %.2f~%.2f 格，踏板倾角 %.1f~%.1f 度 %s", planks, seats, edge[0], edge[1], tilt[0], tilt[1], no.isEmpty() ? "" : no));
        check(part.isEmpty(), String.format(Locale.ROOT, "六站的踏板都沿整节车厢铺满，长 %.1f 格 %s", full, part.isEmpty() ? "" : part));
        check(over[0] > 0 && over[1] < .1 && Math.abs(sill[0]) < .09 && sill[1] < .12, String.format(Locale.ROOT, "踏板外端离台面 %.3f~%.3f 格，靠车一端比门槛高 %.3f~%.3f 格，相邻两段高差不超过 %.3f 格", over[0], over[1], sill[0], sill[1], step[1])); check(hit.isEmpty(), "踏板放下与收起全程不穿方块 " + (hit.isEmpty() ? "" : hit)); check(roof.isEmpty(), "车窗掀起全程不碰站棚、灯柱与树叶 " + (roof.isEmpty() ? "" : first(roof)));
    }

    // ---------- 扫过的空间 ----------
    static void sweep(List<Vector3f> hull, Pose p, Part part, double twist, Vector3f size, Set<String> out, RideGrid g) {
        Vector3d at = p.world(part.x(), part.y(), part.z()); Quaternionf r = new Quaternionf(p.rot()).rotateY((float) twist); Vector3f q = new Vector3f(); for (Vector3f v : hull) { r.transform(v.mul(size, q)); if (part.wide() > 0 && (Math.abs(q.x) > part.wide() + .5 || Math.abs(q.z) > part.wide() + .5 || q.y < part.low() - .5 || q.y > part.high() + .5)) unseen.add(part.model()); String h = g.hit(at.x + q.x, at.y + q.y, at.z + q.z); if (h != null) out.add(h); }
    }
    void sweep(List<Vector3f> hull, Pose p, Part part, double twist, Set<String> out) { sweep(hull, p, part, twist, new Vector3f(1), out, g); }
    /** 沿 n 个位置移动外形，返回碰到的方块与第一次碰到的位置。 */
    Map<String, Integer> path(int n, IntFunction<Pose> pose, Part part, double twist, double step, double grow) {
        List<Vector3f> hull = RideGrid.hull(part.model(), part.size().mul((float) grow), step); Map<String, Integer> o = new ConcurrentSkipListMap<>(); IntStream.range(0, n).parallel().forEach(i -> { Set<String> h = new HashSet<>(); sweep(hull, pose.apply(i), part, twist, h); for (String s : h) o.merge(s, i, Math::min); }); return o;
    }
    void riders(int n, IntFunction<Pose> pose, Layout.Seat[] seats, String what) {
        Set<String> o = new TreeSet<>(); for (int i = 0; i < n; i++) { Pose p = pose.apply(i); for (Layout.Seat s : seats) { Vector3d w = p.world(s.x(), s.y(), s.z()); String h = g.overlap(w.x - .3, w.y - .25, w.z - .3, w.x + .3, w.y + 1.2, w.z + .3); if (h != null) o.add(h); } } check(o.isEmpty(), what + " " + (o.isEmpty() ? "" : first(o)));
    }
    static String first(Collection<?> c) { List<?> l = List.copyOf(c); return l.size() + " 处，如 " + l.subList(0, Math.min(6, l.size())); }
    void clean(Map<String, Integer> o, String what) { check(o.isEmpty(), what + (o.isEmpty() ? "" : "：" + first(o.entrySet()))); }

    void sweep() {
        int n = (int) (route.length / .25); IntFunction<Pose> car = i -> route.car(i * .25);
        for (int k = 0; k < Layout.CARS; k++) {
            Map<String, Integer> o = path(n, car, Layout.car(k), Layout.twist(k), .12, 1); o.putAll(path(n, car, Layout.SIDES_PART, 0, .12, 1)); int all = o.size(); o.keySet().removeIf(q -> q.endsWith("snow[layers=1]")); String what = k == 0 ? "车头" : k == Layout.CARS - 1 ? "车尾" : "中间一节";
            clean(o, what + "连同车窗、侧板绕行一圈不穿方块" + (all > o.size() ? "（车轮压过平交道口 " + (all - o.size()) + " 格一层厚的薄雪）" : "")); riders(n, car, Layout.seats(k), what + " " + Layout.seats(k).length + " 个座位绕行一圈不碰方块");
        }
        Wheel w = set.wheel().wheel(); double turn = w.period; IntFunction<Pose> cabin = i -> w.cabin(turn * i / 2880, 0); clean(path(360, i -> w.rim(turn * i / 1440, 0), Layout.RIM_PART, 0, .25, 1), "轮圈转动不穿方块"); clean(path(90, i -> w.rim(turn * i / 720, 0), Layout.HUB_PART, 0, .15, 1), "轮毂转动不穿方块"); clean(path(1, i -> w.hub(), Layout.CREST_PART, 0, .1, 1), "轮心圆盘挂在支架外侧，不穿方块"); clean(path(2880, cabin, Layout.cabinPart(0, false), 0, .1, 1), "座舱转一圈不穿方块"); riders(2880, cabin, Layout.CABIN, "座舱 4 个座位转一圈不碰方块");
        // 0 号座舱在半圈处最低，前后各取 20 度
        Map<String, Integer> gates = new TreeMap<>(); IntToDoubleFunction near = i -> turn * (.5 + (i - 200) / 3600.0); gates.putAll(path(401, i -> w.cabin(near.applyAsDouble(i), 0), Layout.cabinPart(0, true), 0, .1, 1)); gates.putAll(path(401, i -> { double t = near.applyAsDouble(i); return Layout.lid(w.cabin(t, 0), w.open(t, 0)); }, Layout.lidPart(0), 0, .1, 1)); gates.putAll(path(401, i -> { double t = near.applyAsDouble(i); return Layout.door(w.cabin(t, 0), w.open(t, 0)); }, Layout.doorPart(0), 0, .1, 1)); clean(gates, "座舱开门、关门全程不碰台座与栏杆");
        double tip = IntStream.rangeClosed(0, 1).mapToDouble(k -> Layout.door(w.cabin(turn / 2, 0), 1).world(k - .5, -.56 - Layout.DOOR_Y, 0).y - set.wheel().floor()).max().orElseThrow(), wait = 2 * IntStream.range(0, (int) turn / 2).filter(t -> w.y - w.r + w.r * (1 - Math.cos(w.angle(t))) + Layout.CABIN_FLOOR - set.wheel().floor() <= WheelRide.BOARD).count() / 20.0;
        check(tip > 0 && tip < .25 && wait >= 11.5, String.format(Locale.ROOT, "座舱最低时踏板外端离台座 %.3f 格；每次经过台座可以上车 %.1f 秒", tip, wait));
        Flight f = set.balloon().path(); int m = (int) (f.length / .4); double[] gap = range(), top = range();
        for (boolean back : new boolean[]{false, true}) {
            IntFunction<Pose> fly = i -> f.at(i / (double) m, back); String way = back ? "终点飞往起点" : "起点飞往终点"; Map<String, Integer> o = new TreeMap<>(); for (int i = 0; i < 4; i++) { o.putAll(path(m + 1, fly, Layout.gorePart(0, i), Math.PI * i / 8, .4, 1.04)); o.putAll(path(m + 1, fly, Layout.conePart(0, i), Math.PI * i / 8, .4, 1.04)); } clean(o, "热气球球囊（外扩 4%）从" + way + "不穿方块"); clean(path(m + 1, fly, Layout.BASKET_PART, 0, .15, 1), "吊篮与吊索从" + way + "不穿方块"); riders(m + 1, fly, Layout.BASKET_SEATS, "吊篮 " + Layout.BASKET_SEATS.length + " 个座位从" + way + "不碰方块");
        }
        Map<String, Integer> gate = new TreeMap<>(); double[] foot = range(); for (int e = 0; e < 2; e++) { Pose at = f.at(e, false); gate.putAll(path(21, i -> Layout.gate(at, i / 20.0), Layout.GATE_PART, 0, .06, 1)); gate.putAll(path(1, i -> at, Layout.BASKET_OPEN, 0, .15, 1)); Vector3d q = Layout.gate(at, 1).world(0, Layout.BASKET_RIM - Layout.GATE_Y, 0); range(foot, q.y - g.top(q.x, q.z, .1, q.y - 1, q.y + .5)); } clean(gate, "两端篮门放下与合上不穿方块"); check(foot[0] > 0 && foot[1] < .1, String.format(Locale.ROOT, "篮门放下后外端离地 %.3f~%.3f 格", foot[0], foot[1]));
        check(unseen.isEmpty(), "各模型在任何姿态下都在给客户端的可视范围内 " + (unseen.isEmpty() ? "" : unseen)); for (int i = 0; i <= m; i++) { double u = i / (double) m; Vector3d p = f.at(u, false).pos(), q = f.at(u, true).pos(); range(gap, p.distance(q)); range(top, p.y); } check(gap[0] > 18, String.format(Locale.ROOT, "两只热气球对飞，球心最近相距 %.1f 格（球囊直径 17.2 格）", gap[0])); System.out.printf(Locale.ROOT, "  航线长 %.0f 格，吊篮高度 %.1f~%.1f%n", f.length, top[0], top[1]);
    }

    // ---------- 乘客视野 ----------
    /** 满座时每位乘客朝座位正前方水平看，载具自身与同伴挡住多少：地平线带（上下 15 度、左右 40 度）与整幅画面。 */
    void sight() {
        for (boolean plain : new boolean[]{false, true}) {
            String tag = plain ? "（没有资源包）" : ""; View train = new View(plain); for (int k = 0; k < Layout.CARS; k++) { Pose p = route.car(500 + (1 - k) * Layout.PITCH); train.put(p, Layout.car(k), Layout.twist(k), Plain.car(k)); train.put(p, Layout.SIDES_PART, 0, Plain.sides(1, -1)); train.sit(p, Layout.seats(k)); } sight("列车" + tag, Arrays.stream(train.look(0)), .2, .35);
            // 停靠台座时门窗打开，看得见前壁，与转动途中分开量
            Wheel w = set.wheel().wheel(); for (boolean dock : new boolean[]{false, true}) sight((dock ? "摩天轮停靠台座、门窗打开时" : "摩天轮转一整圈，每 5 度") + tag, IntStream.range(0, 72).filter(q -> w.open(w.period * q / 72, 0) > .5 == dock).parallel().mapToObj(q -> {
                View o = new View(plain); double t = w.period * q / 72; for (int i = 0; i < 3; i++) o.put(w.rim(t, i), Layout.RIM_PART, 0, i == 0 ? Plain.wheel() : List.of()); o.put(w.rim(t, 0), Layout.HUB_PART, 0, List.of()); o.put(w.hub(), Layout.CREST_PART, 0, List.of());
                for (int i = 0; i < Wheel.CABINS; i++) { Pose p = w.cabin(t, i); double k = Math.round(w.open(t, i)); o.put(p, Layout.cabinPart(i, k > 0), 0, Plain.cabin(Layout.cabinColor(i))); if (k > 0) { o.put(Layout.lid(p, k), Layout.lidPart(i), 0, List.of()); o.put(Layout.door(p, k), Layout.doorPart(i), 0, List.of()); } o.sit(p, Layout.CABIN); } return o.look(Layout.CABIN.length);
            }).flatMap(Arrays::stream), dock ? .4 : .2, dock ? .75 : .6);
            View b = new View(plain); Pose p = set.balloon().path().at(.5, false); b.put(p, Layout.BASKET_PART, 0, Plain.balloon(Layout.GORES[0])); for (int i = 0; i < 4; i++) { b.put(p, Layout.gorePart(0, i), Math.PI * i / 8, List.of()); b.put(p, Layout.conePart(0, i), Math.PI * i / 8, List.of()); } b.put(p, Layout.FLAME_PART, 0, List.of()); b.sit(p, Layout.BASKET_SEATS); sight("热气球" + tag, Arrays.stream(b.look(0)), .02, .1);
        }
    }
    void sight(String what, Stream<double[]> l, double band, double all) {
        double[] b = range(), f = range(); double sb = 0, sf = 0; int n = 0; for (double[] v : l.toList()) { range(b, v[0]); range(f, v[1]); sb += v[0]; sf += v[1]; n++; }
        check(b[1] <= band && f[1] <= all, String.format(Locale.ROOT, "%s：地平线带被挡 %.0f%%~%.0f%%、平均 %.0f%%，整幅画面 %.0f%%~%.0f%%、平均 %.0f%%", what, b[0] * 100, b[1] * 100, sb / n * 100, f[0] * 100, f[1] * 100, sf / n * 100));
    }
    /** 一组载具与坐满的乘客。plain 为没加载资源包的玩家看到的样子。 */
    private static final class View {
        final RideSight s = new RideSight(); final boolean plain; final List<Vector3d> eyes = new ArrayList<>(); final List<Double> yaw = new ArrayList<>(); View(boolean plain) { this.plain = plain; }
        void put(Pose p, Part part, double twist, List<Plain> l) { if (!plain) s.part(p, part, twist); else for (Plain q : l) s.block(p.world(part.x(), part.y(), part.z()), q.shape(p, part, new Vector3f(1))); }
        void sit(Pose p, Layout.Seat[] seats) { for (Layout.Seat q : seats) { Vector3d at = p.world(q.x(), q.y(), q.z()); s.rider(at, p.yaw(q.yaw()), eyes.size()); eyes.add(at.add(0, RideSight.EYE, 0, new Vector3d())); yaw.add((double) p.yaw(q.yaw())); } }
        /** 前 n 位乘客的视野，0 为全部。 */
        double[][] look(int n) { return IntStream.range(0, n == 0 ? eyes.size() : n).parallel().mapToObj(i -> s.look(eyes.get(i), yaw.get(i), i)).toArray(double[][]::new); }
    }
}
