package mod;

import lobby.*;

/** 河西岸：村舍与田园、水磨坊、风车花田、森林营地、植物温室。 */
public final class West {
    public static void build(G g, Terrain t) {
        WildVillage.build(g, t); WildMill.build(g, t); WildWind.build(g, t); WildCamp.build(g, t); WildGlass.build(g, t);
    }
    /** 植被完成后把全段溪流推演到平衡，跌水不再外溢。 */
    public static void after(G g, Terrain t) { WildFlow.settle(g, t, -200, -260, -48, 190); }
}
