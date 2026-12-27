package ru.clanplugin.gui;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import ru.clanplugin.ClanPlugin;

import java.lang.reflect.Method;
import java.util.Locale;

/** Keys match assets/clan/items. Legacy IDs are stable across releases. */
public enum ClanIcon {
    CREST(78101, Material.GOLD_NUGGET),
    MEMBERS(78102, Material.NAME_TAG),
    TREASURY(78103, Material.GOLD_INGOT),
    SHOP(78104, Material.MINECART),
    UPGRADES(78105, Material.EXPERIENCE_BOTTLE),
    PVP_ON(78106, Material.RED_DYE),
    PVP_OFF(78107, Material.GREEN_DYE),
    HOMES(78108, Material.BRICK),
    TROPHY(78109, Material.DIAMOND),
    GLOW(78110, Material.GLOW_INK_SAC),
    KEY(78111, Material.TRIPWIRE_HOOK),
    DISBAND(78112, Material.GUNPOWDER),
    EXIT(78113, Material.OAK_DOOR),
    BACK(78114, Material.ARROW),
    CHAT(78115, Material.BOOK),
    BUFF(78116, Material.BLAZE_POWDER);

    private static final Method SET_MODEL = findSetter();
    private final int modelId;
    private final Material material;

    ClanIcon(int modelId, Material material) {
        this.modelId = modelId;
        this.material = material;
    }

    public Material material() { return material; }

    // Keep the plugin loadable on Paper 1.21.1, which predates ItemMeta#setItemModel.
    private static Method findSetter() {
        try {
            return ItemMeta.class.getMethod("setItemModel", NamespacedKey.class);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    public void apply(ItemMeta meta) {
        if (!ClanPlugin.getInstance().getConfig().getBoolean("plugin.custom-icons", true)) return;
        if (SET_MODEL == null) {
            meta.setCustomModelData(modelId);
            return;
        }
        try {
            SET_MODEL.invoke(meta, new NamespacedKey("clan", name().toLowerCase(Locale.ROOT)));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot set clan model " + name(), e);
        }
    }
}
