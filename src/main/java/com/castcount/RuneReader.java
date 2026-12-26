package com.castcount;

import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.Varbits;

final class RuneReader
{
    private static final int[] POUCH_RUNE_VARBITS = {
        Varbits.RUNE_POUCH_RUNE1, Varbits.RUNE_POUCH_RUNE2, Varbits.RUNE_POUCH_RUNE3,
        Varbits.RUNE_POUCH_RUNE4, Varbits.RUNE_POUCH_RUNE5, Varbits.RUNE_POUCH_RUNE6
    };
    private static final int[] POUCH_AMOUNT_VARBITS = {
        Varbits.RUNE_POUCH_AMOUNT1, Varbits.RUNE_POUCH_AMOUNT2, Varbits.RUNE_POUCH_AMOUNT3,
        Varbits.RUNE_POUCH_AMOUNT4, Varbits.RUNE_POUCH_AMOUNT5, Varbits.RUNE_POUCH_AMOUNT6
    };

    private final Client client;

    RuneReader(Client client)
    {
        this.client = client;
    }

    RuneStock read(RuneSource source, boolean includeStaves)
    {
        RuneStock stock = new RuneStock();
        if (includeStaves)
        {
            ItemContainer equipment = client.getItemContainer(InventoryID.EQUIPMENT);
            if (equipment != null)
            {
                Item weapon = equipment.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
                if (weapon != null)
                {
                    stock.addUnlimited(StaffRunes.suppliedBy(weapon.getId()));
                }
            }
        }

        ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
        if (inventory == null)
        {
            return stock;
        }

        boolean hasPouch = false;
        for (Item item : inventory.getItems())
        {
            if (item == null)
            {
                continue;
            }
            if (source != RuneSource.POUCH)
            {
                stock.add(item.getId(), item.getQuantity());
            }
            hasPouch |= isRunePouch(item.getId());
        }

        if (source != RuneSource.INVENTORY && hasPouch)
        {
            EnumComposition pouchRunes = client.getEnum(EnumID.RUNEPOUCH_RUNE);
            if (pouchRunes != null)
            {
                for (int slot = 0; slot < POUCH_RUNE_VARBITS.length; slot++)
                {
                    int rune = client.getVarbitValue(POUCH_RUNE_VARBITS[slot]);
                    int amount = client.getVarbitValue(POUCH_AMOUNT_VARBITS[slot]);
                    if (rune != 0 && amount > 0)
                    {
                        stock.add(pouchRunes.getIntValue(rune), amount);
                    }
                }
            }
        }
        return stock;
    }

    private static boolean isRunePouch(int itemId)
    {
        return itemId == ItemID.RUNE_POUCH || itemId == ItemID.RUNE_POUCH_L
            || itemId == ItemID.DIVINE_RUNE_POUCH || itemId == ItemID.DIVINE_RUNE_POUCH_L;
    }
}
