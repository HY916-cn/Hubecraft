package rides.plugin;

import org.bukkit.entity.Player;
import rides.core.*;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 摩天轮：一直匀速转动，座舱经过台座时开门，走上踏板即可入座。 */
final class WheelRide extends Ride {
    static final int STEP = 5, EASE = 7;
    /** 座舱地板高出台座多少格以内可以上车、可以下车。 */
    static final double BOARD = 1.05, ALIGHT = 1.35;

    final Settings.Rotor set; final Wheel wheel; final Body[] rims = new Body[3]; final Body hub, crest; final Carriage[] cabins = new Carriage[Wheel.CABINS]; final Body[] lids = new Body[Wheel.CABINS], doors = new Body[Wheel.CABINS];

    WheelRide(Park park) {
        super(park); set = park.set.wheel(); wheel = set.wheel(); hub = new Body(stage, EASE, List.of(), new Body.Model(Layout.HUB_PART, 0)); crest = new Body(stage, EASE, List.of(), new Body.Model(Layout.CREST_PART, 0));
        for (int k = 0; k < rims.length; k++) rims[k] = new Body(stage, EASE, k == 0 ? Plain.wheel() : List.of(), new Body.Model(Layout.RIM_PART, 0));
        for (int i = 0; i < cabins.length; i++) {
            cabins[i] = new Carriage(this, new Body(stage, EASE, Plain.cabin(Layout.cabinColor(i)), new Body.Model(Layout.cabinPart(i, false), 0)), Layout.CABIN);
            lids[i] = new Body(stage, EASE, List.of(), new Body.Model(Layout.lidPart(i), 0)); doors[i] = new Body(stage, EASE, List.of(), new Body.Model(Layout.doorPart(i), 0));
        }
    }

    @Override void tick(int now) {
        if (now % STEP == 0 || cabins[0].pose == null) { for (int k = 0; k < rims.length; k++) rims[k].place(wheel.rim(now, k)); hub.place(wheel.rim(now, 0)); crest.place(wheel.hub()); for (int i = 0; i < cabins.length; i++) { cabins[i].place(wheel.cabin(now, i)); door(now, i); } }
        if (now % 2 == 0) for (Carriage c : cabins) {
            if (now % 40 == 0 && lift(c) < ALIGHT) for (Rider r : c.riders) if (r != null) park.say(r.player, Park.press("")); // 转回台座时再提示一次
            if (lift(c) > BOARD) continue; for (Rider r : c.riders) if (r != null && r.leave) park.leave(r, exit(r));
            board(c, q -> Math.abs(q.x) < 1.15 && q.z > -2.2 && q.z < 1.3 && q.y > Layout.CABIN_FLOOR - BOARD - .1 && q.y < Layout.CABIN_FLOOR + 1);
        }
        if (now % 40 == 0) for (Player p : stage.players()) if (Math.abs(p.getX() - wheel.x) < 8 && Math.abs(p.getZ() - wheel.z) < 9 && p.getY() > set.floor() - .5 && p.getY() < set.floor() + 2 && park.ready(p)) park.say(p, "走进座舱即可乘坐");
    }
    /**
     * 开关门。客户端看到的位置总比这里晚 EASE 刻，所以新生成的大窗与门先放在那时的位置，再和座舱一起移过来；
     * 合拢后也要等客户端转到位，才换回关着门的座舱。
     */
    private void door(int now, int i) {
        boolean on = wheel.open(now, i) > 0 || wheel.open(now - 2 * STEP, i) > 0; cabins[i].body.look(0, Layout.cabinPart(i, on)); if (!on) { lids[i].remove(); doors[i].remove(); return; }
        if (!lids[i].live()) swing(now - EASE, i); swing(now, i);
    }
    private void swing(int t, int i) { Pose p = wheel.cabin(t, i); double k = wheel.open(t, i); lids[i].place(Layout.lid(p, k)); doors[i].place(Layout.door(p, k)); }
    double lift(Carriage c) { return c.pose.pos().y + Layout.CABIN_FLOOR - set.floor(); }

    @Override Spot exit(Rider r) {
        if (lift(r.car) > ALIGHT) return null; double x = Math.max(wheel.x - 4, Math.min(wheel.x + 4, r.car.pose.pos().x));
        for (int s : new int[]{-1, 1}) for (double out : new double[]{3.6, 4.4}) { double z = wheel.z + s * out, y = stage.stand(x, z, set.floor() - .2, set.floor() + .8); if (!Double.isNaN(y)) return new Spot(x, y, z, s > 0 ? 0 : 180); }
        return set.safe();
    }
    @Override Spot safe(double x, double z) { return set.safe(); }
    @Override String later() { return "转到底后下车"; }
    @Override void remove() { for (Body b : rims) b.remove(); hub.remove(); crest.remove(); for (int i = 0; i < cabins.length; i++) { cabins[i].body.remove(); lids[i].remove(); doors[i].remove(); } }
    @Override String status() { return "摩天轮：转动中 " + Arrays.stream(cabins).flatMap(c -> Arrays.stream(c.riders)).filter(Objects::nonNull).count() + " 人"; }
}
