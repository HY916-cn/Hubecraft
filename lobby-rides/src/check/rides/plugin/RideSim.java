package rides.plugin;

import lobby.RideGrid;
import org.bukkit.configuration.file.YamlConfiguration;
import org.joml.Vector3d;
import rides.core.*;
import rides.plugin.Settings.Spot;
import rides.plugin.Sim.Man;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;

/** 用插件的真实逻辑跑完整段乘坐：虚拟玩家自己走上车、坐到站、下车，再加上各种意外。参数同 RideCheck。 */
public final class RideSim {
    static int bad; static String map;
    static boolean check(boolean ok, String what) { if (!ok) bad++; System.out.println("  " + (ok ? "通过" : "不通过") + "  " + what); return ok; }

    final RideGrid g; final Settings set; final Route route; Sim sim; Park park; /** 外形不完整的时刻。 */ final Set<String> torn = new TreeSet<>();
    RideSim(RideGrid g, Settings set, Route route) { this.g = g; this.set = set; this.route = route; }

    public static void main(String[] a) throws Exception {
        RideGrid.boot(); map = a[0]; Settings set; try (Reader r = Files.newBufferedReader(Path.of(a[3]))) { set = Settings.load(YamlConfiguration.loadConfiguration(r)); } Route route; try (InputStream in = Files.newInputStream(Path.of(a[4]))) { route = Route.load(in); } RideGrid g = RideGrid.load(a[1]);
        Statics.Blocks blocks = new Statics.Blocks() { @Override public String get(int x, int y, int z) { return g.get(x, y, z); } @Override public void set(int x, int y, int z, String s) { g.set(x, y, z, s); } @Override public void save() {} };
        Path dir = Files.createTempDirectory("rides"), file = dir.resolve("s.txt"); try (InputStream in = Files.newInputStream(Path.of(a[2]))) { new Statics(in, blocks, file).clear(); } Files.delete(file); Files.delete(dir);
        System.out.println(map); RideSim s = new RideSim(g, set, route); s.table(); s.train(); s.planks(); s.trainOdd(); s.wheel(); s.balloon(); s.trouble(); s.bare(); check(s.torn.isEmpty(), "每一刻车厢、座舱、吊篮的外形都完整，开着的一面都有对应的车窗、踏板或门" + (s.torn.isEmpty() ? "" : "：" + s.torn)); System.out.println(bad == 0 ? map + "：全部通过" : map + "：" + bad + " 项不通过"); System.exit(bad == 0 ? 0 : 1);
    }

    void open() { sim = new Sim(g); park = new Park(sim, set, route, true); }
    Man man(String name, Spot s) { Man m = sim.new Man(name, s); m.park = park; return m; }
    void tick() {
        park.tick();
        for (Ride r : park.rides) switch (r) {
            case TrainRide t -> { for (TrainRide.Train q : t.trains) for (int k = 0; k < Layout.CARS; k++) if (q.cars[k].body.live() && !q.sides[k].live() && (q.docks == null || q.docks.get(k).isEmpty() || q.flaps.isEmpty())) torn.add("第 " + (k + 1) + " 节没有侧面"); }
            case WheelRide w -> { for (int i = 0; i < w.cabins.length; i++) { boolean open = w.cabins[i].body.models[0].part().equals(Layout.cabinPart(i, true)); if (w.cabins[i].body.live() && (open != w.lids[i].live() || open != w.doors[i].live())) torn.add("座舱 " + i); if (open && w.lift(w.cabins[i]) > 1.5) torn.add("座舱 " + i + " 在高处开着门"); } }
            case BalloonRide b -> { for (int i = 0; i < 2; i++) { boolean open = b.balls[i].body.models[0].part().equals(Layout.BASKET_OPEN); if (b.balls[i].body.live() && open != b.gates[i].live()) torn.add("吊篮 " + i); if (open && b.phase == BalloonRide.Phase.FLY) torn.add("吊篮 " + i + " 飞行中开着门"); } }
            default -> {}
        }
    }
    boolean until(int max, BooleanSupplier ok) { for (int i = 0; i < max; i++) { if (ok.getAsBoolean()) return true; tick(); } return ok.getAsBoolean(); }
    void run(int n) { for (int i = 0; i < n; i++) tick(); }
    void sneak(Man m) { Carriage.Rider r = park.riders.get(m.id); if (r != null) r.car.ride.sneak(r); }
    void quit(Man m) { Carriage.Rider r = park.riders.get(m.id); if (r != null) park.leave(r, r.car.ride.safe(m.x, m.z)); m.online = false; }
    <T extends Ride> T ride(Class<T> c) { return park.rides.stream().filter(c::isInstance).map(c::cast).findFirst().orElseThrow(); }
    /** 站在实地上、没有卡进方块，也没有留在座位上。 */
    boolean fine(Man m) { return m.seat == null && !m.marked && m.solid() && g.fits(m.x, m.y, m.z); }
    static String at(Man m) { return String.format(Locale.ROOT, "%s(%.1f,%.2f,%.1f)", m.name, m.x, m.y, m.z); }
    static double flat(Man m, Spot s) { return Math.hypot(m.x - s.x(), m.z - s.z()); }
    void shut() { park.close(); }

    // ---------- 列车 ----------
    void table() {
        Timetable t = set.train().table(route); int n = set.train().count(); double gap = 1e9, v = 0, acc = 0; List<Set<Integer>> seen = new ArrayList<>(); for (int i = 0; i < n; i++) seen.add(new TreeSet<>());
        for (int k = 0; k < t.period; k++) for (int i = 0; i < n; i++) { Timetable.State s = t.at(k + t.period * i / n), u = t.at(k + t.period * ((i + 1) % n) / n), q = t.at(k + 1 + t.period * i / n), w = t.at(k + 2 + t.period * i / n); if (s.stopped()) seen.get(i).add(s.station()); if (n > 1) gap = Math.min(gap, route.wrap(u.s() - s.s())); double d = route.wrap(q.s() - s.s()), e = route.wrap(w.s() - q.s()); v = Math.max(v, d * 20); acc = Math.max(acc, Math.abs(e - d) * 400); }
        check(seen.stream().allMatch(x -> x.size() == set.train().stations().size()) && gap > 60, String.format(Locale.ROOT, "%d 列车各跑一圈 %.0f 秒都停靠 %d 站，车距最近 %.0f 格，最高 %.1f 格/秒，加减速最大 %.2f 格/秒²，每站约 %.0f 秒一班", n, t.period / 20, set.train().stations().size(), gap, v, acc, t.period / 20 / n));
    }
    /** 每一站：走上踏板入座，坐到下一站，按潜行键下车；再约定一次到站自动下车。 */
    void train() {
        open(); TrainRide ride = ride(TrainRide.class); List<Settings.Station> st = set.train().stations(); List<String> no = new ArrayList<>(); int rode = 0; Man m = man("甲", st.get(0).safe());
        for (int i = 0; i < st.size() * 2; i++) {
            int here = i % st.size(), next = (here + 1) % st.size(); String way = st.get(here).name() + "→" + st.get(next).name(); m.put(st.get(here).safe());
            if (!until(9000, () -> Arrays.stream(ride.trains).anyMatch(t -> t.station == here && !t.doors.isEmpty()))) { no.add(way + " 等不到车"); continue; }
            TrainRide.Train t = Arrays.stream(ride.trains).filter(x -> x.station == here).findFirst().orElseThrow(); Carriage c = null; Dock d = null; double far = 1e9;
            for (int k = 0; k < t.cars.length; k++) for (Dock o : t.docks.get(k)) { Vector3d w = t.cars[k].pose.world(o.side() * (o.edge() + 1), 1, 0); double q = Math.hypot(w.x - m.x, w.z - m.z); if (q < far) { far = q; c = t.cars[k]; d = o; } }
            Vector3d from = d.exit(g, c.pose, 0), to = c.pose.pos(); m.put(new Spot(from.x, from.y, from.z, 0)); int walk = 0; for (; walk < 60 && m.seat == null; walk++) { m.walk(to.x, to.z); tick(); }
            if (m.seat == null) { no.add(way + " 走不上车 " + at(m)); continue; } if (!m.said.equals("按 [key.sneak] 下车")) no.add(way + " 入座提示 " + m.said);
            if (!until(3000, () -> t.station < 0) || !m.said.equals("下一站 " + st.get(next).name())) no.add(way + " 开车提示 " + m.said); boolean asked = i >= st.size(); if (asked) { run(60); sneak(m); if (m.seat == null || !m.said.equals("到站后下车，再按一次立即离开")) no.add(way + " 途中约定下车 " + m.said); }
            if (!until(3000, () -> t.station == next)) no.add(way + " 没到站"); if (!m.said.equals(st.get(next).name() + "，按 [key.sneak] 下车")) no.add(way + " 到站提示 " + m.said);
            if (asked) until(60, () -> m.seat == null); else { run(i * 7 % 30); sneak(m); if (m.seat != null) { run(TrainRide.EASE); sneak(m); } }
            if (!fine(m) || flat(m, st.get(next).safe()) > 16) no.add(way + " 下车位置不对 " + at(m)); else rode++; run(3); if (m.seat != null) no.add(way + " 刚下车又被拉上车");
        }
        check(no.isEmpty(), "六站都能走上踏板入座、坐到下一站下车；到站再按与途中先约定各跑一圈，共 " + rode + " 段" + (no.isEmpty() ? "" : "：" + no)); shut(); check(sim.live.isEmpty() && fine(m), "停运后不留实体");
    }

    /** 每一站的每段踏板各走上一人，都坐进正对着的那一格；坐到下一站一起下车。 */
    void planks() {
        open(); TrainRide ride = ride(TrainRide.class); List<Settings.Station> st = set.train().stations(); List<String> no = new ArrayList<>(); int on = 0;
        for (int i = 0; i < st.size(); i++) {
            int here = i, next = (i + 1) % st.size(); Man host = man("站务", st.get(i).safe()); if (!until(9000, () -> Arrays.stream(ride.trains).anyMatch(t -> t.station == here && !t.doors.isEmpty()))) { no.add(st.get(i).name() + " 等不到车"); continue; } TrainRide.Train t = Arrays.stream(ride.trains).filter(x -> x.station == here).findFirst().orElseThrow(); host.online = false;
            List<Man> men = new ArrayList<>(); List<Vector3d> to = new ArrayList<>(); List<double[]> at = new ArrayList<>();
            for (int k = 0; k < Layout.CARS; k++) for (Dock d : t.docks.get(k)) for (Dock.Plank p : d.planks()) { if (p.laid() == null) continue; Pose c = t.cars[k].pose; double z = c.local(p.laid().pos().x, p.laid().pos().y, p.laid().pos().z).z; Vector3d w = d.exit(g, c, z); men.add(man(st.get(i).name() + (k + 1) + "节" + String.format(Locale.ROOT, "%.1f", z), new Spot(w.x, w.y, w.z, 0))); to.add(c.world(0, 1, z)); at.add(new double[]{k, d.side(), z}); }
            for (int n = 0; n < 45; n++) { for (int j = 0; j < men.size(); j++) men.get(j).walk(to.get(j).x, to.get(j).z); tick(); }
            for (int j = 0; j < men.size(); j++) { Carriage.Rider r = park.riders.get(men.get(j).id); double[] q = at.get(j); if (r == null) { no.add(at(men.get(j)) + " 走不上车"); continue; } on++; if (r.car != t.cars[(int) q[0]] || r.place().x() * q[1] < 0 || Math.abs(r.place().z() - q[2]) > .8) no.add(men.get(j).name + " 坐到了别处"); }
            until(3000, () -> t.station == next); run(TrainRide.EASE + 1); men.forEach(this::sneak); for (Man m : men) if (!fine(m) || flat(m, st.get(next).safe()) > 20) no.add(m.name + " 下车位置不对 " + at(m)); men.forEach(m -> m.online = false);
        }
        check(no.isEmpty(), "六站的每段踏板各走上一人，共 " + on + " 人都坐进正对着的那一格，到下一站都下到站台上" + (no.isEmpty() ? "" : "：" + first(no))); shut();
    }
    static String first(List<String> l) { return l.size() + " 处，如 " + l.subList(0, Math.min(6, l.size())); }

    /** 坐满、满员后再上、两次潜行立即离开、行人站在轨道上。 */
    void trainOdd() {
        open(); TrainRide ride = ride(TrainRide.class); Settings.Station st = set.train().stations().get(1); List<Man> crowd = new ArrayList<>(); for (int i = 0; i < 42; i++) crowd.add(man("客" + i, st.safe())); until(9000, () -> Arrays.stream(ride.trains).anyMatch(t -> t.station == 1 && !t.doors.isEmpty())); TrainRide.Train t = Arrays.stream(ride.trains).filter(x -> x.station == 1).findFirst().orElseThrow();
        int n = 0; for (int k = 0; k < t.cars.length; k++) for (int i = 0; i < 14; i++, n++) { Vector3d w = t.cars[k].pose.world(.4, 1.2, 0); crowd.get(n).put(new Spot(w.x, w.y, w.z, 0)); } run(4);
        int seats = Arrays.stream(t.cars).mapToInt(c -> c.seats.length).sum(); long on = crowd.stream().filter(m -> m.seat != null).count(); Set<Object> chairs = new HashSet<>(); crowd.forEach(m -> { if (m.seat != null) chairs.add(m.seat); });
        check(on == seats && chairs.size() == seats && crowd.stream().filter(m -> m.seat == null).allMatch(m -> m.said.equals("座位已满")), "一列车坐满 " + on + " 人各有座位，其余收到“座位已满”"); crowd.stream().filter(m -> m.seat == null).forEach(m -> m.put(st.safe()));
        until(3000, () -> t.station < 0); run(100); Man a = crowd.get(0), b = crowd.get(20); sneak(a); run(5); sneak(a); boolean left = fine(a); Man w = man("行人", st.safe()); List<String> pushed = new ArrayList<>(); int bells = sim.sounds.getOrDefault("minecraft:block.bell.use", 0);
        double s = route.nearest(t.cars[0].pose.pos().x, t.cars[0].pose.pos().z) + 60; Vector3d on2 = route.at(s); double y = g.stand(on2.x, on2.z, on2.y - 1.5, on2.y + 1.2); w.put(new Spot(on2.x, Double.isNaN(y) ? on2.y : y, on2.z, 0)); double wx = w.x, wy = w.y, wz = w.z; run(240); if (w.seat != null || w.x != wx || w.y != wy || w.z != wz) pushed.add(at(w));
        check(left, "行驶中按两次潜行键送到附近车站 " + at(a)); check(pushed.isEmpty() && sim.sounds.getOrDefault("minecraft:block.bell.use", 0) > bells, "列车经过站在轨道上的行人：行人不动、不被拉上车，司机提前鸣铃"); check(b.seat != null, "其他乘客不受影响");
        int riders = park.riders.size(); shut(); check(riders >= seats - 1 && crowd.stream().allMatch(this::fine) && sim.live.isEmpty(), "满员行驶中停运，" + riders + " 名乘客全部送回站台，不留实体");
    }

    // ---------- 摩天轮 ----------
    void wheel() {
        open(); WheelRide ride = ride(WheelRide.class); List<String> no = new ArrayList<>(); double turn = set.wheel().wheel().period; int ok = 0; Man m = man("甲", set.wheel().safe()); Wheel w = set.wheel().wheel();
        for (int k = 0; k < 8; k++) {
            int side = k % 2 == 0 ? -1 : 1; m.put(new Spot(w.x, 70, w.z + side * 3.6, 0)); if (!m.solid()) no.add("台座上等候处站不住 " + at(m)); run(40 + k * 37);
            for (int i = 0; i < 700 && m.seat == null; i++) { Carriage near = null; for (Carriage c : ride.cabins) if (ride.lift(c) < WheelRide.BOARD - .1) near = c; if (near != null) m.walk(near.pose.pos().x, near.pose.pos().z); tick(); }
            if (m.seat == null) { no.add("第 " + k + " 次走不进座舱 " + at(m)); continue; } Carriage c = park.riders.get(m.id).car; if (!m.said.equals("按 [key.sneak] 下车")) no.add("入座提示 " + m.said);
            until((int) turn, () -> c.pose.pos().y > w.y + 15.5); if (m.y < 85) no.add("没有升到高处 " + at(m)); if (k % 4 < 2) { sneak(m); if (!m.said.equals("转到底后下车，再按一次立即离开")) no.add("途中提示 " + m.said); until((int) turn, () -> m.seat == null); } else { until((int) turn, () -> ride.lift(c) < WheelRide.ALIGHT - .05); sneak(m); }
            if (!fine(m) || Math.abs(m.y - 70) > .3) no.add("下车位置不对 " + at(m)); else ok++; double x = m.x, z = m.z; run(30); if (m.seat != null) no.add("下车后又被拉上座舱 " + at(m)); m.x = x; m.z = z;
        }
        check(no.isEmpty(), "从台座南北两侧走进座舱，转过最高点后回到台座下来，共 " + ok + " 次" + (no.isEmpty() ? "" : "：" + no));
        List<Man> four = new ArrayList<>(); for (int i = 0; i < 5; i++) four.add(man("客" + i, set.wheel().safe())); until(700, () -> Arrays.stream(ride.cabins).anyMatch(c -> ride.lift(c) < .6)); Carriage c = Arrays.stream(ride.cabins).filter(q -> ride.lift(q) < .6).findFirst().orElseThrow(); for (Man f : four) f.put(new Spot(c.pose.pos().x, 70, c.pose.pos().z, 0)); run(2); check(four.stream().filter(f -> f.seat != null).count() == 4, "一个座舱坐 4 人，第 5 人" + four.stream().filter(f -> f.seat == null).findFirst().map(f -> "收到“" + f.said + "”").orElse("也上去了"));
        run((int) turn / 2); Man f = four.stream().filter(q -> q.seat != null).findFirst().orElseThrow(); double high = f.y; sneak(f); sneak(f); check(high > 95 && fine(f), String.format(Locale.ROOT, "在 y=%.0f 处按两次潜行键回到台座", high)); shut(); check(sim.live.isEmpty() && four.stream().allMatch(this::fine), "转动中停运，乘客全部回到台座，不留实体");
    }

    // ---------- 热气球 ----------
    void balloon() {
        open(); BalloonRide ride = ride(BalloonRide.class); Settings.Air air = set.balloon(); List<String> no = new ArrayList<>(); Man m = man("甲", air.start().safe()), o = man("乙", air.finish().safe()); double[] top = {0};
        for (int k = 0; k < 4; k++) {
            Settings.Port from = k % 2 == 0 ? air.start() : air.finish(), to = k % 2 == 0 ? air.finish() : air.start(); m.put(from.safe()); o.put(to.safe()); boolean both = k > 1; run(100);
            for (int i = 0; i < 100 && m.seat == null; i++) { Carriage c = near(ride, m); m.walk(c.pose.pos().x, c.pose.pos().z); tick(); } if (m.seat == null) { no.add("第 " + k + " 次走不进吊篮 " + at(m)); continue; }
            if (both) for (int i = 0; i < 100 && o.seat == null; i++) { Carriage c = near(ride, o); o.walk(c.pose.pos().x, c.pose.pos().z); tick(); }
            if (!until(air.countdown() + 5, () -> ride.phase == BalloonRide.Phase.FLY)) no.add("没有起飞"); top[0] = 0; if (!until(air.flight() + 5, () -> { top[0] = Math.max(top[0], m.y); return ride.phase == BalloonRide.Phase.REST; })) no.add("没有降落");
            if (!until(40, () -> m.seat == null && o.seat == null)) no.add("降落后没有下来"); if (!fine(m) || flat(m, to.safe()) > 9) no.add("第 " + k + " 次下来的位置不对 " + at(m)); if (both && (!fine(o) || flat(o, from.safe()) > 9)) no.add("对向乘客下来的位置不对 " + at(o)); if (!until(120, () -> ride.phase == BalloonRide.Phase.WAIT)) no.add("降落后没有回到待客状态"); run(60); if (m.seat != null || o.seat != null) no.add("下来后又被拉上去");
        }
        check(no.isEmpty() && top[0] > 150, String.format(Locale.ROOT, "起点与终点之间往返两趟，最高 y=%.0f，每趟都落地下客并回到可再次乘坐的状态%s", top[0], no.isEmpty() ? "" : "：" + no));
        List<Man> l = new ArrayList<>(); int full = Layout.BASKET_SEATS.length; for (int i = 0; i <= full; i++) { Man q = man("客" + i, air.start().safe()); l.add(q); Vector3d p = near(ride, q).pose.pos(); q.put(new Spot(p.x, p.y + .2, p.z, 0)); run(2); } check(l.stream().filter(q -> q.seat != null).count() == full && l.get(full).said.equals("座位已满"), "吊篮坐 " + full + " 人，再来的人收到“" + l.get(full).said + "”"); l.get(full).put(air.start().safe());
        sneak(l.get(0)); check(fine(l.get(0)), "起飞前可以随时下来 " + at(l.get(0))); until(air.countdown() + 5, () -> ride.phase == BalloonRide.Phase.FLY); run(air.flight() / 2); double high = l.get(1).y; sneak(l.get(1)); String said = l.get(1).said; sneak(l.get(1)); check(high > 120 && said.equals("降落后下车，再按一次立即离开") && fine(l.get(1)), String.format(Locale.ROOT, "在 y=%.0f 处按两次潜行键送回地面 %s", high, at(l.get(1))));
        shut(); check(sim.live.isEmpty() && l.stream().allMatch(this::fine), "飞行中停运，乘客全部送回地面，不留实体");
        open(); BalloonRide b = ride(BalloonRide.class); Man q = man("丙", air.start().safe()); run(5); for (int i = 0; i < 100 && q.seat == null; i++) { Carriage c = near(b, q); q.walk(c.pose.pos().x, c.pose.pos().z); tick(); } run(40); sneak(q); run(30); check(b.phase == BalloonRide.Phase.WAIT && fine(q), "起飞前乘客都下来了，气球继续待客"); shut();
    }
    static Carriage near(BalloonRide r, Man m) { Carriage a = r.balls[0], b = r.balls[1]; return Math.hypot(a.pose.pos().x - m.x, a.pose.pos().z - m.z) < Math.hypot(b.pose.pos().x - m.x, b.pose.pos().z - m.z) ? a : b; }

    // ---------- 意外 ----------
    void trouble() {
        List<String> no = new ArrayList<>(); String[] kinds = {"列车", "摩天轮", "热气球"};
        for (int k = 0; k < 3; k++) for (String what : new String[]{"掉线", "被传送走", "座位被清除", "被挤下座位", "被挤下座位后同一刻掉线", "外形被清除"}) {
            open(); Man m = man("甲", set.wheel().safe()); run(3); seat(m, k); if (m.seat == null) { no.add(kinds[k] + " 没能入座"); continue; } run(k == 0 ? 400 : k == 1 ? 900 : 1400); if (m.seat == null) { no.add(kinds[k] + " 途中掉了座"); continue; } String tag = kinds[k] + what;
            switch (what) {
                case "掉线" -> { quit(m); run(3); if (!fine(m)) no.add(tag + " " + at(m)); }
                case "被传送走" -> { Sim.Thing t = m.seat; t.rider = null; m.seat = null; park.lost(m.proxy); m.put(set.train().stations().get(3).safe()); run(3); if (flat(m, set.train().stations().get(3).safe()) > .01 || m.marked || !park.riders.isEmpty()) no.add(tag + " 被拉走 " + at(m)); }
                case "座位被清除" -> { m.seat.drop(); run(3); if (!fine(m)) no.add(tag + " " + at(m)); }
                case "被挤下座位" -> { Sim.Thing t = m.seat; t.rider = null; m.seat = null; park.lost(m.proxy); run(3); if (!fine(m)) no.add(tag + " " + at(m)); }
                case "被挤下座位后同一刻掉线" -> { Sim.Thing t = m.seat; t.rider = null; m.seat = null; park.lost(m.proxy); m.online = false; run(3); if (!m.marked) no.add(tag + " 没有保留标记"); m.online = true; sim.mark(m.proxy, false); sim.send(m.proxy, park.safe(m.x, m.z)); if (!fine(m)) no.add(tag + " " + at(m)); }
                default -> { List.copyOf(sim.live).stream().filter(t -> t.look.startsWith("model:")).forEach(Sim.Thing::drop); int before = (int) sim.live.stream().filter(t -> t.look.startsWith("model:")).count(); run(10); if (before != 0 || sim.live.stream().noneMatch(t -> t.look.startsWith("model:")) || m.seat == null) no.add(tag + " 没有重新生成"); }
            }
            m.online = true; if (sim.live.stream().filter(t -> t.look.equals("座位")).count() != park.riders.size()) no.add(tag + " 留下空座位实体"); shut(); if (!sim.live.isEmpty()) no.add(tag + " 停运后留下 " + sim.live.size() + " 个实体");
        }
        check(no.isEmpty(), "三种载具行驶途中掉线、被传送、座位或外形被清除、被挤下座位，乘客都回到地面，不留实体" + (no.isEmpty() ? "" : "：" + no));
        open(); Man m = man("甲", set.wheel().safe()); run(50); int full = sim.live.size(); m.online = false; run(2); boolean gone = sim.live.isEmpty(); int moved = sim.moves; run(1507); gone &= sim.live.isEmpty() && sim.moves == moved; m.online = true; run(20); TrainRide r = ride(TrainRide.class); gone &= sim.live.size() >= 16 && Arrays.stream(r.trains).allMatch(t -> { Timetable.State s = r.table.at(park.now + t.phase); return t.station == (s.stopped() ? s.station() : -1) && t.cars[1].pose.pos().distance(route.car(s.s()).pos()) < 1.3; }); check(full > 0 && gone, "没有玩家在线时撤走全部实体并停止计算（在线时 " + full + " 个），有人回来后按时刻接着运行"); shut();
    }
    /** 直接放到第 k 种载具的上车处入座。 */
    Carriage seat(Man m, int k) {
        if (k == 0) { TrainRide r = ride(TrainRide.class); until(9000, () -> Arrays.stream(r.trains).anyMatch(t -> !t.doors.isEmpty() || t.station >= 0 && follow(m, t.cars[1]))); TrainRide.Train t = Arrays.stream(r.trains).filter(x -> !x.doors.isEmpty()).findFirst().orElseThrow(); follow(m, t.cars[1]); run(2); return t.cars[1]; }
        if (k == 1) { WheelRide r = ride(WheelRide.class); until(700, () -> Arrays.stream(r.cabins).anyMatch(c -> r.lift(c) < .6)); Carriage c = Arrays.stream(r.cabins).filter(q -> r.lift(q) < .6).findFirst().orElseThrow(); m.put(new Spot(c.pose.pos().x, 70.1, c.pose.pos().z, 0)); run(2); return c; }
        BalloonRide r = ride(BalloonRide.class); m.put(set.balloon().start().safe()); run(5); Carriage c = near(r, m); follow(m, c); run(2); return c;
    }
    private boolean follow(Man m, Carriage c) { Vector3d w = c.pose.world(.3, 1, 0); m.put(new Spot(w.x, w.y, w.z, 0)); return false; }

    // ---------- 开销 ----------
    void bare() {
        open(); sim.bare = true; Man m = man("甲", set.train().stations().get(0).safe()); run(4800); long cubes = sim.live.stream().filter(t -> t.look.startsWith("block:")).count(); check(cubes > 0 && sim.live.stream().filter(t -> t.look.startsWith("model:")).count() > 0, "有玩家没加载资源包时另外生成简化外形，共 " + cubes + " 个方块展示实体，最多同时 " + sim.peak + " 个实体"); sim.bare = false; run(10); check(sim.live.stream().noneMatch(t -> t.look.startsWith("block:")), "这样的玩家离开后撤走简化外形"); shut();
        open(); m = man("甲", set.train().stations().get(0).safe()); long t0 = System.nanoTime(); run(4800); System.out.printf(Locale.ROOT, "  全部载具运行 4 分钟：最多 %d 个实体，平均每刻移动 %.1f 个、更新姿态 %.1f 个，逻辑耗时每刻 %.0f 微秒%n", sim.peak, sim.moves / 4800.0, sim.morphs / 4800.0, (System.nanoTime() - t0) / 4800.0 / 1000); shut();
    }
}
