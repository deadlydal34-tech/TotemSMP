package me.totemsmp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class TotemListener implements Listener {

    private final TotemSMP plugin;
    private final TotemManager manager;

    public TotemListener(TotemSMP plugin, TotemManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            manager.giveStarter(p);
            manager.sync(p);
        }, 20L);
    }

    // ---------- TOTEM POP ----------
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPop(EntityResurrectEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        EquipmentSlot hand = e.getHand();
        if (hand == null) return;
        TotemData data = manager.get(manager.idOf(p.getInventory().getItem(hand)));
        if (data == null) return;

        manager.popping.add(p.getUniqueId());
        manager.addCrack(data, p, p.getKiller());

        // Vanilla totem ko kha jata hai, isliye 1 tick baad wapas rakhte hai
        Bukkit.getScheduler().runTask(plugin, () -> {
            manager.popping.remove(p.getUniqueId());
            if (!p.isOnline() || p.isDead()) return;
            if (data.owner.equals(p.getUniqueId()) && p.getInventory().getItem(hand).getType() == Material.AIR) {
                p.getInventory().setItem(hand, manager.createItem(data));
            }
            Bukkit.getOnlinePlayers().forEach(manager::sync);
        });
    }

    // ---------- DROP / CHEST BAND ----------
    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        e.getDrops().removeIf(manager::isTotem); // respawn ke baad sync wapas dega
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (manager.isTotem(e.getItemDrop().getItemStack())) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        ItemStack current = e.getCurrentItem();
        ItemStack cursor = e.getCursor();
        // bundle me daalna band
        if ((manager.isTotem(current) && isBundle(cursor)) || (manager.isTotem(cursor) && isBundle(current))) {
            e.setCancelled(true);
            return;
        }
        Inventory top = e.getView().getTopInventory();
        if (top.getType() == InventoryType.CRAFTING) return; // apni inventory

        boolean inTop = e.getRawSlot() >= 0 && e.getRawSlot() < top.getSize();
        if (inTop) {
            boolean hotbar = e.getClick() == ClickType.NUMBER_KEY
                    && manager.isTotem(e.getWhoClicked().getInventory().getItem(e.getHotbarButton()));
            boolean offhand = e.getClick() == ClickType.SWAP_OFFHAND
                    && manager.isTotem(e.getWhoClicked().getInventory().getItemInOffHand());
            if (manager.isTotem(cursor) || manager.isTotem(current) || hotbar || offhand) e.setCancelled(true);
        } else if (e.isShiftClick() && manager.isTotem(current)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!manager.isTotem(e.getOldCursor())) return;
        Inventory top = e.getView().getTopInventory();
        if (top.getType() == InventoryType.CRAFTING) return;
        if (e.getRawSlots().stream().anyMatch(s -> s < top.getSize())) e.setCancelled(true);
    }

    @EventHandler
    public void onEntity(PlayerInteractEntityEvent e) {
        Entity target = e.getRightClicked();
        if (!(target instanceof ItemFrame) && !(target instanceof Allay)) return;
        if (manager.isTotem(e.getPlayer().getInventory().getItem(e.getHand()))) e.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        if (manager.isTotem(e.getPlayerItem())) e.setCancelled(true);
    }

    @EventHandler
    public void onBlock(PlayerInteractEvent e) {
        Block b = e.getClickedBlock();
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || b == null || !manager.isTotem(e.getItem())) return;
        if (b.getType() == Material.DECORATED_POT || b.getType().name().endsWith("_SHELF")) {
            e.setUseInteractedBlock(Event.Result.DENY);
        }
    }

    private boolean isBundle(ItemStack item) {
        return item != null && item.getType().name().endsWith("BUNDLE");
    }
}
