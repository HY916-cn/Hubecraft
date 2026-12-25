package lobby;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.*;
import rides.core.Ground;
import java.io.PrintStream;
import java.lang.Math;
import java.util.*;

/** 一版地图的方块网格：碰撞箱、可见外形与方块状态文本，供核对工具当作服务器世界使用。 */
public final class RideGrid implements Ground {
    final G g; private final List<double[]>[] hard, seen;

    @SuppressWarnings("unchecked") RideGrid(G g) { this.g = g; hard = new List[G.STATES.length]; seen = new List[G.STATES.length]; }
    public static void boot() { net.minecraft.SharedConstants.tryDetectVersion(); PrintStream o = System.out, e = System.err; net.minecraft.server.Bootstrap.bootStrap(); System.setOut(o); System.setErr(e); }
    public static RideGrid load(String bin) throws Exception { return new RideGrid(RideShot.load(bin)); }
    public char[] raw() { return g.v; }
    public char[] copy() { return g.v.clone(); }
    /** 与 old 不同的格数。 */
    public int changed(char[] old) { int n = 0; for (int i = 0; i < old.length; i++) if (old[i] != g.v[i]) n++; return n; }

    static boolean in(int x, int y, int z) { return x >= G.X0 && x < G.X0 + G.SX && z >= G.Z0 && z < G.Z0 + G.SZ && y >= G.Y0 && y < G.Y0 + G.SY; }
    public String get(int x, int y, int z) { return BlockStateParser.serialize(g.get(x, y, z)); }
    public void set(int x, int y, int z, String s) { g.set(x, y, z, s.replace("minecraft:", "")); }
    @Override public List<double[]> boxes(int x, int y, int z) { return at(hard, x, y, z, true); }
    @Override public double sight(int x, int y, int z) { return at(seen, x, y, z, false).stream().mapToDouble(b -> b[4]).max().orElse(Double.NaN); }
    private List<double[]> at(List<double[]>[] cache, int x, int y, int z, boolean solid) { List<double[]> o = new ArrayList<>(); for (double[] b : shape(cache, x, y, z, solid)) o.add(new double[]{x + b[0], y + b[1], z + b[2], x + b[3], y + b[4], z + b[5]}); return o; }
    private List<double[]> shape(List<double[]>[] cache, int x, int y, int z, boolean solid) {
        if (!in(x, y, z)) return List.of(); int id = g.v[G.idx(x, y, z)]; if (id == 0) return List.of(); if (cache[id] != null) return cache[id];
        BlockState s = G.STATES[id]; VoxelShape v = solid ? s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) : s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); List<double[]> l = new ArrayList<>(); for (AABB a : v.toAabbs()) l.add(new double[]{a.minX, a.minY, a.minZ, a.maxX, a.maxY, a.maxZ}); return cache[id] = l;
    }
    /** 这一点落在哪个看得见的方块里，没有则为 null。 */
    public String hit(double x, double y, double z) {
        int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, e = 1e-3;
        for (double[] q : shape(seen, a, b, c, false)) if (u > q[0] + e && u < q[3] - e && v > q[1] + e && v < q[4] - e && w > q[2] + e && w < q[5] - e) return a + "," + b + "," + c + " " + brief(g.get(a, b, c)); return null;
    }
    private static String brief(BlockState s) { String n = G.name(s); return n.equals("snow") ? BlockStateParser.serialize(s).replace("minecraft:", "") : n; }
    /** 与这个范围重叠的可见方块，没有则为 null。 */
    public String overlap(double x0, double y0, double z0, double x1, double y1, double z1) {
        for (int y = (int) Math.floor(y0) - 1; y <= y1; y++) for (int x = (int) Math.floor(x0); x <= x1; x++) for (int z = (int) Math.floor(z0); z <= z1; z++) for (double[] b : at(seen, x, y, z, false)) if (b[0] < x1 - 1e-3 && b[3] > x0 + 1e-3 && b[1] < y1 - 1e-3 && b[4] > y0 + 1e-3 && b[2] < z1 - 1e-3 && b[5] > z0 + 1e-3) return x + "," + y + "," + z + " " + brief(g.get(x, y, z)); return null;
    }

    /** 模型表面的取样点，坐标以实体位置为原点、未随载具转动，间隔约 step 格。 */
    public static List<Vector3f> hull(String model, Vector3f scale, double step) {
        Matrix4f m = new Matrix4f().scale(scale).rotateY((float) Math.PI).translate(-.5f, -.5f, -.5f); Map<Long, Vector3f> o = new LinkedHashMap<>();
        for (RideView.Face f : RideView.model(model)) {
            Vector3f[] v = new Vector3f[4]; for (int i = 0; i < 4; i++) v[i] = m.transformPosition(new Vector3f(f.v()[i])); int a = (int) Math.ceil(v[0].distance(v[3]) / step), b = (int) Math.ceil(v[0].distance(v[1]) / step);
            for (int i = 0; i <= a; i++) for (int j = 0; j <= b; j++) { double s = i / (double) Math.max(1, a), t = j / (double) Math.max(1, b); if (f.px()[Math.min(f.h() - 1, (int) (t * f.h())) * f.w() + Math.min(f.w() - 1, (int) (s * f.w()))] >>> 24 < 26) continue; Vector3f p = new Vector3f(v[0]).add(new Vector3f(v[3]).sub(v[0]).mul((float) s)).add(new Vector3f(v[1]).sub(v[0]).mul((float) t)); long k = Math.round(p.x / step * 2) * 73856093L ^ Math.round(p.y / step * 2) * 19349663L ^ Math.round(p.z / step * 2) * 83492791L; o.putIfAbsent(k, p); }
        }
        return List.copyOf(o.values());
    }
}
