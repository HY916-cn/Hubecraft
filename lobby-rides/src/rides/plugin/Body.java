package rides.plugin;

import org.bukkit.entity.Entity;
import org.bukkit.util.Transformation;
import org.joml.*;
import rides.core.Layout.Part;
import rides.core.Pose;
import java.lang.Math;
import java.util.*;

/** 载具的外形：一组随载具移动的展示实体。附近有人时才生成。 */
final class Body {
    /** 模型：twist 为相对载具绕 y 轴的转角（弧度）。 */
    record Model(Part part, double twist) {}

    final Stage stage; final List<Model> models; final List<Plain> plain; final int steps;
    private final List<Entity> shown = new ArrayList<>(), simple = new ArrayList<>(); private Quaternionf last; private float size = 1;

    Body(Stage stage, int steps, List<Plain> plain, Model... models) { this.stage = stage; this.steps = steps; this.plain = plain; this.models = List.of(models); }

    /** 模型的缩放倍数，火焰用它点燃与熄灭。 */
    void size(double k) { if (size != (float) k) { size = (float) k; last = null; } }

    void place(Pose p) {
        if (!stage.seen(p.pos())) { remove(); return; }
        boolean turned = last == null || Math.abs(last.dot(p.rot())) < 1 - 1e-7; if (turned) last = new Quaternionf(p.rot());
        if (!alive(shown)) { clear(shown); for (Model m : models) shown.add(stage.display("model:" + m.part.model(), at(p, m), shape(p, m), steps, m.part.wide() * 2, m.part.high() - m.part.low())); }
        else for (int i = 0; i < models.size(); i++) { stage.move(shown.get(i), at(p, models.get(i))); if (turned) stage.morph(shown.get(i), shape(p, models.get(i))); }
        if (!stage.plain() || plain.isEmpty()) { clear(simple); return; }
        Part base = models.get(0).part; Vector3d a = p.world(base.x(), base.y(), base.z());
        if (!alive(simple)) { clear(simple); for (Plain q : plain) simple.add(stage.display("block:" + q.block(), a, q.shape(p, base), steps, 0, 0)); }
        else for (int i = 0; i < plain.size(); i++) { stage.move(simple.get(i), a); if (turned) stage.morph(simple.get(i), plain.get(i).shape(p, base)); }
    }
    private static Vector3d at(Pose p, Model m) { return p.world(m.part.x(), m.part.y(), m.part.z()).add(0, m.part.low(), 0); }
    private Transformation shape(Pose p, Model m) { return new Transformation(new Vector3f(0, (float) -m.part.low(), 0), new Quaternionf(p.rot()).rotateY((float) m.twist), new Vector3f(m.part.scale() * size), new Quaternionf()); }

    static boolean alive(List<Entity> l) { for (Entity e : l) if (!e.isValid()) return false; return !l.isEmpty(); }
    static void clear(List<Entity> l) { l.forEach(Entity::remove); l.clear(); }
    void remove() { clear(shown); clear(simple); last = null; }
}
