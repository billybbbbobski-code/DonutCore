package dev.donutcore;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** /shop (GUI) and /sell [all] */
public final class Shop implements CommandExecutor {
    record Category(String key, String name, Material icon, Map<Material, Double> items) {}

    private final DonutCore plugin;
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final Map<Material, Double> prices = new HashMap<>();
    private double sellRatio;

    public Shop(DonutCore plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        FileConfiguration cfg = plugin.getConfig();
        sellRatio = cfg.getDouble("shop.sell-ratio", 0.5);
        ConfigurationSection cs = cfg.getConfigurationSection("shop.categories");
        if (cs == null) return;
        for (String key : cs.getKeys(false)) {
            ConfigurationSection c = cs.getConfigurationSection(key);
            if (c == null) continue;
            Material icon = Material.matchMaterial(c.getString("icon", "CHEST"));
            Map<Material, Double> items = new LinkedHashMap<>();
            ConfigurationSection is = c.getConfigurationSection("items");
            if (is != null) for (String k : is.getKeys(false)) {
                Material m = Material.matchMaterial(k);
                if (m == null || !m.isItem()) {
                    plugin.getLogger().warning("Shop: unknown item " + k);
                    continue;
                }
                items.put(m, is.getDouble(k));
                prices.putIfAbsent(m, is.getDouble(k));
            }
            categories.put(key, new Category(key, c.getString("name", key), icon == null ? Material.CHEST : icon, items));
        }
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (!(s instanceof Player p)) {
            s.sendMessage("Players only.");
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("shop")) new MainMenu().open(p);
        else sell(p, a.length > 0 && a[0].equalsIgnoreCase("all"));
        return true;
    }

    private void sell(Player p, boolean all) {
        PlayerInventory inv = p.getInventory();
        double total = 0;
        int count = 0;
        if (all) {
            for (int i = 0; i < 36; i++) {
                ItemStack it = inv.getItem(i);
                if (it == null || it.hasItemMeta()) continue;
                Double price = prices.get(it.getType());
                if (price == null) continue;
                total += price * sellRatio * it.getAmount();
                count += it.getAmount();
                inv.setItem(i, null);
            }
        } else {
            ItemStack it = inv.getItemInMainHand();
            Double price = it.getType().isAir() || it.hasItemMeta() ? null : prices.get(it.getType());
            if (price != null) {
                total = price * sellRatio * it.getAmount();
                count = it.getAmount();
                inv.setItemInMainHand(null);
            }
        }
        if (count == 0) {
            Util.msg(p, "&cNothing sellable. Hold a shop item, or use &f/sell all&c.");
            return;
        }
        total = Util.round(total);
        plugin.store.add(p.getUniqueId(), total);
        Util.msg(p, "&aSold &f" + count + " &aitem(s) for &f" + Util.money(total) + "&a.");
    }

    private void buy(Player p, Material m, int amount, double each) {
        double total = Util.round(each * amount);
        if (!plugin.store.take(p.getUniqueId(), total)) {
            Util.msg(p, "&cYou need &f" + Util.money(total) + "&c (you have " + Util.money(plugin.store.bal(p.getUniqueId())) + ").");
            return;
        }
        Store.hand(p, new ItemStack(m, amount));
        Util.msg(p, "&aBought &f" + amount + "x " + Util.pretty(m) + " &afor &f" + Util.money(total) + "&a.");
    }

    // ---------- menus ----------
    private final class MainMenu extends Menu {
        MainMenu() {
            super(4, Util.c("&8Shop"));
            int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
            int i = 0;
            for (Category c : categories.values()) {
                if (i >= slots.length) break;
                set(slots[i++], Util.icon(c.icon(), c.name(), "&7" + c.items().size() + " items", "", "&eClick to open"),
                        e -> new CategoryMenu(c).open((Player) e.getWhoClicked()));
            }
        }
    }

    private final class CategoryMenu extends Menu {
        CategoryMenu(Category cat) {
            super(6, Util.c("&8Shop &7» ").append(Util.c(cat.name())));
            int slot = 0;
            for (Map.Entry<Material, Double> en : cat.items().entrySet()) {
                if (slot >= 45) break;
                Material m = en.getKey();
                double price = en.getValue();
                set(slot++, Util.icon(m, "&f" + Util.pretty(m),
                        "&7Price: &a" + Util.money(price) + " &7each",
                        "",
                        "&eLeft click: &fbuy 1",
                        "&eRight click: &fbuy 16",
                        "&eShift click: &fbuy 64"), e -> {
                    ClickType t = e.getClick();
                    int amt = t.isShiftClick() ? 64 : t == ClickType.RIGHT ? 16 : 1;
                    buy((Player) e.getWhoClicked(), m, amt, price);
                });
            }
            set(49, Util.icon(Material.ARROW, "&eBack"), e -> new MainMenu().open((Player) e.getWhoClicked()));
        }
    }
}
