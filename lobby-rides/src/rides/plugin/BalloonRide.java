package rides.plugin;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.joml.Vector3d;
import org.joml.Vector3f;
import rides.core.*;
import rides.plugin.Carriage.Rider;
import rides.plugin.Settings.Spot;
import java.util.*;

/** 热气球：起点与终点各停一只，停着时篮门放下当踏板；有人登篮后倒计时，两只同时起飞，对飞互换。 */
final class BalloonRide extends Ride {
    static final int STEP = 4, EASE = 6;
    /** 着陆后多少刻下客、多少刻后可再次乘坐；起飞前多少刻关门。 */
    static final int LAND = 20, REST = 80, CLOSE = 40;
    enum Phase { REST, WAIT, COUNT, FLY }

    final Settings.Air set; final Carriage[] balls = new Carriage[2]; final Body[] flames = new Body[2], gates = new Body[2]; final Entity[] doors = new Entity[2];
    /** swapped 为真时一号球停在终点。until 为当前阶段结束的时刻。 */
    boolean swapped, burning; Phase phase = Phase.WAIT; int until;

    BalloonRide(Park park) {
        super(park); set = park.set.balloon();
        for (int b = 0; b < 2; b++) {
            Body.Model[] m = new Body.Model[9]; m[0] = new Body.Model(Layout.BASKET_PART, 0); for (int i = 0; i < 4; i++) { m[i + 1] = new Body.Model(Layout.gorePart(b, i), Math.PI * i / 8); m[i + 5] = new Body.Model(Layout.conePart(b, i), Math.PI * i / 8); }
            balls[b] = new Carriage(this, new Body(stage, EASE, Plain.balloon(Layout.GORES[b]), m), Layout.BASKET_SEATS); flames[b] = new Body(stage, 3, List.of(), new Body.Model(Layout.FLAME_PART, 0)); gates[b] = new Body(stage, 14, List.of(), new Body.Model(Layout.GATE_PART, 0));
        }
    }

    /** 第 b 只气球此刻的位置。 */
    Pose pose(int b, int now) { return set.path().at(phase == Phase.FLY ? 1 - (until - now) / (double) set.flight() : 0, b == 1 != swapped); }

    @Override void tick(int now) {
        Phase was = phase; boolean any = !balls[0].empty() || !balls[1].empty();
        switch (phase) {
            case REST -> { if (now >= until) phase = Phase.WAIT; }
            case WAIT -> { if (any) { phase = Phase.COUNT; until = now + set.countdown(); } }
            case COUNT -> { if (!any) phase = Phase.WAIT; else if (now >= until) { phase = Phase.FLY; until = now + set.flight(); } }
            case FLY -> { if (now >= until) { swapped = !swapped; phase = Phase.REST; until = now + REST; } }
        }
        if (now % STEP == 0 || balls[0].pose == null || was != phase) for (int b = 0; b < 2; b++) { balls[b].place(pose(b, now)); gate(b, until - now); }
        burn(now); boolean open = phase == Phase.WAIT || phase == Phase.COUNT && until - now > CLOSE;
        for (int b = 0; b < 2; b++) {
            Carriage c = balls[b]; if (phase == Phase.REST && until - now <= REST - LAND) for (Rider r : c.riders) if (r != null) park.leave(r, exit(r));
            if (open && now % 2 == 0) board(c, q -> q.y > -.7 && q.y < 2 && (Math.max(Math.abs(q.x), Math.abs(q.z)) < 1.7 || Math.abs(q.x) < Layout.GATE + .2 && q.z > 0 && q.z < 3));
            boolean near = open && stage.seen(c.pose.pos()); if (near && (doors[b] == null || !doors[b].isValid())) { shut(b); doors[b] = stage.touch(c.pose.pos(), 4, 2.2); park.touch.put(doors[b], c); } else if (!near) shut(b);
        }
        if (now % 20 == 0) speak(now);
    }
    /** 篮门：着陆后放下，起飞前合上。left 为当前阶段剩下的刻数。 */
    private void gate(int b, int left) {
        boolean still = phase == Phase.WAIT || phase == Phase.REST && left <= REST - EASE, on = still || phase == Phase.COUNT && left > CLOSE / 2, down = still || phase == Phase.COUNT && left > CLOSE; Pose p = balls[b].pose;
        balls[b].body.look(0, on ? Layout.BASKET_OPEN : Layout.BASKET_PART); if (on) gates[b].place(Layout.gate(p, gates[b].live() && down ? 1 : 0)); else gates[b].remove();
    }
    private void shut(int b) { if (doors[b] != null) { park.touch.remove(doors[b]); doors[b].remove(); doors[b] = null; } }

    /** 燃烧器：起飞时长燃，途中隔一会儿喷一次。 */
    private void burn(int now) {
        int t = now - until + set.flight(); boolean on = phase == Phase.FLY && (t < 160 || t % 180 < 36) || phase == Phase.COUNT && until - now < 60 && (until - now) % 20 > 10;
        for (int b = 0; b < 2; b++) { Vector3d at = balls[b].pose.world(0, Layout.FLAME_PART.y(), 0); if (on && !burning && stage.seen(at)) stage.sound(at, "minecraft:item.firecharge.use", .7, .5); flames[b].size(new Vector3f(on ? 1 : .01f)); if (now % STEP == 0 || on != burning) flames[b].place(balls[b].pose); }
        burning = on;
    }

    private void speak(int now) {
        int left = (int) Math.ceil((until - now) / 20.0);
        if (phase == Phase.COUNT && left < set.countdown() / 20 - 2) for (Carriage c : balls) for (Rider r : c.riders) if (r != null) park.say(r.player, left + " 秒后起飞");
        if (now % 40 == 0) for (Player p : stage.players()) if (park.ready(p)) for (Spot s : new Spot[]{set.start().safe(), set.finish().safe()}) if (Math.hypot(p.getX() - s.x(), p.getZ() - s.z()) < 9 && Math.abs(p.getY() - s.y()) < 3) park.say(p, phase == Phase.FLY ? "热气球 " + left + " 秒后到达" : "走进吊篮即可乘坐");
    }

    @Override Spot exit(Rider r) {
        if (phase == Phase.FLY || phase == Phase.REST && until - park.now > REST - LAND) return null; Pose c = r.car.pose;
        for (double out : new double[]{0, .9, 1.8}) for (double x : new double[]{side(r.seat), 0, 1, -1, 2, -2}) { Vector3d p = c.world(x, 0, 3.4 + out); double y = stage.stand(p.x, p.z, c.pos().y - .8, c.pos().y + 1); if (!Double.isNaN(y)) return new Spot(p.x, y, p.z, c.yaw(0)); }
        return safe(c.pos().x, c.pos().z);
    }
    /** 几人同时下来时左右错开。 */
    private static double side(int seat) { return (seat % 2 == 0 ? 1 : -1) * (seat / 2) * .9; }
    @Override Spot safe(double x, double z) { return nearest(x, z, set.start().safe(), set.finish().safe()); }
    @Override String later() { return "降落后下车"; }
    @Override void remove() { for (int b = 0; b < 2; b++) { shut(b); balls[b].body.remove(); flames[b].remove(); gates[b].remove(); } }
    @Override String status() { int n = (int) Arrays.stream(balls).flatMap(c -> Arrays.stream(c.riders)).filter(Objects::nonNull).count(); return "热气球：" + switch (phase) { case WAIT, REST -> "两端待客"; case COUNT -> "即将起飞"; case FLY -> "飞行中，" + (until - park.now) / 20 + " 秒后着陆"; } + " " + n + " 人"; }
}
