package rides.plugin;

import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.joml.Vector3d;
import rides.core.Route;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 正在运行的全部载具与乘客。 */
final class Park {
    /** 下车后多少刻内不再自动入座。 */
    static final int REST = 40;

    final Stage stage; final Settings set; final List<Ride> rides = new ArrayList<>(); final Map<UUID, Rider> riders = new LinkedHashMap<>(); final Map<Entity, Carriage> touch = new HashMap<>();
    private final Map<UUID, Integer> rest = new HashMap<>(); private final List<Runnable> next = new ArrayList<>(); private boolean awake; int now;

    /** cleared 为静态占位是否已撤下；没撤下时只开列车。 */
    Park(Stage stage, Settings set, Route route, boolean cleared) {
        this.stage = stage; this.set = set; rides.add(new TrainRide(this, route)); if (cleared) { rides.add(new WheelRide(this)); rides.add(new BalloonRide(this)); }
    }

    void tick() {
        now++; List<Runnable> l = List.copyOf(next); next.clear(); l.forEach(Runnable::run); if (now % 200 == 0) rest.values().removeIf(t -> t < now);
        // 没有玩家时撤掉实体、停止计算；载具位置只取决于时刻，有人进来时直接接上
        if (stage.players().isEmpty() && riders.isEmpty()) { if (awake) rides.forEach(Ride::remove); awake = false; return; }
        awake = true; for (Ride r : rides) r.tick(now);
        for (Rider r : List.copyOf(riders.values())) if (!r.chair.isValid()) lost(r.player);
    }

    /** 可以入座：没在乘坐、没按潜行、没在飞行，也不是刚下车。 */
    boolean ready(Player p) { return !riders.containsKey(p.getUniqueId()) && !p.isSneaking() && !p.isFlying() && !p.isInsideVehicle() && !p.isDead() && p.getGameMode() != GameMode.SPECTATOR && rest.getOrDefault(p.getUniqueId(), 0) < now; }

    void board(Player p, Carriage c, Vector3d at) {
        int i = c.free(at); if (i < 0) { say(p, "座位已满"); return; }
        Entity chair = stage.chair(c.spot(i), c.body.steps); if (!chair.addPassenger(p)) { chair.remove(); return; }
        Rider r = new Rider(p, c, i, chair); c.riders[i] = r; riders.put(p.getUniqueId(), r); stage.mark(p, true); p.setRotation(c.pose.yaw(r.place().yaw()), 0); say(p, press(""));
    }

    /** 让乘客下车并站到 to。 */
    void leave(Rider r, Spot to) { drop(r); r.player.leaveVehicle(); r.chair.remove(); stage.send(r.player, to); stage.mark(r.player, false); }

    /** 乘客因别的原因离开了座位：被其他插件传送、死亡，或座位实体被清除。若仍悬在原处，送回地面。 */
    void lost(Player p) {
        Rider r = riders.get(p.getUniqueId()); if (r == null) return; Vector3d at = r.car.spot(r.seat); drop(r);
        // 同一刻掉线的玩家保留“正在乘坐”的标记，下次进入时送回地面
        next.add(() -> { r.chair.remove(); if (!p.isOnline()) return; stage.mark(p, false); if (!p.isDead() && !p.isInsideVehicle() && stage.players().contains(p) && at.distance(p.getX(), p.getY(), p.getZ()) <= 8) stage.send(p, r.car.ride.safe(at.x, at.z)); });
    }
    private void drop(Rider r) { riders.remove(r.player.getUniqueId()); r.car.riders[r.seat] = null; rest.put(r.player.getUniqueId(), now + REST); }

    /** 全体乘客送回地面并撤掉所有实体。 */
    void close() { for (Rider r : List.copyOf(riders.values())) leave(r, r.car.ride.safe(r.player.getX(), r.player.getZ())); rides.forEach(Ride::remove); touch.keySet().forEach(Entity::remove); touch.clear(); next.forEach(Runnable::run); next.clear(); }

    /** 离玩家最近的安全位置。 */
    Spot safe(double x, double z) { return Ride.nearest(x, z, rides.stream().map(r -> r.safe(x, z)).toArray(Spot[]::new)); }

    /** “按 Shift 下车”，键名随玩家自己的按键设置。 */
    static Component press(String head) { return Component.text(head + "按 ").append(Component.keybind("key.sneak")).append(Component.text(" 下车")); }
    void say(Player p, String s) { say(p, Component.text(s)); }
    void say(Player p, Component c) { p.sendActionBar(c); }
}
