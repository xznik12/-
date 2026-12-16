package kr.ecowild;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GuiListener implements Listener {
    private final EcoWild pl;
    private final Map<UUID, Long> last = new HashMap<>();

    public GuiListener(EcoWild pl) { this.pl = pl; }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder h = top.getHolder(false);
        if (!(h instanceof Gui g)) return;
        e.setCancelled(true); // 내 GUI 가 열려 있으면 어떤 클릭도 아이템을 움직이지 못한다 (shift/숫자키/더블클릭 포함)
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() != top) return;
        long now = System.currentTimeMillis();
        long cd = pl.getConfig().getLong("gui.click-cooldown-ms", 250);
        Long prev = last.get(p.getUniqueId());
        if (prev != null && now - prev < cd) return;
        last.put(p.getUniqueId(), now);
        g.onClick(e.getSlot(), e.getClick());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder(false) instanceof Gui) e.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) { last.remove(e.getPlayer().getUniqueId()); }
}
