package mod;

import lobby.*;

/** 山坡街：音乐厅、画廊、望海台与街景。 */
public final class Upper {
    static Plan.Plot plot(String id) { for (Plan.Plot q : Plan.PLOTS) if (q.id().equals(id)) return q; throw new IllegalArgumentException(id); }
    public static void build(G g, Terrain t) { HarborMusic.build(g, plot("U2")); HarborGallery.build(g, plot("U6"));
        HarborLookout.build(g); HarborStreet.build(g); }
}
