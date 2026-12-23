package mod;

import lobby.*;

/** 三岔口与港湾：游戏厅、滨海店铺、码头与泊船。 */
public final class Harbor {
    public static void build(G g, Terrain t) {
        HarborClock.build(g);
        HarborGelato.build(g);
        HarborDiner.build(g);
        HarborShops.build(g);
        Trail.lay(g, 2, Trail.WILD, new double[][]{{82, 111.5, 67}, {82, 109.5, 67}}); // 潜水用品店东侧小巷接到滨海大道
        HarborQuay.build(g); HarborShip.build(g); HarborBoats.build(g);
    }
}
