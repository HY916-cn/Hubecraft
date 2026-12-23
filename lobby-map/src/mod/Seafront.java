package mod;

import lobby.*;

/** 海滨：滨海大道街景、主沙滩、栈桥与摩天轮、沙滩游乐场地。 */
public final class Seafront {
    public static void build(G g, Terrain t) {
        SeaBeach.shape(g, t); SeaProm.build(g, t); SeaPier.build(g, t); SeaWheel.build(g, t); SeaBeach.build(g, t); SeaGames.build(g, t);
    }
}
