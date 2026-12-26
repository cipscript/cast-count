package com.castcount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class SpellCatalogTest
{
    @Test
    public void classifiesSpellsAcrossAllSpellbooks()
    {
        assertType(0, "Wind Strike", SpellType.COMBAT);
        assertType(0, "High Alchemy", SpellType.UTILITY);
        assertType(0, "Varrock Teleport", SpellType.TELEPORT);
        assertType(1, "Ice Barrage", SpellType.COMBAT);
        assertType(1, "Paddewwa Teleport", SpellType.TELEPORT);
        assertType(2, "Vengeance", SpellType.COMBAT);
        assertType(2, "Cast NPC Contact", SpellType.UTILITY);
        assertType(2, "Tele Group Moonclan", SpellType.TELEPORT);
        assertType(3, "Resurrect Lesser Ghost", SpellType.COMBAT);
        assertType(3, "Basic Reanimation", SpellType.UTILITY);
        assertType(3, "Barrows Teleport", SpellType.TELEPORT);
    }

    @Test
    public void filtersEachCategoryIndependently()
    {
        CastCountConfig defaults = new CastCountConfig() {};
        assertTrue(SpellType.COMBAT.enabled(defaults));
        assertTrue(SpellType.UTILITY.enabled(defaults));
        assertTrue(SpellType.TELEPORT.enabled(defaults));

        CastCountConfig combatOff = new CastCountConfig()
        {
            @Override public boolean showCombat() { return false; }
        };
        assertFalse(SpellType.COMBAT.enabled(combatOff));
        assertTrue(SpellType.UTILITY.enabled(combatOff));
        assertTrue(SpellType.TELEPORT.enabled(combatOff));

        CastCountConfig utilityOff = new CastCountConfig()
        {
            @Override public boolean showUtility() { return false; }
        };
        assertTrue(SpellType.COMBAT.enabled(utilityOff));
        assertFalse(SpellType.UTILITY.enabled(utilityOff));
        assertTrue(SpellType.TELEPORT.enabled(utilityOff));

        CastCountConfig teleportsOff = new CastCountConfig()
        {
            @Override public boolean showTeleports() { return false; }
        };
        assertTrue(SpellType.COMBAT.enabled(teleportsOff));
        assertTrue(SpellType.UTILITY.enabled(teleportsOff));
        assertFalse(SpellType.TELEPORT.enabled(teleportsOff));
    }

    private static void assertType(int spellbook, String name, SpellType expected)
    {
        assertEquals(expected, SpellCatalog.spell(spellbook, name).type());
    }
}
