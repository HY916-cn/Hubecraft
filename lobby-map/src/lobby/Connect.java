package lobby;

import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.util.RandomSource;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.IntStream;

/** 用原版 updateShape 逻辑计算楼梯转角、栅栏、墙、玻璃板等连接状态。 */
final class Connect {
    static Method upd; static { try { for (Method m : net.minecraft.world.level.block.state.BlockBehaviour.class.getDeclaredMethods()) if (m.getName().equals("updateShape") && m.getParameterCount() == 8) { upd = m; m.setAccessible(true); } } catch (Exception e) { throw new RuntimeException(e); } }
    static LevelReader level(G g) {
        return (LevelReader) Proxy.newProxyInstance(Connect.class.getClassLoader(), new Class<?>[]{LevelReader.class}, (p, m, a) -> {
            switch (m.getName()) {
                case "getBlockState" -> { BlockPos b = (BlockPos) a[0]; return g.get(b.getX(), b.getY(), b.getZ()); }
                case "getFluidState" -> { BlockPos b = (BlockPos) a[0]; return g.get(b.getX(), b.getY(), b.getZ()).getFluidState(); }
                case "getBlockEntity" -> { return null; } case "getHeight" -> { return a == null || a.length == 0 ? 384 : 319; } case "getMinY" -> { return -64; } case "isClientSide" -> { return false; } case "hasChunk", "hasChunkAt" -> { return true; }
                case "hashCode" -> { return 1; } case "equals" -> { return p == a[0]; } case "toString" -> { return "grid"; }
            }
            if (m.isDefault()) return InvocationHandler.invokeDefault(p, m, a); throw new UnsupportedOperationException(m.toString());
        });
    }
    static ScheduledTickAccess ticks() { return (ScheduledTickAccess) Proxy.newProxyInstance(Connect.class.getClassLoader(), new Class<?>[]{ScheduledTickAccess.class}, (p, m, a) -> null); }

    static boolean wants(Block b) { return b instanceof StairBlock || b instanceof CrossCollisionBlock || b instanceof WallBlock; }
    /** 重新计算范围内的连接状态。 */
    static void run(G g) {
        boolean[] w = new boolean[G.STATES.length]; for (int i = 0; i < w.length; i++) w[i] = wants(G.STATES[i].getBlock());
        LevelReader lv = level(g); ScheduledTickAccess tk = ticks(); RandomSource rs = RandomSource.create(1); Direction[] hd = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP}; int L = G.SX * G.SZ;
        for (int pass = 0; pass < 2; pass++) { final int ps = pass; IntStream.range(0, G.SY).parallel().forEach(yi -> { for (int c = 0; c < L; c++) { int i = yi * L + c; if (!w[g.v[i]]) continue; BlockState s = G.STATES[g.v[i]]; if (ps == 1 && !(s.getBlock() instanceof WallBlock)) continue; int x = c % G.SX + G.X0, z = c / G.SX + G.Z0, y = yi + G.Y0; BlockPos p = new BlockPos(x, y, z); try { for (Direction d : hd) { BlockPos q = p.relative(d); BlockState r = (BlockState) upd.invoke(s.getBlock(), s, lv, tk, p, d, q, g.get(q.getX(), q.getY(), q.getZ()), rs); if (!r.isAir()) s = r; } } catch (Exception e) { throw new RuntimeException(e.getCause() == null ? e : e.getCause()); } g.v[i] = (char) G.id(s); } }); }
    }
}
