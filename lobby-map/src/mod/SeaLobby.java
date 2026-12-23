package mod;

import lobby.*;

/** 酒店首层大堂：北门、藻井与南侧海景成一条轴线，西为接待台与珊瑚水族墙，东为客房楼梯，四角设座。 */
final class SeaLobby {
    static final String Q = Hotel.Q, CU = Hotel.CU, W = "stripped_pale_oak_wood";

    static void build(Pen p) {
        p.clear(-13, 1, -11, 13, 5, -1); for (int s : new int[]{-14, 14}) p.fill(s, 1, -11, s, 5, -1, Q);
        for (int x = -13; x <= 13; x++) for (int z = -11; z <= -1; z++) { double d = Math.hypot(x, z + 6); boolean e = Math.abs(x) == 13 || z == -11 || z == -1; p.set(x, 0, z, d < 1.2 ? CU : d < 2.3 ? Q : d < 3.4 ? CU : e ? "polished_andesite" : (x + z & 1) == 0 ? Q : "polished_diorite"); }
        openings(p); coffer(p); desk(p); corners(p); stairs(p);
        for (int x : new int[]{-10, 10}) for (int z : new int[]{-10, -6, -2}) p.lantern(x, 5, z, 1); for (int x : new int[]{-6, -2, 2, 6}) for (int z : new int[]{-11, -1}) { p.set(x, 5, z, Q + "_stairs[facing=" + (z == -1 ? "south" : "north") + ",half=top]"); p.set(x, 4, z, "end_rod[facing=" + (z == -1 ? "north" : "south") + "]"); }
    }
    /** 前后拱门与落地窗。 */
    static void openings(Pen p) {
        for (int c = -12; c <= 12; c += 4) { boolean open = Math.abs(c) <= 4; arch(p, c, 0, open ? 4 : 3, open); arch(p, c, -12, c == 0 ? 4 : 3, c == 0); }
    }
    static void arch(Pen p, int c, int z, int h, boolean open) { for (int i = -1; i <= 1; i++) for (int y = 1; y <= h; y++) p.set(c + i, y, z, y == h && i != 0 ? Q + "_stairs[facing=" + (i < 0 ? "west" : "east") + ",half=top]" : open ? "air" : "glass_pane"); }
    /** 抬高的藻井：檐内藏灯，正中吊灯。 */
    static void coffer(Pen p) {
        p.walls(-8, 6, -9, 8, 9, -3, Q); p.clear(-7, 6, -8, 7, 9, -4); p.fill(-7, 10, -8, 7, 10, -4, Q); p.ring(-7, 10, -8, 7, -4, "ochre_froglight"); p.ring(-8, 6, -9, 8, -3, CU); for (int x = -7; x <= 7; x++) { p.set(x, 9, -8, Q + "_stairs[facing=north,half=top]"); p.set(x, 9, -4, Q + "_stairs[facing=south,half=top]"); } for (int z = -7; z <= -5; z++) { p.set(-7, 9, z, Q + "_stairs[facing=west,half=top]"); p.set(7, 9, z, Q + "_stairs[facing=east,half=top]"); }
        Kit.chandelier(p, 0, 9, -6, 2, "pale_oak", 2); for (int x : new int[]{-5, 5}) p.lantern(x, 9, -6, 2);
    }
    /** 接待台与珊瑚水族墙。 */
    static void desk(Pen p) {
        for (int z = -9; z <= -3; z++) p.set(-9, 1, z, z % 2 == 0 ? CU : W); p.set(-10, 1, -9, W); p.set(-9, 2, -6, "bell[attachment=floor,facing=east]"); p.set(-9, 2, -9, "lantern"); p.set(-9, 2, -3, "lantern"); p.set(-9, 2, -8, "potted_flowering_azalea_bush"); p.set(-9, 2, -4, "candle[candles=3,lit=true]"); p.set(-11, 1, -6, "pale_oak_stairs[facing=west]");
        // 水族墙：玻璃后两格深
        p.fill(-17, 1, -9, -15, 5, -3, "prismarine_bricks"); p.fill(-16, 5, -8, -15, 5, -4, "sea_lantern"); p.fill(-16, 1, -8, -15, 1, -4, "sand"); p.fill(-16, 2, -8, -15, 4, -4, "water"); p.fill(-14, 2, -8, -14, 4, -4, "glass"); p.ring(-14, 1, -9, -14, -3, CU); p.ring(-14, 5, -9, -14, -3, CU); p.fill(-14, 2, -9, -14, 4, -9, CU); p.fill(-14, 2, -3, -14, 4, -3, CU);
        p.set(-16, 2, -8, "tube_coral_block"); p.set(-16, 3, -8, "fire_coral[waterlogged=true]"); p.set(-15, 2, -7, "brain_coral[waterlogged=true]"); p.set(-16, 2, -6, "horn_coral_block"); p.set(-16, 3, -6, "tube_coral_fan[waterlogged=true]"); p.set(-15, 2, -5, "seagrass"); p.set(-16, 2, -4, "brain_coral_block"); p.set(-16, 3, -4, "bubble_coral[waterlogged=true]"); p.set(-15, 2, -4, "sea_pickle[pickles=3,waterlogged=true]"); p.set(-15, 2, -8, "seagrass"); p.set(-16, 2, -7, "seagrass"); p.set(-16, 2, -5, "fire_coral_fan[waterlogged=true]");
        Txt.shelf(p, -13, 2, -10, "east", "pale_oak", "tripwire_hook", "tripwire_hook", "tripwire_hook"); Txt.shelf(p, -13, 2, -2, "east", "pale_oak", "writable_book", "clock", "filled_map"); p.set(-13, 1, -10, "barrel[facing=up]"); p.set(-13, 1, -2, "barrel[facing=up]"); Txt.stand(p, -8, 1, -10, "east", "pale_oak", "black", false, "海湾酒店", "接待处");
    }
    /** 东侧客房楼梯：上到平台为止，双扇门关闭。 */
    static void stairs(Pen p) {
        p.fill(12, 1, -9, 13, 2, -4, Q); p.fill(11, 1, -9, 11, 1, -4, Q); for (int z = -8; z <= -5; z++) { p.set(10, 1, z, "pale_oak_stairs[facing=east]"); p.set(11, 2, z, "pale_oak_stairs[facing=east]"); p.fill(12, 2, z, 13, 2, z, "pale_oak_planks"); } for (int z : new int[]{-9, -4}) { p.set(10, 1, z, W); p.set(10, 2, z, "lantern"); p.set(11, 2, z, "pale_oak_fence"); p.fill(12, 3, z, 13, 3, z, "pale_oak_fence"); }
        Pen q = p.at(14, 0, -7).turn(1); Kit.door(q, 0, 3, 0, 2, "pale_oak", false); for (int z : new int[]{-8, -5}) { p.set(13, 5, z, Q + "_stairs[facing=east,half=top]"); p.set(13, 4, z, "end_rod[facing=west]"); } Txt.wall(p, 13, 5, -7, "west", "pale_oak", "black", true, "", "客房区域"); Txt.wall(p, 13, 5, -6, "west", "pale_oak", "black", true, "", "住客专用");
    }
    static void corners(Pen p) {
        for (int k : new int[]{-1, 1}) { int z = k < 0 ? -11 : -1, in = -k; String look = k < 0 ? "south" : "north"; Kit.rug(p, 7, Math.min(z, z + 2 * in), 11, Math.max(z, z + 2 * in), 1, "white", "light_blue"); Kit.sofa(p, 8, 10, 1, z, look, "cyan", "pale_oak"); p.set(9, 1, z + 2 * in, "pale_oak_trapdoor[facing=north,half=top]"); p.set(9, 2, z + 2 * in, "potted_blue_orchid"); Kit.plant(p, 13, 1, z, 1); Kit.plant(p, 6, 1, z, 2); }
        // 西北角书报架，西南角行李
        Kit.bookcase(p, -12, -10, 1, 2, -11); p.set(-9, 1, -11, W); p.set(-9, 2, -11, "potted_fern"); Kit.plant(p, -6, 1, -11, 1); p.set(-12, 1, -1, "chest[facing=north]"); p.set(-11, 1, -1, "barrel[facing=north]"); p.set(-11, 2, -1, "cyan_shulker_box"); p.set(-10, 1, -1, "orange_shulker_box"); Kit.plant(p, -6, 1, -1, 2);
    }
}
