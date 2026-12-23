package lobby;

import com.google.gson.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;

/** 生物群系着色。 */
final class Tint {
    static final int GRASS = 1, FOLIAGE = 2, BIRCH = 3, SPRUCE = 4, LILY = 5, DRY = 6, WATERC = 7, STEM = 8;
    static float[][] grass, foliage, water;
    static int mode(String n) {
        return switch (n) {
            case "grass_block", "short_grass", "fern", "tall_grass", "large_fern", "sugar_cane", "bush", "potted_fern", "pink_petals", "wildflowers" -> GRASS;
            case "oak_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "vine" -> FOLIAGE;
            case "birch_leaves" -> BIRCH; case "spruce_leaves" -> SPRUCE; case "lily_pad" -> LILY; case "leaf_litter" -> DRY;
            case "water_cauldron" -> WATERC; case "attached_melon_stem", "attached_pumpkin_stem", "melon_stem", "pumpkin_stem" -> STEM;
            default -> 0; };
    }
    static float[] hex(int c) { return new float[]{Models.lin(c >> 16 & 255), Models.lin(c >> 8 & 255), Models.lin(c & 255)}; }
    static final float[] ONE = {1, 1, 1}, B = hex(0x80A755), S = hex(0x619961), L = hex(0x208030), D = hex(0xA5743B), ST = hex(0xE0C71C);
    static void load(Path root) throws Exception {
        int n = G.BIOMES.size(); grass = new float[n][]; foliage = new float[n][]; water = new float[n][];
        BufferedImage g = ImageIO.read(root.resolve("assets/minecraft/textures/colormap/grass.png").toFile()), f = ImageIO.read(root.resolve("assets/minecraft/textures/colormap/foliage.png").toFile());
        for (int i = 0; i < n; i++) {
            JsonObject o = JsonParser.parseString(Files.readString(root.resolve("data/minecraft/worldgen/biome/" + G.BIOMES.get(i) + ".json"))).getAsJsonObject(), e = o.getAsJsonObject("effects");
            double t = G.clamp(o.get("temperature").getAsDouble(), 0, 1), d = G.clamp(o.get("downfall").getAsDouble(), 0, 1) * t; int x = (int) ((1 - t) * 255), y = (int) ((1 - d) * 255);
            grass[i] = e.has("grass_color") ? hex(Integer.decode(e.get("grass_color").getAsString())) : hex(g.getRGB(x, y)); foliage[i] = e.has("foliage_color") ? hex(Integer.decode(e.get("foliage_color").getAsString())) : hex(f.getRGB(x, y)); water[i] = hex(Integer.decode(e.get("water_color").getAsString()));
        }
    }
    static float[] color(int mode, int biome) {
        return switch (mode) { case GRASS -> grass[biome]; case FOLIAGE -> foliage[biome]; case BIRCH -> B; case SPRUCE -> S; case LILY -> L; case DRY -> D; case WATERC -> water[biome]; case STEM -> ST; default -> ONE; };
    }
}
