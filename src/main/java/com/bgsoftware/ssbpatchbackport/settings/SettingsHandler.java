package com.bgsoftware.ssbpatchbackport.settings;

import com.bgsoftware.common.config.CommentedConfiguration;
import com.bgsoftware.ssbpatchbackport.PatchBackportModule;
import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.wrappers.BlockOffset;
import com.google.gson.JsonPrimitive;
import org.bukkit.ChatColor;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SettingsHandler {

    public final boolean endPortalPatchEnabled;

    public SettingsHandler(PatchBackportModule module) {
        File file = new File(module.getModuleFolder(), "config.yml");

        if (!file.exists())
            module.saveResource("config.yml");

        CommentedConfiguration cfg = CommentedConfiguration.loadConfiguration(file);

        try {
            cfg.syncWithConfig(file, module.getResource("config.yml"), "config.yml");
        } catch (IOException error) {
            throw new RuntimeException(error);
        }

        this.endPortalPatchEnabled = cfg.getBoolean("patches.end-portal-dupe", true);
    }

}
