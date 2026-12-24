package com.bgsoftware.ssbpatchbackport;

import com.bgsoftware.ssbpatchbackport.listeners.EndPortalDupePatchListener;
import com.bgsoftware.ssbpatchbackport.settings.SettingsHandler;
import com.bgsoftware.superiorskyblock.api.SuperiorSkyblock;
import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.commands.SuperiorCommand;
import com.bgsoftware.superiorskyblock.api.modules.PluginModule;
import org.bukkit.event.Listener;

public class PatchBackportModule extends PluginModule {

    private static final int SUPPORTED_API_VERSION = 18;

    private static PatchBackportModule instance;

    private SuperiorSkyblock plugin;

    private SettingsHandler settingsHandler;

    public PatchBackportModule() {
        super("patch-backport", "Ome_R");
        instance = this;
    }

    @Override
    public void onEnable(SuperiorSkyblock plugin) {
        this.plugin = plugin;

        if (SuperiorSkyblockAPI.getAPIVersion() < SUPPORTED_API_VERSION)
            throw new RuntimeException("SuperiorSkyblock2 API version is not supported: " +
                    SuperiorSkyblockAPI.getAPIVersion() + " < " + SUPPORTED_API_VERSION);

        onReload(plugin);
    }

    @Override
    public void onReload(SuperiorSkyblock plugin) {
        this.settingsHandler = new SettingsHandler(this);
    }

    @Override
    public void onDisable(SuperiorSkyblock plugin) {
        // Do nothing
    }

    @Override
    public Listener[] getModuleListeners(SuperiorSkyblock plugin) {
        return new Listener[]{new EndPortalDupePatchListener(plugin)};
    }

    @Override
    public SuperiorCommand[] getSuperiorCommands(SuperiorSkyblock plugin) {
        return new SuperiorCommand[0];
    }

    @Override
    public SuperiorCommand[] getSuperiorAdminCommands(SuperiorSkyblock plugin) {
        return new SuperiorCommand[0];
    }
}
