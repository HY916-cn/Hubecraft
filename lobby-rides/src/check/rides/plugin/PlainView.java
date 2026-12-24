package rides.plugin;

import org.bukkit.util.Transformation;
import org.joml.*;
import rides.core.*;
import java.util.*;

/** 把没加载资源包的玩家看到的简化外形写成实体文本，供预览工具画出来。 */
public final class PlainView {
    public static List<String> car(Pose p, boolean motor) { return ents(p, motor ? Layout.MOTOR_PART : Layout.COACH_PART, Plain.car(motor)); }
    public static List<String> plank(Pose p) { return ents(p, Layout.PLANK_PART, Plain.plank()); }
    public static List<String> wheel(Pose p) { return ents(p, Layout.RIM_PART, Plain.wheel()); }
    public static List<String> cabin(Pose p, int i) { return ents(p, Layout.cabinPart(i), Plain.cabin(Layout.CABIN_COLORS[i])); }
    public static List<String> balloon(Pose p, int b) { return ents(p, Layout.BASKET_PART, Plain.balloon(Layout.GORES[b])); }

    private static List<String> ents(Pose p, Layout.Part part, List<Plain> l) {
        Vector3d a = p.world(part.x(), part.y(), part.z()); return l.stream().map(q -> { Transformation t = q.shape(p, part); Quaternionf r = t.getLeftRotation(); Vector3f m = t.getTranslation(), s = t.getScale(); return String.format(Locale.ROOT, "{id:\"minecraft:block_display\",Pos:[%.5fd,%.5fd,%.5fd],block_state:{id:\"%s\"},transformation:{left_rotation:[%.6ff,%.6ff,%.6ff,%.6ff],right_rotation:[0f,0f,0f,1f],translation:[%.5ff,%.5ff,%.5ff],scale:[%.5ff,%.5ff,%.5ff]}}", a.x, a.y, a.z, q.block(), r.x, r.y, r.z, r.w, m.x, m.y, m.z, s.x, s.y, s.z); }).toList();
    }
}
