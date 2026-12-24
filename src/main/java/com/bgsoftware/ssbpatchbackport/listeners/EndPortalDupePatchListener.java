package com.bgsoftware.ssbpatchbackport.listeners;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.key.Key;
import com.bgsoftware.superiorskyblock.api.service.message.IMessageComponent;
import com.bgsoftware.superiorskyblock.api.service.message.MessagesService;
import com.bgsoftware.superiorskyblock.api.service.region.InteractionResult;
import com.bgsoftware.superiorskyblock.api.service.region.RegionManagerService;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.RegisteredListener;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class EndPortalDupePatchListener implements Listener {

    private static final Material END_PORTAL_FRAME = getMaterial("END_PORTAL_FRAME", "ENDER_PORTAL_FRAME");
    private static final Material ENDER_EYE = getMaterial("ENDER_EYE", "EYE_OF_ENDER");

    private static final String BLOCK_LIMITS_LISTENER =
            "com.bgsoftware.superiorskyblock.module.upgrades.type.UpgradeTypeBlockLimits$";

    private static final long MESSAGE_DELAY = 3000L;

    private final Map<UUID, Long> lastMessages = new WeakHashMap<>();
    private final SuperiorSkyblock plugin;
    private final MessagesService messagesService;

    private final boolean blockLimitsEnabled = isBlockLimitsEnabled();

    public EndPortalDupePatchListener(SuperiorSkyblock plugin) {
        this.plugin = plugin;
        this.messagesService = Bukkit.getServicesManager().load(MessagesService.class);
    }

    // Called after the listeners of the plugin, so interactions it already prevents are not handled twice.
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPortalActivate(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getItem() == null)
            return;

        Block clickedBlock = e.getClickedBlock();

        if (clickedBlock.getType() != END_PORTAL_FRAME || e.getItem().getType() != ENDER_EYE)
            return;

        Player player = e.getPlayer();

        if (hasReachedBlockLimit(player, clickedBlock) || !canPlace(player, clickedBlock))
            e.setCancelled(true);
    }

    private boolean canPlace(Player player, Block block) {
        RegionManagerService regionManagerService = Bukkit.getServicesManager().load(RegionManagerService.class);

        if (regionManagerService == null)
            return true;

        SuperiorPlayer superiorPlayer = plugin.getPlayers().getSuperiorPlayer(player);
        InteractionResult interactionResult = regionManagerService.handleBlockPlace(superiorPlayer, block);

        if (interactionResult == InteractionResult.SUCCESS)
            return true;

        if (interactionResult == InteractionResult.OUTSIDE_ISLAND) {
            sendMessage(player, "BUILD_OUTSIDE_ISLAND");
        } else if (interactionResult == InteractionResult.ISLAND_RECALCULATE) {
            sendMessage(player, "ISLAND_BEING_CALCULATED");
        } else {
            Island island = plugin.getGrid().getIslandAt(block.getLocation());
            // Older versions do not have a dedicated message for spawn.
            if (island == null || !island.isSpawn() || !sendMessage(player, "SPAWN_PROTECTED"))
                sendMessage(player, "ISLAND_PROTECTED");
        }

        return false;
    }

    private boolean hasReachedBlockLimit(Player player, Block block) {
        if (!this.blockLimitsEnabled)
            return false;

        Island island = plugin.getGrid().getIslandAt(block.getLocation());

        if (island == null)
            return false;

        Key blockKey = Key.of(block);

        if (!island.hasReachedBlockLimit(blockKey))
            return false;

        sendMessage(player, "REACHED_BLOCK_LIMIT", formatKey(blockKey));

        return true;
    }

    /**
     * Block limits can be turned off in the upgrades module. In that case, the plugin does not cancel BlockPlaceEvent
     * because of them, and therefore they should not be enforced here as well.
     * There is no API for that, so we look for the listener that enforces them.
     */
    private static boolean isBlockLimitsEnabled() {
        for (RegisteredListener registeredListener : BlockPlaceEvent.getHandlerList().getRegisteredListeners()) {
            if (registeredListener.getListener().getClass().getName().startsWith(BLOCK_LIMITS_LISTENER))
                return true;
        }

        return false;
    }

    private boolean sendMessage(Player player, String messageName, Object... args) {
        Locale locale = plugin.getPlayers().getSuperiorPlayer(player).getUserLocale();
        IMessageComponent messageComponent = messagesService.getComponent(messageName, locale);

        if (messageComponent == null)
            return false;

        long currentTime = System.currentTimeMillis();
        Long lastMessage = lastMessages.get(player.getUniqueId());

        // Holding right click fires the event multiple times a second.
        if (lastMessage == null || currentTime - lastMessage >= MESSAGE_DELAY) {
            lastMessages.put(player.getUniqueId(), currentTime);
            messageComponent.sendMessage(player, args);
        }

        return true;
    }

    private static String formatKey(Key key) {
        StringBuilder formattedKey = new StringBuilder();

        for (String word : key.getGlobalKey().split("_")) {
            if (word.isEmpty())
                continue;
            if (formattedKey.length() > 0)
                formattedKey.append(' ');
            formattedKey.append(word.substring(0, 1).toUpperCase(Locale.ENGLISH))
                    .append(word.substring(1).toLowerCase(Locale.ENGLISH));
        }

        return formattedKey.toString();
    }

    private static Material getMaterial(String... names) {
        for (String name : names) {
            Material material = Material.getMaterial(name);
            if (material != null)
                return material;
        }

        return null;
    }

}
