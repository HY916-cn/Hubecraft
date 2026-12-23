package lobby;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** 稳定性：用原版规则逐格检查支撑与连接，自动修正可推断的情况，其余列出坐标。 */
final class Stable {
    /** 以方块网格充当只读世界。 */
    static LevelAccessor view(G g) {
        RandomSource rnd = RandomSource.create(1); InvocationHandler h = (p, m, a) -> { switch (m.getName()) {
            case "getBlockState": { BlockPos q = (BlockPos) a[0]; return g.get(q.getX(), q.getY(), q.getZ()); } case "getFluidState": { BlockPos q = (BlockPos) a[0]; return g.get(q.getX(), q.getY(), q.getZ()).getFluidState(); }
            case "getMinY": return -64; case "getHeight": return a == null ? 384 : 320; case "isClientSide": return false; case "getRandom": return rnd; case "getMaxLocalRawBrightness", "getRawBrightness": return 15; case "scheduleTick": return null; case "hashCode": return 1; case "equals": return p == a[0]; case "toString": return "grid"; }
            if (m.isDefault()) return InvocationHandler.invokeDefault(p, m, a); Class<?> r = m.getReturnType(); if (r == net.minecraft.world.ticks.LevelTickAccess.class) return TICKS; return r == boolean.class ? (Object) false : r == int.class ? (Object) 0 : r == float.class ? (Object) 0f : r == long.class ? (Object) 0L : r == Optional.class ? Optional.empty() : null; };
        return (LevelAccessor) Proxy.newProxyInstance(LevelAccessor.class.getClassLoader(), new Class<?>[]{LevelAccessor.class}, h);
    }
    static final Object TICKS = Proxy.newProxyInstance(LevelAccessor.class.getClassLoader(), new Class<?>[]{net.minecraft.world.ticks.LevelTickAccess.class}, (p, m, a) -> m.getReturnType() == boolean.class ? (Object) false : m.getReturnType() == int.class ? (Object) 0 : null);
    static boolean skip(BlockState s) { return s.isAir() || s.is(Blocks.WATER) || s.getBlock() instanceof LeavesBlock || s.isSolidRender() && !(s.getBlock() instanceof HugeMushroomBlock) && !s.is(Blocks.NOTE_BLOCK); }

    /** box 为 {x0,z0,x1,z1}；返回仍不稳定的方块数。 */
    static int run(G g, int[] box, boolean list) {
        LevelAccessor l = view(g); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(); Map<String, List<String>> un = new TreeMap<>(); Map<String, Integer> fx = new TreeMap<>();
        for (int pass = 0; pass < 4; pass++) { int n = 0; un.clear(); for (int y = G.Y0; y <= G.Y1; y++) for (int z = Math.max(box[1], G.Z0 + 1); z <= Math.min(box[3], G.Z1 - 1); z++) for (int x = Math.max(box[0], G.X0 + 1); x <= Math.min(box[2], G.X1 - 1); x++) {
            BlockState a = g.get(x, y, z); if (skip(a)) continue; p.set(x, y, z); BlockState b; boolean ok; try { b = Block.updateFromNeighbourShapes(a, l, p); ok = a.canSurvive(l, p) && !b.isAir(); } catch (RuntimeException e) { un.computeIfAbsent("检查异常 " + G.name(a) + " " + e, k -> new ArrayList<>()).add(x + "," + y + "," + z); continue; }
            if (ok) { if (a != b && b.is(a.getBlock())) { g.set(x, y, z, b); n++; fx.merge("连接 " + G.name(a), 1, Integer::sum); } continue; }
            String how = fix(g, x, y, z, a); if (how != null) { n++; fx.merge(how, 1, Integer::sum); } else un.computeIfAbsent(G.name(a), k -> new ArrayList<>()).add(x + "," + y + "," + z); }
            if (n == 0) break; }
        coral(g, fx); fall(g, fx); soak(g, fx); crown(g, fx);
        int t = 0; for (var e : un.entrySet()) { t += e.getValue().size(); if (list) System.err.println("    不稳 " + e.getKey() + " ×" + e.getValue().size() + "：" + String.join(" ", e.getValue().subList(0, Math.min(60, e.getValue().size())))); } if (list) System.err.println("  稳定性：自动修正 " + fx + "，仍不稳 " + t); return t;
    }
    /** 按上方方块校正草方块的积雪状态；被截断的海带补上顶端。 */
    static void crown(G g, Map<String, Integer> fx) {
        int up = G.SX * G.SZ; for (int i = 0; i < g.v.length - up; i++) { BlockState a = G.STATES[g.v[i]]; if (a.hasProperty(BlockStateProperties.SNOWY)) { boolean w = G.STATES[g.v[i + up]].is(BlockTags.SNOW); if (a.getValue(BlockStateProperties.SNOWY) != w) { g.v[i] = (char) G.id(a.setValue(BlockStateProperties.SNOWY, w)); fx.merge("积雪状态", 1, Integer::sum); } } else if (a.is(Blocks.KELP_PLANT)) { BlockState b = G.STATES[g.v[i + up]]; if (!b.is(Blocks.KELP_PLANT) && !b.is(Blocks.KELP)) { g.v[i] = (char) G.id(G.b("kelp[age=25]")); fx.merge("海带顶端", 1, Integer::sum); } } }
    }
    /** 下方没有承托的沙砾类方块换成同色固体方块。 */
    static void fall(G g, Map<String, Integer> fx) {
        for (int i = G.SX * G.SZ; i < g.v.length; i++) { BlockState a = G.STATES[g.v[i]]; if (!(a.getBlock() instanceof FallingBlock) || !FallingBlock.isFree(G.STATES[g.v[i - G.SX * G.SZ]])) continue; String n = G.name(a), to = n.equals("gravel") ? "cobblestone" : n.equals("sand") ? "smooth_sandstone" : n.equals("red_sand") ? "smooth_red_sandstone" : n.endsWith("_powder") ? n.substring(0, n.length() - 7) : null; if (to == null) continue; g.v[i] = (char) G.id(G.b(to)); fx.merge("悬空沙砾换固体", 1, Integer::sum); }
    }
    /** 两侧以上是水源且下方不漏水的可含水构件会被灌满，预先写成含水状态。 */
    static void soak(G g, Map<String, Integer> fx) {
        for (int y = G.Y0 + 1; y < G.Y1; y++) for (int z = G.Z0 + 1; z < G.Z1; z++) for (int x = G.X0 + 1; x < G.X1; x++) { BlockState a = g.get(x, y, z); if (!a.hasProperty(BlockStateProperties.WATERLOGGED) || a.getValue(BlockStateProperties.WATERLOGGED) || a.getBlock() instanceof LeavesBlock) continue; int n = 0; for (Direction d : Direction.Plane.HORIZONTAL) { BlockState b = g.get(x + d.getStepX(), y, z + d.getStepZ()); if (b.is(Blocks.WATER) && b.getFluidState().isSource()) n++; } BlockState u = g.get(x, y - 1, z); if (n < 4 && !(n >= 2 && a.getBlock() instanceof ChainBlock) || !u.isSolidRender() && !u.getFluidState().isSource()) continue; g.set(x, y, z, a.setValue(BlockStateProperties.WATERLOGGED, true)); fx.merge("浸水构件", 1, Integer::sum); }
    }
    /** 不接触水的活珊瑚块会枯死：外露的换成同色羊毛，埋在内部的换成海晶石。 */
    static void coral(G g, Map<String, Integer> fx) {
        Map<String, String> c = Map.of("tube", "blue_wool", "brain", "pink_wool", "bubble", "magenta_wool", "fire", "red_wool", "horn", "yellow_wool"); Map<Integer, String> id = new HashMap<>(); c.forEach((k, w) -> id.put(G.id(G.b(k + "_coral_block")), w));
        for (int i = 0; i < g.v.length; i++) { String w = id.get((int) g.v[i]); if (w == null) continue; int q = i % (G.SX * G.SZ), x = q % G.SX + G.X0, z = q / G.SX + G.Z0, y = i / (G.SX * G.SZ) + G.Y0; boolean wet = false, open = false; for (Direction d : Direction.values()) { BlockState n = g.get(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()); wet |= !n.getFluidState().isEmpty(); open |= !n.isSolidRender(); } if (wet) continue; g.set(x, y, z, open ? w : "prismarine"); fx.merge("离水珊瑚替换", 1, Integer::sum); }
    }
    /** 半砖下方有实体方块时补成整块，悬挑时上移贴合。 */
    static String under(G g, int x, int y, int z) { return g.get(x, y, z).isSolidRender() ? "double" : "top"; }
    /** 可推断的修正；返回说明，无法处理时返回 null。 */
    static String fix(G g, int x, int y, int z, BlockState a) {
        String n = G.name(a); BlockState d = g.get(x, y - 1, z), u = g.get(x, y + 1, z); if (n.equals("dirt_path") || n.equals("farmland")) { g.set(x, y, z, "dirt"); return "被覆盖的" + n + "→泥土"; }
        if ((n.equals("brown_mushroom") || n.equals("red_mushroom")) && d.isSolidRender()) { g.set(x, y - 1, z, "podzol"); return "蘑菇垫灰化土"; }
        if (a.getBlock() instanceof LanternBlock) { boolean hang = "true".equals(G.prop(a, "hanging")); BlockState s = hang ? u : d; if (s.getBlock() instanceof SlabBlock) { g.set(x, hang ? y + 1 : y - 1, z, G.with(s, "type", hang ? "bottom" : under(g, x, y - 2, z))); return "灯笼旁半砖贴合"; } if (!hang && s.getBlock() instanceof LeavesBlock) { g.set(x, y - 1, z, "spruce_wood"); return "树篱灯下立木"; } }
        if (a.getBlock() instanceof CandleBlock && d.getBlock() instanceof SlabBlock) { g.set(x, y - 1, z, G.with(d, "type", under(g, x, y - 2, z))); return "蜡烛旁半砖贴合"; }
        if (a.getBlock() instanceof VegetationBlock || a.getBlock() instanceof VineBlock || n.contains("coral") || n.equals("sea_pickle") || n.contains("carpet") || n.contains("petals") || n.equals("snow")) { boolean w = !a.getFluidState().isEmpty(); g.set(x, y, z, w ? "water" : "air"); return "去除失去支撑的植物"; } return null;
    }
}
