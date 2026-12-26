package com.castcount;

import static org.junit.Assert.assertEquals;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.Varbits;
import org.junit.Test;

public class RuneReaderTest
{
    @Test
    public void readsInventoryAndPouchSeparately()
    {
        Item[] items = {
            new Item(ItemID.RUNE_POUCH, 1),
            new Item(ItemID.AIR_RUNE, 4),
            new Item(ItemID.MIND_RUNE, 2)
        };
        Map<Integer, Integer> varbits = new HashMap<>();
        varbits.put(Varbits.RUNE_POUCH_RUNE1, 1);
        varbits.put(Varbits.RUNE_POUCH_AMOUNT1, 12);
        varbits.put(Varbits.RUNE_POUCH_RUNE2, 2);
        varbits.put(Varbits.RUNE_POUCH_AMOUNT2, 8);

        RuneReader reader = new RuneReader(client(items, varbits));
        Map<RuneType, Integer> windStrike = SpellCatalog.cost(0, "Wind Strike");
        assertEquals(2, reader.read(RuneSource.INVENTORY, false).casts(windStrike));
        assertEquals(8, reader.read(RuneSource.POUCH, false).casts(windStrike));
        assertEquals(10, reader.read(RuneSource.BOTH, false).casts(windStrike));
        assertEquals(0, new RuneReader(client(new Item[]{items[1], items[2]}, varbits))
            .read(RuneSource.POUCH, false).casts(windStrike));
    }

    @Test
    public void equippedStaffSuppliesAirWithAnyRuneSource()
    {
        Map<RuneType, Integer> camelot = SpellCatalog.cost(0, "Camelot Teleport");
        RuneReader inventoryReader = new RuneReader(client(
            new Item[]{new Item(ItemID.LAW_RUNE, 150)}, new Item(ItemID.STAFF_OF_AIR, 1), new HashMap<>()));
        assertEquals(0, inventoryReader.read(RuneSource.INVENTORY, false).casts(camelot));
        assertEquals(150, inventoryReader.read(RuneSource.INVENTORY, true).casts(camelot));

        Map<Integer, Integer> varbits = new HashMap<>();
        varbits.put(Varbits.RUNE_POUCH_RUNE1, 3);
        varbits.put(Varbits.RUNE_POUCH_AMOUNT1, 150);
        RuneReader pouchReader = new RuneReader(client(
            new Item[]{new Item(ItemID.RUNE_POUCH, 1)}, new Item(ItemID.STAFF_OF_AIR, 1), varbits));
        assertEquals(150, pouchReader.read(RuneSource.POUCH, true).casts(camelot));
        assertEquals(0, pouchReader.read(RuneSource.POUCH, false).casts(camelot));
    }

    @Test
    public void combinationStaffSuppliesBothElements()
    {
        RuneReader reader = new RuneReader(client(
            new Item[]{new Item(ItemID.MIND_RUNE, 7)}, new Item(ItemID.MIST_BATTLESTAFF, 1), new HashMap<>()));
        Map<RuneType, Integer> waterStrike = SpellCatalog.cost(0, "Water Strike");
        assertEquals(7, reader.read(RuneSource.BOTH, true).casts(waterStrike));
        assertEquals(0, reader.read(RuneSource.BOTH, false).casts(waterStrike));
    }

    private static Client client(Item[] items, Map<Integer, Integer> varbits)
    {
        return client(items, null, varbits);
    }

    private static Client client(Item[] items, Item weapon, Map<Integer, Integer> varbits)
    {
        ItemContainer inventory = (ItemContainer) Proxy.newProxyInstance(
            ItemContainer.class.getClassLoader(), new Class<?>[]{ItemContainer.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getItems"))
                {
                    return items;
                }
                throw new UnsupportedOperationException(method.getName());
            });
        ItemContainer equipment = (ItemContainer) Proxy.newProxyInstance(
            ItemContainer.class.getClassLoader(), new Class<?>[]{ItemContainer.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getItem"))
                {
                    return (int) args[0] == EquipmentInventorySlot.WEAPON.getSlotIdx() ? weapon : null;
                }
                throw new UnsupportedOperationException(method.getName());
            });
        EnumComposition pouchRunes = (EnumComposition) Proxy.newProxyInstance(
            EnumComposition.class.getClassLoader(), new Class<?>[]{EnumComposition.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getIntValue"))
                {
                    switch ((int) args[0])
                    {
                        case 1: return ItemID.AIR_RUNE;
                        case 2: return ItemID.MIND_RUNE;
                        case 3: return ItemID.LAW_RUNE;
                        default: throw new UnsupportedOperationException("Unknown pouch rune");
                    }
                }
                throw new UnsupportedOperationException(method.getName());
            });
        return (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                switch (method.getName())
                {
                    case "getItemContainer":
                        return args[0] == InventoryID.EQUIPMENT ? equipment : inventory;
                    case "getEnum": return pouchRunes;
                    case "getVarbitValue": return varbits.getOrDefault((int) args[0], 0);
                    default: throw new UnsupportedOperationException(method.getName());
                }
            });
    }
}
