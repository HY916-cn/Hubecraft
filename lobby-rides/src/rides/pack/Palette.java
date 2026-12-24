package rides.pack;

/** 与地图里混凝土、羊毛一致的十六色。 */
final class Palette {
    static int concrete(String c) {
        return switch (c) { case "red" -> 0xa3282a; case "orange" -> 0xe06a14; case "yellow" -> 0xf0b323; case "lime" -> 0x64a826; case "cyan" -> 0x1b7f8e; case "blue" -> 0x36449c; case "light_blue" -> 0x2f8fc8; case "purple" -> 0x6f33a3; case "magenta" -> 0xad3ca2; case "pink" -> 0xd87096; default -> throw new IllegalArgumentException(c); };
    }
    static int wool(String c) {
        return switch (c) { case "red" -> 0xb02e28; case "orange" -> 0xee7a1c; case "yellow" -> 0xf7c62e; case "white" -> 0xf1f0ea; case "cyan" -> 0x178f97; case "light_blue" -> 0x46b2da; case "lime" -> 0x78bd26; case "blue" -> 0x3a45a4; default -> throw new IllegalArgumentException(c); };
    }
}
