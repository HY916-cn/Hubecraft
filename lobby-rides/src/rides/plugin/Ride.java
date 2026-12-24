package rides.plugin;

import org.bukkit.entity.Player;
import org.joml.Vector3d;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;

/** 一类载具。 */
abstract class Ride {
    final Park park; final Stage stage;
    Ride(Park park) { this.park = park; stage = park.stage; }

    abstract void tick(int now);
    /** 停靠时的下车位置；行驶途中为 null。 */
    abstract Spot exit(Rider r);
    /** 中途离开时送回的位置。 */
    abstract Spot safe(double x, double z);
    /** 途中按下潜行键时的答复，例如“到站后下车”。 */
    abstract String later();
    abstract String status();
    abstract void remove();

    /** 乘客按下潜行键：停靠时直接下车；途中先约定下次停靠时下车，再按一次送回地面。 */
    final void sneak(Rider r) {
        Spot s = exit(r); if (s == null && r.leave) s = safe(r.player.getX(), r.player.getZ());
        if (s != null) { park.leave(r, s); return; }
        r.leave = true; park.say(r.player, later() + "，再按一次立即离开");
    }

    /** 范围内的玩家自动入座。zone 判断载具坐标里的位置是否在上车处。 */
    final void board(Carriage c, java.util.function.Predicate<Vector3d> zone) {
        Vector3d o = c.pose.pos();
        for (Player p : stage.players()) { if (Math.abs(p.getX() - o.x) > 8 || Math.abs(p.getZ() - o.z) > 8 || Math.abs(p.getY() - o.y) > 8) continue; Vector3d q = c.pose.local(p.getX(), p.getY(), p.getZ()); if (zone.test(q) && park.ready(p)) park.board(p, c, q); }
    }
    static Spot nearest(double x, double z, Spot... l) { Spot b = l[0]; for (Spot s : l) if (Math.hypot(s.x() - x, s.z() - z) < Math.hypot(b.x() - x, b.z() - z)) b = s; return b; }
}
