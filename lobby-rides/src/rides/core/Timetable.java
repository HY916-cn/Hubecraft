package rides.core;

/** 列车时刻表：由时刻直接算出里程，各列车只差一个相位。时间单位为刻（1/20 秒）。 */
public final class Timetable {
    /** 停站状态：station 为当前或下一站；left 为停站剩余或到站还需的刻数。 */
    public record State(double s, boolean stopped, int station, double left) {}

    final Route route; final double[] stop, depart, run, speed, ramp; public final double period; final double dwell;

    /** stop 为各站停车里程（按行驶顺序），v 为巡航速度（格/秒），dwell 与 rampSec 单位为秒。 */
    public Timetable(Route route, double[] stop, double v, double dwell, double rampSec) {
        this.route = route; this.stop = stop; this.dwell = dwell * 20; int n = stop.length; depart = new double[n]; run = new double[n]; speed = new double[n]; ramp = new double[n];
        double t = 0;
        for (int i = 0; i < n; i++) {
            double d = distance(i), r = rampSec, u = v; if (d < u * r) { r = Math.sqrt(d * rampSec / v); u = d / r; }
            depart[i] = t + this.dwell; ramp[i] = r * 20; speed[i] = u / 20; run[i] = (d / u + r) * 20; t = depart[i] + run[i];
        }
        period = t;
    }

    double distance(int i) { double d = route.wrap(stop[(i + 1) % stop.length] - stop[i]); return d == 0 ? route.length : d; }

    /** 起停按余弦曲线变速，速度连续。 */
    static double travel(double t, double run, double v, double ramp) {
        if (t > run / 2) return v * (run - ramp) - travel(run - t, run, v, ramp);
        return t < ramp ? v * (t / 2 - ramp / (2 * Math.PI) * Math.sin(Math.PI * t / ramp)) : v * (t - ramp / 2);
    }

    /** 距离下一次停靠第 i 站还需的刻数，正停着则为 0。 */
    public double eta(double t, int i) { double d = (depart[i] - dwell - t) % period; if (d < 0) d += period; return d > period - dwell ? 0 : d; }

    public State at(double t) {
        t %= period; if (t < 0) t += period;
        int n = stop.length, i = 0; while (i < n - 1 && t >= depart[i] + run[i]) i++;
        if (t < depart[i]) return new State(route.wrap(stop[i]), true, i, depart[i] - t);
        return new State(route.wrap(stop[i] + travel(t - depart[i], run[i], speed[i], ramp[i])), false, (i + 1) % n, depart[i] + run[i] - t);
    }
}
