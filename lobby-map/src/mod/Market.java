package mod;

import lobby.*;

/** 集市弯街：花店、面包咖啡馆、书店、玩具店、旅人客栈、裁缝铺、陶艺坊，以及台阶巷、泉庭与沿街陈设。 */
public final class Market {
    static Plan.Plot plot(String id) { for (Plan.Plot q : Plan.PLOTS) if (q.id().equals(id)) return q; throw new IllegalArgumentException(id); }
    static Pen site(G g, String id) { Plan.Plot q = plot(id); return Pen.site(g, q.x(), q.y(), q.z(), q.face()); }
    public static void build(G g, Terrain t) {
        MarketFlower.build(g, site(g, "M0")); MarketCafe.build(g, site(g, "M2")); MarketBooks.build(g, site(g, "M4"));
        MarketToys.build(g, site(g, "M6")); MarketInn.build(g, site(g, "M8")); MarketCraft.tailor(site(g, "M10")); MarketCraft.pottery(site(g, "M11"));
        MarketCourt.build(g, t); MarketStreet.build(g);
    }
}
