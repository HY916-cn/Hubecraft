package mod;

import lobby.*;

/** 三岔口与港湾：钟楼游戏厅、滨海店铺、码头与泊船。 */
public final class Harbor {
    public static void build(G g, Terrain t) {
        HarborClock.build(g);
        HarborGelato.build(g);
        HarborDiner.build(g);
        HarborShops.build(g);
        HarborQuay.build(g); HarborShip.build(g); HarborBoats.build(g);
    }
}
