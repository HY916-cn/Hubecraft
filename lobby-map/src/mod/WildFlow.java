package mod;

import lobby.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.*;

/** 水流收口：按原版流体规则把范围内的水推演到平衡并写回，使跌水在存档里不再变化；会漫上陆地的缺口先用苔石补岸。 */
final class WildFlow {
    static final Direction[] H = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    final G g; final int x0, z0, x1, z1; final ArrayDeque<Long> q = new ArrayDeque<>(); final Set<Long> in = new HashSet<>(); final Map<Long, BlockState> old = new LinkedHashMap<>();
    WildFlow(G g, int x0, int z0, int x1, int z1) { this.g = g; this.x0 = x0; this.z0 = z0; this.x1 = x1; this.z1 = z1; }

    /** 推演并写回；返回补岸的格数。 */
    static int settle(G g, Terrain t, int x0, int z0, int x1, int z1) {
        for (int it = 0, n = 0; ; it++) {
            WildFlow f = new WildFlow(g, x0, z0, x1, z1); f.run(); List<int[]> gap = new ArrayList<>();
            for (var e : f.old.entrySet()) { int[] c = G.unpack(e.getKey()); if (land(g, t, c[0], c[2]) && e.getValue().getFluidState().isEmpty() && !g.get(c[0], c[1], c[2]).getFluidState().isEmpty()) for (int[] d : WildKit.D4) if (!land(g, t, c[0] + d[0], c[2] + d[1]) && !g.get(c[0] + d[0], c[1], c[2] + d[1]).getFluidState().isEmpty()) { gap.add(c); break; } }
            if (gap.isEmpty() || it == 11) return n; for (var e : f.old.entrySet()) { int[] c = G.unpack(e.getKey()); g.set(c[0], c[1], c[2], e.getValue()); }
            for (int[] c : gap) { n++; for (int y = c[1]; y >= G.Y0 && (y == c[1] || !solid(g.get(c[0], y, c[2]))); y--) g.set(c[0], y, c[2], Mix.of(y == c[1] ? "~moss_block*3|mossy_cobblestone*2|stone" : "~stone*2|andesite|mossy_cobblestone").at(c[0], y, c[2])); BlockState up = g.get(c[0], c[1] + 1, c[2]); if (up.getBlock() instanceof DoublePlantBlock) g.set(c[0], c[1] + 1, c[2], G.AIR); if ((g.occ(c[0], c[2]) & (G.BRIDGE | G.ROAD)) == 0) g.h[G.col(c[0], c[2])] = Math.max(c[1], g.h(c[0], c[2])); }
        }
    }
    static boolean land(G g, Terrain t, int x, int z) { return G.in(x, z) && t.water[G.col(x, z)] == 0 && (g.occ(x, z) & G.WATER) == 0 && t.coast[G.col(x, z)] > 0; }

    // ---------- 原版规则：扩散、下落与源头合并 ----------
    static VoxelShape shape(BlockState s) { return s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); }
    static boolean solid(BlockState s) { return shape(s) == Shapes.block() || s.isSolidRender(); }
    static boolean pass(BlockState a, BlockState b, Direction d) { VoxelShape u = shape(a), v = shape(b); return v != Shapes.block() && u != Shapes.block() && (u.isEmpty() && v.isEmpty() || !Shapes.mergedFaceOccludes(u, v, d)); }
    static boolean water(FluidState f) { return f.is(Fluids.WATER) || f.is(Fluids.FLOWING_WATER); }
    static boolean source(FluidState f) { return water(f) && f.isSource(); }
    /** 能否被水占据：含水方块只接受源头。 */
    static boolean open(BlockState s) { if (s.getBlock() instanceof LiquidBlockContainer || s.isAir()) return true; String n = G.name(s); return !n.endsWith("sign") && !n.endsWith("door") && !n.equals("ladder") && !n.equals("sugar_cane") && (shape(s).isEmpty() || s.canBeReplaced() || n.endsWith("_carpet") || n.equals("lily_pad")); }
    static boolean holds(BlockState s, FluidState f) { return s.getBlock() instanceof LiquidBlockContainer ? source(f) && s.getFluidState().isEmpty() : open(s); }
    BlockState at(int x, int y, int z) { return G.in(x, y, z) ? g.get(x, y, z) : Blocks.STONE.defaultBlockState(); }
    void wake(int x, int y, int z) { if (x < x0 || x > x1 || z < z0 || z > z1 || !G.in(x, y, z) || g.get(x, y, z).getFluidState().isEmpty()) return; long k = G.pack(x, y, z); if (in.add(k)) q.add(k); }
    void put(int x, int y, int z, BlockState s) { old.putIfAbsent(G.pack(x, y, z), g.get(x, y, z)); g.set(x, y, z, s); wake(x, y, z); for (Direction d : Direction.values()) wake(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()); }
    /** 该格按四邻与上方应有的水。 */
    FluidState next(int x, int y, int z, BlockState s) {
        int max = 0, n = 0; for (Direction d : H) { BlockState o = at(x + d.getStepX(), y, z + d.getStepZ()); FluidState f = o.getFluidState(); if (water(f) && pass(s, o, d)) { if (f.isSource()) n++; max = Math.max(max, f.getAmount()); } }
        if (n >= 2) { BlockState u = at(x, y - 1, z); if (solid(u) || source(u.getFluidState())) return Fluids.WATER.getSource(false); }
        BlockState a = at(x, y + 1, z); return water(a.getFluidState()) && pass(s, a, Direction.UP) ? Fluids.WATER.getFlowing(8, true) : max <= 1 ? Fluids.EMPTY.defaultFluidState() : Fluids.WATER.getFlowing(max - 1, false);
    }
    boolean may(BlockState a, Direction d, BlockState b) { return !source(b.getFluidState()) && open(b) && pass(a, b, d); }
    boolean hole(int x, int y, int z, BlockState s) { BlockState u = at(x, y - 1, z); return pass(s, u, Direction.DOWN) && (water(u.getFluidState()) || open(u) && !(u.getBlock() instanceof LiquidBlockContainer)); }
    int slope(int x, int y, int z, int n, Direction from, BlockState s) { int best = 1000; for (Direction d : H) { int a = x + d.getStepX(), b = z + d.getStepZ(); BlockState o = at(a, y, b); if (d == from || !may(s, d, o)) continue; if (hole(a, y, b, o)) return n; if (n < 4) best = Math.min(best, slope(a, y, b, n + 1, d.getOpposite(), o)); } return best; }
    void fill(int x, int y, int z, FluidState f) { BlockState s = at(x, y, z); if (!holds(s, f) || f.isEmpty() || !s.getFluidState().isEmpty()) return; put(x, y, z, s.getBlock() instanceof LiquidBlockContainer ? G.with(s, "waterlogged", "true") : f.createLegacyBlock()); }
    void sides(int x, int y, int z, FluidState f, BlockState s) {
        if (f.getAmount() <= 1) return; int best = 1000; Map<Direction, FluidState> m = new EnumMap<>(Direction.class);
        for (Direction d : H) { int a = x + d.getStepX(), b = z + d.getStepZ(); BlockState o = at(a, y, b); if (!may(s, d, o)) continue; FluidState n = next(a, y, b, o); if (!holds(o, n)) continue; int e = hole(a, y, b, o) ? 0 : slope(a, y, b, 1, d.getOpposite(), o); if (e < best) m.clear(); if (e <= best) { m.put(d, n); best = e; } }
        m.forEach((d, n) -> fill(x + d.getStepX(), y, z + d.getStepZ(), n));
    }
    void run() {
        boolean[] wet = new boolean[G.STATES.length]; for (int i = 0; i < wet.length; i++) wet[i] = !G.STATES[i].getFluidState().isEmpty(); for (int y = G.Y0; y <= G.Y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) if (wet[g.v[G.idx(x, y, z)]]) wake(x, y, z);
        for (int st = 0; !q.isEmpty() && st < 4000000; st++) {
            long k = q.poll(); in.remove(k); int[] c = G.unpack(k); int x = c[0], y = c[1], z = c[2]; BlockState s = g.get(x, y, z); FluidState f = s.getFluidState(); if (!water(f)) continue;
            if (!f.isSource()) { FluidState n = next(x, y, z, s); if (!n.equals(f)) { put(x, y, z, n.isEmpty() ? G.AIR : n.createLegacyBlock()); if (n.isEmpty()) continue; f = n; s = g.get(x, y, z); } }
            BlockState u = at(x, y - 1, z); if (u.getFluidState().isEmpty() && may(s, Direction.DOWN, u)) { FluidState n = next(x, y - 1, z, u); if (holds(u, n)) { fill(x, y - 1, z, n); int m = 0; for (Direction d : H) if (source(at(x + d.getStepX(), y, z + d.getStepZ()).getFluidState())) m++; if (m >= 3) sides(x, y, z, f, s); continue; } }
            if (f.isSource() || !hole(x, y, z, s)) sides(x, y, z, f, s);
        }
    }
}
