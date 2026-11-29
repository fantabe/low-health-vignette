package com.github.fantabe.lowhealthvignette;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.WorldBorder;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class LowHealthVignette extends JavaPlugin implements Listener {
    private static final double PEAK_HEALTH = 2.0;
    private static final long UPDATE_INTERVAL_TICKS = 2L;

    private final Map<UUID, WorldBorder> activeBorders = new HashMap<>();
    private double startHealthFraction;
    private double maxIntensity;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::updatePlayers, 1L, UPDATE_INTERVAL_TICKS);
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            clearEffect(player);
        }
        activeBorders.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            return false;
        }

        reloadConfig();
        loadSettings();
        updatePlayers();
        sender.sendMessage("저체력 화면 효과 설정을 다시 읽었습니다.");
        return true;
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        clearEffect(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        activeBorders.remove(event.getPlayer().getUniqueId());
    }

    private void loadSettings() {
        startHealthFraction = readPercentage("start-health-percent", 50.0, Math.nextUp(0.0));
        maxIntensity = readPercentage("max-intensity-percent", 100.0, 0.0);
    }

    private double readPercentage(String key, double defaultValue, double minimum) {
        Object value = getConfig().get(key);
        if (value instanceof Number number) {
            double percent = number.doubleValue();
            if (percent >= minimum && percent <= 100.0) {
                return percent / 100.0;
            }
        }

        getLogger().warning("설정 '" + key + "'의 값이 유효하지 않아 기본값 " + defaultValue + "%를 사용합니다.");
        return defaultValue / 100.0;
    }

    private void updatePlayers() {
        for (Player player : getServer().getOnlinePlayers()) {
            updatePlayer(player);
        }
    }

    private void updatePlayer(Player player) {
        double intensity = getIntensity(player);
        if (intensity <= 0.0) {
            clearEffect(player);
            return;
        }

        UUID playerId = player.getUniqueId();
        WorldBorder personalBorder = activeBorders.get(playerId);
        WorldBorder visibleBorder = player.getWorldBorder();
        if (visibleBorder != personalBorder) {
            activeBorders.remove(playerId);
            personalBorder = null;
            if (visibleBorder != null) {
                return;
            }
        }

        WorldBorder worldBorder = player.getWorld().getWorldBorder();
        Location center = worldBorder.getCenter();
        double size = worldBorder.getSize();
        Location position = player.getLocation();
        double distance = distanceToBorder(position, center, size, worldBorder.getMaxCenterCoordinate());
        if (distance <= 0.0) {
            clearEffect(player);
            return;
        }

        int warningDistance = Math.max(worldBorder.getWarningDistance(), warningDistance(distance, intensity));
        if (personalBorder == null) {
            WorldBorder border = getServer().createWorldBorder();
            border.setCenter(center.getX(), center.getZ());
            border.setSize(size);
            border.setWarningDistance(warningDistance);
            player.setWorldBorder(border);
            activeBorders.put(playerId, border);
            return;
        }

        Location previousCenter = personalBorder.getCenter();
        if (previousCenter.getX() != center.getX() || previousCenter.getZ() != center.getZ()) {
            personalBorder.setCenter(center.getX(), center.getZ());
        }
        if (personalBorder.getSize() != size) {
            personalBorder.setSize(size);
        }
        if (personalBorder.getWarningDistance() != warningDistance) {
            personalBorder.setWarningDistance(warningDistance);
        }
    }

    private double getIntensity(Player player) {
        if (maxIntensity == 0.0 || player.isDead()) {
            return 0.0;
        }

        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        double health = player.getHealth();
        if (maxHealth == null || health <= 0.0) {
            return 0.0;
        }

        double startHealth = maxHealth.getValue() * startHealthFraction;
        if (health >= startHealth) {
            return 0.0;
        }

        double peakHealth = startHealth > PEAK_HEALTH ? PEAK_HEALTH : startHealth / 2.0;
        return maxIntensity * Math.min(1.0, (startHealth - health) / (startHealth - peakHealth));
    }

    private static double distanceToBorder(Location position, Location center, double size, double limit) {
        double radius = size / 2.0;
        double minX = Math.max(-limit, center.getX() - radius);
        double maxX = Math.min(limit, center.getX() + radius);
        double minZ = Math.max(-limit, center.getZ() - radius);
        double maxZ = Math.min(limit, center.getZ() + radius);
        double distanceX = Math.min(position.getX() - minX, maxX - position.getX());
        double distanceZ = Math.min(position.getZ() - minZ, maxZ - position.getZ());
        return Math.min(distanceX, distanceZ);
    }

    private static int warningDistance(double distance, double intensity) {
        // The vanilla vignette uses 1 - distance / warning distance as its intensity.
        return (int) Math.round(Math.min(Integer.MAX_VALUE, distance / (1.0 - intensity)));
    }

    private void clearEffect(Player player) {
        WorldBorder border = activeBorders.remove(player.getUniqueId());
        if (border != null && player.getWorldBorder() == border) {
            player.setWorldBorder(null);
        }
    }
}
