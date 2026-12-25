package rides.plugin;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import rides.core.Ground;
import java.util.List;

/** 载具对世界的全部操作。服务器上由 WorldStage 实现，离线核对时换成地图网格。 */
interface Stage extends Ground {
    /** 世界里的玩家。 */
    List<Player> players();
    /** 附近有玩家看得到这个位置，并且区块已加载。 */
    boolean seen(Vector3d at);
    /** 世界里有没加载资源包的玩家。 */
    boolean plain();

    /** 生成展示实体。look 为 model:<模型名> 或 block:<方块状态>，后者只给没加载资源包的玩家看；steps 为移动时的插值刻数，width 与 height 为以 at 为底面中心的可视范围。 */
    Entity display(String look, Vector3d at, Transformation t, int steps, double width, double height);
    /** 座位：看不见的展示实体，玩家骑在上面。 */
    Entity chair(Vector3d at, int steps);
    /** 可以右键的范围，at 为底面中心。 */
    Entity touch(Vector3d at, double width, double height);
    void move(Entity e, Vector3d at);
    void morph(Entity e, Transformation t);
    /** 展示实体换成另一个模型。 */
    void look(Entity e, String model);

    void send(Player p, Settings.Spot to);
    /** 记下玩家是否在乘坐：乘坐期间不与其他玩家互相推挤；服务器中断后再登录时据此送回地面。 */
    void mark(Player p, boolean riding);
    void sound(Vector3d at, String key, double volume, double pitch);
}
