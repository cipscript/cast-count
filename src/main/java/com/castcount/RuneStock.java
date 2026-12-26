package com.castcount;

import java.util.EnumMap;
import java.util.Map;

final class RuneStock
{
    private final Map<RuneType, Integer> quantities = new EnumMap<>(RuneType.class);

    void add(int itemId, int quantity)
    {
        RuneType rune = RuneType.fromItemId(itemId);
        if (rune != null && quantity > 0)
        {
            quantities.merge(rune, quantity, Integer::sum);
        }
    }

    long available(RuneType required)
    {
        long total = 0;
        for (Map.Entry<RuneType, Integer> entry : quantities.entrySet())
        {
            if (entry.getKey().supplies(required))
            {
                total += entry.getValue();
            }
        }
        return total;
    }

    int casts(Map<RuneType, Integer> cost)
    {
        long casts = Long.MAX_VALUE;
        for (Map.Entry<RuneType, Integer> entry : cost.entrySet())
        {
            casts = Math.min(casts, available(entry.getKey()) / entry.getValue());
        }
        return casts == Long.MAX_VALUE ? 0 : (int) Math.min(casts, Integer.MAX_VALUE);
    }
}
