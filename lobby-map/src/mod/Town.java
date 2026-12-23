package mod;

import lobby.*;

/** 小镇街区民居；店铺等有名称的建筑由各自模块建造。 */
public final class Town {
    static final House.Style[] ST = {House.WHITE, House.PEACH, House.CREAM, House.ROSE, House.WHITE, House.RUSSET, House.CREAM, House.OCHRE, House.LILAC, House.STONE};
    public static void build(G g, Terrain t) {
        int i = 0; for (Plan.Plot q : Plan.PLOTS) { i++; if (!q.use().equals("民居")) continue; int h = Math.floorMod(q.id().hashCode() * 31 + q.x() * 7 + q.z(), 1000);
            House.Style s = ST[i % ST.length]; int floors = q.w() * q.d() > 125 ? 3 : 2; int roof = new int[]{0, 2, 1, 3, 4, 0, 1, 2}[(h / 7) % 8]; new House(g, q, s, floors, false).body().homeFront().windows().roof(roof); }
    }
}
