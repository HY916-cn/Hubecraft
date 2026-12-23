package lobby;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import java.nio.file.*;
import java.util.*;

/** 环线中心线导出与净空核算：每半格一个采样点，给出轨面高度、行进朝向、最近车站与可用净高。 */
final class Rail {
    /** 中心线两侧 w 格内，轨面以上第一个有碰撞的方块到轨面的距离，上限 12。 */
    static double room(G g, Spline r, int k, double w) {
        double top = Infra.deck(r.y[k]) + 1, best = 12; for (double o = -w; o <= w + .01; o += .25) { int x = (int) Math.floor(r.x[k] - r.dz[k] * o), z = (int) Math.floor(r.z[k] + r.dx[k] * o); for (int y = (int) Math.floor(top); y < top + best; y++) { var s = g.get(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); if (s.isEmpty() || y + s.max(net.minecraft.core.Direction.Axis.Y) <= top + .51) continue; best = Math.min(best, Math.max(0, y + s.min(net.minecraft.core.Direction.Axis.Y) - top)); break; } } return best;
    }
    /** 跨线桥与洞顶：在轨面以上 5 格内削去下缘，只要上面还有整块方块承载路面。 */
    static int open(G g) {
        Spline r = Plan.rail(); int n = 0; for (int k = 0; k < r.n; k++) { double top = Infra.deck(r.y[k]) + 1; for (double o = -2.4; o <= 2.41; o += .3) { int x = (int) Math.floor(r.x[k] - r.dz[k] * o), z = (int) Math.floor(r.z[k] + r.dx[k] * o); for (int y = (int) Math.floor(top + 2); y < top + 5; y++) if (!g.air(x, y, z) && g.get(x, y + 1, z).isSolidRender()) { g.set(x, y, z, G.AIR); n++; } } } return n;
    }
    static void export(G g, String file) throws Exception {
        Spline r = Plan.rail(); StringBuilder b = new StringBuilder("序号,里程,X,轨面Y,Z,行进朝向yaw,四格宽净高,最近车站,距车站\n"); double[] a = new double[r.n]; for (int k = 0; k < r.n; k++) { a[k] = room(g, r, k, 2); double yaw = Math.toDegrees(Math.atan2(-r.dx[k], r.dz[k])); Plan.Station n = null; double d = 1e9; for (Plan.Station s : Plan.STATIONS) { double q = Math.hypot(s.x() - r.x[k], s.z() - r.z[k]); if (q < d) { d = q; n = s; } } b.append(String.format(Locale.ROOT, "%d,%.1f,%.2f,%.1f,%.2f,%.1f,%.1f,%s,%.1f%n", k, r.s[k], r.x[k], Infra.deck(r.y[k]) + 1, r.z[k], yaw, a[k], n.name(), d)); } if (!file.isEmpty()) Files.writeString(Path.of(file), "\uFEFF" + b);
        for (double w : new double[]{1.5, 2}) { StringBuilder l = new StringBuilder(); double all = 12; for (int k = 0; k < r.n; k++) { double v = room(g, r, k, w); all = Math.min(all, v); if (v >= 5) continue; int m = k; double lo = v; int q = k; for (; q < r.n; q++) { double u = room(g, r, q, w); if (u >= 5) break; if (u < lo) { lo = u; m = q; } } l.append(String.format(" (%d,%d) %.1f格/长%d", (int) r.x[m], (int) r.z[m], lo, (q - k + 1) / 2)); k = q; } System.err.printf("  轨道净空（宽 %.0f 格）最低 %.1f 格；不足 5 格处：%s%n", w * 2, all, l.length() == 0 ? "无" : l); }
    }
}
