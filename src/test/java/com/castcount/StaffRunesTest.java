package com.castcount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import net.runelite.api.ItemID;
import org.junit.Test;

public class StaffRunesTest
{
    @Test
    public void recognizesElementalAndCombinationStaves()
    {
        assertSupplies(RuneType.AIR, ItemID.STAFF_OF_AIR, ItemID.AIR_BATTLESTAFF, ItemID.MYSTIC_AIR_STAFF);
        assertSupplies(RuneType.WATER, ItemID.STAFF_OF_WATER, ItemID.WATER_BATTLESTAFF,
            ItemID.MYSTIC_WATER_STAFF, ItemID.KODAI_WAND, ItemID.KODAI_WAND_23626);
        assertSupplies(RuneType.EARTH, ItemID.STAFF_OF_EARTH, ItemID.EARTH_BATTLESTAFF, ItemID.MYSTIC_EARTH_STAFF);
        assertSupplies(RuneType.FIRE, ItemID.STAFF_OF_FIRE, ItemID.FIRE_BATTLESTAFF, ItemID.MYSTIC_FIRE_STAFF);
        assertSupplies(RuneType.MIST, ItemID.MIST_BATTLESTAFF, ItemID.MYSTIC_MIST_STAFF);
        assertSupplies(RuneType.DUST, ItemID.DUST_BATTLESTAFF, ItemID.MYSTIC_DUST_STAFF);
        assertSupplies(RuneType.MUD, ItemID.MUD_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF);
        assertSupplies(RuneType.SMOKE, ItemID.SMOKE_BATTLESTAFF, ItemID.MYSTIC_SMOKE_STAFF);
        assertSupplies(RuneType.STEAM, ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_STEAM_STAFF,
            ItemID.STEAM_BATTLESTAFF_12795, ItemID.MYSTIC_STEAM_STAFF_12796, ItemID.TWINFLAME_STAFF);
        assertSupplies(RuneType.LAVA, ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_LAVA_STAFF,
            ItemID.LAVA_BATTLESTAFF_21198, ItemID.MYSTIC_LAVA_STAFF_21200);
        assertNull(StaffRunes.suppliedBy(ItemID.BATTLESTAFF));
    }

    private static void assertSupplies(RuneType expected, int... itemIds)
    {
        for (int itemId : itemIds)
        {
            assertEquals(expected, StaffRunes.suppliedBy(itemId));
        }
    }
}
