package com.castcount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import java.util.Map;
import net.runelite.api.ItemID;
import org.junit.Test;

public class RuneStockTest
{
    @Test
    public void countsInventoryRunesAndCombinationRunes()
    {
        RuneStock stock = new RuneStock();
        stock.add(ItemID.AIR_RUNE, 7);
        stock.add(ItemID.MIST_RUNE, 3);
        stock.add(ItemID.MIND_RUNE, 4);

        Map<RuneType, Integer> waterStrike = SpellCatalog.cost(0, "Water Strike");
        assertNotNull(waterStrike);
        assertEquals(3, stock.casts(waterStrike));
    }

    @Test
    public void usesSpellbookSpecificCosts()
    {
        RuneStock stock = new RuneStock();
        stock.add(ItemID.FIRE_RUNE, 10);
        stock.add(ItemID.WATER_RUNE, 20);
        stock.add(ItemID.LAW_RUNE, 20);
        stock.add(ItemID.BLOOD_RUNE, 20);
        stock.add(ItemID.SOUL_RUNE, 20);

        assertEquals(5, stock.casts(SpellCatalog.cost(0, "Ape Atoll Teleport")));
        assertEquals(10, stock.casts(SpellCatalog.cost(3, "Ape Atoll Teleport")));
        assertEquals(0, stock.casts(SpellCatalog.cost(0, "Wind Strike")));
    }

    @Test
    public void recognizesWidgetNameAliases()
    {
        assertEquals(SpellCatalog.cost(2, "Astral Contact"), SpellCatalog.cost(2, "Cast NPC Contact"));
        assertEquals(SpellCatalog.cost(0, "High Level Alchemy"), SpellCatalog.cost(0, "High Alchemy"));
    }

    @Test
    public void unlimitedCombinationRunesDoNotLimitOtherRunes()
    {
        RuneStock stock = new RuneStock();
        stock.addUnlimited(RuneType.MIST);
        Map<RuneType, Integer> cost = Map.of(RuneType.AIR, 5, RuneType.WATER, 2, RuneType.LAW, 1);
        assertEquals(0, stock.casts(cost));
        stock.add(ItemID.LAW_RUNE, 150);
        assertEquals(150, stock.casts(cost));
        assertEquals(Long.MAX_VALUE, stock.casts(Map.of(RuneType.AIR, 5, RuneType.WATER, 2)));
    }
}
