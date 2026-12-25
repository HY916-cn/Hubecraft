package rides.plugin;

import lobby.RideGrid;
import net.kyori.adventure.text.*;
import org.bukkit.GameMode;
import org.bukkit.entity.*;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import java.lang.reflect.*;
import java.util.*;

/** 用地图网格代替服务器世界：实体与玩家只记状态，载具逻辑用的是插件里的真实代码。 */
final class Sim implements Stage {
    final RideGrid grid; final List<Man> men = new ArrayList<>(); final Set<Thing> live = new LinkedHashSet<>(); boolean bare; int peak, moves, morphs; final Map<String, Integer> sounds = new TreeMap<>();
    Sim(RideGrid grid) { this.grid = grid; }

    /** 展示实体、座位或可右键范围。 */
    final class Thing implements InvocationHandler {
        String look; final Entity proxy = (Entity) Proxy.newProxyInstance(Sim.class.getClassLoader(), new Class<?>[]{Entity.class}, this); final UUID id = UUID.randomUUID(); Vector3d at; Transformation shape; Man rider;
        Thing(String look, Vector3d at, Transformation shape) { this.look = look; this.at = new Vector3d(at); this.shape = shape; live.add(this); peak = Math.max(peak, live.size()); }
        void drop() { live.remove(this); if (rider != null) { Man m = rider; rider = null; m.seat = null; if (m.park != null) m.park.lost(m.proxy); } }
        @Override public Object invoke(Object p, Method m, Object[] a) {
            return switch (m.getName()) {
                case "isValid" -> live.contains(this); case "remove" -> { drop(); yield null; } case "getUniqueId" -> id; case "hashCode" -> id.hashCode(); case "equals" -> a[0] == p; case "toString" -> look;
                case "addPassenger" -> { Man r = men.stream().filter(x -> x.proxy == a[0]).findFirst().orElseThrow(); if (r.seat != null || rider != null) yield false; rider = r; r.seat = this; r.follow(); yield true; }
                default -> throw new UnsupportedOperationException("实体方法 " + m);
            };
        }
    }
    static Thing thing(Entity e) { return (Thing) Proxy.getInvocationHandler(e); }

    /** 玩家：能走路、会掉落、可骑乘。 */
    final class Man implements InvocationHandler {
        final String name; final UUID id = UUID.randomUUID(); final Player proxy = (Player) Proxy.newProxyInstance(Sim.class.getClassLoader(), new Class<?>[]{Player.class}, this); Park park; double x, y, z; float yaw; Thing seat; boolean sneak, dead, online = true, marked; String said = ""; int sent;
        Man(String name, Settings.Spot s) { this.name = name; put(s); men.add(this); }
        void put(Settings.Spot s) { x = s.x(); y = s.y(); z = s.z(); yaw = s.yaw(); }
        void follow() { x = seat.at.x; y = seat.at.y - .6; z = seat.at.z; }
        /** 朝目标走一刻，遇半格以内的高差直接上，走出边沿就下落。 */
        void walk(double tx, double tz) {
            if (seat != null) return; double d = Math.hypot(tx - x, tz - z), k = Math.min(1, .2 / Math.max(d, 1e-9)), nx = x + (tx - x) * k, nz = z + (tz - z) * k, g = stand(nx, nz, y - .01, y + 1.05);
            if (d > 1e-6) yaw = (float) Math.toDegrees(Math.atan2(-(tx - x), tz - z)); if (!Double.isNaN(g)) { x = nx; z = nz; y = g; } else if (fits(nx, y, nz)) { x = nx; z = nz; double f = stand(x, z, y - .4, y); y = Double.isNaN(f) ? y - .4 : f; }
        }
        boolean solid() { return !Double.isNaN(stand(x, z, y - .02, y + .02)); }
        @Override public Object invoke(Object p, Method m, Object[] a) {
            return switch (m.getName()) {
                case "getUniqueId" -> id; case "getName", "toString" -> name; case "hashCode" -> id.hashCode(); case "equals" -> a[0] == p; case "getX" -> x; case "getY" -> y; case "getZ" -> z; case "getYaw" -> yaw;
                case "isSneaking" -> sneak; case "isFlying" -> false; case "isInsideVehicle" -> seat != null; case "isDead" -> dead; case "isOnline" -> online; case "getGameMode" -> GameMode.ADVENTURE;
                case "setRotation" -> { yaw = (Float) a[0]; yield null; } case "leaveVehicle" -> { if (seat == null) yield false; seat.rider = null; seat = null; yield true; }
                case "sendActionBar" -> { said = text((Component) a[0]); yield null; } default -> throw new UnsupportedOperationException("玩家方法 " + m);
            };
        }
    }
    static String text(Component c) { StringBuilder b = new StringBuilder(c instanceof TextComponent t ? t.content() : c instanceof KeybindComponent k ? "[" + k.keybind() + "]" : "?"); c.children().forEach(o -> b.append(text(o))); return b.toString(); }
    Man man(Player p) { return (Man) Proxy.getInvocationHandler(p); }

    // ---------- Stage ----------
    @Override public List<Player> players() { return men.stream().filter(m -> m.online).map(m -> m.proxy).toList(); }
    @Override public boolean seen(Vector3d at) { for (Man m : men) if (m.online && Math.hypot(m.x - at.x, m.z - at.z) < 256) return true; return false; }
    @Override public boolean plain() { return bare; }
    @Override public Entity display(String look, Vector3d at, Transformation t, int steps, double width, double height) { return new Thing(look, at, t).proxy; }
    @Override public Entity chair(Vector3d at, int steps) { return new Thing("座位", at, null).proxy; }
    @Override public Entity touch(Vector3d at, double w, double h) { return new Thing("右键范围", at, null).proxy; }
    @Override public void move(Entity e, Vector3d at) { Thing t = thing(e); if (t.at.distance(at) > 1e-6) moves++; t.at = new Vector3d(at); if (t.rider != null) t.rider.follow(); }
    @Override public void morph(Entity e, Transformation t) { morphs++; thing(e).shape = t; }
    @Override public void look(Entity e, String model) { thing(e).look = "model:" + model; }
    @Override public void send(Player p, Settings.Spot to) { Man m = man(p); if (m.seat != null) throw new IllegalStateException(m.name + " 还骑在座位上就被传送"); m.put(to); m.sent++; }
    @Override public void mark(Player p, boolean on) { man(p).marked = on; }
    @Override public void sound(Vector3d at, String key, double v, double pitch) { sounds.merge(key, 1, Integer::sum); }
    @Override public List<double[]> boxes(int x, int y, int z) { return grid.boxes(x, y, z); }
    @Override public double sight(int x, int y, int z) { return grid.sight(x, y, z); }
}
