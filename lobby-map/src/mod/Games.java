package mod;

import lobby.*;

/** 户外玩法：树篱迷宫与射箭场。 */
public final class Games {
    public static void build(G g, Terrain t) { WildMaze.build(g, t); WildArchery.build(g, t); }
}
