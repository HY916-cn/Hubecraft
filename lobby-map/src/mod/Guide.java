package mod;

import lobby.*;
import java.util.*;

/** 导览系统：出生亭旁的海岛地图与各岔路口的方向牌。地图画面由 lobby.MapArt 与 lobby.Board 在存档写出时生成。 */
public final class Guide {
    static G g; static Pen w;
    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); map(); turns(); props();
    }

    // ---------- 圆亭西北立柱前的矮墙，面向出生点，挂 3×2 张地图拼成的海岛图 ----------
    static void map() {
        Board.chart(g, -8, -2, "south");
    }

    // ---------- 岔路口的方向牌 ----------
    static void turns() {
        Board.turn(g, 61, -44, "west", "← 节庆草坪", "山坡街 →");
        Board.turn(g, -113, 7, "east", "树篱迷宫 →", "← 海湾酒店");
        Board.turn(g, -144, -37, "south", "↑ 树篱迷宫", "← 射箭场");
        Board.turn(g, -113, 122, "north", "← 沙滩", "海湾酒店 →");
        Board.turn(g, -12, 122, "north", "海湾酒店 →", "沙滩站 →"); Board.turn(g, 12, 122, "north", "← 港湾", "← 灯塔");
        Board.turn(g, 103, 122, "north", "← 灯塔", "沙滩 →");
        Board.turn(g, 141, -78, "west", "↑ 热气球", "山坡街 →");
        Board.turn(g, 0, -124, "south", "← 瀑布跑酷", "后花园站 →");
        Board.turn(g, -60, -140, "south", "← 瀑布跑酷", "后花园站 →");
    }

    /** 可直接游玩的道具：划船起点的四艘船，射箭场木桶里的弓、弩与箭。 */
    static void props() {
        String[] wood = {"oak", "spruce", "birch", "cherry"}; for (int i = 0; i < 4; i++) g.ents.add("{id:\"minecraft:" + wood[i] + "_boat\",Pos:[142.5d,62.52d," + (148.5 + i * 2) + "d],Rotation:[-90f,0f],Tags:[\"lobby_boat\"],Invulnerable:1b}");
        for (int x = -210; x <= -189; x++) for (int y = 84; y <= 90; y++) if (G.name(g.get(x, y, 40)).equals("barrel")) { StringBuilder it = new StringBuilder(); for (int k = 0; k < 27; k++) it.append(k > 0 ? "," : "").append("{Slot:").append(k).append("b,id:\"minecraft:").append(k > 8 ? "arrow" : k % 3 == 2 ? "crossbow" : "bow").append("\",count:").append(k > 8 ? 64 : 1).append("}"); w.nbt(x, y, 40, "{id:\"minecraft:barrel\",Items:[" + it + "]}"); }
    }
}
