package com.castcount;

import java.util.HashMap;
import java.util.Map;
import net.runelite.api.ItemID;

enum RuneType
{
    AIR("Ai", ItemID.AIR_RUNE),
    ASTRAL("As", ItemID.ASTRAL_RUNE),
    EARTH("Ea", ItemID.EARTH_RUNE),
    WATER("Wa", ItemID.WATER_RUNE),
    FIRE("Fi", ItemID.FIRE_RUNE),
    MIND("Mi", ItemID.MIND_RUNE),
    BODY("Bo", ItemID.BODY_RUNE),
    CHAOS("Ch", ItemID.CHAOS_RUNE),
    COSMIC("Co", ItemID.COSMIC_RUNE),
    NATURE("Na", ItemID.NATURE_RUNE),
    LAW("La", ItemID.LAW_RUNE),
    DEATH("De", ItemID.DEATH_RUNE),
    BLOOD("Bl", ItemID.BLOOD_RUNE),
    SOUL("So", ItemID.SOUL_RUNE),
    WRATH("Wr", ItemID.WRATH_RUNE),
    MIST("", ItemID.MIST_RUNE, AIR, WATER),
    DUST("", ItemID.DUST_RUNE, AIR, EARTH),
    MUD("", ItemID.MUD_RUNE, WATER, EARTH),
    SMOKE("", ItemID.SMOKE_RUNE, AIR, FIRE),
    STEAM("", ItemID.STEAM_RUNE, WATER, FIRE),
    LAVA("", ItemID.LAVA_RUNE, EARTH, FIRE),
    SUNFIRE("", ItemID.SUNFIRE_RUNE, FIRE),
    AETHER("", ItemID.AETHER_RUNE, COSMIC, SOUL);

    private static final Map<Integer, RuneType> BY_ITEM_ID = new HashMap<>();
    private static final Map<String, RuneType> BY_CODE = new HashMap<>();

    static
    {
        for (RuneType rune : values())
        {
            BY_ITEM_ID.put(rune.itemId, rune);
            if (!rune.code.isEmpty())
            {
                BY_CODE.put(rune.code, rune);
            }
        }
    }

    final String code;
    final int itemId;
    private final RuneType[] substitutesFor;

    RuneType(String code, int itemId, RuneType... substitutesFor)
    {
        this.code = code;
        this.itemId = itemId;
        this.substitutesFor = substitutesFor;
    }

    boolean supplies(RuneType required)
    {
        if (this == required)
        {
            return true;
        }
        for (RuneType rune : substitutesFor)
        {
            if (rune == required)
            {
                return true;
            }
        }
        return false;
    }

    static RuneType fromItemId(int itemId)
    {
        return BY_ITEM_ID.get(itemId);
    }

    static RuneType fromCode(String code)
    {
        return BY_CODE.get(code);
    }
}
