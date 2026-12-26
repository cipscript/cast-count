package com.castcount;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("castcount")
public interface CastCountConfig extends Config
{
    Color DEFAULT_COUNT_COLOR = new Color(0xFFD54A);

    @ConfigItem(keyName = "runeSource", name = "Rune source", description = "Choose which carried runes contribute to the count", position = 0)
    default RuneSource runeSource()
    {
        return RuneSource.BOTH;
    }

    @ConfigItem(keyName = "normalColor", name = "Count color", description = "Color of counts above the low cast threshold", position = 1)
    default Color normalColor()
    {
        return DEFAULT_COUNT_COLOR;
    }

    @Range(min = 0)
    @ConfigItem(keyName = "lowCastThreshold", name = "Low cast threshold", description = "Positive counts at or below this number turn red; set to 0 to disable", position = 2)
    default int lowCastThreshold()
    {
        return 150;
    }
}
