package me.totemsmp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TotemManager {

    private final TotemSMP plugin;
    private final NamespacedKey key;
    private final File file;
    private final Map<String, TotemData> totems = new LinkedHashMap<>();
    private final Set<String> started = new HashSet<>();
    private final Random random = new Random();
    // Pop ke baad 1 tick tak sync ruka rahe, taaki totem usi haath me aaye
    final Set<UUID> popping = new HashSet<>();

    public TotemManager(TotemSMP plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "totem_id");
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    public Collection<TotemData> all() { return totems.values(); }

    public TotemData get(String id) { return id == null ? null : totems.get(id); }

    public String idOf(ItemStack item) {
        if (item == null || item.getType() != Material.TOTEM_OF_UNDYING || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public boolean isTotem(ItemStack item) { return idOf(item) != null; }

    public ItemStack createItem(TotemData data) {
        ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(data.type.title, NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Cracks: " + data.cracks.size() + "/" + data.type.maxCracks(),
                NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        CustomModelDataComponent model = meta.getCustomModelDataComponent();
        model.setFloats(List.of((float) data.type.modelData));
        meta.setCustomModelDataComponent(model);
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, data.id);
        item.setItemMeta(meta);
        return item;
    }

    // Special aur God sirf ek hi ho sakta hai, common baar baar
    public TotemData give(Player player, TotemType type) {
        TotemData data = null;
        if (type.group != TotemType.Group.COMMON) {
            data = totems.values().stream().filter(t -> t.type == type).findFirst().orElse(null);
        }
        if (data == null) {
            data = new TotemData(UUID.randomUUID().toString(), type, player.getUniqueId());
            totems.put(data.id, data);
        }
        data.owner = player.getUniqueId();
        save();
        Bukkit.getOnlinePlayers().forEach(this::sync);
        return data;
    }

    public void giveStarter(Player player) {
        if (!started.add(player.getUniqueId().toString())) return;

        List<TotemType> free = new ArrayList<>();
        for (TotemType t : TotemType.values()) {
            if (t.group == TotemType.Group.SPECIAL && totems.values().stream().noneMatch(d -> d.type == t)) {
                free.add(t);
            }
        }
        // Jab tak special bache hai tab tak special, uske baad common
        TotemType type = free.isEmpty()
                ? (random.nextBoolean() ? TotemType.SPEED : TotemType.HEART)
                : free.get(random.nextInt(free.size()));
        give(player, type);
        player.sendMessage(Component.text("Tumhe mila: " + type.title, NamedTextColor.GREEN));
    }

    // Inventory ko data ke hisaab se theek karta hai (duplicate hatao, gayab wapas do)
    public void sync(Player player) {
        if (player.isDead() || popping.contains(player.getUniqueId())) return;
        Set<String> seen = new HashSet<>();
        PlayerInventory inv = player.getInventory();
        clean(player, inv, seen);

        ItemStack cursor = player.getItemOnCursor();
        String cursorId = idOf(cursor);
        if (cursorId != null && !keep(player, cursorId, seen)) player.setItemOnCursor(null);

        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getType() == InventoryType.CRAFTING) clean(player, top, seen);

        for (TotemData data : totems.values()) {
            if (data.owner.equals(player.getUniqueId()) && !seen.contains(data.id)) {
                inv.addItem(createItem(data)); // inventory full ho to agle second phir try
            }
        }
    }

    private boolean keep(Player player, String id, Set<String> seen) {
        TotemData data = totems.get(id);
        return data != null && data.owner.equals(player.getUniqueId()) && seen.add(id);
    }

    private void clean(Player player, Inventory inv, Set<String> seen) {
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            String id = idOf(item);
            if (id == null) continue;
            if (!keep(player, id, seen)) {
                inv.setItem(i, null);
                continue;
            }
            ItemStack fresh = createItem(totems.get(id));
            if (!item.isSimilar(fresh)) inv.setItem(i, fresh);
        }
    }

    public void addCrack(TotemData data, Player victim, Player killer) {
        if (killer != null && killer.equals(victim)) killer = null;
        if (killer == null && !plugin.getConfig().getBoolean("crack-without-player")) return;

        data.cracks.add(killer == null ? "" : killer.getUniqueId().toString());
        victim.sendMessage(Component.text(data.type.title + " pe crack! " + data.cracks.size()
                + "/" + data.type.maxCracks(), NamedTextColor.RED));

        if (data.cracks.size() >= data.type.maxCracks()) {
            UUID winner = data.topCracker();
            data.cracks.clear();
            if (winner != null) {
                data.owner = winner;
                String name = Bukkit.getOfflinePlayer(winner).getName();
                Bukkit.broadcast(Component.text(victim.getName() + " ka " + data.type.title
                        + " toot kar " + name + " ke paas chala gaya!", NamedTextColor.LIGHT_PURPLE));
            }
        }
        save();
    }

    private void load() {
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        started.addAll(yml.getStringList("started"));
        ConfigurationSection section = yml.getConfigurationSection("totems");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            TotemData data = new TotemData(id,
                    TotemType.valueOf(section.getString(id + ".type")),
                    UUID.fromString(section.getString(id + ".owner")));
            data.cracks.addAll(section.getStringList(id + ".cracks"));
            totems.put(id, data);
        }
    }

    public void save() {
        YamlConfiguration yml = new YamlConfiguration();
        yml.set("started", new ArrayList<>(started));
        for (TotemData d : totems.values()) {
            yml.set("totems." + d.id + ".type", d.type.name());
            yml.set("totems." + d.id + ".owner", d.owner.toString());
            yml.set("totems." + d.id + ".cracks", d.cracks);
        }
        try {
            yml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("data.yml save nahi hua: " + e.getMessage());
        }
    }
}
