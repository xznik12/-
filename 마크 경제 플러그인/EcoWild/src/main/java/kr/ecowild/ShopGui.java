package kr.ecowild;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ShopGui extends Gui {
    private ShopManager.Category cat;
    private int page;
    private final Map<Integer, ShopManager.Category> menuSlots = new HashMap<>();
    private final Map<Integer, ShopManager.Product> itemSlots = new HashMap<>();

    public ShopGui(EcoWild pl, Player viewer) { super(pl, viewer, "&8[ &6상점 &8]"); }

    @Override
    protected void render() {
        fillBackground();
        menuSlots.clear(); itemSlots.clear();
        long bal = pl.econ.balance(viewer.getUniqueId());
        inv.setItem(49, Txt.icon(Material.GOLD_INGOT, "&6내 잔액", "&f" + Txt.money(Math.max(bal, 0))));
        if (cat == null) renderMenu(); else renderCategory();
    }

    private void renderMenu() {
        int i = 0;
        for (ShopManager.Category c : pl.shop.categories()) {
            int slot = 10 + (i / 7) * 9 + (i % 7);
            if (slot > 43) break;
            inv.setItem(slot, Txt.icon(c.icon, "&e" + c.name, "&7아이템 " + c.items.size() + "종", "&7클릭하여 열기"));
            menuSlots.put(slot, c);
            i++;
        }
        inv.setItem(45, Txt.icon(Material.BARRIER, "&c닫기"));
    }

    private void renderCategory() {
        Map<String, Long> sold = pl.shop.soldToday(viewer.getUniqueId());
        for (ShopManager.Product p : cat.items) {
            if (p.page != page + 1) continue;
            ItemStack it = new ItemStack(p.mat);
            ItemMeta im = it.getItemMeta();
            List<Component> lore = new ArrayList<>();
            lore.add(Txt.c(" "));
            lore.add(p.buy >= 0
                ? Txt.c("&a구매가: &f" + Txt.money(p.buy) + " &7(좌클릭 1개 / Shift+좌클릭 " + p.mat.getMaxStackSize() + "개)")
                : Txt.c("&8구매 불가"));
            lore.add(p.sell >= 0
                ? Txt.c("&c판매가: &f" + Txt.money(p.sell) + " &7(우클릭 1개 / Shift+우클릭 전체)")
                : Txt.c("&8판매 불가"));
            if (p.sell >= 0 && p.limit >= 0)
                lore.add(Txt.c("&7오늘 판매량: &f" + sold.getOrDefault(p.mat.name(), 0L) + " / " + p.limit + "개"));
            im.lore(lore);
            it.setItemMeta(im);
            inv.setItem(p.slot, it);
            itemSlots.put(p.slot, p);
        }
        inv.setItem(45, page == 0 ? Txt.icon(Material.ARROW, "&c뒤로가기", "&7카테고리 선택으로")
                                  : Txt.icon(Material.ARROW, "&e이전 페이지", "&7" + page + " / " + cat.pages));
        if (page < cat.pages - 1) inv.setItem(53, Txt.icon(Material.ARROW, "&e다음 페이지", "&7" + (page + 2) + " / " + cat.pages));
        inv.setItem(48, Txt.icon(cat.icon, "&e" + cat.name, "&7페이지 " + (page + 1) + " / " + cat.pages));
    }

    @Override
    public void onClick(int slot, ClickType type) {
        if (cat == null) {
            if (slot == 45) { viewer.closeInventory(); return; }
            ShopManager.Category c = menuSlots.get(slot);
            if (c != null) { cat = c; page = 0; render(); }
            return;
        }
        if (slot == 45) { if (page == 0) cat = null; else page--; render(); return; }
        if (slot == 53) { if (page < cat.pages - 1) { page++; render(); } return; }
        ShopManager.Product p = itemSlots.get(slot);
        if (p == null) return;
        switch (type) {
            case LEFT -> pl.shop.buy(viewer, p, 1);
            case SHIFT_LEFT -> pl.shop.buy(viewer, p, p.mat.getMaxStackSize());
            case RIGHT -> pl.shop.sell(viewer, p, false);
            case SHIFT_RIGHT -> pl.shop.sell(viewer, p, true);
            default -> { return; }
        }
        render();
    }
}
