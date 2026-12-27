package ru.clanplugin.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import ru.clanplugin.clan.Clan;

/** Server-side identity of a single open menu. Titles and player items are not identifiers. */
public final class ClanInventory implements InventoryHolder {
    public enum Kind { MAIN, MEMBERS, PERMISSIONS, HOMES, SHOP, UPGRADES, TOP, BUFF, GLOW, GLOWCOLOR }

    private final Kind kind;
    private final Clan clan;
    private final int shopLevel;
    private final Inventory inventory;

    private ClanInventory(Kind kind, Clan clan, int size, Component title) {
        this.kind = kind;
        this.clan = clan;
        this.shopLevel = clan == null ? 0 : clan.getShopLevel();
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    public static Inventory create(Kind kind, Clan clan, int size, Component title) {
        return new ClanInventory(kind, clan, size, title).getInventory();
    }

    public Kind kind() { return kind; }

    public boolean isCurrent(Clan current) {
        return kind == Kind.TOP || (clan == current && (kind != Kind.SHOP || shopLevel == current.getShopLevel()));
    }

    @Override
    public Inventory getInventory() { return inventory; }
}
