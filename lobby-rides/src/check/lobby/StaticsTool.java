package lobby;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.world.level.block.state.BlockState;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** 从两版地图网格算出插件要接管的静态占位，与 statics.txt 比对；加上“写入”时改为写出。参数：<std.bin> <win.bin> <statics.txt> [写入] */
final class StaticsTool {
    static final int WX = 0, WZ = 205; static final Set<String> BALLOON = Set.of("bamboo_mosaic", "bamboo_mosaic_slab", "stripped_bamboo_block", "spruce_slab", "brown_wool", "ochre_froglight", "dark_oak_fence", "iron_chain", "waxed_copper_block", "shroomlight");
    static String part(int x, int y, int z, String s, String w) {
        if (Math.abs(x - WX) <= 19 && Math.abs(z - WZ) <= 3 && y >= 69 && y <= 108) {
            int dx = x - WX, dz = z - WZ; if (y == 69) return Math.abs(dx) <= 1 && Math.abs(dz) <= 1 ? "wheel" : null; // 最低轿厢占用的台座地面
            if (s.equals("air") && w.equals("air")) return null; if (y == 70 && Math.abs(dx) > 1) return w.equals("snow") && Math.abs(dx) <= 4 && Math.abs(dz) <= 2 ? "wheel" : null; // 台座栏杆保留，轿厢经过处的积雪清掉
            return s.equals("pale_oak_fence") && Math.abs(dx) > 1 ? null : "wheel";
        }
        if (y >= 114 && y <= 139 && Math.hypot(x - 192, z + 114) <= 9.3 || y >= 89 && y <= 114 && Math.hypot(x + 209, z - 147) <= 9.3) return s.endsWith("_wool") || BALLOON.contains(s) ? x > 0 ? "start" : "finish" : null;
        return null;
    }
    static String after(int x, int y, int z) { return y == 69 && Math.abs(x - WX) <= 1 && Math.abs(z - WZ) <= 1 ? (x - WX + z - WZ & 1) == 0 ? "minecraft:polished_diorite" : "minecraft:smooth_quartz" : "minecraft:air"; }

    static String build(G s, G w) {
        Map<String, Integer> pal = new LinkedHashMap<>(); StringBuilder b = new StringBuilder(); Map<String, Integer> n = new TreeMap<>();
        for (int y = 69; y <= 139; y++) for (int z = -124; z <= 209; z++) for (int x = -219; x <= 202; x++) {
            BlockState p = s.get(x, y, z), q = w.get(x, y, z); String k = part(x, y, z, G.name(p), G.name(q)); if (k == null) continue; n.merge(k, 1, Integer::sum);
            b.append(k).append(' ').append(x).append(' ').append(y).append(' ').append(z); for (String t : new String[]{BlockStateParser.serialize(p), BlockStateParser.serialize(q), after(x, y, z)}) b.append(' ').append(pal.computeIfAbsent(t, e -> pal.size())); b.append('\n');
        }
        StringBuilder h = new StringBuilder("# 由插件接管的静态占位：先是方块表，再是逐格清单（部件 x y z 原版 冬日版 撤下后）。由 StaticsTool 生成，tools/check.sh 核对。\n"); pal.forEach((k, v) -> h.append("= ").append(v).append(' ').append(k).append('\n')); System.out.println("  占位 " + n); return h.append(b).toString();
    }
    public static void main(String[] a) throws Exception {
        RideGrid.boot();
        System.out.println("占位清单"); String s = build(RideShot.load(a[0]), RideShot.load(a[1])); if (a.length > 3) { Files.writeString(Path.of(a[2]), s, StandardCharsets.UTF_8); System.out.println("  已写出 " + a[2]); System.exit(0); }
        boolean ok = s.equals(Files.readString(Path.of(a[2]), StandardCharsets.UTF_8)); System.out.println(ok ? "  通过  与地图网格重新算出的清单逐字一致\n占位清单：全部通过" : "  不通过  与地图网格算出的清单不同，地图改过方块时需重新写入\n占位清单：1 项不通过"); System.exit(ok ? 0 : 1);
    }
}
