package rides.plugin;

import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import rides.core.Ground;
import java.lang.invoke.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

/** 在服务器世界里生成与移动实体。所有实体都不写入存档。 */
final class WorldStage implements Stage {
    static final String TAG = "hubecraft_rides";
    /** 展示实体最远多少格可见；客户端的可见距离为 VIEW×64 格。 */
    static final int RANGE = 256; static final float VIEW = RANGE / 64f;

    private final JavaPlugin plugin; private final World world; private final NamespacedKey riding; private final Team calm;
    private final Set<UUID> bare = new HashSet<>(); private final List<Entity> models = new ArrayList<>(), blocks = new ArrayList<>(); private List<Player> players = List.of(); private int tick = -1;
    private Object spigot; private Field range; private MethodHandle handle, setPos;

    WorldStage(JavaPlugin plugin, World world) {
        this.plugin = plugin; this.world = world; riding = new NamespacedKey(plugin, "riding");
        for (Entity e : world.getEntities()) if (e.getScoreboardTags().contains(TAG)) e.remove();
        Scoreboard b = plugin.getServer().getScoreboardManager().getMainScoreboard(); Team old = b.getTeam(TAG); if (old != null) old.unregister(); calm = b.registerNewTeam(TAG); calm.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        // 接口没有提供的两项：展示实体的发送距离（默认 128 格），以及不带事件地移动载人的实体
        try { Object level = world.getClass().getMethod("getHandle").invoke(world); spigot = level.getClass().getField("spigotConfig").get(level); range = spigot.getClass().getField("displayTrackingRange"); }
        catch (ReflectiveOperationException e) { range = null; plugin.getLogger().warning("无法调整展示实体的发送距离，载具在远处可能看不到：" + e); }
        try {
            Class<?> c = world.getClass().getClassLoader().loadClass("org.bukkit.craftbukkit.entity.CraftEntity"), n = world.getClass().getClassLoader().loadClass("net.minecraft.world.entity.Entity"); MethodHandles.Lookup l = MethodHandles.publicLookup();
            handle = l.unreflect(c.getMethod("getHandle")).asType(MethodType.methodType(Object.class, Entity.class)); setPos = l.unreflect(n.getMethod("setPos", double.class, double.class, double.class)).asType(MethodType.methodType(void.class, Object.class, double.class, double.class, double.class));
        } catch (ReflectiveOperationException e) { handle = null; plugin.getLogger().warning("改用普通传送移动载具：" + e); }
        for (Player p : world.getPlayers()) pack(p, p.getResourcePackStatus());
    }
    void close() { calm.unregister(); }

    // ---------- 玩家 ----------
    @Override public List<Player> players() { int t = plugin.getServer().getCurrentTick(); if (t != tick) { tick = t; players = world.getPlayers(); } return players; }
    @Override public boolean seen(Vector3d at) {
        double r = Math.min(world.getViewDistance() * 16, RANGE); for (Player p : players()) if (Math.hypot(p.getX() - at.x, p.getZ() - at.z) < r) return world.isChunkLoaded(Ground.cell(at.x) >> 4, Ground.cell(at.z) >> 4); return false;
    }
    @Override public boolean plain() { return !bare.isEmpty(); }

    /** 按资源包状态决定玩家看到模型还是简化外形。server.properties 没有配置资源包时，视为玩家已自行安装。 */
    void pack(Player p, Status s) {
        boolean no = plugin.getServer().getServerResourcePack() != null && s != Status.SUCCESSFULLY_LOADED; if (!(no ? bare.add(p.getUniqueId()) : bare.remove(p.getUniqueId()))) return;
        for (Entity e : models) if (no) p.hideEntity(plugin, e); else p.showEntity(plugin, e); for (Entity e : blocks) if (no) p.showEntity(plugin, e); else p.hideEntity(plugin, e);
    }
    void quit(Player p) { bare.remove(p.getUniqueId()); }

    @Override public void send(Player p, Settings.Spot to) { p.setFallDistance(0); p.teleport(new Location(world, to.x(), to.y(), to.z(), to.yaw(), 0)); }
    @Override public void mark(Player p, boolean on) {
        if (on) p.getPersistentDataContainer().set(riding, PersistentDataType.BYTE, (byte) 1); else p.getPersistentDataContainer().remove(riding);
        Team t = calm.getScoreboard().getEntryTeam(p.getName()); if (on && t == null) calm.addEntry(p.getName()); else if (!on && calm.equals(t)) calm.removeEntry(p.getName());
    }
    /** 上次乘坐时服务器中断，玩家还停在载具的位置。 */
    boolean stranded(Player p) { return p.getPersistentDataContainer().has(riding, PersistentDataType.BYTE) && p.getWorld().equals(world); }

    // ---------- 实体 ----------
    private <T extends Entity> T spawn(Class<T> type, Vector3d at, Consumer<T> f) {
        Integer old = null; try { if (range != null) { old = range.getInt(spigot); range.setInt(spigot, Math.max(old, RANGE)); } } catch (IllegalAccessException e) { range = null; }
        try { return world.spawn(new Location(world, at.x, at.y, at.z), type, e -> { e.setPersistent(false); e.addScoreboardTag(TAG); f.accept(e); }); }
        finally { if (old != null) try { range.setInt(spigot, old); } catch (IllegalAccessException e) { range = null; } }
    }
    @Override public Entity display(String look, Vector3d at, Transformation t, int steps, double width, double height) {
        boolean model = look.startsWith("model:"); String name = look.substring(6); Consumer<Display> f = d -> { d.setTransformation(t); d.setTeleportDuration(steps); d.setInterpolationDuration(steps); d.setViewRange(VIEW); d.setDisplayWidth((float) width); d.setDisplayHeight((float) height); }; Entity e;
        if (model) e = spawn(ItemDisplay.class, at, d -> { f.accept(d); d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED); d.setItemStack(item(name)); });
        else { BlockData b = plugin.getServer().createBlockData(name); e = spawn(BlockDisplay.class, at, d -> { f.accept(d); d.setBlock(b); d.setVisibleByDefault(false); }); }
        List<Entity> l = model ? models : blocks; if (l.size() > 64) l.removeIf(o -> !o.isValid()); l.add(e);
        for (Player p : players()) if (bare.contains(p.getUniqueId())) { if (model) p.hideEntity(plugin, e); else p.showEntity(plugin, e); } return e;
    }
    private static ItemStack item(String model) { ItemStack i = ItemStack.of(Material.PAPER); i.editMeta(m -> m.setItemModel(new NamespacedKey("hubecraft", model))); return i; }
    @Override public void look(Entity e, String model) { ((ItemDisplay) e).setItemStack(item(model)); }
    @Override public Entity chair(Vector3d at, int steps) { return spawn(ItemDisplay.class, at, d -> d.setTeleportDuration(steps)); }
    @Override public Entity touch(Vector3d at, double width, double height) { return spawn(Interaction.class, at, d -> { d.setInteractionWidth((float) width); d.setInteractionHeight((float) height); d.setResponsive(true); }); }
    @Override public void move(Entity e, Vector3d at) {
        if (handle != null) try { setPos.invokeExact((Object) handle.invokeExact(e), at.x, at.y, at.z); return; } catch (Throwable t) { handle = null; plugin.getLogger().warning("改用普通传送移动载具：" + t); }
        e.teleport(new Location(world, at.x, at.y, at.z));
    }
    @Override public void morph(Entity e, Transformation t) { Display d = (Display) e; d.setInterpolationDelay(0); d.setTransformation(t); }
    @Override public void sound(Vector3d at, String key, double volume, double pitch) { world.playSound(new Location(world, at.x, at.y, at.z), key, SoundCategory.AMBIENT, (float) volume, (float) pitch); }

    // ---------- 方块 ----------
    @Override public double sight(int x, int y, int z) { BoundingBox b = world.getBlockAt(x, y, z).getBoundingBox(); return b.getHeight() == 0 ? Double.NaN : b.getMaxY(); }
    @Override public List<double[]> boxes(int x, int y, int z) {
        if (y < world.getMinHeight() || y >= world.getMaxHeight() || !world.isChunkLoaded(x >> 4, z >> 4)) return List.of(); List<double[]> l = new ArrayList<>();
        for (BoundingBox b : world.getBlockAt(x, y, z).getCollisionShape().getBoundingBoxes()) l.add(new double[]{x + b.getMinX(), y + b.getMinY(), z + b.getMinZ(), x + b.getMaxX(), y + b.getMaxY(), z + b.getMaxZ()}); return l;
    }
}
