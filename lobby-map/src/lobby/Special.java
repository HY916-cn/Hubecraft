package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;

/** 原版用方块实体渲染的方块：给渲染器一个外形近似。 */
final class Special {
    static final Map<String, String> CHEST = Map.of("chest", "block/oak_planks", "trapped_chest", "block/oak_planks", "ender_chest", "block/obsidian");
    static int rot(BlockState s) { String f = G.prop(s, "facing"); if (f == null) return 0; return switch (f) { case "north" -> 180; case "east" -> 270; case "west" -> 90; default -> 0; }; }

    static boolean build(Models m, BlockState s, String n, Models.B b) {
        if (n.endsWith("chest")) {
            String t = CHEST.getOrDefault(n, n.contains("oxidized") ? "block/oxidized_copper" : n.contains("weathered") ? "block/weathered_copper" : n.contains("exposed") ? "block/exposed_copper" : "block/copper_block");
            m.box(b, 1, 0, 1, 15, 9, 15, t, 1, 0, 15, 9); m.box(b, 1, 9.6, 1, 15, 14, 15, t, 1, 2, 15, 7); m.box(b, 1.4, 9, 1.4, 14.6, 9.6, 14.6, "block/black_concrete", 0, 0, 1, 1);
            int r = rot(s); double[] k = r == 0 ? new double[]{7, 9, 15, 16} : r == 180 ? new double[]{7, 9, 0, 1} : null; if (k != null) m.box(b, k[0], 7, k[2], k[1], 11, k[3], "block/iron_block", 4, 4, 6, 8); else m.box(b, r == 90 ? 0 : 15, 7, 7, r == 90 ? 1 : 16, 11, 9, "block/iron_block", 4, 4, 6, 8);
            return true;
        }
        if (n.endsWith("shulker_box")) { m.box(b, 0, 0, 0, 16, 16, 16, "block/" + n, 0, 0, 16, 16); return true; }
        if (n.equals("decorated_pot")) { m.box(b, 1, 0, 1, 15, 16, 15, "block/terracotta", 1, 0, 15, 16); m.box(b, 5, 16, 5, 11, 17, 11, "block/terracotta", 5, 5, 11, 6); m.box(b, 4, 17, 4, 12, 20, 12, "block/terracotta", 4, 4, 12, 7); return true; }
        if (n.endsWith("_banner")) {
            String c = n.replace("_wall_banner", "").replace("_banner", ""), w = "block/" + c + "_wool";
            if (n.endsWith("_wall_banner")) { double[] q = switch (G.prop(s, "facing")) { case "north" -> new double[]{1, 15, 14, 15}; case "south" -> new double[]{1, 15, 1, 2}; case "west" -> new double[]{14, 15, 1, 15}; default -> new double[]{1, 2, 1, 15}; }; m.box(b, q[0], -14, q[2], q[1], 12, q[3], w, 1, 0, 15, 16); }
            else { m.box(b, 7.3, 0, 7.3, 8.7, 28, 8.7, "block/spruce_planks", 7, 0, 9, 16); int ro = Integer.parseInt(G.prop(s, "rotation")); if ((ro & 4) == 0 || (ro % 8) < 2 || (ro % 8) > 6) m.box(b, 1, 3, 7.5, 15, 28, 8.5, w, 1, 0, 15, 16); else m.box(b, 7.5, 3, 1, 8.5, 28, 15, w, 1, 0, 15, 16); }
            return true;
        }
        if (n.endsWith("_skull") || n.endsWith("_head")) { m.box(b, 4, 0, 4, 12, 8, 12, n.contains("creeper") ? "block/lime_concrete" : n.contains("skeleton") ? "block/bone_block_side" : "block/brown_terracotta", 4, 4, 12, 12); return true; }
        if (n.endsWith("copper_golem_statue")) { String t = n.contains("oxidized") ? "block/oxidized_copper" : n.contains("weathered") ? "block/weathered_copper" : "block/copper_block"; m.box(b, 4, 0, 5, 12, 5, 11, t, 4, 0, 12, 5); m.box(b, 3, 5, 4, 13, 12, 12, t, 3, 3, 13, 10); m.box(b, 7, 12, 7, 9, 16, 9, t, 7, 0, 9, 4); return true; }
        if (n.equals("conduit")) { m.box(b, 5, 5, 5, 11, 11, 11, "block/prismarine", 5, 5, 11, 11); return true; }
        if (n.equals("end_portal") || n.equals("end_gateway")) { m.box(b, 0, 0, 0, 16, 12, 16, "block/black_concrete", 0, 0, 16, 16); return true; }
        return false;
    }
}
