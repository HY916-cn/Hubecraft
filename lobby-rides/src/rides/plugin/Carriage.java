package rides.plugin;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.joml.Vector3d;
import rides.core.Layout.Seat;
import rides.core.Pose;

/** 一节车厢、一个轿厢或一只吊篮：外形、座位与乘客。 */
final class Carriage {
    /** 乘客。leave 表示下一次停靠时下车。 */
    static final class Rider {
        final Player player; final Carriage car; final int seat; final Entity chair; boolean leave;
        Rider(Player player, Carriage car, int seat, Entity chair) { this.player = player; this.car = car; this.seat = seat; this.chair = chair; }
        Seat place() { return car.seats[seat]; }
    }

    final Ride ride; final Body body; final Seat[] seats; final Rider[] riders; Pose pose;

    Carriage(Ride ride, Body body, Seat[] seats) { this.ride = ride; this.body = body; this.seats = seats; riders = new Rider[seats.length]; }

    void place(Pose p) { pose = p; body.place(p); for (Rider r : riders) if (r != null) body.stage.move(r.chair, spot(r.seat)); }
    Vector3d spot(int seat) { return pose.world(seats[seat].x(), seats[seat].y(), seats[seat].z()); }
    boolean empty() { for (Rider r : riders) if (r != null) return false; return true; }

    /** 离上车处最近的空座，中间座位最后坐；满员为 -1。 */
    int free(Vector3d local) {
        int best = -1; double c = Double.MAX_VALUE;
        for (int i = 0; i < seats.length; i++) { if (riders[i] != null) continue; double d = Math.hypot((seats[i].x() - local.x) / 2, seats[i].z() - local.z) + (Math.abs(seats[i].x()) < .1 ? 9 : 0); if (d < c) { c = d; best = i; } }
        return best;
    }
}
