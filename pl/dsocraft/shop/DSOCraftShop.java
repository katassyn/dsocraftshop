package pl.dsocraft.shop;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import pl.dsocraft.shop.libs.gson.Gson;
import pl.dsocraft.shop.libs.gson.JsonArray;
import pl.dsocraft.shop.libs.gson.JsonObject;

public class DSOCraftShop extends JavaPlugin implements Listener {
    private String apiUrl;
    private String apiKey;
    private int checkInterval;
    private boolean debug;
    private final Gson gson = new Gson();
    private final Map<String, String> itemMappings = new HashMap<String, String>();

    public void onEnable() {
        this.saveDefaultConfig();
        this.loadConfiguration();
        this.initializeItemMappings();
        this.startOrderChecker();
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getLogger().info("DSOCraft Shop has been enabled!");
    }

    public void onDisable() {
        this.getLogger().info("DSOCraft Shop has been disabled!");
    }

    private void loadConfiguration() {
        this.apiUrl = this.getConfig().getString("api.url", "https://dsocraft.pl/api/plugin.php");
        this.apiKey = this.getConfig().getString("api.key", "YOUR_API_KEY_HERE");
        this.checkInterval = this.getConfig().getInt("check-interval", 60);
        this.debug = this.getConfig().getBoolean("debug", false);
        if (this.apiKey.equals("YOUR_API_KEY_HERE") || this.apiKey.equals("f4658a6c0cc54704ddaec290893a79b28991377decca5ba1eea515a9839aff9c")) {
            this.getLogger().severe("API key not configured! Please set it in config.yml");
        }
    }

    private void initializeItemMappings() {
        this.itemMappings.put("andermant", "andermant");
        this.itemMappings.put("andermant_32", "andermant");
        this.itemMappings.put("andermant_64", "andermant");
        this.itemMappings.put("andermant_128", "andermant");
        this.itemMappings.put("premium_1", "premium_1d");
        this.itemMappings.put("premium_7", "premium_7d");
        this.itemMappings.put("premium_30", "premium_30d");
        this.itemMappings.put("deluxe_1", "deluxe_1d");
        this.itemMappings.put("deluxe_7", "deluxe_7d");
        this.itemMappings.put("deluxe_30", "deluxe_30d");
        this.itemMappings.put("class_reset", "class_reset");
    }

    private void startOrderChecker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                DSOCraftShop.this.checkPendingOrders();
            }
        }.runTaskTimerAsynchronously(this, 20L, (long)this.checkInterval * 20L);
    }

    private void checkPendingOrders() {
        try {
            String response = this.makeApiRequest("get_pending_orders");
            if (response == null) {
                return;
            }
            JsonObject jsonResponse = this.gson.fromJson(response, JsonObject.class);
            if (!jsonResponse.get("success").getAsBoolean()) {
                if (this.debug) {
                    this.getLogger().warning("API returned error: " + jsonResponse.get("error").getAsString());
                }
                return;
            }
            JsonArray orders = jsonResponse.getAsJsonArray("orders");
            for (int i = 0; i < orders.size(); ++i) {
                JsonObject order = orders.get(i).getAsJsonObject();
                this.processOrder(order);
            }
        } catch (Exception e) {
            this.getLogger().log(Level.SEVERE, "Error checking orders", e);
        }
    }

    private void processOrder(JsonObject order) {
        String playerName = order.get("player_name").getAsString();
        String orderId = order.get("order_id").getAsString();
        String itemType = order.get("item_type").getAsString();
        int orderId_db = order.get("id").getAsInt();
        String itemName = null;
        int amount = 1;
        
        if (itemType.equals("andermant")) {
            amount = order.get("amount").getAsInt();
            itemName = "andermant";
        } else if (itemType.equals("premium")) {
            int days = order.get("duration_days").getAsInt();
            itemName = "premium_" + days;
        } else if (itemType.equals("deluxe")) {
            int days = order.get("duration_days").getAsInt();
            itemName = "deluxe_" + days;
        } else if (itemType.equals("extras")) {
            itemName = "class_reset";
            amount = order.has("amount") && !order.get("amount").isJsonNull() ? order.get("amount").getAsInt() : 1;
        }
        
        String executableItemName = this.itemMappings.get(itemName);
        if (executableItemName == null) {
            this.getLogger().warning("Unknown item mapping for: " + itemName);
            return;
        }
        
        Player player = Bukkit.getPlayer(playerName);
        if (player != null && player.isOnline()) {
            this.deliverItem(player, executableItemName, amount, orderId, orderId_db);
        } else if (this.debug) {
            this.getLogger().info("Player " + playerName + " is offline, will retry later");
        }
    }

    private void deliverItem(Player player, String itemName, int amount, String orderId, int orderDbId) {
        Bukkit.getScheduler().runTask(this, () -> {
            try {
                String command = String.format("mm items give %s %s %d", player.getName(), itemName, amount);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                
                if (itemName.equals("class_reset")) {
                    player.sendMessage(ChatColor.GREEN + "§l[SHOP] §aYour Class Reset has been delivered!");
                    player.sendMessage(ChatColor.GRAY + "Use it to reset your character class!");
                } else {
                    player.sendMessage(ChatColor.GREEN + "§l[SHOP] §aYour purchase has been delivered!");
                    player.sendMessage(ChatColor.GRAY + "Order ID: " + orderId);
                }
                
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                this.markOrderDelivered(orderDbId, player.getUniqueId().toString());
                this.getLogger().info(String.format("Delivered order %s to player %s", orderId, player.getName()));
            } catch (Exception e) {
                this.getLogger().log(Level.SEVERE, "Error delivering item to " + player.getName(), e);
            }
        });
    }

    private void markOrderDelivered(int orderId, String playerUuid) {
        try {
            JsonObject data = new JsonObject();
            data.addProperty("order_id", orderId);
            data.addProperty("player_uuid", playerUuid);
            
            String response = this.makeApiRequest("mark_delivered", data.toString());
            if (response != null) {
                JsonObject jsonResponse = this.gson.fromJson(response, JsonObject.class);
                if (!jsonResponse.get("success").getAsBoolean()) {
                    this.getLogger().warning("Failed to mark order as delivered: " + jsonResponse.get("error").getAsString());
                }
            }
        } catch (Exception e) {
            this.getLogger().log(Level.SEVERE, "Error marking order as delivered", e);
        }
    }

    private String makeApiRequest(String action) {
        return this.makeApiRequest(action, null);
    }

    private String makeApiRequest(String action, String postData) {
        try {
            URL url = new URL(this.apiUrl + "?action=" + action);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setRequestProperty("X-API-Key", this.apiKey);
            connection.setRequestProperty("User-Agent", "DSOCraftShop/1.0");
            
            if (postData != null) {
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                
                try (OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream())) {
                    writer.write(postData);
                    writer.flush();
                }
            } else {
                connection.setRequestMethod("GET");
            }
            
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            
            if (responseCode != 200) {
                this.getLogger().warning("API request failed with code: " + responseCode);
                return null;
            }
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                
                return response.toString();
            }
        } catch (Exception e) {
            this.getLogger().log(Level.SEVERE, "Error making API request", e);
            return null;
        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("shop")) {
            if (!sender.hasPermission("dsocraft.shop.admin")) {
                sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
                return true;
            }
            
            if (args.length == 0) {
                sender.sendMessage(ChatColor.YELLOW + "DSOCraft Shop Commands:");
                sender.sendMessage(ChatColor.GRAY + "/shop check - Check pending orders");
                sender.sendMessage(ChatColor.GRAY + "/shop reload - Reload configuration");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("check")) {
                sender.sendMessage(ChatColor.GREEN + "Checking for pending orders...");
                Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
                    this.checkPendingOrders();
                    sender.sendMessage(ChatColor.GREEN + "Order check completed!");
                });
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reload")) {
                this.reloadConfig();
                this.loadConfiguration();
                sender.sendMessage(ChatColor.GREEN + "Configuration reloaded!");
                return true;
            }
        } else if (command.getName().equalsIgnoreCase("ranks")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
                return true;
            }
            
            Player player = (Player)sender;
            this.openRanksGUI(player);
            return true;
        }
        
        return false;
    }

    private void openRanksGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 9, ChatColor.DARK_PURPLE + "Available Ranks");
        
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < 9; ++i) {
            gui.setItem(i, filler);
        }
        
        ItemStack premiumItem = new ItemStack(Material.OAK_SIGN);
        ItemMeta premiumMeta = premiumItem.getItemMeta();
        premiumMeta.setDisplayName(ChatColor.GOLD + "Premium");
        
        ArrayList<String> premiumLore = new ArrayList<String>();
        premiumLore.add(ChatColor.GRAY + "Benefits:");
        premiumLore.add(ChatColor.YELLOW + "- +10% bonus experience");
        premiumLore.add(ChatColor.YELLOW + "- Access to Premium shop at Emilia with limited offers");
        premiumLore.add(ChatColor.YELLOW + "- Ability to search items in auction house by name /ah find \"name\"");
        premiumLore.add(ChatColor.YELLOW + "- Higher listing on auction house page");
        premiumLore.add(ChatColor.YELLOW + "- Access to /storage from anywhere");
        premiumLore.add(ChatColor.YELLOW + "- One-time refresh of daily/weekly/monthly quests");
        premiumLore.add(ChatColor.YELLOW + "- Additional Premium rewards for daily login");
        premiumMeta.setLore(premiumLore);
        premiumItem.setItemMeta(premiumMeta);
        
        ItemStack deluxeItem = new ItemStack(Material.DARK_OAK_SIGN);
        ItemMeta deluxeMeta = deluxeItem.getItemMeta();
        deluxeMeta.setDisplayName(ChatColor.RED + "Deluxe");
        
        ArrayList<String> deluxeLore = new ArrayList<String>();
        deluxeLore.add(ChatColor.GRAY + "Benefits:");
        deluxeLore.add(ChatColor.YELLOW + "- +20% bonus experience");
        deluxeLore.add(ChatColor.YELLOW + "- Access to Deluxe shop at Emilia with limited offers");
        deluxeLore.add(ChatColor.YELLOW + "- Ability to search items in auction house by name /ah find \"name\"");
        deluxeLore.add(ChatColor.YELLOW + "- Best listing on auction house page (at the very top)");
        deluxeLore.add(ChatColor.YELLOW + "- Access to /storage from anywhere");
        deluxeLore.add(ChatColor.YELLOW + "- Bonus /storage page");
        deluxeLore.add(ChatColor.YELLOW + "- Unlimited refreshes of daily/weekly/monthly quests!");
        deluxeLore.add(ChatColor.YELLOW + "- Special Deluxe rewards for daily login");
        deluxeLore.add(ChatColor.YELLOW + "- All Premium rank benefits");
        deluxeMeta.setLore(deluxeLore);
        deluxeItem.setItemMeta(deluxeMeta);
        
        gui.setItem(2, premiumItem);
        gui.setItem(6, deluxeItem);
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(ChatColor.DARK_PURPLE + "Available Ranks")) {
            event.setCancelled(true);
        }
    }
}