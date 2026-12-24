package rides.plugin;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.joml.Vector3d;
import rides.core.*;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 环岛列车：几列车按同一张时刻表等间隔行驶，停站时放下踏板上下客。 */
final class TrainRide extends Ride {
    /** 每 STEP 刻更新一次位置，客户端用 EASE 刻滑到新位置。 */
    static final int STEP = 3, EASE = 5;
    /** 停稳多少刻后开始上下客，发车前多少刻收起踏板。 */
    static final int OPEN = 16, CLOSE = 26;

    final Route route; final Timetable table; final List<Settings.Station> stations; final Train[] trains; final Pose[] stops;

    TrainRide(Park park, Route route) {
        super(park); this.route = route; Settings.Train t = park.set.train(); stations = t.stations(); table = t.table(route); stops = stations.stream().map(s -> route.car(s.stop())).toArray(Pose[]::new);
        trains = new Train[t.count()]; for (int i = 0; i < trains.length; i++) trains[i] = new Train(table.period * i / trains.length);
    }

    /** 一列车。station 为停靠中的车站序号，行驶中为 -1。 */
    final class Train {
        final double phase; final Carriage[] cars = new Carriage[Layout.CARS]; final List<Body> planks = new ArrayList<>(); final List<Dock> laid = new ArrayList<>(); final List<Entity> doors = new ArrayList<>();
        List<List<Dock>> docks; int station = -1, since, bell;

        Train(double phase) {
            this.phase = phase;
            for (int k = 0; k < cars.length; k++) { boolean m = k == 0; cars[k] = new Carriage(TrainRide.this, new Body(stage, EASE, Plain.car(m), new Body.Model(m ? Layout.MOTOR_PART : Layout.COACH_PART, 0)), m ? Layout.MOTOR : Layout.COACH); }
        }

        void tick(int now) {
            Timetable.State s = table.at(now + phase); int here = s.stopped() ? s.station() : -1; boolean turn = here != station;
            if (turn) { shut(); station = here; since = now; if (here < 0) tell(Component.text("下一站 " + stations.get(s.station()).name())); }
            if (turn || now % STEP == 0 || cars[0].pose == null) for (int k = 0; k < cars.length; k++) cars[k].place(route.car(s.s() + (1 - k) * Layout.PITCH));
            if (turn) ring(); if (turn && station >= 0) tell(Park.press(stations.get(station).name() + "，"));
            if (station >= 0) halt(now, now - since, s.left()); else if (now % 10 == 0 && now >= bell) warn(s.s());
        }

        /** 停站：放下踏板，上下客，发车前收起。 */
        void halt(int now, int t, double left) {
            if (!stage.seen(cars[1].pose.pos())) { shut(); return; }
            if (docks == null) {
                if (t < 2) return; docks = new ArrayList<>();
                for (Carriage c : cars) { List<Dock> l = Dock.find(stage, c.pose, stations.get(station).side()); docks.add(l); for (Dock d : l) { laid.add(d); planks.add(new Body(stage, 10, Plain.plank(), new Body.Model(Layout.PLANK_PART, 0))); } }
            }
            boolean open = t >= OPEN && left > CLOSE;
            if (now % STEP == 0) for (int i = 0; i < planks.size(); i++) planks.get(i).place(t >= 6 && left > CLOSE ? laid.get(i).laid() : laid.get(i).stowed());
            if (!open) { close(); return; }
            for (int k = 0; k < cars.length; k++) {
                Carriage c = cars[k]; List<Dock> l = docks.get(k); for (Rider r : c.riders) if (r != null && r.leave) park.leave(r, exit(r));
                if (now % 2 == 0) board(c, q -> Math.abs(q.z) < Layout.PITCH / 2 && q.y > -.8 && q.y < 2.8 && (Math.abs(q.x) < Layout.BODY || l.stream().anyMatch(d -> onto(c.pose, d, q))));
            }
            if (doors.isEmpty()) for (int k = 0; k < cars.length; k++) for (Dock d : docks.get(k)) { Entity e = stage.touch(cars[k].pose.world(d.side() * (Layout.BODY + d.edge()) / 2, Layout.FLOOR, 0), 2.6, 2.2); doors.add(e); park.touch.put(e, cars[k]); }
        }
        /** 已经走过站台边沿，踏上了踏板。 */
        private boolean onto(Pose c, Dock d, Vector3d q) { Vector3d w = c.world(q.x, q.y, q.z); return q.x * d.side() > 0 && q.x * d.side() < d.edge() && !d.on(stage, w.x, w.z); }
        void close() { for (Entity e : doors) { park.touch.remove(e); e.remove(); } doors.clear(); }
        void shut() { close(); planks.forEach(Body::remove); planks.clear(); laid.clear(); docks = null; }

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
    @Override void remove() { for (Train t : trains) { t.shut(); for (Carriage c : t.cars) c.body.remove(); } }
    @Override String status() {
        StringJoiner s = new StringJoiner("；", "环岛列车：", ""); for (Train t : trains) { long n = Arrays.stream(t.cars).flatMap(c -> Arrays.stream(c.riders)).filter(Objects::nonNull).count(); s.add((t.station >= 0 ? "停靠" + stations.get(t.station).name() : "驶向" + stations.get(table.at(park.now + t.phase).station()).name()) + " " + n + " 人"); } return s.toString();
    }
}
