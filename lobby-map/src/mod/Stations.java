package mod;

import lobby.*;

/** 环线六站：中央广场、港湾、山丘、后花园、林谷、沙滩，以及沿线道口与信号。 */
public final class Stations {
    public static void build(G g, Terrain t) {
        TransitKit.g = g;
        TransitCentral.build(t); TransitHarbor.build(t); TransitHill.build(t); TransitGarden.build(t); TransitForest.build(t); TransitBeach.build(t); TransitLine.build(t);
    }
    /** 植被完成后修去列车净空内的枝叶与花草。 */
    public static void after(G g, Terrain t) { TransitLine.trim(g, t); }
}
