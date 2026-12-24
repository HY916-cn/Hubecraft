package rides.plugin;

import org.bukkit.entity.Player;
import rides.core.*;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 摩天轮：一直匀速转动，轿厢经过台座时走进门洞即可入座。 */
final class WheelRide extends Ride {
    static final int STEP = 5, EASE = 7;
    /** 轿厢地板高出台座多少格以内可以上车、可以下车。 */
    static final double BOARD = .6, ALIGHT = .9;

    final Settings.Rotor set; final Wheel wheel; final Body[] rims = new Body[3]; final Body hub; final Carriage[] cabins = new Carriage[Wheel.CABINS];

    WheelRide(Park park) {
        super(park); set = park.set.wheel(); wheel = set.wheel(); hub = new Body(stage, EASE, List.of(), new Body.Model(Layout.HUB_PART, 0));
        for (int k = 0; k < rims.length; k++) rims[k] = new Body(stage, EASE, k == 0 ? Plain.wheel() : List.of(), new Body.Model(Layout.RIM_PART, 0));
        for (int i = 0; i < cabins.length; i++) cabins[i] = new Carriage(this, new Body(stage, EASE, Plain.cabin(Layout.CABIN_COLORS[i]), new Body.Model(Layout.cabinPart(i), 0)), Layout.CABIN);
    }

    @Override void tick(int now) {
        if (now % STEP == 0 || cabins[0].pose == null) { for (int k = 0; k < rims.length; k++) rims[k].place(wheel.rim(now, k)); hub.place(wheel.rim(now, 0)); for (int i = 0; i < cabins.length; i++) cabins[i].place(wheel.cabin(now, i)); }
        if (now % 2 == 0) for (Carriage c : cabins) {
            if (now % 40 == 0 && lift(c) < ALIGHT) for (Rider r : c.riders) if (r != null) park.say(r.player, Park.press("")); // 转回台座时再提示一次
            if (lift(c) > BOARD) continue; for (Rider r : c.riders) if (r != null && r.leave) park.leave(r, exit(r));
            board(c, q -> Math.abs(q.x) < 1.15 && Math.abs(q.z) < 1.3 && q.y > Layout.CABIN_FLOOR - .8 && q.y < Layout.CABIN_FLOOR + 1);
        }
        if (now % 40 == 0) for (Player p : stage.players()) if (Math.abs(p.getX() - wheel.x) < 8 && Math.abs(p.getZ() - wheel.z) < 9 && p.getY() > set.floor() - .5 && p.getY() < set.floor() + 2 && park.ready(p)) park.say(p, "走进轿厢即可乘坐");
    }
    double lift(Carriage c) { return c.pose.pos().y + Layout.CABIN_FLOOR - set.floor(); }

    @Override Spot exit(Rider r) {
        if (lift(r.car) > ALIGHT) return null; int side = Math.cos(Math.toRadians(r.player.getYaw())) < 0 ? -1 : 1; double x = Math.max(wheel.x - 4, Math.min(wheel.x + 4, r.car.pose.pos().x));
        for (int s : new int[]{side, -side}) for (double out : new double[]{3.6, 4.4}) { double z = wheel.z + s * out, y = stage.stand(x, z, set.floor() - .2, set.floor() + .8); if (!Double.isNaN(y)) return new Spot(x, y, z, s > 0 ? 0 : 180); }
        return set.safe();
    }
    @Override Spot safe(double x, double z) { return set.safe(); }
    @Override String later() { return "转到底后下车"; }
    @Override void remove() { for (Body b : rims) b.remove(); hub.remove(); for (Carriage c : cabins) c.body.remove(); }
    @Override String status() { return "摩天轮：转动中 " + Arrays.stream(cabins).flatMap(c -> Arrays.stream(c.riders)).filter(Objects::nonNull).count() + " 人"; }
}
