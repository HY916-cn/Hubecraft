package rides.plugin;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.joml.Vector3d;
import org.joml.Vector3f;
import rides.core.*;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 环岛列车：几列车按同一张时刻表等间隔行驶。停站时站台一侧的车窗掀起、侧板放下当踏板，整节车厢都能上下。 */
final class TrainRide extends Ride {
    /** 每 STEP 刻更新一次位置，客户端用 EASE 刻滑到新位置。 */
    static final int STEP = 3, EASE = 5;
    /** 停稳多少刻后开门、多少刻后开始上下客，发车前多少刻关门。 */
    static final int LIFT = 6, OPEN = 16, CLOSE = 26;

    final Route route; final Timetable table; final List<Settings.Station> stations; final Train[] trains; final Pose[] stops;

    TrainRide(Park park, Route route) {
        super(park); this.route = route; Settings.Train t = park.set.train(); stations = t.stations(); table = t.table(route); stops = stations.stream().map(s -> route.car(s.stop())).toArray(Pose[]::new);
        trains = new Train[t.count()]; for (int i = 0; i < trains.length; i++) trains[i] = new Train(table.period * i / trains.length);
    }

    /** 一段踏板放下或收起时的缩放。 */
    static Vector3f size(Dock.Plank p, boolean down) { return new Vector3f((float) ((down ? p.length() : Layout.FLAP) / Layout.PLANK), 1, down ? (float) (p.width() / Layout.BAY) : 1); }
    /** 停站时转动的一块：关着与打开时的位置、缩放。 */
    private record Flap(Body body, Pose shut, Pose open, Vector3f small, Vector3f large) { void place(boolean on) { body.size(on ? large : small); body.place(on ? open : shut); } }

    /** 一列车。station 为停靠中的车站序号，行驶中为 -1。 */
    final class Train {
        final double phase; final Carriage[] cars = new Carriage[Layout.CARS]; final Body[] sides = new Body[Layout.CARS]; final List<Flap> flaps = new ArrayList<>(); final List<Entity> doors = new ArrayList<>();
        List<List<Dock>> docks; int station = -1, since, bell;

        Train(double phase) {
            this.phase = phase;
            for (int k = 0; k < cars.length; k++) { cars[k] = new Carriage(TrainRide.this, new Body(stage, EASE, Plain.car(k), new Body.Model(Layout.car(k), Layout.twist(k))), Layout.seats(k)); sides[k] = new Body(stage, EASE, Plain.sides(1, -1), new Body.Model(Layout.SIDES_PART, 0)); }
        }

        void tick(int now) {
            Timetable.State s = table.at(now + phase); int here = s.stopped() ? s.station() : -1; boolean turn = here != station;
            if (turn) { shut(); station = here; since = now; if (here < 0) tell(Component.text("下一站 " + stations.get(s.station()).name())); }
            if (turn || now % STEP == 0 || cars[0].pose == null) for (int k = 0; k < cars.length; k++) {
                cars[k].place(route.car(s.s() + (1 - k) * Layout.PITCH));
                // 开关门时由 flaps 接替整片车厢侧面，两者重叠几刻，换的时候不会闪
                if (docks == null || docks.get(k).isEmpty() || now - since < LIFT || s.left() < CLOSE / 2) sides[k].place(cars[k].pose); else sides[k].remove();
            }
            if (turn) ring(); if (turn && station >= 0) tell(Park.press(stations.get(station).name() + "，"));
            if (station >= 0) halt(now, now - since, s.left()); else if (now % 10 == 0 && now >= bell) warn(s.s());
        }

        /** 停站：开门，上下客，发车前关门。 */
        void halt(int now, int t, double left) {
            if (!stage.seen(cars[1].pose.pos())) { if (docks != null) { shut(); for (int k = 0; k < cars.length; k++) sides[k].place(cars[k].pose); } return; }
            if (docks == null) {
                if (t < 2) return; docks = new ArrayList<>(); for (Carriage c : cars) { List<Dock> l = Dock.find(stage, c.pose, stations.get(station).side()); docks.add(l); if (!l.isEmpty()) for (int side : new int[]{1, -1}) flaps(c.pose, side, l); }
            }
            if (now % STEP == 0) for (Flap f : flaps) f.place(t >= LIFT && left > CLOSE);
            if (t < OPEN || left <= CLOSE) { close(); return; }
            for (int k = 0; k < cars.length; k++) {
                Carriage c = cars[k]; List<Dock> l = docks.get(k); for (Rider r : c.riders) if (r != null && r.leave) park.leave(r, exit(r));
                if (now % 2 == 0) board(c, q -> Math.abs(q.z) < Layout.PITCH / 2 && q.y > -.8 && q.y < 2.8 && (Math.abs(q.x) < Layout.BODY || l.stream().anyMatch(d -> onto(c.pose, d, q))));
            }
            if (doors.isEmpty()) for (int k = 0; k < cars.length; k++) for (Dock d : docks.get(k)) for (int i = -1; i < 2; i++) { Entity e = stage.touch(cars[k].pose.world(d.side() * (Layout.BODY + d.edge()) / 2, Layout.FLOOR, i * 2 * Layout.BAY), 2 * Layout.BAY, 2.2); doors.add(e); park.touch.put(e, cars[k]); }
        }
        /** 车厢一侧的部件：对着站台时是一排掀起的车窗和几段踏板，背着站台时不动。 */
        private void flaps(Pose c, int side, List<Dock> l) {
            Vector3f one = new Vector3f(1); Dock d = l.stream().filter(o -> o.side() == side).findFirst().orElse(null);
            if (d == null) { flaps.add(new Flap(new Body(stage, EASE, Plain.sides(side), new Body.Model(Layout.SIDE_PART, side > 0 ? 0 : Math.PI)), c, c, one, one)); return; }
            flaps.add(new Flap(new Body(stage, 14, List.of(), new Body.Model(Layout.WING_PART, 0)), Layout.wing(c, side, 0), Layout.wing(c, side, 1), one, one));
            for (int i = 0; i < Layout.BAYS; i++) { Dock.Plank p = d.planks().get(i); boolean fits = p.laid() != null; flaps.add(new Flap(new Body(stage, 10, Plain.plank(), new Body.Model(Layout.plank(i), 0)), p.shut(), fits ? p.laid() : p.shut(), size(p, false), size(p, fits))); }
        }
        /** 已经走过站台边沿，踏上了踏板。 */
        private boolean onto(Pose c, Dock d, Vector3d q) { Vector3d w = c.world(q.x, q.y, q.z); return q.x * d.side() > 0 && q.x * d.side() < d.edge() && !d.on(stage, w.x, w.z); }
        void close() { for (Entity e : doors) { park.touch.remove(e); e.remove(); } doors.clear(); }
        void shut() { close(); for (Flap f : flaps) f.body.remove(); flaps.clear(); docks = null; }

        /** 前方轨道上有人时鸣铃。列车没有碰撞箱，不会推挤行人。 */
        void warn(double s) {
            Vector3d head = cars[0].pose.pos();
            for (Player p : stage.players()) {
                if (park.riders.containsKey(p.getUniqueId()) || Math.hypot(p.getX() - head.x, p.getZ() - head.z) > 40) continue;
                double q = route.nearest(p.getX(), p.getZ()); Vector3d c = route.at(q);
                if (route.wrap(q - s - Layout.PITCH) < 32 && Math.hypot(p.getX() - c.x, p.getZ() - c.z) < 2.6 && Math.abs(p.getY() - c.y) < 3) { ring(); bell = park.now + 60; return; }
            }
        }
        void ring() { if (stage.seen(cars[0].pose.pos())) stage.sound(cars[0].pose.world(0, 3.7, 3.3), "minecraft:block.bell.use", 1.5, 1.2); }
        void tell(Component c) { for (Carriage k : cars) for (Rider r : k.riders) if (r != null) park.say(r.player, c); }
    }

    @Override void tick(int now) {
        for (Train t : trains) t.tick(now);
        if (now % 40 == 0) for (Player p : stage.players()) if (park.ready(p)) for (int i = 0; i < stops.length; i++) { Vector3d q = stops[i].local(p.getX(), p.getY(), p.getZ()); if (Math.abs(q.x) < 8 && Math.abs(q.z) < 13 && q.y > -1 && q.y < 4) greet(p, i, now); }
    }
    /** 站台上的提示：车到了提示上车，没到则报时间。 */
    private void greet(Player p, int i, int now) {
        double eta = Double.MAX_VALUE; for (Train t : trains) { if (t.station == i) { if (!t.doors.isEmpty()) park.say(p, "走上踏板即可乘车"); return; } eta = Math.min(eta, table.eta(now + t.phase, i)); }
        park.say(p, "环岛列车 " + (int) Math.ceil(eta / 20) + " 秒后到站");
    }

    @Override Spot exit(Rider r) {
        for (Train t : trains) for (int k = 0; k < t.cars.length; k++) {
            if (t.cars[k] != r.car) continue; if (t.station < 0 || t.docks == null || park.now - t.since < EASE) return null;
            Spot safe = stations.get(t.station).safe(); Pose c = r.car.pose; double yaw = Math.toRadians(r.player.getYaw()), x = c.local(c.pos().x - Math.sin(yaw), c.pos().y, c.pos().z + Math.cos(yaw)).x; if (Math.abs(x) < .35) x = c.local(safe.x(), safe.y(), safe.z()).x;
            Dock best = null; for (Dock d : t.docks.get(k)) if (best == null || d.side() * x > 0) best = d; Vector3d p = best == null ? null : best.exit(stage, c, r.place().z());
            return p == null ? safe : new Spot(p.x, p.y, p.z, c.yaw(best.side() * Math.PI / 2));
        }
        return null;
    }
    @Override Spot safe(double x, double z) { return nearest(x, z, stations.stream().map(Settings.Station::safe).toArray(Spot[]::new)); }
    @Override String later() { return "到站后下车"; }
    @Override void remove() { for (Train t : trains) { t.shut(); for (Carriage c : t.cars) c.body.remove(); for (Body b : t.sides) b.remove(); } }
    @Override String status() {
        StringJoiner s = new StringJoiner("；", "环岛列车：", ""); for (Train t : trains) { long n = Arrays.stream(t.cars).flatMap(c -> Arrays.stream(c.riders)).filter(Objects::nonNull).count(); s.add((t.station >= 0 ? "停靠" + stations.get(t.station).name() : "驶向" + stations.get(table.at(park.now + t.phase).station()).name()) + " " + n + " 人"); } return s.toString();
    }
}
