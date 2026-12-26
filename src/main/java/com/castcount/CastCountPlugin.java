package com.castcount;

import java.awt.Color;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import com.google.inject.Provides;

@PluginDescriptor(
    name = "Cast Count",
    description = "Shows the number casts left on spellbook icons based on runes carried",
    tags = {"magic", "spells", "runes", "runepouch", "pouch", "overlay", "casts", "count", "remaining", "left"}
)
public class CastCountPlugin extends Plugin
{
    @Inject
    private OverlayManager overlayManager;

    @Inject
    private CastCountOverlay overlay;

    @Provides
    CastCountConfig provideConfig(ConfigManager configManager)
    {
        String previousColor = configManager.getConfiguration("castcount", "textColor");
        if (previousColor != null && configManager.getConfiguration("castcount", "normalColor") == null)
        {
            try
            {
                int argb = Integer.parseInt(previousColor);
                Color color = argb == Color.WHITE.getRGB()
                    ? CastCountConfig.DEFAULT_COUNT_COLOR : new Color(argb, true);
                configManager.setConfiguration("castcount", "normalColor", color);
            }
            catch (NumberFormatException ignored)
            {
                // Use the new default if the old setting cannot be read.
            }
        }
        return configManager.getConfig(CastCountConfig.class);
    }

    @Override
    protected void startUp()
    {
        overlayManager.add(overlay);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
    }
}
