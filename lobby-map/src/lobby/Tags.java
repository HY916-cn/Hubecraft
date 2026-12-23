package lobby;

import com.google.gson.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.*;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;

/** 离线绑定原版方块与流体标签（栅栏、墙的连接与水生植物的支撑判断依赖标签）。 */
final class Tags {
    static final Map<String, Set<String>> RES = new HashMap<>();
    static Set<String> tag(Path dir, String n) {
        Set<String> c = RES.get(n); if (c != null) return c; Set<String> r = new LinkedHashSet<>(); RES.put(n, r);
        try { for (JsonElement e : JsonParser.parseString(Files.readString(dir.resolve(n + ".json"))).getAsJsonObject().getAsJsonArray("values")) { String s = e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString(); s = s.replace("minecraft:", ""); if (s.startsWith("#")) r.addAll(tag(dir, s.substring(1))); else r.add(s); } } catch (java.io.IOException ex) { throw new RuntimeException(ex); } return r;
    }
    static void bind(Path root) throws Exception { bind(root.resolve("data/minecraft/tags/block"), Registries.BLOCK, BuiltInRegistries.BLOCK); bind(root.resolve("data/minecraft/tags/fluid"), Registries.FLUID, BuiltInRegistries.FLUID); }
    static <T> void bind(Path dir, net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> key, net.minecraft.core.Registry<T> reg) throws Exception {
        RES.clear(); Map<String, List<TagKey<T>>> by = new HashMap<>();
        try (var st = Files.walk(dir)) { for (Path p : (Iterable<Path>) st.filter(q -> q.toString().endsWith(".json"))::iterator) { String n = dir.relativize(p).toString().replace(".json", ""); TagKey<T> k = TagKey.create(key, Identifier.withDefaultNamespace(n)); for (String b : tag(dir, n)) by.computeIfAbsent(b, z -> new ArrayList<>()).add(k); } }
        Method m = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class); m.setAccessible(true);
        for (T b : reg) m.invoke(reg.wrapAsHolder(b), by.getOrDefault(reg.getKey(b).getPath(), List.of()));
    }
}
