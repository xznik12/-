package kr.ecowild;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** 모든 GUI 공통 기반. 클릭은 전부 취소되며 onClick 에서만 처리된다. */
public abstract class Gui implements InventoryHolder {
    protected final EcoWild pl;
    protected final Player viewer;
    protected final Inventory inv;

    protected Gui(EcoWild pl, Player viewer, String title) {
        this.pl = pl;
        this.viewer = viewer;
        this.inv = Bukkit.createInventory(this, 54, Txt.c(title));
    }

    @Override public Inventory getInventory() { return inv; }

    public void open() { render(); viewer.openInventory(inv); }

    protected abstract void render();
    public abstract void onClick(int slot, ClickType type);

    protected void fillBackground() {
        inv.clear();
        Material m = Material.matchMaterial(pl.getConfig().getString("gui.filler-material", "GRAY_STAINED_GLASS_PANE"));
        if (m == null || m.isAir()) return;
        ItemStack g = Txt.icon(m, " ");
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, g);
    }
}
