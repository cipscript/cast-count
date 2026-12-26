package com.castcount;

import net.runelite.api.ItemID;

final class StaffRunes
{
    private StaffRunes()
    {
    }

    static RuneType suppliedBy(int itemId)
    {
        switch (itemId)
        {
            case ItemID.STAFF_OF_AIR:
            case ItemID.AIR_BATTLESTAFF:
            case ItemID.MYSTIC_AIR_STAFF:
                return RuneType.AIR;
            case ItemID.STAFF_OF_WATER:
            case ItemID.WATER_BATTLESTAFF:
            case ItemID.MYSTIC_WATER_STAFF:
            case ItemID.KODAI_WAND:
            case ItemID.KODAI_WAND_23626:
                return RuneType.WATER;
            case ItemID.STAFF_OF_EARTH:
            case ItemID.EARTH_BATTLESTAFF:
            case ItemID.MYSTIC_EARTH_STAFF:
                return RuneType.EARTH;
            case ItemID.STAFF_OF_FIRE:
            case ItemID.FIRE_BATTLESTAFF:
            case ItemID.MYSTIC_FIRE_STAFF:
                return RuneType.FIRE;
            case ItemID.MIST_BATTLESTAFF:
            case ItemID.MYSTIC_MIST_STAFF:
                return RuneType.MIST;
            case ItemID.DUST_BATTLESTAFF:
            case ItemID.MYSTIC_DUST_STAFF:
                return RuneType.DUST;
            case ItemID.MUD_BATTLESTAFF:
            case ItemID.MYSTIC_MUD_STAFF:
                return RuneType.MUD;
            case ItemID.SMOKE_BATTLESTAFF:
            case ItemID.MYSTIC_SMOKE_STAFF:
                return RuneType.SMOKE;
            case ItemID.STEAM_BATTLESTAFF:
            case ItemID.MYSTIC_STEAM_STAFF:
            case ItemID.STEAM_BATTLESTAFF_12795:
            case ItemID.MYSTIC_STEAM_STAFF_12796:
            case ItemID.TWINFLAME_STAFF:
                return RuneType.STEAM;
            case ItemID.LAVA_BATTLESTAFF:
            case ItemID.MYSTIC_LAVA_STAFF:
            case ItemID.LAVA_BATTLESTAFF_21198:
            case ItemID.MYSTIC_LAVA_STAFF_21200:
                return RuneType.LAVA;
            default:
                return null;
        }
    }
}
