package lobby;

import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** 混合材质：按权重与噪声在相近方块间取样。写法 "a*3|b|c[prop=x]*2"；前缀 "~" 表示成片分布，"^" 表示按高度渐变（见 grad）。 */
public final class Mix {
    final BlockState[] s; final double[] cum; final boolean patch; final int seed;
    private static final Map<String, Mix> CACHE = new HashMap<>();

    private Mix(BlockState[] s, double[] cum, boolean patch, int seed) { this.s = s; this.cum = cum; this.patch = patch; this.seed = seed; }

    public static Mix of(String spec) {
        return CACHE.computeIfAbsent(spec, k -> {
            boolean p = k.startsWith("~"); String t = p ? k.substring(1) : k;
            List<BlockState> l = new ArrayList<>(); List<Double> w = new ArrayList<>(); double sum = 0;
            int depth = 0, st = 0; List<String> parts = new ArrayList<>();
            for (int i = 0; i <= t.length(); i++) {
                char c = i < t.length() ? t.charAt(i) : '|';
                if (c == '[') depth++; else if (c == ']') depth--;
                else if (c == '|' && depth == 0) { parts.add(t.substring(st, i)); st = i + 1; }
            }
            for (String q : parts) {
                double wt = 1; int star = q.lastIndexOf('*');
                if (star > q.lastIndexOf(']')) { wt = Double.parseDouble(q.substring(star + 1)); q = q.substring(0, star); }
                l.add(G.b(q)); sum += wt; w.add(sum);
            }
            double[] cum = new double[w.size()];
            for (int i = 0; i < cum.length; i++) cum[i] = w.get(i) / sum;
            return new Mix(l.toArray(new BlockState[0]), cum, p, k.hashCode());
        });
    }

    public BlockState at(int x, int y, int z) {
        if (s.length == 1) return s[0];
        double r;
        if (patch) {
            double n = G.noise(x * .23, y * .23, z * .23, seed) * .9 + (G.rnd(x, y, z, seed) - .5) * .45;
            r = G.clamp(.5 + n, 0, .99999);
        } else r = G.rnd(x, y, z, seed);
        for (int i = 0; i < cum.length; i++) if (r < cum[i]) return s[i];
        return s[s.length - 1];
    }
}
