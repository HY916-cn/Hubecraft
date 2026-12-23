package lobby;

import java.util.*;

/** 成品底图缓存：存放在常驻进程内，供冬日版等后续步骤直接复用（仅含基本类型与 JDK 类型，可跨类加载器共享）。 */
final class Cache {
    static final String KEY = "lobby.base";
    static void store(G g) { List<Object[]> m = new ArrayList<>(); for (Meta.Spot s : Meta.ALL) m.add(new Object[]{s.kind(), s.name(), s.x(), s.y(), s.z(), s.yaw(), s.note()}); System.getProperties().put(KEY, new Object[]{g.v.clone(), g.h.clone(), g.occ.clone(), g.biome.clone(), new HashMap<>(g.be), new ArrayList<>(g.ents), m}); }
    @SuppressWarnings("unchecked")
    static void load(G g) {
        Object[] o = (Object[]) System.getProperties().get(KEY); if (o == null) throw new IllegalStateException("没有底图缓存，请先用 keep 生成"); char[] v = (char[]) o[0]; System.arraycopy(v, 0, g.v, 0, v.length); System.arraycopy(o[1], 0, g.h, 0, g.h.length); System.arraycopy(o[2], 0, g.occ, 0, g.occ.length); System.arraycopy(o[3], 0, g.biome, 0, g.biome.length); g.be.putAll((Map<Long, String>) o[4]); g.ents.addAll((List<String>) o[5]);
        for (Object[] m : (List<Object[]>) o[6]) Meta.add((String) m[0], (String) m[1], (Double) m[2], (Double) m[3], (Double) m[4], (Double) m[5], (String) m[6]);
    }
}
