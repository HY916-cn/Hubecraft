package mod;

import lobby.*;

/** M0 花店「花信」：白砖粉瓦的小楼，西南角是玻璃花房，西侧接郁金香花田。局部坐标：x -5..5，z -11..0，地面 y=0。 */
final class MarketFlower {
    static final String W = "quartz_bricks*5|smooth_quartz*2", Q = "smooth_quartz", CU = "waxed_oxidized_cut_copper", OAK = "pale_oak", BASE = "stone_bricks*3|andesite";
    static final Kit.Tile ROOF = new Kit.Tile("cherry*5|polished_granite*1.2|granite*.5");

    static void build(G g, Pen p) {
        garden(g); MarketKit.lot(p, -5, -11, 5, 0, 18, BASE, "birch_planks");
        shell(p); glasshouse(p); front(p); inside(p);
        Meta.add("shop", "花信花店", p.wx(2, -3) + .5, p.wy(1), p.wz(2, -3) + .5, 180, "满屋鲜花与玻璃花房，门外是郁金香花田");
    }

    static void shell(Pen p) {
        // 主楼：后横屋与临街山墙相交
        p.walls(-5, 1, -11, 5, 8, -7, W); p.clear(-4, 1, -7, 4, 4, -7); p.fill(5, 1, -6, 5, 8, 0, W); p.fill(-1, 1, 0, 5, 8, 0, W); p.fill(-1, 6, -6, -1, 8, 0, W);
        p.fill(-5, 1, -11, 5, 1, -11, BASE); p.fill(-5, 1, -11, -5, 1, -7, BASE); p.fill(5, 1, -11, 5, 1, 0, BASE);
        for (int[] c : new int[][]{{-5, -11}, {5, -11}, {-5, -7}, {-1, 0}, {5, 0}}) p.fill(c[0], 1, c[1], c[0], 8, c[1], Q);
        // 楼板与木梁
        p.fill(-4, 5, -10, 4, 5, -7, OAK + "_planks"); p.fill(-1, 5, -6, 4, 5, -1, OAK + "_planks"); p.fill(-1, 5, -6, -1, 5, 0, "stripped_oak_log[axis=z]"); p.fill(-4, 5, -7, 4, 5, -7, "stripped_oak_log[axis=x]"); p.fill(0, 5, -3, 4, 5, -3, "stripped_oak_log[axis=x]");
        for (int z : new int[]{-3, -6}) p.fill(-1, 1, z, -1, 4, z, "stripped_oak_log"); p.ring(-5, 5, -11, 5, -7, Q); p.fill(5, 5, -6, 5, 5, 0, Q); p.fill(-1, 5, 0, 5, 5, 0, Q); p.fill(-4, 5, -7, 4, 5, -7, "stripped_oak_log[axis=x]");
        // 屋面
        Kit.gable(p, -5, -11, 5, -7, 9, ROOF, true, 1, W); Kit.gable(p, -1, -9, 5, 0, 9, ROOF, false, 1, W); p.fill(-2, 8, -8, -2, 8, -7, W); p.set(2, 13, 1, "waxed_oxidized_lightning_rod"); Kit.chimney(p, 3, 9, -9, 5, "bricks*3|granite");
        // 西、北面的窗
        Pen w = p.at(-5, 0, -9).turn(1), n = p.at(0, 0, -11).turn(2); Kit.window(w, 0, 6, 0, 1, 2, "waxed_oxidized_copper", true, W); Kit.sill(w, 0, 6, 0, 1, "spruce", 5); for (int j = 0; j < 2; j++) for (int s : new int[]{-1, 1}) w.flap(s, 2 + j, 1, "waxed_oxidized_copper", "south"); w.fill(0, 2, 0, 0, 3, 0, "glass_pane"); w.set(0, 2, 1, "potted_pink_tulip"); w.set(0, 1, 1, "spruce_trapdoor[facing=south,half=top]");
        for (int x : new int[]{-3, 1}) Kit.window(n, x, 6, 0, 2, 2, "waxed_oxidized_copper", x < 0, W);
    }

    /** 玻璃花房：细铜骨架，双坡玻璃顶。 */
    static void glasshouse(Pen p) {
        p.fill(-5, 1, -6, -5, 1, 0, W); p.fill(-5, 1, 0, -2, 1, 0, W); p.fill(-5, 2, -6, -5, 5, 0, "glass_pane"); p.fill(-5, 2, 0, -2, 5, 0, "glass_pane"); p.fill(-4, 6, 0, -2, 6, 0, "glass_pane"); p.set(-3, 7, 0, "glass_pane");
        for (int z : new int[]{0, -6}) p.fill(-5, 1, z, -5, 5, z, "waxed_oxidized_copper"); p.set(-5, 1, -3, "waxed_oxidized_copper");
        for (int z = -6; z <= 0; z++) { boolean rib = z == 0 || z == -3 || z == -6; p.set(-5, 6, z, rib ? CU + "_stairs[facing=east]" : "glass"); p.set(-4, 7, z, rib ? CU + "_stairs[facing=east]" : "glass"); p.set(-2, 7, z, rib ? CU + "_stairs[facing=west]" : "glass"); p.set(-3, 8, z, CU + "_slab"); if (rib) p.set(-3, 7, z, z == 0 ? "glass_pane" : CU); }
        p.set(-3, 9, 0, "waxed_oxidized_lightning_rod"); p.set(-3, 9, -6, "waxed_oxidized_lightning_rod");
        // 花房内：花坛、樱树与藤蔓
        p.fill(-4, 0, -6, -2, 0, -1, "~moss_block*2|mossy_stone_bricks*2|stone_bricks*2"); for (int[] c : new int[][]{{-4, -6}, {-3, -6}, {-2, -6}, {-4, -5}, {-3, -5}, {-4, -4}, {-4, -3}, {-4, -2}, {-4, -1}}) p.set(c[0], 1, c[1], "moss_block");
        for (int z = -4; z <= -1; z++) p.flap(-3, 1, z, "spruce", "east"); p.flap(-2, 1, -5, "spruce", "east"); p.set(-2, 1, -5, "spruce_trapdoor[facing=south,open=true]");
        p.fill(-3, 2, -5, -3, 6, -5, "stripped_cherry_wood"); MarketKit.leaves(p, -3, 6, -4.6, 2.2, 1.7, 2.6, "cherry_leaves*5|flowering_azalea_leaves"); p.set(-2, 5, -4, "cherry_leaves"); p.set(-4, 5, -4, "cherry_leaves");
        MarketKit.tall(p, -4, 2, -1, "peony"); MarketKit.tall(p, -4, 2, -2, "lilac"); MarketKit.tall(p, -4, 2, -3, "rose_bush"); MarketKit.tall(p, -4, 2, -4, "peony"); p.set(-4, 2, -5, "large_fern"); p.set(-4, 3, -5, "large_fern[half=upper]"); p.set(-4, 2, -6, "allium"); p.set(-3, 2, -6, "pink_tulip"); p.set(-2, 2, -6, "white_tulip");
        for (int z : new int[]{-1, -2, -4, -5}) { boolean two = z == -2 || z == -5; p.set(-1, 4, z, two ? "cave_vines_plant[berries=true]" : "cave_vines[berries=true]"); if (two) p.set(-1, 3, z, "cave_vines[berries=" + (z == -5) + "]"); }
        MarketKit.pendant(p, -3, 6, -3, 1, "waxed_oxidized_copper_chain", "waxed_oxidized_copper_lantern"); p.set(-3, 7, -3, CU);
    }

    static void front(Pen p) {
        // 入口：三开间门洞与条纹篷
        p.clear(1, 1, 0, 3, 3, 0); p.fill(1, 4, 0, 3, 4, 0, "glass_pane"); for (int x : new int[]{0, 4}) p.fill(x, 1, 0, x, 4, 0, Q); MarketKit.openDoors(p, 1, 3, 1, 0, OAK); p.fill(1, 0, 0, 3, 0, 0, "smooth_quartz");
        Kit.awning(p, 0, 4, 4, 0, 2, "pink", "white");
        // 二层长窗、花箱；山墙圆窗与花环
        Kit.window(p, 1, 6, 0, 3, 2, "waxed_oxidized_copper", true, W); p.fill(1, 8, 0, 3, 8, 0, Q); p.fill(0, 5, 0, 4, 5, 0, Q); for (int x = 0; x <= 4; x++) p.set(x, 5, 1, "flowering_azalea_leaves*3|azalea_leaves*2"); for (int x = 1; x <= 3; x++) p.set(x, 5, 2, OAK + "_trapdoor[facing=south,open=true]");
        p.set(2, 10, 0, "glass"); p.set(2, 10, -1, "ochre_froglight"); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a != 0 || b != 0) p.set(2 + a, 10 + b, 1, a != 0 && b == -1 ? "cherry_leaves" : b == 1 && a != 0 ? "azalea_leaves" : "flowering_azalea_leaves");
        Txt.wallHang(p, 5, 4, 1, "east", OAK, "pink", true, "", "花信", "鲜花铺");
        // 门边花架
        for (int x : new int[]{0, 4}) { p.set(x, 1, 1, "composter[level=8]"); p.set(x, 2, 1, "flowering_azalea_leaves"); p.set(x, 3, 1, "azalea_leaves"); } p.fill(-4, 1, 1, -3, 1, 1, OAK + "_slab[type=top]"); p.stair(-5, 1, 1, OAK, "west", true); p.stair(-2, 1, 1, OAK, "east", true); MarketKit.pots(p, -5, -2, 2, 1, 1, 1, "potted_pink_tulip", "potted_white_tulip", "potted_allium", "potted_lily_of_the_valley", "potted_red_tulip"); p.set(-1, 1, 1, "moss_block"); p.set(-1, 2, 1, "flowering_azalea"); p.set(5, 1, 1, "barrel[facing=up]"); p.set(5, 2, 1, "potted_flowering_azalea_bush");
        // 攀在墙角与檐口的花藤
        for (int[] c : new int[][]{{5, 8}, {5, 7}, {5, 6}, {4, 8}, {-1, 8}, {-1, 7}}) p.set(c[0], c[1], 1, "flowering_azalea_leaves*2|azalea_leaves*2|cherry_leaves");
    }

    static void inside(Pen p) {
        // 视线尽头：包花台与花环店招
        for (int x = 0; x <= 3; x++) { p.set(x, 1, -8, "stripped_cherry_wood"); p.flap(x, 1, -7, OAK, "south"); } p.set(0, 2, -8, "potted_lily_of_the_valley"); p.set(1, 2, -8, "brown_carpet"); p.set(2, 2, -8, "pink_carpet"); p.set(3, 2, -8, "potted_pink_tulip");
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a != 0 || b != 0) p.set(2 + a, 3 + b, -10, (a + b & 1) == 0 ? "flowering_azalea_leaves" : "cherry_leaves"); Txt.wall(p, 2, 3, -10, "south", OAK, "pink", true, "", "花开有信");
        for (int x : new int[]{0, 4}) { p.set(x, 1, -10, "barrel[facing=south]"); p.set(x, 4, -10, "potted_fern"); } for (int x : new int[]{1, 2, 3}) p.set(x, 1, -10, x == 2 ? "water_cauldron[level=3]" : "barrel[facing=south]");
        Txt.shelf(p, 0, 2, -10, "south", OAK, "shears", "string", "paper"); Txt.shelf(p, 4, 2, -10, "south", OAK, "pink_dye", "bone_meal", "honeycomb"); Txt.shelf(p, 0, 3, -10, "south", OAK, "poppy", "cornflower", "allium"); Txt.shelf(p, 4, 3, -10, "south", OAK, "oxeye_daisy", "blue_orchid", "orange_tulip");
        // 左后：阶梯花台
        for (int x = -4; x <= -1; x++) { p.fill(x, 1, -10, x, 2, -10, "moss_block"); p.set(x, 1, -9, "moss_block"); p.flap(x, 1, -8, "spruce", "south"); MarketKit.tall(p, x, 3, -10, new String[]{"lilac", "sunflower", "rose_bush", "peony"}[x + 4]); p.set(x, 2, -9, new String[]{"allium", "orange_tulip", "red_tulip", "pink_tulip"}[x + 4]); }
        // 右墙：盆栽长架
        for (int z = -6; z <= -1; z++) { p.set(4, 1, z, z == -1 || z == -6 ? "moss_block" : "barrel[facing=west]"); if (z != -1 && z != -6) { p.set(4, 2, z, MarketKit.pick(p, 4, 2, z, MarketKit.POT)); p.set(4, 3, z, OAK + "_trapdoor[facing=west,half=top]"); p.set(4, 4, z, MarketKit.pick(p, 4, 4, z, MarketKit.POT)); } }
        MarketKit.tall(p, 4, 2, -6, "rose_bush"); p.set(4, 2, -1, "flowering_azalea"); p.flap(3, 1, -1, "spruce", "west"); p.flap(3, 1, -6, "spruce", "west");
        // 顶上的孢子花、花篮与灯
        for (int[] c : new int[][]{{0, -5}, {3, -5}, {-3, -9}, {1, -2}}) p.set(c[0], 4, c[1], "spore_blossom"); MarketKit.lantern(p, 2, 4, -3); MarketKit.lantern(p, 1, 4, -7); MarketKit.lantern(p, 3, 4, -7); MarketKit.lantern(p, -2, 4, -7);
        p.set(0, 1, -1, "moss_block"); p.set(0, 2, -1, "flowering_azalea"); p.flap(0, 1, -2, "spruce", "north"); p.set(0, 1, -4, "barrel[facing=up]"); p.set(0, 2, -4, "potted_azure_bluet"); p.set(0, 1, -5, "decorated_pot[facing=south]");
    }

    /** 店西花田：一垄一色的郁金香，中间留小径，尽头有长椅与樱树。世界坐标。 */
    static void garden(G g) {
        for (int x = 37; x <= 46; x++) for (int z = -10; z <= 4; z++) MarketKit.ground(g, x, z, 79, "grass_block");
        String[] row = {"allium", "white_tulip", "white_tulip", "pink_tulip", "pink_tulip", "red_tulip", "red_tulip", "orange_tulip", "orange_tulip", "dandelion"}; Pen w = new Pen(g, 0, 79, 0);
        for (int z = -6; z <= 3; z++) for (int x = 38; x <= 45; x++) if (x != 41 && x != 42 && !(x == 38 && (z < -4 || z > 1))) w.set(x, 1, z, row[z + 6]);
        for (int z = -7; z <= 4; z++) for (int x = 41; x <= 42; x++) w.set(x, 0, z, "~stone_bricks*2|mossy_stone_bricks*2|andesite|moss_block"); for (int x = 39; x <= 44; x++) w.set(x, 0, -7, "~stone_bricks*2|mossy_stone_bricks*2|andesite|moss_block");
        Kit.bench(w, 41, 1, -8, 2, "south", "spruce"); for (int x : new int[]{39, 44}) { w.set(x, 1, -8, "composter[level=8]"); w.set(x, 2, -8, "flowering_azalea_leaves"); } for (int x : new int[]{40, 43}) { w.set(x, 1, 4, "pale_oak_fence"); w.set(x, 2, 4, "lantern"); }
        Flora.cherry(g, 40, 79, -11, .95); for (int[] c : new int[][]{{38, -8}, {45, -8}, {46, -9}, {37, -6}}) w.set(c[0], 1, c[1], "flowering_azalea");
    }
}
