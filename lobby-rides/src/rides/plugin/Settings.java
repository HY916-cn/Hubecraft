package rides.plugin;

import org.bukkit.configuration.ConfigurationSection;
import rides.core.*;
import java.util.*;

/** config.yml 的内容。 */
public record Settings(String world, Train train, Rotor wheel, Air balloon) {
    /** 送回玩家的位置：x、y、z、朝向。 */
    public record Spot(double x, double y, double z, float yaw) {}
    /** side 为站台所在的一侧：1 在左，-1 在右，0 为两侧。 */
    public record Station(String name, double stop, int side, Spot safe) {}
    public record Train(int count, double speed, double dwell, double ramp, List<Station> stations) {
        public Timetable table(Route r) { return new Timetable(r, stations.stream().mapToDouble(Station::stop).toArray(), speed, dwell, ramp); }
    }
    public record Rotor(Wheel wheel, double floor, Spot safe) {}
    public record Port(float opening, Spot safe) {}
    public record Air(int flight, int countdown, Port start, Port finish, Flight path) {}

    public static Settings load(ConfigurationSection c) {
        ConfigurationSection t = part(c, "train"), w = part(c, "wheel"), b = part(c, "balloon"); List<Station> l = new ArrayList<>();
        for (Map<?, ?> m : t.getMapList("stations")) l.add(new Station(String.valueOf(m.get("name")), number(m.get("stop"), "train.stations.stop"), side(m.get("side")), spot((List<?>) m.get("safe"), "train.stations.safe")));
        require(l.size() >= 2, "train.stations 至少要有两站"); for (int i = 1; i < l.size(); i++) require(l.get(i).stop > l.get(i - 1).stop, "train.stations 的 stop 必须按行驶顺序递增");
        Train train = new Train(t.getInt("count"), t.getDouble("speed"), t.getDouble("dwell"), t.getDouble("ramp"), List.copyOf(l)); require(train.count >= 1 && train.count <= l.size(), "train.count 应在 1 与车站数之间"); require(train.speed > 0 && train.speed <= 12 && train.dwell >= 5 && train.ramp >= 2, "train 的 speed、dwell 或 ramp 超出范围");
        double[] q = numbers(w.getList("center"), 3, "wheel.center"); require(w.getDouble("period") >= 60 && w.getDouble("radius") > 0, "wheel 的 period 或 radius 超出范围");
        List<?> r = b.getList("route"); require(r != null && r.size() >= 2, "balloon.route 至少要有两点"); double[][] via = new double[r.size()][]; for (int i = 0; i < via.length; i++) via[i] = numbers((List<?>) r.get(i), 3, "balloon.route");
        Port s = port(b, "start"), f = port(b, "finish"); require(b.getInt("flight") >= 60 && b.getInt("countdown") >= 3, "balloon 的 flight 或 countdown 过短");
        String world = c.getString("world"); require(world != null, "缺少 world");
        return new Settings(world, train, new Rotor(new Wheel(q[0], q[1], q[2], w.getDouble("radius"), w.getDouble("period")), w.getDouble("floor"), spot(w.getList("safe"), "wheel.safe")), new Air(b.getInt("flight") * 20, b.getInt("countdown") * 20, s, f, new Flight(via, s.opening, f.opening, b.getDouble("side"))));
    }
    static ConfigurationSection part(ConfigurationSection c, String k) { ConfigurationSection s = c.getConfigurationSection(k); require(s != null, "缺少 " + k); return s; }
    static Port port(ConfigurationSection b, String k) { ConfigurationSection s = part(b, k); return new Port((float) s.getDouble("opening"), spot(s.getList("safe"), "balloon." + k + ".safe")); }
    static Spot spot(List<?> l, String k) { double[] v = numbers(l, 4, k); return new Spot(v[0], v[1], v[2], (float) v[3]); }
    static double[] numbers(List<?> l, int n, String k) { require(l != null && l.size() == n, k + " 应为 " + n + " 个数"); double[] o = new double[n]; for (int i = 0; i < n; i++) o[i] = number(l.get(i), k); return o; }
    static int side(Object v) { return switch (String.valueOf(v)) { case "左" -> 1; case "右" -> -1; case "两侧" -> 0; default -> throw new IllegalArgumentException("config.yml：train.stations.side 应为 左、右 或 两侧"); }; }
    static double number(Object v, String k) { require(v instanceof Number, k + " 应为数字"); return ((Number) v).doubleValue(); }
    static void require(boolean ok, String m) { if (!ok) throw new IllegalArgumentException("config.yml：" + m); }
}
