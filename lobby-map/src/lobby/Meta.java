package lobby;

import java.util.*;

/** 场景登记：各模块登记关键坐标，用于导出坐标表与说明文档。 */
public final class Meta {
    /** kind: spawn/npc/station/balloon/game/check/shop/poi/treasure/festival/view。坐标为玩家站立位置（方块中心，y 为脚底高度），yaw 为朝向（无则 NaN）。 */
    public record Spot(String kind, String name, double x, double y, double z, double yaw, String note) {}
    public static final List<Spot> ALL = Collections.synchronizedList(new ArrayList<>());
    public static void add(String kind, String name, double x, double y, double z, double yaw, String note) { ALL.add(new Spot(kind, name, x, y, z, yaw, note)); }
    public static void add(String kind, String name, double x, double y, double z, String note) { add(kind, name, x, y, z, Double.NaN, note); }
}
