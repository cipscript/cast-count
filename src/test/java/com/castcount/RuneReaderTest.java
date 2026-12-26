package com.castcount;

import static org.junit.Assert.assertEquals;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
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
        assertEquals(2, reader.read(RuneSource.INVENTORY).casts(windStrike));
        assertEquals(8, reader.read(RuneSource.POUCH).casts(windStrike));
        assertEquals(10, reader.read(RuneSource.BOTH).casts(windStrike));
        assertEquals(0, new RuneReader(client(new Item[]{items[1], items[2]}, varbits))
            .read(RuneSource.POUCH).casts(windStrike));
    }

    private static Client client(Item[] items, Map<Integer, Integer> varbits)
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
        EnumComposition pouchRunes = (EnumComposition) Proxy.newProxyInstance(
            EnumComposition.class.getClassLoader(), new Class<?>[]{EnumComposition.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getIntValue"))
                {
                    return ((int) args[0] == 1) ? ItemID.AIR_RUNE : ItemID.MIND_RUNE;
                }
                throw new UnsupportedOperationException(method.getName());
            });
        return (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                switch (method.getName())
                {
                    case "getItemContainer": return inventory;
                    case "getEnum": return pouchRunes;
                    case "getVarbitValue": return varbits.getOrDefault((int) args[0], 0);
                    default: throw new UnsupportedOperationException(method.getName());
                }
            });
    }
}
